import { protectedRoutes } from '@/router/routes'
import { isAuth } from '@/utils/tool'

function canAccess(meta = {}) {
  if (meta?.hidden) {
    return false
  }
  if (!meta?.permission) {
    return true
  }
  return isAuth(meta.permission)
}

function mapRouteToMenu(route) {
  const meta = route.meta || {}
  if (meta.hidden) {
    return null
  }

  const childMenus = (route.children || [])
    .map(mapRouteToMenu)
    .filter(Boolean)

  if (route.children?.length) {
    if (!childMenus.length) {
      return null
    }
    return {
      id: route.name || route.path,
      title: meta.title || route.name,
      icon: meta.icon || '',
      path: typeof route.redirect === 'string' ? route.redirect : childMenus[0]?.path || route.path,
      children: childMenus,
    }
  }

  if (!canAccess(meta)) {
    return null
  }

  return {
    id: route.name || route.path,
    title: meta.title || route.name,
    icon: meta.icon || '',
    path: route.path,
    children: [],
  }
}

/** 以前端 routes.js 为准构建侧边栏，避免后端旧菜单结构/乱码影响展示 */
export function buildRouteMenuTree() {
  return protectedRoutes
    .map(mapRouteToMenu)
    .filter(Boolean)
}
