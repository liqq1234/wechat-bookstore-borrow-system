<template>
	<view class="smart-cover-wrapper">
		<image 
			v-if="src && !hasError" 
			:src="src" 
			:mode="mode" 
			class="real-cover" 
			@error="onError" 
		/>
		<css-book v-else :title="title" class="fallback-cover" />
	</view>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
	src: {
		type: String,
		default: ''
	},
	title: {
		type: String,
		default: '未知书籍'
	},
	mode: {
		type: String,
		default: 'aspectFill'
	}
})

const hasError = ref(false)

// Reset error state if the src changes
watch(() => props.src, () => {
	hasError.value = false
})

const onError = () => {
	hasError.value = true
}
</script>

<style lang="scss" scoped>
.smart-cover-wrapper {
	width: 100%;
	height: 100%;
	position: relative;
	border-radius: inherit; /* 继承父级的圆角 */
	overflow: hidden;
}
.real-cover {
	width: 100%;
	height: 100%;
	display: block;
	border-radius: inherit;
}
.fallback-cover {
	width: 100%;
	height: 100%;
	border-radius: inherit;
}
</style>
