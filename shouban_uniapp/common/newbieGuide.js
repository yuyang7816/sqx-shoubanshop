import {
	fetchNewbieGuideConfig
} from './mallApi.js';

export const formatGuideHtml = html => String(html || '')
	.replace(/<img/gi, '<img style="width:100%;height:auto;"');

export const loadNewbieGuideConfig = async () => {
	const data = await fetchNewbieGuideConfig();
	return {
		content: formatGuideHtml(data.content || '')
	};
};
