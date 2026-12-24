"""独立模拟灯。仅使用 Python 标准库，Ctrl+C 退出。"""
import argparse
import json
import time
from urllib.error import HTTPError, URLError
from urllib.parse import quote
from urllib.request import Request, urlopen


def call(url, payload=None):
    data = None if payload is None else json.dumps(payload).encode()
    request = Request(url, data=data, headers={"Content-Type": "application/json"})
    with urlopen(request, timeout=5) as response:
        body = response.read()
        return json.loads(body) if body else None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--server", default="http://127.0.0.1:8080")
    parser.add_argument("--id", default="sim-lamp-01")
    parser.add_argument("--delay", type=float, default=2, help="模拟执行时间（0～8 秒）")
    args = parser.parse_args()
    if not 0 <= args.delay <= 8:
        parser.error("delay 必须在 0～8 秒之间")
    base = args.server.rstrip("/")
    device = quote(args.id, safe="")
    channel = f"{base}/api/simulator/{device}"
    result = call(base + "/api/devices", {"deviceId": args.id, "name": "模拟台灯",
                  "type": "sim-light", "location": "中间件实验台"})
    if result["code"] not in ("OK", "DUPLICATE_DEVICE"):
        raise SystemExit(result["message"])
    info = call(f"{base}/api/devices/{device}")["device"]
    if info["type"] != "sim-light":
        raise SystemExit("这个 ID 已用于其他类型的设备，请换一个 ID。")
    power = info["powerOn"]
    print(f"{args.id} 已启动，初始开关={power}。等待平台命令，Ctrl+C 退出。", flush=True)
    while True:
        try:
            work = call(channel + "/poll", {})
            number = work["commandId"]
            if number is not None:
                print(f"收到 #{number}，目标开关={work['powerOn']}", flush=True)
                time.sleep(args.delay)
                power = work["powerOn"]
                call(f"{channel}/commands/{number}/ack", {"powerOn": power})
                print(f"已执行并确认 #{number}，本地开关={power}", flush=True)
        except HTTPError as exc:
            if exc.code < 500:
                raise SystemExit(f"服务拒绝请求：HTTP {exc.code}") from exc
            print(f"服务暂不可用：{exc}", flush=True)
        except (URLError, TimeoutError, ConnectionError) as exc:
            print(f"连接中断，将重试：{exc}", flush=True)
        time.sleep(1)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("设备已停止。")
