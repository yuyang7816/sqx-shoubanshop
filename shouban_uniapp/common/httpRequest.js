import config from './config';

const handle401 = () => {
	uni.removeStorageSync("token");
	uni.removeStorageSync("userId");
	uni.removeStorageSync("phone");
	uni.removeStorageSync("openId");
	uni.showToast({
		title: '用户信息失效，请重新登录！',
		icon: 'none'
	});
};

const sendRequest = (url, data, method, header, hasToken = true) => {
	return new Promise((succ, error) => {
		const token = hasToken ? uni.getStorageSync("token") : null;
		uni.request({
			url,
			data,
			method,
			header: {
				"content-type": header,
				...(hasToken && token ? {
					[config.TOKEN_HEADER]: token
				} : {})
			},
			success: (result) => {
				if (result.data.code === 401 && token) {
					handle401();
				}
				succ(result.data);
			},
			fail: (e) => {
				error(e);
			}
		});
	});
};

export const post = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "POST", header);
};

export const postT = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "POST", header);
};

export const postJson = (url, data, header = "application/json") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "POST", header);
};

export const getT = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "GET", header);
};

export const get = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "GET", header);
};
