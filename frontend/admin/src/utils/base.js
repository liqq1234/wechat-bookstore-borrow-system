const base = {
    get() {
        return {
            url : "http://localhost:8989/weixinxiaochengxushudian/",
            name: "weixinxiaochengxushudian",
            indexUrl: 'http://localhost:8989/weixinxiaochengxushudian/front/index.html'
        };
    },
    getProjectName(){
        return {
            projectName: "基于微信小程序的自助书店借阅系统"
        } 
    }
}
export default base
