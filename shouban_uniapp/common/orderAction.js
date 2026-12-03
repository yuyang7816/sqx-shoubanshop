import {
	showAppModal
} from './appModal.js';

export const getCancelOrderTip = status => {
	if (Number(status) === 0) {
		return '确认取消该订单吗？取消后订单将关闭。';
	}
	return '商家尚未发货，确认取消订单吗？系统将自动原路退款至您的支付账户。';
};

export const getCancelSuccessTip = status => {
	if (Number(status) === 0) {
		return '订单已取消';
	}
	return '订单已取消，退款将原路返回';
};

export const confirmCancelOrder = async status => {
	const result = await showAppModal({
		title: '取消订单',
		content: getCancelOrderTip(status),
		confirmText: '确认取消',
		cancelText: '再想想',
		showCancel: true,
		contentAlign: 'left'
	});
	return !!result?.confirm;
};

export const confirmCancelDelivery = async () => {
	const result = await showAppModal({
		title: '取消发货',
		content: '取消后赏品将退回赏袋，未发货前可随时重新申请。确认取消吗？',
		confirmText: '确认取消',
		cancelText: '再想想',
		showCancel: true,
		contentAlign: 'left'
	});
	return !!result?.confirm;
};
