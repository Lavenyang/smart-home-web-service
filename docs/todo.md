# 课程设计后续待办与提交清单

## 已完成

- [x] 新项目代码、SOAP 服务、REST 接口、H2 数据库和前端页面
- [x] 独立模拟台灯与回执机制（sim-light、PENDING、poll/ack、15 秒离线、FIFO、重复回执幂等）
- [x] 真实 SOAP 请求/响应、HTTP 头、WSDL 和页面截图
- [x] 共享版启动脚本（启动智能家居服务.cmd / 启动设备模拟器.cmd）与 target 预打包 jar
- [x] 新项目的报告大纲、项目讲解与后续待办（已按模拟器版本同步）
- [x] 八人技术任务与验收分工（docs/defense-division.md）
- [x] GitHub 仓库 `smart-home-web-service` 与共享版同步（源码、文档、证据已提交；target/data/日志不入库）

## 还需要完成

### 1. 模板、名单和分工

- [ ] 向老师或班级 QQ 群确认并获取模板：封皮、成绩评定表、小组成员分工表、参考文献样例
- [ ] 确认 8 人姓名、学号、真实分工，填入小组分工表
- [ ] 确认每个人的“个人负责内容”，按实际情况写
- [ ] 确认报告题目、提交时间、命名规则是否需按班级最新通知调整

> 老师的内部模板、姓名、学号、手机号、邮箱不要提交到公开 GitHub 仓库；可以放本地目录或组内私有仓库。

### 2. 报告正文

- [ ] 按 [report-outline.md](report-outline.md) 写正文，控制在 3000～4000 字
- [ ] 主线使用 `light-002` 的同步 `SetDeviceState` 调用（04 证据）
- [ ] 如写模拟台灯扩展，说明 `PENDING` → `poll/ack` → `OK`、15 秒离线、`SIMULATOR_MANAGED`，不要把 `PENDING` 写成“最终成功”
- [ ] 写清 WSDL/XSD、SOAP Envelope/Body、HTTP POST、服务端解析、业务处理、响应字段
- [ ] 写成功案例、业务失败案例、SOAP Fault 案例
- [ ] 写 SOAP vs REST、Web Service vs MQTT 的对比
- [ ] 写入模拟器扩展时控制总字数，仍保持 3000～4000 字
- [ ] 表格用三线表；不大段贴代码；不写旧实验七的 JAX-WS/JDK 8 内容

### 3. 报告配图/截图

- [x] 前端页面截图：`evidence/frontend.png`
- [x] WSDL 页面截图：`evidence/wsdl.png`（目前只截到 XSD 类型部分）
- [ ] 如老师要求每个环节都放截图，补：
  - [ ] WSDL 操作 `portType` 和 `service` 地址部分
  - [ ] SOAP 请求/响应界面
  - [ ] HTTP 请求/响应头
  - [ ] 服务端日志/控制台
- [ ] 说明：后三项本机已有真实文件（XML/文本/日志），可以先直接引用；补截图时也要基于真实文件，不要伪造
- [ ] 模拟台灯/回执的组内验收记录（建议，非报告主线必须）：模拟器终端日志、`PENDING` 响应、命令历史从 `PENDING` 变 `OK`、15 秒离线；用真实运行生成

### 4. 个人 PDF

- [ ] 每人一份 PDF，封皮不同
- [ ] 每份增加“个人负责内容”
- [ ] 文件命名：`学号_姓名_物联网中间件设计课程设计_2024级物联网工程.pdf`
- [ ] 组长收齐，按班级/组号打包（如 `1班_第一组_张三.zip`，以老师要求为准）

### 5. 答辩

- [ ] 按 [defense-division.md](defense-division.md) 认领 8 人技术任务，每人交本人生成的证据、一段解释和一个异常/边界用例
- [ ] 报告技术问答可参考 [report-outline.md](report-outline.md) 和 [project-guide.md](project-guide.md)
- [ ] 制作投屏 PPT/Word/PDF（格式不限）
- [ ] 主讲 5～8 分钟，准备评委提问
- [ ] 至少演练一次；每个人能讲清自己的模块
- [ ] 现场演示：启动服务 → 打开页面/WSDL → 运行 SOAP 证据脚本 → 模拟台灯 `PENDING`/`ack` → 展示成功/业务失败/Fault

### 6. 最终提交前

- [ ] 检查正文 3000～4000 字
- [ ] 检查封面、成绩评定表、分工表、目录、页码
- [ ] 页码从正文开始；目录标题阿拉伯数字后不加标点
- [ ] “参考文献”进入目录，后面不加冒号
- [ ] 段前空两格、三线表、参考文献格式
- [ ] 去掉 AI 痕迹，检查错别字和标点
- [ ] 解压/打开压缩包做最后检查

## 公开仓库注意事项

- 当前仓库是 Public；只放代码、说明、真实证据和模板性文档
- 当前 GitHub 仓库已同步共享版源码、文档和证据；`target/`、`data/`、`*.log` 不入库
- 从 GitHub 获取源码后需要先执行 `mvn -DskipTests package` 构建；共享版压缩包才带 `target` 预打包 jar
- 共享压缩包可以包含 `target` 供组员直接运行；GitHub 仓库不提交 `target/`
- 不要提交：`target/`、`data/`、`*.log`、个人姓名/学号/手机号/邮箱、老师内部模板、旧实验七材料
- `evidence/server.log` 含本机路径，已被 `.gitignore` 忽略，不要为了“齐全”强行提交
- 如果最终个人 PDF、分工表要放仓库，建议改用私有仓库或只放脱敏版本

## 可选技术改进（不影响当前报告）

- [ ] 如果以后从 GitHub 分发且组员没装 Maven，可加 Maven Wrapper（`mvnw`/`mvnw.cmd`）；当前共享压缩包已带 `target` jar，不需要
- [ ] 如果组员只有 Windows PowerShell 5.1，可把 `scripts/soap-demo.ps1` 改成兼容版本
- [ ] 如报告需要，可生成一份脱敏版服务端日志摘录
- [ ] 鉴权、HTTPS、MySQL、MQTT、自动化测试留作后续扩展，当前不要声称已实现

## 共享版发送前检查

- [x] 4 篇旧文档已按模拟器版本统一（report-outline、project-guide、todo、docs/README）
- [x] 确认 `target` jar 是当前源码构建
- [x] 确认压缩包根目录只有一层（打开就是 README、队员先看、docs、src、target 等）
- [x] 确认没有 `data`、`server.log`、个人文件

## 组员和 AI 使用建议

- 把仓库链接、`README.md`、`docs/` 和 `evidence/` 交给 AI，让它先解释架构和一次调用流程；
- AI 生成的内容要回到源码和证据文件核对，尤其是字段、HTTP 状态、结果码和截图；
- 不要让 AI 编造测试结果、截图、日志或“已经实现”的功能；
- 最终报告按老师要求抹掉 AI 痕迹；
- 答辩前每个人至少自己运行一次项目，或核对一段真实 SOAP 报文。
