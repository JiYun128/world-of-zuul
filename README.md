# World of Zuul

软件工程实践（2026 秋季）个人项目仓库。以课程模板 world-of-zuul（字符界面校园探险游戏）为基础，
按《c7-样例工程结构基本说明》第 7 章"类的设计"的改进路径，完成**重构 → 功能扩充 → 单元测试 → 工程文档**的完整开发过程。

## 项目内容

| 维度 | 内容 |
| --- | --- |
| 语言 / 环境 | Java 8+（开发验证 JDK 19），无第三方运行时依赖 |
| 构建 | `run.bat` / `test.bat`（免构建工具）、`pom.xml`（Maven） |
| 测试 | JUnit 5，8 个测试类共 52 个用例，全部通过 |
| 交付文档 | `docs/设计文档.md`、`docs/编码规范.md`、`docs/测试报告.md`、`docs/开发日志.md`、`CHANGELOG.md` |

## 快速开始

```bat
run.bat        :: 编译并开始游戏（命令行版）
run-web.bat    :: 编译并启动网页版，浏览器访问 http://localhost:8080
test.bat       :: 编译并运行全部单元测试
```

或使用 Maven：

```bat
mvn test
mvn exec:java
```

## 玩法

玩家从校门口出发，目标是拿到地下室宝箱里的毕业证书。

```
go <方向>      移动：north / east / south / west / up / down
look           重新查看当前房间
take <物品>    拾取（背包负重上限 10 kg）
drop <物品>    放下
inventory      查看背包与负重
eat <物品>     吃掉可食用物品
open <物品>    打开物品（宝箱需要钥匙）
help           目标与命令列表
quit           退出
```

通关路径：`go west`（酒吧）`take key` → `go east` → `go south`（机房）→ `go east`（教务办公室）
`take torch` → `go down`（地下室）→ `open chest`。

地图：

```
                  roof（天台）
                     | down
pub（酒吧）— east — outside（校门口）— east — theatre（阶梯教室）
                     | south
                   lab（机房）— east — office（教务办公室）
                                          | down
                                        cellar（地下室，无照明）
```

## 网页版

`run-web.bat` 启动后会自动打开浏览器（默认 <http://localhost:8080>），也可以手动访问。
网页版不复制游戏规则：`zuul.web.WebGameSession` 用队列化输入流与内存输出流驱动原来的 `Game.play()`，
以提示符 `> ` 作为同步点，一次请求取回一轮输出，再把房间、出口、物品、背包与负重导出给前端。

```
POST /api/new                     新建一局，返回 sessionId、开场文本与状态
POST /api/command?session=<id>    请求体为一条命令原文，返回本轮文本与最新状态
GET  /                            静态页面（web/index.html、style.css、app.js）
```

页面左侧是终端日志，右侧是当前位置、地面物品与背包，出口和物品都是可点击按钮，点击即发出对应命令。

![网页版界面](docs/web-ui.png)

## 设计要点

1. **消除重复**：`Game.printLocationInfo()` 取代 `printWelcome` / `goRoom` 中重复的出口打印（教材练习 7-5）。
2. **封装**：`Room` 出口字段全私有，通过 `getExit(direction)` 访问，`Game` 中 4 段方向判断收敛为一次查表（练习 7-6）。
3. **方向数据化**：出口存于 `Map<String, Room>`，`setExit(direction, neighbor)` 取代四参数接口，
   新增 `up`/`down` 只需修改建图代码，`Room` 接口零改动（练习 7-7、7-8）。
4. **责任驱动设计**：`getExitString()`、`getLongDescription()` 由房间自己生成，
   出口、物品、光照变化都不会波及 `Game`（练习 7-11）。
5. **消除隐性耦合**：命令词表集中在 `CommandWords`，帮助文本由其自动生成，
   新增命令不会出现"帮助文本忘记改"的问题（练习 7-16、7-18）。
6. **可测试性**：`Parser`、`Game` 支持注入输入/输出流，可用脚本驱动整局游戏做集成测试。

## 目录结构

```
world-of-zuul/
├── src/main/java/zuul/         Game / Room / Player / Item / Parser / Command / CommandWords
├── src/main/java/zuul/web/     网页版：WebServer / WebGameSession / 流与 JSON 工具
├── web/                       前端页面（index.html / style.css / app.js）
├── src/test/java/zuul/         8 个 JUnit 5 测试类
├── docs/                       设计文档、编码规范、测试报告、开发日志
├── lib/                        JUnit 5 独立运行包（免 Maven 跑测试）
├── pom.xml                     Maven 配置
├── run.bat / run-web.bat       命令行版与网页版启动脚本
├── test.bat                    测试脚本
├── CHANGELOG.md                版本记录
└── README.md
```

## 开发过程

提交历史按"基线 → 重构 → 扩充 → 测试 → 文档"逐步推进，每个提交都保持可编译、测试通过，
重构类提交在信息中注明了对应的教材练习与设计原则，详见 `docs/开发日志.md` 与 `git log`。
