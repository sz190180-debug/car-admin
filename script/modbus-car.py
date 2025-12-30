import threading
import time
import json
from flask import Flask, jsonify
from pymodbus.client import ModbusTcpClient

MODBUS_IP = "192.168.100.150"
MODBUS_PORT = 502
REG_START = 705
REG_COUNT = 3

FILE_PATH = "/home/fr1511b/hontai/lxbackend/front-dist-simple/report/device_info.json"

client = ModbusTcpClient(MODBUS_IP, port=MODBUS_PORT)
client_lock = threading.Lock()
connected = False


def get_filename(motion_info, module, code):
    # 场景1：[4707]code为0或空时，查询[4705]运行信息
    motion_info_map = {
        0: ['01.mp3'],
        1: ['11.mp3'],
        2: ['12.mp3'],
        7: ['14.mp3'],
        6: ['18.mp3'],
    }

    # 场景2：[4707]code非0时，查询[4706]module和[4707]code的组合
    module_code_map = {
        (1, 1): ['04.mp3'],
        (1, 2): ['05.mp3'],
        (118, 1): ['17.mp3'],
        (350, 1): ['21.mp3'],
        (350, 2): ['22.mp3'],
        (83, 1): ['32.mp3'],
        (83, 2): ['33.mp3'],
        (88, 1): ['34.mp3'],
        (71, 1): ['100.mp3'],
        (5, 3): ['102.mp3'],
        (312, 3): ['102.mp3'],
        (5, '4~135'): ['103.mp3'],
        (312, '4~135'): ['103.mp3'],
        ('8~21', 1): ['103.mp3'],
        ('8~21', 2): ['103.mp3'],
        ('8~21', 3): ['103.mp3'],
        ('8~21', 4): ['103.mp3'],
        ('8~21', 5): ['103.mp3'],
        (4, 7): ['103.mp3'],
        (4, 8): ['103.mp3'],
        (3, 3): ['103.mp3'],
        (116, 1): ['107.mp3'],
        (110, '1~5'): ['108.mp3'],
        (6, '1~4'): ['109.mp3'],
        (80, 2): ['109.mp3'],
        (80, 3): ['109.mp3'],
        (4, 6): ['110.mp3'],
        (120, 1): ['112.mp3'],
        (119, 1): ['114.mp3'],
        (4, 2): ['125.mp3'],
        (4, 5): ['125.mp3'],
        (2, 4): ['127.MP3'],
        (180, 1): ['128.mp3'],
        (4, 3): ['129.MP3'],
        (191, 1): ['129.MP3'],
        (192, 1): ['130.MP3'],
        (310, 1): ['131.MP3'],
        (311, 1): ['132.mp3'],
        (4, 4): ['132.mp3'],
        (4, 1): ['136.mp3'],
    }

    # 1. 优先处理 [4707]code 为 0 或 None 的场景
    if code in (0,9999, None):
        if module == 9999 and code == 9999 and motion_info == 0:
            filenames = '00.mp3'
        else:
            # 直接查询 motion_info_map
            filenames = motion_info_map.get(motion_info, [])

    else:
        # 2. [4707]code 非 0，进入 module 和 code 的组合查询
        # 2.1. 尝试精确匹配 (module, code)
        filenames = module_code_map.get((module, code), [])

        # 2.2. 如果精确匹配失败，检查是否需要进行范围匹配
        if not filenames:
            # 遍历所有键，寻找可能的范围匹配规则
            for (key_module, key_code), value_filenames in module_code_map.items():
                # 检查键中的 module 是否是一个范围字符串，例如 '8~21'
                if isinstance(key_module, str) and '~' in key_module:
                    try:
                        # 解析范围的起始和结束值
                        range_start, range_end = map(int, key_module.split('~'))
                        # 检查传入的 module 是否在这个范围内，并且 code 也匹配
                        if range_start <= module <= range_end and key_code == code:
                            filenames = value_filenames
                            break  # 找到第一个匹配的范围规则后即可退出循环
                    except (ValueError, TypeError):
                        # 如果范围字符串格式不正确或 module 不是数字，跳过此规则
                        continue

                # 检查键中的 code 是否是一个范围字符串，例如 '1~5'
                if isinstance(key_code, str) and '~' in key_code:
                    try:
                        # 解析范围的起始和结束值
                        range_start, range_end = map(int, key_code.split('~'))
                        # 检查传入的 code 是否在这个范围内，并且 module 也匹配
                        if range_start <= code <= range_end and key_module == module:
                            filenames = value_filenames
                            break  # 找到第一个匹配的范围规则后即可退出循环
                    except (ValueError, TypeError):
                        # 如果范围字符串格式不正确或 code 不是数字，跳过此规则
                        continue

    # 3. 如果所有查询都失败，返回默认的 '00.mp3'
    return filenames if filenames else ['00.mp3']

    # # 根据[4707]code的值选择查询逻辑
    # if code in (0, 9999, None):
    #     # 查询[4705]运行信息
    #     filenames = motion_info_map.get(motion_info, [])
    # else:
    #     # 查询[4706]module和[4707]code的组合
    #     filenames = module_code_map.get((module, code), [])
    #
    # # 未找到匹配时返回00.mp3
    # return filenames if filenames else ['00.mp3']

# ================================
# 读取寄存器（自动适配所有 pymodbus 版本）
# ================================
def read_registers_compat():
    try:
        return client.read_holding_registers(address=REG_START, count=REG_COUNT)
    except TypeError:
        pass
    except Exception as e:
        print(f"⚠ read failed: {e}")
        return None


# ================================
# 自动重连线程
# ================================
def modbus_reconnect_loop():
    global connected
    while True:
        if not client.connect():
            print("❌ Modbus 连接失败，5 秒后重试...")
            connected = False
            time.sleep(5)
            continue

        print("✅ Modbus 连接成功！")
        connected = True

        # 进入心跳循环
        while True:
            try:
                test = read_registers_compat()
                if test is None:
                    print("⚠ 心跳失败，Modbus 已断开，准备重连...")
                    connected = False
                    client.close()
                    break

                time.sleep(2)

            except Exception as e:
                print(f"⚠ Modbus 异常：{e}")
                connected = False
                client.close()
                break


threading.Thread(target=modbus_reconnect_loop, daemon=True).start()


# ================================
# Flask API
# ================================
app = Flask(__name__)

@app.get("/modbus/read")
def read_registers():
    if not connected:
        return jsonify({"success": False, "msg": "Modbus 未连接"}), 500

    with client_lock:
        result = read_registers_compat()

    if not result or not hasattr(result, "registers"):
        return jsonify({"success": False, "msg": "读取失败"}), 500

    data = result.registers

    # 如果只有 1 个值，则补齐
    while len(data) < 3:
        data.append(0)

    motion, module, code = data[:3]

    return jsonify({
        "success": True,
        "code705": motion,
        "code706": module,
        "code707": code
    })

@app.get("/modbus/file")
def read_file():
    if not connected:
        return jsonify({"success": False, "msg": "Modbus 未连接"}), 500

    with client_lock:
        result = read_registers_compat()

    if not result or not hasattr(result, "registers"):
        return jsonify({"success": False, "msg": "读取失败"}), 500

    data = result.registers

    # 如果只有 1 个值，则补齐
    while len(data) < 3:
        data.append(0)

    motion, module, code = data[:3]

    fileName = get_filename(motion, module, code)

    return jsonify({
        "success": True,
        "fileName": fileName
    })


@app.get("/")
def home():
    return "Modbus service running"


@app.route("/readSeq", methods=["GET"])
def read_file_json():
    try:
        with open(FILE_PATH, "r", encoding="utf-8") as f:
            content = f.read()

        # 自动解析 JSON
        data = json.loads(content)

        # 读取 deviceId
        seq = data.get("seq", None)

        return jsonify({
            "path": FILE_PATH,
            "seq": seq,
            "fullData": data
        })

    except FileNotFoundError:
        return jsonify({"error": f"File not found: {FILE_PATH}"}), 404

    except json.JSONDecodeError:
        return jsonify({"error": "File is not valid JSON"}), 400

    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == "__main__":
    print("🚀 启动带自动重连的 Modbus API 服务...")
    app.run(host="0.0.0.0", port=5000)