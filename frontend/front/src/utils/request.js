const BASE_URL = 'http://localhost:8989/weixinxiaochengxushudian'; // 建议生产环境使用变量

export const request = (options) => {
	let header = {
		'Content-Type': 'application/json'
	};
	
	const token = uni.getStorageSync('token');
	if (token) {
		header['token'] = token;
	}

	return new Promise((resolve, reject) => {
		uni.request({
			url: BASE_URL + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header: header,
			success: (res) => {
				if (res.data.code === 0) {
					resolve(res.data);
				} else if (res.data.code === 401) {
					uni.showToast({ title: '登录失效', icon: 'none' });
					uni.navigateTo({ url: '/pages/login/login' });
					reject(res.data);
				} else {
					uni.showToast({ title: res.data.msg || '服务器错误', icon: 'none' });
					reject(res.data);
				}
			},
			fail: (err) => {
				uni.showToast({ title: '网络错误', icon: 'none' });
				reject(err);
			}
		});
	});
};

export default request;
