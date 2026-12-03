import config from './config.js';

/**
 * 上传本地图片到服务端 POST /file/upload，返回公网 HTTPS 可访问 URL
 * @param {string} filePath chooseImage / chooseAvatar 返回的临时路径
 * @returns {Promise<string>} 服务端返回的 HTTPS 图片地址
 */
function normalizeUploadPath(path = '') {
  const raw = String(path || '').trim()
  if (!raw) return raw
  if (raw.startsWith('http://')) {
    return `https://${raw.slice(7)}`
  }
  return raw
}

export function uploadImageFile(filePath) {
  return new Promise((resolve, reject) => {
    if (!filePath) {
      reject(new Error('请选择图片'))
      return
    }
    const token = uni.getStorageSync('token')
    uni.uploadFile({
      url: `${config.UPLOADAPI}/file/upload`,
      filePath,
      name: 'file',
      header: token ? {
        [config.TOKEN_HEADER]: token,
      } : {},
      success: (res) => {
        try {
          const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
          const uploadPath = body.data?.path || body.data?.fullPath || ''
          if (body.code === 0 && uploadPath) {
            resolve(normalizeUploadPath(uploadPath))
            return
          }
          reject(new Error(body.msg || '上传失败'))
        } catch (err) {
          reject(err)
        }
      },
      fail: (err) => {
        reject(err)
      },
    })
  })
}
