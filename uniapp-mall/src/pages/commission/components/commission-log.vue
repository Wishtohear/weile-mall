<!-- 分销明细  -->
<template>
  <view class="distribution-log-wrap">
    <view class="header-box">
      <view class="header-title">
        <view class="title">实时动态</view>
        <text class="cicon-forward"></text>
      </view>
    </view>
    <scroll-view
      scroll-y="true"
      @scrolltolower="loadmore"
      class="scroll-box log-scroll"
      scroll-with-animation="true"
    >
      <view v-if="state.pagination.data">
        <view
          class="log-item-box ss-flex ss-row-between"
          v-for="item in state.pagination.data"
          :key="item.id"
        >
          <view class="log-item-wrap">
            <view class="log-item ss-flex ss-ellipsis-1 ss-col-center">
              <view class="ss-flex ss-col-center">
                <view class="log-img ss-flex ss-row-center ss-col-center">
                  <text class="cicon-service-fill log-img-icon"></text>
                </view>
              </view>
              <view class="log-text ss-ellipsis-1">
                {{ item.remark }}
                <text v-if="item.amount" class="log-amount"> +{{ item.amount }}</text>
              </view>
            </view>
          </view>
          <text class="log-time">{{ dayjs(item.create_time).fromNow() }}</text>
        </view>
      </view>

      <!-- 加载更多 -->
      <uni-load-more
        v-if="state.pagination.total > 0"
        :status="state.loadStatus"
        color="#333333"
        @tap="loadmore"
      />
    </scroll-view>
  </view>
</template>

<script setup>
  import sheep from '@/sheep';
  import { computed, reactive } from 'vue';
  import _ from 'lodash';
  import dayjs from 'dayjs';

  const state = reactive({
    loadStatus: '',
    pagination: {
      data: [],
      current_page: 1,
      total: 1,
      last_page: 1,
    },
  });

  async function getLog(page = 1) {
    const res = await sheep.$api.commission.log({
      page,
    });
    const paged = sheep.$helper.normalizePage(res);
    if (paged.list.length > 0 || paged.total > 0) {
      let list = _.concat(state.pagination.data, paged.list);
      state.pagination = {
        data: list,
        current_page: paged.currentPage,
        total: paged.total,
        last_page: paged.lastPage,
      };
      if (state.pagination.current_page < state.pagination.last_page) {
        state.loadStatus = 'more';
      } else {
        state.loadStatus = 'noMore';
      }
    } else {
      state.loadStatus = 'noMore';
    }
  }
  getLog();

  // 加载更多
  function loadmore() {
    if (state.loadStatus !== 'noMore') {
      getLog(state.pagination.current_page + 1);
    }
  }
</script>

<style lang="scss" scoped>
  .distribution-log-wrap {
    width: 690rpx;
    margin: 0 auto;
    margin-bottom: 20rpx;
    border-radius: 12rpx;
    z-index: 3;
    position: relative;
    .header-box {
      width: 690rpx;
      height: 76rpx;
      position: relative;
      /* S7 回归：原 title2.png 静态资源缺失，改用渐变标题条 */
      background: linear-gradient(90deg, #c98b3e 0%, #e3b56b 100%);
      border-radius: 12rpx 12rpx 0 0;
      .header-title {
        position: absolute;
        left: 20rpx;
        top: 24rpx;
        display: flex;
        align-items: center;
      }
      .title {
        font-size: 28rpx;
        font-weight: 500;
        color: #ffffff;
        line-height: 30rpx;
      }
      .cicon-forward {
        font-size: 30rpx;
        font-weight: 400;
        color: #ffffff;
        line-height: 30rpx;
      }
    }
    .log-scroll {
      height: 600rpx;
      background: #fdfae9;
      padding: 10rpx 20rpx 0;
      box-sizing: border-box;
      border-radius: 0 0 12rpx 12rpx;

      .log-item-box {
        margin-bottom: 20rpx;
        .log-time {
          // margin-left: 30rpx;
          text-align: right;
          font-size: 24rpx;
          font-family: OPPOSANS;
          font-weight: 400;
          color: #c4c4c4;
        }
      }

      .loadmore-wrap {
        // line-height: 80rpx;
      }

      .log-item {
        // background: rgba(#ffffff, 0.2);
        border-radius: 24rpx;
        padding: 6rpx 20rpx 6rpx 12rpx;

        .log-img {
          width: 40rpx;
          height: 40rpx;
          border-radius: 50%;
          margin-right: 10rpx;
          background: #f0e2bf;

          .log-img-icon {
            font-size: 24rpx;
            color: #a17545;
          }
        }

        .log-text {
          max-width: 480rpx;
          font-size: 24rpx;
          font-weight: 500;
          color: #333333;

          .log-amount {
            color: $red;
          }
        }
      }
    }
  }
</style>
