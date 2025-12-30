#!/bin/bash

# 设置变量
DEVICE_INFO_FILE="/home/fr1511b/hontai/lxbackend/front-dist-simple/report/device_info.json"  # 设备信息文件路径
# 配置文件路径（请根据实际路径修改）
CONFIG_PATH="/home/fr1511b/hontai/params/config_site.ini"  # 替换为你的配置文件路径
# 临时文件：存储上次的配置（serverIp和uuid，用逗号分隔）
LAST_CONFIG_FILE="/home/fr1511b/hontai/lxbackend/front-dist-simple/report/config_last.txt"

# 检查device_info.json文件是否存在
if [ ! -f "$DEVICE_INFO_FILE" ]; then
    echo "设备信息文件 $DEVICE_INFO_FILE 不存在"
    exit 1
fi

# 读取device_info.json文件中的必要信息
DEVICE_ID=$(jq -r '.seq' "$DEVICE_INFO_FILE")

# 发送POST请求
response=$(curl http://forklift.easyiiot.com:3801/prod-api/tDevice/heartbeat?seq=$DEVICE_ID)

# 检查响应
if [ $? -eq 0 ]; then
    echo "心跳信息发送成功: $response"
else
    echo "心跳信息发送失败"
fi

# 函数：检查配置文件是否存在
check_config_exists() {
    if [ ! -f "$CONFIG_PATH" ]; then
        echo "错误：配置文件 $CONFIG_PATH 不存在" >&2
        exit 1
    fi
}

# 函数：从配置文件中提取指定section的key值
get_config_value() {
    local section="$1"
    local key="$2"
    # 使用awk解析INI格式，忽略注释行（#开头）和空行
    awk -v section="$section" -v key="$key" '
        /^\[.*\]$/ { current_section = substr($0, 2, length($0)-2); next }
        current_section == section && $0 ~ "^" key "=" {
            split($0, arr, "=");
            value = substr($0, length(arr[1])+2);  # 获取等号后的值（含空格）
            gsub(/^[ \t]+|[ \t]+$/, "", value);     # 去除前后空格
            print value;
            exit;
        }
    ' "$CONFIG_PATH"
}

# 主逻辑
main() {
    # 检查配置文件是否存在
    check_config_exists

    # 加载当前配置值
    server_ip=$(get_config_value "MiddleLayer" "serverIp")
    uuid=$(get_config_value "Robot" "uuid")

    infoResp=$(curl -s -f -X GET -H "Content-Type: application/json" http://192.168.100.1:55556/get_all_info/)

    iccid_value=""
    if [ $? -eq 0 ]; then
        # 提取ICCID的值
        iccid_value=$(echo "$infoResp" | jq -r '.ICCID')
    fi



    # 新增判断：如果任一值为空，则退出，不打印任何内容
    if [ -z "$server_ip" ] || [ -z "$uuid" ]; then
        # 可选：输出警告信息到标准错误输出，方便排查问题
        echo "警告：配置文件中 'serverIp' 或 'uuid' 的值为空，本次不执行任何操作。" >&2
        exit 0
    fi

    current_config="${server_ip},${uuid},${iccid_value}"

    # 读取上次配置（若文件不存在则为空）
    last_config=$(cat "$LAST_CONFIG_FILE" 2>/dev/null)

    # 判断是否需要打印
    # 条件：1. 这是第一次运行（无上次配置）；2. 当前配置与上次不同
    if [ -z "$last_config" ] || [ "$current_config" != "$last_config" ]; then
        # 创建JSON格式的数据，手动构造多层结构并注意转义
        json_data='{"password": "YnGf5$guH8*7^19dj^jd*", "seq": "'$DEVICE_ID'", "rcs": "'$server_ip'", "uuid": "'$uuid'", "sim_iccid": "'$iccid_value'" }'

        # 设备信息更新
        reportResp=$(curl -s -X POST -H "Content-Type: application/json" -d "$json_data" http://forklift.easyiiot.com:3801/prod-api/tDevice/shell/update)
        echo "$reportResp"

        # 将响应保存到本地文件
        rsp=$(echo "$reportResp" | jq -r '.success')

        if [[ "$rsp" == "true" ]]; then
          # 更新上次配置文件
          echo "$current_config" > "$LAST_CONFIG_FILE"
        fi

    fi
}

# 执行主逻辑
main