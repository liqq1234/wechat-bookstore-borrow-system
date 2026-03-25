<template>
	<view class="detail-container">
		<!-- 自定义返回按钮 -->
		<view class="custom-back-btn glass-card" @click="goBack">
			<text class="back-arrow">‹</text>
		</view>

		<!-- 顶部背景模糊封面 -->
		<view class="detail-header">
			<image :src="book.tushuPhoto ? book.tushuPhoto.split(',')[0] : '/static/logo.png'" mode="aspectFill" class="header-bg" />
			<view class="header-content glass-card animate-fade-in">
				<smart-cover :src="book.tushuPhoto ? book.tushuPhoto.split(',')[0] : ''" :title="book.tushuName" class="book-cover" />
				<view class="book-main-info">
					<text class="title">{{ book.tushuName }}</text>
					<text class="author">{{ book.tushuZuozhe || '未知作者' }}</text>
					<view class="price-row">
						<text class="price">借阅所需：{{ parseInt(book.tushuNewMoney) || 0 }} 积分</text>
						<text class="stock">库存: {{ book.tushuKucunNumber || 0 }}</text>
					</view>
					<view class="user-points-tip" v-if="user.id">
						<text class="cuIcon-coin"></text>
						<text>当前分值: {{ user.yonghuPoints || 0 }}</text>
					</view>
				</view>
			</view>
		</view>

		<scroll-view scroll-y class="detail-content">
			<!-- 简介 -->
			<view class="section glass-card">
				<view class="section-title">图书简介</view>
				<view class="section-body">
					<rich-text :nodes="book.tushuContent || '暂无简介'"></rich-text>
				</view>
			</view>

			<!-- 留言板 -->
			<view class="section glass-card">
				<view class="section-header">
					<text class="section-title">书友热评</text>
					<text class="comment-count">{{ comments.length }} 条</text>
				</view>
				<view class="comment-input-box">
					<textarea class="comment-area" v-model="commentText" placeholder="分享您的阅读心得..." placeholder-class="placeholder"></textarea>
					<button class="submit-btn" @click="submitComment">发表评论</button>
				</view>
				<view class="comment-list" v-if="comments.length > 0">
					<view class="comment-item" v-for="(item, index) in comments" :key="index">
						<view class="user-info">
							<image :src="item.yonghuPhoto || '/static/logo.png'" class="avatar" />
							<view class="name-date">
								<text class="username">{{ item.yonghuName }}</text>
								<text class="date">{{ item.insertTime }}</text>
							</view>
						</view>
						<text class="content">{{ item.tushuLiuyanText }}</text>
						<view class="reply-box" v-if="item.replyText">
							<text class="reply-label">馆长回复：</text>
							<text class="reply-content">{{ item.replyText }}</text>
						</view>
					</view>
				</view>
				<view class="empty-comment" v-else>暂时没有评论，快来抢沙发吧~</view>
			</view>
			
			<view class="bottom-padding"></view>
		</scroll-view>

		<!-- 底部操作栏 -->
		<view class="action-bar glass-card">
			<view class="action-icon-btn" @click="toggleCollect">
				<text :class="['cuIcon-favorfill', isCollected ? 'collected' : '']"></text>
				<text>{{ isCollected ? '已收藏' : '收藏' }}</text>
			</view>
				<view class="action-btn borrow-btn" @click="handleBorrow">
					<text>立即借阅</text>
					<text class="cost-tip">({{ parseInt(book.tushuNewMoney) || 0 }}积分)</text>
				</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const bookId = ref(null)
	const book = ref({})
	const user = ref({})
	const comments = ref([])
	const commentText = ref('')
	const isCollected = ref(false)

	const goBack = () => {
		uni.navigateBack({ delta: 1 })
	}

	onLoad((options) => {
		bookId.value = options.id || options.code // 支持扫码进入
		fetchBookDetail()
		fetchComments()
		checkCollection()
		fetchUser()
	})

	const fetchUser = async () => {
		const res = await proxy.$http({ url: '/yonghu/session' })
		user.value = res.data
	}

	const fetchBookDetail = async () => {
		const res = await proxy.$http({
			url: `/tushu/info/${bookId.value}`
		})
		book.value = res.data
	}

	const fetchComments = async () => {
		const res = await proxy.$http({
			url: '/tushuLiuyan/list',
			data: { tushuId: bookId.value, limit: 100 }
		})
		comments.value = res.data.list
	}

	const checkCollection = async () => {
		const userId = uni.getStorageSync('userId')
		if (!userId) return
		const res = await proxy.$http({
			url: '/tushuCollection/list',
			data: { tushuId: bookId.value, yonghuId: userId }
		})
		isCollected.value = res.data.list.length > 0
	}

	const toggleCollect = async () => {
		const userId = uni.getStorageSync('userId')
		if (!userId) return uni.navigateTo({ url: '/pages/login/login' })

		if (isCollected.value) {
			// 取消收藏（后端通常有个根据ID删除，这里假设可以通过 list 找到对应的收藏ID）
			const res = await proxy.$http({
				url: '/tushuCollection/list',
				data: { tushuId: bookId.value, yonghuId: userId }
			})
			if (res.data.list.length > 0) {
				await proxy.$http({ url: '/tushuCollection/delete', method: 'POST', data: [res.data.list[0].id] })
				isCollected.value = false
				uni.showToast({ title: '已取消收藏', icon: 'none' })
			}
		} else {
			await proxy.$http({
				url: '/tushuCollection/add',
				method: 'POST',
				data: { tushuId: bookId.value, yonghuId: userId }
			})
			isCollected.value = true
			uni.showToast({ title: '收藏成功', icon: 'success' })
		}
	}

	const handleBorrow = async () => {
		const userId = uni.getStorageSync('userId')
		if (!userId) return uni.navigateTo({ url: '/pages/login/login' })
		
		if (book.value.tushuKucunNumber <= 0) {
			return uni.showToast({ title: '库存不足', icon: 'none' })
		}

		uni.showLoading({ title: '正在处理...' })
		try {
			// 调用借阅接口
			await proxy.$http({
				url: '/borrowRecord/borrow',
				method: 'POST',
				data: { tushuId: bookId.value, yonghuId: userId }
			})
			uni.showToast({ title: '申请成功！请在还书期前归还', icon: 'success' })
			fetchBookDetail() // 刷新库存
		} catch (e) {
			// 错误信息在 request.js 已处理提示
		} finally {
			uni.hideLoading()
		}
	}

	const submitComment = async () => {
		const userId = uni.getStorageSync('userId')
		if (!userId) return uni.navigateTo({ url: '/pages/login/login' })
		if (!commentText.value) return uni.showToast({ title: '请输入评论内容', icon: 'none' })

		await proxy.$http({
			url: '/tushuLiuyan/add',
			method: 'POST',
			data: { tushuId: bookId.value, yonghuId: userId, tushuLiuyanText: commentText.value }
		})
		commentText.value = ''
		uni.showToast({ title: '发表成功', icon: 'success' })
		fetchComments()
	}
</script>

<style lang="scss">
	.detail-container {
		height: 100vh;
		background: $bg-color;
		display: flex;
		flex-direction: column;
	}

	.custom-back-btn {
		position: fixed;
		top: calc(var(--status-bar-height) + 20rpx);
		left: 30rpx;
		width: 72rpx;
		height: 72rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 36rpx;
		z-index: 999;
		background: rgba(0, 0, 0, 0.3);
		backdrop-filter: blur(10px);
		box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.1);
		
		.back-arrow {
			font-size: 56rpx;
			color: #fff;
			margin-top: -8rpx;
			margin-left: -4rpx;
		}
	}

	.detail-header {
		height: 500rpx;
		position: relative;
		padding: 60rpx 40rpx;
		display: flex;
		align-items: flex-end;
	}

	.header-bg {
		position: absolute;
		top: 0; left: 0; right: 0; bottom: 0;
		width: 100%; height: 100%;
		filter: blur(40px) brightness(0.8);
		z-index: 0;
	}

	.header-content {
		position: relative;
		z-index: 1;
		width: 100%;
		display: flex;
		gap: 30rpx;
		padding: 30rpx;
		background: rgba(255, 255, 255, 0.4);
	}

	.book-cover {
		width: 200rpx;
		height: 280rpx;
		border-radius: $radius-md;
		box-shadow: 0 10rpx 30rpx rgba(0,0,0,0.2);
		margin-top: -60rpx;
	}

	.book-main-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
		gap: 12rpx;
		
		.title { font-size: 36rpx; font-weight: bold; color: $white; }
		.author { font-size: 26rpx; color: rgba($white, 0.8); }
		.price-row {
			display: flex; align-items: baseline; gap: 20rpx; margin-top: 10rpx;
			.price { font-size: 40rpx; font-weight: bold; color: $white; }
			.stock { font-size: 22rpx; color: rgba($white, 0.6); }
		}
		.user-points-tip { margin-top: 16rpx; display: flex; align-items: center; gap: 8rpx; font-size: 22rpx; color: #E6A23C; background: rgba(#E6A23C, 0.05); padding: 4rpx 16rpx; border-radius: 20rpx; align-self: flex-start; }
	}

	.detail-content { flex: 1; }

	.section {
		margin: 20rpx 30rpx; padding: 30rpx;
		.section-title { font-size: 32rpx; font-weight: bold; color: $text-main; margin-bottom: 20rpx; border-left: 8rpx solid $primary-color; padding-left: 16rpx; }
		.section-body { font-size: 28rpx; color: $text-sub; line-height: 1.6; }
	}

	.comment-input-box {
		margin-bottom: 40rpx;
		.comment-area { width: 100%; height: 160rpx; background: rgba($bg-color, 0.5); padding: 20rpx; border-radius: $radius-sm; font-size: 26rpx; }
		.submit-btn { margin-top: 20rpx; height: 72rpx; line-height: 72rpx; background: $primary-color; color: $white; border-radius: 36rpx; font-size: 26rpx; width: 200rpx; margin-left: auto; margin-right: 0; }
	}

	.comment-item {
		margin-bottom: 30rpx; padding-bottom: 20rpx; border-bottom: 1px solid $border-color;
		.user-info { display: flex; align-items: center; gap: 16rpx; margin-bottom: 12rpx; }
		.avatar { width: 60rpx; height: 60rpx; border-radius: 30rpx; }
		.username { font-size: 26rpx; font-weight: 500; color: $text-main; }
		.date { font-size: 20rpx; color: $text-light; }
		.content { font-size: 28rpx; color: $text-sub; margin-left: 76rpx; }
	}

	.reply-box { margin-top: 16rpx; margin-left: 76rpx; background: rgba($primary-color, 0.05); padding: 16rpx; border-radius: 8rpx; .reply-label { font-size: 24rpx; color: $primary-color; font-weight: bold; } .reply-content { font-size: 24rpx; color: $text-sub; } }

	.action-bar {
		position: fixed; bottom: 40rpx; left: 40rpx; right: 40rpx;
		height: 120rpx; display: flex; align-items: center; padding: 0 40rpx; gap: 40rpx;
		z-index: 100;
		
		.action-icon-btn {
			display: flex; flex-direction: column; align-items: center; gap: 4rpx; font-size: 22rpx; color: $text-sub;
			.cuIcon-favorfill { font-size: 44rpx; color: $text-light; &.collected { color: $red; } }
		}
		
		.action-btn { flex: 1; height: 88rpx; border-radius: 44rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; font-size: 30rpx; font-weight: bold; border: none; }
		.borrow-btn { background: $primary-gradient; color: $white; line-height: 1.2;
			.cost-tip { font-size: 20rpx; font-weight: normal; opacity: 0.8; }
		}
	}

	.bottom-padding { height: 180rpx; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
