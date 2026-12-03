<template>
	<view class="almost-lottery" :style="{ width: canvasWidth + 24 + 'px', height: canvasHeight + 24 + 'px' }">
		<image class="almost-lottery__frame" src="/static/image/xzbg.png" mode="aspectFit"></image>
		<view class="almost-lottery-wrap" :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px' }">
			<!-- #ifdef MP-ALIPAY -->
			<canvas :class="className" :id="canvasId" :width="canvasWidth" :height="canvasHeight" :style="{
          width: canvasWidth + 'px',
          height: canvasHeight + 'px',
        }" />
			<!-- #endif -->
			<!-- #ifndef MP-ALIPAY -->
			<canvas :class="className" :canvas-id="canvasId" :width="canvasWidth" :height="canvasHeight" :style="{
          width: canvasWidth + 'px',
          height: canvasHeight + 'px'
        }" />
			<!-- #endif -->

			<image crossorigin="anonymous" class="canvas-img" :src="lotteryImg" :style="{
          width: canvasWidth + 'px',
          height: canvasHeight + 'px',
          transform: `rotate(${canvasAngle + targetAngle}deg)`,
          transitionDuration: `${transitionDuration}s`
        }" v-if="lotteryImg" />

			<!-- #ifdef MP -->
			<cover-view class="almost-lottery__action" :class="{ 'almost-lottery__action--disabled': disabled }" @tap="handleActionStart">
				<cover-image class="almost-lottery__action-bg" src="/static/image/xzjt.png"></cover-image>
				<cover-view v-if="displayActionText" class="almost-lottery__action-text">{{ displayActionText }}</cover-view>
			</cover-view>
			<!-- #endif -->
			<!-- #ifndef MP -->
			<view class="almost-lottery__action" :class="{ 'almost-lottery__action--disabled': disabled }" @click="handleActionStart">
				<image class="almost-lottery__action-bg" src="/static/image/xzjt.png" mode="aspectFit"></image>
				<text v-if="displayActionText" class="almost-lottery__action-text">{{ displayActionText }}</text>
			</view>
			<!-- #endif -->
			<text class="almost-lottery__measureText">{{ measureText }}</text>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		watch,
		onMounted,
		nextTick,
		onUnmounted,
		getCurrentInstance
	} from 'vue'
	import {
		pathToBase64
	} from '@/almost-utils/image-tools.js'
	import {
		getStore,
		setStore,
		clearStore,
		downloadFile
	} from '@/almost-utils/almost-utils.js'
	import {
		resolveCanvasImageUrl
	} from '@/common/mallApi.js'

	const isH5Env = typeof window !== 'undefined' && 'document' in window
	const instance = getCurrentInstance()
	const componentProxy = () => instance?.proxy

	// 定义组件属性
	const props = defineProps({
		canvasWidth: {
			type: Number,
			default: 240
		},
		canvasHeight: {
			type: Number,
			default: 240
		},
		prizeList: {
			type: Array,
			required: true,
			validator: (value) => value.length > 1
		},
		prizeIndex: {
			type: Number,
			required: true
		},
		colors: {
			type: Array,
			default: () => ['#FAE3AB', '#FAE3AB']
		},
		duration: {
			type: Number,
			default: 8
		},
		ringCount: {
			type: Number,
			default: 8
		},
		pointerPosition: {
			type: String,
			default: 'edge',
			validator: (value) => value === 'edge' || value === 'middle'
		},
		fontColor: {
			type: String,
			default: '#511811'
		},
		fontSize: {
			type: Number,
			default: 14
		},
		lineHeight: {
			type: Number,
			default: 16
		},
		strKey: {
			type: String,
			default: 'name'
		},
		strMaxLen: {
			type: Number,
			default: 10
		},
		strLineLen: {
			type: Number,
			default: 10
		},
		imageWidth: {
			type: Number,
			default: 30
		},
		imageHeight: {
			type: Number,
			default: 30
		},
		successMsg: {
			type: String,
			default: '奖品准备就绪，快来参与抽奖吧'
		},
		failMsg: {
			type: String,
			default: '奖品仍在准备中，请稍后再来...'
		},
		canvasCached: {
			type: Boolean,
			default: false
		},
		disabled: {
			type: Boolean,
			default: false
		},
		actionText: {
			type: String,
			default: ''
		}
	})

	// 定义事件
	const emit = defineEmits(['draw-start', 'draw-end', 'reset-index', 'finish', 'action-blocked'])

	// 响应式数据
	const className = ref('almost-lottery__canvas')
	const canvasId = ref('almostLotteryCanvas')
	const lotteryImg = ref('')
	const targetAngle = ref(0)
	const transitionDuration = ref(0)
	const isRotate = ref(false)
	const stayIndex = ref(0)
	const targetIndex = ref(0)
	const isCacheImg = ref(false)
	const oldLotteryImg = ref('')
	const measureText = ref('')
	// 响应式数据
	const canvasElement = ref(null)
	// 计算属性
	const canvasAngle = computed(() => {
		const prizeCount = props.prizeList.length
		const prizeClip = 360 / prizeCount
		const diffNum = 90 / prizeClip

		if (props.pointerPosition === 'edge') {
			return -(prizeClip * diffNum)
		} else {
			return -(prizeClip * diffNum + prizeClip / 2)
		}
	})

	const outsideRadius = computed(() => props.canvasWidth / 2)
	const insideRadius = computed(() => 20)
	const textRadius = computed(() => props.fontSize / 2)
	const textDistance = computed(() => {
		const textZeroY = Math.round(outsideRadius.value - (insideRadius.value / 2))
		return textZeroY - textRadius.value
	})

	const pixelRatio = computed(() => uni.getSystemInfoSync().pixelRatio)
	const displayActionText = computed(() => props.actionText || '')

	// 监听奖品索引变化
	watch(() => props.prizeIndex, (newVal, oldVal) => {
		if (newVal > -1) {
			targetIndex.value = newVal
			onRotateStart()
		} else {
			isRotate.value = false
		}
	})

	watch(() => props.prizeList, (list) => {
		if (!list?.length || list.length < 2) {
			lotteryImg.value = ''
			return
		}
		nextTick(() => {
			if (props.canvasCached) {
				checkCacheImg()
			} else {
				initCanvasDraw()
			}
		})
	}, {
		deep: true
	})

	const resolveDrawImageSrc = async rawUrl => {
		let imageSrc = resolveCanvasImageUrl(rawUrl)
		if (!imageSrc) {
			throw new Error('empty image url')
		}
		const isRemote = /^(https?:\/\/)/i.test(imageSrc)
		if (isRemote) {
			if (isH5Env) {
				return await pathToBase64(imageSrc)
			}
			const res = await downloadFile(imageSrc)
			if (!res.ok || !res.tempFilePath) {
				throw new Error(res.msg || 'image download failed')
			}
			return res.tempFilePath
		}
		if (isH5Env) {
			return await pathToBase64(imageSrc)
		}
		return imageSrc
	}

	// 开始旋转
	const onRotateStart = () => {
		const prizeCount = props.prizeList.length
		const baseAngle = 360 / prizeCount
		let angles = 0

		if (targetAngle.value === 0) {
			// 第一次旋转
			angles = (270 - (targetIndex.value - stayIndex.value) * baseAngle - baseAngle / 2) - canvasAngle.value
		} else {
			// 后续旋转
			angles = -(targetIndex.value - stayIndex.value) * baseAngle
		}

		// 更新当前停留位置
		stayIndex.value = targetIndex.value
		// 增加旋转圈数
		targetAngle.value += angles + 360 * props.ringCount

		// 计算转盘结束时间
		const endTime = transitionDuration.value * 1000 + 100
		const endTimer = setTimeout(() => {
			clearTimeout(endTimer)
			isRotate.value = false
			emit('draw-end')
		}, endTime)

		const resetPrizeTimer = setTimeout(() => {
			clearTimeout(resetPrizeTimer)
			emit('reset-index')
		}, endTime + 50)
	}

	// 点击开始抽奖按钮
	const handleActionStart = () => {
		if (isRotate.value) return
		if (props.disabled) {
			emit('action-blocked')
			return
		}
		isRotate.value = true
		emit('draw-start')
	}

	// 渲染转盘
	const onCreateCanvas = async () => {
		const ctx = uni.createCanvasContext(canvasId.value, componentProxy())
		const canvasW = props.canvasWidth
		const canvasH = props.canvasHeight
		const prizeCount = props.prizeList.length
		const baseAngle = Math.PI * 2 / prizeCount

		// 设置画布样式
		ctx.setStrokeStyle('#511811')

		// 设置字体
		// #ifndef MP
		const fontFamily =
			"-apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', STHeiti, 'Microsoft Yahei', Tahoma, Simsun, sans-serif"
		ctx.font = `${props.fontSize}px ${fontFamily}`
		// #endif
		// #ifdef MP
		ctx.setFontSize(props.fontSize)
		// #endif

		// 绘制每个奖品区块
		for (let i = 0; i < prizeCount; i++) {
			const prizeItem = props.prizeList[i]
			const angle = i * baseAngle

			ctx.save()
			ctx.beginPath()

			// 绘制圆弧
			ctx.arc(canvasW * 0.5, canvasH * 0.5, outsideRadius.value, angle, angle + baseAngle, false)
			ctx.arc(canvasW * 0.5, canvasH * 0.5, insideRadius.value, angle + baseAngle, angle, true)

			ctx.stroke()

			// 外层粗边框
			ctx.setStrokeStyle('#511811')
			ctx.setLineWidth(3)
			ctx.arc(canvasW * 0.5, canvasH * 0.5, outsideRadius.value, angle, angle + baseAngle, false)
			ctx.arc(canvasW * 0.5, canvasH * 0.5, insideRadius.value, angle + baseAngle, angle, true)
			ctx.stroke()


			// 内层细边框
			ctx.beginPath() // 重新开始路径
			ctx.setStrokeStyle('#511811')
			ctx.setLineWidth(3)
			ctx.arc(canvasW * 0.5, canvasH * 0.5, outsideRadius.value, angle, angle + baseAngle, false)
			ctx.arc(canvasW * 0.5, canvasH * 0.5, insideRadius.value, angle + baseAngle, angle, true)
			ctx.stroke()

			// 设置填充颜色
			if (props.colors.length === 2) {
				ctx.setFillStyle(props.colors[i % 2])
			} else {
				ctx.setFillStyle(props.colors[i])
			}
			ctx.fill()

			// 绘制奖品内容
			const translateX = canvasW * 0.5 + Math.cos(angle + baseAngle / 2) * textDistance.value
			const translateY = canvasH * 0.5 + Math.sin(angle + baseAngle / 2) * textDistance.value
			ctx.translate(translateX, translateY)

			// 绘制奖品名称
			ctx.setFillStyle(props.fontColor)
			let rewardName = strLimit(prizeItem[props.strKey])

			// 旋转文字
			ctx.rotate(angle + (baseAngle / 2) + (Math.PI / 2))

			// 处理文字换行
			const isLineBreak = rewardName.length > props.strLineLen
			const textOffsetX = props.fontSize === 12 ? 0 : textRadius.value

			if (isLineBreak) {
				rewardName = rewardName.substring(0, props.strLineLen) + ',' + rewardName.substring(props
					.strLineLen)
				const rewardNames = rewardName.split(',')

				for (let j = 0; j < rewardNames.length; j++) {
					if (ctx.measureText && ctx.measureText(rewardNames[j]).width) {
						const tempStrSize = ctx.measureText(rewardNames[j])
						ctx.fillText(rewardNames[j], -(tempStrSize.width / 2 + textOffsetX), j * props.lineHeight)
					} else {
						measureText.value = rewardNames[j]
						await nextTick()
						const textWidth = await getTextWidth()
						ctx.fillText(rewardNames[j], -(textWidth / 2 + textOffsetX), j * props.lineHeight)
					}
				}
			} else {
				if (ctx.measureText && ctx.measureText(rewardName).width) {
					const tempStrSize = ctx.measureText(rewardName)
					ctx.fillText(rewardName, -(tempStrSize.width / 2 + textOffsetX) + 8, 8)
				} else {
					measureText.value = rewardName
					await nextTick()
					const textWidth = await getTextWidth()
					ctx.fillText(rewardName, -(textWidth / 2 + textOffsetX), 0)
				}
			}

			// 绘制奖品图片
			if (prizeItem.prizeImage) {
				try {
					const imageSrc = await resolveDrawImageSrc(prizeItem.prizeImage)
					ctx.drawImage(imageSrc, -(props.imageWidth / 2), canvasW / 10, props.imageWidth, props.imageHeight)
				} catch (error) {
					console.warn('转盘奖品图片加载失败，跳过绘制图片', error)
				}
			}

			ctx.restore()
		}

		// 保存绘图并导出图片
		ctx.draw(true, () => {
			const drawTimer = setTimeout(() => {
				clearTimeout(drawTimer)

				const exportOptions = {
					destWidth: props.canvasWidth * pixelRatio.value,
					destHeight: props.canvasHeight * pixelRatio.value,
					success: (res) => {
						handlePrizeImg({
							ok: true,
							data: res.tempFilePath || res.apFilePath,
							msg: '画布导出生成图片成功'
						})
					},
					fail: (err) => {
						handlePrizeImg({
							ok: false,
							data: err,
							msg: '画布导出生成图片失败'
						})
					}
				}

				// #ifdef MP-ALIPAY
				ctx.toTempFilePath(exportOptions)
				// #endif

				// #ifndef MP-ALIPAY
				uni.canvasToTempFilePath({
					...exportOptions,
					canvasId: canvasId.value
				}, componentProxy())
				// #endif
			}, 500)
		})
	}

	// 处理导出的图片
	const handlePrizeImg = async (res) => {
		if (res.ok) {
			let data = res.data

			if (!props.canvasCached) {
				lotteryImg.value = data
				handlePrizeImgSuc(res)
				return
			}

			// #ifndef H5
			if (isCacheImg.value) {
				uni.getSavedFileList({
					success: (sucRes) => {
						const fileList = sucRes.fileList
						const cached = fileList.some(item => item.filePath === data)

						if (cached) {
							lotteryImg.value = data
							console.info('经查，本地缓存中存在转盘图可用，本次将不再绘制转盘')
							handlePrizeImgSuc(res)
						} else {
							console.info('经查，本地缓存中存在转盘图不可用，需要重新初始化转盘绘制')
							initCanvasDraw()
						}
					},
					fail: () => {
						initCanvasDraw()
					}
				})
			} else {
				uni.saveFile({
					tempFilePath: data,
					success: (sucRes) => {
						const filePath = sucRes.savedFilePath
						setStore('lotteryImg', filePath)
						lotteryImg.value = filePath
						handlePrizeImgSuc({
							ok: true,
							data: filePath,
							msg: '画布导出生成图片成功'
						})
					},
					fail: (err) => {
						handlePrizeImg({
							ok: false,
							data: err,
							msg: '画布导出生成图片失败'
						})
					}
				})
			}
			// #endif

			// #ifdef H5
			console.info('当前为 H5 端，直接使用导出的/缓存中的 base64 图')
			setStore('lotteryImg', data)
			lotteryImg.value = data
			handlePrizeImgSuc(res)
			// #endif
		} else {
			console.error('处理导出的图片失败', res)
			uni.hideLoading()

			// #ifdef H5
			console.error('###当前为 H5 端，下载网络图片需要后端配置允许跨域###')
			// #endif

			// #ifdef MP
			console.error('###当前为小程序端，下载网络图片需要配置域名白名单###')
			// #endif
		}
	}

	// 处理图片完成
	const handlePrizeImgSuc = (res) => {
		uni.hideLoading()
		emit('finish', {
			ok: res.ok,
			data: res.data,
			msg: res.ok ? props.successMsg : props.failMsg
		})
	}

	// 兼容 app 端不支持 ctx.measureText
	const getTextWidth = () => {
		return new Promise((resolve) => {
			uni.createSelectorQuery()
				.in(componentProxy())
				.select('.almost-lottery__measureText')
				.fields({
					size: true,
				}, (res) => {
					resolve(res.width)
				})
				.exec()
		})
	}

	// 处理文字溢出
	const strLimit = (value) => {
		if (!value || !props.strMaxLen) return value
		return value.length > props.strMaxLen ? value.slice(0, props.strMaxLen - 1) + '...' : value
	}

	// 检查本地缓存中是否存在转盘图
	const checkCacheImg = () => {
		console.log('检查本地缓存中是否存在转盘图')

		oldLotteryImg.value = getStore('lotteryImg')
		const oldPrizeList = getStore('prizeList')
		const newPrizeList = JSON.stringify(props.prizeList)

		if (oldLotteryImg.value && oldPrizeList === newPrizeList) {
			console.log(`经查，本地缓存中存在转盘图 => ${oldLotteryImg.value}`)
			isCacheImg.value = true

			console.log('需要继续判断这张缓存图是否可用')
			handlePrizeImg({
				ok: true,
				data: oldLotteryImg.value,
				msg: '画布导出生成图片成功'
			})
			return
		}

		console.log('经查，本地缓存中不存在转盘图')
		initCanvasDraw()
	}

	// 初始化绘制
	const initCanvasDraw = () => {
		console.log('开始初始化转盘绘制')
		isCacheImg.value = false
		lotteryImg.value = ''
		clearStore('lotteryImg')
		setStore('prizeList', props.prizeList)
		onCreateCanvas()
	}

	// 组件挂载
	onMounted(() => {
		nextTick(() => {
			const stoTimer = setTimeout(() => {
				clearTimeout(stoTimer)

				if (props.canvasCached) {
					checkCacheImg()
				} else {
					onCreateCanvas()
				}

				transitionDuration.value = props.duration
			}, 50)
		})
	})
</script>

<style lang="scss" scoped>
	.almost-lottery {
		position: relative;
		left: 0;
		top: 0;
		display: flex;
		justify-content: center;
		align-items: center;
		margin: 0 auto;
	}

	.almost-lottery__frame {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		z-index: 0;
		pointer-events: none;
	}

	.almost-lottery-wrap {
		position: relative;
		z-index: 1;
	}

	.almost-lottery__canvas {
		position: absolute;
		left: -9999px;
		opacity: 0;
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.almost-lottery__action {
		position: absolute;
		top: 50%;
		left: 50%;
		width: 180rpx;
		height: 180rpx;
		margin-top: -90rpx;
		margin-left: -90rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 3;
		overflow: visible;
	}

	.almost-lottery__action-bg {
		position: absolute;
		top: 0;
		left: 0;
		width: 180rpx;
		height: 180rpx;
		z-index: 0;
	}

	.almost-lottery__action-text {
		position: relative;
		z-index: 1;
		width: 180rpx;
		text-align: center;
		margin-top: 8rpx;
		font-size: 28rpx;
		font-weight: 700;
		color: #5d2f12;
		line-height: 1.2;
	}

	.almost-lottery__action--disabled {
		opacity: 0.88;
	}

	.almost-lottery__action--disabled .almost-lottery__action-text {
		font-size: 24rpx;
		color: #7a4a22;
	}

	.almost-lottery__measureText {
		position: absolute;
		left: 0;
		top: 0;
		white-space: nowrap;
		font-size: 24rpx;
		opacity: 0;
		pointer-events: none;
	}

	.canvas-img {
		transition: transform cubic-bezier(.34, .12, .05, .95);
		position: absolute;
		top: 0;
		left: 0;
		z-index: 1;
	}
</style>