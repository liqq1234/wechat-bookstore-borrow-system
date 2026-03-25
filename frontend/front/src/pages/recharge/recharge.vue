<template>
	<view class="recharge-container">
		<!-- 背景装饰 -->
		<view class="bg-bubble-1"></view>
		<view class="bg-bubble-2"></view>

		<view class="recharge-card glass-card animate-fade-in">
			<text class="card-title">充值金额</text>
			<view class="amount-grid">
				<view v-for="amt in quickAmounts" :key="amt" :class="['amount-item', amount == amt ? 'active' : '']" @click="amount = amt">
					<text class="amt-val">￥{{ amt }}</text>
				</view>
			</view>
			
			<view class="custom-amount">
				<text class="prefix">￥</text>
				<input class="amt-input" type="number" v-model="amount" placeholder="其他金额" />
			</view>
			
			<button class="pay-btn" @click="showPayment = true">立即充值</button>
		</view>
		
		<view class="tip-section animate-fade-in">
			<text class="tip-title">关注支付安全</text>
			<view class="tip-item">
				<text class="cuIcon-safe"></text>
				<text class="tip-text">充值余额可用于兑换借阅积分或缴纳逾期罚金。</text>
			</view>
			<view class="tip-item">
				<text class="cuIcon-time"></text>
				<text class="tip-text">充值成功后余额实时到账，如有疑问请点此联系馆长。</text>
			</view>
		</view>

		<!-- 微信支付模拟弹窗 -->
		<view class="pay-modal" v-if="showPayment" @touchmove.stop.prevent>
			<view class="mask" @click="showPayment = false"></view>
			<view class="pay-content animate-slide-up">
				<view class="pay-header">
					<text class="cuIcon-close" @click="showPayment = false"></text>
					<text class="title">确认支付</text>
					<view class="placeholder"></view>
				</view>
				<view class="pay-amount">
					<text class="symbol">￥</text>
					<text class="value">{{ amount }}</text>
				</view>
				<view class="pay-info">
					<view class="info-row">
						<text class="label">订单信息</text>
						<text class="val">自助书店-余额充值</text>
					</view>
					<view class="info-row">
						<text class="label">支付方式</text>
						<view class="val flex-align">
							<text class="cuIcon-weixin text-green"></text>
							<text>微信支付</text>
						</view>
					</view>
				</view>
				<view class="pwd-section">
					<text class="pwd-tips">请输入支付密码</text>
					<view class="pwd-box">
						<view v-for="i in 6" :key="i" class="pwd-dot">
							<view class="dot" v-if="password.length >= i"></view>
						</view>
					</view>
				</view>
				<!-- 模拟数字键盘 -->
				<view class="keyboard">
					<view v-for="n in [1,2,3,4,5,6,7,8,9]" :key="n" class="key-item" @click="handleInput(n)">{{ n }}</view>
					<view class="key-item empty"></view>
					<view class="key-item" @click="handleInput(0)">0</view>
					<view class="key-item" @click="handleDelete">
						<text class="cuIcon-backdelete"></text>
					</view>
				</view>
			</view>
		</view>

		<!-- 成功结果页弹窗 -->
		<view class="success-modal" v-if="showSuccess" @touchmove.stop.prevent>
			<view class="success-content animate-scale-in">
				<view class="check-container">
					<view class="check-circle"></view>
					<text class="cuIcon-check"></text>
				</view>
				<text class="success-title">充值成功</text>
				<text class="success-desc">已为您增加 ￥{{ amount }} 余额</text>
				<button class="back-home-btn" @click="goBack">返回个人中心</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const amount = ref(100)
	const quickAmounts = [10, 30, 50, 100, 200, 500]
	
	const showPayment = ref(false)
	const showSuccess = ref(false)
	const password = ref('')

	const handleInput = (num) => {
		if (password.value.length < 6) {
			password.value += num
			if (password.value.length === 6) {
				processRecharge()
			}
		}
	}

	const handleDelete = () => {
		password.value = password.value.slice(0, -1)
	}

	const processRecharge = async () => {
		uni.showLoading({ title: '正在支付...' })
		try {
			const userRes = await proxy.$http({ url: '/yonghu/session' })
			const user = userRes.data
			const newMoney = (Number(user.newMoney || 0) + Number(amount.value)).toFixed(2)
			
			await proxy.$http({
				url: '/yonghu/update',
				method: 'POST',
				data: { id: user.id, newMoney: newMoney }
			})
			
			// 添加充值记录
			try {
				const recordRes = await proxy.$http({
					url: '/rechargeRecord/add',
					method: 'POST',
					data: { yonghuId: user.id, rechargeMoney: Number(amount.value) }
				})
				if(recordRes.code === 0) {
					uni.showToast({ title: '记录已同步', icon: 'success' })
				}
			} catch (rechargeErr) {
				console.error('记录保存失败:', rechargeErr)
				uni.showToast({ title: '记录同步失败', icon: 'none' })
			}
			
			setTimeout(() => {
				uni.hideLoading()
				showPayment.value = false
				showSuccess.value = true
			}, 800)
		} catch (e) {
			console.error('支付流程异常:', e)
			uni.hideLoading()
			uni.showToast({ title: '操作失败', icon: 'none' })
			password.value = ''
		}
	}

	const goBack = () => {
		uni.navigateBack()
	}
</script>

<style lang="scss">
	.recharge-container { min-height: 100vh; background: $bg-color; padding: 40rpx; position: relative; overflow: hidden; }
	
	.bg-bubble-1 { position: absolute; width: 500rpx; height: 500rpx; background: rgba($primary-color, 0.05); border-radius: 50%; top: -150rpx; right: -150rpx; filter: blur(80rpx); }
	.bg-bubble-2 { position: absolute; width: 400rpx; height: 400rpx; background: rgba($secondary-color, 0.03); border-radius: 50%; bottom: 5% ; left: -150rpx; filter: blur(70rpx); }

	.recharge-card { padding: 60rpx 40rpx; z-index: 10; .card-title { font-size: 32rpx; font-weight: bold; color: $text-main; margin-bottom: 40rpx; display: block; } }
	.amount-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20rpx; margin-bottom: 60rpx; }
	.amount-item { 
		height: 110rpx; @include flex-center; border-radius: $radius-md; background: rgba($white, 0.6); border: 2rpx solid transparent; transition: all 0.3s;
		.amt-val { font-size: 30rpx; color: $text-sub; } 
		&.active { border-color: $primary-color; background: rgba($primary-color, 0.05); .amt-val { color: $primary-color; font-weight: bold; font-size: 34rpx; } } 
	}
	.custom-amount { 
		height: 140rpx; border-bottom: 2rpx solid #F0F0F0; display: flex; align-items: center; margin-bottom: 80rpx; padding: 0 20rpx; 
		.prefix { font-size: 44rpx; font-weight: bold; color: $text-main; margin-right: 20rpx; } 
		.amt-input { flex: 1; font-size: 50rpx; font-weight: bold; color: $text-main; } 
	}
	.pay-btn { height: 100rpx; line-height: 100rpx; background: $primary-gradient; color: $white; border-radius: 50rpx; font-size: 32rpx; font-weight: bold; box-shadow: 0 12rpx 40rpx rgba($primary-color, 0.35); border: none; margin-top: 20rpx; }

	.tip-section { 
		margin-top: 80rpx; padding: 0 20rpx; .tip-title { font-size: 28rpx; font-weight: bold; color: $text-main; margin-bottom: 24rpx; display: block; } 
		.tip-item { display: flex; gap: 16rpx; margin-bottom: 20rpx; .cuIcon-safe, .cuIcon-time { font-size: 32rpx; color: $primary-color; } .tip-text { flex: 1; font-size: 24rpx; color: $text-light; line-height: 1.6; } }
	}

	/* 模拟支付弹窗 */
	.pay-modal {
		position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: 1000; display: flex; flex-direction: column; justify-content: flex-end;
		.mask { position: absolute; width: 100%; height: 100%; background: rgba(0,0,0,0.6); backdrop-filter: blur(4rpx); }
		.pay-content { position: relative; background: $white; border-radius: 32rpx 32rpx 0 0; padding-bottom: constant(safe-area-inset-bottom); padding-bottom: env(safe-area-inset-bottom); }
		.pay-header { padding: 30rpx; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #F5F5F5; .cuIcon-close { font-size: 36rpx; color: $text-light; } .title { font-size: 32rpx; font-weight: bold; } .placeholder { width: 36rpx; } }
		.pay-amount { padding: 60rpx 0; text-align: center; .symbol { font-size: 40rpx; font-weight: bold; margin-right: 8rpx; } .value { font-size: 70rpx; font-weight: bold; font-family: 'DIN Alternate', sans-serif; } }
		.pay-info { padding: 0 40rpx; .info-row { display: flex; justify-content: space-between; margin-bottom: 30rpx; font-size: 28rpx; .label { color: $text-light; } .val { color: $text-main; &.flex-align { display: flex; align-items: center; gap: 8rpx; .text-green { color: #07C160; font-size: 32rpx; } } } } }
		.pwd-section { padding: 40rpx; text-align: center; .pwd-tips { font-size: 26rpx; color: $text-sub; margin-bottom: 30rpx; display: block; } .pwd-box { display: flex; justify-content: center; gap: 20rpx; .pwd-dot { width: 80rpx; height: 80rpx; border: 2rpx solid #DDD; border-radius: 8rpx; @include flex-center; .dot { width: 20rpx; height: 20rpx; background: #333; border-radius: 50%; } } } }
		.keyboard { 
			background: #F7F7F7; display: grid; grid-template-columns: repeat(3, 1fr); padding: 10rpx; gap: 10rpx; margin-top: 40rpx;
			.key-item { height: 110rpx; background: $white; border-radius: 12rpx; @include flex-center; font-size: 44rpx; font-weight: 500; &.empty { background: transparent; } &:active { background: #EEE; } }
		}
	}

	/* 成功结果弹窗 */
	.success-modal {
		position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: 2000; @include flex-center; background: $white;
		.success-content { display: flex; flex-direction: column; align-items: center; width: 80%; }
		.check-container { 
			width: 160rpx; height: 160rpx; position: relative; @include flex-center; margin-bottom: 50rpx;
			.check-circle { position: absolute; width: 100%; height: 100%; border: 8rpx solid #07C160; border-radius: 50%; animation: circleScale 0.6s ease-out; }
			.cuIcon-check { font-size: 100rpx; color: #07C160; animation: iconFadeIn 0.8s 0.2s both; }
		}
		.success-title { font-size: 44rpx; font-weight: bold; color: $text-main; margin-bottom: 20rpx; }
		.success-desc { font-size: 30rpx; color: $text-light; margin-bottom: 100rpx; }
		.back-home-btn { width: 400rpx; height: 90rpx; line-height: 90rpx; background: #07C160; color: $white; border-radius: 45rpx; font-size: 30rpx; border: none; }
	}

	@keyframes circleScale { from { transform: scale(0); opacity: 0; } to { transform: scale(1); opacity: 1; } }
	@keyframes iconFadeIn { from { opacity: 0; transform: translateY(20rpx); } to { opacity: 1; transform: translateY(0); } }
	.animate-slide-up { animation: slideUp 0.3s ease-out; }
	.animate-scale-in { animation: scaleIn 0.4s ease-out; }
	@keyframes slideUp { from { transform: translateY(100%); } to { transform: translateY(0); } }
	@keyframes scaleIn { from { transform: scale(0.9); opacity: 0; } to { transform: scale(1); opacity: 1; } }
</style>
