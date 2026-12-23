# SOAP 取证文件索引

生成时间：2026-12-22 20:27（服务启动后清空 data 目录重新生成）

生成方式：在项目根目录执行 `./scripts/soap-demo.ps1`。

## 文件与结果

| 文件前缀 | 调用 | HTTP | 结果 |
|---|---|---|---|
| `00_smarthome` | 获取 WSDL | 200 | 包含 6 个操作 |
| `01_register_device` | RegisterDevice(light-002) | 200 | OK |
| `02_duplicate_device` | 重复注册 light-002 | 200 | DUPLICATE_DEVICE |
| `03_report_status` | ReportStatus(light-002, online=true) | 200 | OK |
| `04_set_device_state` | SetDeviceState(light-002, powerOn=true) | 200 | OK（报告主线建议使用） |
| `05_query_device` | QueryDevice(light-002) | 200 | OK |
| `06_list_devices` | ListDevices | 200 | OK，4 台设备 |
| `07_query_history` | QueryCommandHistory(light-002, limit=10) | 200 | OK |
| `08_offline_device` | 控制离线设备 socket-001 | 200 | DEVICE_OFFLINE（业务失败） |
| `09_device_not_found` | 控制不存在设备 ghost-001 | 200 | DEVICE_NOT_FOUND（业务失败） |
| `10_invalid_device_id` | deviceId 为空 | 500 | SOAP Fault，faultcode=SOAP-ENV:Client |

## 服务端日志

`evidence/server.log` 包含：

- `[SOAP服务]` 业务日志：注册、上报、控制、查询、历史；
- `PayloadLoggingInterceptor` 的请求/响应 payload 日志；
- 业务失败与 SOAP Fault 对应的服务端记录。

> `evidence/server.log` 含本机路径和用户名，默认被 `.gitignore` 的 `*.log` 规则忽略，不会提交到仓库；需要时在本地运行 `scripts/soap-demo.ps1` 重新生成。

## 页面截图

`evidence/frontend.png`：服务运行时的前端看板截图，可以看到 4 台设备（其中 `light-002` 由 SOAP 注册并控制为开启，`socket-001` 离线）。

`evidence/wsdl.png`：浏览器访问 WSDL 的截图，显示 WSDL 内嵌的 XSD 类型定义。

## HTTP 传输证据

`evidence/http/` 使用系统 `curl -v` 抓取：

- `success_headers.txt`：`POST /ws HTTP/1.1`、`Content-Type: text/xml; charset=utf-8`、`SOAPAction: ""`、HTTP 200；
- `success_response.xml`：对应的 `QueryDeviceResponse` 响应体；
- `fault_headers.txt`：空 `deviceId` 请求的 HTTP 500 响应头；
- `fault_response.xml`：SOAP Fault 响应体。

## 说明

- 所有请求均为真实 SOAP 1.1 请求，`Content-Type: text/xml; charset=utf-8`；
- 每次调用保存了原始请求和原始响应 XML；
- `08`、`09` 是业务失败，HTTP 状态仍为 200；
- `10` 是协议级参数错误，HTTP 状态为 500，响应为 SOAP Fault；
- 若要重复执行 `01`，需要先清空项目 `data` 目录并重启服务，否则会得到 `DUPLICATE_DEVICE`。
