#!/bin/bash

seqPrefix="HK"
#seqPrefix="HR"

#infoResp=$(curl -s -X GET -H "Content-Type: application/json" http://192.168.100.1:55556/get_all_info/)
#
## 提取ICCID的值
#iccid_value=$(echo "$infoResp" | jq -r '.ICCID')
## 提取ICCID的值
##phoneNumber_value=$(echo "$infoResp" | jq -r '.PhoneNumber')
## 提取ICCID的值
#imei_value=$(echo "$infoResp" | jq -r '.IMEI')
#
#echo "iccid: $iccid_value"
##echo "phoneNumber: $phoneNumber_value"
#echo "imei: $imei_value"

# 获取MAC地址
mac_address=$(ip link show eth0 | awk '/ether/ {print $2}')

# 创建JSON格式的数据，手动构造多层结构并注意转义
#json_data='{"seqPrefix": "'$seqPrefix'", "mac": "'$mac_address'", "simIccid": "'$iccid_value'", "simImei": "'$imei_value'" }'
json_data='{"seqPrefix": "'$seqPrefix'", "mac": "'$mac_address'"}'

# 设备信息上报
reportResp=$(curl -s -X POST -H "Content-Type: application/json" -d "$json_data" http://forklift.easyiiot.com:3801/prod-api/tDevice/add)
echo "$reportResp"
# 将响应保存到本地文件
rsp=$(echo "$reportResp" | jq -r '.success')

if [[ "$rsp" == "true" ]]; then
  echo "$reportResp" | jq -r '.result' > device_info.json
fi



