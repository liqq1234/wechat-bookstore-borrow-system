<template>
	<view class="login-container">
		<view class="bg-shape shape1"></view>
		<view class="bg-shape shape2"></view>
		
		<view class="login-card glass-card animate-fade-in">
			<view class="header">
				<text class="title">身份验证</text>
				<text class="subtitle">重置您的登录密码</text>
			</view>
			
			<view class="form">
				<view class="input-group">
					<text class="label">账号</text>
					<input class="input" v-model="username" placeholder="请输入注册账号" placeholder-class="placeholder" />
				</view>
				
				<button class="login-btn" :loading="loading" @click="handleReset">重置密码</button>
				
				<view class="footer-links">
					<text class="link" @click="goBack">返回登录</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const loading = ref(false)
	const username = ref('')

	const handleReset = async () => {
		if (!username.value) {
			return uni.showToast({ title: '请输入账号', icon: 'none' })
		}

		loading.value = true
		try {
			await proxy.$http({
				url: '/yonghu/resetPass',
				method: 'GET',
				data: {
					username: username.value
				}
			})
			
			uni.showModal({
				title: '提示',
				content: '密码重置成功，请使用初始密码 123456 登录',
				showCancel: false,
				success: () => {
					uni.navigateBack()
				}
			})
		} catch (e) {
			console.error(e)
		} finally {
			loading.value = false
		}
	}

	const goBack = () => {
		uni.navigateBack()
	}
</script>

<style lang="scss">
	@import "../../static/css/auth.scss";
</style>
