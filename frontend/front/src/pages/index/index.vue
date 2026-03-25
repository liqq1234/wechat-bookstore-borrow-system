<template>
	<view class="home-container">
		<!-- 自定义标题栏 -->
		<view class="nav-bar">
			<view class="search-box glass-card" @click="goToSearch">
				<text class="cuIcon-search"></text>
				<text class="search-placeholder">搜索您想找的图书...</text>
			</view>
			<view class="scan-btn" @click="handleScan">
				<text class="cuIcon-scan"></text>
			</view>
		</view>

		<scroll-view scroll-y class="content-scroll" @scrolltolower="loadMore">
			<!-- 轮播图/公告 -->
			<swiper class="banner-swiper" circular autoplay interval="3000" indicator-dots indicator-color="rgba(255,255,255,0.4)" indicator-active-color="#FFFFFF">
				<swiper-item v-for="(item, index) in banners" :key="index" @click="onBannerTap(item)">
					<image :src="formatImage(item.newsPhoto)" mode="aspectFill" class="banner-img" />
					<view class="banner-mask">
						<text class="banner-title">{{ item.newsName }}</text>
					</view>
				</swiper-item>
			</swiper>

			<!-- 分类金刚区 -->
			<view class="category-grid">
				<view class="category-item" v-for="(item, index) in categories" :key="index" @click="onCategoryTap(item)">
					<view class="category-icon glass-card">
						<image :src="item.iconPath" mode="aspectFit" class="nav-icon-img" />
					</view>
					<text class="category-name">{{ item.name }}</text>
				</view>
			</view>

			<!-- 图书列表 -->
			<view class="section-header">
				<text class="section-title">图书推荐</text>
				<text class="section-more" @click="goToList">查看全部</text>
			</view>

			<view class="book-list">
				<view class="book-card glass-card animate-fade-in" v-for="(item, index) in books" :key="index" @click="goToDetail(item.id)">
					<smart-cover :src="formatImage(item.tushuPhoto)" :title="item.tushuName" class="book-cover" />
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
			
			<view class="load-status" v-if="books.length > 0">
				<text>{{ hasMore ? '加载中...' : '已经到底啦~' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const banners = ref([])
	const books = ref([])
	const categories = ref([
		{ name: '馆藏查询', iconPath: '/static/nav/search.png', path: '/pages/search/search' },
		{ name: '图书分类', iconPath: '/static/nav/category.png', path: '/pages/category/category' },
		{ name: '书友圈', iconPath: '/static/nav/forum.png', path: '/pages/forum/list' },
		{ name: '公告通知', iconPath: '/static/nav/notice.png', path: '/pages/news/list' }
	])
	
	const page = ref(1)
	const hasMore = ref(true)

	const formatImage = (path) => {
		if (!path) return ''
		const realPath = path.split(',')[0]
		if (realPath.indexOf('http') === 0) return realPath
		return proxy.$baseUrl + realPath
	}

	const fetchData = async () => {
		// 获取公告作为轮播图
		const newsRes = await proxy.$http({
			url: '/news/list',
			data: { page: 1, limit: 5 }
		})
		banners.value = newsRes.data.list

		// 获取图书列表
		loadBooks()
	}

	const loadBooks = async () => {
		if (!hasMore.value) return
		const res = await proxy.$http({
			url: '/tushu/list',
			data: { page: page.value, limit: 10 }
		})
		books.value = [...books.value, ...res.data.list]
		hasMore.value = books.value.length < res.data.total
		page.value++
	}

	const loadMore = () => {
		loadBooks()
	}

	const handleScan = () => {
		uni.scanCode({
			success: (res) => {
				// 假设码内容是图书ID或ISBN，后端支持根据这些查询
				uni.navigateTo({ url: `/pages/tushu/detail?code=${res.result}` })
			}
		})
	}

	const goToSearch = () => uni.navigateTo({ url: '/pages/search/search' })
	const goToList = () => uni.navigateTo({ url: '/pages/category/category' })
	const goToDetail = (id) => uni.navigateTo({ url: `/pages/tushu/detail?id=${id}` })
	
	const onCategoryTap = (item) => {
		console.log('Jump to:', item.path)
		if (item.path) {
			uni.navigateTo({ url: item.path })
		}
	}

	const onBannerTap = (item) => {
		uni.navigateTo({ url: `/pages/news/detail?id=${item.id}` })
	}

	const onMountedHook = () => {
		console.log('Index Page Mounted')
		fetchData().catch(err => {
			console.error('FetchData Error:', err)
		})
	}
	
	onMounted(onMountedHook)
</script>

<style lang="scss">
	.home-container {
		height: 100vh;
		display: flex;
		flex-direction: column;
		background: $bg-color;
	}

	.nav-bar {
		padding: calc(var(--status-bar-height) + 20rpx) 30rpx 20rpx;
		display: flex;
		align-items: center;
		gap: 20px;
		background: $white;
		z-index: 100;
	}

	.search-box {
		flex: 1;
		height: 72rpx;
		display: flex;
		align-items: center;
		padding: 0 30rpx;
		gap: 12rpx;
		background: rgba($bg-color, 0.6);
		border-radius: 36rpx;
		
		.cuIcon-search {
			font-size: 32rpx;
			color: $text-light;
		}
		
		.search-placeholder {
			font-size: 26rpx;
			color: $text-light;
		}
	}

	.scan-btn {
		font-size: 44rpx;
		color: $text-main;
	}

	.content-scroll {
		flex: 1;
	}

	.banner-swiper {
		height: 380rpx;
		margin: 20rpx 30rpx;
		border-radius: $radius-lg;
		overflow: hidden;
		box-shadow: 0 12rpx 32rpx rgba(0,0,0,0.1);
	}

	.banner-img {
		width: 100%;
		height: 100%;
	}

	.banner-mask {
		position: absolute;
		bottom: 0;
		left: 0;
		right: 0;
		padding: 40rpx 30rpx 20rpx;
		background: linear-gradient(to top, rgba(0,0,0,0.6), transparent);
		
		.banner-title {
			color: $white;
			font-size: 30rpx;
			font-weight: 500;
		}
	}

	.category-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		padding: 40rpx 30rpx;
		gap: 20rpx;
	}

	.category-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 16rpx;
		
		.category-icon {
			width: 100rpx;
			height: 100rpx;
			@include flex-center;
			border-radius: 30rpx;
			
			.nav-icon-img {
				width: 64rpx;
				height: 64rpx;
			}
		}
		
		.category-name {
			font-size: 24rpx;
			color: $text-sub;
		}
	}

	.section-header {
		padding: 20rpx 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		
		.section-title {
			font-size: 34rpx;
			font-weight: bold;
			color: $text-main;
		}
		
		.section-more {
			font-size: 26rpx;
			color: $text-light;
		}
	}

	.book-list {
		padding: 0 30rpx 40rpx;
		display: flex;
		flex-direction: column;
		gap: 30rpx;
	}

	.book-card {
		display: flex;
		padding: 20rpx;
		gap: 24rpx;
		background: $white;
		
		.book-cover {
			width: 160rpx;
			height: 220rpx;
			border-radius: $radius-sm;
			flex-shrink: 0;
		}
		
		.book-info {
			flex: 1;
			display: flex;
			flex-direction: column;
			justify-content: space-between;
			padding: 4rpx 0;
		}
		
		.book-name {
			font-size: 30rpx;
			font-weight: bold;
			color: $text-main;
			line-height: 1.4;
		}
		
		.book-author {
			font-size: 24rpx;
			color: $text-light;
		}
		
		.book-footer {
			display: flex;
			align-items: center;
			justify-content: space-between;
		}
		
		.book-tag {
			font-size: 20rpx;
			color: $primary-color;
			background: rgba($primary-color, 0.1);
			padding: 4rpx 12rpx;
			border-radius: 8rpx;
		}
		
		.book-price {
			font-size: 28rpx;
			font-weight: bold;
			color: $red;
		}
	}

	.load-status {
		text-align: center;
		padding: 40rpx 0;
		font-size: 24rpx;
		color: $text-light;
	}
</style>
