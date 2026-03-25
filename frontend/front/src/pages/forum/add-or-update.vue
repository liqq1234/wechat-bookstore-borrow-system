<template>
	<view class="add-container">
		<view class="form-card glass-card animate-fade-in">
			<view class="input-group">
				<text class="label">话题标题</text>
				<input class="input" v-model="form.forumName" placeholder="给您的话题起个吸引人的标题吧" />
			</view>
			
			<view class="input-group">
				<text class="label">正文内容</text>
				<textarea class="content-area" v-model="form.forumContent" placeholder="尽情分享您的阅读见解..."></textarea>
			</view>
			
			<button class="submit-btn" :loading="loading" @click="handleSubmit">立即发布</button>
		</view>
		
		<view class="guide-section">
			<text class="guide-title">发布规范</text>
			<text class="guide-text">1. 支持分享书评、求书推荐、借阅攻略等内容。</text>
			<text class="guide-text">2. 请遵守社区文明准则，严禁发布违规及骚扰信息。</text>
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { getCurrentInstance } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	
	const { proxy } = getCurrentInstance()
	const loading = ref(false)
	const form = reactive({
		id: '',
		forumName: '',
		forumContent: '',
		parentId: 0
	})

	onLoad((options) => {
		if (options.id) {
			form.id = options.id
			fetchDetail()
		}
	})

	const fetchDetail = async () => {
		const res = await proxy.$http({ url: `/forum/info/${form.id}` })
		Object.assign(form, res.data)
	}

	const handleSubmit = async () => {
		if (!form.forumName || !form.forumContent) {
			return uni.showToast({ title: '标题和内容不能为空', icon: 'none' })
		}

		loading.value = true
		try {
			const url = form.id ? '/forum/update' : '/forum/add'
			const userId = uni.getStorageSync('userId')
			
			await proxy.$http({
				url: url,
				method: 'POST',
				data: { ...form, yonghuId: userId }
			})
			
			uni.showToast({ title: '发布成功', icon: 'success' })
			setTimeout(() => uni.navigateBack(), 1000)
		} catch (e) {
		} finally {
			loading.value = false
		}
	}
</script>

<style lang="scss">
	.add-container { min-height: 100vh; background: $bg-color; padding: 40rpx; }
	.form-card { padding: 50rpx 40rpx; }
	.input-group { margin-bottom: 40rpx; .label { font-size: 24rpx; color: $text-light; margin-bottom: 12rpx; display: block; } .input { height: 88rpx; border-bottom: 2rpx solid $border-color; font-size: 32rpx; color: $text-main; } }
	.content-area { width: 100%; height: 360rpx; background: rgba($bg-color, 0.5); padding: 24rpx; border-radius: $radius-sm; font-size: 30rpx; line-height: 1.6; }
	.submit-btn { margin-top: 60rpx; height: 100rpx; line-height: 100rpx; background: $primary-gradient; color: $white; border-radius: 50rpx; font-size: 32rpx; font-weight: bold; box-shadow: 0 10rpx 40rpx rgba($primary-color, 0.3); border: none; }
	.guide-section { margin-top: 60rpx; padding: 0 20rpx; .guide-title { font-size: 26rpx; color: $text-sub; margin-bottom: 16rpx; display: block; } .guide-text { font-size: 22rpx; color: $text-light; line-height: 1.8; display: block; } }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
