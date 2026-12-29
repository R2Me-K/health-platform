<template>
  <div class="personal-center">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>账号与信息管理</span>
              <el-button size="small" type="primary" @click="editMode = !editMode">
                {{ editMode ? '取消' : '修改' }}
              </el-button>
            </div>
          </template>
          <el-form :model="userForm" label-width="120px" style="max-width: 600px;">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled></el-input>
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userForm.realName" :disabled="!editMode"></el-input>
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" :disabled="!editMode"></el-input>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" :disabled="!editMode"></el-input>
            </el-form-item>
            <el-form-item label="身份证号">
              <el-input v-model="userForm.idCard" :disabled="!editMode"></el-input>
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="userForm.age" :min="1" :max="150" :disabled="!editMode"></el-input-number>
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="userForm.gender" :disabled="!editMode">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="userForm.address" type="textarea" :disabled="!editMode"></el-input>
            </el-form-item>
            <el-form-item label="紧急联系人">
              <el-input v-model="userForm.emergencyContact" :disabled="!editMode" placeholder="请输入紧急联系人姓名"></el-input>
            </el-form-item>
            <el-form-item label="紧急联系人电话">
              <el-input v-model="userForm.emergencyPhone" :disabled="!editMode" placeholder="请输入紧急联系人电话"></el-input>
            </el-form-item>
            <el-form-item v-if="editMode">
              <el-button type="primary" @click="updateUserInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>个人健康记录</template>
          <el-button type="primary" size="small" @click="showAddRecord = true" style="margin-bottom: 15px;">添加记录</el-button>
          <el-table :data="healthRecords" style="width: 100%;" max-height="400">
            <el-table-column prop="recordDate" label="日期" width="120"></el-table-column>
            <el-table-column prop="healthStatus" label="健康状态" width="100"></el-table-column>
            <el-table-column prop="temperature" label="体温" width="80"></el-table-column>
            <el-table-column prop="symptoms" label="症状"></el-table-column>
          </el-table>
        </el-card>
        
        <el-card style="margin-top: 20px;">
          <template #header>历史记录查询</template>
          <el-tabs>
            <el-tab-pane label="行程记录">
              <el-table :data="itineraries" style="width: 100%;" max-height="300">
                <el-table-column prop="location" label="地点"></el-table-column>
                <el-table-column prop="visitDate" label="日期" width="120"></el-table-column>
                <el-table-column prop="riskLevel" label="风险等级" width="100">
                  <template #default="scope">
                    <el-tag v-if="scope.row.riskLevel === '高风险'" type="danger">高风险</el-tag>
                    <el-tag v-else-if="scope.row.riskLevel === '中风险'" type="warning">中风险</el-tag>
                    <el-tag v-else type="success">低风险</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 添加健康记录对话框 -->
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
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

export default {
  name: 'PersonalCenter',
  setup() {
    const userForm = ref({})
    const healthRecords = ref([])
    const itineraries = ref([])
    const editMode = ref(false)
    const showAddRecord = ref(false)
    const recordForm = ref({
      recordDate: null,
      healthStatus: '',
      temperature: null,
      symptoms: '',
      notes: ''
    })
    
    const loadUserInfo = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) {
        ElMessage.warning('请先登录')
        return
      }
      
      try {
        const res = await api.get(`/api/user/${user.userId}`)
        if (res.data.code === 200) {
          userForm.value = res.data.data
        }
      } catch (error) {
        ElMessage.error('加载用户信息失败')
      }
    }
    
    const updateUserInfo = async () => {
      try {
        const res = await api.put('/api/user/update', userForm.value)
        if (res.data.code === 200) {
          ElMessage.success('更新成功')
          localStorage.setItem('user', JSON.stringify(userForm.value))
          editMode.value = false
        }
      } catch (error) {
        ElMessage.error('更新失败')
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
    
    const loadItineraries = async () => {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user) return
      
      try {
        const res = await api.get(`/api/risk/itinerary/${user.userId}`)
        if (res.data.code === 200) {
          itineraries.value = res.data.data
        }
      } catch (error) {
        console.error('加载行程记录失败', error)
      }
    }
    
    onMounted(() => {
      loadUserInfo()
      loadHealthRecords()
      loadItineraries()
    })
    
    return {
      userForm,
      healthRecords,
      itineraries,
      editMode,
      showAddRecord,
      recordForm,
      updateUserInfo,
      addHealthRecord
    }
  }
}
</script>

<style scoped>
.personal-center {
  padding: 20px;
}
</style>

