<template>
	<view class="category-container">
		<!-- 左侧分类栏 -->
		<scroll-view scroll-y class="sidebar-scroll glass-card">
			<view v-for="(item, index) in categories" :key="index" :class="['sidebar-item', activeCategory === index ? 'active' : '']" @click="changeCategory(index)">
				<text>{{ item.indexName }}</text>
				<view class="active-indicator" v-if="activeCategory === index"></view>
			</view>
		</scroll-view>

		<!-- 右侧内容区 -->
		<scroll-view scroll-y class="content-scroll" @scrolltolower="loadMore">
			<view class="category-header animate-fade-in">
				<text class="header-title">{{ categories[activeCategory]?.indexName || '图书分类' }}</text>
			</view>
			
			<view class="book-list" v-if="list.length > 0">
				<view class="book-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index" @click="goToDetail(item.id)">
					<smart-cover :src="item.tushuPhoto ? item.tushuPhoto.split(',')[0] : ''" :title="item.tushuName" class="book-cover" />
					<view class="book-info">
						<text class="book-name">{{ item.tushuName }}</text>
						<text class="book-author">作者：{{ item.tushuZuozhe || '未知' }}</text>
						<view class="book-footer">
							<text class="book-price">积分：{{ parseInt(item.tushuNewMoney) || '0' }}分</text>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-state" v-else>
				<text>暂无相关图书</text>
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
	const categories = ref([])
	const activeCategory = ref(0)
	const list = ref([])
	const page = ref(1)
	const hasMore = ref(true)

	const fetchCategories = async () => {
		// 动态获取字典中的图书类型
		const res = await proxy.$http({
			url: '/dictionary/page',
			data: { page: 1, limit: 100, dicCode: 'tushu_types' }
		})
		categories.value = res.data.list
		if (categories.value.length > 0) {
			fetchBooks(true)
		}
	}

	const fetchBooks = async (reset = false) => {
		if (reset) {
			page.value = 1
			list.value = []
			hasMore.value = true
		}
		
		const res = await proxy.$http({
			url: '/tushu/list',
			data: { 
				page: page.value, 
				limit: 10,
				tushuTypes: categories.value[activeCategory.value].codeIndex
			}
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const changeCategory = (index) => {
		activeCategory.value = index
		fetchBooks(true)
	}

	const loadMore = () => {
		if (hasMore.value) fetchBooks()
	}

	const goToDetail = (id) => uni.navigateTo({ url: `/pages/tushu/detail?id=${id}` })

	onMounted(fetchCategories)
</script>

<style lang="scss">
	.category-container { height: 100vh; background: $bg-color; display: flex; overflow: hidden; }
	
	.sidebar-scroll {
		width: 180rpx; height: 100vh; background: $white; border-radius: 0;
		.sidebar-item {
			height: 110rpx; @include flex-center; font-size: 26rpx; color: $text-sub; position: relative;
			&.active { color: $primary-color; font-weight: bold; background: rgba($primary-color, 0.05); }
			.active-indicator { position: absolute; left: 0; top: 35rpx; width: 8rpx; height: 40rpx; background: $primary-gradient; border-radius: 0 4rpx 4rpx 0; }
		}
	}

	.content-scroll { flex: 1; height: 100vh; }
	.category-header { padding: 40rpx 30rpx 40rpx; .header-title { font-size: 34rpx; font-weight: bold; color: $text-main; } }

	.book-list { padding: 0 30rpx 40rpx; display: grid; grid-template-columns: repeat(2, 1fr); gap: 20rpx; }
	
	.book-card {
		padding: 16rpx; background: $white; display: flex; flex-direction: column; gap: 12rpx;
		.book-cover { width: 100%; height: 260rpx; border-radius: $radius-sm; }
		.book-info { display: flex; flex-direction: column; gap: 6rpx; }
		.book-name { font-size: 26rpx; font-weight: bold; color: $text-main; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
		.book-author { font-size: 20rpx; color: $text-light; }
		.book-price { font-size: 24rpx; color: $red; font-weight: bold; }
	}

	.empty-state { padding-top: 200rpx; text-align: center; color: $text-light; font-size: 26rpx; }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 22rpx; color: $text-light; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
