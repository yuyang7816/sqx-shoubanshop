/** 首页轮播 / 推广常用跳转页面（uniapp 路径） */
export const BANNER_PAGE_OPTIONS = [
  { label: '不跳转', value: '' },
  { label: '首页', value: '/pages/index/index' },
  { label: 'PLUS赏', value: '/pages/index/plus' },
  { label: '一番赏', value: '/pages/index/fan' },
  { label: '商城', value: '/pages/mall/index' },
  { label: '新人攻略', value: '/pages/index/guide' },
  { label: '邀请好友', value: '/pages/my/invitationUser' },
  { label: '赏袋', value: '/pages/my/gift/Cabinet' },
  { label: '个人中心', value: '/pages/my/index' },
  { label: '自定义路径', value: '__custom__' },
]

export function resolveBannerUrlSelectValue(url = '') {
  const value = String(url || '').trim()
  if (!value) return ''
  const matched = BANNER_PAGE_OPTIONS.find((item) => item.value && item.value === value)
  return matched ? matched.value : '__custom__'
}
