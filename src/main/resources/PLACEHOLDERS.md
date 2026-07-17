# 占位音效与图标说明

- 占位音效：如果你没有在 src/main/resources/sounds/ 下放置真实的音频文件，程序会自动使用合成音（程序生成的短促正弦波）作为替代：
  - click.wav -> 800Hz, 80ms
  - flag.wav -> 600Hz, 120ms
  - boom.wav -> 120Hz, 400ms
  - win.wav -> 1000Hz, 300ms

- 占位图标：程序在启动时会为主窗口生成一个简单的占位图标并设置到窗口上（无需额外资源文件）。

如果你有希望使用的音频文件或图标，推荐放到：
- src/main/resources/sounds/
- src/main/resources/images/

我已把这些代码提交到 feature/swing-minesweeper 分支并准备创建 Pull Request（见下一步）。
