import {
	reactive,
	ref
} from 'vue';

const createDefaultState = () => ({
	visible: false,
	mode: 'dialog',
	title: '',
	subtitle: '',
	content: '',
	confirmText: '确定',
	cancelText: '取消',
	showCancel: true,
	editable: false,
	placeholderText: '',
	inputValue: '',
	qrcode: '',
	tips: [],
	tipText: '长按图片保存二维码',
	contentAlign: 'center',
	closeOnClickOverlay: false,
	onSuccess: null,
	onFail: null,
	onComplete: null
});

export const modalState = reactive(createDefaultState());

let modalHostCount = 0;
let nextModalHostId = 0;
const mountedModalHostIds = new Set();

export const registerAppModalHost = () => {
	modalHostCount += 1;
	const hostId = ++nextModalHostId;
	mountedModalHostIds.add(hostId);
	return hostId;
};

export const unregisterAppModalHost = hostId => {
	modalHostCount = Math.max(0, modalHostCount - 1);
	if (hostId) {
		mountedModalHostIds.delete(hostId);
	}
	if (!hasAppModalHost() && modalState.visible) {
		Object.assign(modalState, createDefaultState());
	}
};

export const hasAppModalHost = () => modalHostCount > 0;

export const shouldRenderAppModal = hostId => {
	if (!hostId || mountedModalHostIds.size === 0) {
		return false;
	}
	return hostId === Math.max(...mountedModalHostIds);
};

const finishModal = result => {
	const success = modalState.onSuccess;
	const complete = modalState.onComplete;
	Object.assign(modalState, createDefaultState());
	success?.(result);
	complete?.(result);
};

export const closeAppModal = (confirm, dismissed = false) => {
	if (!modalState.visible) {
		return;
	}
	const result = {
		confirm: !!confirm,
		cancel: !confirm && !dismissed,
		dismissed: !!dismissed
	};
	if (modalState.editable) {
		result.content = String(modalState.inputValue || '');
	}
	finishModal(result);
};

export const showNativeModal = (options = {}) => {
	const native = uni.__nativeShowModal;
	if (typeof native !== 'function') {
		return Promise.reject(new Error('系统弹窗不可用'));
	}
	return new Promise((resolve, reject) => {
		native({
			title: options.title || '提示',
			content: options.content || '',
			confirmText: options.confirmText || '确定',
			cancelText: options.cancelText || '取消',
			showCancel: options.showCancel !== false,
			success: res => {
				options.success?.(res);
				options.complete?.(res);
				resolve(res);
			},
			fail: err => {
				options.fail?.(err);
				options.complete?.(err);
				reject(err);
			}
		});
	});
};

const openThemedModal = (options = {}) => new Promise((resolve, reject) => {
	const tips = Array.isArray(options.tips)
		? options.tips.filter(Boolean)
		: [];
	Object.assign(modalState, createDefaultState(), {
		visible: true,
		mode: options.mode || 'dialog',
		title: options.title || '',
		subtitle: options.subtitle || '',
		content: options.content || '',
		confirmText: options.confirmText || '确定',
		cancelText: options.cancelText || '取消',
		showCancel: options.showCancel !== false,
		editable: !!options.editable,
		placeholderText: options.placeholderText || '',
		inputValue: options.editable ? '' : (options.content || ''),
		qrcode: options.qrcode || '',
		tips,
		tipText: options.tipText || '长按图片保存二维码',
		contentAlign: options.contentAlign === 'left' ? 'left' : 'center',
		closeOnClickOverlay: !!options.closeOnClickOverlay,
		onSuccess: result => {
			options.success?.(result);
			options.complete?.(result);
			resolve(result);
		},
		onFail: error => {
			options.fail?.(error);
			options.complete?.(error);
			reject(error);
		},
		onComplete: options.complete || null
	});
});

export const showAppModal = async (options = {}) => {
	if (options.preferNative === true || !hasAppModalHost()) {
		return showNativeModal(options);
	}

	if (options.mode === 'group') {
		console.warn('[appModal] AppModalHost 未挂载，无法展示进群弹窗');
		return Promise.reject(new Error('进群弹窗组件未就绪'));
	}

	return openThemedModal(options);
};

let installed = false;

export const installAppModal = () => {
	if (installed) {
		return;
	}
	installed = true;
	uni.__nativeShowModal = uni.showModal.bind(uni);
	uni.showModal = options => showAppModal(options || {});
};
