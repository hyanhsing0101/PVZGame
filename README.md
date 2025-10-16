# 🌻 Plants vs Zombies - LibGDX版

<div align="center">

![Java](https://img.shields.io/badge/Java-8-orange)
![LibGDX](https://img.shields.io/badge/LibGDX-1.12.1-red)
![License](https://img.shields.io/badge/License-MIT-green)
![Status](https://img.shields.io/badge/Status-Completed-success)

**基于LibGDX框架的植物大战僵尸游戏实现**

*一个完整的面向对象设计项目*

[功能特性](#功能特性) • [快速开始](#快速开始) • [游戏玩法](#游戏玩法) • [项目结构](#项目结构)

</div>

---

## 📖 项目简介

这是一个使用Java和LibGDX框架开发的植物大战僵尸游戏，作为面向对象程序设计课程的实验项目。项目完整实现了游戏的核心玩法，包括8种植物、6种僵尸、3个关卡，以及完善的UI系统和游戏机制。

### 🎯 开发目的

- 掌握面向对象编程的四大特性（封装、继承、多态、抽象）
- 学习使用LibGDX游戏框架进行游戏开发
- 实践软件工程思维和模块化设计
- 提高分析问题和解决复杂问题的能力

---

## ✨ 功能特性

### 🌱 植物系统（8种）

| 植物 | 阳光消耗 | 特性 |
|------|---------|------|
| 🌻 向日葵 | 50 | 每24秒生产25阳光 |
| 🟢 豌豆射手 | 100 | 发射豌豆攻击僵尸 |
| 🥜 坚果墙 | 50 | 高血量防御植物 |
| 🍒 樱桃炸弹 | 150 | 3秒后范围爆炸 |
| ❄️ 寒冰射手 | 175 | 冰冻子弹减速僵尸 |
| 🟢🟢 双发射手 | 200 | 同时发射两颗豌豆 |
| 🥔 土豆雷 | 25 | 15秒后就绪，触碰爆炸 |
| 🌿 地刺 | 100 | 对经过的僵尸持续伤害 |

### 🧟 僵尸系统（6种）

| 僵尸 | 血量 | 速度 | 特性 |
|------|------|------|------|
| 🧟 普通僵尸 | 200 | 30 | 基础僵尸 |
| 🚧 路障僵尸 | 640 | 30 | 路障增加血量 |
| 🪣 铁桶僵尸 | 1370 | 30 | 铁桶高血量 |
| 🏈 橄榄球僵尸 | 1400 | 60 | 速度快2倍 |
| 🚩 旗帜僵尸 | 200 | 30 | 标志大波来袭 |
| 🚪 铁栅门僵尸 | 1370 | 30 | 门板防御 |

### 🎮 游戏系统

- ✅ **完整游戏流程**：主菜单 → 选关 → 选植物 → 游戏对战 → 结算
- ✅ **阳光系统**：天空掉落 + 向日葵生产
- ✅ **战斗系统**：子弹碰撞检测、僵尸攻击植物
- ✅ **波次管理**：3个关卡，每关5波，难度递增
- ✅ **小推车防御**：每行一辆，最后防线
- ✅ **进度条显示**：实时显示波次进度
- ✅ **暂停功能**：可随时暂停/继续游戏

### 🎨 UI界面

- 🏠 **主菜单**：开始游戏、图鉴、制作人员、退出
- 🎯 **关卡选择**：3个关卡可选
- 🌻 **植物选择**：7选7植物卡片系统
- 📖 **图鉴系统**：植物和僵尸详细介绍
- 🔧 **小铲子工具**：移除已种植的植物
- ⏸️ **暂停菜单**：继续游戏/返回主菜单

### 🎵 音乐系统

- 🎶 主菜单音乐（[start.mp](http://start.mp)3）
- 🎶 选关/选植物音乐（[select.mp](http://select.mp)3）
- 🎶 游戏对战音乐（[game.mp](http://game.mp)3）
- 自动切换，暂停时同步暂停

---

## 🛠️ 技术栈

- **编程语言**：Java 8
- **游戏框架**：LibGDX 1.12.1
- **构建工具**：Gradle
- **设计模式**：单例模式、状态模式、工厂模式

---

## 🚀 快速开始

### 前置要求

- Java 8 或更高版本
- Git

### 克隆项目

```

git clone https://github.com/你的用户名/pvz-libgdx.git

cd pvz-libgdx

```

### 运行游戏

**方法1：使用Gradle（推荐）**
```

# Windows

.gradlew desktop:run

# Linux/Mac

./gradlew desktop:run

```

**方法2：运行打包的JAR**
```

# 先打包

.gradlew desktop:dist

# 运行

java -jar desktop/build/libs/desktop-1.0.jar

```

### 导入IDE

**IntelliJ IDEA：**
1. File → Open
2. 选择项目根目录
3. 等待Gradle同步完成
4. 运行 `[DesktopLauncher.java](http://DesktopLauncher.java)`

**Eclipse：**
1. File → Import → Gradle → Existing Gradle Project
2. 选择项目根目录
3. 运行 `[DesktopLauncher.java](http://DesktopLauncher.java)`

---

## 🎮 游戏玩法

### 基本操作

1. **种植植物**：点击左侧植物卡片，再点击草地格子
2. **收集阳光**：点击掉落的阳光或向日葵生产的阳光
3. **移除植物**：点击左下角小铲子，再点击要移除的植物
4. **暂停游戏**：点击右上角暂停按钮

### 游戏目标

- 抵御所有波次的僵尸进攻
- 保护你的房子（不让僵尸到达最左边）
- 合理搭配植物，通过所有关卡

### 通关技巧

- 🌻 前期多种向日葵，保证阳光供应
- 🟢 豌豆射手是主要输出，多条线布置
- 🥜 在僵尸密集时使用坚果墙防御
- 🍒 樱桃炸弹和土豆雷用于紧急情况

---

## 📁 项目结构

```

[com.pvz.game](http://com.pvz.game)

├── [PVZGame.java](http://PVZGame.java)                    # 游戏主类

├── [Constants.java](http://Constants.java)                  # 常量配置

├── [MusicManager.java](http://MusicManager.java)              # 音乐管理（单例）

├── entities/                      # 游戏实体

│   ├── [GameObject.java](http://GameObject.java)            # 基类

│   ├── [Plant.java](http://Plant.java)                 # 植物抽象类

│   ├── [Zombie.java](http://Zombie.java)                # 僵尸抽象类

│   ├── [Sun.java](http://Sun.java)                   # 阳光

│   ├── [Lawnmower.java](http://Lawnmower.java)            # 小推车

│   ├── plants/                    # 8种植物实现

│   ├── zombies/                   # 6种僵尸实现

│   └── projectiles/               # 子弹类

├── systems/                       # 系统管理

│   ├── [GridSystem.java](http://GridSystem.java)            # 网格系统

│   ├── [CombatSystem.java](http://CombatSystem.java)          # 战斗系统

│   └── [SunSystem.java](http://SunSystem.java)             # 阳光系统

├── screens/                       # 游戏界面

│   ├── [MenuScreen.java](http://MenuScreen.java)            # 主菜单

│   ├── [LevelSelectScreen.java](http://LevelSelectScreen.java)     # 选关

│   ├── [PlantSelectScreen.java](http://PlantSelectScreen.java)     # 选植物

│   ├── [GameScreen.java](http://GameScreen.java)            # 游戏主界面

│   └── [AlmanacScreen.java](http://AlmanacScreen.java)         # 图鉴

├── ui/                           # UI组件

│   ├── [PlantCardBar.java](http://PlantCardBar.java)         # 植物卡片栏

│   ├── [SunCounterUI.java](http://SunCounterUI.java)         # 阳光计数器

│   ├── [ShovelUI.java](http://ShovelUI.java)             # 小铲子

│   ├── [PauseMenu.java](http://PauseMenu.java)            # 暂停菜单

│   ├── [WaveProgressUI.java](http://WaveProgressUI.java)       # 进度条

│   └── [WaveAnimationUI.java](http://WaveAnimationUI.java)      # 波次动画

├── wave/                         # 波次管理

│   ├── [Level.java](http://Level.java)                # 关卡配置

│   ├── [Wave.java](http://Wave.java)                 # 波次类

│   └── [WaveManager.java](http://WaveManager.java)          # 波次管理器

└── almanac/                      # 图鉴系统

├── [AlmanacData.java](http://AlmanacData.java)          # 图鉴数据

└── [AlmanacEntry.java](http://AlmanacEntry.java)         # 图鉴条目

```

---

## 🎨 面向对象设计

### 继承体系

```

GameObject（基类）

├── Plant（植物抽象类）

│   ├── 8种植物实现

├── Zombie（僵尸抽象类）

│   ├── 6种僵尸实现

└── Projectile（抛射物抽象类）

├── Pea（普通豌豆）

└── IcePea（冰冻豌豆）

```

### 设计模式

- **单例模式**：MusicManager保证全局唯一
- **状态模式**：僵尸状态机（行走/进食/死亡）
- **工厂模式**：Level类创建不同关卡配置

### 四大特性体现

- **封装**：所有类数据私有化，提供接口访问
- **继承**：清晰的类继承体系，代码复用
- **多态**：同一方法不同实现（如attack()）
- **抽象**：抽象类定义框架，强制子类实现

---

## 📊 开发统计

- **开发时间**：约15小时
- **代码行数**：约5000+行
- **类的数量**：51个
- **包的数量**：8个
- **设计模式**：3种

---

## 🎓 课程信息

- **课程名称**：面向对象程序设计
- **学校**：山东大学
- **开发周期**：2025.10.15-2025.10.16

---

## 📝 TODO

- [ ] 添加更多植物种类
- [ ] 添加更多僵尸类型
- [ ] 增加关卡数量
- [ ] 添加成就系统
- [ ] 优化动画效果
- [ ] 添加音效系统

---

## 🙏 致谢

- LibGDX框架提供的强大游戏开发支持
- 原版植物大战僵尸的游戏创意
- 所有开源素材的贡献者

---

## 📄 许可证

本项目仅用于学习和教育目的。

---

## 📧 联系方式

如有问题或建议，欢迎联系：

- 📧 Email：hyanhsing0101@outlook.com
- 🐱 GitHub：[@hyanhsing0101](https://github.com/hyanhsing0101)

---

<div align="center">

**⭐ 如果这个项目对你有帮助，欢迎Star！⭐**

Made with ❤️ by [hyanhsing0101]

</div>
```
