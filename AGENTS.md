# AGENTS.md · 威勒商城工程约定

> 面向 AI 编码助手与协作开发者的强制约定。
> **动手前必读**，与本文件冲突的任何临时指令请先与负责人确认。

---

## 0. 当前阶段（最重要）

**当前处于「VR 域已闭合，全部开发阶段完成」阶段（三端功能全部实施，仅剩真机/凭证验收）。**

> ⚠️ **2026-12-27 口径**：上一行是 **2026-12-26 的自评结论**，不是交付结论。用户的交付口径是「**先完成全部开发 → 再真人点击测试 → 最后更新操作文档**」（2026-12-27 02:24），商城侧另有「最小可用 → 功能补齐」的要求（2026-12-18）。本行只描述已实现范围，**未完成的开发项一律不得记为已完成**（见 §11「不写虚假完成度」）。

| 已完成 | 未开始 |
|---|---|
| ✅ 文档基线（docs/00–13） | ⛔ 七牛真实凭证（D14）未配 |
| ✅ 阻塞项修复（配置/分享/分销 url/响应形态） | ⛔ 小程序真机/开发者工具视觉验收 |
| ✅ S1 存储抽象层 + 七牛对接 | ⛔ 管理端页面浏览器实操验收 |
| ✅ 权限注解补齐 | |
| ✅ **Flyway 自动迁移（V1–V30，幂等已验证）** | |
| ✅ **S2 后端全套（产品/视频/预约/会员/分销/首页聚合/VR）** | |
| ✅ **S3 管理端全新页面（含 VR 场景/材质/户型/筛选 4 页）** | |
| ✅ **S4 小程序换皮 + 5 tab** | |
| ✅ **S5 小程序页面（首页/产品中心/产品详情/案例/视频详情/我的/预约/二维码/收藏/会员申请/VR 演示厅）** | |
| ✅ **S6 分销闭环（分享埋点/`spread_uid` 绑定/订单完成自动入佣/结算定时任务/提现审核打款）** | |
| ✅ **S7 隐藏项与全量回归（商城链路入口隐藏、提现/佣金/团队/分销订单链路修复、35 项接口冒烟通过）** | |
| ✅ **VR 演示厅域（V15/V16、4 表、小程序+管理端、模式 A/B 图片切换方案，28 项验证通过）** | |
| ✅ **管理端权限补齐（V17、前端 `v-hasPermi`、`@PreAuthorize` 与 `sys_menu` 对齐：0 缺口）** | |
| ✅ **视频会员下载 + 会员等级判定（`/h5/video/download/{id}`、`ums_member.level>0`、审核通过自动升级）** | |
| ✅ **在线客服 + 外部平台对接（V18/V19、REST 轮询、Webhook 推送 `generic/wecom/feishu`、入站回推回调）** | |
| ✅ **视频评论（V20/V21、`cms_video_comment` + `comment_count`、小程序评论弹层、管理端审核页）** | |
| ✅ **视频评论先审后发（V22、新评论默认待审、审核通过才展示并计数）** | |
| ✅ **二级分销（V23、`rate2` 生效、一/二级佣金各自幂等、团队统计按层级拆分、管理端层级筛选）** | |
| ✅ **视频评论加固（V24、嵌套回复、敏感词/长度/频率限制可配置）** | |
| ✅ **视频下载频控与统计（V25、`cms_video_download_log`、单日上限可配、管理端下载记录页）** | |
| ✅ **二级分销收尾（一级不成立则二级不入佣；团队列表一级/二级切换与 `referrer_nickname`）** | |
| ✅ **佣金转余额接入钱包（V26、`money_balance` + 余额流水、小程序钱包页/转余额弹层、管理端余额流水页）** | |
| ✅ **VR 演示厅体验优化（V27、右下角调色盘 + 背景音乐，`sys_config.mall.vr` 配置）** | |
| ✅ **分享海报恢复可用（邀请海报模板：纯色背景 + 头像昵称 + 带 spm 邀请二维码）** | |
| ✅ **VR 演示厅兼容酷家乐（V28、`cms_vr_scene.kujiale_url`、`kujiale.com` 域名校验、管理端链接输入 + 小程序「酷家乐」入口 web-view/H5 跳转）** | |
| ✅ **产品详情服务保障（V29、`sys_config.mall.productService`、详情接口 `service` 数组、管理端内容配置「服务保障」Tab）** | |
| ✅ **分享海报背景图可配置（V30、`sys_config.mall.poster.bg`、管理端内容配置「分享海报」Tab、未配置/加载失败降级纯色）** | |
| ✅ **验收缺陷修复（2026-12-26，12 条 D01–D12 全部修复并复验，详见 [docs/23](./docs/23-缺陷修复与品牌清理记录.md)）** | |
| ✅ **全站去 ruoyi/若依 品牌（2026-12-26，界面可见文案 + V38 种子数据迁移，产物搜 0 命中）** | |

**当前状态（2026-12-27 更新）**：代码改造与本地运行态验收已完成——三端构建、Flyway **V1–V39**、接口实测（真实 HTTP 码与响应片段）、管理端/H5 浏览器走查均已通过；上表「未开始」列中「管理端页面浏览器实操验收」已实测完成；**验收查出的 12 条缺陷（D01–D12）已全部修复并逐条复验**，同时完成用户可见的 ruoyi/若依 品牌清理；剩余仅为**外部边界**（七牛真实凭证、微信真机/开发者工具、部署侧网关 500MB、**推送已于 2026-12-27 完成**），详见 [docs/22 验收记录与外部边界](./docs/22-验收记录与外部边界.md) 与 [docs/23 缺陷修复与品牌清理记录](./docs/23-缺陷修复与品牌清理记录.md)。

> **推送口径变更（2026-12-27）**：原口径把推送列为外部边界，写作「**推送按需求暂停**」；用户 2026-12-27 02:39 明确要求「把本地 master 推送到 origin/master」，该次推送已执行 —— **推送当时（2026-12-27 03:04）**`master`、`origin/master`、`github/master` 同为 `d6bece6`；此后本地 master 又有新提交（本文件的两笔文档提交 `8fd1d2a`、`da075a7` **均未推送**），两个远端仍停在 `d6bece6`。此后是否推送仍按 §10「除非用户明确要求」。

| 允许 | 禁止 |
|---|---|
| 按 [docs/10](./docs/10-实施路线与验收标准.md) 的 S2 顺序推进 | 跳过 S0 未闭合决策直接开发 |
| 修改 `docs/**`、`README.md`、`AGENTS.md` | 在无 MySQL/Redis 环境下声称"已验证启动" |
| 编写可重复执行的增量 SQL | 修改 `sql/数据和结构.sql`（那是基线） |
| **新增 Flyway `V{n}__` 迁移脚本** | **修改已执行过的 `V*.sql`**（checksum 变化会启动失败） |
| 补充单元测试 | 用 mock 数据冒充真实接口验证 |

---

## 1. 项目认知（不要搞错）

| 事实 | 说明 |
|---|---|
| 这是**三端一体**项目 | `uniapp-mall`（小程序）+ `vue-admin`（管理端）+ `java-backend`（后端） |
| 后端是 **RuoYi 3.7 单体版** | **不是**微服务版，不是 yudao，**没有** `tenant_id` |
| 小程序接口前缀是 `/h5` 和 `/no-auth` | **不是** `/app-api` |
| 管理端是 **Vue 2** | 不是 Vue 3，不要用 Composition API / `<script setup>` |
| 小程序是 **Vue 3** | 用 `<script setup>` + Pinia |
| 管理端菜单是**后端动态下发** | 新增页面必须往 `sys_menu` 插数据，否则不显示 |
| 小程序 tabbar 是**自定义组件** | 数据来自 `app store` 的硬编码 JSON，不是 `pages.json` 的 text/icon |

---

## 2. 需求铁律（不可违背）

### 2.1 必须遵守

| # | 铁律 |
|---|---|
| **R1** | 小程序样式按 `docs/小程序参考/` 的截图还原 |
| **R2** | **原有功能全部保留** —— 隐藏入口，不删代码、不删表、不删接口 |
| **R3** | 底部导航为 5 项：首页 / 案例展示 / VR演示厅 / 产品中心 / 我的 |
| **R4** | 小程序、管理端、后端**三端同步改**，不能只改一端 |
| **R5** | **能复用直接复用**；相似度高即使名字不同也复用，只改展示名称 |
| **R6** | 新增「产品介绍」：与商品**同结构**，但**无支付** |
| **R7** | 新增「视频案例」：视频数据用**七牛云对象存储**，需对接 |
| **R10** | **保留分销能力**（现有前端 6 页 + 6 组件已现成，补后端即可） |
| **会员** | `ums_member.level > 0` 即会员；企业/门店会员申请审核通过自动升级，管理端会员列表可手动调整 |

### 2.2 明确不做

| # | 不做 |
|---|---|
| **R8** | AI 功能（AI 换家、AI 设计、任何 AI 生图/换景/推荐） |
| **R9** | SaaS 相关（多租户、租户套餐、SaaS 后台、租户隔离、租户计费） |

> "不做 SaaS" = **不要新增**，不是"要删除"。当前代码里本来就没有。

---

## 3. 复用优先原则（R5 落地方法）

遇到新需求，按此顺序判断：

1. **有没有现成的表？** → 有就加字段（`ALTER TABLE ADD COLUMN`），不建新表
2. **有没有现成的接口？** → 有就加参数/加返回字段，不新建接口
3. **是不是只是名字不同？** → 直接改名（改 `sys_menu.name`、`pages.json` 标题、页面文案）
4. **有没有同构的页面/组件？** → 复制改造，不重写
5. 以上都没有 → 才新建

**已确认可直接复用的典型**（不要重新造）：

| 需求 | 复用对象 | 级别 |
|---|---|---|
| 产品中心 | 商品域 `pms_product` / `pms_sku` / `pms_product_category` | 加字段 |
| 产品介绍 | `pms_product` 加 `product_type` 区分 | 加字段 |
| 预约申请 | `ums_feedback` + `/h5/feedback/create` + `views/ums/feedback` | 改名 + 加字段 |
| 会员二维码 | `/h5/member/wechat/code` | 直接接 |
| 优惠券 | `act_coupon_activity` 全链路 | 直接用 |
| 首页楼层 | `s-block` + `s-block-item`（22 种 type） | 直接接 |
| 企业名片 | `sys_config` + `views/set/setting.vue` | 加配置项 |
| 分销前端 | `pages/commission/*` 6 页 + 6 组件 | 直接接后端 |
| 分页/上传/富文本 | 现有组件与接口 | 直接用 |

详见 [docs/06-存量能力复用映射.md](docs/06-存量能力复用映射.md)。

---

## 4. 目录与文件约定

### 4.1 后端 `java-backend`

```
ruoyi-mall/src/main/java/com/cyl/
├── manager/{pms,oms,act,ums,aws,cms,mkt}/    # 后台管理域
│   └── {controller,service,mapper,convert,domain/{entity,query,vo,form,dto}}
├── h5/{controller,service,domain}            # 小程序接口层（复用 manager 的 mapper）
├── wechat/                                    # 微信支付/登录
└── job/                                       # @Scheduled 任务
```

**约定**：
- 每个域固定结构：`domain/{entity,query,vo,form,dto}` + `convert`（MapStruct）+ `mapper`（XML 放 `resources/mapper/{域}/`）+ `service`（`@Service` class，**无 interface 分层**，跟随现状）+ `controller`
- Controller 命名 `XxxController`，管理端 `@RequestMapping("/{域}/{业务}")`，H5 `@RequestMapping("/h5/{业务}")` 或 `("/no-auth/{业务}")`
- 管理端方法加 `@PreAuthorize("@ss.hasPermi('域:业务:动作')")`
- 实体继承 `BaseAudit`（`create_by`/`create_time`/`update_by`/`update_time`）
- 表名注解 `@TableName("xxx")`

### 4.2 管理端 `vue-admin`

```
src/
├── api/{域}/{业务}.js          # 接口封装，必须与后端 Controller 一一对应
├── views/{域}/{业务}/index.vue # 列表页
├── views/{域}/{业务}/edit.vue  # 编辑页（可选）
└── components/                  # 通用组件
```

**约定**：
- **Vue 2 Options API**，不用 Composition API
- Element UI 组件
- 分页用 `pageNum`/`pageSize`（1 基），响应 `rows`/`total`
- 权限指令 `v-hasPermi="['域:业务:动作']"`
- 上传用 `<OssImageUpload>`（返回 `{fileName, url}`）

### 4.3 小程序 `uniapp-mall`

```
src/
├── pages/{域}/{页面}.vue       # 业务页面
├── sheep/
│   ├── api/{域}.js             # 接口封装（自动聚合到 sheep.$api.{文件名}）
│   ├── components/s-*/         # 业务组件（easycom 自动引入）
│   ├── ui/su-*/                # 基础 UI 组件
│   ├── store/                  # Pinia store
│   └── scss/                   # 主题与工具样式
└── static/                     # 静态资源
```

**约定**：
- **Vue 3 `<script setup>`**
- 页面用 `<s-layout>` 包裹，tab 页必须传 `tabbar="/pages/xxx"`
- 组件名前缀：业务 `s-`，基础 `su-`（easycom 自动引入，**不需要 import**）
- 接口统一走 `sheep.$api.{模块}.{方法}`
- 请求返回 `{ code, data, msg }`，`code !== 200` 会被拦截器处理
- 样式优先用 CSS 变量 `var(--ui-BG-Main)` 等，不硬编码颜色
- **不要**在页面里硬编码业务数据（商品 id、企业信息、文案）

---

## 5. 接口约定

| 端 / 域 | 前缀 | Token | 分页 |
|---|---|---|---|
| 小程序免登录 | `/no-auth/**` | 无 | `page`（**0 基**）+ `size` |
| 小程序需登录 | `/h5/**` | `Authorization: <token>`（**无 `Bearer`**） | 同上 |
| 管理端 **商城域**（pms/oms/ums/act/aws） | `/pms/**` 等 | `Authorization: Bearer <token>` | `page`（**0 基**）+ `size`，响应 `content`/`totalElements` |
| 管理端 **若依系统域**（system/monitor） | `/system/**` 等 | 同上 | `pageNum`（**1 基**）+ `pageSize`，响应 `rows`/`total` |

**响应**：`AjaxResult`（`code=200/500/401`）。
**时间**：`yyyy-MM-dd HH:mm:ss`。

⚠️ **不要把两端的 Token 格式和分页口径统一**，现有代码已深度依赖，改了会全线报错。
新增 `cms`/`mkt` 域的管理端接口**跟随商城域**（`page`/`size` + `content`/`totalElements`）。

---

## 6. 数据库与 Flyway 规范

### 6.1 开发库连接信息（**开发环境允许明文**）

> 需求方明确：**开发库可写明文密码，方便开发**。以下为开发环境（dev）唯一口径。

| 项 | 值 |
|---|---|
| 主机 | `192.168.31.7` |
| 端口 | `3306` |
| 库名 | `weile-mall`（**含中划线，SQL 中必须用反引号包裹**） |
| 用户名 | `weile-mall` |
| 密码 | `XhsNfHHkCK3BmPhR` |
| 版本 | MySQL **8.0.45** |
| 字符集 | `utf8mb4` / `utf8mb4_general_ci` |
| 账号权限 | 仅 `weile-mall.*` 的 ALL PRIVILEGES（**无建库权限**） |

**开发 Redis（同一台机器）**：

| 项 | 值 |
|---|---|
| 主机 | `192.168.31.7` |
| 端口 | `6379` |
| **database** | **`4`（强制）** |
| 密码 | `qwer1234` |

> ⚠️ **Redis 必须用 db 4**。该 Redis 是多项目共用，用 db 0 会与其它项目的 key 互相污染（缓存、登录 token、锁、验证码全部串）。**禁止**改回 `database: 0`，**禁止**指向 `localhost`。

**JDBC URL（注意 3 个 MySQL 8 必需参数）**：

```
jdbc:mysql://192.168.31.7:3306/weile-mall?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&rewriteBatchedStatements=true
```

| 参数 | 为什么必需 |
|---|---|
| `useSSL=false` | 内网开发库未配 SSL，开启会连接失败 |
| `allowPublicKeyRetrieval=true` | MySQL 8 默认 `caching_sha2_password`，不加会报 `Public Key Retrieval is not allowed` |
| `serverTimezone=Asia/Shanghai` | 避免时间偏移 8 小时 |

### 6.2 配置落点

| 文件 | 是否入库 | 说明 |
|---|---|---|
| `ruoyi-admin/src/main/resources/application-dev.yml` | ❌ **不入库**（gitignore） | 本地实际使用，含明文密码 |
| `ruoyi-admin/src/main/resources/application-dev.yml.example` | ✅ 入库 | 模板，密码位为占位文案 |

> ⚠️ **禁止**把 `application-dev.yml` 加入版本控制；`.example` 里**禁止**出现真实密码。

### 6.3 Flyway 规范（强制）

**版本**：`flyway-core 6.0.8`（由 `spring-boot-dependencies 2.2.13.RELEASE` BOM 管理，**不要手写版本号**）。
> 不要升级到 Flyway 10/11 —— 那些版本要求 JDK 17，本项目是 **JDK 8**。

**目录**：`ruoyi-admin/src/main/resources/db/migration/`

**命名**：`V{序号}__{描述}.sql`（**双下划线**）

| 已有脚本 | 内容 |
|---|---|
| `V1__init_baseline.sql` | 45 张表结构 + 16 条若依/商城初始化数据（113 KB） |
| `V2__init_address.sql` | `address` 表 + 56923 条全国省市区（7.37 MB） |
| `V3__coupon_permission.sql` | `act:memberCoupon:add/edit/remove` 权限码 + 超管授权 |
| `V4__product_intro_param.sql` | `pms_product` 加 6 字段（`product_type` 等）+ `pms_product_param` 建表 + 3 个索引 |
| `V5__create_cms_video.sql` | 视频案例域 3 表：`cms_video_category` / `cms_video_case` / `cms_video_interaction` |
| `V6__cms_video_menu.sql` | 「内容管理」目录 + 视频案例/视频系列菜单与按钮权限（固定 `menu_id` 2400-2410） |
| `V7__cms_video_list_perm.sql` | 补 `cms:videoCase:list` / `cms:videoCategory:list` 两个列表权限码（2411/2412） |
| `V8__appointment_member_point.sql` | `ums_feedback` 加 8 字段（`biz_type` 等）+ `ums_member_account` 加 3 点数 + `ums_member_favorite` + `ums_member_apply` |
| `V9__create_mkt_distribution.sql` | 分销 4 表（`ums_distributor` / `mkt_commission_rule` / `mkt_commission_log` / `mkt_withdraw`）+ 1 条默认佣金规则 |
| `V10__mkt_member_menu.sql` | 「分销管理」目录 + 4 子菜单 + 「会员申请」菜单（2500-2522）；「意见反馈」改名为「预约申请」 |
| `V11__feedback_edit_perm.sql` | 补 `ums:feedback:edit` 权限码（2530） |
| `V12__feedback_remove_perm.sql` | 补 `ums:feedback:remove` 权限码（2531） |
| `V13__home_company_config.sql` | 首页/企业名片 6 个 `sys_config` 默认项（`mall.homeBanners` 等） |
| `V14__create_mkt_share_log.sql` | 分销分享埋点表 `mkt_share_log`（分享者/访客/spm/页面类型/平台/来源/场景 + 3 索引） |
| `V15__create_cms_vr.sql` | VR 演示厅 4 表：`cms_vr_scene` / `cms_vr_material` / `cms_vr_space` / `cms_vr_filter` + 8 条筛选维度预置 |
| `V16__cms_vr_menu.sql` | 「VR演示厅」菜单 + 4 子菜单 + 20 权限码（2600-2624） + 超管授权 |
| `V17__admin_permission_gap.sql` | 补齐管理端 Controller 引用、`sys_menu` 缺失的 39 个权限码（2630-2668）+ 超管授权 |
| `V18__create_cms_chat.sql` | 在线客服 4 表（会话/消息/外部平台/推送日志）+ `mall.chat` 默认配置 |
| `V19__cms_chat_menu.sql` | 「在线客服」菜单 + 2 子菜单 + 12 权限码（2700-2724） + 超管授权 |
| `V20__create_cms_video_comment.sql` | 视频评论表 `cms_video_comment` + `cms_video_case.comment_count` 列 |
| `V21__cms_video_comment_menu.sql` | 「视频评论」菜单 + 4 权限码（2730-2734） + 超管授权 |
| `V22__cms_video_comment_audit_default.sql` | `cms_video_comment.audit_status` 默认值改为 0（评论先审后发） |
| `V23__mkt_distribution_second_level.sql` | 默认佣金规则 `rate2` 由 0 改为 0.05（二级分销生效） |
| `V24__video_comment_hardening.sql` | `cms_video_comment` 加回复目标两列 + `sys_config.mall.comment` 评论配置 |
| `V25__video_download_limit.sql` | `cms_video_download_log` 表 + `sys_config.mall.videoDownload` + 下载记录菜单 |
| `V26__member_wallet_balance.sql` | `ums_member_account.money_balance` + `ums_member_balance_log` + 余额流水菜单 |
| `V27__vr_tools_config.sql` | `sys_config.mall.vr`（VR 背景音乐 + 调色盘色板默认配置） |
| `V28__vr_kujiale_link.sql` | `cms_vr_scene.kujiale_url`（VR 场景兼容酷家乐 3D/全景链接，varchar(1000)） |
| `V29__product_service_config.sql` | `sys_config.mall.productService`（产品详情服务保障默认配置，3 项） |
| `V30__poster_config.sql` | `sys_config.mall.poster`（分享海报背景图默认配置 `{"bg":""}`） |

| `V12__feedback_remove_perm.sql` | 补 `ums:feedback:remove` 权限码（2531） |

> **菜单类脚本用固定 `menu_id` + `INSERT ... ON DUPLICATE KEY UPDATE`**，不要用 `LAST_INSERT_ID()` 串联。
> 自增 id 每次重跑都会漂移，导致 `sys_role_menu` 里的授权指向旧 id 而失效。

> **迁移编号的跨项目约定（2026-12-13）**：用户原始要求是「后端数据库迁移脚本**从 V300 开始**，避免撞号」—— 那是 **weilecrm 侧**后端的起点。本仓库已占用 **V1–V39**（见 §6.5），本仓库的新脚本一律从 **V40** 起；V300 起留给 weilecrm 侧，两边不得互相占用编号。

**控制器加了 `@PreAuthorize` 就必须确认权限码存在**：`sys_menu` 里没有对应 `perms` 时，
即使超管角色以外的用户授权了菜单也会 403。查漏方法：

```sql
SELECT perms FROM `sys_menu` WHERE perms IN ('域:业务:动作', ...);
```

**新增迁移脚本的硬性规则**：

| # | 规则 |
|---|---|
| 1 | **只增不改**：已提交的 `V*.sql` **禁止修改**（checkum 会变，启动直接失败） |
| 2 | **编号递增**：新脚本用 `V3__`、`V4__`…，不复用已用编号 |
| 3 | **禁止 `DROP TABLE` / `TRUNCATE` / `DELETE` 全表** |
| 4 | **建表用 `CREATE TABLE IF NOT EXISTS`** |
| 5 | **插入用 `INSERT IGNORE`** 或 `INSERT ... ON DUPLICATE KEY UPDATE` |
| 6 | **改表前先判存在**：MySQL 8 不支持 `ADD COLUMN IF NOT EXISTS`，需用存储过程查 `information_schema` 后再 `ALTER` |
| 7 | **禁止调用 `flyway clean`**（配置已设 `clean-disabled: true`） |
| 8 | **脚本必须能重复手工执行**（用于排障/多环境补跑） |
| 9 | **大表数据**（如地址）单独成版本，不与结构变更混在一个脚本 |
| 10 | 每个脚本头部注释：目的 / 影响表 / 可重复性 / 回滚方式 |

**示例：安全的加字段脚本**

```sql
-- V3__add_product_type.sql
-- 目的：pms_product 增加 product_type 字段
-- 影响表：pms_product
-- 可重复执行：是
-- 回滚：ALTER TABLE `pms_product` DROP COLUMN `product_type`;

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'product_type'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `product_type` int(1) DEFAULT 1 COMMENT ''1商品 2产品介绍''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
```

### 6.4 Flyway 当前配置（application-dev.yml）

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true      # 允许在非空库初始化
    baseline-version: 0
    encoding: UTF-8
    validate-on-migrate: true      # 校验 checksum，防篡改
    out-of-order: false
    clean-disabled: true           # 禁止 clean 误删
    table: flyway_schema_history
```

### 6.5 验证记录（实测，勿凭记忆）

| 项 | 结果 |
|---|---|
| V1 执行 | 92 条语句，0 失败，耗时 ~1.8s |
| V2 执行 | 56927 条语句，0 失败，耗时 ~50.5s |
| V3 执行 | 3 条权限码 + 3 条授权，耗时 0.05s |
| V4 执行 | 46 条语句（6 字段 + 3 索引 + 1 表），耗时 0.13s |
| V5 执行 | 3 条建表语句，耗时 0.03s |
| V6 执行 | 11 条菜单 + 11 条授权，耗时 0.04s |
| V7 执行 | 2 条权限码 + 2 条授权，耗时 0.01s |
| V8 执行 | 67 条语句（8+3 字段、2 索引、2 新表），耗时 0.76s |
| V9 执行 | 4 张表 + 1 条默认规则，耗时 0.15s |
| V10 执行 | 21 条菜单 + 21 条授权 + 2 条改名，耗时 0.02s |
| V11 / V12 执行 | 各 1 条权限码 + 1 条授权，耗时 ~0.01s |
| V13 执行 | 6 条 `sys_config` 默认项，耗时 0.15s |
| V14 执行 | 1 张表 `mkt_share_log` + 3 索引，耗时 ~0.1s |
| V15 / V16 执行 | 4 张 VR 表 + 8 条筛选维度 + 25 条菜单/授权，耗时 0.227s |
| V17 执行 | 39 条权限码 + 39 条超管授权，耗时 0.068s |
| V18 / V19 执行 | 4 张客服表 + 1 条 `mall.chat` 配置 + 15 条菜单/权限，耗时 0.283s |
| V20 / V21 执行 | 1 张评论表 + 1 个 `comment_count` 列 + 5 条菜单/权限，耗时 0.201s |
| V22 执行 | `cms_video_comment.audit_status` 默认值 1→0，耗时 0.055s |
| V23 执行 | `mkt_commission_rule`（id=1）`rate2` 0→0.05，耗时 0.041s |
| V24 执行 | `cms_video_comment` 加 `reply_to_comment_id`/`reply_to_member_id` 两列 + `sys_config.mall.comment`，耗时 0.215s |
| V25 执行 | `cms_video_download_log` 表 + `sys_config.mall.videoDownload` + 菜单 2740/2741，耗时 0.099s |
| V26 执行 | `ums_member_account.money_balance` + `ums_member_balance_log` 表 + 菜单 2750/2751，耗时 0.150s |
| V27 执行 | `sys_config` 插入 `mall.vr` 默认配置（6 个色板），耗时 0.040s |
| V28 执行 | `cms_vr_scene` 加 `kujiale_url varchar(1000)` 列，耗时 0.117s |
| V29 执行 | `sys_config` 插入 `mall.productService` 默认配置（3 项），耗时 0.047s |
| V30 执行 | `sys_config` 插入 `mall.poster` 默认配置，耗时 0.034s |
| V31–V37 执行 | 验收轮补齐的 7 个版本（预约长图配置 / 首页宫格第 4 项 / 管理端缺失页面菜单 / 分享埋点权限与页面 / VR 空间场景风格维度 / 案例「全部」Tab），由 Flyway 启动时自动执行，dev 库 V30→V37 |
| V38 执行 | `sys_user.nick_name` / `sys_dept.dept_name` / `sys_dept.leader` / `sys_notice.notice_title` 去 ruoyi/若依（见 [docs/23](./docs/23-缺陷修复与品牌清理记录.md)），耗时 0.073s，dev 库 V37→V38 |
| V39 执行 | `sys_oper_log.method` 去掉包名（只留「类名.方法名()」，管理端详情弹层与导出 xlsx 可见），耗时 0.053s，dev 库 V38→V39 |
| 迁移后表数 | 66（65 业务表 + `flyway_schema_history`） |
| `address` 行数 | 56923 |
| `sys_menu` 行数 | 303 |
| `sys_role_menu` 行数 | 250 |
| `sys_user` / `sys_role` / `sys_config` / `sys_dict_data` | 2 / 4 / 12 / 80 |
| **幂等验证** | **第二次启动输出 `Schema is up to date. No migration necessary.`，所有行数完全不变** ✅ |
| 启动验证 | `Started RuoYiApplication in 10.6~15.2 seconds`，`/captchaImage` 200 ✅ |

### 6.6 隔离要求

| 规则 | 说明 |
|---|---|
| 开发库专用 | `192.168.31.7/weile-mall` 是**开发库**，可随意清空重建 |
| 生产库禁连 | 本地开发**禁止**连接生产库 |
| 数据重置 | 需要从零验证时，用 `sql/upgrade/gen/` 下的脚本思路或手工清库，**禁止**在生产执行 |
| Redis 库号 | 固定 **db 4**；该实例多项目共用，换库号即污染 |

### 6.7 已踩的坑（第二次接手别重踩）

| # | 坑 | 正确做法 |
|---|---|---|
| 1 | 以为加 `flyway-core` 依赖就会自动迁移 | 启动类排除了 `DataSourceAutoConfiguration`，`FlywayAutoConfiguration` 会整块跳过 → 必须手工装配 `FlywayConfig` |
| 2 | 让 Flyway 复用业务 Druid 数据源 | Druid wall 过滤器会把 `SELECT @@foreign_key_checks` 判定不合规并断连，报 `connection disabled` → 用 `SimpleDriverDataSource` 独立数据源 |
| 3 | 只注册 Flyway Bean 就够了 | `SysConfigServiceImpl.@PostConstruct` 仍可能先跑 → 用 `FlywayDependsOnRegistrar` 给 `sqlSessionFactory` 加 `depends-on=flyway` |
| 4 | 修改已执行过的 `V*.sql` | checksum 变化会直接启动失败 → **只增不改**，改内容必须新增版本号 |
| 5 | 用 PowerShell 5.1 跑 `sql/upgrade/gen/*.ps1` | 中文乱码导致语法错误 → 必须用 **pwsh 7** |
| 6 | **用 `updateById()` 做「部分更新」** | 项目配了 `mybatis-plus.global-config.db-config.update-strategy: ignored`，`updateById` 会把**所有未赋值字段写成 NULL**，非空列直接报 `Column 'xxx' cannot be null` → **部分更新必须用 `UpdateWrapper` 显式 `set()`** |
| 7 | `@JsonFormat` 只加在出参 DTO 上 | 该注解同时控制反序列化。前传 `yyyy-MM-dd HH:mm:ss` 给 `LocalDateTime` 字段时，不加注解会报 `could not be parsed at index 10` |
| 8 | 用 `mvn -q package` 验证改动 | `-q` 会隐藏 repackage 阶段，增量构建可能**不更新 jar**；改动后必须 `mvn clean package` 并核对 jar 时间戳，否则测的是旧代码 |
| 9 | 直接 `npm run build:prod` 构建管理端 | Node 17+ 会报 `error:0308010C:digital envelope routines::unsupported` → 必须设 `NODE_OPTIONS=--openssl-legacy-provider`（本机 Node 为 v24，实测必现） |

---

## 7. 对象存储约定

| 规则 | 说明 |
|---|---|
| **存 key 不存 URL** | 数据库存 `video/2026/12/14/xxx.mp4`，展示时生成 URL |
| **兼容存量** | `getUrl()` 对 `http(s)://` 开头的入参原样返回（历史数据是完整 URL） |
| **接口不变** | `/oss/upload` 与 `/h5/file/upload` 路径与返回结构**不得变** |
| **统一抽象** | 新代码只能用 `StorageService`，不直接 `new OSSClientBuilder()` |
| **密钥** | 不入库、不入代码，用环境变量或配置中心 |

详见 [docs/09-七牛云对象存储对接方案.md](docs/09-七牛云对象存储对接方案.md)。

---

## 8. 样式与视觉约定

| 规则 | 说明 |
|---|---|
| **主色** | 黑白灰为主，红/橙仅做点缀（价格、角标） |
| **卡片** | 白底 + `1rpx solid #EDEDED` 描边，**不用阴影** |
| **圆角** | 卡片 `16rpx`，按钮 pill 或 `16rpx` |
| **字号** | 正文 ≥ `28rpx`，英文副标 ≥ `18rpx` |
| **间距** | 页面左右 `24rpx`，区块 `20-24rpx` |
| **不用硬编码色值** | 用 `var(--ui-BG-Main)` / `$var.scss` 变量 |

详见 [docs/04-UI视觉与交互规范.md](docs/04-UI视觉与交互规范.md)。

---

## 9. 代码质量红线

### 9.1 禁止

| # | 禁止 |
|---|---|
| 1 | 硬编码业务数据（商品 id、企业信息、分类名）在页面/组件里 |
| 2 | 静默失败（点了没反应、请求失败无提示） |
| 3 | `catch` 后不处理（吞异常） |
| 4 | 用 mock 数据冒充真实接口 |
| 5 | 删除原有功能代码（R2） |
| 6 | 引入 AI 或 SaaS 相关能力（R8/R9） |
| 7 | 在管理端用 Vue 3 语法 |
| 8 | 在小程序里 import `s-*` / `su-*` 组件（easycom 自动引入） |
| 9 | 修改 `sql/数据和结构.sql`（那是基线） |
| 10 | 手动 `new OSSClientBuilder()` 绕过 `StorageService` |

### 9.2 必须

| # | 必须 |
|---|---|
| 1 | 新增菜单必须配 `sys_menu` + `sys_role_menu` + 权限码 |
| 2 | 新增表必须有可重复执行的增量脚本 |
| 3 | 新增接口必须有明确的错误信息（不是"操作失败"） |
| 4 | 页面必须有空态、加载态、错误态 |
| 5 | 涉及金额的展示必须能对账（总额 = 各项之和） |
| 6 | 图片使用 CDN + 适当尺寸，不加载原图 |
| 7 | 手机号展示默认脱敏，需明文走解密接口 |

---

## 10. Git 约定

| 规则 | 说明 |
|---|---|
| **提交前检查** | `git status --short` 确认仅含本次改动路径 |
| **禁止 `git add -A`** | 只 add 明确列出的路径 |
| **不改他人文件** | 发现工作区有他人未提交改动，只上报不修改 |
| **提交信息** | 中文，写清批次范围（如 `feat(cms): 新增视频案例列表与详情接口`） |
| **不推送** | 除非用户明确要求（2026-12-27 02:39 用户曾明确要求推送一次，已执行；见 §17.6） |
| **不 force push** | 禁止 |
| **不跳过 hooks** | 禁止 `--no-verify` |
| **按功能分批提交** | 每批任务完成后按功能域拆分多个 commit（后端/管理端/小程序/文档各自按功能归类），不把多域改动混成一个提交；同一文件跨多功能的随其主功能批提交 |

**提交信息前缀**：`feat` / `fix` / `docs` / `style` / `refactor` / `chore`

---

## 11. 文档约定

| 规则 | 说明 |
|---|---|
| 文档统一放 `docs/` | 文件名 `NN-中文标题.md`，编号连续 |
| 新增文档要更新索引 | 同步改 `docs/00-文档索引与阅读指南.md` 的清单 |
| 结论要带证据 | 引用源码时给相对路径 + 行号 |
| 不确定要标注 | 写「待确认」并列入 [11](./docs/11-范围排除与风险登记.md) 的待决策项 |
| 不写虚假完成度 | 明确区分「已完成」「部分完成」「未开始」 |
| 决策要留痕 | S0 阶段的决策记录统一放 `docs/decision-log.md` |

---

## 12. 常见陷阱（前人踩过的坑）

| # | 陷阱 | 正确做法 |
|---|---|---|
| 1 | 以为小程序接口是 `/app-api` | 是 `/h5` + `/no-auth` |
| 2 | 以为管理端是 Vue 3 | 是 Vue 2 + Element UI |
| 3 | 改了 `pages.json` 的 tabBar 就以为导航变了 | 真正生效的是 `app store` 里的 `template.basic.tabbar` |
| 4 | 新增 tab 页放进了分包 | `switchTab` 只能跳**主包** tab 页 |
| 5 | 改了分类页就以为能显示 | 后端返回扁平列表，页面期望树 → 需加 `/no-auth/category/tree` |
| 6 | 以为商品详情有参数 | `ProductDetailVO` 原本只有 `product/skus/brand` → **已补齐** `params` / `service` / `videoUrlFull` / `videoCoverFull`（见 `ProductDetailVO.java`） |
| 7 | 以为 `s-goods-card` 会按 `goodsIds` 取商品 | 它内部调 `goods.list`，`goodsIds` 被忽略 |
| 8 | 在管理端新增页面但没插 `sys_menu` | 页面存在但菜单不显示 |
| 9 | 在小程序里 `import sLayout from ...` | easycom 自动引入，import 会报错或重复 |
| 10 | 用 `Authorization: Bearer` 调小程序接口 | 小程序端**不带** `Bearer` |
| 11 | 把分页统一成 1 基或 0 基 | 两端不同，统一会全线崩 |
| 12 | 直接 `new OSSClientBuilder()` 上传 | 用 `StorageService` |
| 13 | 改数据库时 `DROP TABLE` 重建 | 用增量脚本，可重复执行 |
| 14 | 删除"看起来没用"的支付/订单代码 | R2 要求保留，只隐藏入口 |
| 15 | 在首页保留「AI 换家」入口但不实现 | 会造成"点了没反应"，须替换为真实功能 |
| 16 | 以为后端配置齐全可以直接启动 | **没有 `application-dev.yml`**（被 gitignore），`application-druid.yml` 不会被自动加载 → 起不来 |
| 17 | 以为分销"只缺后端接口" | `share.js` L87 `buildSpmQuery` **硬编码返回空串** → 分享链接不带 `spread_uid` → 后端做完也绑不上人 |
| 18 | 以为分销前端 url 是 `/h5/commission/*` | 实际是 `commission/*` **无前缀** → 会被 Spring Security 401 |
| 19 | 以为分销页面直接可用后端返回值 | 6 个页面全部按 `res.error === 0` 判断，需与后端响应形态对齐 |
| 20 | 以为 `/no-auth/category/tree` 加完分类页就好了 | 页面还用 `error === 0` 判断无 `error` 字段的接口 → 仍需改前端 |
| 21 | 以为管理端分页只有一套 | 商城域 0 基 `page/size`→`content`；系统域 1 基 `pageNum`→`rows` |
| 22 | 以为 `HomeConfigVO.banners` 是数组 | 是 **String**（JSON 原文未解析），且没有 menus/companyCard 字段 |
| 23 | 以为优惠券管理接口有权限控制 | `CouponActivityController` 等**无 `@PreAuthorize`**，接口裸奔 |
| 24 | 以为 5 tab 随便放分包 | `switchTab` 只能跳**主包**页；且主包有 2MB 上限，需先实测体积 |
| 25 | 以为 `s-tabbar` 的凸起逻辑是 `list % 2` | 数组与数字比较恒 `NaN` → 必须是 `list.length % 2`（S4 已修） |
| 26 | 以为换主色要逐组件改样式 | `theme/_style.scss` 按 `$colors` 批量生成 `main-{key}` —— 在 `_var.scss` 加 `graphite` + 改 `store/app.js` 的 `theme` + `sys.js` 兜底即可全局生效 |
| 27 | 新增 tab 图标去建 `static/tabbar/*.png` | 本项目用**字体图标** `cicon-*`（`su-tabbar-item` 的 `iconClass`），自动随选中色换色且不占包体积 |

---

## 13. 参考文档地图

| 我要做什么 | 看哪个文档 |
|---|---|
| 了解参考小程序要什么 | [01-参考小程序页面与功能清单](docs/01-参考小程序页面与功能清单.md) |
| 了解小程序现状 | [02-微信小程序现状盘点](docs/02-微信小程序现状盘点.md) |
| 了解后端/管理端现状 | [03-管理端与后端现状盘点](docs/03-管理端与后端现状盘点.md) |
| 还原视觉 | [04-UI视觉与交互规范](docs/04-UI视觉与交互规范.md) |
| 知道要改哪些 | [05-功能差距与三端改造范围](docs/05-功能差距与三端改造范围.md) |
| 知道能复用什么 | [06-存量能力复用映射](docs/06-存量能力复用映射.md) |
| 设计表结构 | [07-数据模型设计草案](docs/07-数据模型设计草案.md) |
| 定义接口 | [08-接口契约清单](docs/08-接口契约清单.md) |
| 对接七牛 | [09-七牛云对象存储对接方案](docs/09-七牛云对象存储对接方案.md) |
| 排期与验收 | [10-实施路线与验收标准](docs/10-实施路线与验收标准.md) |
| 什么不做、有什么风险 | [11-范围排除与风险登记](docs/11-范围排除与风险登记.md) |
| **动工前必读：已订正的错误 + 漏点** | [12-二次核对发现记录](docs/12-二次核对发现记录.md) |
| **验收/交接：实测返回码 + 外部边界** | [22-验收记录与外部边界](docs/22-验收记录与外部边界.md) |
| 接手项目先看架构与模块划分 | [14-架构与模块说明](docs/14-架构与模块说明.md) |
| 判断某功能能不能复用、代码在哪 | [15-功能清单与复用性评估](docs/15-功能清单与复用性评估.md) |
| 只想看一页速览 | [16-仓库概览](docs/16-仓库概览.md) |
| 逐屏复核参考截图到底有什么 | [17-小程序参考功能清单（截图逐屏复核）](docs/17-小程序参考功能清单（截图逐屏复核）.md) |
| 某屏该复用还是改造、三端要配什么 | [18-小程序改造方案（样式·功能·三端配套）](docs/18-小程序改造方案（样式·功能·三端配套）.md) |
| 产品介绍的字段/接口/无支付边界 | [19-产品介绍模块设计说明](docs/19-产品介绍模块设计说明.md) |
| 视频案例与七牛存储、成本与限制 | [20-视频案例与七牛云对象存储调研](docs/20-视频案例与七牛云对象存储调研.md) |
| 确认 AI/SaaS 不做的边界证据 | [21-范围边界说明](docs/21-范围边界说明.md) |

---

## 14. 遇到不确定时的处理

1. **不要猜**。在 `docs/` 对应文档里标注「待确认」，并说明缺什么信息。
2. **不要为了"看起来完成"而编造**。宁可标注"未实现"，不写假数据。
3. **不要扩大范围**。只做被要求的事，顺手发现的 bug 记录到文档，不顺手改。
4. **遇到阻塞立即上报**。不要反复重试同一个失败动作。
5. **改代码前先读代码**。特别是 `app.js` 的 `init()`、`s-layout`、`H5OrderService` 这些核心文件。

---

## 15. 常用命令速查（以仓库实际脚本为准）

> 以下命令均取自工程文件（`pom.xml` / `package.json` / `vue.config.js`），**本轮未实际执行构建**；
> 首次执行请以终端输出为准，失败优先按 §6.7「已踩的坑」排查。

### 15.1 后端 `java-backend`

```bash
cd java-backend

# 1) 准备本地配置（application-dev.yml 被 .gitignore 排除，必须手工复制）
cp ruoyi-admin/src/main/resources/application-dev.yml.example \
   ruoyi-admin/src/main/resources/application-dev.yml

# 2) 打包（finalName = ruoyi-admin，产物 target/ruoyi-admin.jar）
mvn clean package -DskipTests

# 3) 启动（默认 profile 已是 dev）
java -jar ruoyi-admin/target/ruoyi-admin.jar --spring.profiles.active=dev

# 4) 跑测试（存储抽象测试在 ruoyi-admin 模块下）
mvn -pl ruoyi-admin -am test
```

- 数据库**不需要手工导入**：启动时 Flyway 自动执行 `ruoyi-admin/src/main/resources/db/migration/V1–V30`。
- 新增表/改表：新建 `V{n}__{描述}.sql`，**不要**改已执行脚本、**不要**改 `sql/数据和结构.sql`。
- 默认端口 `8080`，`context-path: /`。

### 15.2 管理端 `vue-admin`

```bash
cd vue-admin
npm install --registry=https://registry.npmmirror.com

npm run dev          # 开发，端口 8099
npm run lint         # eslint --ext .js,.vue src

# 生产构建（Node 17+ 必须加 legacy provider）
NODE_OPTIONS=--openssl-legacy-provider npm run build:prod
```

> ⚠️ `.env.development` 的 `VUE_APP_BASE_API` 当前是绝对地址 `https://mall.ichengle.top/api`，
> 所以 `vue.config.js` 里的 `proxy → localhost:8080` 不生效；要连本地后端改成 `/dev-api`。

### 15.3 小程序 `uniapp-mall`

```bash
cd uniapp-mall
npm install --registry=https://registry.npmmirror.com

npm run dev:mp-weixin   # 产物 dist/dev/mp-weixin，用微信开发者工具打开
npm run dev:h5          # H5 调试
npm run build:mp-weixin # 产物 dist/build/mp-weixin
npm run prettier        # 代码格式化
```

> 接口地址在 `uniapp-mall/.env`：dev/prod **当前都指向** `https://mall.ichengle.top/api/`；
> 要连本地后端把 `SHOPRO_DEV_BASE_URL` 改成 `http://localhost:8080`（注意末尾斜杠与 api 前缀）。

### 15.4 快速自检

| 想确认什么 | 命令 / 位置 |
|---|---|
| 改动了哪些文件 | `git status --short`（提交前必须只看本次路径） |
| 后端有没有权限码缺口 | 对比 Controller 的 `@PreAuthorize` 与 `sys_menu.perms`（§6.3 给了 SQL） |
| 小程序 tab 改没改对 | 看 `uniapp-mall/src/sheep/store/app.js` 的 `template.basic.tabbar.list`，不是 `pages.json` |
| 新页面菜单不显示 | 查 `sys_menu`（`component` 路径 + `perms` + `sys_role_menu`） |

---

## 16. 模块边界速查（源码视角）

| 层 | 属于 | 不属于（不要写在这里） |
|---|---|---|
| 管理端接口 | `ruoyi-mall/.../manager/{pms,oms,ums,act,aws,cms,mkt,statistics}` | 小程序专用逻辑 |
| 小程序接口 | `ruoyi-mall/.../h5`（`/h5/**`、`/no-auth/**` 混写在同一 Controller 内时用方法级路径区分） | 管理端权限注解（`/h5` 走拦截器，`@PreAuthorize` 无效） |
| 通用能力 | `ruoyi-common`（存储抽象、工具、`BaseAudit`） | 业务表/业务规则 |
| 系统域 | `ruoyi-system` + `ruoyi-admin` 的 `system/monitor` Controller | 商城业务 |
| 定时任务 | `ruoyi-mall/.../job`（`@Scheduled`） | 若依 `sys_job` 管理的任务（两套并存，新增业务任务放 `job` 包） |
| 建表脚本 | `ruoyi-admin/src/main/resources/db/migration/V*.sql` | `sql/数据和结构.sql`（只读基线） |
| 管理端页面 | `vue-admin/src/views/{域}` + `src/api/{域}` | `views/system`（若依原生，非必要不改） |
| 小程序页面 | `uniapp-mall/src/pages/{域}` + `src/sheep/api/{域}.js` | `sheep/ui`（基础组件，改动影响全站） |

**三个「单一真源」**（改动前务必确认改的是这里）：

1. 底部导航 → `uniapp-mall/src/sheep/store/app.js` 的 `template.basic.tabbar.list`；
2. 管理端菜单 → 数据库 `sys_menu`（不是前端路由文件）；
3. 业务配置（首页/评论/下载/VR/海报/服务保障） → 数据库 `sys_config`（不是前端常量）。

---

## 17. 用户原话要求与决策（2026-12-13 → 2026-12-27）

> 来源：Bunny 主对话用户原话归档（主对话 `mvs_6bbb000720d04da58a619c0c07ae2093`，归档截止 2026-12-27 06:45:49）。
> 每条标**用户定下的日期**；**后说的覆盖先说的**。本节只写「现行」口径，被覆盖的历史口径见 §17.8。
> 前面章节已有细则的，这里只给口径 + 日期 + 对应章节，不重复展开。

### 17.1 总纲

| 口径 | 日期 | 说明 |
|---|---|---|
| weile-mall 的一切按用户的要求做 | 2026-12-26 03:49 | 本节全部条目都是这一句的展开 |
| 对话记录要清晰、关键记录**按项目分批写进各项目 `AGENTS.md`**；先翻一遍用户消息再落笔，不干完不停止；**实时监控卡住的对话**、**进行任务拆分和决策** | 2026-12-27 06:33 | 来源消息 `msg-user-v1-GvmEN6oLS6BEC7bfBQY-AR8MTIHrWeB2KC4kXzc7t_o`；改本文件前必须先对照原话归档**逐条核**，不得凭记忆改写或省略。「监控卡住的对话 / 任务拆分与决策」是**主对话与任务调度层**的跨项目要求（事项简报《已定事项》2026-12-27 06:4x 亦记载「任务拆分与决策由主对话做」），在本仓库的落地是：卡住 / 失败要上报，按 §14「不反复重试同一个失败动作」处理 |
| 项目要上线、加快；**不要分批交付**——全部开发完成算一批，然后合并 + 修复合并 | 2026-12-27 02:24 | 与上一条不冲突：上一条的「分批」指写文档的批次，本条指开发与合并批次 |
| 修复要「**完全的交付代码**」 | 2026-12-26 00:46 | 不接受只出方案、只标待办 |

### 17.2 设计参考与取证方式（优贝斯）

| 口径 | 日期 | 说明 |
|---|---|---|
| 小程序前端按「**优贝斯全空间饰面系统**」设计，功能完全对齐 | 2026-12-13 02:00 | 取证基准；参考材料见 [docs/01](./docs/01-参考小程序页面与功能清单.md)、[docs/17](./docs/17-小程序参考功能清单（截图逐屏复核）.md)、`docs/小程序参考/` |
| 逐页逐功能截屏取证：用 `@电脑操控` 点击已加载「优贝斯」的电脑端小程序 | 2026-12-13 02:00 | 取证对象是**参考小程序** |
| 网页端管理后台取证不方便时，用 `@rea` 逆向编译后源码取证功能 | 2026-12-13 02:47 | |
| 先把取证到的功能取证下来、先实现，再写其它代码 | 2026-12-13 02:00 | |
| SaaS 相关功能不抄、不运营 | 2026-12-13 02:00 | 与 §2.2 R9 同义，勿另起炉灶 |
| 商城管理后台按 CRM 侧的设计做、权限分级、首页可视化配置 | 2026-12-13 02:00 | **落地在 weilecrm 仓库**，本仓库只承接接口与数据（跨项目，见 §17.8） |
| 大需求要先**阅读源码 + 完成取证**，再写代码 | 2026-12-13 02:00 | 来源消息 `msg-user-v1-nh8I85Y8Zouc8p7LvhAGuNeqc6SGBVP5MEBdfI2aOxA`（「大需求，先阅读源码和取证完成后再写代码」）；与 §14「改代码前先读代码」同向，**不得先写代码后补取证** |
| 取证用的第三方门店后台：`https://admin.bufanyun.com/admin/login/index.html`，账号 / 口令 `[REDACTED_SECRET]` | 2026-12-13 02:00 | 同上消息；属**一次性外部材料**，凭据不入库、不入代码、不入本文档，确需时由用户本人提供 |
| 截屏取证的用途是**参考它的页面、提取里面的管理功能**做参考 | 2026-12-13 02:00 | 来源消息 `msg-user-v1-nh8I85Y8Zouc8p7LvhAGuNeqc6SGBVP5MEBdfI2aOxA`（「给你截屏取证的是参考它的页面提取里面的管理功能做参考」）；与 §3 复用优先（从参考页面提取可复用的管理能力）同向，**取证要落到功能上，不是只留截图** |

### 17.3 商城（用户口中的「uniapp-mall」＝ 本仓库 `uniapp-mall` 小程序侧）

| 口径 | 日期 | 说明 |
|---|---|---|
| 商城是完全面向用户端的商城：**会员卡、会员等级、下单与核销**等能力要保留且可用 | 2026-12-18 03:59 | 会员判定见 §2.1「会员」行 |
| 用户端所有项目 / 产品介绍必须**配图 + 图文详情**，含**首图与轮播图**，且**后端可配置** | 2026-12-18 03:59 | 复用「产品介绍 = `pms_product` + `product_type`」（§3）；配置落 `sys_config`（§16 单一真源），不在前端写死 |
| 商城要从「**最小可用**」补齐到可交付，缺失功能按此前长消息适配 | 2026-12-18 03:59 | 与 §0「开发阶段完成」的自评冲突时以本条为准（§0 已加注） |
| **多端联动**：所有端口功能联动，管理端保存后相关调用页面必须同步显示新数据（**保存后数据不得丢失**） | 2026-12-18 04:05 | R4「三端同步改」的验收口径；不允许「本端已存、其它端没变」。来源消息 `msg-user-v1-I7eIvBgALWwFi-bqbxVPG3gb8_Bpj8H_8iZYqEeumIk`（12-18 03:59「输入后点击保存数据不丢失」）与 `msg-user-v1-qvNufWeRviKdhlvLc7eFO-5DMSO-yHFREGZeM3P5L28`（12-18 04:05） |
| **所有收款场景**都要支持**组合支付**（现金 + 微信 + 银行卡混付），合计达到总金额即可 | 2026-12-18 16:31 | 来源消息 `msg-user-v1-uHs1aNtgCvSWStl-bOeVjVcyhcY10R4Oz41rkmEQjBA`；金额校验以「各项之和 = 应付总额」为准（§9.2 第 5 条）；改动不得破坏既有微信支付与订单流程（R2） |
| 微信一键登录前必须**获取手机号**再登录 | 2026-12-13 02:00 | 来源消息 `msg-user-v1-nh8I85Y8Zouc8p7LvhAGuNeqc6SGBVP5MEBdfI2aOxA`；已落地 `uniapp-mall/src/sheep/components/s-auth-modal/components/wechat-login.vue:14`（「手机号快捷登录」文案；按钮 `open-type="getPhoneNumber"` 在同文件 10–11 行）。CRM 侧的线索池 / 手机号绑定属 weilecrm（§17.8） |
| 订单进度以商城**自有订单域**为准，后续开放自己的订单进度；与 CRM 只做关联 | 2026-12-13 02:00 | 同上消息（「后续开放自己的订单进度」）；本仓库对应 `oms` 订单域（§16 模块边界）。归档同时把它归在 `weilecrm-要求清单.md` 第 25 条（跨项目），**商城侧承接以本行为准** |

### 17.4 验收与实测口径

| 口径 | 日期 | 说明 |
|---|---|---|
| 使用**真实 dev 库**启动验收 | 2026-12-25 20:08 | 连接信息见 §6.1 |
| 用 **`@browser-use`** 做真实点击实测 | 2026-12-25 20:08 | 交付物实测用内置 Browser；§17.2 的 `@电脑操控` 只用于参考小程序取证，**对象不同，不构成覆盖** |
| 验收标准 = 全部功能点正常 + **管理端完全控制移动端、控制有效** + 前端页面所有元素与参考图**视觉对齐** | 2026-12-25 20:08 | 视觉细则见 §8，参考图见 §17.2。同一验收口径另有更早一条：**「现在需要全部功能完成开发，功能完全没问题，前端点击验证无问题」**（2026-12-18 03:59，来源消息 `msg-user-v1-I7eIvBgALWwFi-bqbxVPG3gb8_Bpj8H_8iZYqEeumIk`）——「全部功能完成开发」是验收的**前置条件** |
| 交付顺序：**先完成全部开发 → 再真人点击测试 → 最后按操作文档更新** | 2026-12-27 02:24 | 开发阶段只自测、不做逐页点击取证；**点验与写操作文档阶段仍要真人逐页点击**。操作文档以仓库实际状态为准（`README.md` + [docs/22](./docs/22-验收记录与外部边界.md)） |
| 修复要真实生效、逐条复验，不接受「已修」而无实测 | 2026-12-25 / 2026-12-26 00:46 | 复验记录见 [docs/22](./docs/22-验收记录与外部边界.md)、[docs/23](./docs/23-缺陷修复与品牌清理记录.md) |

### 17.5 品牌、文案与脱敏口径

| 口径 | 日期 | 说明 |
|---|---|---|
| 前端用户能看到的框架名（ruoyi / 若依）**全部去掉** | 2026-12-26 03:50 | 已落地（§0 + [docs/23](./docs/23-缺陷修复与品牌清理记录.md)） |
| 管理端页脚去掉上游版权与引流，版权行统一 **`Copyright © 佛山威勒`** | 2026-12-26 13:49 + 13:53 | 已落地 3 处：`vue-admin/src/views/login.vue:83`、`vue-admin/src/views/register.vue:64`、`vue-admin/src/layout/index.vue:15`；证据 `docs/evidence/2026-12-26-缺陷修复/23-页脚去上游文案-原始输出.txt`。**口径冲突处理见下方说明** |
| 操作日志脱敏**保留三层**（落库前 / 接口返回前 / 前端展示）+ 保留 `V39` 迁移 | 2026-12-26 13:49 | `V39` 见 §6.5 |
| 管理端首页「订单统计」里的 **2018 年假订单演示数据删掉**，只读后端真实数据 | 2026-12-27 02:39 | 已落地（`92b0f4b`）；与 §9.1 第 4 条「禁止 mock 顶替」同向 |

> **页脚文案的口径冲突与处理**：同一条要求有三个时间点 —— 13:49 自定义回答「去掉，版权换成佛山威勒」、13:50 选项「去掉，版权行换成『威勒商城』」、13:53 纠正「改成佛山那个，口误」。按「后说的覆盖先说的」**取 13:53**，即版权行为「**佛山威勒**」；仓库已落地的实现（`9729219`「版权行改为『佛山威勒』」，现网三处均为 `Copyright © 佛山威勒`）与之一致。归档清单把 13:49 标成「被覆盖」、把 13:50 标成「现行」，与原文和已落地实现不一致，**本节以原文 + 实现为准**；「口误」二字指 13:50 那次选「威勒商城」。**旁证**：事项简报《已定事项》2026-12-26 13:49 同样记载「13:49 先答『佛山威勒』，后一份问卷选『威勒商城』，13:53 用户更正说后者是口误，按『佛山威勒』执行」，与本节口径一致。

### 17.6 合并、推送与分支收尾

| 口径 | 日期 | 说明 |
|---|---|---|
| 先把下面两处（页脚、脱敏）定下来，再一起合入本地 master | 2026-12-26 13:49 | |
| 21 笔修复合入本地 master | 2026-12-26 13:50 | 已合入 |
| 6 笔小修合入本地 master | 2026-12-27 02:39 | 已合入（`00cc4db`） |
| 把本地 master **推送到 origin/master** | 2026-12-27 02:39 | **「不推送」口径作废**（原口径 2026-12-26 13:50）；已执行，**推送当时（2026-12-27 03:04）**`master` / `origin/master` / `github/master` 同为 `d6bece6`（此后本地 master 又有新提交、未推送，两个远端仍在 `d6bece6`）；**只推 `master`、不建 PR、不强推**（事项简报《已定事项》2026-12-27 02:3x 同口径） |
| 验收时**其他做完的分支全部删除**，更改**全部合并到主分支** | 2026-12-18 04:05 | 原文「第二天验收的时候其他做完的分支全部删除，更改全部合并到主分支」，来源消息 `msg-user-v1-qvNufWeRviKdhlvLc7eFO-5DMSO-yHFREGZeM3P5L28`。**现状**：本仓库两个工作树分支的提交**都已在 master**（`feat/auto-20261226-9a1f80e1`=`f8fc071`、`feat/admin-remove-fake-order-data`=`7aac9ad` 均为 master 祖先；首页假订单删除 `92b0f4b` 亦在 master），**分支本体仍在**（`git worktree list` 仍列这两条）。**任务不自行删分支、不自行合入**，删与合都由用户决定 |
| 大改动先**从最新提交切出专属分支（工作树）**在上面改，完成后合入主分支 | 2026-12-13 02:00 | 来源消息 `msg-user-v1-nh8I85Y8Zouc8p7LvhAGuNeqc6SGBVP5MEBdfI2aOxA`（「可先根据最新提交创建一个专属分支……在上面进行修改代码」）；本仓库实例：`feat/auto-20261226-9a1f80e1`、`feat/admin-remove-fake-order-data` 两个工作树 |
| **分支就是测试分支**；打包失败必须修到通过 | 2026-12-13 23:57 | 来源消息 `msg-user-v1-ERnZMhXgzEFc81liZuYOwduHiUhPYbRDHTjb1bq1M9s`（「mall分支就是测试，如果打包失败就修」）；构建命令见 §15，踩坑见 §6.7 第 8/9 条 |

### 17.7 功能范围与协作口径

| 口径 | 日期 | 说明 |
|---|---|---|
| 客服与消息、审核流与数据统计两批功能要制作 | 2026-12-14 02:57 | 已落地部分：在线客服 V18/V19、评论先审后发 V22（§0） |
| 小程序客服消息需要 **IM 即时通讯** | 2026-12-14 02:57 | ⚠️ **现实现是 REST 轮询 + Webhook 推送**（`generic/wecom/feishu`；轮询接口 `sheep/api/chat.js:23` → `/h5/chat/poll`，页面侧 `pages/chat/index.vue:232` 的 `pollMessages` + `:347-352` 的 `setInterval`）。**仓内另有一个未接线的 socket.io 客户端** `uniapp-mall/src/pages/chat/socket.js`（第 5 行 `import io from '@hyoga/uni-socket.io'`、第 7 行 `useChatWebSocket`、第 59 行 `transports: ['websocket', 'polling']`，依赖声明在 `uniapp-mall/package.json:138`）—— **不要据此认为仓里没有 IM 底座**，也不要认为它已接线（该文件当前无任何 import）。是否把现网切到 IM 形态属**待确认**，按 §14 标注，不要自行宣布达标 |
| 模型服务 400 / 402 等外部故障导致任务中断时：**等一会儿自动续上**；还不行就报告，不再循环 | 2026-12-26 02:33 | 运行层协作口径，不是工程铁律 |

### 17.8 已被覆盖 / 不在本仓库的口径（勿再照做）

| 原口径 | 日期 | 现状 |
|---|---|---|
| 「去掉，版权换成佛山威勒」 | 2026-12-26 13:49 | 被 13:53 的纠正覆盖（见 §17.5），最终仍是「佛山威勒」 |
| 「去掉，版权行换成『威勒商城』」 | 2026-12-26 13:50 | 被 13:53 覆盖 |
| 「合入本地 master（**不推送**）」 | 2026-12-26 13:50 | 「不推送」被 2026-12-27 02:39「推送到 origin/master」覆盖 |
| 「mall 分支先不合，留在工作树」 | 2026-12-14 05:29 | `mall` 分支是 **weilecrm 侧**的工作分支，归 weilecrm 仓库；「先不合」是那边的**现行口径、未被覆盖**（2026-12-26 13:50 那条是 **weile-mall 自己的合入问卷**，没提 weilecrm 的 `mall` 分支，不构成覆盖；12-19 21:50「除了mall分支其他全部合并」可印证，`msg-user-v1-tFjjXeOTw7ZQxGfxl3hfK7W3_uLXUOtvdAD7Qclp-Js`）。**本仓库不要据此认为 weilecrm 的 `mall` 分支已合入**（实测 weilecrm `master..mall` 仍差 39 笔） |
| 同一份问卷的第二个选项：**「删掉」对照工作树 `baseline-b10`**（基线日志一并删除） | 2026-12-14 05:29 | 来源消息 `msg-user-v1-dpWSJgp-udZ9zKdSJwFKcZowj9u76hDu3ippmgGR4q8`。属**一次性执行项**：`baseline-b10` 是当时为商城收尾建的基线对照工作树，不是长期规则；`git worktree list` 现只剩主目录与两个 `feat/*` 工作树，`baseline-b10` 已不在其中，故**不作为现行规则** |
| CRM 侧的线索池 / 手机号绑定 / 客户独立新表（客户名不沿用 CRM 备注名）、管理后台分级权限与首页 CMS 化、`mall` 分支、清理 CRM 分支 | 2026-12-13 | 跨项目条目，归属 **weilecrm** 仓库的 `AGENTS.md`（归档 `weilecrm-要求清单.md` 第 **22 / 23 / 24 / 26 / 28 / 48 / 68 / 69** 条：权限分级与后台归属 = 第 22 条、首页像 CMS 一样可后台管理 = 第 23 条、一键登录取手机号与线索池 = 第 24 条、先读源码再写代码与 `mall` 分支 = 第 26 条、清理不需要的分支 = 第 28 条、`mall` 分支先不合（weilecrm 侧现行口径，**未被覆盖**）= 第 48 条、迁移脚本从 V300 起 = 第 68 条、`mall` 分支就是测试 = 第 69 条）。**「客户独立新表」在 weilecrm 清单里没有对应条目**——它只出现在 2026-12-13 02:00 那条长消息里（「这是单独的，相当一个新表，只是和老 crm 做关联」）。**商城侧已单独承接的部分见 §17.3**（一键登录取手机号、自有订单进度）；「迁移脚本从 V300 起」落在 §6.3 的跨项目编号约定 |
| 物理磁卡（磁卡）绑定与读卡器驱动对接、收银端 cashier-flutter、06:30「按真人操作逻辑点验并编写操作文档」 | 2026-12-18 / 2026-12-27 | 归属 **jiqingsong-ams** 仓库；本仓库只承接会员卡与订单数据（`ums_member` / `oms`） |

---

## 18. 既有约定（来源：Bunny 事项简报）

> 来源：Bunny 事项「验证更改是否生效，全部功能点是否正常」——事项 ID `d484d8c3-ce71-4032-bc82-920859e1a3ca`，目录
> `C:\Users\origin\.minimax\bunny\spaces\验证更改是否生效-全部功能点是否正常-d484d8c3-ce71-4032-bc82-920859e1a3ca\`
> （`meta.json` 的 `linked_projects` = `F:\weile-mall`），取其 `context.md` 的《约定》《已定事项》与事项目标三部分。
> **只并入长期有效的项目级规则**；《进展》《下一步》《待定问题》《推进建议》属状态，不写进本文件。
> 与 §17 的用户原话冲突时**以原话为准**；每条标注来源小节，简报里有用户日期的标日期。

| # | 约定 | 来源 | 日期 |
|---|---|---|---|
| 1 | 本地环境登录由任务自己完成（用项目里的本地测试账号），**不向用户要账号口令**；只有生产或第三方账号才停下来 | 事项简报《约定》 | — |
| 2 | **验收任务只验收、只出报告，不改代码**；报告与截图放事项 `artifacts` 目录，不往项目目录里写文件（限验收阶段，修复轮见第 3 条） | 事项简报《约定》 | — |
| 3 | 修复轮已获用户授权改代码：在**独立工作树**里改，自测通过后合入主目录前需用户明确授权；不推送、不建 PR、不部署、不连生产库（**其中「不推送」已被 2026-12-27 02:39 的推送授权覆盖，见 §17.6**） | 事项简报《约定》 | 2026-12-26 |
| 4 | **不改库结构**：能改代码解决的不动表；必须改表时只出迁移脚本，不在真实 dev 库上手工执行 | 事项简报《约定》 | — |
| 5 | 点验产生的**测试数据带统一标记**，结束前清掉并复核（含缓存，用真实接口复核） | 事项简报《约定》 | — |
| 6 | 用**内置 Browser** 做真实点击（先加载 `browser-use:control-in-app-browser` 技能再调用）；断言由真实界面结果满足，**接口直连验证的要写明** | 事项简报《约定》 | — |
| 7 | 任务结束前**停掉自己起的本地服务和后台命令** | 事项简报《约定》 | — |
| 8 | 去框架名的**替换字样**：小程序用「威勒商城」、管理端用「威勒商城管理后台」（用户可改）；**包名、类名、jar 名、表名、接口路径、注释等用户看不到的一律不动**；后端下发给前端显示的配置值与菜单名要一并处理（不改库结构） | 事项简报《已定事项》 | 2026-12-26 03:5x |
| 9 | 页脚版权：上游 `ichengle.top` 域名与 `2017-2023` 年份**都不保留**；star 插件里指向 `mall.ichengle.top` 的链接**不在这次范围、未动** | 事项简报《已定事项》 | 2026-12-26 13:49 |
| 10 | 推送**只推 `master`、不建 PR、不强推**；推送若卡在凭证上，**由用户自己推** | 事项简报《已定事项》 | 2026-12-27 02:3x |
| 11 | **根目录 `README.md`** 是交付给用户看的操作与上线说明（迁移基线、上线阻塞项），必须随最终状态更新 | 事项目标 | 2026-12-26 |

**与前面章节的关系 / 冲突留痕**：

- 第 3 条与 §17.6 不冲突：用户已分别于 2026-12-26 13:50、2026-12-27 02:39 明确授权合入与推送，授权已在案；§10「不推送｜除非用户明确要求」仍然有效。
- 第 4 条与 §6.3 / §6.5 的「Flyway 启动时自动迁移 dev 库」是**两条并存**的规则：新表 / 新字段仍按 §6.3 写可重复执行的迁移脚本（脚本由 Flyway 在启动时执行），但**验收 / 修复轮不得手工在 dev 库执行迁移或改表**，确需改表时先出脚本交负责人决定。
- 第 6 条是 §17.4「用 `@browser-use` 做真实点击实测」的技术细节（技能名），两者同源，不重复执行。
- 第 8 条是 §0「全站去 ruoyi/若依 品牌」的实施边界（已落地，见 [docs/23](./docs/23-缺陷修复与品牌清理记录.md)）。
- 第 9 条是 §17.5 页脚条目的补充边界；页脚最终文案以 §17.5 为准（取 2026-12-26 13:53 的「佛山威勒」）。
- 第 2 条只约束**验收阶段**；修复轮按第 3 条改代码。
