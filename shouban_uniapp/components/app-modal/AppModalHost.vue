<template>
	<!-- #ifdef H5 -->
	<teleport to="body">
		<AppThemeModal
			v-if="shouldRender"
			:show="modalState.visible"
			:mode="modalState.mode"
			:title="modalState.title"
			:subtitle="modalState.subtitle"
			:content="modalState.content"
			:confirmText="modalState.confirmText"
			:cancelText="modalState.cancelText"
			:showCancel="modalState.showCancel"
			:editable="modalState.editable"
			:placeholderText="modalState.placeholderText"
			:inputValue="modalState.inputValue"
			:qrcode="modalState.qrcode"
			:tips="modalState.tips"
			:tipText="modalState.tipText"
			:contentAlign="modalState.contentAlign"
			:closeOnClickOverlay="modalState.closeOnClickOverlay"
			@close="handleClose"
			@update:inputValue="value => { modalState.inputValue = value; }"
		/>
	</teleport>
	<!-- #endif -->
	<!-- #ifndef H5 -->
	<AppThemeModal
		v-if="shouldRender"
		:show="modalState.visible"
		:mode="modalState.mode"
		:title="modalState.title"
		:subtitle="modalState.subtitle"
		:content="modalState.content"
		:confirmText="modalState.confirmText"
		:cancelText="modalState.cancelText"
		:showCancel="modalState.showCancel"
		:editable="modalState.editable"
		:placeholderText="modalState.placeholderText"
		:inputValue="modalState.inputValue"
		:qrcode="modalState.qrcode"
		:tips="modalState.tips"
		:tipText="modalState.tipText"
		:contentAlign="modalState.contentAlign"
		:closeOnClickOverlay="modalState.closeOnClickOverlay"
		@close="handleClose"
		@update:inputValue="value => { modalState.inputValue = value; }"
	/>
	<!-- #endif -->
</template>

<script setup>
	import {
		computed,
		onUnmounted,
		ref
	} from 'vue';
	import AppThemeModal from './AppThemeModal.vue';
	import {
		modalState,
		closeAppModal,
		registerAppModalHost,
		unregisterAppModalHost,
		shouldRenderAppModal
	} from '@/common/appModal.js';

	const hostId = ref(0);
	hostId.value = registerAppModalHost();

	const shouldRender = computed(() => shouldRenderAppModal(hostId.value));

	onUnmounted(() => {
		unregisterAppModalHost(hostId.value);
	});

	const handleClose = payload => {
		if (payload && typeof payload === 'object') {
			closeAppModal(payload.confirm, payload.dismissed);
			return;
		}
		closeAppModal(!!payload);
	};
</script>
