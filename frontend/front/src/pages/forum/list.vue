<template>
	<view class="forum-container">
		<scroll-view scroll-y class="forum-scroll" @scrolltolower="loadMore">
			<!-- 顶部发布入口 -->
			<view class="post-entry glass-card animate-fade-in" @click="goToAdd">
				<image :src="user.yonghuPhoto || '/static/logo.png'" class="mini-avatar" />
				<text class="entry-placeholder">分享您的阅读感悟...</text>
				<text class="cuIcon-edit"></text>
			</view>

			<view class="list" v-if="list.length > 0">
				<view class="forum-card glass-card animate-fade-in" v-for="(item, index) in list" :key="index" @click="goToDetail(item.id)">
					<view class="card-header">
						<image :src="item.yonghuPhoto || '/static/logo.png'" class="avatar" />
						<view class="author-info">
							<text class="username">{{ item.yonghuName }}</text>
							<text class="time">{{ item.insertTime }}</text>
						</view>
					</view>
					<view class="card-content">
						<text class="forum-title">{{ item.forumName }}</text>
						<text class="forum-text">{{ item.forumContent }}</text>
					</view>
				</view>
			</view>
			
			<view class="load-status" v-if="list.length > 0">
				<text>{{ hasMore ? '加载中...' : '已经到底啦~' }}</text>
			</view>
		</scroll-view>
		
		<!-- 悬浮发布按钮 -->
		<view class="fab-btn" @click="goToAdd">
			<text class="cuIcon-add"></text>
		</view>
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
	const user = ref({})

	const fetchList = async (reset = false) => {
		if (reset) {
			page.value = 1
			list.value = []
			hasMore.value = true
		}
		
		const res = await proxy.$http({
			url: '/forum/list',
			data: { page: page.value, limit: 10, parentId: 0 } // 只看主贴
		})
		
		list.value = [...list.value, ...res.data.list]
		hasMore.value = list.value.length < res.data.total
		page.value++
	}

	const fetchUser = async () => {
		const res = await proxy.$http({ url: '/yonghu/session' })
		user.value = res.data
	}

	const goToAdd = () => uni.navigateTo({ url: '/pages/forum/add-or-update' })
	const goToDetail = (id) => uni.navigateTo({ url: `/pages/forum/detail?id=${id}` })

	const loadMore = () => {
		if (hasMore.value) fetchList()
	}

	onShow(() => {
		fetchList(true)
		fetchUser()
	})
</script>

<style lang="scss">
	.forum-container { min-height: 100vh; background: $bg-color; padding: 20rpx 0; position: relative; }
	.forum-scroll { height: 100vh; }
	.post-entry {
		margin: 0 30rpx 30rpx; padding: 20rpx 30rpx; display: flex; align-items: center; gap: 20rpx;
		.mini-avatar { width: 64rpx; height: 64rpx; border-radius: 32rpx; }
		.entry-placeholder { flex: 1; font-size: 26rpx; color: $text-light; }
		.cuIcon-edit { font-size: 32rpx; color: $primary-color; }
	}
	.list { padding: 0 30rpx; display: flex; flex-direction: column; gap: 30rpx; }
	.forum-card {
		padding: 30rpx; background: $white;
		.card-header { display: flex; align-items: center; gap: 20rpx; margin-bottom: 20rpx; .avatar { width: 80rpx; height: 80rpx; border-radius: 40rpx; } .author-info { display: flex; flex-direction: column; .username { font-size: 28rpx; font-weight: bold; color: $text-main; } .time { font-size: 22rpx; color: $text-light; } } }
		.card-content { .forum-title { font-size: 32rpx; font-weight: bold; color: $text-main; margin-bottom: 12rpx; display: block; } .forum-text { font-size: 28rpx; color: $text-sub; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 3; overflow: hidden; line-height: 1.6; } }
	}
	.fab-btn { position: fixed; bottom: 60rpx; right: 40rpx; width: 100rpx; height: 100rpx; background: $primary-gradient; border-radius: 50rpx; @include flex-center; color: $white; font-size: 44rpx; box-shadow: 0 10rpx 30rpx rgba($primary-color, 0.4); z-index: 99; }
	.load-status { text-align: center; padding: 40rpx 0; font-size: 24rpx; color: $text-light; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
