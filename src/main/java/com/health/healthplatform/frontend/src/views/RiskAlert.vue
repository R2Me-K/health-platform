<template>
  <div class="risk-alert">
    <div class="panel-column">
      <el-card class="panel-card">
        <template #header>
          <div class="card-header">
            <span>个人行程查询</span>
          </div>
        </template>
          <el-form :model="itineraryForm" label-width="120px">
            <el-form-item label="访问地点">
              <el-input v-model="itineraryForm.location" placeholder="请输入访问地点"></el-input>
            </el-form-item>
            <el-form-item label="访问日期">
              <el-date-picker v-model="itineraryForm.visitDate" type="date" placeholder="选择日期"></el-date-picker>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="full-btn" @click="checkRisk">检查风险</el-button>
            </el-form-item>
          </el-form>
          
          <el-alert
            v-if="riskResult"
            :title="riskResult"
            :type="riskResult.includes('高风险') ? 'error' : riskResult.includes('中风险') ? 'warning' : 'success'"
            style="margin-top: 20px;"
          ></el-alert>
        </el-card>

      <el-card class="panel-card" style="margin-top: 16px;">
        <template #header>
          <div class="card-header">
            <span>历史行程记录</span>
          </div>
        </template>
          <el-table :data="itineraries" style="width: 100%">
            <el-table-column prop="location" label="地点"></el-table-column>
            <el-table-column prop="visitDate" label="日期"></el-table-column>
            <el-table-column prop="riskLevel" label="风险等级">
              <template #default="scope">
                <el-tag v-if="scope.row.riskLevel === '高风险'" type="danger">高风险</el-tag>
                <el-tag v-else-if="scope.row.riskLevel === '中风险'" type="warning">中风险</el-tag>
                <el-tag v-else type="success">低风险</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
    </div>

    <div class="table-column">
      <el-card class="panel-card">
        <template #header>
          <div class="card-header">
            <span>区域健康风险等级</span>
          </div>
        </template>
      <el-table :data="regionalRisks" style="width: 100%">
        <el-table-column prop="districtName" label="行政区"></el-table-column>
        <el-table-column prop="communityName" label="社区"></el-table-column>
        <el-table-column prop="riskLevel" label="风险等级">
          <template #default="scope">
            <el-tag v-if="scope.row.riskLevel === '高风险'" type="danger">高风险</el-tag>
            <el-tag v-else-if="scope.row.riskLevel === '中风险'" type="warning">中风险</el-tag>
            <el-tag v-else type="success">低风险</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="newCases" label="新增病例"></el-table-column>
        <el-table-column prop="riskScore" label="风险得分"></el-table-column>
      </el-table>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

export default {
  name: 'RiskAlert',
  setup() {
    const itineraryForm = ref({
      location: '',
      visitDate: null
    })
    const riskResult = ref('')
    const itineraries = ref([])
    const regionalRisks = ref([])
    
    const checkRisk = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) {
        ElMessage.warning('请先登录')
        return
      }
      
      if (!itineraryForm.value.location || !itineraryForm.value.visitDate) {
        ElMessage.warning('请填写完整信息')
        return
      }
      
      try {
        const res = await api.post('/api/risk/check-itinerary', null, {
          params: {
            userId: user.userId,
            location: itineraryForm.value.location,
            visitDate: itineraryForm.value.visitDate
          }
        })
        if (res.data.code === 200) {
          riskResult.value = `该区域风险等级：${res.data.data}`
          loadItineraries()
        }
      } catch (error) {
        ElMessage.error('检查失败')
      }
    }
    
    const loadItineraries = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) return
      
      try {
        const res = await api.get(`/api/risk/itinerary/${user.userId}`)
        if (res.data.code === 200) {
          itineraries.value = res.data.data
        }
      } catch (error) {
        console.error('加载行程失败', error)
      }
    }
    
    const loadRegionalRisks = async () => {
      try {
        const res = await api.get('/api/risk/regional-risk')
        if (res.data.code === 200) {
          regionalRisks.value = res.data.data
        }
      } catch (error) {
        ElMessage.error('加载区域风险失败')
      }
    }
    
    onMounted(() => {
      loadItineraries()
      loadRegionalRisks()
    })
    
    return {
      itineraryForm,
      riskResult,
      itineraries,
      regionalRisks,
      checkRisk
    }
  }
}
</script>

<style scoped>
.risk-alert {
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  height: 100%;
  background: radial-gradient(circle at top left, #183b5b 0, #020617 55%);
}

.panel-column {
  width: 360px;
  display: flex;
  flex-direction: column;
}

.table-column {
  flex: 1;
  min-width: 0;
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

.full-btn {
  width: 100%;
}

.panel-card :deep(.el-card__header) {
  background: linear-gradient(to right, rgba(37, 99, 235, 0.9), rgba(59, 130, 246, 0.4));
  border-bottom: 1px solid rgba(56, 189, 248, 0.35);
}
</style>

