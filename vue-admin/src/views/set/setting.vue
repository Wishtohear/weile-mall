<template>
  <div class="app-container">
    <el-tabs v-model="activeKey" @tab-click="changeType">
      <el-tab-pane v-for="it in tabList" :key="it.value" :label="it.label" :name="it.value"/>
    </el-tabs>

    <!-- 企业名片：结构化表单（字段固定，逐项编辑比裸 JSON 安全） -->
    <el-form
      v-if="activeKey === CFG_COMPANY_CARD"
      ref="companyForm"
      :model="companyCard"
      label-width="120px"
      class="mt20"
    >
      <el-form-item label="品牌 Logo">
        <oss-image-upload v-model="companyCard.brandLogo" :limit="1"/>
        <div class="text-gray fs12">建议 1:1，透明底 PNG</div>
      </el-form-item>
      <el-form-item label="品牌名称">
        <el-input v-model="companyCard.brandName" placeholder="如 威勒" maxlength="20" show-word-limit/>
      </el-form-item>
      <el-form-item label="品牌副标">
        <el-input v-model="companyCard.brandSub" placeholder="如 全空间·饰面系统" maxlength="30" show-word-limit/>
      </el-form-item>
      <el-form-item label="公司全称">
        <el-input v-model="companyCard.companyName" placeholder="对外展示的公司名称"/>
      </el-form-item>
      <el-form-item label="主体名称">
        <el-input v-model="companyCard.entityName" placeholder="营业执照主体名"/>
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="companyCard.contactName" placeholder="如 张三"/>
      </el-form-item>
      <el-form-item label="联系人职务">
        <el-input v-model="companyCard.contactTitle" placeholder="如 总经理"/>
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="companyCard.phone" placeholder="展示与「拨打电话」按钮使用"/>
      </el-form-item>
      <el-form-item label="微信号">
        <el-input v-model="companyCard.wechat" placeholder="「复制微信号」按钮使用"/>
      </el-form-item>
      <el-form-item label="公司地址">
        <el-input v-model="companyCard.address" placeholder="「导航」按钮使用"/>
      </el-form-item>
      <el-form-item label="纬度">
        <el-input-number v-model="companyCard.latitude" :precision="6" :step="0.000001" :controls="false"/>
        <span class="text-gray fs12 ml10">用于地图导航，如 23.123456</span>
      </el-form-item>
      <el-form-item label="经度">
        <el-input-number v-model="companyCard.longitude" :precision="6" :step="0.000001" :controls="false"/>
        <span class="text-gray fs12 ml10">用于地图导航，如 113.123456</span>
      </el-form-item>
    </el-form>

    <!-- 首页配置：三项 JSON 配置，允许直接编辑（结构与小程序区块一一对应） -->
    <div v-else-if="activeKey === CFG_HOME_BANNERS" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="首页轮播图"
        description="数组，每项 { id, imgUrl, linkUrl }；imgUrl 支持完整地址或对象存储 key。"
        class="mb20"
      />
      <div v-for="(it, idx) in homeBanners" :key="idx" class="banner-row">
        <oss-image-upload v-model="it.imgUrl" :limit="1"/>
        <el-input v-model="it.linkUrl" placeholder="点击跳转地址，如 /pages/case/index" class="ml10"/>
        <el-button type="text" class="text-danger ml10" @click="homeBanners.splice(idx, 1)">删除</el-button>
      </div>
      <el-button icon="el-icon-plus" @click="addBanner">添加轮播</el-button>
    </div>

    <div v-else-if="activeKey === CFG_HOME_MENUS" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="首页功能宫格"
        description="数组，每项 { title, subTitle, icon, url, highlight }；参考图为 4 项，AI 换家按 R8 不做，第 4 格为 VR演示厅。"
        class="mb20"
      />
      <el-table :data="homeMenus" border size="small">
        <el-table-column label="图标" width="110" align="center">
          <template slot-scope="scope">
            <oss-image-upload v-model="scope.row.icon" :limit="1"/>
          </template>
        </el-table-column>
        <el-table-column label="中文标题" width="160">
          <template slot-scope="scope">
            <el-input v-model="scope.row.title" size="small" placeholder="如 视频案例"/>
          </template>
        </el-table-column>
        <el-table-column label="英文副标" width="220">
          <template slot-scope="scope">
            <el-input v-model="scope.row.subTitle" size="small" placeholder="如 VIDEO CASE STUDIES"/>
          </template>
        </el-table-column>
        <el-table-column label="跳转地址">
          <template slot-scope="scope">
            <el-input v-model="scope.row.url" size="small" placeholder="/pages/case/index"/>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template slot-scope="scope">
            <el-button type="text" class="text-danger" @click="homeMenus.splice(scope.$index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button icon="el-icon-plus" class="mt20" @click="addMenu">添加宫格</el-button>
    </div>

    <div v-else-if="activeKey === CFG_HOME_SLOGAN" class="mt20">
      <el-input
        v-model="homeSlogan"
        type="textarea"
        :rows="3"
        maxlength="60"
        show-word-limit
        placeholder="品牌主张短句，如 同色·同纹·同质，空间饰面一体化"
      />
    </div>

    <div v-else-if="activeKey === CFG_HOME_VIDEO_PROMO" class="mt20">
      <el-form label-width="110px">
        <el-form-item label="封面图">
          <oss-image-upload v-model="videoPromo.cover" :limit="1"/>
        </el-form-item>
        <el-form-item label="视频">
          <video-upload v-model="videoPromo.videoUrl"/>
        </el-form-item>
        <el-form-item label="点击跳转">
          <el-input v-model="videoPromo.url" placeholder="留空则点击直接播放"/>
        </el-form-item>
      </el-form>
    </div>

    <div v-else-if="activeKey === CFG_HOME_INTRO_VIDEO" class="mt20">
      <el-form label-width="110px">
        <el-form-item label="封面图">
          <oss-image-upload v-model="introVideo.cover" :limit="1"/>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="introVideo.title" placeholder="如 威勒介绍"/>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="introVideo.desc" type="textarea" :rows="2" placeholder="卡片副文案"/>
        </el-form-item>
        <el-form-item label="跳转/视频">
          <el-input v-model="introVideo.url" placeholder="跳转地址，留空则播放上面的视频"/>
        </el-form-item>
      </el-form>
    </div>

    <!-- 评论配置：敏感词 + 长度/频率限制（sys_config.mall.comment，V24） -->
    <el-form v-else-if="activeKey === CFG_COMMENT" label-width="140px" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="评论配置"
        description="敏感词每行一个，命中则拒绝提交；长度上限 1–1000；频率限制填 0 表示不限制。"
        class="mb20"
      />
      <el-form-item label="敏感词">
        <el-input
          v-model="commentCfg.sensitiveWordsText"
          type="textarea"
          :rows="6"
          placeholder="每行一个敏感词，如：&#10;违禁词A&#10;违禁词B"
        />
      </el-form-item>
      <el-form-item label="评论长度上限">
        <el-input-number v-model="commentCfg.maxContentLength" :min="1" :max="1000" controls-position="right"/>
      </el-form-item>
      <el-form-item label="每分钟最多条数">
        <el-input-number v-model="commentCfg.maxPerMinute" :min="0" :max="999" controls-position="right"/>
        <span class="ml10 text-gray">0 表示不限制</span>
      </el-form-item>
      <el-form-item label="每天最多条数">
        <el-input-number v-model="commentCfg.maxPerDay" :min="0" :max="9999" controls-position="right"/>
        <span class="ml10 text-gray">0 表示不限制</span>
      </el-form-item>
    </el-form>

    <!-- 下载配置：单会员每天下载次数上限（sys_config.mall.videoDownload，V25） -->
    <el-form v-else-if="activeKey === CFG_VIDEO_DOWNLOAD" label-width="140px" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="下载配置"
        description="单会员每天可下载视频的次数上限；填 0 表示不限制。每次下载会在「内容管理 → 下载记录」留痕。"
        class="mb20"
      />
      <el-form-item label="每天下载上限">
        <el-input-number v-model="downloadCfg.maxPerDay" :min="0" :max="999" controls-position="right"/>
        <span class="ml10 text-gray">0 表示不限制</span>
      </el-form-item>
    </el-form>

    <!-- VR 演示厅：背景音乐 + 调色盘（sys_config.mall.vr，V27） -->
    <el-form v-else-if="activeKey === CFG_VR" label-width="140px" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="VR 演示厅配置"
        description="背景音乐用于 VR 页右下角音乐开关；调色盘为右下角配色工具的色板（原色留空表示不叠加色调）。"
        class="mb20"
      />
      <el-form-item label="背景音乐">
        <video-upload v-model="vrCfg.bgmUrl"/>
        <div class="text-gray fs12">留空则音乐按钮提示「暂未配置背景音乐」</div>
      </el-form-item>
      <el-form-item label="音乐名称">
        <el-input v-model="vrCfg.bgmName" placeholder="如 轻音乐·空间" maxlength="30" show-word-limit/>
      </el-form-item>
      <el-form-item label="调色盘色板">
        <el-table :data="vrCfg.palette" border size="small" style="width: 100%">
          <el-table-column label="色板预览" width="110" align="center">
            <template slot-scope="scope">
              <span
                class="color-dot"
                :style="{ background: scope.row.color || 'transparent', border: scope.row.color ? 'none' : '1px dashed #c0c4cc' }"
              ></span>
            </template>
          </el-table-column>
          <el-table-column label="名称" width="180">
            <template slot-scope="scope">
              <el-input v-model="scope.row.name" size="small" placeholder="如 暖白"/>
            </template>
          </el-table-column>
          <el-table-column label="颜色">
            <template slot-scope="scope">
              <el-color-picker v-model="scope.row.color" size="small"/>
              <el-input v-model="scope.row.color" size="small" placeholder="如 #F3E9DA" class="ml10 color-input"/>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template slot-scope="scope">
              <el-button type="text" class="text-danger" @click="vrCfg.palette.splice(scope.$index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button icon="el-icon-plus" class="mt20" @click="addVrColor">添加色板</el-button>
      </el-form-item>
    </el-form>

    <!-- 服务保障配置：商品详情页保障区块（sys_config.mall.productService，V29） -->
    <div v-else-if="activeKey === CFG_PRODUCT_SERVICE" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="服务保障配置"
        description="商品详情页「保障」区块展示的保障项，每项包含名称、说明和图标（可选）。"
        class="mb20"
      />
      <el-table :data="productService" border size="small" style="width: 100%">
        <el-table-column label="图标" width="120" align="center">
          <template slot-scope="scope">
            <oss-image-upload v-model="scope.row.image" :limit="1"/>
          </template>
        </el-table-column>
        <el-table-column label="名称" width="180">
          <template slot-scope="scope">
            <el-input v-model="scope.row.name" size="small" placeholder="如 正品保障"/>
          </template>
        </el-table-column>
        <el-table-column label="说明">
          <template slot-scope="scope">
            <el-input v-model="scope.row.description" size="small" placeholder="如 官方直供，品质可靠"/>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template slot-scope="scope">
            <el-button type="text" class="text-danger" @click="productService.splice(scope.$index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button icon="el-icon-plus" class="mt20" @click="addService">添加保障项</el-button>
    </div>

    <!-- 分享海报配置：邀请海报背景图（sys_config.mall.poster，V30） -->
    <el-form v-else-if="activeKey === CFG_POSTER" label-width="140px" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="分享海报配置"
        description="海报背景图用于小程序「生成海报」的邀请海报；留空或加载失败时自动降级为内置纯色背景。"
        class="mb20"
      />
      <el-form-item label="海报背景图">
        <oss-image-upload v-model="posterCfg.bg" :limit="1"/>
        <div class="text-gray fs12">建议竖版 3:4，留空则使用内置纯色背景</div>
      </el-form-item>
    </el-form>

    <!-- 预约页营销图：预约申请页底部长图（sys_config.mall.appointmentPromo，V31） -->
    <el-form v-else-if="activeKey === CFG_APPOINTMENT_PROMO" label-width="140px" class="mt20">
      <el-alert
        type="info"
        :closable="false"
        title="预约页营销图"
        description="预约申请页表单下方的营销长图；留空时小程序不展示该区块，不占位。"
        class="mb20"
      />
      <el-form-item label="营销长图">
        <oss-image-upload v-model="appointmentPromo" :limit="1"/>
        <div class="text-gray fs12">建议竖版长图（如 750×2000），留空则不展示</div>
      </el-form-item>
    </el-form>

    <!-- 原有富文本配置（客服/隐私/常见问题/关于我们）保持不变 -->
    <template v-else>
      <Editor v-model="currentConfig.configValue" placeholder="请输入内容" type="url"></Editor>
    </template>

    <el-button type="primary" class="mt20" :loading="saving" @click="asyncOk" v-hasPermi="['sys:content:set']">保存</el-button>
    <el-button class="mt20 ml20" @click="getData">重置</el-button>
  </div>
</template>

<script>
import {getConfigKey2, addOrUpdate} from '@/api/system/config'
import VideoUpload from '@/components/VideoUpload/index.vue'

// 与后端 com.cyl.h5.service.HomeService 的常量保持一致
const CFG_COMPANY_CARD = 'mall.companyCard'
const CFG_HOME_BANNERS = 'mall.homeBanners'
const CFG_HOME_MENUS = 'mall.homeMenus'
const CFG_HOME_SLOGAN = 'mall.homeSlogan'
const CFG_HOME_VIDEO_PROMO = 'mall.homeVideoPromo'
const CFG_HOME_INTRO_VIDEO = 'mall.homeIntroVideo'
const CFG_COMMENT = 'mall.comment'
const CFG_VIDEO_DOWNLOAD = 'mall.videoDownload'
const CFG_VR = 'mall.vr'
const CFG_PRODUCT_SERVICE = 'mall.productService'
const CFG_POSTER = 'mall.poster'
const CFG_APPOINTMENT_PROMO = 'mall.appointmentPromo'

function emptyCommentCfg() {
  return {sensitiveWordsText: '', maxContentLength: 1000, maxPerMinute: 5, maxPerDay: 50}
}

function emptyDownloadCfg() {
  return {maxPerDay: 0}
}

function emptyVrCfg() {
  return {
    bgmUrl: '',
    bgmName: '',
    palette: [
      {name: '原色', color: ''},
      {name: '暖白', color: '#F3E9DA'},
      {name: '奶油', color: '#F2E2C4'},
      {name: '雾灰', color: '#D9D9D9'},
      {name: '深灰', color: '#8C8C8C'},
      {name: '胡桃', color: '#7A5230'},
    ],
  }
}

function emptyPosterCfg() {
  return {bg: ''}
}

function emptyCompanyCard() {
  return {
    brandLogo: '', brandName: '', brandSub: '', companyName: '', contactName: '',
    contactTitle: '', phone: '', entityName: '', wechat: '',
    latitude: 0, longitude: 0, address: '',
  }
}

function emptyVideoPromo() {
  return {cover: '', videoUrl: '', url: ''}
}

function emptyIntroVideo() {
  return {cover: '', title: '', desc: '', url: ''}
}

// 安全解析 JSON，坏数据不阻塞页面渲染
function safeParse(str, fallback) {
  if (!str) return fallback
  try {
    const v = JSON.parse(str)
    return v === null || v === undefined ? fallback : v
  } catch (e) {
    return fallback
  }
}

export default {
  components: {VideoUpload},
  data() {
    return {
      CFG_COMPANY_CARD,
      CFG_HOME_BANNERS,
      CFG_HOME_MENUS,
      CFG_HOME_SLOGAN,
      CFG_HOME_VIDEO_PROMO,
      CFG_HOME_INTRO_VIDEO,
      CFG_COMMENT,
      CFG_VIDEO_DOWNLOAD,
      CFG_VR,
      CFG_PRODUCT_SERVICE,
      CFG_POSTER,
      CFG_APPOINTMENT_PROMO,
      activeKey: 'mall.contact',
      tabList: [
        {label: '客服配置', value: 'mall.contact'},
        {label: '隐私协议', value: 'mall.privacyAgreement'},
        {label: '常见问题', value: 'mall.question'},
        {label: '关于我们', value: 'mall.aboutUs'},
        {label: '企业名片', value: CFG_COMPANY_CARD},
        {label: '首页轮播', value: CFG_HOME_BANNERS},
        {label: '首页宫格', value: CFG_HOME_MENUS},
        {label: '品牌主张', value: CFG_HOME_SLOGAN},
        {label: '首页视频位', value: CFG_HOME_VIDEO_PROMO},
        {label: '介绍横卡', value: CFG_HOME_INTRO_VIDEO},
        {label: '评论配置', value: CFG_COMMENT},
        {label: '下载配置', value: CFG_VIDEO_DOWNLOAD},
        {label: 'VR演示厅', value: CFG_VR},
        {label: '服务保障', value: CFG_PRODUCT_SERVICE},
        {label: '分享海报', value: CFG_POSTER},
        {label: '预约页营销图', value: CFG_APPOINTMENT_PROMO},
      ],
      configList: [],
      currentConfig: {
        configValue: '',
      },
      // 结构化编辑态
      companyCard: emptyCompanyCard(),
      homeBanners: [],
      homeMenus: [],
      homeSlogan: '',
      videoPromo: emptyVideoPromo(),
      introVideo: emptyIntroVideo(),
      commentCfg: emptyCommentCfg(),
      downloadCfg: emptyDownloadCfg(),
      vrCfg: emptyVrCfg(),
      productService: [],
      posterCfg: emptyPosterCfg(),
      appointmentPromo: '',
      saving: false,
    }
  },
  methods: {
    changeType() {
      this.currentConfig = this.configList.filter(it => it.configKey === this.activeKey)[0] || {
        configValue: '',
        configType: 'N',
        configKey: this.activeKey,
      }
      // 结构化 Tab 从原始 JSON 填充编辑态
      const value = this.currentConfig.configValue
      if (this.activeKey === CFG_COMPANY_CARD) {
        this.companyCard = Object.assign(emptyCompanyCard(), safeParse(value, {}))
      } else if (this.activeKey === CFG_HOME_BANNERS) {
        const arr = safeParse(value, [])
        this.homeBanners = Array.isArray(arr) ? arr : []
      } else if (this.activeKey === CFG_HOME_MENUS) {
        const arr = safeParse(value, [])
        this.homeMenus = Array.isArray(arr) ? arr : []
      } else if (this.activeKey === CFG_HOME_SLOGAN) {
        this.homeSlogan = value || ''
      } else if (this.activeKey === CFG_HOME_VIDEO_PROMO) {
        this.videoPromo = Object.assign(emptyVideoPromo(), safeParse(value, {}))
      } else if (this.activeKey === CFG_HOME_INTRO_VIDEO) {
        this.introVideo = Object.assign(emptyIntroVideo(), safeParse(value, {}))
      } else if (this.activeKey === CFG_COMMENT) {
        const parsed = safeParse(value, {})
        const words = Array.isArray(parsed.sensitiveWords) ? parsed.sensitiveWords : []
        this.commentCfg = {
          sensitiveWordsText: words.join('\n'),
          maxContentLength: parsed.maxContentLength || 1000,
          maxPerMinute: parsed.maxPerMinute != null ? parsed.maxPerMinute : 5,
          maxPerDay: parsed.maxPerDay != null ? parsed.maxPerDay : 50,
        }
      } else if (this.activeKey === CFG_VIDEO_DOWNLOAD) {
        const parsed = safeParse(value, {})
        this.downloadCfg = {
          maxPerDay: parsed.maxPerDay != null ? parsed.maxPerDay : 0,
        }
      } else if (this.activeKey === CFG_VR) {
        const parsed = safeParse(value, {})
        const palette = Array.isArray(parsed.palette) && parsed.palette.length
          ? parsed.palette.map(it => ({name: it.name || '', color: it.color || ''}))
          : emptyVrCfg().palette
        this.vrCfg = {
          bgmUrl: parsed.bgmUrl || '',
          bgmName: parsed.bgmName || '',
          palette,
        }
      } else if (this.activeKey === CFG_PRODUCT_SERVICE) {
        const arr = safeParse(value, [])
        this.productService = Array.isArray(arr)
          ? arr.map(it => ({
              id: it.id != null ? it.id : Date.now() + Math.floor(Math.random() * 1000),
              name: it.name || '',
              description: it.description || '',
              image: it.image || '',
            }))
          : []
      } else if (this.activeKey === CFG_POSTER) {
        const parsed = safeParse(value, {})
        this.posterCfg = Object.assign(emptyPosterCfg(), {
          bg: parsed.bg || '',
        })
      } else if (this.activeKey === CFG_APPOINTMENT_PROMO) {
        // 纯文本配置：图片 URL 或对象存储 key
        this.appointmentPromo = value || ''
      }
    },
    getData() {
      const funcArr = this.tabList.map(it => {
        return getConfigKey2(it.value)
      })
      const list = []
      Promise.all(funcArr).then(res => {
        res.forEach((it, idx) => {
          list.push(it.data ? it.data : {
            configValue: '',
            configType: 'N',
            configKey: this.tabList[idx].value,
            configName: this.tabList[idx].label,
            configId: null
          })
        })
        this.configList = list
        this.changeType()
      })
    },
    // 把结构化编辑态回写成 JSON 字符串
    buildConfigValue() {
      if (this.activeKey === CFG_COMPANY_CARD) {
        return JSON.stringify(this.companyCard)
      }
      if (this.activeKey === CFG_HOME_BANNERS) {
        return JSON.stringify(this.homeBanners.filter(it => it.imgUrl))
      }
      if (this.activeKey === CFG_HOME_MENUS) {
        return JSON.stringify(this.homeMenus.filter(it => it.title || it.url))
      }
      if (this.activeKey === CFG_HOME_SLOGAN) {
        return this.homeSlogan || ''
      }
      if (this.activeKey === CFG_HOME_VIDEO_PROMO) {
        return JSON.stringify(this.videoPromo)
      }
      if (this.activeKey === CFG_HOME_INTRO_VIDEO) {
        return JSON.stringify(this.introVideo)
      }
      if (this.activeKey === CFG_COMMENT) {
        const words = (this.commentCfg.sensitiveWordsText || '')
          .split(/[\n,，]/)
          .map(it => it.trim())
          .filter(it => it)
        return JSON.stringify({
          sensitiveWords: words,
          maxContentLength: this.commentCfg.maxContentLength,
          maxPerMinute: this.commentCfg.maxPerMinute,
          maxPerDay: this.commentCfg.maxPerDay,
        })
      }
      if (this.activeKey === CFG_VIDEO_DOWNLOAD) {
        return JSON.stringify({maxPerDay: this.downloadCfg.maxPerDay})
      }
      if (this.activeKey === CFG_VR) {
        return JSON.stringify({
          bgmUrl: this.vrCfg.bgmUrl || '',
          bgmName: this.vrCfg.bgmName || '',
          palette: (this.vrCfg.palette || [])
            .filter(it => it && (it.name || it.color))
            .map(it => ({name: it.name || '', color: it.color || ''})),
        })
      }
      if (this.activeKey === CFG_PRODUCT_SERVICE) {
        return JSON.stringify((this.productService || [])
          .filter(it => it && (it.name || it.description))
          .map((it, idx) => ({
            id: it.id != null ? it.id : idx + 1,
            name: it.name || '',
            description: it.description || '',
            image: it.image || '',
          })))
      }
      if (this.activeKey === CFG_POSTER) {
        return JSON.stringify({bg: this.posterCfg.bg || ''})
      }
      if (this.activeKey === CFG_APPOINTMENT_PROMO) {
        return this.appointmentPromo || ''
      }
      return this.currentConfig.configValue
    },
    // 保存前的业务校验：给出明确错误信息，不静默失败
    validate() {
      if (this.activeKey === CFG_COMPANY_CARD) {
        if (!this.companyCard.brandName) {
          this.$message.error('请填写品牌名称')
          return false
        }
        if (this.companyCard.phone && !/^[0-9+\- ]{6,20}$/.test(this.companyCard.phone)) {
          this.$message.error('联系电话格式不正确')
          return false
        }
      }
      if (this.activeKey === CFG_HOME_MENUS) {
        const bad = this.homeMenus.findIndex(it => !it.title || !it.url)
        if (bad > -1) {
          this.$message.error(`第 ${bad + 1} 个宫格缺少标题或跳转地址`)
          return false
        }
      }
      if (this.activeKey === CFG_HOME_BANNERS) {
        const bad = this.homeBanners.findIndex(it => !it.imgUrl)
        if (bad > -1) {
          this.$message.error(`第 ${bad + 1} 张轮播缺少图片`)
          return false
        }
      }
      return true
    },
    asyncOk() {
      if (!this.validate()) return
      const payload = Object.assign({}, this.currentConfig, {
        configKey: this.activeKey,
        configValue: this.buildConfigValue(),
        configType: this.currentConfig.configType || 'N',
      })
      this.saving = true
      addOrUpdate(payload).then(() => {
        this.$message.success('保存成功')
        this.getData()
      }).catch(() => {
        this.$message.error('保存失败，请检查配置内容')
      }).finally(() => {
        this.saving = false
      })
    },
    addBanner() {
      this.homeBanners.push({id: Date.now(), imgUrl: '', linkUrl: ''})
    },
    addMenu() {
      this.homeMenus.push({title: '', subTitle: '', icon: '', url: '', highlight: false})
    },
    addVrColor() {
      this.vrCfg.palette.push({name: '', color: ''})
    },
    addService() {
      this.productService.push({id: Date.now(), name: '', description: '', image: ''})
    }
  },
  created() {
    this.getData()
  },

}
</script>

<style scoped>
.fs12 {
  font-size: 12px;
}

.ml10 {
  margin-left: 10px;
}

.banner-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.text-danger {
  color: #f56c6c;
}
.color-dot {
  display: inline-block;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  vertical-align: middle;
  background: #ffffff;
}
.color-input {
  width: 140px;
  margin-left: 10px;
}
</style>
