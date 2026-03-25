<template>
	<view class="login-container">
		<view class="bg-shape shape1"></view>
		<view class="bg-shape shape2"></view>
		
		<view class="login-card glass-card animate-fade-in">
			<view class="header">
				<text class="title">欢迎回来</text>
				<text class="subtitle">自助书店借阅系统</text>
			</view>
			
			<view class="form">
				<view class="input-group">
					<text class="label">账号</text>
					<input class="input" v-model="form.username" placeholder="请输入您的账号" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">密码</text>
					<input class="input" v-model="form.password" type="password" placeholder="请输入您的密码" placeholder-class="placeholder" />
				</view>
				
				<view class="input-group">
					<text class="label">身份</text>
					<picker @change="onRoleChange" :value="roleIndex" :range="roles">
						<view class="picker-inner">
							<text>{{ roles[roleIndex] }}</text>
							<text class="cuIcon-unfold"></text>
						</view>
					</picker>
				</view>
				
				<button class="login-btn" :loading="loading" @click="handleLogin">立即登录</button>
				
				<view class="footer-links">
					<text class="link" @click="goToRegister">注册账号</text>
					<text class="link" @click="goToForget">忘记密码？</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { getCurrentInstance } from 'vue'
	
	const { proxy } = getCurrentInstance()
	const loading = ref(false)
	const roles = ['请选择角色', '用户']
	const roleIndex = ref(1) // 默认用户
	
	const form = reactive({
		username: '',
		password: ''
	})

	const onRoleChange = (e) => {
		roleIndex.value = e.detail.value
	}

	const handleLogin = async () => {
		if (!form.username || !form.password) {
			return uni.showToast({ title: '请填写完整信息', icon: 'none' })
		}
		
		if (roleIndex.value === 0) {
			return uni.showToast({ title: '请选择角色', icon: 'none' })
		}

		loading.value = true
		try {
			const res = await proxy.$http({
				url: '/yonghu/login',
				method: 'POST',
				data: {
					username: form.username,
					password: form.password
				}
			})
			
			uni.setStorageSync('token', res.token)
			uni.setStorageSync('userId', res.userId)
			uni.setStorageSync('role', '用户')
			uni.setStorageSync('nowTable', 'yonghu')
			
			uni.showToast({ title: '登录成功', icon: 'success' })
			setTimeout(() => {
				uni.switchTab({ url: '/pages/index/index' })
			}, 1000)
		} catch (e) {
			console.error(e)
		} finally {
			loading.value = false
		}
	}

	const goToRegister = () => {
		uni.navigateTo({ url: '/pages/register/register' })
	}

	const goToForget = () => {
		uni.navigateTo({ url: '/pages/forget/forget' })
	}
</script>

<style lang="scss">
	@import "../../static/css/auth.scss";
</style>
