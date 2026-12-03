const IMAGE_URL_PATTERN = /https?:\/\/[^\s<>"']+\.(?:jpg|jpeg|png|gif|webp|bmp|svg)(?:\?[^\s<>"']*)?/gi;

/** 将富文本转为纯文字，并移除图片标签与图片链接 */
export const toPlainText = (value = '') => {
	let text = String(value || '');
	text = text.replace(/<img[\s\S]*?>/gi, '');
	text = text.replace(/!\[[^\]]*\]\([^)]+\)/g, '');
	text = text.replace(IMAGE_URL_PATTERN, '');
	text = text.replace(/<br\s*\/?>/gi, '\n');
	text = text.replace(/<\/p>/gi, '\n');
	text = text.replace(/<[^>]+>/g, '');
	text = text
		.replace(/&nbsp;/g, ' ')
		.replace(/&amp;/g, '&')
		.replace(/&lt;/g, '<')
		.replace(/&gt;/g, '>')
		.replace(/&quot;/g, '"')
		.replace(/&#39;/g, "'");
	return text.replace(/\n{3,}/g, '\n\n').trim();
};

/** 检测是否包含图片内容 */
export const containsImageContent = (value = '') => {
	const text = String(value || '');
	return /<img[\s>]/i.test(text)
		|| /!\[[^\]]*\]\([^)]+\)/.test(text)
		|| IMAGE_URL_PATTERN.test(text);
};
