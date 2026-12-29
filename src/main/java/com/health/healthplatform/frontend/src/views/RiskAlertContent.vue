<template>
  <div class="risk-alert-content">
    <el-card class="panel-card">
      <template #header>
        <div class="card-header">
          <span>个人行程查询</span>
        </div>
      </template>
      <el-form :model="itineraryForm" label-width="90px">
        <el-form-item label="访问地点">
          <el-autocomplete
            v-model="itineraryForm.location"
            :fetch-suggestions="queryLocationSuggestions"
            placeholder="请输入地点或医院名称，可自动补全"
            clearable
            @select="handleLocationSelect"
            style="width: 100%;"
          >
            <template #default="{ item }">
              <div class="suggest-item">
                <div class="suggest-name">{{ item.value }}</div>
                <div class="suggest-desc" v-if="item.address">{{ item.address }}</div>
              </div>
            </template>
          </el-autocomplete>
        </el-form-item>
        <el-form-item label="访问日期">
          <el-date-picker v-model="itineraryForm.visitDate" type="date" placeholder="选择日期" style="width: 100%;"></el-date-picker>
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

    <el-card class="panel-card section-card">
      <template #header>
        <div class="card-header">
          <span>历史行程记录</span>
        </div>
      </template>
      <el-table :data="itineraries" style="width: 100%;" max-height="200">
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

    <el-card class="panel-card section-card">
      <template #header>
        <div class="card-header">
          <span>区域健康风险等级</span>
        </div>
      </template>
      <el-table :data="regionalRisks" style="width: 100%;" max-height="260">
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
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

export default {
  name: 'RiskAlertContent',
  setup() {
    const itineraryForm = ref({
      location: '',
      visitDate: null
    })
    const riskResult = ref('')
    const itineraries = ref([])
    const regionalRisks = ref([])
    const hospitalOptions = ref([])
    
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

    // 加载医院列表用于地点自动补全
    const loadHospitals = async () => {
      try {
        const res = await api.get('/api/medical-service/hospitals', {
          params: { area: '' }
        })
        if (res.data.code === 200) {
          hospitalOptions.value = res.data.data || []
        }
      } catch (error) {
        // 自动补全失败不影响主流程，静默处理即可
        console.error('加载医院列表失败', error)
      }
    }

    // 自动补全回调
    const queryLocationSuggestions = (queryString, cb) => {
      if (!queryString) {
        cb([])
        return
      }
      const keyword = queryString.trim()
      const results = hospitalOptions.value
        .filter(h => {
          const name = h.orgName || ''
          const area = h.area || ''
          const address = h.address || ''
          return (
            name.includes(keyword) ||
            area.includes(keyword) ||
            address.includes(keyword)
          )
        })
        .slice(0, 10)
        .map(h => ({
          value: h.orgName || h.address || '',
          address: h.address || ''
        }))
      cb(results)
    }

    const handleLocationSelect = (item) => {
      // 选中之后把名称填回表单，方便后端根据名称匹配社区/医院
      itineraryForm.value.location = item.value
    }
    
    onMounted(() => {
      loadItineraries()
      loadRegionalRisks()
      loadHospitals()
    })
    
    return {
      itineraryForm,
      riskResult,
      itineraries,
      regionalRisks,
      hospitalOptions,
      checkRisk,
      queryLocationSuggestions,
      handleLocationSelect
    }
  }
}
</script>

<style scoped>
.risk-alert-content {
  color: rgba(255, 255, 255, 0.9);
}

.panel-card {
  background: rgba(15, 23, 42, 0.92);
  border: 1px solid rgba(56, 189, 248, 0.35);
  box-shadow: 0 0 25px rgba(59, 130, 246, 0.35);
}

.section-card {
  margin-top: 16px;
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

.suggest-item {
  display: flex;
  flex-direction: column;
}

.suggest-name {
  font-size: 13px;
  color: #e5e7eb;
}

.suggest-desc {
  font-size: 12px;
  color: rgba(156, 163, 175, 0.9);
}
</style>

