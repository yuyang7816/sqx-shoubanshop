<div align="center">

# **省钱兄 JAVA 手办商城系统全套开源（JAVA + Uni-app + Vue）**

**服务端 · 管理端 · 用户端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](docs/服务端-功能说明.md)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.6.11-6DB33F.svg)](docs/服务端-功能说明.md)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883.svg)](shouban_admin/package.json)
[![uni-app](https://img.shields.io/badge/uni--app-用户端-2b9939.svg)](shouban_uniapp/manifest.json)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。  
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄JAVA手办商城系统全套开源**是一套面向 **手办、雕像、拼装模型、潮流萌物与一番赏 / PLUS 赏** 场景的 **潮玩电商平台**。内置 **首页推荐与搜索、商城分类下单、PLUS 赏与一番赏抽赏、福利赏屋 / 转盘 / 任务 / CDK、赏袋与发货、PLUS 币、钱包与提现、优惠券、邀请推广、在线客服与消息** 等能力，采用前后端分离架构，**服务端、管理端与 C 端用户应用** 源码完整开放。

服务端基于 **Spring Boot 2.6.11**（**Java 8**）与 **MyBatis-Plus** 构建，采用多模块单体工程，负责 REST 接口、数据库访问，以及短信、对象存储、支付、WebSocket、文件上传等外部能力。  
管理端基于 **Vue 3 + Element Plus + Vite** 开发，登录页品牌为「**省钱兄手办盲盒商城**」，供平台运营在电脑浏览器中维护 **商品与分类、订单与售后、抽奖套系、福利活动、赏袋发货、用户与财务、装修与系统配置**。  
用户端基于 **uni-app（Vue 3）** 开发，应用名「**手办商城**」，覆盖 **H5** 与微信小程序。底部导航为 **首页 · PLUS赏 · 福利 · 商城 · 我的**。


- **官方网站开源计划**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **开源计划**：[https://opensource.xiansqx.cn](https://opensource.xiansqx.cn)
- **官方文档**：[功能说明与运行教程](docs/服务端-运行教程.md)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-shoubanshop.git](https://gitee.com/maxiaodong1996/sqx-shoubanshop.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-shoubanshop.git](https://github.com/yuyang7816/sqx-shoubanshop.git)


## **2. 移动端界面预览**

以下截图来自当前项目用户端 H5（`https://shoubanshop.xianmaxiong.com`）。

<div align="center">

<table>
<tr>
<td align="center" style="padding:4px 6px;"><img src="https://tu.mianyazuju.com/2026/11/23/9461ec07-4757-40bb-a287-dc0556ff6340.png" width="148" alt="首页" style="display:block;border-radius:6px;" /><br/>首页</td>
<td align="center" style="padding:4px 6px;"><img src="https://tu.mianyazuju.com/2026/11/23/8ef58840-3704-49df-9082-d14c6a22ce5d.png" width="148" alt="PLUS赏" style="display:block;border-radius:6px;" /><br/>PLUS赏</td>
<td align="center" style="padding:4px 6px;"><img src="https://tu.mianyazuju.com/2026/11/23/1e8daa1e-1ea9-40ce-8d11-eabf38d9b92d.png" width="148" alt="福利" style="display:block;border-radius:6px;" /><br/>福利</td>
<td align="center" style="padding:4px 6px;"><img src="https://tu.mianyazuju.com/2026/11/23/e8df4602-8834-4a84-8e0f-402cef35f87e.png" width="148" alt="商城" style="display:block;border-radius:6px;" /><br/>商城</td>
<td align="center" style="padding:4px 6px;"><img src="https://tu.mianyazuju.com/2026/11/23/066135ad-09d1-4245-a976-f0c4224e1816.png" width="148" alt="我的" style="display:block;border-radius:6px;" /><br/>我的</td>
</tr>
</table>

</div>

## **3. 开源说明**

> **【省钱兄科技｜开源计划启动】**
>
> 八年沉淀，我们将分批次开源全套由 AI 辅助开发的系统源码。  
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **4. 快速开始**

建议顺序：**先服务端，再管理端，最后用户端。** 管理端和移动端都要等服务端已经启动，才能登录和加载数据。

**说明：** 仓库里**不包含** `node_modules`（体积大、随系统生成）。克隆或下载后，在 **`shouban_admin`**、**`shouban_uniapp`** 目录下按需执行 `npm install`。详细步骤见下方与 [docs](docs/管理端-运行教程.md) 中的运行教程。

### **4.1 服务端**

安装 **JDK 8**、**Maven 3.8+**、**MySQL 8**。新建空库 **`shoubanshangcheng`**，导入一份完整库文件 [`shouban_server/db/shoubanshangcheng.sql`](shouban_server/db/shoubanshangcheng.sql)。文件里含表结构、菜单、商品、赏套、帮助文章等运营数据，以及管理员 `admin` / `123456`。买家账号、订单、钱包没有放进开源库。

本地连接信息在 **`shouban_server/sqx-application/src/main/resources/application-dev.yml`** 中配置，**JDBC 里的库名须与建库名相同**。逐步点击说明见 [服务端运行教程](docs/服务端-运行教程.md)。

默认配置文件 [`application.yml`](shouban_server/sqx-application/src/main/resources/application.yml) 中默认 **端口 9294**，上下文路径 **`/sqx_fast`**。文件里当前激活的是 **`prod`**，本地开发请改为 **`dev`**，并按本机环境修改数据源账号密码。

在 `shouban_server` 目录执行 Maven 打包后，运行 **`com.sqx.SqxApplication`**（入口模块 `sqx-application`）。控制台出现 Spring Boot 启动完成及 **「初始化系统配置...」** 日志即表示启动完成。接口文档（Knife4j / SpringDoc）：`http://127.0.0.1:9294/sqx_fast/doc.html`。

Redis 在配置中可按需开启（`sqx.redis.open`）。未开启时使用进程内缓存，本地联调可以不安装 Redis。

更完整的模块划分与接口约定见 [服务端功能说明](docs/服务端-功能说明.md) 与 [`shouban_server/README.md`](shouban_server/README.md)。

### **4.2 管理端**

安装 **Node.js**（建议 18+ LTS）。进入 `shouban_admin` 目录，**首次运行前**安装依赖并启动：

```bash
cd shouban_admin
npm install
npm run dev
```

开发站点默认端口 **5190**（见 `vite.config.js`）。仓库里的 `.env.development` 当前指向线上接口。本地联调时，把 `VITE_API_BASE_URL` 改为 `/sqx_fast/`，并让 `VITE_API_PROXY_TARGET` 指向本机服务端（`http://127.0.0.1:9294`）。

演示管理端账号：`admin` / `123456`（以库中 `sys_user` 为准）。登录页名称为「**省钱兄手办盲盒商城**」。

### **4.3 用户端（C 端）**

**HBuilderX（推荐）：** 打开 `shouban_uniapp` 目录，运行到浏览器或微信开发者工具。应用名称是「**手办商城**」，底部为 **首页 · PLUS赏 · 福利 · 商城 · 我的**。

**命令行：**

```bash
cd shouban_uniapp
npm install
npm run dev:h5
```

开发时请确认 [`shouban_uniapp/common/config.js`](shouban_uniapp/common/config.js) 指向本机。仓库里电脑浏览器默认是 `/sqx_fast`，由 Vite 转发到 `127.0.0.1:9294`。

开源库没有预置买家。注册需要短信验证码，请先在管理端配好短信平台后再注册。微信、支付、对象存储的密钥也在管理端系统配置中填写。

## **5. 文档**

| 想做的事 | 打开哪一份 |
|---|---|
| 把服务端跑起来 | [服务端运行教程](docs/服务端-运行教程.md) |
| 看服务端能做什么 | [服务端功能说明](docs/服务端-功能说明.md) |
| 把管理端跑起来 | [管理端运行教程](docs/管理端-运行教程.md) |
| 看管理端能做什么 | [管理端功能说明](docs/管理端-功能说明.md) |
| 把用户端跑起来 | [用户端运行教程](docs/用户端-运行教程.md) |
| 看用户端能做什么 | [用户端功能说明](docs/用户端-功能说明.md) |

## **6. 目录结构**

仓库根目录只放三端代码、说明和协议。编译出来的 `target`、`dist`、`unpackage`、`node_modules` 是运行时生成的，不需要提交。

### **6.1 仓库根目录**

| 路径 | 是什么 |
|---|---|
| `shouban_server` | **服务端**。接口、权限、支付、消息、商城与抽赏业务 |
| `shouban_admin` | **管理端**。平台运营在电脑浏览器里打开的后台 |
| `shouban_uniapp` | **用户端（C 端）**。首页、PLUS赏、福利、商城与个人中心 |
| `docs` | 功能说明、运行教程与界面预览图 |
| `LICENSE` | Apache License 2.0 全文 |

### **6.2 服务端 `shouban_server`**

| 路径 | 是什么 |
|---|---|
| `sqx-application/src/main/java/com/sqx/SqxApplication.java` | 启动入口（`sqx-application` 模块） |
| `sqx-modules/sqx-app` | 手办业务：商城、一番赏、PLUS赏、福利、赏袋、钱包、客服 |
| `sqx-modules/sqx-system` | 系统模块：登录、菜单、配置、字典、日志 |
| `sqx-common` | 支付、文件、短信、Redis、Shiro、WebSocket 等公共组件 |
| `sqx-application/src/main/resources` | `application.yml`、`application-dev.yml` 等 |
| `db/shoubanshangcheng.sql` | 开源整库：表结构、运营数据和后台管理员 |

### **6.3 管理端 `shouban_admin`**

| 路径 | 是什么 |
|---|---|
| `src/views/DashboardView.vue` | 数据统计 |
| `src/views/business` | 商品、订单、售后、抽奖、福利、赏袋、优惠券、装修、客服 |
| `src/views/user` | C 端用户 |
| `src/views/settings` | 运费、物流、邀请、客服等经营设置 |
| `src/views/system` | 管理员、角色、菜单、权限、字典、日志、系统配置 |
| `src/router/routes.js` | 后台菜单与路由 |
| `vite.config.js` | 开发端口 `5190`、接口代理 |

### **6.4 用户端 `shouban_uniapp`**

| 路径 | 是什么 |
|---|---|
| `pages/index` | 首页、PLUS赏、福利、一番赏、商品详情与确认订单 |
| `pages/Mall` | 商城列表与搜索 |
| `pages/my` | 我的：订单、赏袋、钱包、优惠券、邀请与设置入口 |
| `pages/plusCoin` | PLUS 币与明细 |
| `pages/public` | 登录、注册、找回密码 |
| `my` | 订单、赏袋、赏屋、钱包、地址、客服、协议等子包 |
| `common/config.js` | 接口地址 |
| `pages.json` | 页面路由与底部导航 |
| `manifest.json` | 应用名称「手办商城」、小程序与 H5 配置 |

界面组件使用 **uView Plus**，覆盖商品浏览、抽赏、赏袋发货、支付、钱包与在线客服等完整 C 端流程。

## **7. 核心特性与技术栈**

### **7.1 核心特性**

· **首页搜索、轮播、分类入口、发货须知与新人攻略**  
· **商城：分类、品牌、规格、商品详情、下单、物流与售后**  
· **PLUS 赏：套系、单抽 / 五抽 / 十抽、赏品入赏袋**  
· **一番赏：套系、箱子、赏品与抽赏记录**  
· **福利：官方赏屋、玩家赏屋、福利转盘、福利任务、CDK 兑换**  
· **赏袋查看与申请发货，订单状态（待发货 / 已发货 / 售后）**  
· **PLUS 币、钱包余额、充值、提现与优惠券**  
· **邀请好友与推广收益**  
· **在线客服、消息中心、帮助中心与意见反馈**  
· **管理端商品 / 抽奖 / 福利 / 订单 / 用户 / 财务 / 装修 / 系统配置**  
· **图片上传（`POST /sqx_fast/file/upload`）**

业务细节见 [服务端功能说明](docs/服务端-功能说明.md) 与 Knife4j `doc.html`。

版本以仓库里的配置文件为准。没写死版本号的，按上文快速开始安装对应大版本即可。

### **7.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端 |
| 框架 | **Spring Boot** | **2.6.11** | 提供网页接口，默认端口 `9294`，路径 `/sqx_fast` |
| 持久化 | **MyBatis-Plus** | **3.5.3** | 读写 MySQL |
| 构建 | **Maven** | 3.8 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 8.0 及以上 | 业务数据，脚本见 `sql/` |
| 连接池 | **Druid** | 随工程 | 管理数据库连接 |
| 缓存 | **Redis / Redisson** | 可选 | 登录态、缓存等；可关闭 |
| 接口文档 | **Knife4j / SpringDoc** | 随工程 | 浏览器打开 `doc.html` |
| 安全 | **Shiro + JWT** | 随工程 | 管理端与 App 认证 |
| 对象存储 | 本地 / **阿里云 OSS** 等 | 随工程 | 商品图、赏品图、聊天图等 |
| 支付 | 微信、支付宝等 | 随工程 | 商城订单、抽赏。密钥需自行申请 |
| 实时 | **WebSocket** | 随工程 | 在线客服 |

### **7.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | 18+ 推荐 | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | **3.5** | 后台每一个页面 |
| 构建 | **Vite** | **5.4** | 开发时热更新，默认端口 `5190` |
| 界面组件 | **Element Plus** | **2.11** | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | **4.x** | 登录页、看板和各业务页的地址 |
| 状态 | **Pinia** | **3.x** | 记住登录等信息 |
| 请求 | **Axios** | **1.9** | 把操作发给服务端 |

### **7.4 用户端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app** | Vue 3 | 同一套页面可运行到浏览器、微信小程序、App |
| 开发工具 | **HBuilderX** 或 CLI | 正式版 | 编译并运行 |
| 界面组件 | **uView Plus** | 随工程 | 按钮、表单、图标、弹窗等 |
| 浏览器预览 | H5 | `npm run dev:h5` | 电脑上看用户端 |
| 微信小程序 | 微信开发者工具 | 可选 | 需自己的小程序 AppId |

## **8. 开源与安全说明**

本仓库提交前请自查敏感信息：

| 类型 | 处理方式 |
|---|---|
| 数据库账号 | `application.yml` 默认激活 `prod`。本地请改为 `dev`，只在本机私有配置里填写真实账号。公开仓库前把生产数据源改成占位 |
| JWT 密钥 | `application.yml` 中的 `sqx.jwt.secret` **上线前必须修改** |
| 管理端 / 用户端默认接口 | 仓库里的开发配置目前指向线上域名。本地联调请改回 `127.0.0.1:9294`，勿把含生产密码的私有配置提交到 Git |

若你曾在公开仓库误提交过密码，请**立即轮换**数据库、微信、支付宝、OSS 等全部密钥。

## **9. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **10. 社区与支持**

运行、二次开发或商务合作，可以联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **4. 快速开始** 和 `docs` 里的运行教程排查。短信、微信、支付、对象存储等密钥需要自行申请，并在管理端系统配置中填写。仍解决不了时，可通过官方渠道说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。  
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
