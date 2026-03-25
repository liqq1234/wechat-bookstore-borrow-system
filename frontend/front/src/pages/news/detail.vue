<template>
	<view class="news-detail-container">
		<!-- 背景装饰 -->
		<view class="bg-bubble-1"></view>
		<view class="bg-bubble-2"></view>

		<view class="nav-bar glass-card">
			<view class="back-btn" @click="goBack">
				<text class="cuIcon-back"></text>
			</view>
			<text class="nav-title">公告详情</text>
			<view class="nav-placeholder"></view>
		</view>

		<scroll-view scroll-y class="content-scroll">
			<view class="header animate-fade-in">
				<text class="title">{{ news.newsName }}</text>
				<view class="meta">
					<text class="type-tag">{{ news.newsValue || '官方公告' }}</text>
					<text class="time">{{ news.insertTime }}</text>
				</view>
			</view>

			<image v-if="news.newsPhoto" :src="formatImage(news.newsPhoto)" mode="widthFix" class="cover-img animate-fade-in" />

			<view class="content-box animate-fade-in">
				<rich-text :nodes="news.newsContent"></rich-text>
			</view>
			
			<view class="bottom-padding"></view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const news = ref({})

	onLoad((options) => {
		if (options.id) {
			fetchDetail(options.id)
		}
	})

	const formatImage = (path) => {
		if (!path) return ''
		const realPath = path.split(',')[0]
		if (realPath.indexOf('http') === 0) return realPath
		return proxy.$baseUrl + realPath
	}

	const fetchDetail = async (id) => {
		const res = await proxy.$http({
			url: `/news/info/${id}`,
			method: 'GET'
		})
		news.value = res.data
	}

	const goBack = () => uni.navigateBack()
</script>

<style lang="scss">
	.news-detail-container { height: 100vh; background: $bg-color; display: flex; flex-direction: column; overflow: hidden; position: relative; }
	
	.bg-bubble-1 { position: absolute; width: 400rpx; height: 400rpx; background: rgba($primary-color, 0.05); border-radius: 50%; top: -100rpx; right: -100rpx; filter: blur(60rpx); pointer-events: none; }
	.bg-bubble-2 { position: absolute; width: 300rpx; height: 300rpx; background: rgba($secondary-color, 0.03); border-radius: 50%; bottom: 10% ; left: -100rpx; filter: blur(50rpx); pointer-events: none; }

	.nav-bar {
		padding: calc(var(--status-bar-height) + 20rpx) 30rpx 20rpx; 
		display: flex; align-items: center; justify-content: space-between; background: rgba($white, 0.9); z-index: 100;
		backdrop-filter: blur(20rpx);
		.back-btn { width: 60rpx; font-size: 36rpx; color: $text-main; }
		.nav-title { font-size: 32rpx; font-weight: bold; color: $text-main; }
		.nav-placeholder { width: 60rpx; }
	}

	.content-scroll { flex: 1; z-index: 10; }
	
	.header {
		padding: 40rpx 30rpx; display: flex; flex-direction: column; gap: 20rpx;
		.title { font-size: 40rpx; font-weight: bold; color: $text-main; line-height: 1.4; }
		.meta { display: flex; align-items: center; gap: 20rpx; .type-tag { font-size: 20rpx; color: $primary-color; background: rgba($primary-color, 0.1); padding: 4rpx 16rpx; border-radius: 6rpx; } .time { font-size: 24rpx; color: $text-light; } }
	}

	.cover-img { width: calc(100% - 60rpx); margin: 0 30rpx 40rpx; border-radius: $radius-lg; box-shadow: 0 10rpx 30rpx rgba(0,0,0,0.05); }

	.content-box {
		padding: 0 30rpx 60rpx; font-size: 28rpx; color: $text-sub; line-height: 1.8;
		word-break: break-all;
	}

	.bottom-padding { height: 100rpx; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
