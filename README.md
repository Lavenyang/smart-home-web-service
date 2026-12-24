# 智能家居设备控制 Web Service

第 12 题课程设计的新建实战演示项目，与前期实验七无关。

## 技术栈

- JDK 17
- Spring Boot 3.5.16
- Spring Web Services 4.1.4（SOAP 1.1，契约优先，XSD/WSDL）
- H2 文件数据库 + Spring Data JPA
- 原生 HTML/CSS/JS 最小页面
- Python 3（仅独立模拟台灯使用，标准库）
- Maven 3.9+（修改源码时使用；共享版直接运行不需要）

## 运行

第一次运行先看 [队员先看.txt](队员先看.txt)。

### 直接运行共享版（组员推荐）

1. 安装 JDK 17 或 21；
2. 双击根目录的 `启动智能家居服务.cmd`，直到窗口出现 `Started SmarthomeWsApplication`；
3. 浏览器打开 `http://127.0.0.1:8080/`；
4. 演示独立模拟台灯时：安装 Python 3，再双击 `启动设备模拟器.cmd`。

共享版已包含 `target` 下预打包的 jar，直接运行不需要 Maven；首次启动会在本地生成 `data` 目录。

GitHub 仓库只包含源码、文档和证据，不包含 `target/` 和 `data/`；如果从 GitHub 克隆，请按下一节用 Maven 重新构建。共享版压缩包才带 `target` 预打包 jar。

### 修改源码后重新构建

需要 JDK 17 + Maven 3.9+：

```powershell
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/smarthome-ws-0.0.1-SNAPSHOT.jar
```

Maven 没加入 PATH 时，直接用你本机 Maven 的绝对路径即可。

## 访问地址

| 用途 | 地址 |
|---|---|
| 前端看板 | `http://localhost:8080/` |
| SOAP WSDL | `http://localhost:8080/ws/smarthome.wsdl` |
| SOAP 端点 | `http://localhost:8080/ws` |
| REST 设备接口 | `http://localhost:8080/api/devices` |
| H2 控制台 | `http://localhost:8080/h2-console`（JDBC URL：`jdbc:h2:file:./data/smarthome`，用户 `sa`，空密码） |

## SOAP 接口

| WSDL 操作 | 请求元素 | 主要请求参数 | 响应元素 |
|---|---|---|---|
| `RegisterDevice` | `RegisterDeviceRequest` | deviceId, name, type, location | `RegisterDeviceResponse` |
| `ReportStatus` | `ReportStatusRequest` | deviceId, online, powerOn | `ReportStatusResponse` |
| `QueryDevice` | `QueryDeviceRequest` | deviceId | `QueryDeviceResponse` |
| `ListDevices` | `ListDevicesRequest` | 无 | `ListDevicesResponse` |
| `SetDeviceState` | `SetDeviceStateRequest` | deviceId, powerOn | `SetDeviceStateResponse` |
| `QueryCommandHistory` | `QueryCommandHistoryRequest` | deviceId, limit | `QueryCommandHistoryResponse` |

业务结果码：`OK`、`DUPLICATE_DEVICE`、`DEVICE_NOT_FOUND`、`DEVICE_OFFLINE`、`INVALID_PARAMETER`、`PENDING`、`SIMULATOR_MANAGED`。

- `PENDING`：模拟台灯的命令已入队，等待 `poll/ack`，不是最终成功；
- `SIMULATOR_MANAGED`：模拟台灯的状态由独立模拟器管理，SOAP `ReportStatus` 不覆盖它。

业务失败返回 HTTP 200 和正常 SOAP 响应；空 `deviceId` 等协议级参数错误返回 HTTP 500 和 `SOAP-ENV:Client` Fault。

## 演示与取证

```powershell
Set-Location '<项目根目录>'
./scripts/soap-demo.ps1
```

脚本会依次生成：

- `evidence/soap/00_smarthome.wsdl.xml`：WSDL；
- `evidence/soap/01_...` 至 `10_...`：真实 SOAP 请求与响应；
- `evidence/server.log`：服务端日志（含 SOAP payload 日志和业务日志；含本机路径，默认不提交）。
- `evidence/frontend.png`：运行中的前端页面截图。
- `evidence/wsdl.png`：运行中的 WSDL 页面截图。
- `evidence/http/`：curl 抓取的真实 HTTP 请求头/响应头与响应体。

证据索引见 `evidence/soap/README.md`。

模拟台灯/回执的协议验收：安装 Python 3 后运行 `py -3 scripts/check_receipts.py`；它使用唯一测试设备 ID，记录会留在该服务数据库中。

需要干净的演示数据时：先停止服务，删除项目下的 `data` 目录，再重新启动；服务会重新写入 3 台种子设备（`light-001`、`ac-001`、`socket-001`）。

## 数据流

```text
SOAP 客户端 / curl / PowerShell
        │ SOAP 1.1 over HTTP POST
        ▼
Spring-WS MessageDispatcherServlet（/ws/*）
        │ 按 namespace + localPart 映射
        ▼
SmartHomeEndpoint → DeviceService → H2
        │
        ▼
SOAP 响应（业务结果码 / SOAP Fault）

浏览器前端 → REST Controller → DeviceService → H2

独立模拟台灯（Python）
        │ REST /api/simulator/{id}/poll、/ack
        ▼
SimulatorController → DeviceService → H2
```

## 项目文档

课程设计后续材料见 [docs/](docs/README.md)：

- [报告大纲](docs/report-outline.md)
- [8 人技术任务与验收分工](docs/defense-division.md)
- [后续待办与提交清单](docs/todo.md)
- [项目讲解与答辩速查](docs/project-guide.md)

## 当前范围

- 数据保存在 H2 文件数据库，服务重启后保留；
- 独立模拟台灯是软件模拟，不是真实硬件；
- 未实现鉴权、MQTT、生产级监控；这些可以作为后续扩展。

## 独立模拟台灯与八人验收
服务启动后，在项目目录运行 `py -3 scripts/device_simulator.py`，也可双击“启动设备模拟器.cmd”。看板控制模拟台灯时先返回 PENDING，独立进程执行并确认后更新实际开关和命令历史；超过 15 秒没有轮询会判离线。协议验收运行 `py -3 scripts/check_receipts.py`。详见 [八人技术任务、验收与演示步骤](docs/defense-division.md)。
