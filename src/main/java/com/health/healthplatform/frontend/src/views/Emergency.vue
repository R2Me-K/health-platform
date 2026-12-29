<template>
  <div class="emergency">
    <div class="emergency-center">
      <el-card class="emergency-card">
        <template #header>
          <div class="card-header">
            <span>紧急求助</span>
          </div>
        </template>
        <el-form :model="emergencyForm" label-width="100px">
          <!-- 联系电话已移除（演示模式，无需用户输入） -->
          <el-form-item label="患者症状">
            <div style="margin-bottom: 8px;">
              <el-tag
                v-for="term in symptomTerms"
                :key="term"
                @click="addSymptomTerm(term)"
                style="margin-right: 8px; margin-bottom: 8px; cursor: pointer;"
                effect="plain"
              >
                {{ term }}
              </el-tag>
            </div>
            <el-input
              v-model="emergencyForm.symptoms"
              type="textarea"
              :rows="4"
              placeholder="请简要描述患者症状，或点击上方常用术语快速输入"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <div style="display: flex; gap: 20px; justify-content: center; margin-top: 20px;">
              <el-button type="danger" size="large" @click="call120" style="min-width: 180px;">
                紧急呼叫120
              </el-button>
              <el-button type="warning" size="large" @click="callEmergencyContact" style="min-width: 180px;">
                紧急联系人电话
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

export default {
  name: 'Emergency',
  setup() {
    const emergencyForm = ref({
      symptoms: ''
    })
    const symptomTerms = ref(['发热', '咳嗽', '胸闷', '呼吸困难', '胸痛', '头晕', '恶心', '呕吐', '腹痛', '意识不清'])
    
    const addSymptomTerm = (term) => {
      if (emergencyForm.value.symptoms && !emergencyForm.value.symptoms.includes(term)) {
        emergencyForm.value.symptoms += '、' + term
      } else if (!emergencyForm.value.symptoms) {
        emergencyForm.value.symptoms = term
      }
    }
    
    const call120 = () => {
      // 演示模式：不发起真实拨号，仅提示并记录（如需要）
      ElMessageBox.confirm(
        '紧急呼叫120功能已触发（演示模式）。为了安全与测试，本系统不会实际拨打电话。是否记录此次求助信息？',
        '紧急呼叫（演示）',
        {
          confirmButtonText: '记录并确认',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(async () => {
        try {
          // 如果需要，可以在此处调用后端接口记录求助信息（目前仅本地提示）
          // await api.post('/api/emergency/report', { phone: emergencyForm.value.phone, symptoms: emergencyForm.value.symptoms })
          ElMessage.success('已记录求助信息（演示模式，不会实际拨打）')
        } catch (e) {
          ElMessage.error('记录失败')
        }
      }).catch(() => {
        ElMessage.info('已取消紧急呼叫')
      })
    }
    
    const callEmergencyContact = () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user || !user.emergencyContact || !user.emergencyPhone) {
        ElMessage.warning('请先在个人中心设置紧急联系人')
        return
      }
      
      ElMessageBox.confirm(
        `是否拨打紧急联系人电话？\n\n联系人：${user.emergencyContact}\n电话：${user.emergencyPhone}`,
        '紧急联系人',
        {
          confirmButtonText: '拨打',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        // 不真打，只提示
        ElMessage.info('紧急联系人电话功能已触发（演示模式，不会实际拨打）')
      })
    }
    
    return {
      emergencyForm,
      symptomTerms,
      addSymptomTerm,
      call120,
      callEmergencyContact
    }
  }
}
</script>

<style scoped>
.emergency {
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  height: 100%;
  background: radial-gradient(circle at top left, #183b5b 0, #020617 55%);
}

.emergency {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100%;
  padding: 40px 20px;
  background: radial-gradient(circle at top left, #183b5b 0, #020617 55%);
}

.emergency-center {
  width: 100%;
  max-width: 600px;
}

.emergency-card {
  background: rgba(15, 23, 42, 0.92);
  border: 1px solid rgba(248, 113, 113, 0.4);
  box-shadow: 0 0 25px rgba(248, 113, 113, 0.35);
}

.card-header {
  font-weight: 600;
  color: #fee2e2;
}

.emergency-card :deep(.el-card__header) {
  background: linear-gradient(to right, rgba(220, 38, 38, 0.9), rgba(248, 113, 113, 0.4));
  border-bottom: 1px solid rgba(248, 113, 113, 0.4);
}
</style>

