import asyncio
import threading
import websockets
import json
import requests
from typing import Dict, Any

# HTTP接口地址
url = "http://127.0.0.1:5000/modbus/file"

# 全局变量（需线程安全访问）
global_has_play = False
has_play_lock = threading.Lock()

global_mp3_name = ""
mp3_name_lock = threading.Lock()

global_play_timeout = 0
play_timeout_lock = threading.Lock()

global_language = 'chinese'
language_lock = threading.Lock()

# MP3时长映射表 (保持不变)
chinese_mp3 = {
    "01.mp3": 94, "04.mp3": 4, "05.mp3": 2, "11.mp3": 3, "12.mp3": 3, "13.mp3": 3, "14.mp3": 7,
    "16.mp3": 10, "17.mp3": 9, "18.mp3": 5, "20.mp3": 4, "21.mp3": 4, "22.mp3": 4, "32.mp3": 7,
    "33.mp3": 6, "34.mp3": 7, "100.mp3": 6, "102.mp3": 6, "103.mp3": 7, "107.mp3": 9, "108.mp3": 8,
    "109.mp3": 14, "110.mp3": 5, "112.mp3": 9, "114.mp3": 3, "125.mp3": 6, "127.mp3": 15, "128.mp3": 7,
    "129.mp3": 6, "130.mp3": 7, "131.mp3": 6, "132.mp3": 6, "136.mp3": 5,
}

english_mp3 = {
    "01.mp3": 94, "04.mp3": 2, "05.mp3": 2, "11.mp3": 9, "12.mp3": 9, "17.mp3": 8, "21.mp3": 4,
    "22.mp3": 4, "32.mp3": 3, "33.mp3": 4, "34.mp3": 5, "100.mp3": 4, "102.mp3": 9, "103.mp3": 6,
    "107.mp3": 7, "108.mp3": 8, "109.mp3": 7, "110.mp3": 7, "112.mp3": 4, "114.mp3": 7, "125.mp3": 4,
    "127.mp3": 7, "128.mp3": 8, "129.mp3": 7, "130.mp3": 7, "131.mp3": 7, "132.mp3": 7, "136.mp3": 5,
}

# ------------------------------
# 全局变量操作函数（线程安全） - 保持不变
# ------------------------------
def set_global_has_play(new_value: bool, thread_name: str = "unknown"):
    global global_has_play
    with has_play_lock:
        global_has_play = new_value
        print(f"[{thread_name}] 设置播放状态: {global_has_play}")

def get_global_has_play() -> bool:
    with has_play_lock:
        return global_has_play

def set_global_mp3_name(new_value: str, thread_name: str = "unknown"):
    global global_mp3_name
    with mp3_name_lock:
        if global_mp3_name == '01.mp3' and new_value != '01.mp3' and new_value != '':
            set_global_play_timeout(0)
        global_mp3_name = new_value
        print(f"[{thread_name}] 设置MP3名称: {global_mp3_name}")

def get_global_mp3_name() -> str:
    with mp3_name_lock:
        return global_mp3_name

def set_global_play_timeout(new_value: int, thread_name: str = "unknown"):
    global global_play_timeout
    with play_timeout_lock:
        global_play_timeout = new_value
        print(f"[{thread_name}] 设置播放超时: {global_play_timeout}秒")

def get_global_play_timeout() -> int:
    with play_timeout_lock:
        return global_play_timeout

def set_global_language(new_value: str, thread_name: str = "unknown"):
    global global_language
    with language_lock:
        if new_value in ["chinese", "english"]:
            global_language = new_value
            print(f"[{thread_name}] 设置语言: {global_language}")
        else:
            print(f"[{thread_name}] 无效语言: {new_value}（保持{global_language}）")

def get_global_language() -> str:
    with language_lock:
        return global_language


# ------------------------------
# 业务逻辑函数
# ------------------------------
async def push_video(websocket, data: Dict[str, Any], file_name: str):
    set_global_has_play(True, "push_video")
    lang = get_global_language()
    duration = chinese_mp3.get(file_name) if lang == "chinese" else english_mp3.get(file_name)

    if duration:
        set_global_play_timeout(duration, "push_video")
        set_global_mp3_name(file_name, "push_video")
    else:
        set_global_play_timeout(10, "push_video")
        set_global_mp3_name(file_name, "push_video")

    json_str = json.dumps(data, ensure_ascii=False)
    await websocket.send(json_str)
    print(f"[push_video] 已发送数据: {json_str}")
    await asyncio.sleep(1)


async def check_play_timeout():
    while True:
        if get_global_has_play():
            while get_global_play_timeout() > 0:
                set_global_play_timeout(get_global_play_timeout() - 1, "check_play_timeout")
                await asyncio.sleep(1)
            set_global_has_play(False, "timeout_check")
            set_global_mp3_name("", "timeout_check")
        else:
            await asyncio.sleep(1)


# ------------------------------
# WebSocket处理函数 - 保持不变
# ------------------------------
async def handle_client(websocket):
    print(f"[客户端连接] 新客户端接入")
    send_task = asyncio.create_task(send_messages(websocket))
    try:
        async for message in websocket:
            print(f"[客户端消息] 收到: {message}")
            try:
                msg_data = json.loads(message)
                if "language" in msg_data:
                    set_global_language(msg_data["language"], "client_msg")
                    await websocket.send(json.dumps({"status": "ok", "msg": f"语言已切换为{get_global_language()}"}))
                else:
                    await websocket.send(json.dumps({"status": "ok", "msg": "消息已收到"}))
            except json.JSONDecodeError:
                await websocket.send(json.dumps({"status": "error", "msg": "无效JSON格式"}))

    except websockets.exceptions.ConnectionClosed:
        print(f"[客户端断开] 客户端连接关闭")
    finally:
        send_task.cancel()
        try:
            await send_task
        except asyncio.CancelledError:
            pass


async def send_messages(websocket):
    """循环从API获取数据并发送给客户端"""
    while True:
        try:
            # === Python 3.10 兼容和修复点 ===
            # run_in_executor 期望一个同步函数，我们使用 lambda 传递 requests.get
            api_call_task = asyncio.get_event_loop().run_in_executor(
                None, lambda: requests.get(url, timeout=3)
            )

            # 使用 asyncio.wait_for 实现超时
            try:
                response = await asyncio.wait_for(api_call_task, timeout=5)
            except asyncio.TimeoutError:
                print(f"[API错误] 请求超时")
                await asyncio.sleep(1)
                continue # 超时后跳过本次循环

            # 此时 response 是 requests.Response 对象
            response.raise_for_status()
            data = response.json()
            # === 修复点结束 ===

            # 提取文件名（处理可能的格式问题）
            file_name = data.get("fileName", [""])[0] if isinstance(data.get("fileName"), list) else str(
                data.get("fileName", ""))
            print(f"[API数据] fileName: {file_name}")

            # 业务逻辑判断
            if file_name == "00.mp3":
                await asyncio.sleep(1)
                continue

            if file_name == "01.mp3":
                if get_global_has_play():
                    await asyncio.sleep(1)
                    continue
                else:
                    await push_video(websocket, data, file_name)
                    continue

            if get_global_has_play() and get_global_mp3_name() != "01.mp3":
                await asyncio.sleep(1)
                continue

            await push_video(websocket, data, file_name)

        except requests.exceptions.RequestException as e:
            print(f"[API错误] 请求失败: {e}")
            await asyncio.sleep(1)
        except Exception as e:
            print(f"[发送错误] 未知错误: {e}")
            await asyncio.sleep(1)


# ------------------------------
# 主函数
# ------------------------------
async def main():
    asyncio.create_task(check_play_timeout())
    print(f"[系统启动] 播放超时检查任务已启动")

    async with websockets.serve(handle_client, "0.0.0.0", 8765):
        print(f"[系统启动] WebSocket服务器已启动 ws://0.0.0.0:8765")
        await asyncio.Future()


if __name__ == "__main__":
    asyncio.run(main())