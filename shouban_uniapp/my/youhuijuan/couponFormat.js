export const formatCouponAmount = value => {
	const amount = Number(value || 0);
	return Number.isInteger(amount) ? String(amount) : amount.toFixed(2);
};

const parseDateParts = value => {
	if (!value) {
		return null;
	}
	const match = String(value).trim().match(/(\d{4})[-./](\d{1,2})[-./](\d{1,2})/);
	if (!match) {
		return null;
	}
	return {
		year: match[1],
		month: Number(match[2]),
		day: Number(match[3])
	};
};

const toStartDotDate = value => {
	const parts = parseDateParts(value);
	if (!parts) {
		return '';
	}
	return `${parts.year}.${parts.month}.${parts.day}`;
};

const toEndDotDate = value => {
	const parts = parseDateParts(value);
	if (!parts) {
		return '';
	}
	return `${parts.month}.${parts.day}`;
};

export const normalizeCouponDateRange = value => {
	const text = String(value || '').trim();
	if (!text) {
		return '';
	}
	const matches = text.match(/\d{4}[-./]\d{1,2}[-./]\d{1,2}/g);
	if (!matches || matches.length < 2) {
		return text;
	}
	const [start, end] = matches;
	return formatCouponDateRange(start, end);
};

export const formatCouponDateRange = (start, end) => {
	const startText = toStartDotDate(start);
	const endText = toEndDotDate(end);
	if (startText && endText) {
		return `${startText}-${endText}`;
	}
	return startText || endText || '--';
};

export const mapCouponDisplayItem = (item = {}) => ({
	...item,
	amount: Number(item.amount),
	threshold: Number(item.threshold),
	startDate: item.startTime || item.receiveTime || item.useStartTime || item.createTime || '',
	endDate: item.endTime || item.expireTime || item.useEndTime || '',
	dateRange: formatCouponDateRange(
		item.startTime || item.receiveTime || item.useStartTime || item.createTime,
		item.endTime || item.expireTime || item.useEndTime
	) || normalizeCouponDateRange(item.dateRange),
	status: item.status == null ? undefined : Number(item.status)
});
