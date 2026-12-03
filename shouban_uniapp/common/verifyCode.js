import {
	postJson
} from './httpRequest';

export const validatePhone = phone => /^1[3-9]\d{9}$/.test(phone);

export const sendPhoneVerifyCode = ({
	phone,
	bizCode
}) => postJson('/app/base/verifyCode/sendPhoneCode', {
	phone,
	bizCode
});

export const createCountdown = ({
	duration = 60,
	onTick,
	onFinish
} = {}) => {
	let remain = duration;
	onTick?.(remain);
	const timer = setInterval(() => {
		remain -= 1;
		if (remain <= 0) {
			clearInterval(timer);
			onFinish?.();
			return;
		}
		onTick?.(remain);
	}, 1000);
	return timer;
};

export const applyVerifyCodeResponse = (res, {
	onCode,
	successText = '验证码已发送'
} = {}) => {
	if (!res || res.code !== 0) {
		uni.showToast({
			title: res?.msg || '发送失败',
			icon: 'none'
		});
		return false;
	}

	const verifyCode = res.data?.code ? String(res.data.code) : '';
	if (verifyCode) {
		onCode?.(verifyCode);
		uni.showToast({
			title: `验证码：${verifyCode}`,
			icon: 'none',
			duration: 3000
		});
	} else {
		uni.showToast({
			title: successText,
			icon: 'none'
		});
	}
	return true;
};

export const requestPhoneVerifyCode = async ({
	phone,
	bizCode,
	onCode,
	successText
}) => {
	if (!phone) {
		uni.showToast({
			title: '请输入手机号',
			icon: 'none'
		});
		return false;
	}
	if (!validatePhone(phone)) {
		uni.showToast({
			title: '请输入正确的手机号',
			icon: 'none'
		});
		return false;
	}

	try {
		const res = await sendPhoneVerifyCode({
			phone,
			bizCode
		});
		return applyVerifyCodeResponse(res, {
			onCode,
			successText
		});
	} catch (error) {
		uni.showToast({
			title: error?.msg || error?.message || '发送失败',
			icon: 'none'
		});
		return false;
	}
};
