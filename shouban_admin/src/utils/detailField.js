/** 详情弹窗：隐藏不应展示的后端字段 */
export const DETAIL_HIDDEN_KEYS = new Set([
  'userEntity',
  'withdrawalAccount',
  'userName',
  'userPhone',
  'password',
  'maOpenId',
  'mpOpenId',
  'unionId',
  'appleId',
  'cid',
  'avatar',
  'sex',
  'age',
  'platform',
  'userType',
  'sysPhone',
  'invitationCode',
  'superiorInvitationCode',
  'referralCommissionRate',
  'referralCommissionRateLevel2',
  'extraData',
])

/** 常见字段中文标签 */
export const DETAIL_FIELD_LABELS = {
  id: 'ID',
  userId: '用户ID',
  createTime: '创建时间',
  updateTime: '更新时间',
  isRead: '已读',
  phone: '用户手机',
  serviceFee: '手续费',
  actualAmount: '到账金额',
  accountName: '账户名称',
  accountNumber: '账号',
  accountType: '账户类型',
  type: '账户类型',
  processTime: '处理时间',
  withdrawTime: '转账时间',
  reason: '拒绝理由',
  amount: '金额',
  status: '状态',
  title: '标题',
  content: '内容',
  url: '跳转链接',
  dataId: '关联数据ID',
  imageUrls: '图片',
  description: '描述',
  bizType: '业务类型',
  bizId: '业务ID',
  transactionType: '交易类型',
  direction: '资金流向',
}

/** 提现账户：1=支付宝 2=微信（与 C 端、withdrawal_account 表一致） */
export const WITHDRAW_ACCOUNT_TYPE = {
  ALIPAY: 1,
  WECHAT: 2,
}

export const withdrawAccountTypeOptions = [
  { label: '支付宝', value: WITHDRAW_ACCOUNT_TYPE.ALIPAY },
  { label: '微信', value: WITHDRAW_ACCOUNT_TYPE.WECHAT },
]

export function resolveDetailLabel(key, fallback) {
  return DETAIL_FIELD_LABELS[key] || fallback || key
}

export function isWechatWithdrawAccount(type) {
  return Number(type) === WITHDRAW_ACCOUNT_TYPE.WECHAT
}

export function isImageUrl(value) {
  if (value === null || value === undefined || value === '') return false
  const text = String(value).trim()
  if (!text) return false
  if (/^data:image\//i.test(text)) return true
  if (/^https?:\/\//i.test(text) && /\.(jpg|jpeg|png|gif|webp|bmp|svg)(\?|$)/i.test(text)) return true
  if (/^https?:\/\//i.test(text) && /(\/upload|\/image|\/img|\/file|\/oss)/i.test(text)) return true
  return false
}

export function parseImageList(value) {
  if (value === null || value === undefined || value === '') return []
  if (Array.isArray(value)) {
    return value.map((item) => String(item || '').trim()).filter(Boolean)
  }
  const text = String(value).trim()
  if (!text) return []
  if (text.startsWith('[')) {
    try {
      const parsed = JSON.parse(text)
      if (Array.isArray(parsed)) {
        return parsed.map((item) => String(item || '').trim()).filter(Boolean)
      }
    } catch {
      // ignore
    }
  }
  if (text.includes(',')) {
    return text.split(',').map((item) => item.trim()).filter(Boolean)
  }
  return [text]
}
