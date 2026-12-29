<template>
  <div class="medical-service-content">
    <el-card class="panel-card">
      <template #header>
        <div class="card-header">
          <span>就医预约入口</span>
        </div>
      </template>
      <el-form :model="appointmentForm" label-width="120px" inline>
        <el-form-item label="选择区域">
          <el-select v-model="appointmentForm.area" placeholder="请选择区域" style="width:160px;">
            <el-option label="全部" value="全部"></el-option>
            <el-option label="东湖区" value="东湖区"></el-option>
            <el-option label="西湖区" value="西湖区"></el-option>
            <el-option label="红谷滩区" value="红谷滩区"></el-option>
            <el-option label="青山湖区" value="青山湖区"></el-option>
            <el-option label="青云谱区" value="青云谱区"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadHospitals">查询</el-button>
        </el-form-item>
        <el-form-item>
          <div style="color:#9ca3af; line-height:36px; margin-left:6px;">
            当前区域：<span style="color:#e6f0ff; font-weight:600;">{{ appointmentForm.area }}</span>
          </div>
        </el-form-item>
      </el-form>
      
      <el-table
        :data="hospitals"
        style="width: 100%; margin-top: 20px;"
        max-height="400"
        @row-click="handleRowClick"
      >
        <el-table-column prop="orgName" label="医院名称"></el-table-column>
        <el-table-column prop="orgLevel" label="等级"></el-table-column>
        <el-table-column prop="area" label="区域"></el-table-column>
        <el-table-column prop="address" label="地址"></el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button size="small" @click="viewHospitalDetail(scope.row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="planRoute(scope.row)">路线规划</el-button>
            <el-button size="small" type="success" @click="makeAppointment(scope.row)">预约</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div style="margin-top: 16px; text-align: right;">
        <el-button type="info" size="small" @click="openJdShop()">前往京东购药</el-button>
      </div>
    </el-card>
    
    <!-- 路线规划对话框 -->
    <el-dialog v-model="routeVisible" title="就医路线规划" width="600px" class="medical-route-dialog">
      <el-form :model="routeForm" label-width="120px">
        <el-form-item label="起点">
          <el-input v-model="routeForm.startAddress" disabled></el-input>
        </el-form-item>
        <el-form-item label="终点">
          <el-input v-model="routeForm.endAddress" disabled></el-input>
        </el-form-item>
        <el-form-item label="规避高风险区域">
          <el-switch v-model="routeForm.avoidHighRisk"></el-switch>
        </el-form-item>
        <el-form-item label="路线优先级">
          <el-radio-group v-model="routeForm.priority">
            <el-radio label="time">时间优先</el-radio>
            <el-radio label="risk">风险低优先</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="generateRoute">生成路线</el-button>
        </el-form-item>
      </el-form>
      
      <div v-if="routeInfo" style="margin-top: 20px;">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="距离">{{ routeInfo.route.distance }}</el-descriptions-item>
          <el-descriptions-item label="预计时间">{{ routeInfo.route.duration }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

export default {
  name: 'MedicalServiceContent',
  setup() {
    const appointmentForm = ref({
      area: '全部' // 默认选中“全部”，下拉框里会直接显示
    })
    const hospitals = ref([])
    const routeVisible = ref(false)
    const routeForm = ref({
      startAddress: '',
      endAddress: '',
      avoidHighRisk: true,
      priority: 'time' // 'time' | 'risk'
    })
    const routeInfo = ref(null)
    const currentHospital = ref(null)
    
    const loadHospitals = async () => {
      try {
        // 先获取全部医院（后端 org_info 视图 area 字段可能为空，直接在前端按地址匹配区域）
        const res = await api.get('/api/medical-service/hospitals')
        if (res.data.code === 200) {
          let list = res.data.data || []
          if (appointmentForm.value.area && appointmentForm.value.area !== '全部') {
            // 使用地址字段包含区域关键词进行过滤（更稳健于后端 area 字段）
            const areaKey = appointmentForm.value.area
            list = list.filter(h => h.address && h.address.includes(areaKey))
          }
          hospitals.value = list

          // 通知地图在底图上展示这些医院位置
          const resources = hospitals.value.map(h => ({
            id: h.orgId,
            name: h.orgName,
            address: h.address,
            type: 'hospital',
            lat: h.lat,
            lng: h.lng
          }))
          window.dispatchEvent(new CustomEvent('show-resources', { detail: resources }))
        }
      } catch (error) {
        ElMessage.error('加载医院列表失败')
      }
    }
    
    const viewHospitalDetail = async (row) => {
      try {
        const res = await api.get(`/api/medical-service/hospital/${row.orgId}`)
        if (res.data.code === 200) {
          const hospital = res.data.data
          ElMessageBox.alert(
            `医院名称：${hospital.orgName}\n等级：${hospital.orgLevel}\n地址：${hospital.address}\n电话：${hospital.contactPhone || '暂无'}\n官网：${hospital.website || '暂无'}`,
            '医院详情',
            { confirmButtonText: '确定' }
          )
        }
      } catch (error) {
        ElMessage.error('加载详情失败')
      }
    }
    
    const planRoute = (row) => {
      currentHospital.value = row
      routeForm.value.endAddress = row.address
      routeVisible.value = true
      
      // 获取当前位置
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          position => {
            routeForm.value.startAddress = `当前位置（${position.coords.longitude}, ${position.coords.latitude}）`
          },
          error => {
            // 回退：尝试从 localStorage 读取 HealthMap 保存的位置
            try {
              const cur = JSON.parse(localStorage.getItem('currentLocation') || 'null')
              if (cur && cur.lng && cur.lat) {
                routeForm.value.startAddress = `当前位置（${cur.lng}, ${cur.lat}）`
              } else if (cur && cur.lng === undefined && cur.lat === undefined && cur.lat !== undefined) {
                routeForm.value.startAddress = '无法获取当前位置信息'
              } else {
                routeForm.value.startAddress = '无法获取当前位置信息'
              }
            } catch (e) {
              routeForm.value.startAddress = '无法获取当前位置信息'
            }
          }
        )
      } else {
        // 浏览器不支持定位，尝试使用 localStorage 备份
        try {
          const cur = JSON.parse(localStorage.getItem('currentLocation') || 'null')
          if (cur && cur.lng && cur.lat) {
            routeForm.value.startAddress = `当前位置（${cur.lng}, ${cur.lat}）`
          } else {
            routeForm.value.startAddress = '无法获取当前位置信息'
          }
        } catch (e) {
          routeForm.value.startAddress = '无法获取当前位置信息'
        }
      }
    }
    
    const generateRoute = async () => {
      if (!currentHospital.value) return
      
      // 获取当前位置：优先使用浏览器定位，失败时尝试 localStorage 回退，仍失败则提示
      const doRequestWithCoords = async (lng, lat) => {
        try {
          const res = await api.post('/api/medical-service/plan-route', {
            startLng: lng,
            startLat: lat,
            endLng: currentHospital.value.lng,
            endLat: currentHospital.value.lat,
            orgId: currentHospital.value.orgId,
            avoidHighRisk: routeForm.value.avoidHighRisk,
            priority: routeForm.value.priority
          })
          if (res.data.code === 200) {
            routeInfo.value = res.data.data
            ElMessage.success('路线规划成功')
            
            // 通知地图组件显示路线
            const routeData = {
              startLat: lat,
              startLng: lng,
              endLat: currentHospital.value.lat,
              endLng: currentHospital.value.lng,
              route: res.data.data.route,
              targetOrg: res.data.data.targetOrg
            }
            window.dispatchEvent(new CustomEvent('show-route', { detail: routeData }))
          }
        } catch (error) {
          ElMessage.error('路线规划失败')
        }
      }

      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          async position => {
            await doRequestWithCoords(position.coords.longitude, position.coords.latitude)
          },
          async error => {
            try {
              const cur = JSON.parse(localStorage.getItem('currentLocation') || 'null')
              if (cur && cur.lng && cur.lat) {
                await doRequestWithCoords(cur.lng, cur.lat)
              } else {
                ElMessage.error('无法获取位置信息')
              }
            } catch (e) {
              ElMessage.error('无法获取位置信息')
            }
          }
        )
      } else {
        try {
          const cur = JSON.parse(localStorage.getItem('currentLocation') || 'null')
          if (cur && cur.lng && cur.lat) {
            await doRequestWithCoords(cur.lng, cur.lat)
          } else {
            ElMessage.error('无法获取位置信息')
          }
        } catch (e) {
          ElMessage.error('无法获取位置信息')
        }
      }
    }
    
    const buyMedicine = (row) => {
      // 如果传入 row，则以医院名为关键词搜索药品；否则打开京东药房首页
      if (row && row.orgName) {
        const keyword = `${row.orgName} 药品`
        const url = `https://search.jd.com/Search?keyword=${encodeURIComponent(keyword)}`
        window.open(url, '_blank')
      } else {
        window.open('https://yao.jd.com', '_blank')
      }
    }
    
    const makeAppointment = (row) => {
      // 简易演示：触发预约提示（可扩展为跳转到预约页或打开预约表单）
      ElMessageBox.confirm(
        `是否为【${row.orgName}】发起预约？`,
        '预约确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      ).then(() => {
        ElMessage.success('预约请求已发送（演示模式）')
      }).catch(() => {})
    }

    const openJdShop = (keyword) => {
      // 若传入关键词则跳转到京东搜索结果，否则根据选择区域构造关键词，默认搜索“感冒药”
      let q = keyword || (appointmentForm.value && appointmentForm.value.area && appointmentForm.value.area !== '全部' ? `${appointmentForm.value.area} 常用药` : '感冒药')
      const url = `https://search.jd.com/Search?keyword=${encodeURIComponent(q)}`
      window.open(url, '_blank')
    }
    
    onMounted(() => {
      // 默认不加载医院列表，等待用户点击「查询」后再加载并在地图上显示点位
    })
    
    return {
      appointmentForm,
      hospitals,
      routeVisible,
      routeForm,
      routeInfo,
      loadHospitals,
      viewHospitalDetail,
      planRoute,
      generateRoute,
      buyMedicine,
      makeAppointment,
      openJdShop,
      handleRowClick: (row) => {
        // 点击表格行时，在地图上高亮并定位到该医院
        if (row && row.lng && row.lat) {
          window.dispatchEvent(new CustomEvent('focus-resource', { detail: row }))
        }
      }
    }
  }
}
</script>

<style scoped>
.medical-service-content {
  color: rgba(255, 255, 255, 0.9);
}

.panel-card {
  background: rgba(15, 23, 42, 0.92);
  border: 1px solid rgba(56, 189, 248, 0.35);
  box-shadow: 0 0 25px rgba(59, 130, 246, 0.35);
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #e5f2ff;
}

.panel-card :deep(.el-card__header) {
  background: linear-gradient(to right, rgba(37, 99, 235, 0.9), rgba(59, 130, 246, 0.4));
  border-bottom: 1px solid rgba(56, 189, 248, 0.35);
}

/* 选择区域下拉框深色样式，确保已选文字清晰可见 */
.medical-service-content :deep(.el-select .el-input__wrapper) {
  background: #ffffff;
  border-color: #3d5f8f;
  box-shadow: none;
}

/* 选中项与占位符文本颜色，都用深色，确保在白底上可见 */
.medical-service-content :deep(.el-select .el-input__inner),
.medical-service-content :deep(.el-select .el-select__selected-item),
.medical-service-content :deep(.el-select .el-select__placeholder) {
  color: #111827;
  font-weight: 500;
}

/* 美化路线对话框 */
.medical-route-dialog :deep(.el-dialog__header) {
  background: #ffffff !important;
  color: #111827 !important;
  border-bottom: 1px solid #e5e7eb !important;
}
.medical-route-dialog :deep(.el-dialog__header) :deep(.el-dialog__title) {
  color: #111827 !important;
}
.medical-route-dialog :deep(.el-dialog__body) {
  background: #ffffff !important;
  color: #111827 !important;
  padding: 20px 24px !important;
  border-radius: 6px !important;
}
.medical-route-dialog :deep(.el-form-item__label) {
  color: #374151;
  width: 120px;
}
.medical-route-dialog :deep(.el-input__inner) {
  background: #ffffff;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
  color: #111827;
}
.medical-route-dialog :deep(.el-button--primary) {
  /* 使用默认 Element Plus 主色为白底样式，移除自定义渐变 */
  background: initial;
  border-color: initial;
  color: initial;
}
.medical-route-dialog :deep(.el-switch__core) {
  border-radius: 20px;
}
</style>

