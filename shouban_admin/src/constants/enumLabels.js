/** 枚举值 → 中文展示文案 */

export function labelOf(map, value, fallback = '-') {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  return map[value] ?? map[String(value)] ?? fallback
}

/** 提现账户类型：1=支付宝 2=微信 */
export const withdrawAccountTypeMap = {
  1: '支付宝',
  2: '微信',
}

/** 提现记录状态：1=发起提现 2=提现成功 3=拒绝提现 */
export const withdrawStatusMap = {
  1: '发起提现',
  2: '提现成功',
  3: '拒绝提现',
}

/** 提现账户类型：1=支付宝 2=微信 */
export const withdrawalAccountTypeMap = {
  1: '支付宝',
  2: '微信',
}

/** 钱包流水方向：1=收入 2=支出 */
export const walletDirectionMap = {
  1: '收入',
  2: '支出',
}

/** 钱包流水状态：1=待处理 2=已完成 3=已取消 4=失败 */
export const walletTransactionStatusMap = {
  1: '待处理',
  2: '已完成',
  3: '已取消',
  4: '失败',
}

/** 钱包流水交易类型：1=充值 2=消费 3=退款 5=系统调整 6=退保证金 */
export const walletTransactionTypeMap = {
  1: '充值',
  2: '消费',
  3: '退款',
  5: '系统调整',
  6: '退保证金',
}

/** 钱包流水业务类型：1=余额充值 2=订单支付 3=活动奖励 5=退款 6=退保证金 */
export const walletBizTypeMap = {
  1: '余额充值',
  2: '订单支付',
  3: '活动奖励',
  5: '退款',
  6: '退保证金',
}

/** 分销佣金类型：0=提现 1=订单佣金 */
export const referralCommissionTypeMap = {
  0: '提现',
  1: '订单佣金',
}

/** 邀请 PLUS 币业务类型 */
export const invitePlusCoinBizTypeMap = {
  5: '邀请奖励',
  11: '一级订单分佣',
  12: '二级订单分佣',
}

/** 邀请级别 */
export const inviteLevelMap = {
  1: '一级',
  2: '二级',
}

/** 消息类型：1=系统公告 2=用户消息 */
export const messageTypeMap = {
  1: '系统公告',
  2: '用户消息',
}

/** 已读状态：0=未读 1=已读 */
export const readStatusMap = {
  0: '未读',
  1: '已读',
}

/** 商城订单状态 */
export const mallOrderStatusMap = {
  0: '待支付',
  1: '待发货',
  2: '已发货',
  3: '已完成',
  4: '已取消',
}

/** 商城售后状态 */
export const mallRefundStatusMap = {
  0: '待审核',
  1: '已同意',
  2: '已拒绝',
  3: '已退款',
}
