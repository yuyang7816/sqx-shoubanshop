import {
	fetchUnreadMessageCount
} from '@/common/mallApi.js';
import {
	fetchCustomerChatSummary
} from '@/common/customerChatApi.js';
import {
	isLoggedIn
} from '@/common/platform.js';

/** TabBar「我的」页索引 */
export const MY_TAB_INDEX = 4;

const TAB_BAR_ROUTES = new Set([
	'pages/index/index',
	'pages/index/plus',
	'pages/index/welfare',
	'pages/Mall/index',
	'pages/my/index'
]);

const getCurrentRoute = () => {
	const pages = getCurrentPages();
	const current = pages[pages.length - 1];
	return current?.route || '';
};

const isTabBarPage = () => TAB_BAR_ROUTES.has(getCurrentRoute());

const safeTabBarAction = (action, options = {}) => new Promise(resolve => {
	if (!isTabBarPage()) {
		resolve(false);
		return;
	}
	uni[action]({
		...options,
		success: () => resolve(true),
		fail: () => resolve(false)
	});
});

const formatBadgeText = count => {
	if (count <= 0) {
		return '';
	}
	return count > 99 ? '99+' : String(count);
};

export const refreshMessageTabBadge = async () => {
	if (!isLoggedIn()) {
		await safeTabBarAction('removeTabBarBadge', {
			index: MY_TAB_INDEX
		});
		return 0;
	}

	try {
		const [systemCount, chatSummary] = await Promise.all([
			fetchUnreadMessageCount(),
			fetchCustomerChatSummary().catch(() => ({}))
		]);
		const count = Number(systemCount || 0) + Number(chatSummary?.unreadCount || 0);
		const text = formatBadgeText(count);
		if (text) {
			await safeTabBarAction('setTabBarBadge', {
				index: MY_TAB_INDEX,
				text
			});
		} else {
			await safeTabBarAction('removeTabBarBadge', {
				index: MY_TAB_INDEX
			});
		}
		return count;
	} catch (e) {
		return 0;
	}
};
