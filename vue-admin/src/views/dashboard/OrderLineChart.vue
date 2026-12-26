<template>
  <el-card style="margin: 20px 20px; font-size: 14px;">
    <div slot="header" class="clearfix">
      <el-row>
        <el-col :span="6">
          <div style="font-weight: bold;font-size: 16px">订单统计</div>
        </el-col>
        <el-col :span="18">
          <div style="text-align: right">
            <el-radio-group  v-model="params.type" size="small" @change="orderStat">
              <el-radio-button label="1">近七日</el-radio-button>
              <el-radio-button label="2">近三十日</el-radio-button>
            </el-radio-group>
          </div>
        </el-col>
      </el-row>
    </div>
    <div class="chart-wrap" :style="{minHeight:height,minWidth:width}">
      <div ref="chart" class="chart" :style="{height:height,width:width}"/>
      <div v-if="!loading && empty" class="chart-empty">
        <el-empty :image-size="90" description="暂无订单数据"/>
      </div>
    </div>
  </el-card>
</template>
<script>

import {orderStatistics} from "@/api/statistics";
import echarts from 'echarts'

require('echarts/theme/macarons') // echarts theme
import resize from './mixins/resize'

export default {
  mixins: [resize],
  name: "OrderLineChart",
  props: {
    width: {
      type: String,
      default: '100%'
    },
    height: {
      type: String,
      default: '440px'
    },
    autoResize: {
      type: Boolean,
      default: true
    },
  },
  data() {
    return {
      params: {
        type: 2
      },
      chartData: {},
      loading: false,
    }
  },
  computed: {
    // 图表数据全部来自后端 /dev/statistics/index/orderStatistics。
    // 后端没有真实订单时每日计数与金额均为 0，这里显示空态，不画假曲线。
    empty() {
      const {dateList = [], orderCount = [], orderAmount = []} = this.chartData || {}
      if (!dateList.length) {
        return true
      }
      return !orderCount.some(v => Number(v) > 0) && !orderAmount.some(v => Number(v) > 0)
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.initChart()
    })
  },
  beforeDestroy() {
    if (!this.chart) {
      return
    }
    this.chart.dispose()
    this.chart = null
  },
  created() {
    this.orderStat()
  },
  methods: {
    initChart() {
      if (!this.$refs.chart) {
        return
      }
      this.chart = echarts.init(this.$refs.chart, 'macarons')
      this.setOptions(this.chartData)
    },
    setOptions({dateList, orderAmount, orderCount} = {}) {
      this.chart.setOption({
        title: {
          text: '订单量趋势',
          textStyle: {
            fontSize: 14,
            fontWeight: 'bolder',
            color: '#000000'          // 主标题文字颜色
          },
        },
        xAxis: {
          data: dateList,
          type: 'category',
          boundaryGap: false,
          axisLabel: {
            rotate: 40
          },
          textStyle: {
            fontSize: 12,
          },
          axisTick: {
            show: false
          },
          axisLine: {
            lineStyle: {
              color: "#000000"
            }
          },
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          },
          padding: [5, 10]
        },
        yAxis: [
          {
            type: 'value',
            name: '金额',
            position: 'left',
            alignTicks: true,
            splitLine:{
              show: false
            },
            axisTick:{
              show: false
            },
            axisLine: {
              show: false,
              lineStyle: {
                color: "#000000"
              }
            },
          },
          {
            type: 'value',
            name: '数量',
            minInterval:1,
            position: 'right',
            splitLine:{
              show: false
            },
            axisTick:{
              show: false
            },
            axisLine: {
              show: false,
              lineStyle: {
                color: "#000000"
              }
            },
          }
        ],
        legend: {
          data: ['订单金额', '订单数']
        },
        series: [
          {
            name: '订单金额',
            itemStyle: {
              normal: {
                color: '#5b8ff9',
              }
            },
            type: 'bar',
            barMaxWidth: 20,
            data: orderAmount,
            animationDuration: 2800,
            animationEasing: 'cubicInOut'
          },
          {
            name: '订单数',
            smooth: true,
            type: 'line',
            itemStyle: {
              normal: {
                color: '#5ccfd9',
              }
            },
            yAxisIndex: 1,
            data: orderCount,
            animationDuration: 2800,
            animationEasing: 'quadraticOut'
          }
          ]
      })
    },
    orderStat(){
      this.loading = true
      orderStatistics(this.params).then(res => {
        // 数据来自后端真实订单统计；后端无订单时每日计数与金额均为 0
        const list = Array.isArray(res) ? res : []
        const orderAmount = list.map(it => {
          return it.orderAmount
        })
        const orderCount = list.map(it => {
          return it.orderCount
        })
        const dateList = list.map(it => {
          return (it.date || '').substr(5)
        })
        this.chartData = {dateList, orderAmount, orderCount}
        this.loading = false
        this.initChart()
      }).catch(() => {
        this.chartData = {dateList: [], orderAmount: [], orderCount: []}
        this.loading = false
        this.initChart()
      })
    }
  }

}
</script>
<style scoped lang="scss">
.chart-wrap {
  position: relative;
}

.chart-empty {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
