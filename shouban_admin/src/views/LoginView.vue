<script setup>
import {
	nextTick,
	onBeforeUnmount,
	onMounted,
	reactive,
	ref
} from 'vue'
import {
	useRoute,
	useRouter
} from 'vue-router'
import {
	ElMessage
} from 'element-plus'
import {
	useAuthStore
} from '@/stores/auth'
import {
	BRAND_ADMIN_TITLE,
	BRAND_LOGO_TEXT
} from '@/constants/brand'
import {
	validateForm
} from '@/utils/form'
import {
	getCaptchaUrl,
	getUUID
} from '@/utils/tool'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)
const captchaUrl = ref('')
const DEFAULT_VIEWPORT = 'width=1600, minimum-scale=0.1, maximum-scale=10, user-scalable=yes, viewport-fit=cover'
const LOGIN_VIEWPORT = 'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover'
const form = reactive({
	username: 'admin',
	password: '123456',
	captcha: '',
	uuid: ''
})
const rules = {
	username: [{
		required: true,
		message: '请输入账号',
		trigger: 'blur'
	}],
	password: [{
		required: true,
		message: '请输入密码',
		trigger: 'blur'
	}],
	captcha: [{
		required: true,
		message: '请输入验证码',
		trigger: 'blur'
	}],
}

function getRedirectTarget() {
	const redirect = Array.isArray(route.query.redirect) ? route.query.redirect[0] : route.query.redirect
	if (!redirect || typeof redirect !== 'string' || redirect.startsWith('/login')) {
		return '/dashboard'
	}
	return redirect
}

function refreshCaptcha() {
	form.uuid = getUUID()
	captchaUrl.value = getCaptchaUrl(form.uuid)
}

function setViewport(content) {
	if (typeof document === 'undefined') return
	const viewport = document.querySelector('meta[name="viewport"]')
	viewport?.setAttribute('content', content)
}

async function blurActiveField() {
	if (typeof document === 'undefined') return
	const activeElement = document.activeElement
	if (activeElement instanceof HTMLElement) {
		activeElement.blur()
	}
	await nextTick()
}

async function handleLogin() {
	if (loading.value) {
		return
	}
	const valid = await validateForm(formRef)
	if (!valid) {
		return
	}
	loading.value = true
	try {
		await authStore.login(form)
		await blurActiveField()
		ElMessage.success('登录成功')
		await router.push(getRedirectTarget())
	} catch (error) {
		ElMessage.error(error.msg || error.message || '登录失败')
		refreshCaptcha()
		form.captcha = ''
	} finally {
		loading.value = false
	}
}

onMounted(() => {
	setViewport(LOGIN_VIEWPORT)
	refreshCaptcha()
})

onBeforeUnmount(() => {
	setViewport(DEFAULT_VIEWPORT)
})
</script>

<template>
	<div class="login-shell">
		<div class="login-glow login-glow--a"></div>
		<div class="login-glow login-glow--b"></div>
		<div class="login-glow login-glow--c"></div>
		<div class="login-glow login-glow--d"></div>
		<div class="login-grid">
			<section class="login-brand">
				<div class="login-brand__top">
					<div class="login-brand__logo">{{ BRAND_LOGO_TEXT }}</div>
					<h1>{{ BRAND_ADMIN_TITLE }}</h1>
					<p class="login-brand__slogan">沉浸式手办赏品运营管理平台</p>
				</div>

				<div class="login-brand__features">
					<div class="feature-card">
						<div class="feature-card__icon">🎯</div>
						<div class="feature-card__text">
							<strong>商品 / 抽赏 / 订单</strong>
							<span>一站式管理商城与抽奖业务</span>
						</div>
					</div>
					<div class="feature-card">
						<div class="feature-card__icon">📊</div>
						<div class="feature-card__text">
							<strong>数据 / 会员 / 营销</strong>
							<span>实时数据驱动精细化运营</span>
						</div>
					</div>
					<div class="feature-card">
						<div class="feature-card__icon">🛡️</div>
						<div class="feature-card__text">
							<strong>权限 / 审计 / 安全</strong>
							<span>RBAC 权限体系与操作日志</span>
						</div>
					</div>
				</div>

				<div class="login-brand__footer">
					<span class="version-tag">V2.0</span>
					<span class="divider">|</span>
					<span>温馨提示：请妥善保管管理员账号</span>
				</div>
			</section>

			<el-card shadow="never" class="login-card">
				<template #header>
					<div class="login-card__header">
						<strong>账号登录</strong>
						<span>欢迎回到管理后台</span>
					</div>
				</template>
				<el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
					<el-form-item label="账号" prop="username">
						<el-input v-model="form.username" placeholder="请输入管理员账号" clearable />
					</el-form-item>
					<el-form-item label="密码" prop="password">
						<el-input v-model="form.password" type="password" show-password placeholder="请输入登录密码" />
					</el-form-item>
					<el-form-item label="验证码" prop="captcha">
						<div class="login-captcha">
							<el-input v-model="form.captcha" placeholder="请输入验证码" clearable
								@keyup.enter="handleLogin" />
							<img :src="captchaUrl" alt="验证码" class="login-captcha__image" @click="refreshCaptcha" />
						</div>
					</el-form-item>
					<el-button native-type="button" type="primary" :loading="loading" class="login-card__submit"
						@click="handleLogin">进入系统</el-button>
				</el-form>
			</el-card>
		</div>
	</div>
</template>

<style scoped>
.login-shell {
	position: relative;
	min-height: 100vh;
	display: grid;
	place-items: center;
	padding: 24px;
	overflow: hidden;
	background:
		radial-gradient(circle at 20% 20%, rgba(120, 119, 198, 0.35), transparent 28%),
		radial-gradient(circle at 80% 80%, rgba(245, 180, 110, 0.28), transparent 30%),
		radial-gradient(circle at 60% 10%, rgba(236, 120, 160, 0.22), transparent 26%),
		radial-gradient(circle at 10% 70%, rgba(80, 160, 230, 0.18), transparent 24%),
		linear-gradient(135deg, #161829 0%, #1c2038 45%, #22254a 100%);
	color: #f2f4ff;
}

.login-glow {
	position: absolute;
	border-radius: 50%;
	filter: blur(70px);
	opacity: 0.55;
	pointer-events: none;
	animation: float 18s ease-in-out infinite;
}

.login-glow--a {
	width: 420px;
	height: 420px;
	top: -10%;
	left: -8%;
	background: rgba(120, 119, 198, 0.55);
	animation-delay: 0s;
}

.login-glow--b {
	width: 360px;
	height: 360px;
	bottom: 5%;
	right: -6%;
	background: rgba(245, 180, 110, 0.5);
	animation-delay: -6s;
}

.login-glow--c {
	width: 300px;
	height: 300px;
	top: 45%;
	left: 30%;
	background: rgba(236, 120, 160, 0.38);
	animation-delay: -12s;
}

.login-glow--d {
	width: 260px;
	height: 260px;
	bottom: -5%;
	left: 15%;
	background: rgba(80, 160, 230, 0.35);
	animation-delay: -9s;
}

@keyframes float {
	0%, 100% {
		transform: translate(0, 0) scale(1);
	}
	33% {
		transform: translate(30px, -40px) scale(1.06);
	}
	66% {
		transform: translate(-20px, 25px) scale(0.95);
	}
}

.login-grid {
	position: relative;
	z-index: 1;
	width: min(1160px, 100%);
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 48px;
}

.login-brand {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 42px;
	padding: 40px 32px;
}

.login-brand__top {
	display: flex;
	flex-direction: column;
	gap: 18px;
}

.login-brand__logo {
	display: grid;
	place-items: center;
	width: 92px;
	height: 92px;
	border-radius: 26px;
	background: linear-gradient(145deg, #F5D88A 0%, #C8A85A 100%);
	color: #fff;
	font-size: 44px;
	font-weight: 700;
	box-shadow: 0 18px 46px rgba(245, 216, 138, 0.28);
}

.login-brand h1 {
	margin: 0;
	font-size: clamp(2.2rem, 3.6vw, 3.6rem);
	line-height: 1.1;
	font-weight: 800;
	letter-spacing: -0.5px;
	background: linear-gradient(90deg, #FFF8EA 0%, #F5D88A 60%, #F3C77A 100%);
	-webkit-background-clip: text;
	background-clip: text;
	color: transparent;
}

.login-brand__slogan {
	margin: 0;
	font-size: 18px;
	color: rgba(242, 244, 255, 0.72);
}

.login-brand__features {
	display: flex;
	flex-direction: column;
	gap: 16px;
}

.feature-card {
	display: flex;
	align-items: center;
	gap: 16px;
	padding: 18px 20px;
	border-radius: 18px;
	background: rgba(255, 255, 255, 0.06);
	border: 1px solid rgba(255, 255, 255, 0.1);
	backdrop-filter: blur(12px);
	transition: transform 0.3s ease, background 0.3s ease, border-color 0.3s ease;
}

.feature-card:hover {
	transform: translateY(-3px);
	background: rgba(255, 255, 255, 0.1);
	border-color: rgba(245, 216, 138, 0.35);
}

.feature-card__icon {
	width: 44px;
	height: 44px;
	border-radius: 14px;
	display: grid;
	place-items: center;
	font-size: 22px;
	background: rgba(245, 216, 138, 0.14);
	flex-shrink: 0;
}

.feature-card__text {
	display: flex;
	flex-direction: column;
	gap: 4px;
}

.feature-card__text strong {
	font-size: 15px;
	color: #FFF8EA;
}

.feature-card__text span {
	font-size: 13px;
	color: rgba(242, 244, 255, 0.62);
}

.login-brand__footer {
	display: flex;
	align-items: center;
	gap: 12px;
	font-size: 13px;
	color: rgba(242, 244, 255, 0.52);
}

.version-tag {
	padding: 4px 10px;
	border-radius: 999px;
	background: rgba(245, 216, 138, 0.14);
	color: #F5D88A;
	font-weight: 600;
}

.divider {
	opacity: 0.4;
}

.login-card {
	width: min(440px, 100%);
	border-radius: 28px;
	border: 1px solid rgba(255, 255, 255, 0.18);
	background: rgba(36, 38, 62, 0.72);
	backdrop-filter: blur(24px);
	box-shadow: 0 32px 72px rgba(0, 0, 0, 0.32), inset 0 1px 0 rgba(255, 255, 255, 0.12);
}

.login-card :deep(.el-card__header) {
	border-bottom: 1px solid rgba(255, 255, 255, 0.08);
	padding: 28px 28px 18px;
}

.login-card :deep(.el-card__body) {
	padding: 24px 28px 32px;
}

.login-card__header {
	display: flex;
	flex-direction: column;
	gap: 6px;
}

.login-card__header strong {
	font-size: 22px;
	color: #FFF8EA;
}

.login-card__header span {
	font-size: 13px;
	color: rgba(242, 244, 255, 0.58);
}

.login-card :deep(.el-form-item__label) {
	color: rgba(242, 244, 255, 0.78);
	font-weight: 500;
}

.login-card :deep(.el-input__wrapper) {
	background: rgba(255, 255, 255, 0.07);
	box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.12) inset;
	border-radius: 12px;
}

.login-card :deep(.el-input__wrapper.is-focus) {
	background: rgba(255, 255, 255, 0.1);
	box-shadow: 0 0 0 1px rgba(245, 216, 138, 0.55) inset, 0 0 0 3px rgba(245, 216, 138, 0.08);
}

.login-card :deep(.el-input__inner) {
	color: #FFF8EA;
}

.login-card :deep(.el-input__inner::placeholder) {
	color: rgba(242, 244, 255, 0.42);
}

.login-card :deep(.el-input__suffix-inner) {
	color: rgba(242, 244, 255, 0.5);
}

.login-captcha {
	display: grid;
	grid-template-columns: minmax(0, 1fr) 124px;
	gap: 12px;
	width: 100%;
}

.login-captcha__image {
	width: 124px;
	height: 40px;
	border: 1px solid rgba(255, 255, 255, 0.15);
	border-radius: 10px;
	object-fit: cover;
	cursor: pointer;
	background: #fff;
	transition: transform 0.2s ease, border-color 0.2s ease;
}

.login-captcha__image:hover {
	transform: scale(1.03);
	border-color: rgba(245, 216, 138, 0.55);
}

.login-card__submit {
	width: 100%;
	height: 46px;
	margin-top: 10px;
	border-radius: 12px;
	font-size: 15px;
	font-weight: 600;
	letter-spacing: 1px;
	background: linear-gradient(135deg, #F5D88A 0%, #C8A85A 100%);
	border: none;
	color: #1A1A1A;
	box-shadow: 0 10px 28px rgba(245, 216, 138, 0.28);
	transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.login-card__submit:hover {
	transform: translateY(-2px);
	box-shadow: 0 14px 34px rgba(245, 216, 138, 0.36);
}

.login-card__submit:active {
	transform: translateY(0);
}

@media (max-width: 992px) {
	.login-grid {
		flex-direction: column;
		align-items: stretch;
		gap: 32px;
	}

	.login-brand {
		width: 100%;
		padding: 24px 16px;
		gap: 28px;
	}

	.login-brand__features {
		display: none;
	}

	.login-card {
		width: 100%;
		max-width: none;
	}

	.login-captcha {
		grid-template-columns: 1fr;
		align-items: start;
	}

	.login-captcha__image {
		width: 100%;
		height: 44px;
		display: block;
		object-fit: fill;
	}
}
</style>
