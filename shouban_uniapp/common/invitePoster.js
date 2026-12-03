import config from './config.js';
import { resolveCanvasImageUrl } from './mallApi.js';
import { base64ToPath } from '../almost-utils/image-tools.js';
import { downloadFile } from '../almost-utils/almost-utils.js';

const USER_CARD_BG = '#FFFFFF';
const USER_CARD_BORDER = 'rgba(26, 26, 26, 0.08)';
const USER_CARD_NAME_COLOR = '#1A1A1A';
const USER_CARD_CODE_COLOR = 'rgba(26, 26, 26, 0.72)';

const getUserCardLayout = (width, height, avatarSize = 60) => {
	const cardMarginX = 0;
	const cardMarginBottom = Math.max(10, Math.round(width * 24 / 686));
	const cardOffsetY = Math.round(width * 30 / 686);
	const innerPadding = 12;
	const cardHeight = avatarSize + innerPadding * 2;
	const cardWidth = width - cardMarginX * 2;
	const cardX = cardMarginX;
	const cardY = height - cardMarginBottom - cardHeight + cardOffsetY;
	const avatarX = cardX + innerPadding;
	const avatarY = cardY + innerPadding;
	return {
		cardX,
		cardY,
		cardWidth,
		cardHeight,
		borderRadius: 8,
		avatarX,
		avatarY,
		qrX: cardX + cardWidth - innerPadding - avatarSize,
		qrY: avatarY,
		textX: avatarX + avatarSize + 10,
		nameY: avatarY + avatarSize / 2 - 2,
		codeY: avatarY + avatarSize - 8
	};
};

const buildRoundRectPath = (ctx, x, y, width, height, radius) => {
	const r = Math.min(radius, width / 2, height / 2);
	ctx.beginPath();
	ctx.moveTo(x + r, y);
	ctx.lineTo(x + width - r, y);
	ctx.arc(x + width - r, y + r, r, -Math.PI / 2, 0);
	ctx.lineTo(x + width, y + height - r);
	ctx.arc(x + width - r, y + height - r, r, 0, Math.PI / 2);
	ctx.lineTo(x + r, y + height);
	ctx.arc(x + r, y + height - r, r, Math.PI / 2, Math.PI);
	ctx.lineTo(x, y + r);
	ctx.arc(x + r, y + r, r, Math.PI, Math.PI * 1.5);
	ctx.closePath();
};

const drawUserCardBackgroundH5 = (ctx, layout) => {
	buildRoundRectPath(ctx, layout.cardX, layout.cardY, layout.cardWidth, layout.cardHeight, layout.borderRadius);
	ctx.fillStyle = USER_CARD_BG;
	ctx.fill();
	ctx.strokeStyle = USER_CARD_BORDER;
	ctx.lineWidth = 1;
	ctx.stroke();
};

const drawUserCardBackgroundNative = (ctx, layout) => {
	buildRoundRectPath(ctx, layout.cardX, layout.cardY, layout.cardWidth, layout.cardHeight, layout.borderRadius);
	ctx.setFillStyle(USER_CARD_BG);
	ctx.fill();
	ctx.setStrokeStyle(USER_CARD_BORDER);
	ctx.setLineWidth(1);
	ctx.stroke();
};

const sleep = ms => new Promise(resolve => setTimeout(resolve, ms));

const resolveImageSrc = src => resolveCanvasImageUrl(src) || src || '';

const pickQrImagePath = value => {
	if (typeof value === 'string') {
		return value.trim();
	}
	return String(value?.tempFilePath || '').trim();
};

const isDirectCanvasSrc = src => /^(data:|blob:|\/static\/)/i.test(String(src || ''));

const normalizeImageSrc = src => {
	const raw = String(src || '').trim();
	if (!raw) {
		return '';
	}
	if (isDirectCanvasSrc(raw) || /\/file\/proxy\?url=/i.test(raw)) {
		return raw;
	}
	return resolveImageSrc(raw);
};

const loadImageFromUrl = (url, useCrossOrigin = true) => new Promise((resolve, reject) => {
	const image = new Image();
	if (useCrossOrigin && !/^data:|^blob:/i.test(url)) {
		image.crossOrigin = 'anonymous';
	}
	image.onload = () => resolve(image);
	image.onerror = () => reject(new Error('图片加载失败'));
	image.src = url;
});

const loadImageViaFetch = async url => {
	const response = await fetch(url);
	if (!response.ok) {
		throw new Error('图片加载失败');
	}
	const blob = await response.blob();
	const objectUrl = URL.createObjectURL(blob);
	try {
		return await loadImageFromUrl(objectUrl, false);
	} finally {
		URL.revokeObjectURL(objectUrl);
	}
};

const loadImageNode = async src => {
	const url = normalizeImageSrc(src);
	if (!url) {
		throw new Error('图片地址无效');
	}
	if (/^data:/i.test(url)) {
		return loadImageFromUrl(url, false);
	}
	try {
		return await loadImageFromUrl(url, true);
	} catch (error) {
		try {
			return await loadImageViaFetch(url);
		} catch (fetchError) {
			try {
				return await loadImageFromUrl(url, false);
			} catch (retryError) {
				throw error;
			}
		}
	}
};

const loadImageNodeSafe = async (src, fallbackSrc = '/static/logo.png') => {
	try {
		return await loadImageNode(src);
	} catch (error) {
		if (!fallbackSrc || normalizeImageSrc(src) === normalizeImageSrc(fallbackSrc)) {
			throw error;
		}
		return loadImageNode(fallbackSrc);
	}
};

const getImageInfo = src => new Promise((resolve, reject) => {
	uni.getImageInfo({
		src: resolveImageSrc(src) || src,
		success: resolve,
		fail: reject
	});
});

const isBase64Image = src => /^data:image\//i.test(String(src || '').trim());

const isLocalImagePath = src => {
	const value = String(src || '').trim();
	if (!value) {
		return false;
	}
	return /^(wxfile:|\/|^file:|^blob:)/i.test(value)
		|| value.startsWith('http://tmp/')
		|| value.startsWith('https://tmp/');
};

const isProxiedCanvasImageUrl = (url = '') => /\/file\/proxy\?url=/i.test(String(url));

const buildProxyImageUrl = url => {
	const value = String(url || '').trim();
	if (!value || isProxiedCanvasImageUrl(value)) {
		return value;
	}
	return `${config.APIHOST}/file/proxy?url=${encodeURIComponent(value)}`;
};

const resolveNativeImagePath = async src => {
	const raw = String(src || '').trim();
	if (!raw) {
		throw new Error('图片地址无效');
	}
	if (isBase64Image(raw)) {
		return base64ToPath(raw);
	}
	if (isLocalImagePath(raw)) {
		return raw;
	}
	const resolved = normalizeImageSrc(raw);
	if (!resolved) {
		throw new Error('图片地址无效');
	}
	if (isBase64Image(resolved)) {
		return base64ToPath(resolved);
	}
	if (isLocalImagePath(resolved)) {
		return resolved;
	}
	if (/^https?:\/\//i.test(resolved)) {
		const candidates = [resolved, buildProxyImageUrl(resolved)].filter((item, index, list) => item && list.indexOf(item) === index);
		let lastError = null;
		for (const candidate of candidates) {
			const result = await downloadFile(candidate);
			if (result?.ok && result.tempFilePath) {
				return result.tempFilePath;
			}
			lastError = new Error(result?.msg || '图片下载失败');
		}
		throw lastError || new Error('图片下载失败');
	}
	return resolved;
};

const resolveNativeImagePathSafe = async (src, fallbackSrc = '/static/logo.png') => {
	try {
		return await resolveNativeImagePath(src);
	} catch (error) {
		if (!fallbackSrc || normalizeImageSrc(src) === normalizeImageSrc(fallbackSrc)) {
			throw error;
		}
		return resolveNativeImagePath(fallbackSrc);
	}
};

export const exportQrFromComponent = qrCodeRef => new Promise((resolve, reject) => {
	const comp = qrCodeRef?.value;
	if (!comp?.toTempFilePath) {
		reject(new Error('二维码组件未就绪'));
		return;
	}
	comp.toTempFilePath({
		success: res => {
			const path = pickQrImagePath(res?.tempFilePath);
			if (!path) {
				reject(new Error('二维码导出失败'));
				return;
			}
			resolve(path);
		},
		fail: err => reject(err || new Error('二维码导出失败'))
	});
});

export const ensureInviteQrImage = async ({
	qrCodeRef,
	qrCodeUrl,
	qrImg,
	maxRetry = 5
}) => {
	if (qrImg?.value) {
		return qrImg.value;
	}
	if (!qrCodeUrl?.value) {
		throw new Error('邀请链接未生成');
	}
	let lastError = null;
	for (let attempt = 0; attempt < maxRetry; attempt += 1) {
		try {
			await sleep(attempt === 0 ? 350 : 220);
			const path = await exportQrFromComponent(qrCodeRef);
			if (qrImg) {
				qrImg.value = path;
			}
			return path;
		} catch (error) {
			lastError = error;
		}
	}
	throw lastError || new Error('二维码生成失败');
};

const drawPosterH5 = async ({
	width,
	height,
	posterUrl,
	avatarUrl,
	userName,
	invitationCode,
	qrSrc
}) => {
	const canvas = document.createElement('canvas');
	canvas.width = width;
	canvas.height = height;
	const ctx = canvas.getContext('2d');
	if (!ctx) {
		throw new Error('Canvas 不可用');
	}

	ctx.fillStyle = '#242424';
	ctx.fillRect(0, 0, width, height);

	const poster = await loadImageNode(posterUrl);
	ctx.drawImage(poster, 0, 0, width, height);

	const avatarSize = 60;
	const layout = getUserCardLayout(width, height, avatarSize);
	drawUserCardBackgroundH5(ctx, layout);

	const avatar = await loadImageNodeSafe(avatarUrl || '/static/logo.png');
	ctx.save();
	ctx.beginPath();
	const avatarCenterX = layout.avatarX + avatarSize / 2;
	const avatarCenterY = layout.avatarY + avatarSize / 2;
	ctx.arc(avatarCenterX, avatarCenterY, avatarSize / 2, 0, Math.PI * 2);
	ctx.clip();
	ctx.drawImage(avatar, layout.avatarX, layout.avatarY, avatarSize, avatarSize);
	ctx.restore();

	ctx.font = 'bold 18px sans-serif';
	ctx.fillStyle = USER_CARD_NAME_COLOR;
	ctx.fillText(userName || '潮玩体验官', layout.textX, layout.nameY);
	ctx.font = '14px sans-serif';
	ctx.fillStyle = USER_CARD_CODE_COLOR;
	ctx.fillText(`邀请码:${invitationCode || '--'}`, layout.textX, layout.codeY);

	if (qrSrc) {
		const qrImage = await loadImageNode(qrSrc);
		ctx.drawImage(
			qrImage,
			layout.qrX,
			layout.qrY,
			avatarSize,
			avatarSize
		);
	}

	try {
		return canvas.toDataURL('image/png');
	} catch (error) {
		throw new Error('海报导出失败，请刷新后重试');
	}
};

const drawPosterNative = async ({
	width,
	height,
	posterUrl,
	avatarUrl,
	userName,
	invitationCode,
	qrSrc,
	canvasId = 'myShareImg',
	componentInstance
}) => {
	const posterPath = await resolveNativeImagePath(posterUrl);
	const posterInfo = await getImageInfo(posterPath);
	const ctx = uni.createCanvasContext(canvasId, componentInstance);
	ctx.setFillStyle('#242424');
	ctx.fillRect(0, 0, width, height);
	ctx.drawImage(posterInfo.path, 0, 0, width, height);

	const avatarSize = 60;
	const layout = getUserCardLayout(width, height, avatarSize);
	drawUserCardBackgroundNative(ctx, layout);

	let avatarPath;
	try {
		avatarPath = await resolveNativeImagePathSafe(avatarUrl || '/static/logo.png');
	} catch (error) {
		avatarPath = await resolveNativeImagePath('/static/logo.png');
	}
	const avatarInfo = await getImageInfo(avatarPath);
	ctx.save();
	ctx.beginPath();
	const avatarCenterX = layout.avatarX + avatarSize / 2;
	const avatarCenterY = layout.avatarY + avatarSize / 2;
	ctx.arc(avatarCenterX, avatarCenterY, avatarSize / 2, 0, 2 * Math.PI);
	ctx.clip();
	ctx.drawImage(avatarInfo.path, layout.avatarX, layout.avatarY, avatarSize, avatarSize);
	ctx.restore();

	ctx.setFontSize(18);
	ctx.setFillStyle(USER_CARD_NAME_COLOR);
	ctx.fillText(userName || '潮玩体验官', layout.textX, layout.nameY);
	ctx.setFontSize(14);
	ctx.setFillStyle(USER_CARD_CODE_COLOR);
	ctx.fillText(`邀请码:${invitationCode || '--'}`, layout.textX, layout.codeY);

	if (qrSrc) {
		const qrPath = await resolveNativeImagePath(qrSrc);
		const qrInfo = await getImageInfo(qrPath);
		ctx.drawImage(
			qrInfo.path,
			layout.qrX,
			layout.qrY,
			avatarSize,
			avatarSize
		);
	}

	await new Promise(resolve => {
		ctx.draw(false, () => setTimeout(resolve, 220));
	});

	return new Promise((resolve, reject) => {
		const options = {
			canvasId,
			width,
			height,
			destWidth: width,
			destHeight: height,
			quality: 1,
			success: res => resolve(res.tempFilePath),
			fail: reject
		};
		if (componentInstance) {
			uni.canvasToTempFilePath(options, componentInstance);
			return;
		}
		uni.canvasToTempFilePath(options);
	});
};

export const buildInvitePoster = async options => {
	const payload = {
		width: options.width,
		height: options.height,
		posterUrl: options.posterUrl,
		avatarUrl: options.avatarUrl,
		userName: options.userName,
		invitationCode: options.invitationCode,
		qrSrc: options.qrSrc,
		canvasId: options.canvasId || 'myShareImg',
		componentInstance: options.componentInstance
	};
	// #ifdef H5
	return drawPosterH5(payload);
	// #endif
	// #ifndef H5
	return drawPosterNative(payload);
	// #endif
};

export const resolvePosterBackground = posterUrl => resolveImageSrc(posterUrl);
