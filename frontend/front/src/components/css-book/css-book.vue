<template>
	<view class="css-book-wrapper">
		<view class="css-book" :style="{ background: bgColor }">
			<view class="spine"></view>
			<view class="pages"></view>
			<text class="title">{{ title }}</text>
		</view>
	</view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
	title: {
		type: String,
		default: '未知书籍'
	}
})

// A simple hash function to generate a consistent gradient color based on the book title
const bgColor = computed(() => {
	if (!props.title) return 'linear-gradient(135deg, #2c3e50, #1a252f)'
	
	let hash = 0
	for (let i = 0; i < props.title.length; i++) {
		hash = props.title.charCodeAt(i) + ((hash << 5) - hash)
	}
	
	const colors = [
		'linear-gradient(135deg, #2c3e50, #3498db)',
		'linear-gradient(135deg, #8e44ad, #9b59b6)',
		'linear-gradient(135deg, #d35400, #e67e22)',
		'linear-gradient(135deg, #16a085, #1abc9c)',
		'linear-gradient(135deg, #c0392b, #e74c3c)',
		'linear-gradient(135deg, #2ecc71, #27ae60)',
		'linear-gradient(135deg, #f1c40f, #f39c12)',
		'linear-gradient(135deg, #34495e, #2c3e50)'
	]
	
	return colors[Math.abs(hash) % colors.length]
})
</script>

<style lang="scss" scoped>
.css-book-wrapper {
	width: 100%;
	height: 100%;
	perspective: 1000rpx;
	flex-shrink: 0;
}

.css-book {
	width: 100%;
	height: 100%;
	position: relative;
	border-radius: 4rpx 16rpx 16rpx 4rpx;
	box-shadow: 
		inset 8rpx 0 16rpx rgba(0,0,0,0.15),
		inset -4rpx 0 8rpx rgba(255,255,255,0.2),
		8rpx 8rpx 20rpx rgba(0,0,0,0.2);
	display: flex;
	align-items: flex-start;
	padding: 30rpx 20rpx 30rpx 36rpx;
	box-sizing: border-box;
	overflow: hidden;
}

.spine {
	position: absolute;
	left: 0;
	top: 0;
	bottom: 0;
	width: 20rpx;
	background: linear-gradient(to right, rgba(255,255,255,0.4), rgba(255,255,255,0) 30%, rgba(0,0,0,0.1) 70%, rgba(0,0,0,0.3) 100%);
	border-right: 1px solid rgba(0,0,0,0.1);
	z-index: 2;
}

.pages {
	position: absolute;
	top: 6rpx;
	bottom: 6rpx;
	right: -8rpx;
	width: 8rpx;
	background: #fdfdfd;
	border: 1px solid #ddd;
	border-left: none;
	border-radius: 0 4rpx 4rpx 0;
	z-index: -1;
	box-shadow: inset 1rpx 0 4rpx rgba(0,0,0,0.05);
}

.title {
	color: #ffffff;
	font-size: 22rpx;
	font-weight: bold;
	line-height: 1.4;
	text-shadow: 2rpx 2rpx 8rpx rgba(0,0,0,0.5);
	writing-mode: horizontal-tb;
	display: -webkit-box;
	-webkit-box-orient: vertical;
	-webkit-line-clamp: 5;
	line-clamp: 5;
	word-break: break-all;
	z-index: 3;
}
</style>
