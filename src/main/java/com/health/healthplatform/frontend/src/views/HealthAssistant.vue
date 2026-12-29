<template>
  <div class="health-assistant">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>健康知识推送</template>
          <el-form :model="knowledgeFilter" label-width="100px" inline>
            <el-form-item label="疾病类型">
              <el-select v-model="knowledgeFilter.diseaseType" placeholder="请选择" @change="loadKnowledge">
                <el-option label="全部" value=""></el-option>
                <el-option label="呼吸道疾病" value="呼吸道疾病"></el-option>
                <el-option label="心血管疾病" value="心血管疾病"></el-option>
                <el-option label="消化疾病" value="消化疾病"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="季节">
              <el-select v-model="knowledgeFilter.season" placeholder="请选择" @change="loadKnowledge">
                <el-option label="全部" value=""></el-option>
                <el-option label="冬季" value="冬季"></el-option>
                <el-option label="春季" value="春季"></el-option>
                <el-option label="夏季" value="夏季"></el-option>
                <el-option label="秋季" value="秋季"></el-option>
              </el-select>
            </el-form-item>
          </el-form>
          
          <el-card v-for="card in knowledgeCards" :key="card.cardId" style="margin-top: 10px;">
            <template #header>
              <div style="display: flex; justify-content: space-between;">
                <span>{{ card.diseaseName }}</span>
                <el-button size="small" @click="viewKnowledgeDetail(card)">查看详情</el-button>
              </div>
            </template>
            <p><strong>核心特点：</strong>{{ card.coreFeatures }}</p>
            <p><strong>高发人群：</strong>{{ card.highRiskGroup }}</p>
            <p><strong>高发时间：</strong>{{ card.highRiskTime }}</p>
          </el-card>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>个人健康记录</template>
          <el-button type="primary" @click="showAddRecord = true">添加记录</el-button>
          
          <el-table :data="healthRecords" style="width: 100%; margin-top: 20px;">
            <el-table-column prop="recordDate" label="日期"></el-table-column>
            <el-table-column prop="healthStatus" label="健康状态"></el-table-column>
            <el-table-column prop="temperature" label="体温"></el-table-column>
            <el-table-column prop="symptoms" label="症状"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 添加记录对话框 -->
    <el-dialog v-model="showAddRecord" title="添加健康记录" width="500px">
      <el-form :model="recordForm" label-width="100px">
        <el-form-item label="记录日期">
          <el-date-picker v-model="recordForm.recordDate" type="date" placeholder="选择日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="健康状态">
          <el-select v-model="recordForm.healthStatus" placeholder="请选择">
            <el-option label="良好" value="良好"></el-option>
            <el-option label="一般" value="一般"></el-option>
            <el-option label="不适" value="不适"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="体温">
          <el-input-number v-model="recordForm.temperature" :precision="1" :min="35" :max="42"></el-input-number>
        </el-form-item>
        <el-form-item label="症状">
          <el-input v-model="recordForm.symptoms" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="recordForm.notes" type="textarea" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddRecord = false">取消</el-button>
        <el-button type="primary" @click="addHealthRecord">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 知识详情对话框 -->
    <el-dialog v-model="knowledgeDetailVisible" :title="currentKnowledge.diseaseName" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="疾病类型">{{ currentKnowledge.diseaseType }}</el-descriptions-item>
        <el-descriptions-item label="是否传染">{{ currentKnowledge.isInfectious === 1 ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="核心特点" :span="2">{{ currentKnowledge.coreFeatures }}</el-descriptions-item>
        <el-descriptions-item label="高发人群" :span="2">{{ currentKnowledge.highRiskGroup }}</el-descriptions-item>
        <el-descriptions-item label="高发时间" :span="2">{{ currentKnowledge.highRiskTime }}</el-descriptions-item>
        <el-descriptions-item label="传播方式" :span="2">{{ currentKnowledge.transmissionMode || '无' }}</el-descriptions-item>
        <el-descriptions-item label="预防方法" :span="2">{{ currentKnowledge.preventionMethods }}</el-descriptions-item>
        <el-descriptions-item label="治疗方法" :span="2">{{ currentKnowledge.treatmentMethods }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

export default {
  name: 'HealthAssistant',
  setup() {
    const knowledgeFilter = ref({
      diseaseType: '',
      season: ''
    })
    const knowledgeCards = ref([])
    const healthRecords = ref([])
    const showAddRecord = ref(false)
    const knowledgeDetailVisible = ref(false)
    const currentKnowledge = ref({})
    
    const recordForm = ref({
      recordDate: null,
      healthStatus: '',
      temperature: null,
      symptoms: '',
      notes: ''
    })
    
    const loadKnowledge = async () => {
      try {
        const res = await api.get('/api/knowledge/list', {
          params: knowledgeFilter.value
        })
        if (res.data.code === 200) {
          knowledgeCards.value = res.data.data.slice(0, 5) // 只显示前5条
        }
      } catch (error) {
        ElMessage.error('加载知识卡片失败')
      }
    }
    
    const loadHealthRecords = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) return
      
      try {
        const res = await api.get(`/api/health-record/user/${user.userId}`)
        if (res.data.code === 200) {
          healthRecords.value = res.data.data
        }
      } catch (error) {
        console.error('加载健康记录失败', error)
      }
    }
    
    const addHealthRecord = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        const res = await api.post('/api/health-record/add', {
          ...recordForm.value,
          userId: user.userId
        })
        if (res.data.code === 200) {
          ElMessage.success('添加成功')
          showAddRecord.value = false
          recordForm.value = {
            recordDate: null,
            healthStatus: '',
            temperature: null,
            symptoms: '',
            notes: ''
          }
          loadHealthRecords()
        }
      } catch (error) {
        ElMessage.error('添加失败')
      }
    }
    
    const viewKnowledgeDetail = (card) => {
      currentKnowledge.value = card
      knowledgeDetailVisible.value = true
    }
    
    onMounted(() => {
      loadKnowledge()
      loadHealthRecords()
    })
    
    return {
      knowledgeFilter,
      knowledgeCards,
      healthRecords,
      showAddRecord,
      knowledgeDetailVisible,
      currentKnowledge,
      recordForm,
      loadKnowledge,
      loadHealthRecords,
      addHealthRecord,
      viewKnowledgeDetail
    }
  }
}
</script>

<style scoped>
.health-assistant {
  padding: 20px;
}
</style>

