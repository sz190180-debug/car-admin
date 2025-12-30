#!/bin/bash

# 设置变量
SERVER_IP="forklift.easyiiot.com"
API_URL_BASE="http://${SERVER_IP}:3801"  # API基础URL
DEVICE_INFO_FILE="device_info.json"  # 设备信息文件路径
OUTPUT_DIR="./downloaded_files"  # 下载文件的目录
RETRY_DELAY=60
CONFIG_FILE="/home/fr1511b/hontai/params/config_site.ini"

# 创建输出目录（如果不存在）
mkdir -p ${OUTPUT_DIR}

# 读取device_info.json文件中的必要信息
DEVICE_ID=$(jq -r '.seq' "$DEVICE_INFO_FILE")
FILE_NAME=$(jq -r '.mac' "$DEVICE_INFO_FILE" | tr '[:lower:]' '[:upper:]' | tr -d ':')
LOCAL_IP=$(jq -r '.ip' "$DEVICE_INFO_FILE" | tr '[:lower:]' '[:upper:]' | tr -d ':')

# 构建完整的API URL
API_URL="${API_URL_BASE}/prod-api/tDevice/vpnCert?seq=${DEVICE_ID}"
echo "完整的API URL: ${API_URL}"

# 定义ZIP文件路径
ZIP_FILE="${OUTPUT_DIR}/${FILE_NAME}-bundle.tar.gz"

if [ ! -f "$ZIP_FILE" ]; then
    echo "文件不存在，开始下载..."

    # 无限循环，直到成功
    while true; do
        # 1. 下载文件
        if ! curl -s -X GET "$API_URL" -o "$ZIP_FILE"; then
            echo "文件下载失败，正在重试..."
            rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
            sleep $RETRY_DELAY
            continue
        fi

        # 2. 检查并解压文件
        if file "$ZIP_FILE" | grep -q 'gzip compressed data'; then
            if ! tar zxf "$ZIP_FILE" -C "$OUTPUT_DIR"; then
                echo "文件解压失败，正在重试..."
                rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
                sleep $RETRY_DELAY
                continue
            fi
        else
            echo "下载的文件不是有效的ZIP文件，正在重试..."
            rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
            sleep $RETRY_DELAY
            continue
        fi

        # 3. 修改配置文件
        if ! sed -i "/^\[MiddleLayer\]$/,/^\[/ s/^localIp=.*/localIp=$LOCAL_IP/" "$CONFIG_FILE"; then
            echo "修改配置文件失败，正在重试..."
            rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
            sleep $RETRY_DELAY
            continue
        fi

        # 4. 复制文件
        if ! cp -r /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/* /etc/openvpn/; then
            echo "复制文件失败，正在重试..."
            rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
            sleep $RETRY_DELAY
            continue
        fi

        # 5. 重启服务
        if ! sudo systemctl restart openvpn@client; then
            echo "重启OpenVPN服务失败，正在重试..."
            rm -rf /home/fr1511b/hontai/lxbackend/front-dist-simple/report/downloaded_files/*
            sleep $RETRY_DELAY
            continue
        fi

        # 如果所有命令都成功执行，则跳出循环
        echo "所有操作成功完成！"
        break
    done
else
    echo "文件已存在，无需下载"
fi

