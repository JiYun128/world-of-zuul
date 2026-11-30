# World of Zuul

软件工程实践（2026 秋季）个人项目仓库。以课程模板 world-of-zuul 为基础，围绕《c7-样例工程结构基本说明》
中"类的设计"一章的练习与改进要点，完成基础版本的整理、重构、功能扩充、单元测试与工程文档。

## 运行环境

- JDK 8 及以上（开发与验证使用 JDK 19）
- 无需第三方运行时依赖；单元测试使用 JUnit 5

## 目录结构

```
world-of-zuul/
├── src/main/java/zuul/     游戏源码
├── src/test/java/zuul/     单元测试
├── docs/                   设计、规范与过程文档
├── tools/                  辅助脚本
├── run.bat                 Windows 下编译并运行
└── pom.xml                 Maven 构建配置（可选）
```

## 快速开始

Windows：

```bat
run.bat
```

或手动编译运行：

```bat
javac -encoding UTF-8 -d out src\main\java\zuul\*.java
java -cp out zuul.Game
```

## 游戏说明

玩家在校园地图中移动，输入 `go <方向>` 移动、`help` 查看命令、`quit` 退出。
完整命令与通关目标见运行后的 `help` 输出与 `docs/设计文档.md`。

## 版本记录

见 `CHANGELOG.md`。
