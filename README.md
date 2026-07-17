# WallyChat

WallyChat 是一款基于 **Tencent IM SDK (TIMSDK)** 构建的现代 Android 聊天应用。项目完全采用 **Jetpack Compose** 进行 UI 开发，遵循响应式编程思想，展现了高性能、深色模式适配及沉浸式体验的聊天场景。

## 🚀 项目定位
本项目旨在演示如何利用腾讯云 IM 能力构建一个功能完备、架构优雅的即时通讯客户端。涵盖了从登录鉴权、会话管理到核心聊天界面的全流程开发。

## 🛠 技术栈
*   **UI 框架**: Jetpack Compose (Material 3)
*   **架构模式**: MVVM (Model-View-ViewModel)
*   **异步处理**: Kotlin Coroutines & Flow
*   **图片加载**: Coil 3 (支持 GIF)
*   **IM 核心**: com.tencent.imsdk:imsdk-plus (9.0.7652)
*   **依赖注入/组件化**: 采用多模块拆分 (:app, :base)
*   **工具库**: Matisse (图片选择), OkHttp (网络请求)

## 🏗 项目架构
项目采用模块化设计，确保逻辑解耦：
*   **:app**: 包含所有业务逻辑与 UI 界面。
    *   `ui.chat`: 核心聊天室实现，支持消息双向排列、表情面板、图片预览。
    *   `ui.main`: 主界面，包含会话列表与侧边栏抽屉。
    *   `logic`: 业务层，封装了与 TIMSDK 的数据交互。
*   **:base**: 基础能力层。
    *   `datasource`: 本地持久化 (SpPreferences)。
    *   `models`: 统一定义跨模块的实体类 (Message, Profile)。
    *   `provider`: 动态主题系统 (AppThemeProvider) 的核心实现。

## 💡 核心实现思路
1.  **动态主题系统**: 利用 `CompositionLocal` 配合 `AppThemeMode` 枚举，实现一键切换“日间/深色/灰色”主题，且状态实时同步。
2.  **聊天列表优化**: 使用 `LazyColumn` 配合 `reverseLayout = true` 实现类似微信的消息排列。通过 `WindowInsets` 监听，完美解决软键盘弹出遮挡输入框的痛点。
3.  **状态驱动 UI**: 所有界面状态统一通过 `ViewState` 驱动，ViewModel 通过 `mutableStateOf` 或 `Flow` 向外暴露状态，确保数据源的唯一性。
4.  **沉浸式体验**: 实现了随滚动位移改变 Alpha 值的沉浸式顶部栏，以及平滑的表情面板切换动画。

## 📝 待办事项
- [ ] 语音消息发送与播放
- [ ] 视频通话功能集成
- [ ] 朋友圈/动态模块实现

## 特别感谢
- 部分基础代码和实现思路来自https://github.com/leavesCZY/compose_chat，他的实现比较有难度，此项目算是简易实现版本

---
*本项目仅供学习与交流使用。*
