import config from './config.js';
import {
	postJson
} from './httpRequest.js';

const unwrap = res => {
	if (!res || res.code !== 0) {
		throw new Error(res?.msg || '请求失败');
	}
	return res.data;
};

export const CHAT_MSG_TYPE = {
	TEXT: 1,
	MALL_ORDER: 2,
	DELIVERY: 3,
	REFUND: 4
};

export const sendCustomerChatMessage = async payload => {
	const body = typeof payload === 'string'
		? {
			content: payload
		}
		: payload;
	return unwrap(await postJson('/app/customer-chat/send', body));
};

export const sendCustomerChatOrder = async (msgType, refId) => sendCustomerChatMessage({
	msgType,
	refId
});

export const fetchCustomerChatHistory = async (afterId = null) => unwrap(await postJson('/app/customer-chat/history', afterId ? {
	afterId
} : {})) || [];

export const fetchCustomerChatSummary = async () => unwrap(await postJson('/app/customer-chat/summary', {})) || {};

export const markCustomerChatRead = async () => unwrap(await postJson('/app/customer-chat/read', {}));

export const parseChatOrderCard = message => {
	const type = Number(message?.msgType || message?.msg_type || 1);
	if (type === CHAT_MSG_TYPE.TEXT) {
		return null;
	}
	const raw = message?.extraData || message?.extra_data;
	if (!raw) {
		return null;
	}
	try {
		return typeof raw === 'string' ? JSON.parse(raw) : raw;
	} catch (e) {
		return null;
	}
};

export const buildCustomerChatWsUrl = () => {
	const token = uni.getStorageSync('token') || '';
	const wsBase = String(config.WSHOST1 || config.APIHOST || '').replace(/\/+$/, '');
	const wsHost = wsBase.replace(/^http/i, match => (match.toLowerCase() === 'https' ? 'wss' : 'ws'));
	const query = [`client=app`, `${config.TOKEN_HEADER}=${encodeURIComponent(token)}`].join('&');
	return `${wsHost}/ws/customer-chat?${query}`;
};
