<template>
  <div class="home-wrapper">
    <el-card style="margin: 20px 20px; font-size: 14px">
      <div class="first"><img alt="" :src="avatar" style="width: 50px; height: 50px; float:left; margin-right:10px;border-radius:50%" />
        <p style="font-size:16px;margin-bottom:8px">{{name}}，{{hello}}</p>
        <p style="font-size:12px;color:rgb(185, 181, 189)">今天是：{{nowTime}}</p>
      </div>
      <div class="first">
        <ul>
          <li class="li" style="width: 33%">会员数
          </li>
          <li class="li" style="width: 33%">加购数
          </li>
          <li class="li" style="width: 33%">
            分销商数
            <el-popover class="ml5" content="功能暂未开发" placement="top" trigger="hover"><i class="el-icon-warning-outline" slot="reference"></i></el-popover>
          </li>
        </ul>
        <ul>
          <li class="da" style="width: 33%">
             <router-link to="/member/member">{{ memberAndCartStatisticsObj.memberCount }}</router-link>

          </li>
          <li class="da" style="width: 33%">
             <router-link to="/member/shoppingCart">{{ memberAndCartStatisticsObj.cartCount }}</router-link>
          </li>
          <li class="da" style="width: 33%">
            10
          </li>
        </ul>
      </div>
    </el-card>
    <el-row class="pl20 pr20" :gutter="10">
      <el-col :span="8">
        <el-card shadow="always" style="padding-bottom: 30px">
          <div slot="header"><span>售后</span></div>
          <ul style="margin-top: 10px">
            <li class="li" style="width: 50%">待处理
            </li>
            <li class="li" style="width: 50%">处理中
            </li>
          </ul>
          <ul>
            <li class="da" style="width: 50%">
              <router-link :to="{path:'/order/aftersale', query:{status:0}}">{{ orderAndAftersaleStatisticsObj.pendingAftersaleCount }}</router-link>
            </li>
            <li class="da" style="width: 50%">
              <router-link :to="{path:'/order/aftersale', query:{status:1}}">{{ orderAndAftersaleStatisticsObj.processingAftersaleCount }}</router-link>
            </li>
          </ul>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="always" style="padding-bottom: 30px">
          <div slot="header"><span>订单</span></div>
          <div>
            <ul style="margin-top: 10px">
              <li class="li">未发订单数
              </li>
              <li class="li">今日订单数
              </li>
              <li class="li">今日成交额
              </li>
              <li class="li">今日发货数
              </li>
            </ul>
            <ul>
              <li class="da">
                <router-link :to="{path:'/order/order',query:{status:1}}">{{ orderAndAftersaleStatisticsObj.waitDeliveredCount }}</router-link>
              </li>
              <li class="da">
                 <router-link :to="{path:'/order/order',query:{today:true}}">{{ orderAndAftersaleStatisticsObj.todayOrderCount }}</router-link>
              </li>
              <li class="da">
                 <router-link :to="{path:'/order/order',query:{today:true,status:1}}">{{ orderAndAftersaleStatisticsObj.todayTransactionAmount }}</router-link>
              </li>
              <li class="da">
                 <router-link :to="{path:'/order/order',query:{today:true, status: 2}}">{{ orderAndAftersaleStatisticsObj.todayHasDeliveredCount }}</router-link>
              </li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row class="pl20 pr20" :gutter="10">
      <el-col :span="24">
        <order-line-chart></order-line-chart>
        <div class="card transform">
          <top-product></top-product>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
<script>
import PanelGroup from '@/views/components/PanelGroup'
import {mapGetters} from 'vuex'
import OrderLineChart from "@/views/dashboard/OrderLineChart.vue";
import TopProduct from "@/views/components/IndexOrderPanelGroup/TopProduct.vue";
import {memberAndCartStatistics, orderAndAftersaleStatistics} from "@/api/statistics";

export default {
  components: {
    PanelGroup,
    OrderLineChart,
    TopProduct
  },
  data() {
    return {
      nowTime: '',
      hello: '',
      memberAndCartStatisticsObj: {
        memberCount: 0,
        cartCount: 0
      },
      orderAndAftersaleStatisticsObj: {
        pendingAftersaleCount: 0,
        processingAftersaleCount: 0,
        waitDeliveredCount: 0,
        todayHasDeliveredCount: 0,
        todayOrderCount: 0,
        todayTransactionAmount: 0
      }
    }
  },
  computed: {
    ...mapGetters(['avatar', 'name'])
  },
  created() {
    this.showTimes()
    this.helloTimes()
    this.memberAndCartStat()
    this.orderAndAftersaleStat()
  },
  methods: {
    timeFormate(timeStamp) {
      let year = new Date(timeStamp).getFullYear()
      let month =
        new Date(timeStamp).getMonth() + 1 < 10
          ? '0' + (new Date(timeStamp).getMonth() + 1)
          : new Date(timeStamp).getMonth() + 1
      let date =
        new Date(timeStamp).getDate() < 10
          ? '0' + new Date(timeStamp).getDate()
          : new Date(timeStamp).getDate()
      let hh =
        new Date(timeStamp).getHours() < 10
          ? '0' + new Date(timeStamp).getHours()
          : new Date(timeStamp).getHours()
      let mm =
        new Date(timeStamp).getMinutes() < 10
          ? '0' + new Date(timeStamp).getMinutes()
          : new Date(timeStamp).getMinutes()
      let ss =
        new Date(timeStamp).getSeconds() < 10
          ? '0' + new Date(timeStamp).getSeconds()
          : new Date(timeStamp).getSeconds()
      let week = new Date(timeStamp).getDay()
      let weeks = ['日', '一', '二', '三', '四', '五', '六']
      let getWeek = '星期' + weeks[week]
      this.nowTime =
        year +
        '年' +
        month +
        '月' +
        date +
        '日' +
        ' ' +

        getWeek
    },
    showTimes() {
      this.timeFormate(new Date())
    },
    helloTimes() {
      let hh = new Date().getHours()
      if (0 < hh < 12) {
        this.hello = '上午好'
      } else if (hh < 18) {
        this.hello = '下午好'
      } else {
        this.hello = '晚上好'
      }
    },
    memberAndCartStat(){
      memberAndCartStatistics().then((response) => {
        this.memberAndCartStatisticsObj = response
      })
    },
    orderAndAftersaleStat(){
      orderAndAftersaleStatistics().then((response) => {
        this.orderAndAftersaleStatisticsObj = response
      })
    }
  }
}
</script>

<style scoped lang="stylus">
.home-wrapper

  .li {
    float: left;
    width: 25%;
    font-size: 12px;
    color: rgb(185, 181, 189);
  }

  .da {
    float: left;
    width: 25%;
    font-size: 20px;
  }

  .first {
    float: left;
    width: 50%;
    margin-bottom: 20px;
  }

  .el-table .warning-row {
    background: rgb(39, 138, 230);
  }
</style>
