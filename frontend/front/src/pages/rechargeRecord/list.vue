<template>
	<view class="record-container">
		<view class="header-info glass-card animate-fade-in">
			<text class="title">充值明细</text>
			<text class="subtitle">记录每一笔资金变动</text>
		</view>

		<scroll-view scroll-y class="record-scroll" @scrolltolower="loadMore">
			<view class="list" v-if="list.length > 0">
				<view class="record-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index">
					<view class="card-left">
						<view class="icon-box">
							<text class="cuIcon-recharge"></text>
						</view>
						<view class="info-content">
							<text class="recharge-type">余额充值</text>
							<text class="recharge-time">{{ item.insertTime }}</text>
							<text class="recharge-uuid">订单号: {{ item.rechargeRecordUuidNumber }}</text>
						</view>
					</view>
					<view class="card-right">
						<text class="amount">+{{ item.rechargeMoney }}</text>
						<text class="status">交易成功</text>
					</view>
				</view>
			</view>
			<view class="empty-state" v-else>
				<image src="/static/logo.png" mode="aspectFit" class="empty-img" />
				<text>暂无充值记录</text>
			</view>
			
			<view class="load-status" v-if="list.length > 0">
				<text>{{ hasMore ? '加载中...' : '已经到底啦~' }}</text>
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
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
		
		try {
			const res = await proxy.$http({
				url: '/rechargeRecord/page',
				data: { 
					page: page.value, 
					limit: 10,
					orderBy: 'id'
				}
			})
			
			if (res && res.code === 0) {
				list.value = [...list.value, ...res.data.list]
				hasMore.value = list.value.length < res.data.total
				page.value++
			}
		} catch (err) {
			console.error('获取记录失败:', err)
		}
	}

	const loadMore = () => {
		if (hasMore.value) fetchList()
	}

	onShow(() => {
		fetchList(true)
	})
</script>

<style lang="scss">
	.record-container {
		height: 100vh; background: $bg-color; display: flex; flex-direction: column; padding: 20rpx 0;
	}

	.header-info {
		margin: 20rpx 30rpx 40rpx; padding: 40rpx; display: flex; flex-direction: column; gap: 8rpx;
		.title { font-size: 36rpx; font-weight: bold; color: $text-main; }
		.subtitle { font-size: 24rpx; color: $text-light; }
	}

	.record-scroll { flex: 1; }

	.list { padding: 0 30rpx; display: flex; flex-direction: column; gap: 24rpx; }

	.record-card {
		display: flex; justify-content: space-between; align-items: center; padding: 30rpx; background: $white;
		.card-left {
			display: flex; align-items: center; gap: 24rpx;
			.icon-box {
				width: 80rpx; height: 80rpx; background: rgba($primary-color, 0.1); border-radius: 40rpx; display: flex; align-items: center; justify-content: center;
				.cuIcon-recharge { font-size: 40rpx; color: $primary-color; }
			}
			.info-content {
				display: flex; flex-direction: column; gap: 4rpx;
				.recharge-type { font-size: 28rpx; font-weight: bold; color: $text-main; }
				.recharge-time { font-size: 22rpx; color: $text-light; }
				.recharge-uuid { font-size: 20rpx; color: $text-light; margin-top: 4rpx; }
			}
		}
		.card-right {
			display: flex; flex-direction: column; align-items: flex-end; gap: 4rpx;
			.amount { font-size: 32rpx; font-weight: bold; color: $primary-color; }
			.status { font-size: 22rpx; color: #67C23A; }
		}
	}

	.empty-state { padding-top: 200rpx; display: flex; flex-direction: column; align-items: center; color: $text-light; font-size: 28rpx; .empty-img { width: 200rpx; height: 200rpx; opacity: 0.2; margin-bottom: 20rpx; } }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 24rpx; color: $text-light; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
