# 智能家居设备控制 Web Service

第 12 题课程设计的新建实战演示项目，与前期实验七无关。

## 技术栈

- JDK 17
- Spring Boot 3.5.16
- Spring Web Services 4.1.4（SOAP 1.1，契约优先，XSD/WSDL）
- H2 文件数据库 + Spring Data JPA
- 原生 HTML/CSS/JS 最小页面
- Maven 3.9+（本机在 `tools/apache-maven-3.9.9`）

## 运行

环境要求：JDK 17、Maven 3.9+。

```powershell
# 按自己的环境替换 JDK/Maven 路径
$env:JAVA_HOME = '<你的 JDK 17 路径>'
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/smarthome-ws-0.0.1-SNAPSHOT.jar
```

本机开发环境使用的是 `D:\jdk-17.0.11` 和 `D:\iot-final-ws12\tools\apache-maven-3.9.9`；如果 Maven 没加到 PATH，直接用绝对路径调用 `mvn.cmd` 即可。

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

业务结果码：`OK`、`DUPLICATE_DEVICE`、`DEVICE_NOT_FOUND`、`DEVICE_OFFLINE`、`INVALID_PARAMETER`。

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
```

## 项目文档

课程设计后续材料见 [docs/](docs/README.md)：

- [报告大纲](docs/report-outline.md)
- [8 人答辩分工建议](docs/defense-division.md)
- [后续待办与提交清单](docs/todo.md)
- [项目讲解与答辩速查](docs/project-guide.md)

## 当前范围

- 数据保存在 H2 文件数据库，服务重启后保留；
- 未实现鉴权、MQTT、生产级监控；这些可以作为后续扩展。
