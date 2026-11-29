# next-Gen Container GUI

Fabric 侧挂容器 GUI 内核：把额外的容器窗口挂到任意 `AbstractContainerScreen` 旁边，共享同一套鼠标、拖拽、shift 转移和光标。

Minecraft 26.1.2 · Fabric Loader 0.19.2 · Fabric API 0.149.0+26.1.2

## 这是什么

原版一个菜单对应一个界面。这个内核允许在一个界面旁边再挂 N 个「窗口」：每个窗口有自己的 menu（槽位）和自己的渲染，但共用一个鼠标、一个拖拽状态、一个光标。

内核不内置任何背包业务。示例行为（任意容器打开时在左侧挂玩家物品栏）在 `ContainerGuiDemo` 里，只使用本仓库的公开 API 实现。

## 包结构

| 包 | 内容 |
|---|---|
| `api` | 稳定 API：`IBackpackHost`（玩家的窗口表）、`HostCursor`（菜单的光标绑定）、`WindowIdIssuer`（windowId 发号） |
| `Inventory.menu` | `AbstractBackpackMenu`：窗口菜单基类；`WindowMenuType`：窗口类型（menu 工厂 + 容器工厂）；`WindowBuiltInRegistries`：类型注册表；`QuickMove`、`ServerBackpackSynchronizer` |
| `client.gui.windows` | `AbstractBackpackWindows`：窗口基类，负责渲染、点击、拖拽、quickCraft、滚轮；`MenuWindows`：客户端窗口注册；`BackpackWindowHost`：宿主界面接口 |
| `Network` | 打开 / 关闭 / 内容同步 / 点击 的 payload 与服务端入口 |
| `WindowSync` | 服务端入口：发 windowId、建 menu、把窗口推给客户端 |
| `mixin` | `AbstractContainerMenuMixin`（菜单光标绑定）、`AbstractContainerScreenMixin`（把宿主能力注入所有容器界面）、`PlayerMixin`（windowId 发号） |

## 快速开始

### 1. 定义窗口类型

```java
// menu 构造签名固定为 (int windowId, Player player, Container container)
public static final WindowMenuType<MyWindowMenu> MY_WINDOW =
        new WindowMenuType<>(MyWindowMenu::new, player -> myContainer);
```

### 2. 注册

服务端（`ModInitializer`）：

```java
WindowMenuType.register("mymod_my_window", MY_WINDOW);
```

客户端（`ClientModInitializer`）：

```java
MenuWindows.register(MY_WINDOW, MyWindow::new);
```

### 3. 打开 / 关闭

```java
int windowId = WindowSync.sync(player, MY_WINDOW);  // 返回分配的 windowId
WindowSync.close(player, windowId);
```

### 4. 写窗口（客户端）

```java
public class MyWindow extends AbstractBackpackWindows<MyWindowMenu> {

    public MyWindow(MyWindowMenu menu) {
        super(0, 0, menu, 176, 166);   // x, y, menu, 宽, 高
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        // this.windowLeft / this.windowTop 已经算好，直接画
    }
}
```

点击、拖拽、quickCraft、滚轮、双击合并全部由基类处理，不需要自己写。

### 5. 菜单（服务端）

```java
public class MyWindowMenu extends AbstractBackpackMenu {

    public MyWindowMenu(int windowId, Player player, Container container) {
        super(windowId, player);
        // this.addSlot(...)
    }
}
```

`AbstractBackpackMenu` 已处理：`stillValid`、关闭时把内容还给玩家、`quickMoveToHost`（shift 转移到宿主）。

## 原理

- **宿主零侵入**：客户端 `AbstractContainerScreenMixin` 往原版 `AbstractContainerScreen` 注入 `init` / `containerTick` / `extractContents` / `mouseClicked` 等钩子，因此任何 mod 的容器界面都自动成为宿主，不需要对方改代码。
- **窗口不替换 `player.containerMenu`**：侧窗的光标读写宿主菜单的 `carried` 字段（`AbstractContainerMenuMixin`），所以宿主界面上能看见手上拿的物品。
- **服务端权威**：`WindowSync` 发 windowId、建 menu、发 `OpenWindowPayload`；客户端按类型名从 `WindowBuiltInRegistries` 找到 `WindowMenuType`，建 menu 和窗口。

## 当前状态（0.1.0）

已具备：窗口基座、完整点击交互链路、光标转发、多窗口同时存在、任意容器界面自动宿主。

尚未提供：合成格 / 铁砧等功能格模块、可插拔 View 抽象、Tab 多视图、合成配方重算。设计方向与已知取舍见知识库 `03-工程/容器GUI/容器GUI-开发者化路线图.md`（纯参考）。

## 示例

- `ContainerGuiDemo`：仅使用公开 API，在任意容器打开时于左侧挂玩家物品栏（含命令 `containerguidemo open` / `close`）。
