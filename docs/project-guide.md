# 项目讲解与答辩速查

> 给组员和 AI 分析用的“小白版”说明。项目代码、证据都在仓库里；旧实验七的 JAX-WS/JDK 8 内容不要套用。

## 一句话

这是一个**智能家居设备控制平台**：外部系统通过 SOAP Web Service 注册设备、上报状态、查询设备、开关设备；浏览器看板通过 REST 接口看设备和控制设备；数据存在 H2 数据库里。

## 整体结构

```text
外部系统 / PowerShell / curl
        │ SOAP 1.1，POST /ws，XML
        ▼
Spring-WS MessageDispatcherServlet
        │ 按 namespace + 元素名找方法
        ▼
SmartHomeEndpoint → DeviceService → Repository → H2
        │
        ▼
SOAP 响应（XML）

浏览器页面 → REST /api/devices → DeviceRestController → DeviceService → H2
```

关键点：SOAP 和 REST 是两条入口，业务规则共用 `DeviceService`；所以 SOAP 改了状态，网页刷新也能看到。

## 必须认识的词

| 词 | 白话 |
|---|---|
| Web Service | 通过网络让别的程序调用你的功能，不是网页 |
| SOAP | 用 XML 写的 Web Service 消息，放在 HTTP 请求体里 |
| XML | 尖括号数据格式 |
| WSDL | 服务说明书：操作、消息、地址 |
| XSD | 数据格式说明书：字段和类型 |
| HTTP | 客户端和服务器通信的规则 |
| REST | URL + HTTP 方法 + JSON 的接口风格 |
| JSON | 花括号键值对格式 |
| MQTT | 发布/订阅消息；项目没实现，报告里对比 |
| Spring Boot | Java Web 应用底座，内置 Tomcat |
| Spring Web Services | 处理 SOAP 的框架 |
| JAXB | XML 和 Java 对象之间的翻译器 |
| JPA / H2 | Java 对象和数据库表的映射 / 小型嵌入式数据库 |
| Maven / JDK | 下载依赖、编译、打包 / 运行 Java |

## 一次真实调用：SetDeviceState

请求见 [04_set_device_state_request.xml](../evidence/soap/04_set_device_state_request.xml)：

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:SetDeviceStateRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:powerOn>true</ns:powerOn>
    </ns:SetDeviceStateRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

流程：

1. 客户端把 `deviceId=light-002`、`powerOn=true` 拼成 SOAP XML；
2. 通过 `POST /ws` 发出，`Content-Type: text/xml; charset=utf-8`；
3. Spring-WS 的 `MessageDispatcherServlet` 解析 SOAP，按 `http://smarthome.iot/ws` + `SetDeviceStateRequest` 找到 `SmartHomeEndpoint.setDeviceState()`；
4. JAXB 把 XML 转成 `SetDeviceStateRequest` 对象；
5. `DeviceService.setDeviceState()` 查 H2、检查在线、更新状态、写命令历史；
6. 返回 `SetDeviceStateResponse` 对象，JAXB 转成 SOAP 响应，HTTP 200。

响应见 [04_set_device_state_response.xml](../evidence/soap/04_set_device_state_response.xml)，核心字段：

| 字段 | 含义 |
|---|---|
| code | 业务结果码，`OK` 表示成功 |
| message | 说明文字 |
| deviceId | 设备 ID |
| powerOn | 操作后的状态 |
| timestamp | 毫秒时间戳 |

## 成功和失败怎么判断

| 情况 | HTTP | 响应 | 例子 |
|---|---|---|---|
| 成功 | 200 | 正常 SOAP 响应，`code=OK` | [04](../evidence/soap/04_set_device_state_response.xml) |
| 业务失败 | 200 | 正常 SOAP 响应，`code=DEVICE_OFFLINE` 或 `DEVICE_NOT_FOUND` | [08](../evidence/soap/08_offline_device_response.xml)、[09](../evidence/soap/09_device_not_found_response.xml) |
| 协议/参数错误 | 500 | SOAP Fault，`faultcode=SOAP-ENV:Client` | [10](../evidence/soap/10_invalid_device_id_response.xml) |

HTTP 200 只说明传输成功；业务结果看 SOAP Body 的 `code`。空 `deviceId` 是请求不合法，所以是 SOAP Fault；设备离线是业务状态，所以是 HTTP 200 + 业务结果码。

## 文件地图

| 文件/目录 | 作用 |
|---|---|
| `pom.xml` | Maven 依赖 |
| `SmarthomeWsApplication.java` | 启动类 |
| `config/WebServiceConfig.java` | `/ws/*`、WSDL、XSD、JAXB、payload 日志 |
| `ws/SmartHomeEndpoint.java` | SOAP 入口，按请求元素名找方法 |
| `ws/InvalidParameterException.java` | `@SoapFault`，空 deviceId 转 SOAP Fault |
| `resources/xsd/smarthome.xsd` | 请求/响应契约 |
| `ws/model/` | 与 XSD 对齐的 JAXB 请求/响应类 |
| `device/DeviceService.java` | 业务规则 |
| `device/Device.java`、`CommandRecord.java` | H2 表实体 |
| `web/DeviceRestController.java` | REST 入口，给前端用 |
| `resources/static/` | 前端页面 |
| `scripts/soap-demo.ps1` | SOAP 客户端和取证脚本 |
| `evidence/` | WSDL、SOAP 请求/响应、HTTP 头、页面截图 |

## 运行

需要 JDK 17 + Maven 3.9+：

```powershell
git clone https://github.com/Lavenyang/smart-home-web-service.git
cd smart-home-web-service
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/smarthome-ws-0.0.1-SNAPSHOT.jar
```

打开 `http://localhost:8080/`；WSDL：`http://localhost:8080/ws/smarthome.wsdl`。  
如果 8080 被占用，改 `application.properties` 的 `server.port`。  
`scripts/soap-demo.ps1` 需要 PowerShell 7；没有就用 curl/SoapUI。

## 答辩速查

1. **项目做什么？** SOAP 给外部系统，REST 给浏览器看板，共用 `DeviceService` 和 H2。
2. **一次调用的流程？** 拼 XML → POST /ws → MessageDispatcherServlet → `@PayloadRoot` → JAXB → DeviceService → Repository → H2 → 响应对象 → XML。
3. **服务端怎么找方法？** 按命名空间和请求元素名匹配 `@PayloadRoot`。
4. **成功/失败怎么判断？** 看 HTTP 状态 + SOAP Body 的 `code` / Fault。
5. **为什么 SOAP 和 REST 都有？** SOAP 契约严格，适合系统集成；REST/JSON 轻量，适合网页看板。
6. **为什么没做 MQTT？** 本项目聚焦请求-响应控制/查询；MQTT 适合异步遥测，报告做对比，后续扩展。
7. **不足？** H2 演示库、无鉴权/HTTPS、无 MQTT、设备状态模拟、无性能/自动化测试。
8. **为什么不用旧 JAX-WS？** 新项目采用 JDK 17 + Spring Boot + Spring Web Services；SOAP/WSDL 是标准，旧实验只是参考。

更完整的报告结构见 [report-outline.md](report-outline.md)，分工和问答见 [defense-division.md](defense-division.md)。
