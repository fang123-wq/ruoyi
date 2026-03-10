<template>
  <div class="app-container maintenance-report-page">
    <div class="hero">
      <div>
        <div class="hero-kicker">Maintenance Report</div>
        <h1>维修上报表单</h1>
        <p>把报修人、部门、现场图片、优先级和故障信息一次提交到维修工单中心。</p>
      </div>
      <div class="hero-actions">
        <el-button @click="$router.push('/maintenance/workorder')">返回列表</el-button>
        <el-button type="primary" @click="submitForm('report')">提交报修</el-button>
      </div>
    </div>

    <el-form ref="reportFormRef" :model="form" :rules="rules" label-width="100px">
      <el-row :gutter="16">
        <el-col :xs="24" :lg="16">
          <el-card shadow="never" class="panel-card">
            <div slot="header" class="card-header">
              <span>基础信息</span>
              <el-tag size="mini" effect="plain">{{ reportTypeLabel(form.reportType) }}</el-tag>
            </div>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="上报类型" prop="reportType">
                  <el-radio-group v-model="form.reportType">
                    <el-radio-button label="user">用户报修</el-radio-button>
                    <el-radio-button label="inspection">巡检上报</el-radio-button>
                    <el-radio-button label="backend">后台上报</el-radio-button>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="发现时间" prop="discoveryTime">
                  <el-date-picker
                    v-model="form.discoveryTime"
                    type="datetime"
                    value-format="yyyy-MM-dd HH:mm:ss"
                    placeholder="请选择发现时间"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="报修人" prop="reporterUserId">
                  <el-select v-model="form.reporterUserId" filterable placeholder="请选择报修人" style="width: 100%" @change="handleReporterChange">
                    <el-option v-for="item in userOptions" :key="item.userId" :label="userOptionLabel(item)" :value="item.userId" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话" prop="reporterPhone">
                  <el-input v-model="form.reporterPhone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="报修部门" prop="reporterDeptId">
                  <el-select v-model="form.reporterDeptId" filterable placeholder="请选择部门" style="width: 100%" @change="handleDeptChange">
                    <el-option v-for="item in deptOptions" :key="item.id" :label="item.fullLabel" :value="item.id" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="紧急联系人" prop="emergencyContact">
                  <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <el-card shadow="never" class="panel-card">
            <div slot="header" class="card-header">
              <span>故障信息</span>
            </div>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="故障位置" prop="faultLocation">
                  <el-input v-model="form.faultLocation" placeholder="如：研发楼 5F 配电间" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="故障设备" prop="faultDevice">
                  <el-input v-model="form.faultDevice" placeholder="请输入故障设备" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="故障类型" prop="faultType">
                  <el-select v-model="form.faultType" filterable placeholder="请选择故障类型" style="width: 100%">
                    <el-option v-for="item in faultTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="影响范围" prop="impactScope">
                  <el-select v-model="form.impactScope" placeholder="请选择影响范围" style="width: 100%">
                    <el-option v-for="item in impactOptions" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="24">
                <el-form-item label="故障描述" prop="faultDescription">
                  <el-input v-model="form.faultDescription" type="textarea" :rows="5" placeholder="请描述现场现象、影响范围和当前状态" />
                </el-form-item>
              </el-col>
              <el-col :span="24">
                <el-form-item label="原因分析">
                  <el-input v-model="form.rootCauseAnalysis" type="textarea" :rows="4" placeholder="可填写初步排查结果或原因分析" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <el-card shadow="never" class="panel-card">
            <div slot="header" class="card-header">
              <span>现场图片</span>
              <span class="card-tip">最多 5 张，支持 JPG / PNG</span>
            </div>
            <el-form-item label-width="0">
              <image-upload v-model="form.faultImages" :limit="5" />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="8">
          <el-card shadow="never" class="panel-card side-card">
            <div slot="header" class="card-header">
              <span>优先级设置</span>
            </div>
            <el-form-item label="紧急程度" prop="urgencyLevel">
              <el-radio-group v-model="form.urgencyLevel" class="stack-radio">
                <el-radio-button label="normal">一般</el-radio-button>
                <el-radio-button label="urgent">紧急</el-radio-button>
                <el-radio-button label="critical">特急</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="优先级" prop="priorityLevel">
              <el-radio-group v-model="form.priorityLevel" class="stack-radio">
                <el-radio-button label="low">低</el-radio-button>
                <el-radio-button label="medium">中</el-radio-button>
                <el-radio-button label="high">高</el-radio-button>
                <el-radio-button label="urgent">紧急</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-alert
              title="提交后会自动生成维修工单，并进入待处理队列。"
              type="info"
              :closable="false"
              show-icon
            />
            <div class="summary">
              <div class="summary-item">
                <span>当前报修人</span>
                <strong>{{ form.reporterName || '-' }}</strong>
              </div>
              <div class="summary-item">
                <span>所属部门</span>
                <strong>{{ form.reporterDeptName || '-' }}</strong>
              </div>
              <div class="summary-item">
                <span>图片数量</span>
                <strong>{{ imageCount }}</strong>
              </div>
            </div>
            <div class="footer-actions">
              <el-button size="medium" @click="resetForm">重置</el-button>
              <el-button size="medium" type="warning" @click="submitForm('draft')">保存草稿</el-button>
              <el-button size="medium" type="primary" @click="submitForm('report')">提交报修</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script>
import ImageUpload from '@/components/ImageUpload'
import { listUser, getUserProfile, deptTreeSelect } from '@/api/system/user'
import { saveWorkOrderDraft, submitWorkOrderReport } from '@/api/maintenance/workorder'

export default {
  name: 'MaintenanceReport',
  components: { ImageUpload },
  data() {
    return {
      userOptions: [],
      deptOptions: [],
      form: this.getDefaultForm(),
      rules: {
        reportType: [{ required: true, message: '请选择上报类型', trigger: 'change' }],
        discoveryTime: [{ required: true, message: '请选择发现时间', trigger: 'change' }],
        reporterUserId: [{ required: true, message: '请选择报修人', trigger: 'change' }],
        reporterPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        reporterDeptId: [{ required: true, message: '请选择报修部门', trigger: 'change' }],
        emergencyContact: [{ required: true, message: '请输入紧急联系人', trigger: 'blur' }],
        faultLocation: [{ required: true, message: '请输入故障位置', trigger: 'blur' }],
        faultDevice: [{ required: true, message: '请输入故障设备', trigger: 'blur' }],
        faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
        impactScope: [{ required: true, message: '请选择影响范围', trigger: 'change' }],
        faultDescription: [{ required: true, message: '请输入故障描述', trigger: 'blur' }],
        urgencyLevel: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
        priorityLevel: [{ required: true, message: '请选择优先级', trigger: 'change' }]
      },
      faultTypeOptions: [
        { label: '设备故障', value: 'device' },
        { label: '设施损坏', value: 'facility' },
        { label: '管道漏水', value: 'pipe' },
        { label: '电路问题', value: 'circuit' },
        { label: '其他', value: 'other' }
      ],
      impactOptions: [
        { label: '轻微', value: 'minor' },
        { label: '中等', value: 'medium' },
        { label: '严重', value: 'serious' },
        { label: '重大', value: 'critical' }
      ]
    }
  },
  computed: {
    imageCount() {
      return this.form.faultImages ? this.form.faultImages.split(',').filter(Boolean).length : 0
    }
  },
  created() {
    this.loadUsers()
    this.loadDepts()
    this.loadCurrentProfile()
  },
  methods: {
    getDefaultForm() {
      return {
        reportType: 'user',
        reporterUserId: undefined,
        reporterDeptId: undefined,
        reporterDeptName: '',
        reporterName: '',
        reporterPhone: '',
        emergencyContact: '',
        faultLocation: '',
        faultDevice: '',
        faultType: 'device',
        faultDescription: '',
        discoveryTime: this.parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}'),
        impactScope: 'minor',
        rootCauseAnalysis: '',
        urgencyLevel: 'urgent',
        priorityLevel: 'high',
        faultImages: ''
      }
    },
    loadUsers() {
      listUser({ pageNum: 1, pageSize: 200 }).then(response => {
        this.userOptions = response.rows || []
      })
    },
    loadDepts() {
      deptTreeSelect().then(response => {
        this.deptOptions = this.flattenDeptTree(response.data || [])
      })
    },
    loadCurrentProfile() {
      getUserProfile().then(response => {
        const user = response.data || {}
        const dept = user.dept || {}
        this.form.reporterUserId = user.userId
        this.form.reporterName = user.nickName || user.userName || ''
        this.form.reporterPhone = user.phonenumber || ''
        this.form.emergencyContact = user.nickName || user.userName || ''
        this.form.reporterDeptId = dept.deptId
        this.form.reporterDeptName = dept.deptName || ''
      })
    },
    flattenDeptTree(list, parentLabel = '') {
      const result = []
      list.forEach(item => {
        const fullLabel = parentLabel ? `${parentLabel} / ${item.label}` : item.label
        result.push({ id: item.id, label: item.label, fullLabel })
        if (item.children && item.children.length) {
          result.push(...this.flattenDeptTree(item.children, fullLabel))
        }
      })
      return result
    },
    handleReporterChange(userId) {
      const target = this.userOptions.find(item => Number(item.userId) === Number(userId))
      if (!target) {
        return
      }
      this.form.reporterName = target.nickName || target.userName || ''
      this.form.reporterPhone = target.phonenumber || ''
      this.form.emergencyContact = target.nickName || target.userName || ''
      this.form.reporterDeptId = target.deptId
      this.form.reporterDeptName = target.dept && target.dept.deptName ? target.dept.deptName : ''
    },
    handleDeptChange(deptId) {
      const target = this.deptOptions.find(item => Number(item.id) === Number(deptId))
      this.form.reporterDeptName = target ? target.label : ''
    },
    buildPayload() {
      return {
        ...this.form,
        highPriority: ['high', 'urgent'].includes(this.form.priorityLevel) || ['urgent', 'critical'].includes(this.form.urgencyLevel)
      }
    },
    submitForm(type) {
      this.$refs.reportFormRef.validate(valid => {
        if (!valid) {
          return
        }
        const request = type === 'draft'
          ? saveWorkOrderDraft(this.buildPayload())
          : submitWorkOrderReport(this.buildPayload())
        request.then(() => {
          this.$modal.msgSuccess(type === 'draft' ? '草稿已保存' : '报修已提交')
          this.$router.push('/maintenance/workorder')
        })
      })
    },
    resetForm() {
      this.form = this.getDefaultForm()
      this.$nextTick(() => {
        this.$refs.reportFormRef && this.$refs.reportFormRef.clearValidate()
      })
      this.loadCurrentProfile()
    },
    reportTypeLabel(value) {
      return {
        user: '用户报修',
        inspection: '巡检上报',
        backend: '后台上报'
      }[value] || value
    },
    userOptionLabel(user) {
      const deptName = user.dept && user.dept.deptName ? user.dept.deptName : ''
      const name = user.nickName || user.userName
      return deptName ? `${name} / ${deptName}` : name
    }
  }
}
</script>

<style lang="scss" scoped>
.maintenance-report-page {
  background:
    radial-gradient(circle at top right, rgba(255, 173, 96, 0.18), transparent 28%),
    linear-gradient(180deg, #f7f7fb 0%, #eef3fb 100%);
  min-height: calc(100vh - 84px);
}

.hero {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
  margin-bottom: 16px;
  padding: 22px 24px;
  border-radius: 22px;
  background: linear-gradient(135deg, #24324a, #355070 56%, #f59a23 140%);
  color: #fff;
}

.hero-kicker {
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  opacity: 0.75;
  margin-bottom: 10px;
}

.hero h1 {
  margin: 0 0 10px;
  font-size: 30px;
}

.hero p {
  margin: 0;
  max-width: 620px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.panel-card {
  margin-bottom: 16px;
  border: 1px solid #ebeff5;
  border-radius: 20px;
  box-shadow: 0 10px 28px rgba(15, 35, 95, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #24324a;
}

.card-tip {
  color: #7d8695;
  font-size: 12px;
  font-weight: 400;
}

.side-card {
  position: sticky;
  top: 20px;
}

.stack-radio {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.summary {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 16px;
  background: #f6f8fc;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
  color: #5f6b80;
}

.summary-item:last-child {
  margin-bottom: 0;
}

.summary-item strong {
  color: #24324a;
}

.footer-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 18px;
}

@media (max-width: 1200px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .side-card {
    position: static;
  }
}
</style>
