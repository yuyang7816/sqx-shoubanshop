<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import UserNicknameLink from '@/components/common/UserNicknameLink.vue'
import { getCabinetDeliveryInfoApi, getCabinetDeliveryLogisticsApi } from '@/api/modules/cabinet-delivery'
import { getMallOrderInfoApi, getMallOrderLogisticsApi } from '@/api/modules/mall-order'
import { showError } from '@/utils/modal'
import { resolveMediaUrl, formatDateTime } from '@/utils/tool'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detailData = ref(null)
const logisticsData = ref(null)

const logisticsType = computed(() => (route.query.type === 'delivery' ? 'delivery' : 'order'))
const recordId = computed(() => Number(route.query.id || 0))
const referenceLabel = computed(() => (logisticsType.value === 'delivery' ? '申请单号' : '订单编号'))
const pageTitle = computed(() => (logisticsType.value === 'delivery' ? '赏袋发货物流' : '商城订单物流'))
const tracks = computed(() => logisticsData.value?.tracks || [])

const orderStatusLabelMap = {
  0: '待支付',
  1: '待发货',
  2: '已发货',
  3: '已完成',
  4: '已取消',
  5: '售后中',
  6: '已退款',
}

function formatDeliveryType(type) {
  if (type === 1) return '快递配送'
  if (type === 2) return '放入赏袋'
  return type ?? '-'
}

function formatPayType(payType) {
  const map = {
    balance: '钱包余额',
    alipay: '支付宝支付',
    ali: '支付宝支付',
    wx: '微信支付',
    wechat: '微信支付',
    weixin: '微信支付',
    mock: '模拟支付',
    online: '在线支付',
  }
  const key = String(payType || '').trim().toLowerCase()
  return map[key] || payType || '-'
}

function formatOrderStatus(status) {
  return orderStatusLabelMap[status] ?? status ?? '-'
}

async function loadData() {
  if (!recordId.value) {
    showError('缺少记录 ID')
    return
  }
  loading.value = true
  try {
    if (logisticsType.value === 'delivery') {
      const [detail, logistics] = await Promise.all([
        getCabinetDeliveryInfoApi(recordId.value),
        getCabinetDeliveryLogisticsApi(recordId.value),
      ])
      detailData.value = detail
      logisticsData.value = logistics
    } else {
      const [detail, logistics] = await Promise.all([
        getMallOrderInfoApi(recordId.value),
        getMallOrderLogisticsApi(recordId.value),
      ])
      detailData.value = detail
      logisticsData.value = logistics
    }
  } catch (error) {
    showError(error?.msg || error?.message || '加载物流详情失败')
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.back()
}

onMounted(loadData)
</script>

<template>
  <el-card v-loading="loading" shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>{{ pageTitle }}</strong>
        <el-button @click="goBack">返回</el-button>
      </div>
    </template>

    <el-descriptions v-if="detailData && logisticsType === 'order'" border :column="2" title="订单信息">
      <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="订单状态">{{ formatOrderStatus(detailData.status) }}</el-descriptions-item>
      <el-descriptions-item label="用户">
        <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
      </el-descriptions-item>
      <el-descriptions-item label="用户手机">{{ detailData.userPhone || '-' }}</el-descriptions-item>
      <el-descriptions-item label="商品名称" :span="2">{{ detailData.goodsName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="商品图片">
        <el-image
          v-if="detailData.goodsImage"
          :src="resolveMediaUrl(detailData.goodsImage)"
          fit="cover"
          style="width: 48px; height: 48px"
          :preview-src-list="[resolveMediaUrl(detailData.goodsImage)]"
        />
        <span v-else>-</span>
      </el-descriptions-item>
      <el-descriptions-item label="购买数量">{{ detailData.quantity ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="商品单价">{{ detailData.price ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="商品金额">{{ detailData.goodsAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="运费">{{ detailData.freightAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="优惠券抵扣">{{ detailData.couponAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="实付金额">{{ detailData.payAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="配送方式">{{ formatDeliveryType(detailData.deliveryType) }}</el-descriptions-item>
      <el-descriptions-item label="支付方式">{{ formatPayType(detailData.payType) }}</el-descriptions-item>
      <el-descriptions-item label="收货地址" :span="2">{{ detailData.addressSnapshot || '-' }}</el-descriptions-item>
      <el-descriptions-item label="买家备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      <el-descriptions-item label="下单时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
      <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.shipTime) }}</el-descriptions-item>
      <el-descriptions-item label="完成时间">{{ formatDateTime(detailData.finishTime) }}</el-descriptions-item>
    </el-descriptions>

    <el-descriptions v-if="detailData && logisticsType === 'delivery'" border :column="2" title="发货申请信息">
      <el-descriptions-item label="申请单号">{{ detailData.applyNo }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ detailData.statusText || detailData.status }}</el-descriptions-item>
      <el-descriptions-item label="用户">
        <UserNicknameLink :user-id="detailData.userId" :name="detailData.userName" />
      </el-descriptions-item>
      <el-descriptions-item label="用户手机">{{ detailData.userPhone || '-' }}</el-descriptions-item>
      <el-descriptions-item label="赏品件数">{{ detailData.itemCount ?? 0 }}</el-descriptions-item>
      <el-descriptions-item label="运费">{{ detailData.freightAmount ?? 0 }}</el-descriptions-item>
      <el-descriptions-item label="需付运费">{{ detailData.needPayFreight ? '是' : '否' }}</el-descriptions-item>
      <el-descriptions-item label="现金应付">{{ detailData.cashPayAmount ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="已用PLUS币">{{ detailData.plusCoinUsed ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="PLUS币抵扣">{{ detailData.plusCoinDeduct ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="收货地址" :span="2">{{ detailData.addressSnapshot || detailData.addressText || '-' }}</el-descriptions-item>
      <el-descriptions-item label="申请时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      <el-descriptions-item label="发货时间">{{ formatDateTime(detailData.shipTime) }}</el-descriptions-item>
    </el-descriptions>

    <el-table
      v-if="detailData && logisticsType === 'delivery' && detailData.items?.length"
      :data="detailData.items"
      border
      style="margin-top: 16px"
      empty-text="暂无赏品明细"
    >
      <el-table-column prop="name" label="赏品名称" min-width="140" />
      <el-table-column prop="imageUrl" label="图片" width="90">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrl"
            :src="resolveMediaUrl(row.imageUrl)"
            fit="cover"
            style="width: 48px; height: 48px"
            :preview-src-list="[resolveMediaUrl(row.imageUrl)]"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <el-descriptions v-if="detailData" border :column="2" title="物流信息" style="margin-top: 16px">
      <el-descriptions-item :label="referenceLabel">{{ logisticsData?.orderNo || detailData.orderNo || detailData.applyNo || '-' }}</el-descriptions-item>
      <el-descriptions-item label="物流状态">{{ logisticsData?.statusText || '-' }}</el-descriptions-item>
      <el-descriptions-item label="物流公司">{{ logisticsData?.expressCompany || detailData.expressCompany || '-' }}</el-descriptions-item>
      <el-descriptions-item label="物流单号">{{ logisticsData?.expressNo || detailData.expressNo || '-' }}</el-descriptions-item>
      <el-descriptions-item label="是否签收">{{ logisticsData?.signed ? '是' : '否' }}</el-descriptions-item>
    </el-descriptions>

    <el-divider content-position="left">物流轨迹</el-divider>
    <el-timeline v-if="tracks.length">
      <el-timeline-item
        v-for="(item, index) in tracks"
        :key="`${item.time}-${index}`"
        :timestamp="item.time"
        :type="index === 0 ? 'primary' : 'info'"
      >
        {{ item.content }}
      </el-timeline-item>
    </el-timeline>
    <el-empty v-else description="暂无物流轨迹" />
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
