# 项目文档索引

本目录存放第 12 题课程设计的后续材料，全部针对当前共享版的“智能家居设备控制 Web Service”（含独立模拟台灯与回执机制）；旧实验七的材料不再使用。

第一次运行先看根目录的 [队员先看.txt](../队员先看.txt)。共享版已带 `target` 预打包 jar，**直接运行不需要 Maven，只需要 JDK 17 或 21**；修改源码才需要 Maven 3.9+，演示模拟台灯需要 Python 3。

GitHub 仓库已同步共享版源码、文档和证据，但不包含 `target/` 和 `data/`；从 GitHub 克隆后请先执行 `mvn -DskipTests package`。需要直接运行请使用共享版压缩包。

| 文档 | 用途 |
|---|---|
| [report-outline.md](report-outline.md) | 报告大纲、证据映射、格式与提交要求；主线仍是 `light-002` 同步调用，含模拟器/回执扩展提示 |
| [defense-division.md](defense-division.md) | 8 人技术任务、个人交付物与验收步骤（模拟器、回执、FIFO、断线验证） |
| [todo.md](todo.md) | 后续待办与提交前检查清单（含模拟器验收、报告、个人 PDF、PPT） |
| [project-guide.md](project-guide.md) | 项目小白讲解、同步调用与模拟器回执、运行与答辩速查 |

项目代码和预打包 jar 在共享版根目录；真实证据索引见 [../evidence/soap/README.md](../evidence/soap/README.md)。
