# 8 人答辩分工建议（新项目版）

> 这是建议分工，姓名和学号待填；最终按组内真实情况调整。  
> 代码由实际开发同学完成，其他成员负责分析、验证、讲解和文档；**个人负责内容要真实，不要把没写的代码写成自己写的**。  
> 旧实验七的答辩分工、截图和例子不要直接使用。

## 分工总览

| 成员 | 负责模块 | 答辩时守什么 |
|---|---|---|
| 成员 1（组长/主讲） | 总览、选题价值、报告主线、8 人分工、结论与不足 | 为什么选、核心结论、怎么分工、项目边界 |
| 成员 2 | 技术栈、服务发布、WSDL/XSD、端点与六个操作 | 怎么启动、WSDL/XSD 关系、接口怎么定义 |
| 成员 3 | 请求封装与 HTTP 传输 | SOAP 报文、命名空间、POST、请求头、HTTP 状态 |
| 成员 4 | 服务端解析与 SOAP Fault | 怎么找方法、JAXB、参数校验、Fault 分类 |
| 成员 5 | 业务逻辑、H2 数据层、响应字段 | 数据表、事务、结果码、响应字段含义 |
| 成员 6 | SOAP 与 REST 对比 | 两种接口的区别、为什么项目里都有、适用场景 |
| 成员 7 | Web Service 与 MQTT 对比 | 请求-响应 vs 发布-订阅、QoS、为什么没做 MQTT |
| 成员 8 | 证据、图表、文档格式、个人 PDF 与打包 | 证据从哪来、三线表、格式、去 AI 痕迹 |

## 各模块要点

### 成员 1：总览与主讲

- 项目：智能家居设备控制平台，SOAP 给外部系统，REST 给浏览器看板，数据存 H2。
- 主线：一次 `SetDeviceState` 调用，从 WSDL/XSD → SOAP 请求 → HTTP → 服务端解析 → 业务处理 → 响应。
- 结论：Web Service 适合契约清晰、跨系统集成的请求-响应场景；MQTT 适合异步遥测；两者互补。
- 不足：演示级 H2、无鉴权/HTTPS、无 MQTT、设备状态是模拟的、无性能/自动化测试。
- 分工要讲真实：代码由谁做、文档由谁写、每个人负责哪块。

### 成员 2：技术栈与契约

- JDK 17 + Spring Boot 3.5.16 + Spring Web Services 4.1.4 + H2 + Maven。
- 端点 `http://localhost:8080/ws`，WSDL `http://localhost:8080/ws/smarthome.wsdl`。
- XSD 定义数据结构和请求/响应元素；WSDL 描述操作、消息和地址；本项目 WSDL 由 XSD 和配置生成。
- 六个操作：RegisterDevice、ReportStatus、QueryDevice、ListDevices、SetDeviceState、QueryCommandHistory。
- 代码：`WebServiceConfig`、`SmartHomeEndpoint`、`smarthome.xsd`。

### 成员 3：请求封装与 HTTP

- SOAP 1.1 结构：Envelope → Header/Body → `SetDeviceStateRequest` → `deviceId`、`powerOn`。
- 命名空间 `http://smarthome.iot/ws`；前缀 `ns`/`ns2` 只是缩写，URI 才决定含义。
- 传输：`POST /ws HTTP/1.1`，`Content-Type: text/xml; charset=utf-8`，`SOAPAction: ""`。
- HTTP 200 只代表传输成功，不代表业务成功。
- 证据：[04 请求](../evidence/soap/04_set_device_state_request.xml)、[HTTP 成功头](../evidence/http/success_headers.txt)。

### 成员 4：服务端解析与 SOAP Fault

- Tomcat → `MessageDispatcherServlet` → 解析 SOAP → 按 namespace + localPart 找 `@PayloadRoot`。
- `SetDeviceStateRequest` 命中 `SmartHomeEndpoint.setDeviceState()`；JAXB 把 XML 转 Java 对象。
- 空 `deviceId` 触发 `InvalidParameterException`，其 `@SoapFault` 转成 HTTP 500 + `SOAP-ENV:Client` Fault。
- 证据：[10 SOAP Fault](../evidence/soap/10_invalid_device_id_response.xml)。

### 成员 5：业务与数据层

- `DeviceService.setDeviceState()`：查设备 → 判断在线 → 更新 `powerOn` → 写 `command_history`。
- H2 表：`devices`、`command_history`；JPA Repository 负责增删改查；`@Transactional` 保证一致性。
- 成功响应字段：code、message、deviceId、powerOn、timestamp。
- 业务失败：`DEVICE_OFFLINE`、`DEVICE_NOT_FOUND`，HTTP 仍是 200。
- 证据：[04 响应](../evidence/soap/04_set_device_state_response.xml)、[08](../evidence/soap/08_offline_device_response.xml)、[09](../evidence/soap/09_device_not_found_response.xml)。

### 成员 6：SOAP 与 REST

- 项目同时有两条路：SOAP `/ws`（XML、契约严格）和 REST `/api/devices`（JSON、浏览器用）。
- 两者共用 `DeviceService` 和 H2，所以 SOAP 改了状态，前端刷新也能看到。
- SOAP：契约/WSDL、XML、通常 POST、WS-* 安全扩展；REST：URL + HTTP 方法 + 状态码、JSON、轻量。
- 选择：设备/系统集成用 SOAP，网页/移动端看板用 REST；不是谁替代谁。

### 成员 7：Web Service 与 MQTT

- Web Service：请求-响应、同步、调用方主动；适合查询、控制、配置。
- MQTT：发布/订阅、异步、Broker 转发、QoS 0/1/2；适合持续遥测、事件推送、多订阅方。
- 本项目没有实现 MQTT；报告只做对比。后续可以把设备遥测走 MQTT，控制/查询保留 SOAP/REST。

### 成员 8：证据、图表与文档

- 真实证据：`evidence/soap/` 下 01～10 的请求/响应、`evidence/http/` 的 HTTP 头、`evidence/frontend.png`、`evidence/wsdl.png`。
- 图表：六操作表、字段表、成功/失败矩阵、SOAP/REST 对比表、Web Service/MQTT 对比表；用三线表。
- 格式：3000～4000 字、封面/成绩评定表/分工表/目录/页码、参考文献、段前空两格、去掉 AI 痕迹。
- 个人 PDF：封皮不同、加“个人负责内容”、按老师命名规则；组长收齐打包。
- 注意：`evidence/server.log` 含本机路径，不提交到公开仓库；旧实验七截图不要混用。

## 5～8 分钟主讲节奏

- 0:00～0:30：题目、为什么选这个项目、核心价值；
- 0:30～1:30：8 人分工（投屏分工表，讲清每人负责哪块）；
- 1:30～4:30：主线流程 + 一次真实 SOAP 调用（WSDL、请求、HTTP、服务端、响应）；
- 4:30～6:00：SOAP/REST 对比 + Web Service/MQTT 对比；
- 6:00～7:00：结论、不足与改进方向。

## 常见问题与回答要点

1. **这个项目做什么？** 智能家居设备控制平台：SOAP 对外注册/查询/控制，REST 给浏览器看板，数据存 H2。
2. **一次调用经过哪几步？** 客户端拼 XML → HTTP POST `/ws` → MessageDispatcherServlet → `@PayloadRoot` → JAXB → DeviceService → Repository → H2 → 响应对象 → XML。
3. **WSDL 和 XSD 是什么关系？** XSD 定义数据结构；WSDL 描述操作、消息和地址；本项目 WSDL 由 XSD 和配置生成。
4. **服务端怎么知道调用哪个方法？** 按 XML 的命名空间和请求元素名匹配 `@PayloadRoot`，不是按 URL 路径。
5. **成功和失败怎么判断？** HTTP 200 且 `code=OK` 是成功；业务失败也是 200，但 `code` 是 `DEVICE_OFFLINE` 等；协议错误是 HTTP 500 + SOAP Fault。
6. **为什么 HTTP 200 还可能失败？** HTTP 只表示传输成功；业务结果在 SOAP Body 的 `code` 里。
7. **为什么空 deviceId 是 SOAP Fault，离线只是业务错误？** 空 deviceId 是请求格式/必填参数不合法（客户端错误）；离线是业务状态，方法正常执行并返回业务结果。
8. **为什么既有 SOAP 又有 REST？** SOAP 契约严格，适合设备/系统集成；REST + JSON 轻量，适合浏览器看板；两者共用业务层。
9. **为什么没有 MQTT？** 本项目聚焦请求-响应控制/查询；MQTT 用于异步遥测，报告做对比，后续可扩展。
10. **数据存在哪？** H2 文件数据库 `data/smarthome.mv.db`；表 `devices`、`command_history`；换 MySQL 主要是改数据源。
11. **为什么用 Spring Web Services，不用旧实验的 JAX-WS？** 这是新项目，采用 JDK 17 + Spring Boot + Spring-WS 契约优先；SOAP/WSDL 是标准协议，框架只是实现方式。旧实验只是前期参考。
12. **客户端怎么来的？** 演示客户端是 PowerShell/curl 直接构造 SOAP 1.1 请求，重点展示原始报文；WSDL 仍可被 wsimport/wsdl2java 等工具消费。

## 现场演示顺序

1. 启动服务，打开 `http://localhost:8080/` 看前端；
2. 打开 WSDL `http://localhost:8080/ws/smarthome.wsdl`；
3. 运行 `./scripts/soap-demo.ps1` 或 curl，展示 04 成功响应；
4. 展示 08 离线业务失败（HTTP 200 + `DEVICE_OFFLINE`）；
5. 展示 10 空 deviceId 的 SOAP Fault（HTTP 500 + `SOAP-ENV:Client`）。

> 注意：`soap-demo.ps1` 需要 PowerShell 7；没有 PowerShell 7 时用 curl 或 SoapUI 演示同样的请求。

## 组员和 AI 使用提醒

- AI 可以帮读代码、整理报告、准备问答，但每个结论都要回到真实文件/证据核对；
- 不要让 AI 编造截图、日志、测试结果或“已实现 MQTT/鉴权”；
- 最终报告按老师要求去掉 AI 痕迹；
- 答辩前每个人至少自己运行一次，或核对一段真实报文。
