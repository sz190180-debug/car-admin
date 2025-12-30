#!/bin/bash

# VPN客户端配置生成脚本
# 使用方式: ./vpn-client-single.sh <客户端名称> <客户端IP> <网关IP>

set -e

# 配置变量 - 可根据需要修改
CLIENT_DIR="/home/hx-server/car/vpn/vpn-clients"
CLIENT_CONF="/etc/openvpn/client"
SERVER_DIR="/etc/openvpn/configuration"
CCD_DIR="/etc/openvpn/ccd"              # CCD文件输出目录，可修改为服务端实际路径
CA_CERT="/etc/openvpn/ca.crt"
TA_KEY=""
IP_POOL_FILE="/home/hx-server/car/vpn/ip-pool.txt"
PKI_DIR="/usr/share/easy-rsa/pki"

# 服务器配置
SERVER_IP="forklift.easyiiot.com"
SERVER_PORT="1194"
SERVER_PROTO="udp"

# 验证IP地址格式
validate_ip() {
    local ip=$1  # 修正：应该是 $1 而不是 $2
    
    # 首先检查IP格式
    if [[ ! "$ip" =~ ^[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}$ ]]; then
        return 1
    fi
    
    # 分割IP地址
    local IFS='.'
    local ip_arr=($ip)
    
    # 检查每个字节是否在有效范围内
    for octet in "${ip_arr[@]}"; do
        # 去除前导零（避免八进制解释）
        octet=$((10#$octet))
        if [[ $octet -lt 0 || $octet -gt 255 ]]; then
            return 1
        fi
    done
    
    return 0
}

# 生成客户端证书
generate_client_cert() {
    local client_name=$1
    echo "为客户端 $client_name 生成证书..."
    
    echo "生成证书文件: $client_name.crt, $client_name.key"
	cd /usr/share/easy-rsa
	
	/usr/share/easy-rsa/easyrsa build-client-full "$client_name" nopass
}

# 生成客户端固定IP配置
generate_client_ccd() {
    local client_name=$1 client_ip=$2 gateway_ip=$3
    echo "生成服务端CCD配置..."
    
    # 创建CCD目录
    mkdir -p "$CCD_DIR"
    
    cat > "$CCD_DIR/$client_name" << EOF
ifconfig-push $client_ip $gateway_ip
EOF
    
    echo "CCD文件: $CCD_DIR/$client_name (IP: $client_ip, 网关: $gateway_ip)"
}

# 生成客户端配置文件
generate_client_config() {
    local client_name=$1 client_ip=$2 gateway_ip=$3
    echo "生成客户端配置文件..."
    
    local client_path="$CLIENT_DIR/$client_name"
	
	mkdir -p "$client_path"
    
    # 在安装包中，我们将CA证书重命名为更明确的名称
    local ca_cert_name="vpn-ca.crt"
    local ta_key_name="vpn-ta.key"
    
    cat > "$client_path/$client_name.conf" << EOF
client
dev tun
proto udp
remote forklift.easyiiot.com 1194
resolv-retry infinite
nobind
persist-key
persist-tun
ca /etc/openvpn/ca.crt
cert /etc/openvpn/$client_name.crt
key /etc/openvpn/$client_name.key
remote-cert-tls server
route-nopull
route 10.8.0.0 255.255.0.0
EOF

    if [[ -f "$TA_KEY" ]]; then
        cat >> "$client_path/$client_name.conf" << EOF
<tls-auth>
$(cat "$TA_KEY")
</tls-auth>
key-direction 1
EOF
    fi

    cat >> "$client_path/$client_name.conf" << EOF
verb 3
EOF

    echo "客户端配置: $client_path/$client_name.conf"
    
    # 创建使用外部证书文件的简化版本
    cat > "$client_path/$client_name-external.conf" << EOF
client
dev tun
proto $SERVER_PROTO
remote $SERVER_IP $SERVER_PORT
resolv-retry infinite
nobind
ca $ca_cert_name
cert $client_name.crt
key $client_name.key
EOF

    if [[ -f "$TA_KEY" ]]; then
        cat >> "$client_path/$client_name-external.conf" << EOF
tls-auth $ta_key_name 1
EOF
    fi

    cat >> "$client_path/$client_name-external.conf" << EOF
cipher AES-256-CBC
auth SHA256
persist-key
persist-tun
comp-lzo
verb 3
EOF

    echo "外部引用配置: $client_path/$client_name-external.conf"

    cat > "$SERVER_DIR/$client_name.conf" << EOF
client
;dev tap
dev tun
;dev-node MyTap
;proto tcp
proto udp

remote forklift.easyiiot.com 1194
;remote my-server-2 1194

;remote-random

resolv-retry infinite
nobind
;user openvpn
;group openvpn

persist-key
persist-tun

;http-proxy-retry # retry on connection failures
;http-proxy [proxy server] [proxy port #]

;mute-replay-warnings

ca /etc/openvpn/ca.crt
cert /etc/openvpn/client/$client_name.crt
key /etc/openvpn/client/$client_name.key

remote-cert-tls server
;data-ciphers AES-256-GCM:AES-128-GCM:?CHACHA20-POLY1305:AES-256-CBC
;tls-auth ta.key 1

cipher AES-256-GCM
mssfix 1400

key-direction 1
verb 3
;mute 20

route-nopull
route 10.8.0.0 255.255.0.0
EOF
}

# 创建客户端安装包
create_client_bundle() {
    local client_name=$1
    echo "创建客户端安装包..."
    
    local client_path="$CLIENT_DIR/$client_name"
    local bundle_dir="$CLIENT_DIR/bundles"
    mkdir -p "$bundle_dir"
    
    local bundle_path="$bundle_dir/$client_name-bundle"
    mkdir -p "$bundle_path"
    
    # 复制文件到安装包，使用更明确的命名
    cp "$client_path/$client_name.conf" "$bundle_path/client.conf"
#    cp "$client_path/$client_name-external.conf" "$bundle_path/"
    cp "$PKI_DIR/issued/$client_name.crt" "$bundle_path/"
    cp "$PKI_DIR/private/$client_name.key" "$bundle_path/"

    cp "$PKI_DIR/issued/$client_name.crt" "$CLIENT_CONF/"
    cp "$PKI_DIR/private/$client_name.key" "$CLIENT_CONF/"
    
    # 重命名CA和TA文件以避免混淆
    cp "$CA_CERT" "$bundle_path/ca.crt"
    [[ -f "$TA_KEY" ]] && cp "$TA_KEY" "$bundle_path/vpn-ta.key"
    
    # 创建说明文件
#    cat > "$bundle_path/README.txt" << EOF
#OpenVPN客户端安装文件 - $client_name
#
#包含文件:
#- $client_name.conf          # 全包含配置（推荐）
#- $client_name-external.conf # 外部引用配置
#- $client_name.crt           # 客户端证书
#- $client_name.key           # 客户端私钥
#- vpn-ca.crt                # VPN CA证书
#- vpn-ta.key                # TLS认证密钥（如存在）
#
#安装说明:
#1. 推荐使用 $client_name.conf 文件（已包含所有证书）
#2. 或者使用 $client_name-external.conf 并确保所有引用文件在同一目录
#
#连接信息:
#- 服务器: $SERVER_IP:$SERVER_PORT
#- 协议: $SERVER_PROTO
#- 分配IP: $(grep "ifconfig-push" "$CCD_DIR/$client_name" | awk '{print $2}')
#
#注意: 请妥善保管私钥文件 (.key)!
#EOF
    
    cd "$bundle_path" && tar -czf "../$client_name-bundle.tar.gz" . && cd - > /dev/null
    rm -rf "$bundle_path"
    
    echo "安装包: $bundle_dir/$client_name-bundle.tar.gz"
}

# 显示使用帮助
show_usage() {
    echo "使用方法: $0 <客户端名称> <客户端IP> <网关IP>"
    echo "示例: $0 alice 10.8.0.10 10.8.0.1"
    echo "查看IP列表: $0 --list"
    echo ""
    echo "当前配置:"
    echo "  客户端目录: $CLIENT_DIR"
    echo "  CCD目录: $CCD_DIR"
    echo "  服务器: $SERVER_IP:$SERVER_PORT"
}

# 显示IP使用情况
show_ip_usage() {
    if [[ -f "$IP_POOL_FILE" ]]; then
        echo "当前IP地址分配记录:"
        cat "$IP_POOL_FILE" | while IFS='|' read ip name gateway time; do
            printf "%-10s | %-15s | %-15s | %s\n" "$name" "$ip" "$gateway" "$time"
        done
    else
        echo "暂无IP分配记录"
    fi
}

# 显示当前配置
show_config() {
    echo "当前脚本配置:"
    echo "  客户端目录: $CLIENT_DIR"
    echo "  CCD目录: $CCD_DIR"
    echo "  CA证书: $CA_CERT"
    echo "  TLS密钥: $TA_KEY"
    echo "  IP池文件: $IP_POOL_FILE"
    echo "  服务器: $SERVER_IP:$SERVER_PORT/$SERVER_PROTO"
}

# 主函数
main() {
    local client_name="$1" client_ip="$2" gateway_ip="$3"
    
    if [[ $# -lt 3 ]]; then
        if [[ "$1" == "--list" ]]; then
            show_ip_usage
            exit 0
        elif [[ "$1" == "--config" ]]; then
            show_config
            exit 0
        fi
        echo "错误: 参数不足!" && show_usage && exit 1
    fi
    
    # 验证参数
    validate_ip "$client_ip" || { echo "错误: 客户端IP地址格式无效: $client_ip"; exit 1; }
    validate_ip "$gateway_ip" || { echo "错误: 网关IP地址格式无效: $gateway_ip"; exit 1; }
    
    echo "开始生成VPN客户端配置: $client_name, IP: $client_ip, 网关: $gateway_ip"
    
    # 检查必要文件
    [[ ! -f "$CA_CERT" ]] && { echo "错误: CA证书不存在: $CA_CERT"; exit 1; }
    [[ ! -f "$TA_KEY" ]] && echo "警告: TLS密钥不存在，生成不包含TLS认证的配置"
    
    # 清理旧配置
    [[ -d "$CLIENT_DIR/$client_name" ]] && rm -rf "$CLIENT_DIR/$client_name"
    [[ -f "$CCD_DIR/$client_name" ]] && rm -f "$CCD_DIR/$client_name"
    [[ -f "$PKI_DIR/reqs/$client_name.req" ]] && rm -f "$PKI_DIR/reqs/$client_name.req"
    [[ -f "$PKI_DIR/issued/$client_name.crt" ]] && rm -f "$PKI_DIR/issued/$client_name.crt"
    [[ -f "$PKI_DIR/private/$client_name.key" ]] && rm -f "$PKI_DIR/private/$client_name.key"
    
    # 生成所有文件
    generate_client_cert "$client_name"
    generate_client_ccd "$client_name" "$client_ip" "$gateway_ip"
    generate_client_config "$client_name" "$client_ip" "$gateway_ip"
    create_client_bundle "$client_name"

    echo -e "\n生成完成!"
    echo "客户端: $client_name, IP: $client_ip, 网关: $gateway_ip"
    echo -e "\n生成的文件:"
    echo "  - $CLIENT_DIR/$client_name/$client_name.conf (全包含配置)"
    echo "  - $CLIENT_DIR/$client_name/$client_name-external.conf (外部引用配置)"
    echo "  - $CLIENT_DIR/$client_name/$client_name.crt"
    echo "  - $CLIENT_DIR/$client_name/$client_name.key"
    echo "  - $CCD_DIR/$client_name (CCD配置文件)"
    echo "  - $CLIENT_DIR/bundles/$client_name-bundle.tar.gz (完整安装包)"
    echo -e "\n下一步操作:"
    echo "  1. 将 $CCD_DIR/$client_name 复制到OpenVPN服务器的CCD目录"
    echo "  2. 分发安装包给客户端用户"
}

# 脚本入口
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    if [[ "$1" == "-h" || "$1" == "--help" ]]; then
        show_usage
        exit 0
    fi
    
    if [[ "$1" == "--config" ]]; then
        show_config
        exit 0
    fi
    
    main "$@"
fi
