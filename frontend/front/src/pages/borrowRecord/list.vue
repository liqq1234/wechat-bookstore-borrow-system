<template>
	<view class="record-container">
		<!-- 状态切换 Tab -->
		<view class="tab-bar glass-card">
			<view v-for="(tab, index) in tabs" :key="index" :class="['tab-item', currentTab === index ? 'active' : '']" @click="changeTab(index)">
				<text>{{ tab }}</text>
				<view class="active-line" v-if="currentTab === index"></view>
			</view>
		</view>

		<scroll-view scroll-y class="record-scroll" @scrolltolower="loadMore">
			<view class="list" v-if="list.length > 0">
				<view class="record-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index">
					<smart-cover :src="item.tushuPhoto ? item.tushuPhoto.split(',')[0] : ''" :title="item.tushuName" class="book-cover" />
					<view class="record-info">
						<view class="info-top">
							<text class="book-name">{{ item.tushuName }}</text>
							<text :class="['status-tag', getStatusClass(item.borrowStatusTypes)]">{{ item.borrowStatusValue }}</text>
						</view>
						<view class="info-mid">
							<text class="author">作者: {{ item.tushuZuozhe || '未知' }}</text>
							<text class="date-label">借阅时间: {{ formatDate(item.borrowTime) }}</text>
							<text class="date-label">应还时间: {{ formatDate(item.dueTime) }}</text>
						</view>
						<view class="info-bottom" v-if="item.borrowStatusTypes === 1 || item.borrowStatusTypes === 3">
							<view class="action-btns">
								<button class="mini-btn renew-btn" @click="handleRenew(item.id)">一键续借</button>
								<button class="mini-btn return-btn" @click="handleReturn(item.id)">归还图书</button>
							</view>
						</view>
					</view>
				</view>
			</view>
			<view class="empty-state" v-else>
				<image src="/static/logo.png" mode="aspectFit" class="empty-img" />
				<text>暂无相关记录</text>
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
	const tabs = ['全部', '借阅中', '已归还', '已逾期']
	const currentTab = ref(0)
	const list = ref([])
	const page = ref(1)
	const hasMore = ref(true)

	const fetchList = async (reset = false) => {
		if (reset) {
			page.value = 1
			list.value = []
			hasMore.value = true
		}
		
		let status = null
		if (currentTab.value === 1) status = 1 // 借阅中
		if (currentTab.value === 2) status = 2 // 已归还
		if (currentTab.value === 3) status = 3 // 已逾期

		const res = await proxy.$http({
			url: '/borrowRecord/page',
			data: { 
				page: page.value, 
				limit: 10,
				borrowStatusTypes: status
			}
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const changeTab = (index) => {
		currentTab.value = index
		fetchList(true)
	}

	const loadMore = () => {
		if (hasMore.value) fetchList()
	}

	const formatDate = (dateStr) => {
		if (!dateStr) return '-'
		return dateStr.split(' ')[0]
	}

	const getStatusClass = (status) => {
		const map = { 1: 'status-borrowing', 2: 'status-returned', 3: 'status-overdue' }
		return map[status] || ''
	}

	const handleRenew = async (id) => {
		uni.showModal({
			title: '提示',
			content: '确定要续借此书吗？(顺延30天)',
			success: async (res) => {
				if (res.confirm) {
					await proxy.$http({ url: '/borrowRecord/renew', method: 'POST', data: { id } })
					uni.showToast({ title: '续借成功' })
					fetchList(true)
				}
			}
		})
	}

	const handleReturn = async (id) => {
		uni.showModal({
			title: '提示',
			content: '确定要归还此书吗？',
			success: async (res) => {
				if (res.confirm) {
					await proxy.$http({ url: '/borrowRecord/return', method: 'POST', data: { id } })
					uni.showToast({ title: '归还成功' })
					fetchList(true)
				}
			}
		})
	}

	onShow(() => {
		fetchList(true)
	})
</script>

<style lang="scss">
	.record-container {
		height: 100vh; background: $bg-color; display: flex; flex-direction: column; padding: 20rpx 0;
	}

	.tab-bar {
		margin: 0 30rpx 30rpx; height: 100rpx; display: flex; align-items: center; justify-content: space-around;
		.tab-item {
			position: relative; height: 100%; display: flex; align-items: center; font-size: 28rpx; color: $text-sub;
			&.active { color: $primary-color; font-weight: bold; }
			.active-line { position: absolute; bottom: 10rpx; left: 50%; transform: translateX(-50%); width: 40rpx; height: 6rpx; background: $primary-gradient; border-radius: 3rpx; }
		}
	}

	.record-scroll { flex: 1; }

	.list { padding: 0 30rpx; display: flex; flex-direction: column; gap: 30rpx; }

	.record-card {
		display: flex; padding: 24rpx; gap: 24rpx; background: $white;
		.book-cover { width: 140rpx; height: 190rpx; border-radius: $radius-sm; flex-shrink: 0; }
		.record-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
		.info-top { display: flex; align-items: center; justify-content: space-between; .book-name { font-size: 28rpx; font-weight: bold; color: $text-main; } }
		.status-tag { font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx; }
		.status-borrowing { color: $primary-color; background: rgba($primary-color, 0.1); }
		.status-returned { color: $text-light; background: rgba($text-light, 0.1); }
		.status-overdue { color: $red; background: rgba($red, 0.1); }
		.info-mid { display: flex; flex-direction: column; gap: 6rpx; .date-label { font-size: 22rpx; color: $text-light; } }
		.action-btns { display: flex; gap: 16rpx; margin-top: 20rpx; justify-content: flex-end; flex-wrap: wrap; }
		.mini-btn { margin: 0; min-width: 140rpx; height: 50rpx; line-height: 50rpx; font-size: 22rpx; padding: 0 20rpx; border-radius: 25rpx; border: none; white-space: nowrap; }
		.renew-btn { background: rgba($primary-color, 0.08); color: $primary-color; }
		.return-btn { background: $primary-gradient; color: $white; box-shadow: 0 4rpx 12rpx rgba($primary-color, 0.2); }
	}

	.empty-state { padding-top: 200rpx; display: flex; flex-direction: column; align-items: center; color: $text-light; font-size: 28rpx; .empty-img { width: 200rpx; height: 200rpx; opacity: 0.2; margin-bottom: 20rpx; } }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 24rpx; color: $text-light; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
