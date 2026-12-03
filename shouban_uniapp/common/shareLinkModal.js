import {
	hasAppModalHost,
	showAppModal
} from './appModal.js';

const copyText = (text, toastTitle = '复制成功') => new Promise(resolve => {
	if (!text) {
		resolve(false);
		return;
	}
	uni.setClipboardData({
		data: text,
		success: () => {
			uni.showToast({
				title: toastTitle,
				icon: 'none'
			});
			resolve(true);
		},
		fail: () => resolve(false)
	});
});

/**
 * 链接分享/邀请弹框：展示链接并支持一键复制
 * @returns {Promise<boolean>} 是否已复制
 */
export const showShareLinkModal = async ({
	title = '分享链接',
	subtitle = '',
	link = '',
	copyText: copyContent = '',
	confirmText = '复制链接',
	cancelText = '关闭',
	showCancel = true
} = {}) => {
	const displayLink = String(link || copyContent || '').trim();
	if (!displayLink) {
		uni.showToast({
			title: '链接生成失败',
			icon: 'none'
		});
		return false;
	}

	const content = copyContent || displayLink;
	const modalOptions = {
		title,
		subtitle,
		content: displayLink,
		contentAlign: 'left',
		confirmText,
		cancelText,
		showCancel
	};

	let result;
	if (hasAppModalHost()) {
		result = await showAppModal(modalOptions);
	} else {
		result = await showAppModal({
			...modalOptions,
			preferNative: true
		});
	}

	if (result?.confirm) {
		return copyText(content);
	}
	return false;
};
