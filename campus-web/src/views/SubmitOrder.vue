<template>
  <div>
    <el-card shadow="never">
      <template #header><b>发起报修工单</b><span class="hint">提交后系统会自动调用 AI 服务完成故障分类、紧急等级判定与摘要</span></template>
      <el-form :model="form" label-width="96px" style="max-width:720px">
        <el-form-item label="故障位置">
          <el-input v-model="form.faultLocation" placeholder="如：东校区3号宿舍楼302" />
        </el-form-item>
        <el-form-item label="场地类型">
          <el-select v-model="form.locationType" style="width:220px">
            <el-option v-for="t in types" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述">
          <el-input v-model="form.faultDesc" type="textarea" :rows="4"
                    placeholder="请描述故障现象，例如：宿舍空调漏水，地面全是水，影响正常使用" />
        </el-form-item>
        <el-form-item label="图片链接">
          <el-input v-model="form.imgUrl" placeholder="可选：粘贴故障照片 URL（演示用，未做文件上传）" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="可选" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">提交工单</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="result" shadow="never" class="result-card">
      <template #header><b>提交成功 · AI 辅助结果</b></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单号">{{ result.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag type="warning">{{ statusLabel(result.orderStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="AI 故障分类">
          <el-tag>{{ result.aiClassify }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="AI 紧急等级">
          <el-tag :type="levelType(result.aiLevel)">{{ levelLabel(result.aiLevel) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="AI 摘要" :span="2">{{ result.aiSummary }}</el-descriptions-item>
        <el-descriptions-item label="相似案例" :span="2">{{ result.aiCase }}</el-descriptions-item>
      </el-descriptions>
      <div class="mt">
        <el-button type="primary" plain @click="$router.push('/my-orders')">查看我的工单</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { submitOrder } from '../api'
import { statusLabel, levelLabel, levelType } from '../utils/format'

const types = ['宿舍', '教室', '实验室', '公共区域', '办公楼']
const loading = ref(false)
const result = ref(null)
const user = JSON.parse(localStorage.getItem('campus_user') || '{}')

const form = reactive({
  faultLocation: '',
  locationType: '宿舍',
  faultDesc: '',
  imgUrl: '',
  remark: ''
})

function reset() {
  form.faultLocation = ''
  form.locationType = '宿舍'
  form.faultDesc = ''
  form.imgUrl = ''
  form.remark = ''
  result.value = null
}

async function submit() {
  if (!form.faultDesc.trim()) {
    ElMessage.warning('请填写故障描述')
    return
  }
  loading.value = true
  try {
    const data = await submitOrder({
      ...form,
      userId: user.id,
      userName: user.realName,
      userPhone: user.phone
    })
    result.value = data
    ElMessage.success('工单提交成功')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.hint { font-size: 12px; color: #909399; margin-left: 10px; }
.result-card { margin-top: 16px; }
.mt { margin-top: 14px; }
</style>
