<template>
	<view class="exchange-container">
		<view class="bg-bubble-1"></view>
		<view class="bg-bubble-2"></view>
		
		<view class="exchange-card glass-card animate-fade-in">
			<view class="user-balance">
				<view class="balance-item">
					<text class="label">钱包余额</text>
					<text class="val">￥{{ user.newMoney || 0 }}</text>
				</view>
				<view class="divider"></view>
				<view class="balance-item">
					<text class="label">当前积分</text>
					<text class="val">{{ user.yonghuPoints || 0 }}</text>
				</view>
			</view>
			
			<view class="input-section">
				<text class="input-title">兑换金额 (1元 = 10积分)</text>
				<view class="money-input">
					<text class="symbol">￥</text>
					<input class="input" type="number" v-model="money" @input="onInput" placeholder="输入兑换金额" />
				</view>
				<view class="point-preview" v-if="money > 0">
					<text class="cuIcon-forward"></text>
					<text>可获得 {{ money * 10 }} 积分</text>
				</view>
			</view>
			
			<button class="exchange-btn" :disabled="!isReady" @click="handleExchange">立即兑换</button>
		</view>
		
		<view class="info-section animate-fade-in">
			<text class="info-title">兑换说明</text>
			<text class="info-text">1. 兑换比例为 1:10，即 1 元人民币可兑换 10 借阅积分。</text>
			<text class="info-text">2. 兑换后的积分仅用于图书借阅及相关服务，不可反向兑换为现金。</text>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const user = ref({})
	const money = ref('')
	
	const isReady = computed(() => {
		return Number(money.value) > 0 && Number(money.value) <= Number(user.value.newMoney || 0)
	})

	const fetchUser = async () => {
		const res = await proxy.$http({ url: '/yonghu/session' })
		user.value = res.data
	}

	const onInput = (e) => {
		// 限制只能输入数字
	}

	const handleExchange = async () => {
		if (Number(money.value) > Number(user.newMoney)) {
			return uni.showToast({ title: '余额不足', icon: 'none' })
		}
		
		uni.showLoading({ title: '正在兑换...' })
		try {
			const cost = Number(money.value)
			const addedPoints = Math.floor(cost * 10)
			
			const updatedUser = {
				id: user.value.id,
				newMoney: (Number(user.value.newMoney) - cost).toFixed(2),
				yonghuPoints: (Number(user.value.yonghuPoints || 0) + addedPoints)
			}
			
			await proxy.$http({
				url: '/yonghu/update',
				method: 'POST',
				data: updatedUser
			})
			
			uni.hideLoading()
			uni.showToast({ title: '兑换成功' })
			money.value = ''
			fetchUser()
		} catch (e) {
			uni.hideLoading()
		}
	}

	onShow(fetchUser)
</script>

<style lang="scss">
	.exchange-container { min-height: 100vh; background: $bg-color; padding: 40rpx; position: relative; overflow: hidden; }
	.bg-bubble-1 { position: absolute; width: 500rpx; height: 500rpx; background: rgba($primary-color, 0.05); border-radius: 50%; top: -150rpx; right: -150rpx; filter: blur(80rpx); }
	.bg-bubble-2 { position: absolute; width: 400rpx; height: 400rpx; background: rgba(#E6A23C, 0.03); border-radius: 50%; bottom: 5%; left: -150rpx; filter: blur(70rpx); }

	.exchange-card { padding: 40rpx; .user-balance { display: flex; align-items: center; background: rgba($primary-color, 0.03); border-radius: $radius-md; padding: 30rpx 0; margin-bottom: 60rpx; .balance-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; .label { font-size: 22rpx; color: $text-light; } .val { font-size: 32rpx; font-weight: bold; color: $text-main; } } .divider { width: 1px; height: 40rpx; background: $border-color; } } }
	.input-section { 
		margin-bottom: 80rpx; .input-title { font-size: 28rpx; color: $text-sub; margin-bottom: 30rpx; display: block; } 
		.money-input { height: 120rpx; border-bottom: 2rpx solid #EEE; display: flex; align-items: center; .symbol { font-size: 40rpx; font-weight: bold; margin-right: 20rpx; } .input { flex: 1; font-size: 44rpx; font-weight: bold; } }
		.point-preview { margin-top: 24rpx; color: #E6A23C; font-size: 26rpx; display: flex; align-items: center; gap: 10rpx; }
	}
	.exchange-btn { height: 100rpx; line-height: 100rpx; background: $primary-gradient; color: $white; border-radius: 50rpx; font-size: 32rpx; font-weight: bold; box-shadow: 0 12rpx 40rpx rgba($primary-color, 0.3); border: none; &[disabled] { opacity: 0.6; box-shadow: none; } }
	
	.info-section { margin-top: 60rpx; padding: 0 20rpx; .info-title { font-size: 28rpx; font-weight: bold; color: $text-main; margin-bottom: 20rpx; display: block; } .info-text { display: block; font-size: 24rpx; color: $text-light; line-height: 1.8; margin-bottom: 10rpx; } }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
