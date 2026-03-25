<script>
	export default {
		onLaunch: function() {
			console.log('App Launch')
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style lang="scss">
	/*每个页面公共css */
	@import "@/colorui/main.css";
	@import "@/colorui/icon.css";
	@import "@/uni.scss";
	
	page {
		background-color: #F8F9FA;
		font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
	}
	
	.glass-card {
		background: rgba(255, 255, 255, 0.7);
		backdrop-filter: blur(20px);
		border: 1px solid rgba(255, 255, 255, 0.3);
		border-radius: 32rpx;
		box-shadow: 0 8rpx 32rpx rgba(31, 38, 135, 0.07);
	}
</style>
