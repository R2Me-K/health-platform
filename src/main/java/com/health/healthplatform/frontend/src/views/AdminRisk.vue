<template>
  <div class="admin-risk">
    <div class="panel-column">
      <el-card class="panel-card">
        <template #header>
          <div class="card-header">
            <span>风险重新计算</span>
          </div>
        </template>

        <el-form :model="form" label-width="100px">
          <el-form-item label="疾病类型">
            <el-select v-model="form.diseaseType" placeholder="请选择疾病类型">
              <el-option label="流感" value="流感" />
              <el-option label="新冠" value="新冠" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="full-btn" :loading="loading" @click="recalculate">
              重新计算风险
            </el-button>
          </el-form-item>
        </el-form>

        <el-alert
          v-if="lastMessage"
          :title="lastMessage"
          type="success"
          show-icon
          style="margin-top: 12px"
        />
      </el-card>

      <el-card class="panel-card" style="margin-top: 16px">
        <template #header>
          <div class="card-header">
            <span>说明</span>
          </div>
        </template>
        <p class="desc-text">
          当前按钮会调用后端的“风险重新计算”接口，使用内置算法根据数据库中最新的病例和人口数据，生成各社区的高/中/低风险等级。
        </p>
        <p class="desc-text">
          后续可以在后端这里接入 ArcGIS 分析服务，把空间分析结果写入风险快照表，前端健康地图只读取最近一次的计算结果。
        </p>
      </el-card>
    </div>

    <div class="table-column">
      <el-card class="panel-card">
        <template #header>
          <div class="card-header">
            <span>本次计算结果预览</span>
          </div>
        </template>

        <el-table :data="risks" height="100%" style="width: 100%">
          <el-table-column prop="communityName" label="社区" />
          <el-table-column prop="districtName" label="行政区" />
          <el-table-column prop="riskLevel" label="风险等级">
            <template #default="scope">
              <el-tag
                :type="scope.row.riskLevel === '高风险' ? 'danger' : scope.row.riskLevel === '中风险' ? 'warning' : 'success'"
              >
                {{ scope.row.riskLevel }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="newCases" label="新增病例" />
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

export default {
  name: 'AdminRisk',
  setup() {
    const form = ref({
      diseaseType: '流感'
    })
    const loading = ref(false)
    const risks = ref([])
    const lastMessage = ref('')

    const recalculate = async () => {
      loading.value = true
      try {
        const res = await api.post('/api/admin/risk/recalculate', null, {
          params: { diseaseType: form.value.diseaseType }
        })
        if (res.data.code === 200) {
          risks.value = res.data.data || []
          lastMessage.value = res.data.message || '重新计算完成'
          ElMessage.success('风险重新计算完成')
        } else {
          ElMessage.error(res.data.message || '计算失败')
        }
      } catch (e) {
        ElMessage.error('计算失败')
      } finally {
        loading.value = false
      }
    }

    return {
      form,
      loading,
      risks,
      lastMessage,
      recalculate
    }
  }
}
</script>

<style scoped>
.admin-risk {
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

.desc-text {
  font-size: 13px;
  line-height: 1.6;
  color: rgba(226, 232, 240, 0.9);
  margin-bottom: 6px;
}

.panel-card :deep(.el-card__header) {
  background: linear-gradient(to right, rgba(37, 99, 235, 0.9), rgba(59, 130, 246, 0.4));
  border-bottom: 1px solid rgba(56, 189, 248, 0.35);
}
</style>


