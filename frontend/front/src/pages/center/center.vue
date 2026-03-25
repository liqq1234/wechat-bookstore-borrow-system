<template>
	<view class="center-container">
		<!-- 头部背景与头像 -->
		<view class="header-section">
			<view class="bg-shape shape1"></view>
			<view class="user-card glass-card animate-fade-in">
				<image :src="user.yonghuPhoto ? proxy.$baseUrl + user.yonghuPhoto : '/static/logo.png'" class="avatar" @click="handleInteraction" />
				<view class="user-info" @click="handleInteraction">
					<text class="username">{{ user.yonghuName || '点击登录' }}</text>
					<view class="balance-container" v-if="user.id">
						<view class="balance-tag">
							<text class="cuIcon-moneybag"></text>
							<text>余额: ￥{{ user.newMoney || 0 }}</text>
						</view>
						<view class="points-tag">
							<text class="cuIcon-coin"></text>
							<text>积分: {{ user.yonghuPoints || 0 }}</text>
						</view>
					</view>
				</view>
				<view class="setting-btn" @click="goToInfo">
					<text class="cuIcon-settings"></text>
				</view>
			</view>
		</view>

		<!-- 数据统计栏 -->
		<view class="stats-row glass-card">
			<view class="stats-item" @click="goToBorrowing">
				<text class="stats-num">{{ stats.borrowing }}</text>
				<text class="stats-label">在借图书</text>
			</view>
			<view class="stats-item" @click="goToCollection">
				<text class="stats-num">{{ stats.collection }}</text>
				<text class="stats-label">我的收藏</text>
			</view>
			<view class="stats-item" @click="goToBorrowing">
				<text class="stats-num">{{ stats.total }}</text>
				<text class="stats-label">借阅历程</text>
			</view>
		</view>

		<!-- 菜单列表 -->
		<view class="menu-list glass-card">
			<view class="menu-item" v-for="(item, index) in menus" :key="index" @click="onMenuTap(item)">
				<view class="menu-left">
					<text :class="['menu-icon', item.icon]" :style="{color: item.color}"></text>
					<text class="menu-name">{{ item.name }}</text>
				</view>
				<text class="cuIcon-right"></text>
			</view>
		</view>

		<button class="logout-btn" @click="handleLogout">退出登录</button>
		
		<view class="version-text">Version 1.0.0</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const user = ref({})
	const stats = reactive({
		borrowing: 0,
		collection: 0,
		total: 0
	})

	const menus = [
		{ name: '借阅记录', icon: 'cuIcon-form', color: '#FE8010', url: '/pages/borrowRecord/list' },
		{ name: '我的收藏', icon: 'cuIcon-favor', color: '#F56C6C', url: '/pages/tushuCollection/list' },
		{ name: '用户充值', icon: 'cuIcon-recharge', color: '#67C23A', url: '/pages/recharge/recharge' },
		{ name: '充值明细', icon: 'cuIcon-list', color: '#409EFF', url: '/pages/rechargeRecord/list' },
		{ name: '积分兑换', icon: 'cuIcon-refund', color: '#E6A23C', url: '/pages/exchange/exchange' }
	]

	const fetchUserData = async () => {
		const res = await proxy.$http({ url: '/yonghu/session' })
		user.value = res.data

		// 获取收藏数
		const collRes = await proxy.$http({ url: '/tushuCollection/list', data: { yonghuId: user.value.id } })
		stats.collection = collRes.data.total

		// 获取借阅数
		const borrowRes = await proxy.$http({ url: '/borrowRecord/page', data: { yonghuId: user.value.id } })
		stats.total = borrowRes.data.total
		stats.borrowing = borrowRes.data.list.filter(i => i.status === 1 || i.status === 3).length
	}

	const onMenuTap = (item) => {
		uni.navigateTo({ url: item.url })
	}

	const handleInteraction = () => {
		if (user.value.id) {
			goToInfo()
		} else {
			uni.navigateTo({ url: '/pages/login/login' })
		}
	}

	const goToBorrowing = () => uni.navigateTo({ url: '/pages/borrowRecord/list' })
	const goToCollection = () => uni.navigateTo({ url: '/pages/tushuCollection/list' })
	const goToInfo = () => uni.navigateTo({ url: '/pages/user-info/userinfo' })

	const handleLogout = () => {
		uni.showModal({
			title: '提示',
			content: '确定要退出登录吗？',
			success: (res) => {
				if (res.confirm) {
					uni.clearStorageSync()
					uni.reLaunch({ url: '/pages/login/login' })
				}
			}
		})
	}

	onShow(() => {
		const token = uni.getStorageSync('token')
		if (token) fetchUserData()
	})
</script>

<style lang="scss">
	.center-container {
		min-height: 100vh; background: $bg-color; padding: 0 0 60rpx;
	}

	.header-section {
		height: 400rpx; position: relative; overflow: hidden; padding: 120rpx 40rpx 0;
		.bg-shape { position: absolute; width: 600rpx; height: 600rpx; background: rgba($primary-color, 0.15); border-radius: 50%; top: -200rpx; right: -100rpx; filter: blur(60px); }
	}

	.user-card {
		display: flex; align-items: center; padding: 40rpx; gap: 30rpx; position: relative;
		.avatar { width: 120rpx; height: 120rpx; border-radius: 60rpx; border: 4rpx solid $white; box-shadow: 0 8rpx 20rpx rgba(0,0,0,0.1); }
		.user-info { flex: 1; display: flex; flex-direction: column; gap: 12rpx; .username { font-size: 36rpx; font-weight: bold; color: $text-main; } }
		.balance-container { display: flex; flex-wrap: wrap; gap: 12rpx; }
		.balance-tag { display: inline-flex; align-items: center; gap: 8rpx; font-size: 22rpx; color: $primary-color; background: rgba($primary-color, 0.1); padding: 4rpx 20rpx; border-radius: 20rpx; }
		.points-tag { display: inline-flex; align-items: center; gap: 8rpx; font-size: 22rpx; color: #E6A23C; background: rgba(#E6A23C, 0.1); padding: 4rpx 20rpx; border-radius: 20rpx; }
		.setting-btn { font-size: 40rpx; color: $text-light; }
	}

	.stats-row {
		margin: -40rpx 40rpx 30rpx; display: flex; padding: 40rpx 0; position: relative; z-index: 2;
		.stats-item { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; border-right: 1px solid $border-color; &:last-child { border-right: none; } }
		.stats-num { font-size: 32rpx; font-weight: bold; color: $text-main; }
		.stats-label { font-size: 22rpx; color: $text-light; }
	}

	.menu-list {
		margin: 0 40rpx; display: flex; flex-direction: column; padding: 20rpx 0;
		.menu-item { display: flex; align-items: center; justify-content: space-between; padding: 30rpx 40rpx; .menu-left { display: flex; align-items: center; gap: 24rpx; .menu-icon { font-size: 36rpx; } .menu-name { font-size: 28rpx; color: $text-sub; } } .cuIcon-right { font-size: 24rpx; color: $text-light; } }
	}

	.logout-btn { margin: 60rpx 40rpx 20rpx; height: 100rpx; line-height: 100rpx; background: $white; color: $red; border-radius: 50rpx; font-size: 30rpx; border: 1px solid rgba($red, 0.2); &:active { background: rgba($red, 0.05); } }
	.version-text { text-align: center; font-size: 22rpx; color: $text-light; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
