<template>
	<view class="search-container">
		<!-- 背景装饰 -->
		<view class="bg-bubble-1"></view>
		<view class="bg-bubble-2"></view>

		<view class="search-header glass-card">
			<view class="back-btn" @click="goBack">
				<text class="cuIcon-back"></text>
			</view>
			<view class="search-input-box">
				<text class="cuIcon-search"></text>
				<input class="search-input" v-model="keyword" placeholder="搜书名、作者、ISBN..." @confirm="handleSearch" focus />
				<text class="cuIcon-close" v-if="keyword" @click="keyword = ''; searched = false; list = []"></text>
			</view>
		</view>

		<scroll-view scroll-y class="search-scroll" @scrolltolower="loadMore">
			<view class="list" v-if="list.length > 0">
				<view class="book-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index" @click="goToDetail(item.id)">
					<smart-cover :src="item.tushuPhoto ? item.tushuPhoto.split(',')[0] : ''" :title="item.tushuName" class="book-cover" />
					<view class="book-info">
						<text class="book-name">{{ item.tushuName }}</text>
						<text class="book-author">作者：{{ item.tushuZuozhe || '未知' }}</text>
						<view class="book-footer">
							<text class="book-tag">{{ item.tushuValue }}</text>
							<text class="book-price">积分：{{ parseInt(item.tushuNewMoney) || '0' }}分</text>
						</view>
					</view>
				</view>
			</view>
			
			<view class="empty-state animate-fade-in" v-else-if="searched">
				<image src="/static/search_empty.png" mode="aspectFit" class="empty-illustration" />
				<text class="empty-tips">没找到相关的书，换个词试试？</text>
			</view>
			
			<view class="history-section animate-fade-in" v-if="!searched">
				<!-- 热门搜索 -->
				<view class="section-block">
					<view class="section-header">
						<text class="section-title">大家都在搜</text>
					</view>
					<view class="trending-tags">
						<view class="tag trending" v-for="tag in trending" :key="tag" @click="keyword = tag; handleSearch()">
							<text class="cuIcon-hotfill" v-if="isHot(tag)"></text>
							{{ tag }}
						</view>
					</view>
				</view>

				<!-- 最近搜索 -->
				<view class="section-block" v-if="history.length > 0">
					<view class="section-header">
						<text class="section-title">最近搜索</text>
						<text class="cuIcon-delete" @click="clearHistory"></text>
					</view>
					<view class="history-tags">
						<view class="tag" v-for="tag in history" :key="tag" @click="keyword = tag; handleSearch()">{{ tag }}</view>
					</view>
				</view>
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
	const keyword = ref('')
	const list = ref([])
	const history = ref(uni.getStorageSync('searchHistory') || [])
	const trending = ref(['三体', '人类简史', '东野圭吾', '百年孤独', '科幻', '自我提升'])
	const searched = ref(false)
	const page = ref(1)
	const hasMore = ref(true)

	const isHot = (tag) => ['三体', '人类简史', '东野圭吾'].includes(tag)

	const handleSearch = async (reset = true) => {
		if (!keyword.value) return
		searched.value = true
		if (reset) {
			list.value = []
			page.value = 1
			hasMore.value = true
			if (!history.value.includes(keyword.value)) {
				history.value.unshift(keyword.value)
				if (history.value.length > 10) history.value.pop()
				uni.setStorageSync('searchHistory', history.value)
			}
		}

		const res = await proxy.$http({
			url: '/tushu/list',
			data: { 
				page: page.value, 
				limit: 10,
				tushuName: keyword.value // 或者后端支持的模糊查询字段
			}
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const loadMore = () => {
		if (hasMore.value) handleSearch(false)
	}

	const clearHistory = () => {
		history.value = []
		uni.setStorageSync('searchHistory', [])
	}

	const goToDetail = (id) => uni.navigateTo({ url: `/pages/tushu/detail?id=${id}` })
	const goBack = () => uni.navigateBack()
</script>

<style lang="scss">
	.search-container { height: 100vh; background: $bg-color; display: flex; flex-direction: column; overflow: hidden; position: relative; }
	
	.bg-bubble-1 { position: absolute; width: 400rpx; height: 400rpx; background: rgba($primary-color, 0.05); border-radius: 50%; top: -100rpx; right: -100rpx; filter: blur(60rpx); pointer-events: none; }
	.bg-bubble-2 { position: absolute; width: 300rpx; height: 300rpx; background: rgba($secondary-color, 0.03); border-radius: 50%; bottom: 10% ; left: -100rpx; filter: blur(50rpx); pointer-events: none; }

	.search-header { 
		padding: calc(var(--status-bar-height) + 20rpx) 30rpx 20rpx; 
		display: flex; align-items: center; gap: 24rpx; background: rgba($white, 0.9); z-index: 100;
		backdrop-filter: blur(20rpx);
	}
	.back-btn {
		width: 44rpx; height: 44rpx; display: flex; align-items: center; justify-content: flex-start;
		font-size: 36rpx; color: $text-main;
	}
	.search-input-box {
		flex: 1; height: 72rpx; background: rgba($bg-color, 0.6); border-radius: 36rpx; display: flex; align-items: center; padding: 0 30rpx; gap: 12rpx;
		.cuIcon-search { color: $text-light; }
		.search-input { flex: 1; font-size: 28rpx; color: $text-main; }
		.cuIcon-close { color: $text-light; padding: 10rpx; }
	}
	.cancel-text { font-size: 28rpx; color: $text-sub; }

	.search-scroll { flex: 1; z-index: 10; }
	.list { padding: 30rpx; display: flex; flex-direction: column; gap: 30rpx; }
	
	.book-card {
		display: flex; padding: 24rpx; gap: 24rpx; background: rgba($white, 0.8);
		.book-cover { width: 140rpx; height: 190rpx; border-radius: $radius-sm; flex-shrink: 0; box-shadow: 0 8rpx 20rpx rgba(0,0,0,0.05); }
		.book-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; padding: 4rpx 0; }
		.book-name { font-size: 28rpx; font-weight: bold; color: $text-main; }
		.book-author { font-size: 22rpx; color: $text-light; }
		.book-footer { display: flex; align-items: center; justify-content: space-between; .book-tag { font-size: 18rpx; color: $primary-color; background: rgba($primary-color, 0.08); padding: 4rpx 12rpx; border-radius: 8rpx; } .book-price { font-size: 26rpx; color: $red; font-weight: bold; } }
	}

	.empty-state {
		padding-top: 150rpx; display: flex; flex-direction: column; align-items: center; 
		.empty-illustration { width: 320rpx; height: 320rpx; margin-bottom: 40rpx; }
		.empty-tips { font-size: 26rpx; color: $text-light; }
	}

	.history-section {
		padding: 40rpx 30rpx;
		display: flex; flex-direction: column; gap: 60rpx;
	}

	.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24rpx; .section-title { font-size: 28rpx; font-weight: bold; color: $text-main; position: relative; padding-left: 20rpx; &::before { content: ""; position: absolute; left: 0; top: 8rpx; width: 6rpx; height: 24rpx; background: $primary-gradient; border-radius: 4rpx; } } .cuIcon-delete { color: $text-light; font-size: 32rpx; padding: 10rpx; } }
	
	.trending-tags, .history-tags { 
		display: flex; flex-wrap: wrap; gap: 20rpx; 
		.tag { 
			padding: 12rpx 28rpx; background: rgba($white, 0.9); box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.03); border-radius: 30rpx; font-size: 24rpx; color: $text-sub; 
			&.trending { color: $text-main; border: 1px solid rgba($primary-color, 0.1); }
			.cuIcon-hotfill { color: #ff4d4f; margin-right: 6rpx; }
		}
	}

	.animate-fade-in { animation: fadeIn 0.6s ease-out; }
</style>
