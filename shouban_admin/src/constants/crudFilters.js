export const USER_PHONE_FILTER = {
  key: 'userPhone',
  label: '用户手机号',
  type: 'input',
  placeholder: '精确匹配手机号',
}

export function statusFilter(label, options) {
  return {
    key: 'status',
    label,
    type: 'select',
    clearable: true,
    placeholder: '全部状态',
    options,
  }
}

export function inputFilter(key, label, placeholder = '') {
  return {
    key,
    label,
    type: 'input',
    placeholder,
  }
}

export function selectFilter(key, label, options, placeholder = '全部') {
  return {
    key,
    label,
    type: 'select',
    clearable: true,
    placeholder,
    options,
  }
}

export const USER_COLUMN = {
  type: 'user',
  label: '用户',
  minWidth: 140,
}

export const USER_PHONE_COLUMN = {
  prop: 'userPhone',
  label: '手机号',
  minWidth: 130,
}

export function enumOptions(map) {
  return Object.entries(map).map(([value, label]) => ({
    value: Number.isNaN(Number(value)) ? value : Number(value),
    label,
  }))
}
