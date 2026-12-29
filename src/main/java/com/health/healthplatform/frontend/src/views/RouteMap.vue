<template>
  <div>
    <div id="amapContainer" style="width:100%;height:600px"></div>
    <div style="margin-top:8px;">
      起点: <input v-model="origin" placeholder="lng,lat" />
      终点: <input v-model="destination" placeholder="lng,lat" />
      <button @click="searchRoute">搜索驾车路线</button>
    </div>
    <div v-if="tips && tips.length">
      <h4>导航指引</h4>
      <ol>
        <li v-for="(t,i) in tips" :key="i">{{ t }}</li>
      </ol>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RouteMap',
  data() {
    return {
      map: null,
      driving: null,
      origin: '',
      destination: '',
      tips: []
    }
  },
  mounted() {
    this.initMap()
  },
  methods: {
    initMap() {
      if (typeof AMap === 'undefined') {
        console.error('AMap JS not loaded')
        return
      }
      this.map = new AMap.Map('amapContainer', {
        resizeEnable: true,
        zoom: 13,
        center: [116.397428, 39.90923]
      })
      // 加载 Driving 插件并实例化
      AMap.plugin('AMap.Driving', () => {
        this.driving = new AMap.Driving({
          map: this.map,
          // hideMarkers: true // 如果需要自定义起终点标记可开启
        })
      })
    },
    async searchRoute() {
      if (!this.origin || !this.destination) {
        alert('请输入起点和终点（lng,lat）')
        return
      }
      if (!this.driving) {
        alert('路线服务未就绪，请稍候重试')
        return
      }
      try {
        const [oLng, oLat] = this.origin.split(',').map(Number)
        const [dLng, dLat] = this.destination.split(',').map(Number)
        if (Number.isNaN(oLng) || Number.isNaN(oLat) || Number.isNaN(dLng) || Number.isNaN(dLat)) {
          alert('坐标格式错误，请使用 "lng,lat" 格式')
          return
        }
        // 清除上次结果
        this.map.clearMap()
        this.tips = []

        // 使用 Driving.search 获取驾车路线（自动渲染到 map）
        this.driving.search(
          new AMap.LngLat(oLng, oLat),
          new AMap.LngLat(dLng, dLat),
          (status, result) => {
            if (status === 'complete' && result && result.routes && result.routes.length > 0) {
              const route = result.routes[0]
              // AMap Driving 会在 map 上自动绘制路线和节点，如果需要自定义渲染，可从 route 获取 path
              // 将导航指引收集并展示
              if (route.steps && route.steps.length) {
                this.tips = route.steps.map(s => s.instructions || s.instruction || s.road || '')
              } else if (route.paths && route.paths.length) {
                // fallback: 将 path 转为简单提示
                this.tips = [`距离: ${route.distance || ''} 米，耗时: ${route.time || ''} 秒`]
              } else {
                this.tips = [`距离: ${route.distance || ''} 米，耗时: ${route.time || ''} 秒`]
              }
              // 将视图缩放至路线范围
              try {
                if (route.path && route.path.length) {
                  this.map.setFitView()
                }
              } catch (e) { /* ignore */ }
            } else {
              alert('未找到路由或路线查询失败')
            }
          }
        )
      } catch (e) {
        console.error(e)
        alert('路线查询失败')
      }
    }
  }
}
</script>

<style scoped>
#amapContainer {
  width: 100%;
  height: 600px;
}
</style>


