<script setup>
import { ref } from 'vue'
import BannerPanel from '@/views/business/BannerPanel.vue'
import ConfigSectionView from '@/views/settings/ConfigSectionView.vue'

const activeTab = ref('banner')
</script>

<template>
  <div class="home-decoration">
    <el-card shadow="never" class="page-card home-decoration__header">
      <strong>首页装修</strong>
      <div class="home-decoration__desc">配置首页轮播、导航、推广区块及扫码进群弹窗等内容</div>
    </el-card>

    <el-tabs v-model="activeTab" class="home-decoration__tabs">
      <el-tab-pane label="轮播图" name="banner" lazy>
        <BannerPanel
          :classify="1"
          title="首页轮播"
          description="首页顶部轮播 Banner，支持配置跳转链接"
        />
      </el-tab-pane>

      <el-tab-pane label="金刚区" name="nav" lazy>
        <BannerPanel
          :classify="2"
          title="首页金刚区"
          description="轮播下方的快捷入口图标，建议配置 4~8 个"
        />
      </el-tab-pane>

      <el-tab-pane label="推广左图" name="promo-left" lazy>
        <BannerPanel
          :classify="3"
          title="推广左图"
          description="首页中部左侧推广图，用户点击后弹出「扫码进群」窗口；通常只需 1 条启用记录"
          :show-url-field="false"
        />
      </el-tab-pane>

      <el-tab-pane label="推广区块" name="promo-right" lazy>
        <BannerPanel
          :classify="4"
          title="推广区块"
          description="首页中部右侧及底部推广图；右侧取排序第 1 条，底部取排序第 2 条"
        />
      </el-tab-pane>

      <el-tab-pane label="扫码进群" name="official-group" lazy>
        <ConfigSectionView section-id="official-group" />
      </el-tab-pane>

      <el-tab-pane label="新人攻略" name="newbie-guide" lazy>
        <ConfigSectionView section-id="newbie-guide" />
      </el-tab-pane>

      <el-tab-pane label="发货须知" name="delivery" lazy>
        <ConfigSectionView section-id="prot-delivery" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.home-decoration__header {
  margin-bottom: 12px;
}

.home-decoration__desc {
  margin-top: 6px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.home-decoration__tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
  padding: 0 16px;
  background: transparent;
  border-radius: 8px;
}

.home-decoration__tabs :deep(.el-tab-pane) {
  padding-top: 12px;
}
</style>
