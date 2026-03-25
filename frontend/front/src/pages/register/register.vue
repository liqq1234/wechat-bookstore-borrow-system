<template>
	<view class="login-container">
		<view class="bg-shape shape1"></view>
		<view class="bg-shape shape2"></view>
		
		<view class="login-card glass-card animate-fade-in">
			<view class="header">
				<text class="title">加入我们</text>
				<text class="subtitle">创建您的借阅账号</text>
			</view>
			
			<scroll-view scroll-y class="form-scroll">
				<view class="input-group">
					<text class="label">账号</text>
					<input class="input" v-model="form.username" placeholder="请输入数字或字母账号" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">密码</text>
					<input class="input" v-model="form.password" type="password" placeholder="请输入密码" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">确认密码</text>
					<input class="input" v-model="form.confirmPassword" type="password" placeholder="请再次确认密码" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">姓名</text>
					<input class="input" v-model="form.yonghuName" placeholder="请输入您的真实姓名" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">手机号</text>
					<input class="input" v-model="form.yonghuPhone" type="number" placeholder="请输入手机号" placeholder-class="placeholder" />
				</view>

				<button class="login-btn" :loading="loading" @click="handleRegister">立即注册</button>
				
				<view class="footer-links">
					<text class="link" @click="goBack">已有账号？去登录</text>
				</view>
			</scroll-view>
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const loading = ref(false)
	
	const form = reactive({
		username: '',
		password: '',
		confirmPassword: '',
		yonghuName: '',
		yonghuPhone: ''
	})

	const handleRegister = async () => {
		if (!form.username || !form.password || !form.yonghuName || !form.yonghuPhone) {
			return uni.showToast({ title: '请填写完整信息', icon: 'none' })
		}
		
		if (form.password !== form.confirmPassword) {
			return uni.showToast({ title: '两次密码不一致', icon: 'none' })
		}

		loading.value = true
		try {
			await proxy.$http({
				url: '/yonghu/register',
				method: 'POST',
				data: {
					username: form.username,
					password: form.password,
					yonghuName: form.yonghuName,
					yonghuPhone: form.yonghuPhone
				}
			})
			
			uni.showToast({ title: '注册成功', icon: 'success' })
			setTimeout(() => {
				uni.navigateBack()
			}, 1000)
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
	
	.form-scroll {
		max-height: 80vh;
	}
	
	.login-card {
		margin-top: 40rpx;
		padding: 40rpx 60rpx;
	}
</style>
