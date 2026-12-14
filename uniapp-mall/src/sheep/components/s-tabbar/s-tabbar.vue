<template>
  <view class="u-page__item" v-if="tabbar?.list.length > 0">
    <su-tabbar
      :value="path"
      :fixed="true"
      :placeholder="true"
      :safeAreaInsetBottom="true"
      :border="false"
      :inactiveColor="tabbar.inactiveColor"
      :activeColor="tabbar.activeColor"
      :midTabBar="tabbar.mode === 2"
      :customStyle="tabbarStyle"
    >
      <su-tabbar-item
        v-for="(item, index) in tabbar.list"
        :key="item.text"
        :text="item.text"
        :name="item.url"
        :isCenter="getTabbarCenter(index)"
        :centerImage="sheep.$url.cdn(item.inactiveIcon)"
        @tap="onTap(item)"
      >
        <template v-slot:active-icon>
          <!-- 纯文字项（VR演示厅）：无图标，只用大字 -->
          <text
            v-if="item.textOnly"
            class="u-page__item__slot-textOnly"
            :style="{ color: tabbar.activeColor }"
          >{{ item.textOnlyText || 'VR' }}</text>
          <!-- 字体图标项：与主题色一致，无需额外图片资源 -->
          <text
            v-else-if="item.iconClass"
            class="u-page__item__slot-iconfont"
            :class="[item.iconClass, item.activeIconClass || item.iconClass]"
            :style="{ color: tabbar.activeColor }"
          ></text>
          <image v-else class="u-page__item__slot-icon" :src="sheep.$url.static(item.activeIcon)"></image>
        </template>
        <template v-slot:inactive-icon>
          <text
            v-if="item.textOnly"
            class="u-page__item__slot-textOnly"
            :style="{ color: tabbar.inactiveColor }"
          >{{ item.textOnlyText || 'VR' }}</text>
          <text
            v-else-if="item.iconClass"
            class="u-page__item__slot-iconfont"
            :class="[item.iconClass, item.inactiveIconClass || item.iconClass]"
            :style="{ color: tabbar.inactiveColor }"
          ></text>
          <image v-else class="u-page__item__slot-icon" :src="sheep.$url.static(item.inactiveIcon)"></image>
        </template>
      </su-tabbar-item>
    </su-tabbar>
  </view>
</template>

<script setup>
  import { computed, unref } from 'vue';
  import sheep from '@/sheep';

  const tabbar = computed(() => {
    return sheep.$store('app').template.basic?.tabbar;
  });

  const tabbarStyle = computed(() => {
    const style = {
      // 参考图：白底 + 顶部 1rpx 浅灰描边，无阴影
      borderTop: '1rpx solid #eeeeee',
    };
    const backgroundStyle = tabbar.value.background;
    if (backgroundStyle?.type == 'color') {
      style.background = backgroundStyle.bgColor;
    }
    if (backgroundStyle?.type == 'image') {
      style.background = `url(${sheep.$url.cdn(
        backgroundStyle.bgImage,
      )}) no-repeat top center / 100% auto`;
    }
    return style;
  });

  // 修复历史 bug：原先写成 unref(tabbar).list % 2（数组与数字比较恒 NaN），
  // 应为 list.length（见 docs/05 §3.2 / docs/10 任务 4.6）
  const getTabbarCenter = (index) => {
    const cur = unref(tabbar);
    if (cur.mode !== 2) return false;
    return cur.list.length % 2 > 0 ? Math.ceil(cur.list.length / 2) === index + 1 : false;
  };

  const onTap = (item) => {
    sheep.$router.go(item.url);
  };

  const props = defineProps({
    path: String,
    default: '',
  });
</script>

<style lang="scss">
  .u-page {
    padding: 0;

    &__item {
      &__title {
        color: var(--textSize);
        background-color: #fff;
        padding: 15px;
        font-size: 15px;

        &__slot-title {
          color: var(--textSize);
          font-size: 14px;
        }
      }

      &__slot-icon {
        width: 25px;
        height: 25px;
      }

      /* 字体图标（线性单色，随选中态换色） */
      &__slot-iconfont {
        font-size: 44rpx;
        line-height: 25px;
      }

      /* 第 3 项「VR演示厅」纯文字 */
      &__slot-textOnly {
        font-size: 34rpx;
        font-weight: 600;
        line-height: 25px;
        letter-spacing: 1rpx;
      }
    }
  }
</style>
