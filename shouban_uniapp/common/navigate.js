const TAB_PAGES = [
	'/pages/index/index',
	'/pages/index/plus',
	'/pages/index/welfare',
	'/pages/Mall/index',
	'/pages/my/index'
];

export const isTabPage = url => {
	const path = (url || '').split('?')[0];
	return TAB_PAGES.includes(path);
};

export const smartNavigate = url => {
	if (!url) {
		return;
	}
	if (isTabPage(url)) {
		uni.switchTab({
			url: url.split('?')[0]
		});
		return;
	}
	uni.navigateTo({
		url
	});
};
