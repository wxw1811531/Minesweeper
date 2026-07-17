# 扫雷 (Minesweeper) - Java Swing 实现

这是一个基于 Java Swing 的扫雷游戏实现，支持：
- 左键翻格（第一步保证安全）
- 右键标记或按 F 键切换标记
- 三档难度：初级、中级、高级
- 计时器与剩余雷数显示
- 音效支持（请在 src/main/resources/sounds 放置音效文件，例如 click.wav, flag.wav, boom.wav, win.wav；若无音频文件则静默）

构建并运行：

1. 使用 Maven 构建： mvn package
2. 运行可执行 jar： java -jar target/minesweeper-1.0-SNAPSHOT-jar-with-dependencies.jar

界面和提示均为中文。
