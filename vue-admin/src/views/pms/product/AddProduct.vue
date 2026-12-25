<template>
  <div class="add-product-wrapper">
    <el-form label-width="108px" :model="form" ref="form" :rules="rules">
      <el-card style="margin: 20px 20px; font-size: 14px">
        <div slot="header">
          <span>基本信息</span>
        </div>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品编码" prop="outProductId">
              <el-input v-model="form.outProductId" placeholder="请输入商品编码"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="品牌" prop="brandId">
              <brand-select v-model="form.brandId" @change="onBrandChange"></brand-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分类" prop="categoryId">
              <product-category-select v-model="form.categoryId" @change="categoryChange"></product-category-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="排序" prop="sort">
              <el-input v-model="form.sort" placeholder="请输入排序"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="产品类型" prop="productType">
              <el-select v-model="form.productType" placeholder="请选择产品类型" style="width: 100%">
                <el-option label="商城商品" :value="1"></el-option>
                <el-option label="产品介绍（无支付）" :value="2"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="所属系列" prop="seriesId">
              <el-select v-model="form.seriesId" placeholder="留空则按一级分类自动推导" clearable style="width: 100%">
                <el-option v-for="it in seriesOptions" :key="it.value" :label="it.label" :value="it.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="副标题" prop="summary">
              <el-input v-model="form.summary" placeholder="卖点短句，如：天然纹理·浑然天成" maxlength="255" show-word-limit></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="6">
            <el-form-item label="价格" prop="price">
              <el-input v-model="form.price" placeholder="请输入PRICE"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="优惠前价" prop="priceOriginal">
              <el-input v-model="form.priceOriginal" placeholder="展示「优惠前」价格"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="如：平方"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="商品重量" prop="weight">
              <el-input v-model="form.weight" placeholder="商品重量，默认为克"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="上架状态">
              <DictRadio v-model="form.publishStatus" size="small"
                        :radioData="dict.type.pms_publish_status"/>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card style="margin: 20px 20px; font-size: 14px">
        <div slot="header">
          <span>产品图片</span>
        </div>
        <el-form-item label="主图" prop="pic">
          <oss-image-upload v-model="form.pic" :limit="1"></oss-image-upload>
        </el-form-item>
        <el-form-item label="轮播图" prop="albumPics">
          <oss-image-upload v-model="albumPics" :limit="5"></oss-image-upload>
        </el-form-item>
      </el-card>

      <el-card style="margin: 20px 20px; font-size: 14px">
        <div slot="header">
          <span>产品规格</span>
        </div>
        <el-form-item label="规格类型">
          <div class="sku-wrapper">
            <div class="sku_sorts">
              <div class="sku_sort" v-for="(s, idx0) in productAttr" :key="s.name">
                <div class="label flex-center">
                  <div class="flex-one">
                    <dict-select v-model="s.name" prop-name="sku_sort_list" value-prop="label"></dict-select>
                  </div><a class="red" @click="deleteSkuSort(idx0)">删除规格类型</a>
                </div>
                <div class="values" v-if="s.name">
                  <div class="value" v-for="(it2, idx1) in s.options" :key="idx1">
                    <el-input :value="it2.name" @input="changeName(s, idx1, $event)" placeholder="请输入规格名称"></el-input><a class="red no-break ml8" v-if="idx1 < s.options.length - 1 || (s.options.length === maxOptionNum &amp;&amp; idx1 === 3)" @click="deleteOption(s, idx1)">删除</a>
                  </div>
                </div>
              </div>
            </div>
            <el-button v-if="productAttr.length < 2" @click="addSkuSort">+添加规格类型</el-button>
          </div>
        </el-form-item>
        <el-form-item label="规格信息">
          <el-button @click="refreshSku()" class="mb20">刷新列表</el-button>
          <el-table :data="form.skuList" :max-height="400">
            <el-table-column v-for="s in skuAttr" :label="s.name" :key="s.name" :prop="s.name"></el-table-column>
            <el-table-column label="展示图片">
              <template v-slot="{ row }">
                <oss-image-upload class="img-upload-mini" v-model="row.pic" :limit="1" :is-show-tip="false"></oss-image-upload>
              </template>
            </el-table-column>
            <el-table-column label="销售价格" >
              <template v-slot="{ row,$index }">
                <el-form-item
                  :rules="{ required: form.productType !== 2, message: '请填写价格', trigger: 'blur' }"
                  :prop="'skuList['+$index+'].price'">
                  <el-input v-model="row.price"></el-input>
                </el-form-item>
              </template>
            </el-table-column>
            <el-table-column label="库存">
              <template v-slot="{ row, $index }">
                <el-input v-model="row.stock" type="number"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="编码">
              <template v-slot="{ row }">
                <el-form-item>
                  <el-input v-model="row.outSkuId"></el-input>
                  <el-input v-model="row.spData" v-show="false"></el-input>
                </el-form-item>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-card>
      <el-card style="margin: 20px 20px; font-size: 14px">
        <div slot="header">
          <span>商品参数</span>
          <span class="text-gray" style="margin-left: 10px; font-size: 12px">
            用于详情页的参数行展示，如「生产时间：20天」；仅编辑已有商品时可保存
          </span>
        </div>
        <el-form-item label="参数列表">
          <el-table :data="paramList" border size="small" style="width: 100%">
            <el-table-column label="参数名" width="260">
              <template v-slot="{ row }">
                <el-input v-model="row.paramName" placeholder="如 生产时间"/>
              </template>
            </el-table-column>
            <el-table-column label="参数值">
              <template v-slot="{ row }">
                <el-input v-model="row.paramValue" placeholder="如 20天"/>
              </template>
            </el-table-column>
            <el-table-column label="排序" width="120">
              <template v-slot="{ row }">
                <el-input-number v-model="row.sort" :min="0" size="small" controls-position="right"/>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template v-slot="{ $index }">
                <el-button type="text" icon="el-icon-delete" @click="removeParam($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" plain icon="el-icon-plus" size="mini" style="margin-top: 10px"
                     @click="addParam">添加参数
          </el-button>
        </el-form-item>
      </el-card>
      <el-card style="margin: 20px 20px; font-size: 14px">
        <div slot="header">
          <span>详情页</span>
        </div>
        <el-form-item label="详情视频" prop="videoUrl">
          <video-upload v-model="form.videoUrl"></video-upload>
          <div class="text-gray fs12">
            按 docs/20 推荐：本期不做转码与自动截帧，请上传标准 MP4（H.264），并单独上传视频封面
          </div>
        </el-form-item>
        <el-form-item label="视频封面" prop="videoCover">
          <oss-image-upload v-model="form.videoCover" :limit="1"></oss-image-upload>
        </el-form-item>
        <el-form-item label="移动端" prop="detailMobileHtml">
          <Editor v-model="form.detailMobileHtml" placeholder="请输入内容" type="url"></Editor>
        </el-form-item>
        <el-form-item label="PC端" prop="detailHtml">
          <Editor v-model="form.detailHtml" placeholder="请输入内容" type="url"></Editor>
        </el-form-item>

      </el-card>

      <div class="tc">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-form>
  </div>
</template>

<script>
import {addPmsProduct, getPmsProduct, updatePmsProduct} from "@/api/pms/product";
import {listProductParam, saveProductParam} from "@/api/pms/productParam";
import ProductCategorySelect from "@/views/components/ProductCategorySelect";
import BrandSelect from "@/views/components/BrandSelect";
import VideoUpload from "@/components/VideoUpload/index.vue";
import {mapGetters} from "vuex";

export default {
  name: "AddProduct",
  dicts: ['pms_publish_status'],
  components: {BrandSelect, ProductCategorySelect, VideoUpload},
  data() {
    return {
       rules: {
          name: [
            { required: true, message: '请输入商品名称', trigger: 'blur' },
          ],
       },
      form: {
         publishStatus: 0,
         sort: 1000,
         // 1=商城商品；2=产品介绍（无支付）。新增默认商城商品，保持原有行为
         productType: 1
      },
      skuAttr:[],
      albumPics:null,
      // 商品参数（详情页参数行）
      paramList: [],
      productAttr: [
        {
          name: '颜色',
          options: [
            {name: '红'},
            {name: null}
          ]
        }
      ],
      maxOptionNum: 44
    }
  },
  computed: {
    ...mapGetters(['productCategories']),
    /** 一级分类即「系列」（parentId=0），用于选择 pms_product.series_id */
    seriesOptions() {
      return (this.productCategories || [])
        .filter(it => !it.parentId || Number(it.parentId) === 0)
        .map(it => ({label: it.name, value: it.id}))
    }
  },
  created() {
    const {id} = this.$route.query
    if (!this.productCategories || this.productCategories.length === 0) {
      this.$store.dispatch('mall/loadProductCategories')
    }
    if (id) {
      this.getInfo(id);
    }
  },
  methods: {
    refreshSku(){
      let skus = [];
      let skuMap = new Map()
      this.skuAttr=[...this.productAttr]
      if(this.form.skuList){
        this.form.skuList.forEach(sku=>{
          skuMap.set(sku.spData,sku)
        })
      }
      this.productAttr.forEach((attr, index) => {
        const attrSku = [];
        attr.options.forEach((option) => {
          if (!option.name) {
            return
          }
          if (index === 0) {
            attrSku.push({[attr.name]: option.name});
          } else {
            skus.forEach(it3 => {
              attrSku.push({...it3, [attr.name]: option.name })
            })
          }
        })
        skus = attrSku;
      })
      skus.forEach(it => {
        if(it){
          it.spData=JSON.stringify(it)
        }
      })
      skus.forEach(it => {
        let sku = skuMap.get(it.spData);
        if(sku){
          it.outSkuId = sku.outSkuId;
          it.price = sku.price;
          it.pic = sku.pic;
          it.stock = sku.stock;
          it.id = sku.id
        }else{
          it.outSkuId = null;
          // D10：pms_sku.price 是 NOT NULL 且无默认值。产品介绍（productType=2）无支付，
          // 页面不校验价格，但新建的 SKU 行若留空会让整单 INSERT 回滚（保存必然失败）。
          // 这里给产品介绍的 SKU 行默认 0（语义上就是「无价」），商品仍保持留空由表单校验拦。
          it.price = this.form.productType === 2 ? 0 : null;
          it.pic = null;
          it.stock = null;
          it.id = null
        }

      })
      this.form.productAttr = JSON.stringify(this.productAttr)
      this.form.skuList= skus
    },
    categoryChange(value){
      if(Array.isArray(value)){
        console.log(value.toString())
        this.form.productCategoryName=value.toString()
      }else{
        this.form.productCategoryName=null
      }

    },
    onBrandChange(value){
      this.form.brandName = value
    },
    getInfo(id) {
      getPmsProduct(id).then(response => {
        const {albumPics } = response
        if (albumPics) {
          this.albumPics = albumPics.split(',')
        }
        this.form = response;
        if(this.form.productAttr){
          this.productAttr =JSON.parse(this.form.productAttr)
        }
        this.refreshSku()
        this.loadParams(id)
      });
    },
    /** 加载商品参数 */
    loadParams(productId) {
      listProductParam(productId).then(res => {
        // D03：响应拦截器（utils/request.js:108）返回的是 AjaxResult 信封
        // {code,msg,data}，不是数组。直接赋值会把信封当参数行，
        // 保存时被当成参数行提交 → 后端报「参数startDate不能为空」/ 误报保存失败。
        this.paramList = Array.isArray(res) ? res : (res && Array.isArray(res.data) ? res.data : []);
      }).catch(() => {
        this.paramList = []
      })
    },
    /** 新增一行参数 */
    addParam() {
      this.paramList.push({
        paramName: '',
        paramValue: '',
        sort: this.paramList.length + 1
      })
    },
    /** 删除一行参数 */
    removeParam(index) {
      this.paramList.splice(index, 1)
    },
    /** 保存商品参数（仅编辑已有商品时可用） */
    saveParams(productId) {
      const rows = Array.isArray(this.paramList) ? this.paramList : [];
      const valid = rows.filter(it => it && it.paramName && it.paramName.trim() !== '')
      return saveProductParam(productId, valid)
    },
    /** 提交按钮 */
    submitForm() {
      // 清空的下拉/数字项统一转 null，避免空串传到后端 Long/BigDecimal
      if (this.form.seriesId === '') this.form.seriesId = null;
      if (this.form.priceOriginal === '') this.form.priceOriginal = null;
      if (!this.form.productType) this.form.productType = 1;
      this.$refs["form"].validate(valid => {
        if (valid) {
          if(this.albumPics){
            this.form.albumPics = this.albumPics.toString()
          }
          if(this.form.categoryId && Array.isArray(this.form.categoryId)){
            this.form.categoryId = this.form.categoryId.pop()
          }
          //商品价格没填时取sku的最低价；产品介绍（type=2）无支付，不强制价格
          if (this.form.productType !== 2 && !this.form.price && this.form.skuList && this.form.skuList.length) {
            const prices = this.form.skuList.map(it => Number(it.price)).filter(it => !Number.isNaN(it) && it > 0)
            if (prices.length) {
              this.form.price = Math.min.apply(Math, prices)
            }
          }
          // D10：pms_sku.price 为 NOT NULL。产品介绍允许不填价，
          // 这里统一把空的 SKU 价格补 0，避免后端 INSERT 报「Field 'price' doesn't have a default value」整单回滚。
          if (this.form.productType === 2 && this.form.skuList && this.form.skuList.length) {
            this.form.skuList = this.form.skuList.map(it => ({
              ...it,
              price: (it.price === null || it.price === undefined || it.price === '') ? 0 : it.price,
            }))
          }
          if (this.form.id != null) {
            updatePmsProduct(this.form).then(response => {
              // 商品保存成功后再保存参数（参数依赖商品id）
              return this.saveParams(this.form.id)
            }).then(() => {
              this.$modal.msgSuccess("修改成功");
              this.cancel();
            }).catch(() => {
              this.$modal.msgError("保存失败，请重试");
            });
          } else {
            addPmsProduct(this.form).then(response => {
              this.$modal.msgSuccess("新增成功，可在商品列表中再次编辑以补充参数");
              this.cancel();
            });
          }
        }else{
          if(this.form.name){
            this.$alert('请填写规格价格', '提示', {
              confirmButtonText: '确定',
            });
          }else{
            this.$alert('请填写商品名称', '提示', {
              confirmButtonText: '确定',
            });
          }
        }
      });
    },
    cancel() {
      this.$tab.closeOpenPage({ path: '/pms/product' })
    },
    changeName(s, idx, val) {
      s.options[idx].name = val;
      if (s.options.length - 1 !== idx || s.options.length >= this.maxOptionNum) {
        return
      }
      s.options.push({name: null})
    },
    addSkuSort() {
      this.productAttr.push({
        name: null,
        options: [{name: null}]
      })
    },
    deleteSkuSort(idx) {
      this.productAttr.splice(idx);
    },
    deleteOption(s, idx) {
      s.options.splice(idx, 1);
    }
  }
}
</script>

<style lang="stylus">
.add-product-wrapper
  padding 12px
  .content
    margin 0 auto
    width 75%
    min-width 800px
  .sku-wrapper
    background-color #f7f8fa
    padding 12px
    .sku_sorts
      .sku_sort
        background-color white
        margin-bottom 12px
        .label
          padding 8px
        .values
          padding 8px 0 0 8px
          border-top 1px solid $border-color
          display flex
          flex-wrap wrap
          .value
            padding 0 32px 8px 0
            width 200px!important
            display flex
            align-items center
  .img-upload-mini .el-upload--picture-card
    width: 48px;
    height: 48px;
    line-height: 57px;
</style>
