<template>
	<view class="collection-container">
		<scroll-view scroll-y class="collection-scroll" @scrolltolower="loadMore">
			<view class="list" v-if="list.length > 0">
				<view class="collection-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index" @click="goToDetail(item.tushuId)">
					<smart-cover :src="item.tushuPhoto ? item.tushuPhoto.split(',')[0] : ''" :title="item.tushuName" class="book-cover" />
					<view class="collection-info">
						<view class="info-top">
							<text class="book-name">{{ item.tushuName }}</text>
							<view class="delete-btn" @click.stop="handleDelete(item.id)">
								<text class="cuIcon-delete"></text>
							</view>
						</view>
						<view class="info-mid">
							<text class="author">{{ item.tushuZuozhe || '未知作者' }}</text>
							<text class="time">收藏时间: {{ item.insertTime }}</text>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-state" v-else>
				<image src="/static/logo.png" mode="aspectFit" class="empty-img" />
				<text>暂无收藏图书</text>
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
	import { onShow } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const list = ref([])
	const page = ref(1)
	const hasMore = ref(true)

	const fetchList = async (reset = false) => {
		if (reset) {
			page.value = 1
			list.value = []
			hasMore.value = true
		}
		
		const res = await proxy.$http({
			url: '/tushuCollection/list',
			data: { 
				page: page.value, 
				limit: 10,
				yonghuId: uni.getStorageSync('userId')
			}
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const handleDelete = (id) => {
		uni.showModal({
			title: '提示',
			content: '确定要从收藏中移除吗？',
			success: async (res) => {
				if (res.confirm) {
					await proxy.$http({ url: '/tushuCollection/delete', method: 'POST', data: [id] })
					uni.showToast({ title: '已移除' })
					fetchList(true)
				}
			}
		})
	}

	const goToDetail = (id) => {
		uni.navigateTo({ url: `/pages/tushu/detail?id=${id}` })
	}

	const loadMore = () => {
		if (hasMore.value) fetchList()
	}

	onShow(() => {
		fetchList(true)
	})
</script>

<style lang="scss">
	.collection-container { min-height: 100vh; background: $bg-color; padding: 30rpx 0; }
	.collection-scroll { height: 100vh; }
	.list { padding: 0 30rpx; display: flex; flex-direction: column; gap: 30rpx; }
	.collection-card {
		display: flex; padding: 24rpx; gap: 24rpx; background: $white;
		.book-cover { width: 140rpx; height: 190rpx; border-radius: $radius-sm; flex-shrink: 0; }
		.collection-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
		.info-top { display: flex; align-items: flex-start; justify-content: space-between; .book-name { font-size: 28rpx; font-weight: bold; color: $text-main; flex: 1; } .delete-btn { font-size: 32rpx; color: $text-light; padding: 10rpx; } }
		.info-mid { display: flex; flex-direction: column; gap: 8rpx; .author { font-size: 24rpx; color: $text-sub; } .time { font-size: 22rpx; color: $text-light; } }
	}
	.empty-state { padding-top: 200rpx; display: flex; flex-direction: column; align-items: center; color: $text-light; font-size: 28rpx; .empty-img { width: 200rpx; height: 200rpx; opacity: 0.2; margin-bottom: 20rpx; } }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 24rpx; color: $text-light; }
</style>
