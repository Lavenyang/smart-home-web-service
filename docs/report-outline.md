# 第 12 题课程设计报告大纲（新项目版）

**题目：** Web Service 数据交互流程分析报告  
**项目案例：** 智能家居设备控制 Web Service（本仓库项目）  
**目标：** 正文 3000～4000 字，冲 90 分以上。

> 说明：本大纲按新项目编写；旧实验七的 JAX-WS/JDK 8 写法、旧接口和旧截图不要作为主线。报告要分析的是“一次真实 Web Service 调用”，不是写 Spring Boot 开发教程。

> 当前共享版包含两条控制路径：普通设备（如 `light-002`）由 SOAP 同步写状态；`sim-light` 模拟台灯通过 REST `poll/ack` 异步确认。报告主线仍使用 04 的普通设备同步调用，模拟台灯作为第 6 章的扩展或组内技术验收内容，不要把它写成主线。

## 一、报告主线

选取本仓库的一次真实调用：

- 操作：`SetDeviceState`
- 参数：`deviceId = light-002`，`powerOn = true`
- 入口：`POST /ws`
- 证据：[04 请求](../evidence/soap/04_set_device_state_request.xml)、[04 响应](../evidence/soap/04_set_device_state_response.xml)
- 关联证据：[HTTP 成功头](../evidence/http/success_headers.txt)、服务端日志（本机 `evidence/server.log`，不提交到公开仓库）

选择它的原因：请求有明确参数，响应有明确字段；能同时展示 SOAP 1.1、HTTP、服务端解析、业务处理、数据库写入和响应返回；失败案例也能用同一操作覆盖。

- 模拟台灯扩展：`sim-light` 设备通过独立 Python 进程轮询；`SetDeviceState` 先返回 `PENDING`，模拟器 `poll/ack` 后历史变成 `OK`；15 秒无轮询判离线。建议放在第 6 章扩展，详见 [defense-division.md](defense-division.md)、[device_simulator.py](../scripts/device_simulator.py) 和 [check_receipts.py](../scripts/check_receipts.py)。

## 二、章节结构（建议字数）

| 章节 | 写什么 | 建议字数 |
|---|---|---|
| 1 引言 | 物联网中间件背景、Web Service 的价值、为什么选智能家居设备控制案例 | 300 |
| 2 相关概念 | Web Service 三角色、SOAP、XML、HTTP、WSDL、XSD、REST、MQTT | 550 |
| 3 一次调用的完整流程（重点） | 环境与接口、请求封装、HTTP 传输、服务端解析、业务处理、响应返回 | 1300～1500 |
| 4 关键方法、参数与响应 | 6 个 SOAP 操作、字段含义、结果码 | 400 |
| 5 成功与失败案例 | 成功、业务失败、SOAP Fault | 400 |
| 6 对比与拓展 | SOAP vs REST、Web Service vs MQTT、项目不足与改进 | 550 |
| 7 总结 | 收获、局限、后续方向 | 250 |

合计约 3750～3950 字，按老师要求控制在 3000～4000 字。

> 模拟台灯与回执是可选扩展线；若写入正文，建议限制在第 6 章或第 5 章的一个小节（约 150～300 字），并压缩其他章节，总字数仍控制在 3000～4000 字。不要把 04 的 `light-002` 同步成功案例替换成 `PENDING`。

### 第 1 章 引言

- 物联网设备多、协议多，需要中间层统一数据访问；
- Web Service 适合跨系统、跨语言的请求-响应集成；
- 说明本项目场景：智能家居设备注册、状态上报、查询、控制；
- 说明报告结构。

### 第 2 章 相关概念

- Web Service 三个角色：服务提供者、服务请求者、服务契约；
- SOAP 1.1：Envelope、Header、Body、Fault；XML 消息；HTTP POST；
- WSDL 与 XSD：WSDL 描述服务、操作、消息和地址，XSD 定义数据结构；
- REST：URL + HTTP 方法 + JSON；与 SOAP 的区别；
- MQTT 简介：发布/订阅、异步、适合遥测；
- 本项目的实现框架：JDK 17、Spring Boot、Spring Web Services、JAXB、H2/JPA。

### 第 3 章 一次调用的完整流程

3.1 环境与接口

- JDK 17、Spring Boot 3.5.16、Spring Web Services 4.1.4、H2、Maven；
- 共享版直接运行时只需 JDK 17 或 21，`target` 中已带预打包 jar；修改源码才需要 Maven 3.9+；
- 服务端点 `http://localhost:8080/ws`，WSDL `http://localhost:8080/ws/smarthome.wsdl`；
- 六个 SOAP 操作；
- XSD 文件与 WSDL 的生成关系。

3.2 请求封装

- 客户端（`scripts/soap-demo.ps1` 或 curl）把业务参数封装成 SOAP Envelope；
- 逐层说明 Envelope → Body → `SetDeviceStateRequest` → `deviceId`、`powerOn`；
- 命名空间 `http://smarthome.iot/ws`；
- 引用真实请求 XML（[04 请求](../evidence/soap/04_set_device_state_request.xml)），不要截大段代码。

3.3 HTTP 传输

- `POST /ws HTTP/1.1`；
- `Content-Type: text/xml; charset=utf-8`、`SOAPAction: ""`、`Content-Length`；
- 服务端返回 HTTP 200；
- 引用 [HTTP 成功头](../evidence/http/success_headers.txt)。

3.4 服务端解析

- Tomcat 收到请求后交给 `MessageDispatcherServlet`；
- Spring-WS 解析 SOAP，按 namespace + localPart 找 `@PayloadRoot`；
- 命中 `SmartHomeEndpoint.setDeviceState()`；
- JAXB 把 XML 转为 `SetDeviceStateRequest`；
- 空 `deviceId` 由 `InvalidParameterException` 映射为 SOAP Fault；
- 对应文件：`WebServiceConfig`、`SmartHomeEndpoint`、`InvalidParameterException`、`xsd/smarthome.xsd`。

3.5 业务处理

- `DeviceService.setDeviceState()` 查询设备、检查在线、更新 `powerOn`、保存设备和命令历史；
- 普通设备（如 `light-002`）直接更新 `powerOn` 并记为 `OK`；`sim-light` 模拟台灯走 `PENDING` 队列（见第 6 章扩展），两种情况不要混着写；
- `@Transactional` 保证两步数据库操作一致；
- H2 表 `devices`、`command_history`；
- 对应文件：`DeviceService`、`Device`、`CommandRecord`、两个 Repository。

3.6 响应返回

- `SetDeviceStateResponse` 经 JAXB 转为 SOAP 响应；
- 字段：`code`、`message`、`deviceId`、`powerOn`、`timestamp`；
- 调用方读取 `code` 判断成功；
- `04` 的 `OK` 是普通设备的同步成功；模拟台灯会先返回 `PENDING`，响应里的 `powerOn` 是上次确认状态，不能当作命令已执行；
- 同一数据也能在前端 REST 看板看到，因为共用 `DeviceService` 和 H2。

### 第 4 章 关键方法、参数与响应

- 六个操作表格（RegisterDevice、ReportStatus、QueryDevice、ListDevices、SetDeviceState、QueryCommandHistory）；
- 重点字段：deviceId、name、type、location、online、powerOn、limit、code、message、timestamp；
- 结果码：`OK`、`DUPLICATE_DEVICE`、`DEVICE_NOT_FOUND`、`DEVICE_OFFLINE`、`INVALID_PARAMETER`；模拟台灯扩展还会出现 `PENDING`（命令已入队，等待设备回执）和 `SIMULATOR_MANAGED`（模拟设备由独立模拟器管理，SOAP `ReportStatus` 不覆盖它）；
- 说明 `DeviceInfo` 和 `CommandInfo` 字段。

### 第 5 章 成功与失败案例

- 成功：04，HTTP 200，`code=OK`；
- 业务失败：08 `DEVICE_OFFLINE`、09 `DEVICE_NOT_FOUND`，HTTP 仍是 200；
- 协议/参数错误：10 空 `deviceId`，HTTP 500 + `SOAP-ENV:Client` Fault；
- 模拟台灯异步扩展（可选）：`SetDeviceState` 对 `sim-light` 返回 HTTP 200 + `PENDING`，模拟器 `poll/ack` 后历史变 `OK`；超过 15 秒无 `poll/ack` 判离线，再控制会得到 `DEVICE_OFFLINE`；错误或跨设备回执会被拒绝；
- 区分 HTTP 状态码与业务结果码；
- 说明客户端如何处理两种失败（看 HTTP 状态 + 看 SOAP Body）。

### 第 6 章 对比与拓展

- SOAP vs REST：本项目同时实现两者；前端 REST `/api/devices` 返回 JSON，SOAP `/ws` 返回 XML；二者共用 `DeviceService` 和 H2；适用场景不同；
- Web Service vs MQTT：请求-响应 vs 发布/订阅；同步/异步；QoS；本项目没有实现 MQTT，只做对比；
- 扩展：独立模拟台灯与回执机制（建议只作为扩展，不抢主线）：
  - `sim-light` 由 [device_simulator.py](../scripts/device_simulator.py) 独立进程轮询 `/api/simulator/{id}/poll`，执行后通过 `/api/simulator/{id}/commands/{id}/ack` 确认；
  - 命令先 `PENDING`，确认后 `OK`；FIFO、重复回执幂等、错误/跨设备回执拒绝；15 秒无轮询判离线；SOAP 和 REST 控制都可能得到 `PENDING`；
  - `ReportStatus` 对 `sim-light` 返回 `SIMULATOR_MANAGED`，状态由独立模拟器管理；
  - [check_receipts.py](../scripts/check_receipts.py) 是验收脚本，八人技术任务见 [defense-division.md](defense-division.md)；
- 不足：H2 是演示数据库、无鉴权/HTTPS、无 MQTT、设备状态是模拟的、没有性能与自动化测试；
- 改进：MySQL、Spring Security/JWT、HTTPS、MQTT 接入、监控、测试。

### 第 7 章 总结

- 实际跑通了一次 SOAP 调用链路；
- 理解了 WSDL/XSD、SOAP、HTTP、服务端映射、JAXB、数据库和响应；
- 认识到契约、错误分类、REST/SOAP/MQTT 选择的重要性；
- 后续改进方向。

## 三、证据映射

| 报告内容 | 真实证据 |
|---|---|
| WSDL/契约 | [00_smarthome.wsdl.xml](../evidence/soap/00_smarthome.wsdl.xml)、[wsdl.png](../evidence/wsdl.png)、[smarthome.xsd](../src/main/resources/xsd/smarthome.xsd) |
| 成功调用 | [04 请求](../evidence/soap/04_set_device_state_request.xml)、[04 响应](../evidence/soap/04_set_device_state_response.xml) |
| HTTP 传输 | [success_headers.txt](../evidence/http/success_headers.txt)、[fault_headers.txt](../evidence/http/fault_headers.txt) |
| 业务失败 | [08](../evidence/soap/08_offline_device_response.xml)、[09](../evidence/soap/09_device_not_found_response.xml) |
| SOAP Fault | [10](../evidence/soap/10_invalid_device_id_response.xml) |
| 服务端日志 | 本机 `evidence/server.log`（不提交到公开仓库，可本地运行脚本重新生成） |
| 前端/REST | [frontend.png](../evidence/frontend.png)、`src/main/resources/static/`、`DeviceRestController.java` |
| 模拟台灯/回执 | [device_simulator.py](../scripts/device_simulator.py)、[check_receipts.py](../scripts/check_receipts.py)、[SimulatorController.java](../src/main/java/iot/smarthome/web/SimulatorController.java) |
| 直接运行 | [队员先看.txt](../队员先看.txt)、[启动智能家居服务.cmd](../启动智能家居服务.cmd)、[启动设备模拟器.cmd](../启动设备模拟器.cmd) |
| 项目结构 | [project-guide.md](project-guide.md)、[README](../README.md) |

## 四、必须体现（对照选题 12）

- 一次真实 Web Service 调用；
- WSDL 契约和 XSD/请求响应结构；
- SOAP Envelope/Body、HTTP POST、端点地址、命名空间；
- 服务端如何解析并映射到方法；
- 服务端返回对象如何进入 SOAP 响应；
- 调用方如何判断成功/失败；
- SOAP 与 REST 的区别；
- Web Service 与 MQTT 的区别和适用场景；
- 成功案例和失败案例各至少一个。

## 五、格式与提交清单

- 正文 3000～4000 字，不要写太长；
- 封面、成绩评定表、小组分工表、目录、正文；
- 页码从正文开始；
- 目录标题用阿拉伯数字，数字后不加标点；“参考文献”进目录但不加冒号；
- 段落段前空两格；表格尽量三线表；不大段贴代码；
- 参考文献按老师样例格式；
- 每人一份 PDF，封皮不同，增加“个人负责内容”；
- 个人 PDF 命名：`学号_姓名_物联网中间件设计课程设计_2024级物联网工程.pdf`；
- 小组压缩包按班级/组号命名（如 `1班_第一组_张三.zip`，以老师要求为准）；
- 最终成文抹掉 AI 痕迹，检查错别字/标点；
- 答辩 5～8 分钟主讲，准备问答。

> 模板（封皮、成绩评定表、分工表）和参考文献样例在班级 QQ 群，不在本仓库；不要擅自编造老师格式。

## 六、写作注意事项

- 以“一次 Web Service 调用”为主线，不要把报告写成 Spring Boot 或 Spring-WS 教程；
- 报告主线仍用 `light-002` 的普通设备 `SetDeviceState`（04，`OK`）；如果写模拟台灯，明确它是异步回执扩展，不要把 `PENDING` 写成“调用成功”；
- 不要使用旧实验七的截图、旧接口数据或旧 JDK 8/JAX-WS 描述；
- 不要声称已实现 MQTT、鉴权、HTTPS、MySQL 或性能测试；
- 所有图、表、XML 片段必须来自本仓库真实证据；
- 不要大段贴源码，只贴必要的请求/响应片段和关键映射关系；
- 公开仓库里不要放个人姓名、学号、手机号、邮箱和老师的内部模板。

## 七、参考文献建议

按老师给的样例排版，候选来源：

- W3C. Web Services Description Language (WSDL) Version 1.1. 2001.
- W3C. Simple Object Access Protocol (SOAP) 1.1. 2000.
- Spring. Spring Web Services Reference Documentation.
- H2 Database Documentation.
- OASIS. MQTT Version 5.0. 2019.
- 如老师指定教材/课件，以老师提供的为准。
