const PAY_TYPE_LABEL = {
	balance: '钱包余额',
	alipay: '支付宝支付',
	ali: '支付宝支付',
	wx: '微信支付',
	wechat: '微信支付',
	weixin: '微信支付',
	mock: '模拟支付',
	online: '在线支付'
};

const ORDER_STATUS_LABEL = {
	0: '待支付',
	1: '待发货',
	2: '已发货',
	3: '已完成',
	4: '已取消',
	5: '售后中',
	6: '已退款'
};

const REFUND_STATUS_LABEL = {
	0: '售后审核中',
	1: '售后已通过',
	2: '售后已拒绝',
	3: '已退款'
};

export const formatOrderPayType = payType => {
	const key = String(payType || '').trim().toLowerCase();
	if (!key) {
		return '未支付';
	}
	return PAY_TYPE_LABEL[key] || payType;
};

export const formatOrderStatus = status => ORDER_STATUS_LABEL[status] || '处理中';

export const formatRefundStatus = (status, fallback = '') => {
	if (status == null || status === '') {
		return fallback || '';
	}
	return REFUND_STATUS_LABEL[status] || fallback || '售后处理中';
};

export const canCancelOrder = order => {
	if (!order) {
		return false;
	}
	return order.status === 0 || order.status === 1;
};

export const canApplyRefund = order => {
	if (!order) {
		return false;
	}
	if (order.status !== 2) {
		return false;
	}
	if (order.refundStatus === 0 || order.refundStatus === 1 || order.status === 5) {
		return false;
	}
	return order.refundStatus !== 2;
};

export const canViewOrderLogistics = order => !!order && (order.status === 2 || order.status === 3) && !!order.expressNo;

export const canViewRefundLogistics = item => !!item && !!item.canViewLogistics;

export const canViewDeliveryLogistics = item => !!item && !!item.canViewLogistics;

export const formatDeliveryType = type => {
	if (type === 1) {
		return '快递配送';
	}
	if (type === 2) {
		return '放入赏袋';
	}
	return '-';
};

export const canRemindShip = order => !!order && order.status === 1;

export const canConfirmOrder = order => !!order && order.status === 2;

export const canPayOrder = order => !!order && order.status === 0;
