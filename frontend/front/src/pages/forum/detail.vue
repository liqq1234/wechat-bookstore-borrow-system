<template>
	<view class="forum-detail-container">
		<scroll-view scroll-y class="detail-scroll">
			<!-- 主贴内容 -->
			<view class="main-post glass-card animate-fade-in">
				<view class="post-header">
					<image :src="post.yonghuPhoto || '/static/logo.png'" class="avatar" />
					<view class="author-info">
						<text class="username">{{ post.yonghuName }}</text>
						<text class="time">{{ post.insertTime }}</text>
					</view>
				</view>
				<view class="post-content">
					<text class="post-title">{{ post.forumName }}</text>
					<text class="post-text">{{ post.forumContent }}</text>
				</view>
			</view>

			<!-- 评价/回复列表 -->
			<view class="replies-section glass-card">
				<view class="section-header">
					<text class="section-title">全部回帖</text>
					<text class="count">{{ replies.length }}</text>
				</view>
				
				<view class="reply-list" v-if="replies.length > 0">
					<view class="reply-item" v-for="(item, index) in replies" :key="index">
						<view class="reply-header">
							<image :src="item.yonghuPhoto || '/static/logo.png'" class="mini-avatar" />
							<view class="reply-author">
								<text class="reply-name">{{ item.yonghuName }}</text>
								<text class="reply-time">{{ item.insertTime }}</text>
							</view>
						</view>
						<text class="reply-text">{{ item.forumContent }}</text>
					</view>
				</view>
				<view class="empty-replies" v-else>暂无回帖，快来发表您的见解吧~</view>
			</view>
			
			<view class="bottom-padding"></view>
		</scroll-view>

		<!-- 底部回复栏 -->
		<view class="reply-bar glass-card">
			<input class="reply-input" v-model="replyText" placeholder="回个帖支持一下..." placeholder-class="placeholder" />
			<button class="send-btn" @click="submitReply">发送</button>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const postId = ref(null)
	const post = ref({})
	const replies = ref([])
	const replyText = ref('')

	onLoad((options) => {
		postId.value = options.id
		fetchPostDetail()
		fetchReplies()
	})

	const fetchPostDetail = async () => {
		const res = await proxy.$http({ url: `/forum/info/${postId.value}` })
		post.value = res.data
	}

	const fetchReplies = async () => {
		const res = await proxy.$http({ url: '/forum/list', data: { parentId: postId.value, limit: 100 } })
		replies.value = res.data.list
	}

	const submitReply = async () => {
		const userId = uni.getStorageSync('userId')
		if (!userId) return uni.navigateTo({ url: '/pages/login/login' })
		if (!replyText.value) return uni.showToast({ title: '请输入回帖内容', icon: 'none' })

		await proxy.$http({
			url: '/forum/add',
			method: 'POST',
			data: { 
				parentId: postId.value, 
				yonghuId: userId, 
				forumContent: replyText.value,
				forumName: '回复：' + post.value.forumName
			}
		})
		replyText.value = ''
		uni.showToast({ title: '回帖成功', icon: 'success' })
		fetchReplies()
	}
</script>

<style lang="scss">
	.forum-detail-container { height: 100vh; background: $bg-color; display: flex; flex-direction: column; }
	.detail-scroll { flex: 1; }
	.main-post { margin: 30rpx; padding: 40rpx; background: $white; }
	.post-header { display: flex; align-items: center; gap: 24rpx; margin-bottom: 30rpx; .avatar { width: 90rpx; height: 90rpx; border-radius: 45rpx; } .author-info { display: flex; flex-direction: column; .username { font-size: 30rpx; font-weight: bold; color: $text-main; } .time { font-size: 22rpx; color: $text-light; } } }
	.post-content { .post-title { font-size: 34rpx; font-weight: bold; color: $text-main; margin-bottom: 20rpx; display: block; } .post-text { font-size: 30rpx; color: $text-sub; line-height: 1.8; } }
	.replies-section { margin: 0 30rpx; padding: 30rpx; .section-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 40rpx; .section-title { font-size: 30rpx; font-weight: bold; color: $text-main; } .count { font-size: 24rpx; color: $text-light; background: rgba($text-light, 0.1); padding: 2rpx 12rpx; border-radius: 20rpx; } } }
	.reply-item { margin-bottom: 40rpx; padding-bottom: 30rpx; border-bottom: 1px solid $border-color; &:last-child { border-bottom: none; margin-bottom: 0; } .reply-header { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; .mini-avatar { width: 50rpx; height: 50rpx; border-radius: 25rpx; } .reply-author { display: flex; flex-direction: column; .reply-name { font-size: 26rpx; font-weight: 500; color: $text-main; } .reply-time { font-size: 20rpx; color: $text-light; } } } .reply-text { font-size: 28rpx; color: $text-sub; margin-left: 66rpx; } }
	.reply-bar { position: fixed; bottom: 40rpx; left: 30rpx; right: 30rpx; height: 100rpx; display: flex; align-items: center; padding: 0 30rpx; gap: 20rpx; z-index: 100; .reply-input { flex: 1; height: 72rpx; background: rgba($bg-color, 0.6); padding: 0 30rpx; border-radius: 36rpx; font-size: 28rpx; } .send-btn { height: 72rpx; line-height: 72rpx; background: $primary-gradient; color: $white; border-radius: 36rpx; font-size: 26rpx; width: 120rpx; padding: 0; border: none; } }
	.bottom-padding { height: 180rpx; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
