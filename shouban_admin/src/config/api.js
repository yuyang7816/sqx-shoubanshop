/**
 * 管理端 API 配置（与 java_server/sqx-application/src/main/resources/application.yml 对齐）
 * server.port=9294 · server.servlet.context-path=/sqx_fast · sqx.jwt.header=token
 */

/** 后端端口，与 application.yml server.port 一致 */
export const SERVER_PORT = 9294

/** 后端 context-path，与 application.yml server.servlet.context-path 一致 */
export const CONTEXT_PATH = '/sqx_fast'

/** 本地开发主机（与 .env.development VITE_API_BASE_URL 默认 host 一致） */
export const SERVER_HOST = 'localhost'

/**
 * JWT 请求头名称，与 application.yml sqx.jwt.header 及 Shiro JWTFilter 一致
 */
export const TOKEN_HEADER = 'token'

/** 未配置环境变量时的默认 API 基址 */
export const DEFAULT_API_BASE_URL = `http://${SERVER_HOST}:${SERVER_PORT}${CONTEXT_PATH}/`
