export function resolveRowUserName(row = {}) {
  return row.userName
    || row.userEntity?.userName
    || row.user?.userName
    || row.nickName
    || ''
}

export function resolveRowUserPhone(row = {}) {
  return row.userPhone
    || row.userEntity?.phone
    || row.user?.phone
    || row.phone
    || ''
}

export function normalizeListUsers(list = []) {
  return (list || []).map((row) => {
    if (!row || typeof row !== 'object') {
      return row
    }
    return {
      ...row,
      userName: resolveRowUserName(row),
      userPhone: resolveRowUserPhone(row),
    }
  })
}
