# 威勒商城（Weile Mall）

> 面向建材 / 空间饰面材料行业的三端一体商城系统：**微信小程序（展示与留资）+ 管理后台 + Java 后端**。
> 基于若依（RuoYi 3.7）与若依商城（mall）二次开发，小程序端基于 Shopro B2C 模板改造。

---

## 一、项目定位

威勒商城是「产品展示 + 案例内容 + 沉浸式选样 + 预约留资 + 会员与分销」型的行业商城，不是通用电商货架。

| 能力 | 状态 |
|---|---|
| 产品中心（分类 / 搜索 / 网格与列表双视图 / 详情） | ✅ 后端 + 小程序页面已落地，待真机验收 |
| 产品介绍（与商品同结构，**无支付**） | ✅ 后端 + 详情页已落地（`product_type=2`） |
| 视频案例（系列分类 / 瀑布流 / 全屏播放 / 互动） | ✅ 后端 + 管理端 + 小程序页面已落地，视频播放待 D14 凭证 |
| VR 演示厅（花色选样 / 空间场景） | ✅ 后端 + 管理端 + 小程序已落地（D1 图片切换方案，素材待运营上传） |
| 预约申请（留资 + 后台跟进） | ✅ 后端 + 管理端 + 小程序页面已落地 |
| 会员（id 号 / 点数 / 积分 / 二维码 / 券 / 收藏） | ✅ 后端 + 小程序页面已落地 |
| 首页装修（轮播 / 宫格 / 企业名片 / 介绍卡） | ✅ 后端聚合接口 + 管理端配置 + 小程序首页已落地 |
| 分销（代理申请 / 推广 / 佣金 / 提现） | ✅ 前后端 + 管理端 + 小程序页面已落地，闭环（分享绑定/自动入佣/结算/提现）已打通 |
| 商品交易（购物车 / 下单 / 支付 / 售后） | 已有完整链路，**当前不作为主入口暴露** |

**明确不做**：AI 功能（AI 换家 / AI 设计）、SaaS 多租户与任何 SaaS 相关能力。

---

## 二、仓库结构

```
weile-mall/
├── docs/                       # 文档中心（调研、设计、契约、方案）
│   ├── 00-文档索引与阅读指南.md
│   ├── 01-参考小程序页面与功能清单.md
│   ├── 02-微信小程序现状盘点.md
│   ├── 03-管理端与后端现状盘点.md
│   ├── 04-UI视觉与交互规范.md
│   ├── 05-功能差距与三端改造范围.md
│   ├── 06-存量能力复用映射.md
│   ├── 07-数据模型设计草案.md
│   ├── 08-接口契约清单.md
│   ├── 09-七牛云对象存储对接方案.md
│   ├── 10-实施路线与验收标准.md
│   ├── 11-范围排除与风险登记.md
│   ├── 12-二次核对发现记录.md
│   ├── 13-阻塞项修复与S1实施记录.md
│   ├── 14-架构与模块说明.md        # 源码阅读：三端架构、鉴权、分页、存储、定时任务
│   ├── 15-功能清单与复用性评估.md   # 源码阅读：功能清单 + 直接复用/改名复用/需新开发
│   ├── 16-仓库概览.md              # 一页速览：用途、三个关键目录、一条边界
│   ├── 17-小程序参考功能清单（截图逐屏复核）.md
│   ├── 18-小程序改造方案（样式·功能·三端配套）.md
│   ├── 19-产品介绍模块设计说明.md
│   ├── 20-视频案例与七牛云对象存储调研.md
│   ├── 21-范围边界说明.md          # AI 不做 / SaaS 不做 / 分销保留
│   └── 小程序参考/              # 参考小程序真机截图（18 张）
├── uniapp-mall/                # 微信小程序 / H5（uni-app + Vue3 + Pinia）
├── vue-admin/                  # 管理后台（RuoYi-Vue + Vue2 + Element UI）
├── java-backend/               # 后端（RuoYi 3.7 + Spring Boot 2.2 + MyBatis-Plus）
├── AGENTS.md                   # 面向 AI / 协作开发者的工程约定
└── README.md
```

> **关于 `agents.md`**：本仓库的协作约定文件沿用既有命名 `AGENTS.md`（内容即项目背景、模块边界、开发约定、常用命令、注意事项）。
> 不再另建小写 `agents.md`，避免 Windows / macOS 大小写不敏感文件系统上出现同名冲突。

---

## 三、技术栈

### 3.1 小程序端 `uniapp-mall`

| 项 | 版本 / 说明 |
|---|---|
| 框架 | uni-app `3.0.0-3061820230117001` |
| Vue | **Vue 3.2.45** |
| 构建 | Vite 3.2.4 |
| 状态 | Pinia 2.0.24 + `pinia-plugin-persist-uni` |
| 请求 | `luch-request` 3.0.8（封装于 `src/sheep/request/index.js`） |
| 富文本 | `mp-html` |
| 样式 | SCSS（`src/sheep/scss`，CSS 变量 + 主题类机制） |
| 打包平台 | 微信小程序（主）、H5 |

### 3.2 管理端 `vue-admin`

| 项 | 版本 / 说明 |
|---|---|
| 框架 | **Vue 2.6.12** |
| 路由 | vue-router 3.4.9（history 模式） |
| 状态 | Vuex 3.6.0 |
| UI | Element UI 2.15.8 |
| 构建 | vue-cli 4.4.6 / webpack 4 |
| 富文本 | quill 1.3.7（`src/components/Editor`） |
| 图表 | echarts 4.9.0 + v-charts |
| 菜单 | **后端动态下发**（`GET /getRouters`，组件路径存 `sys_menu.component`） |

### 3.3 后端 `java-backend`

| 项 | 版本 / 说明 |
|---|---|
| 基础框架 | RuoYi **3.7.0**（单体版，非微服务） |
| JDK | **Java 8** |
| Spring Boot | 2.2.13.RELEASE |
| ORM | MyBatis-Plus 3.4.0 + PageHelper |
| 数据库 | MySQL（utf8mb4） |
| 缓存 | Redis（Lettuce） |
| 对象存储 | **`StorageService` 统一抽象**：`AliyunOssStorage`（存量图片）+ `QiniuStorage`（视频/封面），`StorageRouter` 按 `biz` 前缀路由；七牛真实凭证未配 |
| 支付 | 微信支付 `wechatpay-java 0.2.9`（JSAPI），代码保留、小程序入口隐藏 |
| 短信 | 阿里云短信 `dysmsapi20170525` |
| 工具 | hutool 5.7.13、fastjson 2.0.43、MapStruct 1.4.2 |

**模块划分**

| 模块 | 职责 |
|---|---|
| `ruoyi-admin` | 启动模块、系统/监控/通用 Controller、全部 yml 配置 |
| `ruoyi-common` | 通用工具（`OssUtils`、`RedisService`、`FileUploadUtils`）、枚举、`BaseAudit` |
| `ruoyi-framework` | 安全（`SecurityConfig`、`TokenService`）、数据源、拦截器 |
| `ruoyi-system` | 若依系统域（用户/角色/菜单/配置/字典/公告/日志） |
| `ruoyi-quartz` | 定时任务框架 |
| **`ruoyi-mall`** | 商城业务（`manager` 管理域 + `h5` 小程序接口 + `wechat` 支付 + `sms`） |

---

## 四、本地启动

### 4.1 环境要求

| 项 | 版本 |
|---|---|
| JDK | 8 |
| Maven | 3.6+ |
| MySQL | 5.7 / 8.0 |
| Redis | 5.0+ |
| Node.js | **16.13.1**（小程序 README 指定） |
| 包管理 | npm（或 pnpm） |

开发环境统一使用 `192.168.31.7` 上的 MySQL 与 Redis（**Redis 用 db 4**，避免与其他项目串数据）：

| 服务 | 地址 | 账号 / 库 | 密码 |
|---|---|---|---|
| MySQL | `192.168.31.7:3306` | 库与用户均为 `weile-mall` | `XhsNfHHkCK3BmPhR` |
| Redis | `192.168.31.7:6379` | **database `4`** | `qwer1234` |

> 开发环境允许明文密码。规范见 [AGENTS.md](./AGENTS.md) 第 6 章。

### 4.2 后端

```bash
cd java-backend

# 1. 准备配置（application-dev.yml 不入库，需从模板复制）
cp ruoyi-admin/src/main/resources/application-dev.yml.example \
   ruoyi-admin/src/main/resources/application-dev.yml
# 然后按 AGENTS.md §6.1 填写数据库与 Redis 密码
```

**数据库不需要手工导入 SQL** —— 已接入 **Flyway**，应用启动时自动完成建表与初始化数据：

| 迁移脚本 | 内容 | 说明 |
|---|---|---|
| `V1__init_baseline.sql` | 45 张表结构 + 若依/商城初始化数据 | 全部 `CREATE TABLE IF NOT EXISTS` |
| `V2__init_address.sql` | `address` 表 + 56923 条省市区数据 | 大表数据单独成版本 |
| `V3__coupon_permission.sql` | 领券记录按钮权限码 + 超管授权 | 增量迁移示例 |
| `V4__product_intro_param.sql` | `pms_product` 加 6 字段 + `pms_product_param` | 支撑产品介绍与商品参数 |
| `V5__create_cms_video.sql` | 视频案例域 3 张表 | `cms_video_category` / `cms_video_case` / `cms_video_interaction` |
| `V6__cms_video_menu.sql` | 「内容管理」菜单 + 视频案例/系列权限 | 管理端动态菜单 |
| `V7__cms_video_list_perm.sql` | 补两个列表查询权限码 | 非超管角色必需 |
| `V8__appointment_member_point.sql` | `ums_feedback` 加字段 + 会员点数 + 收藏 + 会员申请表 | 支撑预约/收藏/会员申请 |
| `V9__create_mkt_distribution.sql` | 分销 4 表 + 默认佣金规则 | 分销商/佣金/提现 |
| `V10__mkt_member_menu.sql` | 「分销管理」+「会员申请」菜单；「意见反馈」改名「预约申请」 | 管理端动态菜单 |
| `V11__feedback_edit_perm.sql` | 补 `ums:feedback:edit` 权限码 | 预约处理按钮 |
| `V12__feedback_remove_perm.sql` | 补 `ums:feedback:remove` 权限码 | 预约删除按钮 |
| `V13__home_company_config.sql` | 首页/企业名片 6 个 `sys_config` 默认项 | 首页聚合接口数据源 |
| `V14__create_mkt_share_log.sql` | 分销分享埋点表 `mkt_share_log` | 分享记录与推广关系绑定 |
| `V15__create_cms_vr.sql` | VR 演示厅 4 表 + 筛选维度预置 | VR 场景/材质/户型/筛选 |
| `V16__cms_vr_menu.sql` | VR 演示厅菜单 + 20 权限码 + 超管授权 | 管理端动态菜单 |
| `V17__admin_permission_gap.sql` | 补齐 39 个缺失权限码 + 超管授权 | 管理端权限对齐 |
| `V18__create_cms_chat.sql` | 在线客服 4 表 + `mall.chat` 默认配置 | 会话/消息/外部平台/推送日志 |
| `V19__cms_chat_menu.sql` | 「在线客服」菜单 + 12 权限码 + 超管授权 | 管理端动态菜单 |
| `V20__create_cms_video_comment.sql` | 视频评论表 + `cms_video_case.comment_count` | 评论存储与计数 |
| `V21__cms_video_comment_menu.sql` | 「视频评论」菜单 + 4 权限码 + 超管授权 | 管理端动态菜单 |
| `V22__cms_video_comment_audit_default.sql` | `audit_status` 默认值改为 0 | 评论先审后发 |
| `V23__mkt_distribution_second_level.sql` | 默认佣金规则 `rate2` 由 0 改为 0.05 | 二级分销生效 |
| `V24__video_comment_hardening.sql` | 评论回复目标两列 + `mall.comment` 评论配置 | 评论加固（嵌套回复/敏感词/频率） |
| `V25__video_download_limit.sql` | 下载记录表 + `mall.videoDownload` 配置 + 下载记录菜单 | 视频下载频控与统计 |
| `V26__member_wallet_balance.sql` | 会员钱包余额列 + 余额流水表 + 余额流水菜单 | 佣金转余额接入钱包 |
| `V27__vr_tools_config.sql` | `sys_config.mall.vr` 默认配置 | VR 调色盘 + 背景音乐 |
| `V28__vr_kujiale_link.sql` | `cms_vr_scene.kujiale_url` 列 | VR 演示厅兼容酷家乐 3D 链接 |
| `V29__product_service_config.sql` | `sys_config.mall.productService` 默认配置 | 产品详情服务保障 |
| `V30__poster_config.sql` | `sys_config.mall.poster` 默认配置 | 分享海报背景图可配置 |
| `V31__appointment_promo_config.sql` | `sys_config.mall.appointmentPromo` 默认配置 | 预约页营销长图（此前库中无该 key，区块永不展示） |
| `V32__home_menus_fourth_item.sql` | `sys_config.mall.homeMenus` 补第 4 格 | 首页宫格补齐 4 格（第 4 格 = VR演示厅） |
| `V33__admin_missing_pages_menu.sql` | 会员点数维护 / 积分流水 两个菜单 | 补齐「有接口、无入口」的管理端页面 |
| `V34__share_log_permission.sql` | 分享记录查询 / 导出 权限码 | 配合 `ShareLogController` |
| `V35__share_log_page_menu.sql` | 分享记录页面菜单 + `system:oss:upload` 权限码 | 管理端分享记录页 |
| `V36__vr_filter_space_style.sql` | VR 筛选维度「空间场景风格」 | 花色模式筛选维度补齐 |
| `V37__case_all_tab_config.sql` | `sys_config.mall.caseAllTab` 默认 `'0'` | 案例「全部」tab 默认隐藏，运营改成 1 即可恢复 |
| `V38__remove_framework_branding.sql` | `sys_user.nick_name` / `sys_dept.dept_name` / `sys_dept.leader` / `sys_notice.notice_title` 去框架名种子数据 | 全站去 ruoyi/若依 品牌；**仅改数据行、不动表结构；幂等；脚本头注有回滚 SQL** |
| `V39__operlog_method_desensitize.sql` | 改写 `sys_oper_log.method` **2 行历史审计记录**，去掉包名、只留「类名.方法名()」 | 操作日志脱敏；**仅改数据行、不动表结构；幂等；脚本头注有回滚 SQL（脚本本身无法还原包名，需从备份恢复）** |

> **当前迁移基线：V39**（`flyway_schema_history` 最高版本 39，共 39 条）。
> V38 / V39 都只改数据行、不动表结构，且是幂等 `UPDATE`；两个脚本头部都写了回滚 SQL。

```bash
# 2. 打包并启动（首次启动会自动执行全部迁移，约 1 分钟）
mvn clean package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar --spring.profiles.active=dev
```

启动日志应包含：

```
Flyway Community Edition 6.0.8
Current version of schema `weile-mall`: << Empty Schema >>
Migrating schema `weile-mall` to version 1 - init baseline
Migrating schema `weile-mall` to version 2 - init address
Successfully applied 2 migrations to schema `weile-mall`
Started RuoYiApplication in ...
```

第二次及以后启动会显示 `Schema is up to date. No migration necessary.`（幂等）。

> **profile 说明**：启动**必须**带 `--spring.profiles.active=dev`，否则读不到 `application-dev.yml`
> 里的 MySQL / Redis（**db 4**）连接信息而根本起不来。`application-dev.yml` **不入库**，
> 需从 `application-dev.yml.example` 复制后按 [AGENTS.md](./AGENTS.md) §6.1 填写（见本节第 1 步）。
>
> **当前库已是 V39**，此时启动日志应为：
> `Successfully validated 39 migrations` → `Current version of schema 'weile-mall': 39`
> → `Schema 'weile-mall' is up to date. No migration necessary.`
>
> ⚠️ 迁移脚本**只增不改**：已提交过的 `V*.sql` 禁止修改（checksum 变了启动直接失败），
> 改内容必须新增版本号；禁止 `flyway clean`。

**新增表 / 改表一律新增迁移脚本**，不要手工改库、也不要改 `sql/数据和结构.sql`（那是基线）：

```
ruoyi-admin/src/main/resources/db/migration/V3__add_product_type.sql
ruoyi-admin/src/main/resources/db/migration/V4__create_cms_video.sql
```

规则（只增不改、`IF NOT EXISTS`、`INSERT IGNORE`、禁止 `DROP`/`TRUNCATE`、禁止 `flyway clean`）见 [AGENTS.md](./AGENTS.md) §6.3，落地记录见 [docs/13](./docs/13-阻塞项修复与S1实施记录.md) 第十一章。

启动后默认地址：`http://localhost:8080`

> **注意**：`server.servlet.context-path` 若配置了前缀，接口地址需带前缀。小程序 `.env` 中的 `SHOPRO_BASE_URL` 需与之匹配。

### 4.3 管理端

```bash
cd vue-admin
npm install --registry=https://registry.npmmirror.com

# 开发
npm run dev

# 生产构建
# ⚠️ Node 17+ 必须加 --openssl-legacy-provider，否则报
#    error:0308010C:digital envelope routines::unsupported
set NODE_OPTIONS=--max_old_space_size=4096 --openssl-legacy-provider
npm run build:prod
```

默认地址：`http://localhost:8099`。

> ⚠️ **实际配置提醒**：`vue.config.js` 里虽然写了 devServer 代理到 `http://localhost:8080`，
> 但当前 `.env.development` 的 `VUE_APP_BASE_API` 是**绝对地址** `https://mall.ichengle.top/api`（`/dev-api` 那行被注释），
> 因此代理不生效，本地起前端会直连该远端地址。要连本地后端，请把 `VUE_APP_BASE_API` 改成 `/dev-api`。
> `.env.production` 同样是 `https://mall.ichengle.top/api`。
> **菜单由后端下发**，新增页面必须插 `sys_menu` + `sys_role_menu`，否则页面存在但菜单不显示。

### 4.4 小程序

```bash
cd uniapp-mall
npm install --registry=https://registry.npmmirror.com

# 微信小程序
npm run dev:mp-weixin
# H5
npm run dev:h5
```

微信小程序：用微信开发者工具打开 `uniapp-mall/dist/dev/mp-weixin`。

**接口地址配置**（`uniapp-mall/.env`，以仓库实际值为准）：

```ini
SHOPRO_BASE_URL     = https://mall.ichengle.top/api/   # 正式环境
# SHOPRO_DEV_BASE_URL = http://localhost:8080          # 本地后端（当前被注释）
SHOPRO_DEV_BASE_URL = https://mall.ichengle.top/api/   # 开发环境实际值
SHOPRO_APPID        = wx0a5f3d7cabd3ebbf
SHOPRO_STATIC_URL   = local
```

> ⚠️ 要连本地后端，把 `SHOPRO_DEV_BASE_URL` 改成 `http://localhost:8080`（当前 dev 实际指向远端）。
> ⚠️ 小程序 appid 在仓库内有**两处不一致**：`.env` 的 `SHOPRO_APPID = wx0a5f3d7cabd3ebbf`，
> 而 `src/manifest.json` 的 `mp-weixin.appid = wxf336d6b2889047c1`。正式发布前需确认哪一个属于威勒，
> 两处改成同一值（当前状态：**未确认**）。

---

## 五、接口约定（重要）

| 端 | 前缀 | Token 头 | 分页 |
|---|---|---|---|
| 小程序 / H5 免登录 | `/no-auth/**` | 无 | `page`（0 基）+ `size` |
| 小程序 / H5 需登录 | `/h5/**` | `Authorization: <token>`（**无 Bearer**） | 同上 |
| 管理端 **商城域**（pms/oms/ums/act） | `/pms/**`、`/oms/**`… | `Authorization: Bearer <token>` | `page`（0 基）+ `size` → `content`/`totalElements` |
| 管理端 **系统域**（system/monitor） | `/system/**` 等 | 同上 | `pageNum`（1 基）+ `pageSize` → `rows`/`total` |
| 新增 `cms`/`mkt` 域 | `/cms/**`、`/mkt/**` | 同上 | **跟随商城域**（0 基） |

- ⚠️ 本仓库**不使用** `/app-api` 前缀，小程序接口为 `/h5` + `/no-auth`。
- ⚠️ 响应结构**两套并存**：`ResponseEntity<T>`（裸对象，无 `code`）与 `AjaxResult`（`code/msg/data`）。取值方式不同，详见 [02 §7.3](docs/02-微信小程序现状盘点.md)。
- 时间格式：`yyyy-MM-dd HH:mm:ss`。
- ⚠️ **启动前必须先准备 `application-dev.yml`**：该文件被 `.gitignore` 排除（含明文密码），需从 `application-dev.yml.example` 复制后填写。**数据库无需手工导入**，Flyway 会在启动时自动迁移（详见 §4.2）。

---

## 六、文档导航

**建议从这里开始**：[docs/00-文档索引与阅读指南.md](docs/00-文档索引与阅读指南.md)

| 角色 | 阅读顺序 |
|---|---|
| 产品 / 需求 | 01 → 05 → 11 → 10 |
| 前端 | 01 → 04 → 02 → 05 → 08 |
| 后端 | 03 → 06 → 07 → 08 → 09 |
| 架构 / 负责人 | 00 → 05 → 06 → 10 → 11 |
| **所有人动工前** | **12（已订正错误 + 漏点 + 新决策）** |
| **验收 / 交接** | **22（[验收记录与外部边界](docs/22-验收记录与外部边界.md)：环境、实测返回码、走查范围、已知问题、外部边界）** |

**源码阅读与专题调研补全（2026-12 追加，基于实际代码）**：

| 文档 | 内容 |
|---|---|
| [16-仓库概览](docs/16-仓库概览.md) | 一页速览：用途一句话 / 三个关键目录 / 一条边界说明 |
| [14-架构与模块说明](docs/14-架构与模块说明.md) | 三端架构、鉴权链路、两套分页与响应形态、Flyway、存储抽象、定时任务、动态菜单、tabbar 真身 |
| [15-功能清单与复用性评估](docs/15-功能清单与复用性评估.md) | 23 个功能域的三端落地位置 + 「直接复用 / 改名复用 / 需新开发」结论 + 遗留死接口清单 + 未确认项 |
| [17-小程序参考功能清单（截图逐屏复核）](docs/17-小程序参考功能清单（截图逐屏复核）.md) | 18 屏截图逐屏复核：控件、文案、交互，看不清处标注「截图不可辨」 |
| [18-小程序改造方案（样式·功能·三端配套）](docs/18-小程序改造方案（样式·功能·三端配套）.md) | 逐屏「复用 / 改造 / 新增」判定 + 样式令牌核对 + 三端配套清单 + 验收口径 |
| [19-产品介绍模块设计说明](docs/19-产品介绍模块设计说明.md) | 产品介绍的字段 / 接口 / 管理端 / 小程序落地与「同结构、无支付」边界 |
| [20-视频案例与七牛云对象存储调研](docs/20-视频案例与七牛云对象存储调研.md) | 视频域表与接口、存储路由、七牛成本与限制、待确认项 |
| [21-范围边界说明](docs/21-范围边界说明.md) | AI 不做 / SaaS 不做 / 分销保留，逐条给可核查证据 |

---

## 七、当前阶段

**VR 域已闭合，全部开发阶段完成（三端功能全部实施，仅剩真机/凭证验收）。**

已完成：
- 文档基线（docs/00–13）与工程约定（AGENTS.md）
- **阻塞项修复**：`application-dev.yml`、分享 spm 链路、分销 url 前缀、响应形态统一、权限注解补齐
- **S1 存储抽象层**：`StorageService` + 阿里云/七牛双实现 + 视频上传接口（17 个单测通过）
- **Flyway 自动迁移**：V1–V39，空库初始化与重复启动均实测幂等（当前 dev 库已到 V39，重复启动输出 `Schema is up to date`）
- **S2 后端**：产品介绍/商品参数/分类树、视频案例域、预约申请、会员点数/收藏/申请、分销域（申请/佣金/提现）、首页聚合接口、`sys_config` 默认值
- **S3 管理端**：分销 4 页、会员申请、预约申请改造、视频案例/系列 2 页、商品参数内嵌、企业名片 + 首页配置
- **S4 小程序换皮 + 5 tab**：`graphite` 石墨黑主题、5 tab 配置（第 3 项 VR 纯文字）、3 个新 tab 骨架页、卡片描边替代阴影、`wl-*` 换皮工具类
- **S5 小程序页面**：首页（接 `/no-auth/home/index`）、产品中心、产品详情、案例展示、视频详情、我的、预约申请、我的二维码、收藏列表、会员申请
- **S6 分销闭环**：分享 spm 埋点与 `spread_uid` 绑定、订单完成自动入佣（幂等）、结算定时任务（过售后期转可结算）、提现申请/审核/打款全链路、佣金对账修复
- **S7 隐藏项与回归**：商城链路入口隐藏（购物车/下单/拼团/秒杀/积分/客服/个人钱包/发票/装修/签到/AI 换家），提现/佣金明细/团队/分销订单页对接真实接口，35 项接口冒烟全部通过
- **VR 演示厅域**：V15/V16 迁移、后端 `/no-auth/vr/*` + `/cms/vr*`、管理端 4 页、小程序 `pages/vr/index.vue`（模式 A 花色 + 模式 B 空间场景，D1 图片切换方案），28 项端到端验证通过
- **管理端权限补齐**：V17 迁移、后端 `@PreAuthorize` 与 `sys_menu` 权限码 0 缺口、管理端页面按钮 `v-hasPermi` 补齐（VR/分销/会员申请/预约/设置/订单等）
- **视频会员下载**：`/h5/video/download/{id}` 签名地址（5 分钟有效）、`ums_member.level>0` 会员判定、企业/门店会员申请审核通过自动升级、管理端会员等级切换、小程序下载并保存相册
- **在线客服 + 外部平台对接**：`/h5/chat/{poll,send,read}` REST 轮询、管理端会话管理与回复、外部平台配置（通用 Webhook / 企业微信机器人 / 飞书机器人）、消息异步推送与推送日志、`/no-auth/chat/platform/callback` 入站回推
- **视频评论**：`/no-auth/video/comment/list/{videoId}`、`/h5/video/comment/{videoId}` 发表/回复/删除自己的评论、视频详情 `commentCount` 冗余计数、小程序视频详情页评论弹层、管理端「内容管理 → 视频评论」审核与删除
- **二级分销（rate2 生效）**：V23 默认 `rate2=5%`，订单完成同时生成一级/二级佣金流水（各自按 `order_id+level` 幂等，二级上级须为正常分销商、防成环）、分销中心团队统计按一级/二级拆分、明细与分销订单返回层级文案、管理端佣金流水按层级筛选；收尾：一级不成立时二级不入佣，我的团队支持一级/二级成员切换（二级成员带 `referrer_nickname`）
- **视频评论加固**：V24 支持回复某条回复（嵌套指向，展示按顶级评论聚合）；敏感词过滤、长度上限、每分钟/每天频率限制可配置（`sys_config.mall.comment`，管理端「内容配置 → 评论配置」）
- **视频下载频控与统计**：V25 每次下载写入 `cms_video_download_log`，单会员每天下载上限可配置（`sys_config.mall.videoDownload.maxPerDay`，0 不限制），管理端「内容管理 → 下载记录」可查询
- **佣金转余额接入钱包**：V26 新增 `ums_member_account.money_balance` 与 `ums_member_balance_log`，转余额真实入账并写流水；小程序钱包页/佣金页转余额、管理端「余额流水」页与会员列表余额/佣金真实展示
- **VR 演示厅体验优化**：V27 新增 `sys_config.mall.vr`，小程序 VR 页右下角调色盘（色板叠加色调）与背景音乐开关，管理端「内容配置 → VR演示厅」维护
- **分享海报恢复可用**：`platform.share.methods` 恢复 `poster`，内置邀请海报模板（纯色背景 + 头像昵称 + 带 `spm` 邀请二维码），不依赖缺失静态背景图
- **VR 演示厅兼容酷家乐**：V28 新增 `cms_vr_scene.kujiale_url`，管理端 VR 场景可填写酷家乐分享链接（仅 `kujiale.com` 域名校验），小程序 VR 页「酷家乐」按钮/空态入口走 web-view（H5 直接跳转）打开 3D 全景
- **产品详情服务保障（D21）**：V29 新增 `sys_config.mall.productService`，商品详情接口返回 `service` 数组，管理端「内容配置 → 服务保障」维护保障项，小程序详情页「保障」区块展示
- **分享海报背景图可配置**：V30 新增 `sys_config.mall.poster`（`{bg}`），管理端「内容配置 → 分享海报」上传背景图，小程序邀请海报优先用配置背景图，未配置/加载失败降级纯色

未开始/待验收：
- 七牛真实凭证未配（D14），视频上传/播放未真实联调
- VR 场景/材质/户型素材待运营在管理端上传
- 小程序真机 / 开发者工具视觉验收（微信端登录、分享、横屏 VR）
- 微信小程序 / 服务号凭证未提供 → 会员二维码（D08）等微信能力未验

> 管理端页面浏览器实操验收已于 2026-12-26 第二轮完成，详见 [docs/22](docs/22-验收记录与外部边界.md)、
> [docs/23](docs/23-缺陷修复与品牌清理记录.md)、[docs/24](docs/24-第二轮视觉差异修复记录.md)。

### 上线前必须由用户提供的东西（阻塞项）

这些不是代码能补的，必须由需求方提供后才能完成上线：

| # | 需要的东西 | 缺它会怎样 | 改在哪 |
|---|---|---|---|
| 1 | 微信小程序 AppID + AppSecret、服务号 AppID + 密钥 | 微信登录 / 分享 / 会员二维码 / 微信支付与退款回调不可用 | `uniapp-mall/.env` 的 `SHOPRO_APPID`；后端微信支付与公众号配置 |
| 2 | **备案域名 + 后端 HTTPS 域名** | **分享链接、邀请海报二维码、微信退款回调仍指向旧域名 `mall.ichengle.top`** —— 分享出去的链接会指到别人家；邀请海报会把旧域名印在用户看到的图上；退款回调地址不对会导致退款回调失败 | `uniapp-mall/.env`（`SHOPRO_BASE_URL` / `SHOPRO_DEV_BASE_URL` / `SHOPRO_FRONT_DOMAIN`）、管理端 `.env.development` / `.env.production` 的 `VUE_APP_BASE_API`、后端 `notifyUrl` 等微信配置 |
| 3 | 七牛云 AK / SK | 视频案例上传、视频与封面走七牛存储不可用 | 后端对象存储配置（`StorageService` → `QiniuStorage`） |
| 4 | 阿里云 OSS AK / SK | 存量图片上传 / 轮播图 / 商品主图不可用 | 后端 `AliyunOssStorage` 配置 |
| 5 | 阿里云短信 AK / SK | 短信验证码与通知发不出去 | 后端短信配置 |
| 6 | 商品图片与商品参数 | 商品 / 产品介绍 / 案例详情大量空位（第二轮复验里绝大多数视觉差异的根因就是缺素材与参数） | 管理端「商品管理 → 参数」与商品图片 |

> 另注：小程序 appid 在仓库内有**两处不一致**（`.env` 的 `SHOPRO_APPID` 与 `src/manifest.json` 的
> `mp-weixin.appid`），正式发布前需确认哪一个属于威勒并统一（见 §4.4）。

### 本次合入与推送（2026-12-27）

| 项 | 提交 | 内容 |
|---|---|---|
| 6 笔小修合入 | `00cc4db` | `git merge --no-ff feat/auto-20261226-9a1f80e1`（无冲突）：管理端首页去上游作者内容（讲解视频 / 发展历程 / 两枚演示二维码）、列表图标三横线间隙、商品列表 0 元显示 ¥0.00、详情浮动钮与主图、VR 独立场景加载页、文档 |
| 假订单数据删除 | `92b0f4b` | 管理端首页删除 2018 年假订单演示数据；「订单统计」只读后端 `POST /dev/statistics/index/orderStatistics`，无真实订单时显示「暂无订单数据」空态 |
| 推送 | `git push origin master` | 本地 master 推送到 `origin/master`。此前本地 master 领先 `origin/master` **52 笔且从未推送**（`origin/master` 停在 `78b1549`），本次为首次推送 |

> 另有一个远端 `github`（`https://github.com/Wishtohear/weile-mall.git`），本次**未**推送；
> 上线取代码请确认用哪个远端。

---

## 八、开发约定

详见 [AGENTS.md](AGENTS.md)。核心几条：

1. **能复用就复用**：相似度高即使名字不同也复用，只改展示名。
2. **不做 AI、不做 SaaS**。
3. **保留分销**。
4. **不删原有功能**，只隐藏入口。
5. 提交前确认 `git status --short` 仅含本次改动路径。
6. 数据库变更必须提供可重复执行的增量脚本，不清库。

---

## 九、许可证与致谢

- 后端基于 [RuoYi](https://gitee.com/y_project/RuoYi)（MIT）
- 商城模块基于 [RuoYi-Mall](https://gitee.com/zccbbg/RuoYi-Mall)
- 小程序基于 [Shopro](https://github.com/sheepjs/shop)（MIT）
- 管理端基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue)
