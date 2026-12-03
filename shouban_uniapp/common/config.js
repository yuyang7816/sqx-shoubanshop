/**
 * 服务端 API 配置
 * 切换环境：注释/取消注释下面一组 ROOTPATH 即可
 * 对齐 application.yml：port=9294 · context-path=/sqx_fast · jwt.header=token
 */

// ----- 本地开发（App / 小程序 / 真机，把 IP 换成你的电脑地址）-----
// const ROOTPATH = 'http://127.0.0.1:9294/sqx_fast';
// const ROOTPATHUPLOAD = 'http://127.0.0.1:9294/sqx_fast';

// ----- H5 浏览器开发（npm run dev:h5，走 vite 代理）-----
const ROOTPATH = '/sqx_fast';
const ROOTPATHUPLOAD = '/sqx_fast';

// ----- 线上 / 测试服（改成你自己的域名）-----
// const ROOTPATH = 'https://你的域名/sqx_fast';
// const ROOTPATHUPLOAD = 'https://你的域名/sqx_fast';

/** 用户端 H5 站点域名（邀请/分享链接，不含 API context-path） */
const PROD_H5_SITE_ORIGIN = 'http://127.0.0.1:5173';

export const getH5SiteOrigin = () => {
	const root = String(ROOTPATH || '').trim();
	if (root.startsWith('http')) {
		return root.replace(/\/sqx_fast\/?$/, '');
	}
	return PROD_H5_SITE_ORIGIN;
};

/** JWT 请求头，与后端 sqx.jwt.header 一致 */
const TOKEN_HEADER = 'token';

/** 公众号授权 AppId（H5 微信内浏览器登录） */
const OAUTH_APPID = '';

/** true=全部 mock；false=仅 MOCK_ENDPOINTS 里的域走 mock */
const MOCK_MODE = false;

/**
 * 仍走 mock 的业务域（MOCK_MODE=false 时生效）
 * 可选：mall address coupon order prize auth cabinet delivery record welfare demon coin collection invite
 */
const MOCK_ENDPOINTS = [];

/** 开发环境模拟支付（已禁用，生产必须走真实微信/支付宝） */
const MOCK_PAY_SIMULATE = false;

export const isMockEndpoint = (domain) => {
	if (MOCK_MODE) {
		return true;
	}
	return MOCK_ENDPOINTS.includes(domain);
};

const toWsHost = (httpHost) => {
	if (httpHost.startsWith('http')) {
		return httpHost.replace(/^http/, 'ws');
	}
	return 'ws://127.0.0.1:9294/sqx_fast';
};

const config = {
	APIHOST: ROOTPATH,
	UPLOADAPI: ROOTPATHUPLOAD,
	WSHOST1: toWsHost(ROOTPATH),
	TOKEN_HEADER,
	OAUTH_APPID,
	MOCK_MODE,
	MOCK_ENDPOINTS,
	MOCK_PAY_SIMULATE
};

export default config;
