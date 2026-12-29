module.exports = {
  devServer: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8085',
        changeOrigin: true
      }
    },
    client: {
      overlay: false, // 关闭浏览器里的红色报错遮罩层
    }
  }
}

