# 威勒商城（Weile Mall）

> 面向建材 / 空间饰面材料行业的三端一体商城系统：**微信小程序（展示与留资）+ 管理后台 + Java 后端**。
> 基于若依（RuoYi 3.7）与若依商城（mall）二次开发，小程序端基于 Shopro B2C 模板改造。

---

## 一、项目定位

威勒商城是「产品展示 + 案例内容 + 沉浸式选样 + 预约留资 + 会员与分销」型的行业商城，不是通用电商货架。

| 能力 | 状态 |
|---|---|
| 产品中心（分类 / 搜索 / 网格与列表双视图 / 详情） | 建设中（复用商品域） |
| 产品介绍（与商品同结构，**无支付**） | 建设中 |
| 视频案例（系列分类 / 瀑布流 / 全屏播放 / 互动） | 待建设（七牛云存储） |
| VR 演示厅（花色选样 / 空间场景） | 待建设 |
| 预约申请（留资 + 后台跟进） | 建设中（复用意见反馈） |
| 会员（id 号 / 点数 / 积分 / 二维码 / 券 / 收藏） | 部分具备 |
| 分销（代理申请 / 推广 / 佣金 / 提现） | 前端已有、后端待建 |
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
│   └── 小程序参考/              # 参考小程序真机截图（18 张）
├── uniapp-mall/                # 微信小程序 / H5（uni-app + Vue3 + Pinia）
├── vue-admin/                  # 管理后台（RuoYi-Vue + Vue2 + Element UI）
├── java-backend/               # 后端（RuoYi 3.7 + Spring Boot 2.2 + MyBatis-Plus）
├── AGENTS.md                   # 面向 AI / 协作开发者的工程约定
└── README.md
```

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
| 对象存储 | 阿里云 OSS（`aliyun-sdk-oss 3.15.2`），**待接入七牛云** |
| 支付 | 微信支付 `wechatpay-java 0.2.9`（JSAPI） |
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

### 4.2 后端

```bash
cd java-backend

# 1. 初始化数据库（顺序不可乱）
#    a. 建库 weile_mall（或沿用 ruoyi-mall）
#    b. 导入 sql/数据和结构.sql        —— 45 张表 + 初始化数据
#    c. 导入 sql/address.sql          —— 全国省市区（7.3MB，较慢）
#    d. 可选：sql/移除代码生成模块.sql、sql/移除Swagger模块.sql

# 2. 修改配置
#    ruoyi-admin/src/main/resources/application-druid.yml
#      - spring.datasource.druid.master.url/username/password
#      - spring.redis.host/port/password      ⚠️ 当前为空，必须补
#      - aliyun.accessKeyId / secretAccessKey / oss.endPoint / oss.bucketName
#      - wechat.*（如需支付）
#    ruoyi-admin/src/main/resources/application.yml
#      - ruoyi.profile（本地上传目录）

# 3. 启动
mvn clean package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

启动后默认地址：`http://localhost:8080`

> **注意**：`server.servlet.context-path` 若配置了前缀，接口地址需带前缀。小程序 `.env` 中的 `SHOPRO_BASE_URL` 需与之匹配。

### 4.3 管理端

```bash
cd vue-admin
npm install --registry=https://registry.npmmirror.com
npm run dev
```

默认地址：`http://localhost:8099`，devServer 代理到 `http://localhost:8080`。

> `.env.development` / `.env.production` 中的 `VUE_APP_BASE_API` 指向后端地址，需按环境调整。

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

**接口地址配置**（`uniapp-mall/.env`）：

```ini
SHOPRO_DEV_BASE_URL = http://localhost:8080
SHOPRO_BASE_URL     = https://your-domain.com
SHOPRO_APPID        = wx________________   # ⚠️ 需替换为威勒自己的小程序 appid
```

> `manifest.json` 中的 `mp-weixin.appid` 当前为模板遗留值，**上线前必须替换**。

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
- ⚠️ **后端当前无法直接启动**：`spring.profiles.active: dev` 但 `application-dev.yml` 被 `.gitignore` 排除，且 `application-druid.yml` 不会被自动加载。启动前需先补齐，详见 [12 U1](docs/12-二次核对发现记录.md)。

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

---

## 七、当前阶段

**文档补全与调研阶段 —— 不做任何开发。**

已完成：
- 参考小程序 18 张截图的功能提取与页面清单
- 小程序 / 管理端 / 后端三端源码全量盘点
- 差距矩阵、复用映射、数据模型草案、接口契约草案
- 七牛云对象存储对接方案
- 实施路线与验收标准、范围排除与风险登记

未开始：
- 任何代码修改、建表、接口实现、样式替换、打包部署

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
