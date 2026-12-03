import {
	getH5SiteOrigin
} from './config.js';
import {
	fetchConfigInfo,
	resolveMediaUrl
} from './mallApi.js';

export const INVITE_CONFIG_KEYS = {
	subtitle: 'sys_invite_subtitle',
	title: 'sys_invite_title',
	intro: 'sys_invite_intro',
	inviteeReward: 'sys_invite_invitee_reward',
	shareText: 'sys_invite_text',
	poster: 'sys_invite_poster',
	banner: 'sys_invite_banner',
	shareDomain: 'sys_invite_share_domain',
	registerReward: 'invite_register_reward',
	firstOrderReward: 'invite_first_mall_order_reward',
	plusDrawReward: 'invite_plus_draw_reward'
};

export const INVITE_DEFAULTS = {
	subtitle: 'PLUS 推广官计划',
	title: '邀请好友，共享福利',
	intro: '分享邀请码给好友注册，双方均可获得 PLUS 币奖励。',
	inviteeReward: '新用户注册后可领取欢迎奖励',
	shareText: '邀请你一起体验手办商城，邀请码：',
	banner: '/static/image/index/codeback.jpg',
	poster: '/static/image/index/codeback.jpg'
};

const pickText = (value, fallback = '') => {
	const text = String(value || '').trim();
	return text || fallback;
};

export const loadInviteConfig = async () => {
	const entries = await Promise.all(
		Object.entries(INVITE_CONFIG_KEYS).map(async ([field, key]) => {
			try {
				const value = await fetchConfigInfo(key);
				return [field, value];
			} catch (error) {
				return [field, ''];
			}
		})
	);
	const raw = Object.fromEntries(entries);
	const posterRaw = pickText(raw.poster, '');
	const bannerRaw = pickText(raw.banner, '');
	const resolvedPoster = resolveMediaUrl(posterRaw);
	const resolvedBanner = resolveMediaUrl(bannerRaw);
	return {
		subtitle: pickText(raw.subtitle, INVITE_DEFAULTS.subtitle),
		title: pickText(raw.title, INVITE_DEFAULTS.title),
		intro: pickText(raw.intro, INVITE_DEFAULTS.intro),
		inviteeReward: pickText(raw.inviteeReward, INVITE_DEFAULTS.inviteeReward),
		shareText: pickText(raw.shareText, INVITE_DEFAULTS.shareText),
		banner: resolvedBanner || resolvedPoster || INVITE_DEFAULTS.banner,
		poster: resolvedPoster || resolvedBanner || INVITE_DEFAULTS.poster,
		shareDomain: pickText(raw.shareDomain, getH5SiteOrigin()),
		registerReward: pickText(raw.registerReward, '100'),
		firstOrderReward: pickText(raw.firstOrderReward, '50'),
		plusDrawReward: pickText(raw.plusDrawReward, '30')
	};
};

export const buildInviteRewardRules = (activity = {}) => [
	`注册奖励：双方各得 ${activity.registerReward || '100'} PLUS币`,
	`首单奖励：邀请人得 ${activity.firstOrderReward || '50'} PLUS币`
];

const LEGACY_SHARE_DOMAINS = ['peizhen.xianmaxiong.com'];

const isLegacyShareDomain = (value = '') => {
	const text = String(value || '').trim();
	if (!text) {
		return true;
	}
	return LEGACY_SHARE_DOMAINS.some(domain => text.includes(domain));
};

export const fetchInviteH5Domain = async (presetDomain = '') => {
	const normalizedPreset = pickText(presetDomain, '');
	if (normalizedPreset && !isLegacyShareDomain(normalizedPreset)) {
		return normalizedPreset;
	}
	try {
		const inviteShareDomain = await fetchConfigInfo(INVITE_CONFIG_KEYS.shareDomain);
		if (inviteShareDomain && !isLegacyShareDomain(inviteShareDomain)) {
			return inviteShareDomain;
		}
	} catch (error) {
		// ignore
	}
	try {
		const appDownload = await fetchConfigInfo('sys_app_download');
		if (appDownload && !isLegacyShareDomain(appDownload)) {
			return appDownload;
		}
	} catch (error) {
		// ignore
	}
	return getH5SiteOrigin();
};
