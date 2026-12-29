<template>
  <div class="health-map-container">
    <!-- 左侧控制面板 -->
    <div
      class="control-panel-content"
      :class="{
        'panel-risk': floatingWindow === 'risk-alert',
        'panel-medical': floatingWindow === 'medical-service'
      }"
    >
      <!-- 当选择风险提示 / 就医服务时，用对应内容替换左侧工具条 -->
      <template v-if="floatingWindow === 'risk-alert'">
        <RiskAlertContent />
      </template>
      <template v-else-if="floatingWindow === 'medical-service'">
        <MedicalServiceContent />
      </template>
      <template v-else>
      <el-collapse v-model="activeCollapse" class="control-collapse">
        <!-- 医疗资源查询 -->
        <el-collapse-item title="医疗资源查询" name="resources">
          <div class="control-section">
            <el-form :model="searchForm" label-width="100px" size="small">
              <el-form-item label="搜索范围">
                <el-select v-model="searchForm.radius" style="width: 100%;">
                  <el-option v-for="km in [1,2,3,4,5,6]" :key="km" :label="`${km} 公里`" :value="km * 1000" />
                </el-select>
              </el-form-item>
              <el-form-item label="资源类型">
                <el-checkbox-group v-model="searchForm.resourceTypes">
                  <el-checkbox label="hospital">医院</el-checkbox>
                  <el-checkbox label="station">卫生站</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item>
                <div style="display:flex;gap:8px">
                  <el-button type="primary" size="small" @click="searchResources" style="flex:1">查询</el-button>
                  <el-button type="success" size="small" @click="searchAllResources" style="flex:1">查询全部</el-button>
                  <el-button type="warning" size="small" @click="clearSearch" style="flex:1">清除查询</el-button>
                </div>
              </el-form-item>
            </el-form>
            
              <div class="resource-results">
                <div class="results-header" style="margin-bottom:8px;color:#cfe8ff;font-weight:600;">
                  查询结果 <span v-if="nearbyResources.length > 0" style="font-weight:400;color:#9fc5ff">({{ nearbyResources.length }})</span>
                </div>

                <div v-if="nearbyResources.length > 0" class="resource-list">
                  <div v-for="item in nearbyResources" :key="item.id || item.name" class="resource-item" @click.stop="focusOnResource(item)">
                    <div class="resource-name">
                      {{ item.name }}
                      <span class="resource-distance" v-if="item.distance"> {{ formatDistance(item.distance) }} </span>
                    </div>
                    <div class="resource-info">
                      <el-tag :type="item.type === 'hospital' ? 'primary' : 'success'" size="small">
                        {{ item.type === 'hospital' ? '医院' : '卫生站' }}
                      </el-tag>
                      <span class="resource-address">{{ item.address }}</span>
                      <span class="resource-distance-inline" v-if="item.distance">{{ formatDistance(item.distance) }}</span>
                    </div>
                  </div>
                </div>

                <div v-else class="no-results" style="text-align:center;color:rgba(255,255,255,0.5);padding:20px;font-size:12px;">
                  点击"查询"按钮搜索附近医疗资源
                </div>
              </div>
            <!-- 调试信息已移除（显示真实查询结果） -->
          </div>
        </el-collapse-item>

        <!-- 区域健康风险 -->
        <el-collapse-item title="区域健康风险" name="risk">
          <div class="control-section">
            <el-tabs v-model="riskTab" class="risk-tabs">
              <el-tab-pane label="风险分布" name="distribution">
                <div class="risk-legend">
                  <div class="legend-item">
                    <span class="legend-color high-risk"></span>
                    <span>高风险</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color medium-risk"></span>
                    <span>中风险</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color low-risk"></span>
                    <span>低风险</span>
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane label="风险列表" name="list">
                  <div style="font-size: 12px; color: rgba(255,255,255,0.6); margin-bottom: 10px; padding: 8px; background: rgba(45,74,111,0.5); border-radius: 4px;">
                    风险列表显示各社区当前健康风险等级及新增病例数，帮助您了解区域健康风险分布情况。
                  </div>
                <div class="risk-list">
              <div v-for="(risk, idx) in riskLevels" :key="`${risk.communityName}-${risk.riskLevel}-${idx}`" class="risk-item">
                    <div class="risk-community">{{ risk.communityName }}</div>
                    <div class="risk-level">
                      <el-tag :type="getRiskTagType(risk.riskLevel)" size="small">
                        {{ risk.riskLevel }}
                      </el-tag>
                      <span class="risk-cases">新增: {{ risk.newCases }}例</span>
                    </div>
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-collapse-item>

          <!-- ArcGIS分析 已移除：路径规划已转移至就医服务面板 -->

        <!-- 地图控制 -->
        <el-collapse-item title="地图控制" name="control">
        <div class="control-section">
          <div class="map-control-btns">
            <el-button type="primary" size="small" @click="locateCurrent">
              <el-icon><Location /></el-icon>
              定位当前位置
            </el-button>
            <el-button size="small" @click="resetView">
              <el-icon><Refresh /></el-icon>
              重置视图
            </el-button>
            <el-button size="small" @click="clearRoute" type="warning">
                清除路线
            </el-button>
          </div>
          </div>
        </el-collapse-item>
      </el-collapse>
      </template>
    </div>

    <!-- 地图容器 + 统计面板 -->
    <div class="map-shell">
    <div id="mapContainer" class="map-container"></div>
      <!-- 地图右侧统计与知识面板：仅在主页默认工具条（floatingWindow 为空）时显示 -->
      <div class="map-insight-panel" v-if="!floatingWindow">
        <div class="chart-card">
          <div class="chart-title">本年度流感月度病例走势</div>
          <div id="fluLineChart" class="chart-body"></div>
        </div>
        <div class="chart-card">
          <div class="chart-title">当前风险等级占比</div>
          <div id="riskPieChart" class="chart-body"></div>
          <div class="custom-legend">
            <div class="legend-item"><span class="legend-box high-risk"></span><span>高风险</span></div>
            <div class="legend-item"><span class="legend-box medium-risk"></span><span>中风险</span></div>
            <div class="legend-item"><span class="legend-box low-risk"></span><span>低风险</span></div>
          </div>
        </div>
        <div class="chart-card knowledge-summary" @click="knowledgeVisible = true">
          <div class="chart-title">健康知识卡片</div>
          <ul class="knowledge-list">
            <li v-for="card in homeKnowledgeCards" :key="card.cardId">
              <span class="disease-name">{{ card.diseaseName }}</span>
              <span class="disease-type">{{ card.diseaseType }}</span>
            </li>
          </ul>
          <div class="knowledge-footer">点击查看更多健康提示</div>
        </div>
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" :title="detailInfo.name" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="地址">{{ detailInfo.address }}</el-descriptions-item>
        <el-descriptions-item label="等级" v-if="detailInfo.level">{{ detailInfo.level }}</el-descriptions-item>
        <el-descriptions-item label="联系电话" v-if="detailInfo.contactPhone">{{ detailInfo.contactPhone }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 首页健康知识弹窗 -->
    <el-dialog v-model="knowledgeVisible" title="健康知识卡片" width="800px">
      <el-table :data="homeKnowledgeCards" style="width: 100%">
        <el-table-column prop="diseaseName" label="疾病名称" width="140" />
        <el-table-column prop="diseaseType" label="疾病类型" width="140" />
        <el-table-column prop="coreFeatures" label="核心特点" />
        <el-table-column prop="highRiskGroup" label="高发人群" width="180" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, Refresh, Close } from '@element-plus/icons-vue'
import api from '../api'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import * as echarts from 'echarts'
import RiskAlertContent from './RiskAlertContent.vue'
import MedicalServiceContent from './MedicalServiceContent.vue'

// 修复Leaflet默认图标路径问题
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
})

export default {
  name: 'HealthMap',
  components: {
    Location,
    Refresh,
    Close,
    RiskAlertContent,
    MedicalServiceContent
  },
  setup() {
    const map = ref(null)
    const markersLayer = ref(null)
    const heatmapLayer = ref(null)
    const nearbyResources = ref([])
    const riskLevels = ref([])
    const detailVisible = ref(false)
    const detailInfo = ref({})
    const activeCollapse = ref(['resources', 'risk', 'arcgis', 'control'])
    const riskTab = ref('distribution')
    const currentLocationMarker = ref(null)
    const bufferLayer = ref(null)
    const routeLayer = ref(null) // 路线图层
    const routeStartMarker = ref(null) // 起点标记
    const routeEndMarker = ref(null) // 终点标记
    const routePolyline = ref(null) // 路线折线
    let resizeTimer = null
    let floatingWindowHandler = null
    let prevFloating = null
    let routeHandler = null // 路线规划事件处理器
    let resourcesHandler = null // 医疗服务页推送的医院点位
    let focusResourceHandler = null // 就医服务页点击表格行时聚焦单个医院
    
    // 默认起点（与后端一致，可按需修改）
    const defaultStart = { lng: 115.832777, lat: 28.724024 }

    // 首页统计图 & 知识卡片
    const fluMonthlyData = ref([35, 42, 60, 80, 120, 160, 140, 110, 90, 70, 55, 40])
    const fluLineChart = ref(null)
    const riskPieChart = ref(null)
    const knowledgeVisible = ref(false)
    const homeKnowledgeCards = ref([])
    const floatingWindow = ref(null) // 'risk-alert' | 'medical-service' | null
    
    const searchForm = ref({
      radius: 3000, // 默认 3km
      resourceTypes: ['hospital', 'station']
    })

    // 初始化地图
    const initMap = () => {
      // 使用OpenStreetMap作为底图
      map.value = L.map('mapContainer', {
        center: [28.68, 115.89], // 南昌市坐标
        zoom: 12,
        zoomControl: true
      })

      // 使用高德地图夜间矢量底图（深色风格）
      L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}&key=5ff7bc91f377518cd2a75380859afa08', {
        subdomains: ['1', '2', '3', '4'],
        attribution: '© 高德地图',
        maxZoom: 19
      }).addTo(map.value)

      // 创建标记图层
      markersLayer.value = L.layerGroup().addTo(map.value)
      
      // 创建热力图图层组
      heatmapLayer.value = L.layerGroup().addTo(map.value)
      
      // 创建缓冲区分析图层组
      bufferLayer.value = L.layerGroup().addTo(map.value)
      
      // 创建路线图层组
      routeLayer.value = L.layerGroup().addTo(map.value)

      // 初始化统计图
      initCharts()
    }

    // 定位当前位置
    const locateCurrent = () => {
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          position => {
            const lat = position.coords.latitude
            const lng = position.coords.longitude
            
            // 清除旧的位置标记
            if (currentLocationMarker.value) {
              map.value.removeLayer(currentLocationMarker.value)
            }
            
            // 添加当前位置标记（蓝色图标）
            const userIcon = L.icon({
              iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-blue.png',
              iconSize: [25, 41],
              iconAnchor: [12, 41],
              popupAnchor: [1, -34]
            })
            currentLocationMarker.value = L.marker([lat, lng], { icon: userIcon })
              .bindPopup('<b>您当前所在位置</b>')
              .addTo(map.value)
            
            // 保存到 localStorage 作为全局当前位置备份，供其他组件使用（如就医服务）
            try {
              localStorage.setItem('currentLocation', JSON.stringify({ lat, lng }))
            } catch (e) { /* ignore storage errors */ }
            
            map.value.setView([lat, lng], 14)
            loadMapData(lng, lat)
            ElMessage.success('定位成功')
          },
          error => {
            ElMessage.warning('无法获取位置，已跳转到默认位置')
            // 在地图上显示默认位置标记并移动视图
            const lat = defaultStart.lat
            const lng = defaultStart.lng
            if (currentLocationMarker.value) {
              map.value.removeLayer(currentLocationMarker.value)
            }
            const userIcon = L.icon({
              iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-blue.png',
              iconSize: [25, 41],
              iconAnchor: [12, 41],
              popupAnchor: [1, -34]
            })
            currentLocationMarker.value = L.marker([lat, lng], { icon: userIcon })
              .bindPopup('<b>默认位置</b>')
              .addTo(map.value)
            map.value.setView([lat, lng], 14)
            try {
              localStorage.setItem('currentLocation', JSON.stringify({ lat, lng }))
            } catch (e) {}
            loadMapData(lng, lat)
          }
        )
      } else {
        ElMessage.warning('浏览器不支持定位，已使用默认位置')
        const lat = defaultStart.lat
        const lng = defaultStart.lng
        if (currentLocationMarker.value) {
          map.value.removeLayer(currentLocationMarker.value)
        }
        const userIcon = L.icon({
          iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-blue.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41],
          popupAnchor: [1, -34]
        })
        currentLocationMarker.value = L.marker([lat, lng], { icon: userIcon })
          .bindPopup('<b>默认位置</b>')
          .addTo(map.value)
        map.value.setView([lat, lng], 14)
        loadMapData(lng, lat)
      }
    }

    // 加载地图数据
    const loadMapData = async (lng, lat) => {
      try {
        // 加载风险等级（始终加载）
        await loadRiskData()
      } catch (error) {
        ElMessage.error('加载数据失败')
      }
    }
    
    // 查询资源（单独调用，不自动加载）
    const queryResources = async () => {
      // 选择资源类型检查
      const types = (searchForm.value.resourceTypes || [])
      if (!types || types.length === 0) {
        nearbyResources.value = []
        if (markersLayer.value) markersLayer.value.clearLayers()
        ElMessage.info('未选择资源类型，已清空点位')
        return
      }

      // 决定查询中心：优先使用当前定位标记 -> localStorage 备份 -> 地图中心
      let center = null
      if (currentLocationMarker.value && typeof currentLocationMarker.value.getLatLng === 'function') {
        center = currentLocationMarker.value.getLatLng()
        ElMessage.info('以当前位置为中心查询')
      } else {
        try {
          const cur = JSON.parse(localStorage.getItem('currentLocation') || 'null')
          if (cur && cur.lng && cur.lat) {
            // 使用 Leaflet LatLng 保持一致
            center = L.latLng(cur.lat, cur.lng)
            ElMessage.info('以上次定位位置为中心查询')
          }
        } catch (e) {
          // ignore
        }
      }
      if (!center) {
        center = map.value ? map.value.getCenter() : L.latLng(28.68, 115.89)
        ElMessage.info('以地图中心为中心查询')
      }

      try {
        const res = await api.get('/api/health-map/nearby-resources', {
          params: {
            lng: center.lng,
            lat: center.lat,
            radius: searchForm.value.radius,
            resourceTypes: types.join(',') // 向后端传递过滤类型（hospital,station）
          }
        })
        console.debug('nearby-resources response', res && res.data)
        if (res.data.code === 200) {
          const raw = Array.isArray(res.data.data) ? res.data.data : []
          const data = raw.map(normalizeResource).filter(Boolean)
          // 如果后端未计算距离，则在前端根据查询中心计算距离（单位：公里）
          const centerLng = center ? center.lng : null
          const centerLat = center ? center.lat : null
          if ((centerLng || centerLat) && data.length > 0) {
            data.forEach(item => {
              if ((item.distance === null || item.distance === undefined) && item.lng != null && item.lat != null) {
                try {
                  item.distance = calculateDistanceKm(centerLng, centerLat, item.lng, item.lat)
                } catch (e) { item.distance = null }
              }
            })
          }
          nearbyResources.value = data
          addMarkers(data)
          // 确保左侧资源面板包含资源面板但不要收起其他面板
          if (!Array.isArray(activeCollapse.value)) activeCollapse.value = []
          if (!activeCollapse.value.includes('resources')) activeCollapse.value.push('resources')
          nextTick(() => {
            const el = document.querySelector('.resource-list')
            if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
          })
          if (data.length > 0) {
            ElMessage.success(`找到 ${data.length} 个资源`)
          } else {
            ElMessage.info('未找到资源，请尝试扩大搜索范围或选择其他资源类型')
          }
        }
      } catch (error) {
        ElMessage.error('查询失败')
      }
    }

    // 查询全部（不按半径）- 会请求后端的 all=true
    const searchAllResources = async () => {
      const types = (searchForm.value.resourceTypes || [])
      if (!types || types.length === 0) {
        ElMessage.info('未选择资源类型，已清空点位')
        return
      }
      let center = map.value ? map.value.getCenter() : L.latLng(28.68, 115.89)
      try {
        ElMessage.info('正在查询全部资源，可能返回较多点位...')
        const res = await api.get('/api/health-map/nearby-resources', {
          params: {
            lng: center.lng,
            lat: center.lat,
            resourceTypes: types.join(','),
            all: true
          }
        })
        if (res.data.code === 200) {
          const raw = Array.isArray(res.data.data) ? res.data.data : []
          console.debug('nearby-resources response', res && res.data)
          const data = raw.map(normalizeResource).filter(Boolean)
          // 计算距离（若后端未返回）
          const centerLng = center ? center.lng : null
          const centerLat = center ? center.lat : null
          if ((centerLng || centerLat) && data.length > 0) {
            data.forEach(item => {
              if ((item.distance === null || item.distance === undefined) && item.lng != null && item.lat != null) {
                try {
                  item.distance = calculateDistanceKm(centerLng, centerLat, item.lng, item.lat)
                } catch (e) { item.distance = null }
              }
            })
          }
          nearbyResources.value = data
          addMarkers(data)
          if (!Array.isArray(activeCollapse.value)) activeCollapse.value = []
          if (!activeCollapse.value.includes('resources')) activeCollapse.value.push('resources')
          nextTick(() => {
            const el = document.querySelector('.resource-list')
            if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
          })
          if (data.length > 0) {
            ElMessage.success(`找到 ${data.length} 个资源`)
          } else {
            ElMessage.info('未找到资源')
          }
        }
      } catch (e) {
        ElMessage.error('查询全部失败')
      }
    }

    // 清除查询：清空左侧列表和地图标记，保留地图状态
    const clearSearch = () => {
      nearbyResources.value = []
      if (markersLayer.value) markersLayer.value.clearLayers()
      ElMessage.success('已清除查询结果')
    }

    // 添加标记点
    const addMarkers = (resources) => {
      // 清除旧标记
      markersLayer.value.clearLayers()

      resources.forEach(item => {
        if (item.lng && item.lat) {
          // 使用 DivIcon 避开外部图片请求（一些环境会被阻断），用内联 SVG 生成小圆点图标
          const color = item.type === 'hospital' ? '#ef4444' : '#10b981'
          // SVG 钉子（带白边和阴影），更醒目
          const svg = encodeURIComponent(`
            <svg xmlns="http://www.w3.org/2000/svg" width="36" height="48" viewBox="0 0 36 48">
              <defs>
                <filter id="shadow" x="-50%" y="-50%" width="200%" height="200%">
                  <feDropShadow dx="0" dy="2" stdDeviation="2" flood-color="#000" flood-opacity="0.25"/>
                </filter>
              </defs>
              <path d="M18 0C11.4 0 6 5.4 6 12c0 9 12 24 12 24s12-15 12-24C30 5.4 24.6 0 18 0z" fill="${color}" stroke="#ffffff" stroke-width="2" filter="url(#shadow)"/>
              <circle cx="18" cy="12" r="4" fill="#ffffff"/>
            </svg>`)
          const html = `<div style="width:36px;height:48px;display:flex;align-items:center;justify-content:center"><img src="data:image/svg+xml;utf8,${svg}" style="width:32px;height:40px;"/></div>`
          const icon = L.divIcon({
            html,
            className: '',
            iconSize: [36, 48],
            iconAnchor: [18, 48]
          })

          const marker = L.marker([item.lat, item.lng], { icon })
            .bindPopup(`<b>${item.name}</b><br/>${item.address || ''}`)
            .on('click', () => viewDetail(item))
          markersLayer.value.addLayer(marker)
        }
      })
    }

    // 添加热力图（优化：使用固定坐标避免重复计算）
    const addHeatmap = (risks) => {
      // 清除旧热力图
      heatmapLayer.value.clearLayers()

      if (!risks || risks.length === 0) return

      // 使用固定种子生成坐标，避免每次渲染都不同
      const baseLat = 28.68
      const baseLng = 115.89
      
      risks.forEach((risk, index) => {
        // 使用索引生成固定偏移，而不是随机数
        const offset = (index % 10) * 0.01
        const lat = baseLat + (index % 2 === 0 ? offset : -offset)
        const lng = baseLng + (index % 3 === 0 ? offset : -offset * 0.5)
        
        let color = '#00ff00' // 低风险-绿色
        let radius = 500
        let fillOpacity = 0.3
        let weight = 2

        if (risk.riskLevel === '高风险') {
          color = '#ff0000' // 高风险-红色
          radius = 1100
          fillOpacity = 0.4
          weight = 2
        } else if (risk.riskLevel === '中风险') {
          color = '#ffcc00' // 中风险-亮黄色
          radius = 800
          fillOpacity = 0.35
        }

        const circle = L.circle([lat, lng], {
          radius,
          fillColor: color,
          fillOpacity,
          color,
          weight
        }).bindPopup(`<b>${risk.communityName}</b><br/>风险等级: ${risk.riskLevel}<br/>新增病例: ${risk.newCases}例`)

        heatmapLayer.value.addLayer(circle)
      })
    }

    // 加载风险数据（固定使用流感，不显示疾病类型选择）
    const loadRiskData = async () => {
      try {
        const res = await api.get('/api/community/risk-levels', {
          params: { diseaseType: '流感' } // 固定使用流感
        })
        if (res.data.code === 200) {
          riskLevels.value = res.data.data
          addHeatmap(res.data.data)
          updateRiskPie()
        }
      } catch (error) {
        ElMessage.error('加载风险数据失败')
      }
    }

    // 查询资源
    const searchResources = () => {
      queryResources()
    }

    const formatDistance = (d) => {
      if (d == null) return ''
      if (d < 1) {
        return `${Math.round(d * 1000)} 米`
      }
      return `${d.toFixed(2)} 公里`
    }

    // 计算两点距离（千米）- Haversine
    const calculateDistanceKm = (lng1, lat1, lng2, lat2) => {
      const toRad = (deg) => deg * Math.PI / 180
      const R = 6371 // 地球半径 km
      const dLat = toRad(lat2 - lat1)
      const dLon = toRad(lng2 - lng1)
      const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) *
                Math.sin(dLon/2) * Math.sin(dLon/2)
      const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))
      return R * c
    }

    // 将后端原始对象规范化为前端期望格式 {id,name,lng,lat,address,distance,type}
    const normalizeResource = (raw) => {
      if (!raw) return null
      const id = raw.id || raw.orgId || raw.org_id || raw.stationId || raw.station_id || null
      const name = raw.name || raw.orgName || raw.org_name || raw.stationName || raw.station_name || '未知名称'
      const lngRaw = raw.lng || raw.longitude || raw.lon || raw.lng_g || raw.x || raw.longitude_g || raw.long || null
      const latRaw = raw.lat || raw.latitude || raw.lat_g || raw.y || raw.latitude_g || null
      const lng = lngRaw != null ? parseFloat(lngRaw) : null
      const lat = latRaw != null ? parseFloat(latRaw) : null
      const address = raw.address || raw.addr || raw.location || raw.orgAddress || ''
      // 处理距离：后端可能返回 km 或 m 或 字段名不同，统一为 km
      let distance = null
      if (raw.distance != null) distance = Number(raw.distance)
      else if (raw.distanceKm != null) distance = Number(raw.distanceKm)
      else if (raw.distance_km != null) distance = Number(raw.distance_km)
      else if (raw.distanceM != null) distance = Number(raw.distanceM) / 1000
      else if (raw.distance_m != null) distance = Number(raw.distance_m) / 1000
      // 类型判断：保留后端 type 或根据字段猜测
      const type = raw.type || (raw.orgType ? 'hospital' : (raw.stationName ? 'station' : 'hospital'))
      return { id, name, lng, lat, address, distance, type }
    }

    // 聚焦到资源
    const focusOnResource = (item) => {
      if (item.lng && item.lat) {
        // 平滑飞行到目标位置，视觉效果更好
        if (map.value) {
          map.value.flyTo([item.lat, item.lng], 15, { duration: 0.8 })
        }
        // 打开对应标记的弹窗
        const marker = markersLayer.value.getLayers().find(l => {
          const latlng = l.getLatLng()
          return Math.abs(latlng.lat - item.lat) < 0.001 && Math.abs(latlng.lng - item.lng) < 0.001
        })
        if (marker) {
          marker.openPopup()
        }
        // 临时高亮一个脉冲圆圈，1.5 秒后自动移除
        const highlight = L.circle([item.lat, item.lng], {
          radius: 300,
          color: '#f97316',
          weight: 3,
          fillOpacity: 0,
          dashArray: '6'
        }).addTo(map.value)
        setTimeout(() => {
          if (map.value && highlight) {
            map.value.removeLayer(highlight)
          }
        }, 1500)
      }
    }

    // 查看详情
    const viewDetail = async (item) => {
      try {
        let res
        if (item.type === 'hospital') {
          res = await api.get(`/api/health-map/org/${item.id}`)
        } else {
          res = await api.get(`/api/health-map/station/${item.id}`)
        }
        if (res.data.code === 200) {
          detailInfo.value = res.data.data
          detailVisible.value = true
        }
      } catch (error) {
        ElMessage.error('加载详情失败')
      }
    }

    // 重置视图
    const resetView = () => {
      map.value.setView([28.68, 115.89], 12)
      ElMessage.info('视图已重置')
    }

    // 获取风险标签类型
    const getRiskTagType = (level) => {
      if (level === '高风险') return 'danger'
      if (level === '中风险') return 'warning'
      return 'success'
    }
    
    // ArcGIS 分析已移除；路径规划相关功能已迁移到就医服务面板（MedicalServiceContent.vue）
    
    // 在地图上绘制路线
    const drawRoute = (routeData) => {
      if (!map.value || !routeLayer.value) return
      
      // 清除旧路线
      clearRoute()
      
      try {
        const startLat = routeData.startLat
        const startLng = routeData.startLng
        const endLat = routeData.endLat
        const endLng = routeData.endLng
        
        // 获取路线坐标点
        let routePoints = []
        if (routeData.route && routeData.route.path) {
          // 如果后端返回了路径点，使用路径点
          const path = routeData.route.path
          
          // 处理高德地图格式：path 是字符串，格式为 "lng,lat;lng,lat;..."
          if (typeof path === 'string') {
            const points = path.split(';')
            routePoints = points.map(point => {
              const [lng, lat] = point.split(',')
              return [parseFloat(lat), parseFloat(lng)]
            }).filter(p => !isNaN(p[0]) && !isNaN(p[1]))
          }
          // 处理数组格式
          else if (Array.isArray(path)) {
            if (path.length > 0) {
              // 检查第一个元素是否是数组（二维数组）
              if (Array.isArray(path[0])) {
                // 格式: [[lng, lat], [lng, lat], ...] 或 [[lat, lng], [lat, lng], ...]
                // 尝试判断格式：如果第一个点的 lng > lat，可能是 [lng, lat] 格式
                const firstPoint = path[0]
                if (firstPoint.length >= 2) {
                  if (Math.abs(firstPoint[0]) > Math.abs(firstPoint[1])) {
                    // 可能是 [lng, lat] 格式，需要转换
                    routePoints = path.map(point => [point[1], point[0]])
                  } else {
                    // 可能是 [lat, lng] 格式，直接使用
                    routePoints = path.map(point => [point[0], point[1]])
                  }
                }
              }
              // 处理对象格式（ArcGIS格式）
              else if (path[0] && typeof path[0] === 'object') {
                // 可能是 {geometry: {paths: [[[lng, lat], ...]]}} 格式
                const geometry = path[0].geometry
                if (geometry && geometry.paths && Array.isArray(geometry.paths)) {
                  const paths = geometry.paths[0]
                  if (paths && paths.length > 0) {
                    routePoints = paths.map(point => {
                      if (Array.isArray(point) && point.length >= 2) {
                        return [point[1], point[0]] // [lat, lng]
                      }
                      return null
                    }).filter(p => p !== null)
                  }
                }
              }
            }
          }
        }
        
        // 如果没有路径点，使用起点和终点创建直线
        if (routePoints.length === 0) {
          routePoints = [[startLat, startLng], [endLat, endLng]]
        }
        
        // 确保至少有两个点
        if (routePoints.length < 2) {
          routePoints = [[startLat, startLng], [endLat, endLng]]
        }
        
        // 绘制路线折线
        routePolyline.value = L.polyline(routePoints, {
          color: '#3b82f6',
          weight: 5,
          opacity: 0.8,
          smoothFactor: 1
        }).addTo(routeLayer.value)
        
        // 添加起点标记（蓝色）
        const startIcon = L.icon({
          iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-blue.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41],
          popupAnchor: [1, -34]
        })
        routeStartMarker.value = L.marker([startLat, startLng], { icon: startIcon })
          .bindPopup('<b>起点</b><br/>当前位置')
          .addTo(routeLayer.value)
        
        // 添加终点标记（红色）
        const endIcon = L.icon({
          iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-red.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41],
          popupAnchor: [1, -34]
        })
        const endPopup = routeData.targetOrg 
          ? `<b>终点</b><br/>${routeData.targetOrg.orgName || '目标医院'}`
          : '<b>终点</b>'
        routeEndMarker.value = L.marker([endLat, endLng], { icon: endIcon })
          .bindPopup(endPopup)
          .addTo(routeLayer.value)
        
        // 调整地图视野以显示整条路线
        const bounds = L.latLngBounds(routePoints)
        map.value.fitBounds(bounds, { padding: [50, 50] })
        
        // 显示路线信息
        if (routeData.route) {
          const distance = routeData.route.distance || routeData.route.distanceKm || ''
          const duration = routeData.route.duration || ''
          ElMessage.success(`路线规划成功！距离: ${distance}, 预计时间: ${duration}`)
        }
      } catch (error) {
        console.error('绘制路线失败:', error)
        ElMessage.error('绘制路线失败')
      }
    }
    
    // 清除路线
    const clearRoute = () => {
      if (routeLayer.value) {
        routeLayer.value.clearLayers()
      }
      routeStartMarker.value = null
      routeEndMarker.value = null
      routePolyline.value = null
    }
    
    // 处理路线规划事件
    const handleRoutePlan = (event) => {
      const routeData = event.detail
      if (routeData) {
        drawRoute(routeData)
      }
    }

    // 初始化 ECharts 图表（优化：延迟初始化，避免重复）
    const initCharts = () => {
      nextTick(() => {
        const lineDom = document.getElementById('fluLineChart')
        const pieDom = document.getElementById('riskPieChart')
        if (lineDom && !fluLineChart.value) {
          fluLineChart.value = echarts.init(lineDom)
          fluLineChart.value.setOption({
            tooltip: { trigger: 'axis' },
            grid: { left: 40, right: 15, top: 30, bottom: 30 },
            xAxis: {
              type: 'category',
              data: ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'],
              axisLabel: { color: '#9ca3af' }
            },
            yAxis: {
              type: 'value',
              axisLabel: { color: '#9ca3af' },
              splitLine: { lineStyle: { color: 'rgba(148,163,184,0.2)' } }
            },
          series: (Array.isArray(fluMonthlyData.value) ? [
            {
              name: '流感病例数',
              type: 'line',
              smooth: true,
              data: fluMonthlyData.value,
              areaStyle: { color: 'rgba(56,189,248,0.25)' },
              lineStyle: { color: '#38bdf8' },
              symbol: 'circle',
              symbolSize: 6
            }
          ] : [])
          })
        }

        if (pieDom && !riskPieChart.value) {
          riskPieChart.value = echarts.init(pieDom)
          // 不显示内置图例，使用自定义 HTML 图例避免遮挡
          updateRiskPie()
        }
      })
    }
    
    // 安全的图表 resize：在 resize 前检查实例和 series，有异常则 dispose 并触发重建
    const safeChartResize = (chartRef) => {
      if (!chartRef) return false
      try {
        if (!chartRef.getOption || !chartRef.resize) {
          throw new Error('invalid chart instance')
        }
        const opt = chartRef.getOption()
        if (opt && Array.isArray(opt.series)) {
          for (const s of opt.series) {
            if (!s || !s.type) {
              throw new Error('invalid series')
            }
          }
        }
        chartRef.resize()
        return true
      } catch (e) {
        try { chartRef.dispose && chartRef.dispose() } catch (_) {}
        return false
      }
    }

    const updateRiskPie = () => {
      if (!riskPieChart.value) return
      const stat = { '高风险': 0, '中风险': 0, '低风险': 0 }
      riskLevels.value.forEach(r => {
        if (stat[r.riskLevel] != null) {
          stat[r.riskLevel]++
        }
      })
      const data = Object.keys(stat).map(k => ({ name: k, value: stat[k] }))
      try {
      riskPieChart.value.setOption({
        tooltip: { trigger: 'item' },
          // 隐藏内置图例，使用页面下方自定义图例展示
          legend: { show: false },
        series: [
          {
            name: '风险占比',
            type: 'pie',
            radius: ['40%', '65%'],
            center: ['50%', '55%'],
            avoidLabelOverlap: false,
            label: {
              color: '#e5e7eb',
              formatter: '{b}: {d}%'
            },
            data
          }
        ]
      })
      } catch (e) {
        console.warn('updateRiskPie setOption failed', e)
      }
    }
    
    // 监听浮窗切换：当返回默认视图（floatingWindow 为 null）时，安全地重建或 resize 图表
    watch(floatingWindow, (val) => {
      if (!val) {
        nextTick(() => {
          try {
            // 为避免 ECharts 在 reset/resize 时遇到内部状态异常（如 series undefined），
            // 先安全 dispose 已存在的实例，然后重新初始化图表。
            if (fluLineChart.value) {
              try { fluLineChart.value.dispose && fluLineChart.value.dispose() } catch (e) { /* ignore */ }
              fluLineChart.value = null
            }
            if (riskPieChart.value) {
              try { riskPieChart.value.dispose && riskPieChart.value.dispose() } catch (e) { /* ignore */ }
              riskPieChart.value = null
            }

            initCharts()
          } catch (e) {
            // 如果仍有异常，记录并忽略以免阻塞界面
            console.warn('图表重置失败：', e)
          }
        })
      }
    })

    // 监听资源类型勾选变化：取消勾选时清空点位，选中时自动查询
    watch(() => (searchForm.value.resourceTypes || []).join(','), (val) => {
      if (!val) {
        nearbyResources.value = []
        if (markersLayer.value) markersLayer.value.clearLayers()
      } else {
        // 自动查询以立即反映勾选变化
        queryResources()
      }
    })

    // 首页知识卡片（简要）
    const loadHomeKnowledge = async () => {
      try {
        const res = await api.get('/api/knowledge/list', {
          params: {
            diseaseType: '呼吸道疾病',
            season: ''
          }
        })
        if (res.data.code === 200) {
          homeKnowledgeCards.value = res.data.data.slice(0, 6)
        }
      } catch (e) {
        // 忽略首页知识加载失败
      }
    }

    onMounted(() => {
      // 确保每次进入地图页默认显示主页面板（避免从其它页返回时面板消失）
      floatingWindow.value = null
      initMap()
      loadMapData(115.89, 28.68) // 只加载风险数据，不加载资源
      loadHomeKnowledge()
      
      // 防抖处理resize事件
      const handleResize = () => {
        if (resizeTimer) clearTimeout(resizeTimer)
        resizeTimer = setTimeout(() => {
          let needReinit = false
          try {
            if (fluLineChart.value) {
              const ok = safeChartResize(fluLineChart.value)
              if (!ok) needReinit = true
            }
          } catch (e) {
            console.warn('fluLineChart unexpected resize error', e)
            needReinit = true
          }
          try {
            if (riskPieChart.value) {
              const ok = safeChartResize(riskPieChart.value)
              if (!ok) needReinit = true
            }
          } catch (e) {
            console.warn('riskPieChart unexpected resize error', e)
            needReinit = true
          }
          if (needReinit) {
            // 延迟重建，避免与当前事件循环冲突
            setTimeout(() => {
              try { initCharts() } catch (e) { console.warn('initCharts failed', e) }
            }, 120)
          }
        }, 200)
      }
      window.addEventListener('resize', handleResize)
      
      // 监听浮窗显示事件（切换风险提示 / 就医服务 / 默认工具条）
      floatingWindowHandler = (event) => {
        const type = event.detail.type
        // 仅在从就医服务返回到默认视图时清除医院点和路线，避免其他工具切换误清空
        if (!type && prevFloating === 'medical-service') {
          nearbyResources.value = []
          if (markersLayer.value) {
            markersLayer.value.clearLayers()
          }
          clearRoute()
        }

        // 切换浮窗时清理 Element Plus 的全局消息与弹窗，避免来自其它模块（如紧急求助）的残留提示显示在地图页
        try {
          if (typeof ElMessage !== 'undefined' && ElMessage.closeAll) {
            ElMessage.closeAll()
          }
        } catch (e) { /* ignore */ }
        try {
          if (typeof ElNotification !== 'undefined' && ElNotification.closeAll) {
            ElNotification.closeAll()
          }
        } catch (e) { /* ignore */ }
        try {
          const wrappers = document.querySelectorAll('.el-message-box__wrapper')
          wrappers.forEach(w => w.parentNode && w.parentNode.removeChild(w))
        } catch (e) { /* ignore */ }
        try {
          const notifs = document.querySelectorAll('.el-notification')
          notifs.forEach(n => n.parentNode && n.parentNode.removeChild(n))
        } catch (e) { /* ignore */ }

        floatingWindow.value = type
        prevFloating = type
      }
      window.addEventListener('show-floating-window', floatingWindowHandler)
      
      // 监听路线规划事件
      routeHandler = (event) => {
        handleRoutePlan(event)
      }
      window.addEventListener('show-route', routeHandler)

      // 监听就医服务页推送的医院资源，在底图上展示
      resourcesHandler = (event) => {
        const resources = event.detail || []
        if (!Array.isArray(resources) || resources.length === 0) return
        
        // 仅当当前处于「就医服务」模式时才展示这些点位
        if (floatingWindow.value === 'medical-service') {
          nearbyResources.value = resources
          addMarkers(resources)
        }
      }
      window.addEventListener('show-resources', resourcesHandler)

      // 监听单个医院聚焦事件
      focusResourceHandler = (event) => {
        const item = event.detail
        if (item) {
          focusOnResource(item)
        }
      }
      window.addEventListener('focus-resource', focusResourceHandler)
    })

    onBeforeUnmount(() => {
      // 清理事件监听器
      if (resizeTimer) {
        clearTimeout(resizeTimer)
        resizeTimer = null
      }
      if (floatingWindowHandler) {
        window.removeEventListener('show-floating-window', floatingWindowHandler)
        floatingWindowHandler = null
      }
      if (routeHandler) {
        window.removeEventListener('show-route', routeHandler)
        routeHandler = null
      }
      if (resourcesHandler) {
        window.removeEventListener('show-resources', resourcesHandler)
        resourcesHandler = null
      }
      if (focusResourceHandler) {
        window.removeEventListener('focus-resource', focusResourceHandler)
        focusResourceHandler = null
      }
      // 清理图表
      if (fluLineChart.value) {
        fluLineChart.value.dispose()
        fluLineChart.value = null
      }
      if (riskPieChart.value) {
        riskPieChart.value.dispose()
        riskPieChart.value = null
      }
      // 清理地图
      if (map.value) {
        map.value.remove()
        map.value = null
      }
    })

    return {
      nearbyResources,
      riskLevels,
      detailVisible,
      detailInfo,
      activeCollapse,
      riskTab,
      fluMonthlyData,
      knowledgeVisible,
      homeKnowledgeCards,
      floatingWindow,
      searchForm,
      formatDistance,
      searchAllResources,
      clearSearch,
      locateCurrent,
      searchResources,
      focusOnResource,
      viewDetail,
      resetView,
      loadRiskData,
      getRiskTagType,
      clearRoute,
      drawRoute
    }
  }
}
</script>

<style scoped>
.health-map-container {
  display: flex;
  height: 100%;
  width: 100vw;
  margin: 0;
  padding: 0;
}

.control-panel-content {
  width: 380px;
  padding: 12px;
  background: #1e3a5f;
  overflow-y: auto;
  border-right: 2px solid #2d4a6f;
}

.panel-risk {
  width: 620px;
}

.panel-medical {
  width: 700px;
}

.control-panel-content::-webkit-scrollbar {
  width: 6px;
}

.control-panel-content::-webkit-scrollbar-track {
  background: #1e3a5f;
}

.control-panel-content::-webkit-scrollbar-thumb {
  background: #3d5a7f;
  border-radius: 3px;
}

.control-collapse {
  border: none;
}

.control-collapse :deep(.el-collapse-item__header) {
  background: #2d4a6f;
  color: #fff;
  padding: 12px 15px;
  border: none;
  font-weight: bold;
}

.control-collapse :deep(.el-collapse-item__content) {
  background: #1e3a5f;
  padding: 15px;
  border-top: 1px solid #3d5a7f;
}

.control-section {
  color: rgba(255, 255, 255, 0.9);
}

.control-section :deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.8);
}

.control-section :deep(.el-input__inner),
.control-section :deep(.el-input-number__decrease),
.control-section :deep(.el-input-number__increase) {
  background: #2d4a6f;
  border-color: #3d5a7f;
  color: #fff;
}

.control-section .map-control-btns {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center; /* 居中对齐按钮组 */
}

.resource-list {
  max-height: 300px;
  overflow-y: auto;
  margin-top: 10px;
}

.resource-item {
  padding: 10px;
  margin-bottom: 8px;
  background: #2d4a6f;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.resource-item:hover {
  background: #3d5a7f;
  transform: translateX(5px);
}

.resource-name {
  font-weight: bold;
  color: #fff;
  margin-bottom: 5px;
}

.resource-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.resource-address {
  color: rgba(255, 255, 255, 0.6);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-distance {
  float: right;
  color: rgba(255,255,255,0.6);
  font-size: 12px;
  margin-left: 8px;
}
.resource-distance-inline {
  color: rgba(255,255,255,0.6);
  font-size: 12px;
  margin-left: 8px;
}

/* 地图控制按钮统一样式：等宽、统一高度、垂直间距 */
.control-section .map-control-btns :deep(.el-button) {
  width: 220px;
  max-width: 90%;
  min-height: 42px;
  box-sizing: border-box;
  border-radius: 6px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 16px;
  text-align: center;
}
.control-section .map-control-btns :deep(.el-button + .el-button) {
  margin-top: 10px;
}

.risk-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: inline-block;
}

.legend-color.high-risk {
  background: #ff0000;
}

.legend-color.medium-risk {
  background: #ffaa00;
}

.legend-color.low-risk {
  background: #00ff00;
}

.risk-list {
  max-height: 300px;
  overflow-y: auto;
  margin-top: 10px;
}

.risk-item {
  padding: 10px;
  margin-bottom: 8px;
  background: #2d4a6f;
  border-radius: 4px;
}

.risk-community {
  font-weight: bold;
  color: #fff;
  margin-bottom: 5px;
}

.risk-level {
  display: flex;
  align-items: center;
  gap: 10px;
}

.risk-cases {
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}

.risk-tabs :deep(.el-tabs__header) {
  margin: 0;
}

.risk-tabs :deep(.el-tabs__item) {
  color: rgba(255, 255, 255, 0.7);
  padding: 0 15px;
}

.risk-tabs :deep(.el-tabs__item.is-active) {
  color: #409eff;
}

.risk-tabs :deep(.el-tabs__active-bar) {
  background-color: #409eff;
}

.map-shell {
  flex: 1;
  min-width: 0;
  height: 100%;
  position: relative;
}

.map-container {
  width: 100%;
  height: 100%;
  background: #0f1e2e;
}

.map-insight-panel {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 360px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  pointer-events: none;
  z-index: 500; /* 确保在地图之上 */
}

.chart-card {
  background: rgba(15, 23, 42, 0.92);
  border: 1px solid rgba(56, 189, 248, 0.4);
  box-shadow: 0 0 18px rgba(37, 99, 235, 0.45);
  border-radius: 6px;
  padding: 8px 10px 20px; /* 增加下内边距以给图例留出空间 */
  pointer-events: auto;
  overflow: visible; /* 允许图例超出容器显示 */
}

.chart-title {
  font-size: 13px;
  color: #e5f2ff;
  margin-bottom: 4px;
}

.chart-body {
  width: 100%;
  height: 220px; /* 增高图表容器，避免图例覆盖下方文字 */
}

.custom-legend {
  display: flex;
  justify-content: center;
  gap: 18px;
  margin-top: 8px;
}
.custom-legend .legend-item {
  display:flex;
  align-items:center;
  gap:6px;
  color:#9ca3af;
  font-size:13px;
}
.custom-legend .legend-box {
  width:18px;
  height:10px;
  border-radius:3px;
  display:inline-block;
}
.custom-legend .legend-box.high-risk { background:#5b8ff9; }
.custom-legend .legend-box.medium-risk { background:#8bd46f; }
.custom-legend .legend-box.low-risk { background:#f6c85f; }

.knowledge-summary {
  cursor: pointer;
}

.knowledge-list {
  list-style: none;
  padding: 0;
  margin: 4px 0 6px;
  max-height: 110px;
  overflow-y: auto;
}

.knowledge-list li {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #e5e7eb;
  padding: 2px 0;
}

.knowledge-list .disease-type {
  color: #9ca3af;
}

.knowledge-footer {
  font-size: 11px;
  color: #38bdf8;
  text-align: right;
}

/* Leaflet地图样式覆盖 */
:deep(.leaflet-container) {
  background: #0f1e2e;
}

:deep(.leaflet-popup-content-wrapper) {
  background: #2d4a6f;
  color: #fff;
  border-radius: 4px;
}

:deep(.leaflet-popup-tip) {
  background: #2d4a6f;
}

/* 浮窗样式 */
.floating-window {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80%;
  max-width: 900px;
  max-height: 85vh;
  background: rgba(15, 23, 42, 0.98);
  border: 2px solid rgba(56, 189, 248, 0.5);
  box-shadow: 0 0 40px rgba(37, 99, 235, 0.6);
  border-radius: 8px;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.floating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: linear-gradient(to right, rgba(37, 99, 235, 0.9), rgba(59, 130, 246, 0.4));
  border-bottom: 1px solid rgba(56, 189, 248, 0.35);
  color: #e5f2ff;
  font-weight: 600;
  font-size: 16px;
}

.close-icon {
  cursor: pointer;
  font-size: 20px;
  transition: color 0.3s;
}

.close-icon:hover {
  color: #fff;
}

.floating-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.risk-alert-window {
  border-color: rgba(56, 189, 248, 0.5);
}

.medical-service-window {
  border-color: rgba(56, 189, 248, 0.5);
}

/* 过渡动画优化 */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
