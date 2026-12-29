<template>
  <div class="medical-service">
    <el-card class="panel-card">
      <template #header>
        <div class="card-header">
          <span>就医预约入口</span>
        </div>
      </template>
      <el-form :model="appointmentForm" label-width="120px" inline>
        <el-form-item label="选择区域">
          <el-select v-model="appointmentForm.area" placeholder="请选择区域" @change="loadHospitals">
            <el-option label="全部" value=""></el-option>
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
      </el-form>
      
      <el-table :data="hospitals" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="orgName" label="医院名称"></el-table-column>
        <el-table-column prop="orgLevel" label="等级"></el-table-column>
        <el-table-column prop="area" label="区域"></el-table-column>
        <el-table-column prop="address" label="地址"></el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button size="small" @click="viewHospitalDetail(scope.row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="planRoute(scope.row)">路线规划</el-button>
            <el-button size="small" type="success" @click="buyMedicine(scope.row)">购药链接</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 路线规划对话框 -->
    <el-dialog v-model="routeVisible" title="就医路线规划" width="600px">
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
  name: 'MedicalService',
  setup() {
    const appointmentForm = ref({
      area: ''
    })
    const hospitals = ref([])
    const routeVisible = ref(false)
    const routeForm = ref({
      startAddress: '',
      endAddress: '',
      avoidHighRisk: true
    })
    const routeInfo = ref(null)
    const currentHospital = ref(null)
    
    const loadHospitals = async () => {
      try {
        const res = await api.get('/api/medical-service/hospitals', {
          params: { area: appointmentForm.value.area }
        })
        if (res.data.code === 200) {
          hospitals.value = res.data.data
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
            routeForm.value.startAddress = '无法获取当前位置'
          }
        )
      }
    }
    
    const generateRoute = async () => {
      if (!currentHospital.value) return
      
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          async position => {
            try {
              const res = await api.post('/api/medical-service/plan-route', {
                startLng: position.coords.longitude,
                startLat: position.coords.latitude,
                endLng: currentHospital.value.lng,
                endLat: currentHospital.value.lat,
                orgId: currentHospital.value.orgId,
                avoidHighRisk: routeForm.value.avoidHighRisk
              })
              if (res.data.code === 200) {
                routeInfo.value = res.data.data
                ElMessage.success('路线规划成功')
              }
            } catch (error) {
              ElMessage.error('路线规划失败')
            }
          },
          error => {
            ElMessage.error('无法获取位置信息')
          }
        )
      }
    }
    
    const buyMedicine = (row) => {
      // 打开购药链接（示例：可以跳转到京东健康、阿里健康等）
      const medicineLinks = {
        '京东健康': 'https://yao.jd.com',
        '阿里健康': 'https://www.alihealth.cn',
        '1药网': 'https://www.111.com.cn'
      }
      
      ElMessageBox.confirm(
        '选择购药平台：',
        '购药链接',
        {
          confirmButtonText: '京东健康',
          cancelButtonText: '取消',
          distinguishCancelAndClose: true,
          type: 'info'
        }
      ).then(() => {
        window.open('https://yao.jd.com', '_blank')
      }).catch(() => {})
    }
    
    onMounted(() => {
      loadHospitals()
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
      buyMedicine
    }
  }
}
</script>

<style scoped>
.medical-service {
  padding: 16px 24px;
  height: 100%;
  background: radial-gradient(circle at top left, #183b5b 0, #020617 55%);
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
</style>

