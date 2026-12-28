# 跌倒预警系统 · 在线界面演示（静态站）

基于毫米波雷达的独居老人跌倒预警系统的静态演示站，用于 GitHub Pages 托管。页面全部为本地静态资源，无外部 CDN、无后端依赖、无构建步骤。

## 目录结构

```
04_在线演示/
├── index.html                 单页演示站（概览 / 界面演示 / 功能模块 / 技术架构）
├── .nojekyll                  跳过 Jekyll 构建
├── assets/
│   ├── css/site.css           蓝色系 Bento 主题样式（与系统 main.css 同一套色板）
│   ├── js/site.js             页面切换、键盘导航、全屏查看、滚动高亮
│   └── screens/               12 幅 1680px 宽的 WebP 整页截图（取自系统真实运行）
└── README.md
```

## 本地预览

直接双击 `index.html` 即可打开，也可以起一个本地静态服务：

```bash
cd "E:/web开发课程文件/课程设计/04_在线演示"
python -m http.server 8788
# 浏览器访问 http://127.0.0.1:8788/
```

## 发布到 GitHub Pages

仓库：`https://github.com/zhangcheng13123-cyber/web_fall_warning_system`（目前为空仓库）

在本目录执行（`gh-pages` 分支独立存放演示站，`main` 分支可留给源码）：

```bash
cd "E:/web开发课程文件/课程设计/04_在线演示"
git init -b gh-pages
git add -A
git commit -m "在线演示站：12 幅运行界面快照与系统说明"
git remote add origin https://github.com/zhangcheng13123-cyber/web_fall_warning_system.git
git push -u origin gh-pages
```

推送完成后在仓库页面操作一次即可生效：

1. **Settings → Pages → Build and deployment**
2. Source 选 `Deploy from a branch`，Branch 选 `gh-pages`、目录 `/ (root)`，点 **Save**
3. 等待 1–2 分钟，演示地址为：

```
https://zhangcheng13123-cyber.github.io/web_fall_warning_system/
```

> 若之后把课程设计源码推到 `main` 分支，记得把默认分支改为 `main`（Settings → General → Default branch），Pages 仍从 `gh-pages` 发布，互不影响。

## 页面说明

- 概览：系统定位、技术栈、演示说明卡（含演示账号提示）。
- 界面演示：登录、总览、实时监测、跌倒事件、事件详情、预警通知、老人档案、设备管理、仿真回放、统计报表、用户管理、操作日志共 12 幅整页快照；支持左侧目录、← → 键切换、框内滚动、全屏查看与 `#p=<id>` 定位（如 `#p=alert`）。
- 功能模块：7 大基础模块、3 项拓展能力（数据集驱动仿真回放、人机协同分级预警、处置审计闭环）。
- 技术架构：五层分层架构、工程规模、技术栈与九项技术落点。

## 说明

- 截图为系统在本机运行时的界面快照，数据为演示环境生成的虚构数据，不含真实个人信息。
- 本静态站不提供在线登录与数据写入；完整交互需按仓库源码启动 Spring Boot、MySQL 8.0 与 Redis 3.0.504 后访问 `http://localhost:8081/login`。
