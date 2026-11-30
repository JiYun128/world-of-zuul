# 更新记录

## v1.1.0 (2026-11-30)

### 新增

- 网页版：`zuul.web` 包（`WebServer`、`WebGameSession`、`QueuedInputStream`、`CapturingOutputStream`、`JsonWriter`），
  复用原有 `Game` 主循环，不复制任何游戏规则；
- 前端：`web/` 下的 `index.html`、`style.css`、`app.js`，终端风格日志区 + 房间/物品/背包侧栏；
- `run-web.bat` 一键编译启动（默认端口 8080，自动打开浏览器）；
- 网页会话测试 7 个用例，用例总数增至 52 个。

### 修复

- 通关后主循环未退出：`open` 置位的 `finished` 被 `processCommand` 的返回值覆盖，
  开箱后仍等待输入；改为返回值只用于"是否退出"的判断，不再覆盖内部标记。

## v1.0.0 (2026-11-30)

### 新增

- 物品系统：`Item`（名称/描述/重量/可食用）与房间物品清单；
- 玩家系统：`Player` 保存当前房间、背包与负重上限（10kg）；
- 新命令：`look`、`take`、`drop`、`inventory`、`eat`、`open`；
- 地图扩展：新增地下室（无照明）与天台，支持 `up`/`down` 方向；
- 通关目标：带光源进入地下室，用钥匙打开宝箱；
- 单元测试与集成测试共 45 个用例，JUnit 5；
- 工程文档：设计文档、编码规范、测试报告、开发日志。

### 重构

- 提取 `Game.printLocationInfo()`，消除出口打印的重复代码；
- `Room` 出口字段私有化，新增 `getExit(direction)`；
- 出口改为 `Map<String, Room>` 存储，`setExit(direction, neighbor)` 取代 4 参数接口；
- `getExitString()`、`getLongDescription()` 由 `Room` 提供，`Game` 不再拼接显示文本；
- 帮助文本由 `CommandWords.getCommandList()` 生成，新增命令无需手改帮助信息；
- `Parser`、`Game` 支持注入输入/输出流，便于测试。

### 修复

- 输入流结束时 `Game` 会无限循环的问题：`Parser.getCommand()` 返回 `null`，主循环随即结束。

## v0.1.0 (2026-11-30)

- 导入 world-of-zuul 基础版本：`Game`、`Room`、`Parser`、`Command`、`CommandWords`。
