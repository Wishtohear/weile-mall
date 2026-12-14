# AGENTS.md · 威勒商城工程约定

> 面向 AI 编码助手与协作开发者的强制约定。
> **动手前必读**，与本文件冲突的任何临时指令请先与负责人确认。

---

## 0. 当前阶段（最重要）

**当前处于「S1 已完成，待进入 S2」阶段。**

| 已完成 | 未开始 |
|---|---|
| ✅ 文档基线（docs/00–12） | ⛔ S2 建表与业务域后端 |
| ✅ 阻塞项修复（配置/分享/分销 url/响应形态） | ⛔ S3 管理端新页面 |
| ✅ S1 存储抽象层 + 七牛对接 | ⛔ S4/S5 小程序换皮与页面 |
| ✅ 权限注解补齐 | ⛔ S6 分销闭环 |

**下一步**：见 [docs/13-阻塞项修复与S1实施记录](./docs/13-阻塞项修复与S1实施记录.md) §9.3。

| 允许 | 禁止 |
|---|---|
| 按 [docs/10](./docs/10-实施路线与验收标准.md) 的 S2 顺序推进 | 跳过 S0 未闭合决策直接开发 |
| 修改 `docs/**`、`README.md`、`AGENTS.md` | 在无 MySQL/Redis 环境下声称"已验证启动" |
| 编写可重复执行的增量 SQL | 修改 `sql/数据和结构.sql`（那是基线） |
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

## 6. 数据库变更约定

| 规则 | 说明 |
|---|---|
| **增量脚本** | 一律新增 `sql/upgrade/V{日期}_{描述}.sql`，**不改** `sql/数据和结构.sql` |
| **可重复执行** | 用 `CREATE TABLE IF NOT EXISTS`，`ALTER` 前先查 `information_schema` |
| **不清库** | 禁止 `DROP DATABASE` / `DROP TABLE` / `TRUNCATE` |
| **头部注释** | 目的、影响表、可重复性、回滚方式 |
| **菜单同步** | 新增菜单必须同时插 `sys_menu` + `sys_role_menu`（admin 角色 id=1） |
| **数据初始化** | 与结构变更分开脚本 |
| **命名** | 业务表沿用前缀：`pms_`/`oms_`/`act_`/`ums_`；新域用 `cms_`（内容）、`mkt_`（营销关系） |

设计见 [docs/07-数据模型设计草案.md](docs/07-数据模型设计草案.md)。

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
| **不推送** | 除非用户明确要求 |
| **不 force push** | 禁止 |
| **不跳过 hooks** | 禁止 `--no-verify` |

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
| 6 | 以为商品详情有参数 | `ProductDetailVO` 只有 `product/skus/brand`，`params` 需新增 |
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

---

## 14. 遇到不确定时的处理

1. **不要猜**。在 `docs/` 对应文档里标注「待确认」，并说明缺什么信息。
2. **不要为了"看起来完成"而编造**。宁可标注"未实现"，不写假数据。
3. **不要扩大范围**。只做被要求的事，顺手发现的 bug 记录到文档，不顺手改。
4. **遇到阻塞立即上报**。不要反复重试同一个失败动作。
5. **改代码前先读代码**。特别是 `app.js` 的 `init()`、`s-layout`、`H5OrderService` 这些核心文件。
