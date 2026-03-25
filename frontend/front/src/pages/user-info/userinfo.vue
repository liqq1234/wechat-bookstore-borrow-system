<template>
	<view class="info-container">
		<view class="form-card glass-card animate-fade-in">
			<view class="avatar-upload" @click="chooseAvatar">
				<image :src="form.yonghuPhoto || '/static/logo.png'" class="avatar" />
				<view class="upload-mask">
					<text class="cuIcon-camerafill"></text>
				</view>
			</view>
			
			<view class="input-group">
				<text class="label">姓名</text>
				<input class="input" v-model="form.yonghuName" placeholder="请输入姓名" />
			</view>
			
			<view class="input-group">
				<text class="label">手机号</text>
				<input class="input" v-model="form.yonghuPhone" type="number" placeholder="请输入手机号" />
			</view>
			
			<view class="input-group">
				<text class="label">邮箱</text>
				<input class="input" v-model="form.yonghuEmail" placeholder="请输入邮箱" />
			</view>

			<view class="password-toggle" @click="showPass = !showPass">
				<text class="cuIcon-lock"></text>
				<text>修改登录密码</text>
				<text :class="['cuIcon-' + (showPass ? 'fold' : 'unfold')]"></text>
			</view>
			
			<view v-if="showPass" class="animate-fade-in">
				<view class="input-group">
					<text class="label">新密码</text>
					<input class="input" v-model="form.password" type="password" placeholder="留空则不修改" />
				</view>
			</view>
			
			<button class="save-btn" @click="handleSave">保存修改</button>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const form = ref({
		id: '',
		yonghuName: '',
		yonghuPhone: '',
		yonghuEmail: '',
		yonghuPhoto: '',
		password: ''
	})
	const showPass = ref(false)

	const fetchUser = async () => {
		const res = await proxy.$http({ url: '/yonghu/session' })
		form.value = { ...res.data }
	}

	const chooseAvatar = () => {
		uni.chooseImage({
			count: 1,
			success: (res) => {
				// 实际项目中应上传到后台获取URL，这里简单模拟
				form.value.yonghuPhoto = res.tempFilePaths[0]
			}
		})
	}

	const handleSave = async () => {
		const data = { ...form.value }
		if (!showPass.value || !data.password) {
			delete data.password
		}
		
		await proxy.$http({
			url: '/yonghu/update',
			method: 'POST',
			data: data
		})
		uni.showToast({ title: '保存成功', icon: 'success' })
		setTimeout(() => uni.navigateBack(), 1000)
	}

	onMounted(fetchUser)
</script>

<style lang="scss">
	.info-container { min-height: 100vh; background: $bg-color; padding: 40rpx; }
	.form-card { padding: 60rpx 40rpx; }
	.avatar-upload {
		width: 180rpx; height: 180rpx; margin: 0 auto 60rpx; position: relative; border-radius: 90rpx; overflow: hidden;
		.avatar { width: 100%; height: 100%; }
		.upload-mask { position: absolute; bottom: 0; left: 0; right: 0; height: 60rpx; background: rgba(0,0,0,0.4); @include flex-center; color: $white; font-size: 32rpx; }
	}
	.input-group { margin-bottom: 40rpx; .label { font-size: 24rpx; color: $text-light; margin-bottom: 12rpx; display: block; } .input { height: 88rpx; border-bottom: 1px solid $border-color; font-size: 30rpx; color: $text-main; } }
	.password-toggle { display: flex; align-items: center; gap: 12rpx; font-size: 26rpx; color: $primary-color; margin: 40rpx 0; .cuIcon-lock { font-size: 32rpx; } .cuIcon-unfold, .cuIcon-fold { margin-left: auto; } }
	.save-btn { margin-top: 40rpx; height: 100rpx; line-height: 100rpx; background: $primary-gradient; color: $white; border-radius: 50rpx; font-size: 32rpx; font-weight: bold; border: none; }
	.animate-fade-in { animation: fadeIn 0.8s ease-out; }
</style>
