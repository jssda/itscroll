# IT Scroll Take

AE2 风格的集成终端（Integrated Terminals）滚轮取物：在存储终端的物品网格上按住 **Shift + 向下滚动滚轮**，每个刻度从网络里取 **1 个** 该物品直接放进背包。

> **AI 生成声明**：本项目的源代码、文档与构建配置由 AI 编程助手（Hermes Agent，底层为第三方大语言模型）辅助生成，并经项目作者审核、构建与游戏内测试。内容按 MIT 许可"原样"提供，不附带任何明示或暗示的担保。
>
> **AI-generated notice**: The source code, documentation and build configuration of this project were produced with the help of an AI coding assistant (Hermes Agent, powered by a third-party LLM) and reviewed, built and tested in-game by the author. Provided "as is" under the MIT license, without warranty of any kind.

## 行为 / Behaviour

| 操作 | 效果 |
| --- | --- |
| **Shift + 滚轮向下**（鼠标停在物品网格的某个物品上） | 每个刻度取 1 个该物品到玩家背包（数量沿用 Integrated Terminals 的 `guiStorageItemIncrementalQuantity`，默认 1） |
| 按住 Shift 时 | 列表不再滚动，也不会改变"已选数量" |
| Shift + 滚轮向上 | 保持 Integrated Terminals 默认行为 |
| 已选中一叠物品 / 光标上有物品 | 保持 Integrated Terminals 默认行为（不介入） |
| 鼠标停在不支持滚轮操作的槽位（如合成选项） | 不介入 |
| 触发取物后 | 自动清除界面焦点（搜索框失去焦点），需要再次点击搜索框才能输入 |

纯客户端模组：不需要服务端安装，也不添加任何物品、方块或配方，可随时移除。

## 依赖 / Requirements

- Minecraft **1.21.1**
- **NeoForge** 21.1+（开发时使用 21.1.268）
- **Integrated Terminals** ≥ 1.11.0（开发时使用 1.11.3）及其前置：Integrated Dynamics、CyclopsCore、CommonCapabilities
- 可选：与 ID Terminal Tweaks 共存，二者互不冲突（本模组在其拦截滚轮之前处理 Shift+滚轮）

## 安装 / Installation

把构建好的 `itscroll-<version>.jar` 放进整合包实例的 `mods/` 目录即可，重启游戏生效。

## 实现 / How it works

- `ClientEvents` 监听 NeoForge 的 `ScreenEvent.MouseScrolled.Pre`（在 `ContainerScreenTerminalStorage#mouseScrolled` 之前触发，因此不受其他模组在 `mouseScrolled` 头部的拦截影响）。条件满足时调用 Integrated Terminals 自己的 `TerminalStorageTabIngredientComponentClient#handleClick(..., mouseButton=2, ...)`。
- `IngredientTabShiftMixin` 用 `@Redirect` 改写 `handleClick` 中的 `MinecraftHelpers.isShifted()`：仅在 `ForceShift` 激活（即本模组的 Shift+滚轮调用）期间返回 `true`，让 Integrated Terminals 走它自己的 `STORAGE_QUICK_MOVE_INCREMENTAL`（Shift+中键）分支。发包、延迟预测等全部复用 Integrated Terminals 原逻辑，没有自行拼装网络包。
- 混合配置：`itscroll.mixins.json` 只包含客户端混入；NeoForge 运行于 Mojang 映射，无需 refmap。

## 构建 / Building

需要 JDK 21。

```bash
mkdir -p libs
# 从你的整合包实例的 mods/ 复制以下 jar 到 libs/（仅编译期使用，不会打进本模组的 jar）：
#   integratedterminals-1.21.1-neoforge-<ver>.jar
#   cyclopscore-1.21.1-neoforge-<ver>.jar
#   commoncapabilities-1.21.1-neoforge-<ver>.jar
#   integrateddynamics-1.21.1-neoforge-<ver>.jar
./gradlew build
# 产物: build/libs/itscroll-<version>.jar
```

`gradle.properties` 中的 `neo_version` 可通过 `-Pneo_version=...` 覆盖。

## 许可 / License

[MIT](LICENSE)
