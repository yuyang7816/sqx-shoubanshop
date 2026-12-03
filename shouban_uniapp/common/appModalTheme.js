/** 项目主题弹框配色，与 #1A1A1A / #FBFBD8 主色一致 */
export const APP_MODAL_THEME = {
	overlayOpacity: 0.72,
	cardBg: '#242424',
	cardBorder: 'rgba(251, 251, 216, 0.12)',
	titleColor: '#FBFBD8',
	contentColor: 'rgba(255, 248, 234, 0.82)',
	cancelColor: '#FBFBD8',
	cancelBorder: 'rgba(251, 251, 216, 0.48)',
	cancelBg: 'rgba(255, 255, 255, 0.06)',
	confirmColor: '#1A1A1A',
	confirmGradient: 'linear-gradient(90deg, #4A4A4A 0%, #FBFBD8 100%)',
	inputBg: 'rgba(255, 255, 255, 0.08)',
	inputColor: '#FFF8EA',
	inputPlaceholder: 'rgba(255, 248, 234, 0.45)'
};

export const buildModalButtonStyle = (type = 'confirm') => {
	const base = {
		flex: '1',
		height: '76rpx',
		borderRadius: '38rpx',
		fontSize: '28rpx',
		fontWeight: '600',
		border: 'none'
	};
	if (type === 'cancel') {
		return {
			...base,
			color: APP_MODAL_THEME.cancelColor,
			background: APP_MODAL_THEME.cancelBg,
			border: `2rpx solid ${APP_MODAL_THEME.cancelBorder}`
		};
	}
	return {
		...base,
		color: APP_MODAL_THEME.confirmColor,
		background: APP_MODAL_THEME.confirmGradient
	};
};
