<script setup>
	import {
		onLaunch,
		onShow,
		onHide
	} from '@dcloudio/uni-app';
	import {
		handleOAuthReturn
	} from '@/common/auth.js';
	import {
		getRuntimePlatform
	} from '@/common/platform.js';
	import {
		captureInviterCode
	} from '@/common/invite.js';
	import {	
		loadCustomerServiceConfig
	} from '@/common/customerService.js';
	import {
		loadOaOAuthConfig
	} from '@/common/oaOAuthConfig.js';
	import {
		refreshMessageTabBadge
	} from '@/common/messageBadge.js';

	onLaunch(async options => {
		uni.setStorageSync('runtime_platform', getRuntimePlatform());
		captureInviterCode(options?.query || {});
		await Promise.all([
			loadCustomerServiceConfig(),
			loadOaOAuthConfig()
		]);
		// #ifdef H5
		handleOAuthReturn();
		// #endif
	});

	onShow(async options => {
		captureInviterCode(options?.query || {});
		await Promise.all([
			loadCustomerServiceConfig(),
			loadOaOAuthConfig()
		]);
		// #ifdef H5
		handleOAuthReturn();
		// #endif
		await refreshMessageTabBadge();
	});

	onHide(() => {});
</script>

<style lang="scss">
	@import "@/uni_modules/uview-plus/index.scss";
	@import "@/static/css/main.css";

	page {
		background-color: #1A1A1A;
		color: #FFF8EA;
	}

	/* #ifdef H5 */
	uni-page-head {
		display: none;
	}
	/* #endif */
</style>
