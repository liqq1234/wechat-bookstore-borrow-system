<template>
	<view class="news-container">
		<view class="bg-bubble-1"></view>
		<view class="bg-bubble-2"></view>

		<scroll-view scroll-y class="news-scroll" @scrolltolower="loadMore">
			<view class="list" v-if="list.length > 0">
				<view class="news-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index" @click="goToDetail(item.id)">
					<image :src="formatImage(item.newsPhoto)" mode="aspectFill" class="news-cover" />
					<view class="news-info">
						<view class="info-top">
							<text class="news-title">{{ item.newsName }}</text>
							<text class="news-date">{{ formatDate(item.insertTime) }}</text>
						</view>
						<text class="news-excerpt">{{ stripHtml(item.newsContent) }}</text>
						<view class="info-footer">
							<text class="view-more">查看详情</text>
							<text class="cuIcon-right"></text>
						</view>
					</view>
				</view>
			</view>
			
			<view class="empty-state" v-else>
				<image src="/static/logo.png" mode="aspectFit" class="empty-img" />
				<text>暂无公告通知</text>
			</view>
			
			<view class="load-status" v-if="list.length > 0">
				<text>{{ hasMore ? '加载中...' : '已经到底啦~' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const list = ref([])
	const page = ref(1)
	const hasMore = ref(true)

	const formatImage = (path) => {
		if (!path) return ''
		const realPath = path.split(',')[0]
		if (realPath.indexOf('http') === 0) return realPath
		return proxy.$baseUrl + realPath
	}

	const formatDate = (dateStr) => {
		if (!dateStr) return ''
		return dateStr.split(' ')[0]
	}

	const stripHtml = (html) => {
		if (!html) return ''
		return html.replace(/<[^>]+>/g, '').substring(0, 50) + '...'
	}

	const fetchList = async (reset = false) => {
		if (reset) {
			page.value = 1
			list.value = []
			hasMore.value = true
		}
		
		const res = await proxy.$http({
			url: '/news/list',
			data: { 
				page: page.value, 
				limit: 10
			}
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const goToDetail = (id) => {
		uni.navigateTo({ url: `/pages/news/detail?id=${id}` })
	}

	const loadMore = () => {
		if (hasMore.value) fetchList()
	}

	onMounted(() => {
		uni.setNavigationBarTitle({ title: '公告通知' })
		fetchList()
	})
</script>

<style lang="scss">
	.news-container { height: 100vh; background: $bg-color; position: relative; overflow: hidden; }
	
	.bg-bubble-1 { position: absolute; width: 400rpx; height: 400rpx; background: rgba($primary-color, 0.05); border-radius: 50%; top: -100rpx; right: -100rpx; filter: blur(60rpx); pointer-events: none; }
	.bg-bubble-2 { position: absolute; width: 300rpx; height: 300rpx; background: rgba($secondary-color, 0.03); border-radius: 50%; bottom: 10% ; left: -100rpx; filter: blur(50rpx); pointer-events: none; }

	.news-scroll { height: 100vh; z-index: 10; padding-top: 20rpx; }
	.list { padding: 30rpx; display: flex; flex-direction: column; gap: 30rpx; }
	
	.news-card {
		display: flex; flex-direction: column; background: rgba($white, 0.85); border-radius: $radius-lg; overflow: hidden;
		box-shadow: 0 10rpx 30rpx rgba(0,0,0,0.03);
		.news-cover { width: 100%; height: 280rpx; }
		.news-info { padding: 24rpx; display: flex; flex-direction: column; gap: 16rpx; }
		.info-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 20rpx; }
		.news-title { font-size: 32rpx; font-weight: bold; color: $text-main; flex: 1; line-height: 1.4; }
		.news-date { font-size: 22rpx; color: $text-light; padding-top: 8rpx; }
		.news-excerpt { font-size: 26rpx; color: $text-sub; line-height: 1.6; }
		.info-footer { display: flex; align-items: center; justify-content: flex-end; gap: 4rpx; .view-more { font-size: 24rpx; color: $primary-color; } .cuIcon-right { font-size: 24rpx; color: $primary-color; } }
	}

	.empty-state { padding-top: 200rpx; display: flex; flex-direction: column; align-items: center; color: $text-light; .empty-img { width: 200rpx; height: 200rpx; opacity: 0.1; margin-bottom: 20rpx; } }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 24rpx; color: $text-light; }
</style>
