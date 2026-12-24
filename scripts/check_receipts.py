"""验证服务端回执协议。使用独立测试设备，可用 SMART_HOME_URL 指向测试库。"""
import os
from uuid import uuid4
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from xml.etree import ElementTree as ET
from device_simulator import call

base = os.environ.get("SMART_HOME_URL", "http://127.0.0.1:8080").rstrip("/")
device = "qa-" + uuid4().hex[:12]
root = base + "/api/devices"
channel = base + "/api/simulator/" + device


def check(ok, title):
    if not ok:
        raise AssertionError(title)
    print("PASS", title)


def rejected(url, body, code):
    try:
        call(url, body)
    except HTTPError as exc:
        return exc.code == code
    return False


def issue(value):
    xml = f'''<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" xmlns:d="http://smarthome.iot/ws">
    <s:Body><d:SetDeviceStateRequest><d:deviceId>{device}</d:deviceId><d:powerOn>{str(value).lower()}</d:powerOn>
    </d:SetDeviceStateRequest></s:Body></s:Envelope>'''
    req = Request(base + "/ws", data=xml.encode(), headers={"Content-Type": "text/xml;charset=utf-8"})
    with urlopen(req, timeout=5) as response:
        return ET.fromstring(response.read()).findtext(".//{http://smarthome.iot/ws}code")


if __name__ == "__main__":
    for key in (device, device + "-other"):
        call(root, {"deviceId": key, "type": "sim-light"})
    check(issue(True) == "DEVICE_OFFLINE", "offline refusal")
    call(channel + "/poll", {})
    check(issue(True) == "PENDING" and issue(False) == "PENDING", "SOAP commands queued")
    first = call(channel + "/poll", {})
    ack = "/commands/" + str(first["commandId"]) + "/ack"
    check(first["powerOn"] and call(channel + "/poll", {}) == first, "FIFO and redelivery")
    check(not call(root + "/" + device)["device"]["powerOn"], "confirmed state unchanged before receipt")
    check(rejected(channel + "-other" + ack, {"powerOn": True}, 404), "cross-device receipt rejected")
    check(rejected(channel + ack, {"powerOn": False}, 409), "wrong state rejected")
    call(channel + ack, {"powerOn": True})
    second = call(channel + "/poll", {})
    check(not second["powerOn"] and second["commandId"] > first["commandId"], "next queued command")
    call(channel + "/commands/" + str(second["commandId"]) + "/ack", {"powerOn": False})
    call(channel + ack, {"powerOn": True})
    check(not call(root + "/" + device)["device"]["powerOn"], "duplicate receipt cannot roll state back")
    check(call(channel + "/poll", {})["commandId"] is None, "queue drained")
    history = call(root + "/" + device + "/history")["commands"]
    check([c["resultCode"] for c in history[:2]] == ["OK", "OK"], "both receipts persisted")
