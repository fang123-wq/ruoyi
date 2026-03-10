<template>
  <div class="app-container maintenance-detail-page" v-loading="loading">
    <div class="hero" v-if="workOrder.id">
      <div>
        <div class="breadcrumb-text">运维管理 / 维修工单 / 工单详情</div>
        <h1>{{ workOrder.workOrderId }}</h1>
        <div class="hero-meta">
          <el-tag size="small" :type="statusTagMap[workOrder.status] || 'info'">{{ statusLabel(workOrder.status) }}</el-tag>
          <el-tag size="small" effect="plain">{{ reportTypeLabel(workOrder.reportType) }}</el-tag>
          <el-tag size="small" effect="dark" :type="urgencyTagMap[workOrder.urgencyLevel] || 'info'">{{ urgencyLabel(workOrder.urgencyLevel) }}</el-tag>
        </div>
      </div>
      <div class="hero-actions">
        <el-button @click="$router.push('/maintenance/workorder')">返回列表</el-button>
        <el-button type="primary" plain @click="handleExport">导出</el-button>
        <el-button
          v-if="workOrder.status !== 'finished' && workOrder.status !== 'closed'"
          type="warning"
          @click="openAssignDialog"
        >
          {{ workOrder.status === 'pending' ? '分配工单' : '重新分配' }}
        </el-button>
        <el-button
          v-if="workOrder.status === 'acceptance'"
          type="success"
          @click="openAcceptDialog"
        >
          验收确认
        </el-button>
        <el-button
          v-if="workOrder.status !== 'closed'"
          type="danger"
          plain
          @click="handleClose"
        >
          关闭工单
        </el-button>
      </div>
    </div>

    <el-row :gutter="16" v-if="workOrder.id">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>报修信息</span>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="报修人">{{ workOrder.reporterName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ workOrder.reporterPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="报修部门">{{ workOrder.reporterDeptName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系人">{{ workOrder.emergencyContact || '-' }}</el-descriptions-item>
            <el-descriptions-item label="发现时间">{{ parseTime(workOrder.discoveryTime, '{y}-{m}-{d} {h}:{i}:{s}') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="影响范围">{{ impactLabel(workOrder.impactScope) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>故障信息</span>
          </div>
          <div class="fault-grid">
            <div class="fault-item">
              <span>故障位置</span>
              <strong>{{ workOrder.faultLocation || '-' }}</strong>
            </div>
            <div class="fault-item">
              <span>故障设备</span>
              <strong>{{ workOrder.faultDevice || '-' }}</strong>
            </div>
            <div class="fault-item">
              <span>故障类型</span>
              <strong>{{ faultTypeLabel(workOrder.faultType) }}</strong>
            </div>
            <div class="fault-item">
              <span>优先级</span>
              <strong>{{ priorityLabel(workOrder.priorityLevel) }}</strong>
            </div>
          </div>
          <div class="desc-block">
            <h4>故障描述</h4>
            <p>{{ workOrder.faultDescription || '-' }}</p>
          </div>
          <div class="desc-block" v-if="workOrder.rootCauseAnalysis">
            <h4>原因分析</h4>
            <p>{{ workOrder.rootCauseAnalysis }}</p>
          </div>
        </el-card>

        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>现场图片</span>
          </div>
          <div v-if="workOrder.faultImages" class="image-grid">
            <image-preview
              v-for="(src, index) in imageList(workOrder.faultImages)"
              :key="'fault-' + index"
              :src="src"
              width="118px"
              height="118px"
            />
          </div>
          <el-empty v-else description="暂无现场图片" :image-size="80" />
        </el-card>

        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>维修信息</span>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="维修部门">{{ workOrder.maintenanceUnit || '-' }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ workOrder.leaderName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="维修人员">{{ workOrder.maintenanceUserName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="维修类型">{{ workOrder.maintenanceType || '-' }}</el-descriptions-item>
            <el-descriptions-item label="分配时间">{{ parseTime(workOrder.assignTime, '{y}-{m}-{d} {h}:{i}:{s}') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="预计完成">{{ parseTime(workOrder.expectedCompletionTime, '{y}-{m}-{d} {h}:{i}:{s}') || '-' }}</el-descriptions-item>
            <el-descriptions-item label="验收人">{{ workOrder.acceptUserName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="验收时间">{{ parseTime(workOrder.acceptTime, '{y}-{m}-{d} {h}:{i}:{s}') || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>材料与费用</span>
          </div>
          <el-table :data="workOrder.materials || []" border>
            <el-table-column label="材料名称" prop="materialName" min-width="180" />
            <el-table-column label="规格" prop="materialSpec" min-width="160" />
            <el-table-column label="数量" prop="quantity" width="100" />
          </el-table>
          <div class="cost-grid">
            <div class="cost-card">
              <span>人工费</span>
              <strong>¥ {{ money(workOrder.laborCost) }}</strong>
            </div>
            <div class="cost-card">
              <span>材料费</span>
              <strong>¥ {{ money(workOrder.materialCost) }}</strong>
            </div>
            <div class="cost-card">
              <span>其他费用</span>
              <strong>¥ {{ money(workOrder.extraCost) }}</strong>
            </div>
            <div class="cost-card total">
              <span>总费用</span>
              <strong>¥ {{ money(workOrder.totalCost) }}</strong>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="panel-card">
          <div slot="header" class="card-header">
            <span>维修反馈图片</span>
          </div>
          <div v-if="workOrder.repairImages" class="image-grid">
            <image-preview
              v-for="(src, index) in imageList(workOrder.repairImages)"
              :key="'repair-' + index"
              :src="src"
              width="118px"
              height="118px"
            />
          </div>
          <el-empty v-else description="暂无维修反馈图片" :image-size="80" />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="panel-card side-card">
          <div slot="header" class="card-header">
            <span>进度时间轴</span>
          </div>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in workOrder.progressList || []"
              :key="index"
              :type="timelineType(item.tone)"
              :timestamp="parseTime(item.actionTime, '{y}-{m}-{d} {h}:{i}:{s}')"
              placement="top"
            >
              <div class="timeline-title">{{ item.nodeLabel }}</div>
              <div class="timeline-meta">{{ item.operatorName || '-' }} / {{ item.actionType || '-' }}</div>
              <div class="timeline-content">{{ item.content || '-' }}</div>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <el-card shadow="never" class="panel-card side-card">
          <div slot="header" class="card-header">
            <span>当前状态</span>
          </div>
          <div class="status-summary">
            <div class="summary-line">
              <span>工单状态</span>
              <strong>{{ statusLabel(workOrder.status) }}</strong>
            </div>
            <div class="summary-line">
              <span>高优先级</span>
              <strong>{{ workOrder.highPriority ? '是' : '否' }}</strong>
            </div>
            <div class="summary-line">
              <span>维修部门</span>
              <strong>{{ workOrder.maintenanceUnit || '未分配' }}</strong>
            </div>
            <div class="summary-line">
              <span>预计完成</span>
              <strong>{{ parseTime(workOrder.expectedCompletionTime, '{m}-{d} {h}:{i}') || '-' }}</strong>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog :title="workOrder.status === 'pending' ? '分配工单' : '重新分配'" :visible.sync="assignOpen" width="520px">
      <el-form ref="assignFormRef" :model="assignForm" :rules="assignRules" label-width="100px">
        <el-form-item label="维修部门" prop="maintenanceDeptId">
          <el-select v-model="assignForm.maintenanceDeptId" filterable placeholder="请选择维修部门" style="width: 100%" @change="handleAssignDeptChange">
            <el-option v-for="item in deptOptions" :key="item.id" :label="item.fullLabel" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="leaderUserId">
          <el-select v-model="assignForm.leaderUserId" filterable clearable placeholder="请选择负责人" style="width: 100%">
            <el-option v-for="item in filteredUserOptions" :key="'leader-' + item.userId" :label="userOptionLabel(item)" :value="item.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="维修人员" prop="maintenanceUserId">
          <el-select v-model="assignForm.maintenanceUserId" filterable clearable placeholder="请选择维修人员" style="width: 100%">
            <el-option v-for="item in filteredUserOptions" :key="'worker-' + item.userId" :label="userOptionLabel(item)" :value="item.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计完成" prop="expectedCompletionTime">
          <el-date-picker
            v-model="assignForm.expectedCompletionTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="assignOpen = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="验收确认" :visible.sync="acceptOpen" width="760px">
      <el-form ref="acceptFormRef" :model="acceptForm" :rules="acceptRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="验收人">
              <el-input v-model="acceptForm.acceptUserName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="维修反馈图" prop="repairImages">
              <image-upload v-model="acceptForm.repairImages" :limit="5" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <div class="accept-header">
              <span>材料清单</span>
              <el-button size="mini" type="text" @click="addMaterial">新增材料</el-button>
            </div>
            <el-table :data="acceptForm.materials" border>
              <el-table-column label="材料名称" min-width="160">
                <template slot-scope="{ row }">
                  <el-input v-model="row.materialName" />
                </template>
              </el-table-column>
              <el-table-column label="规格" min-width="150">
                <template slot-scope="{ row }">
                  <el-input v-model="row.materialSpec" />
                </template>
              </el-table-column>
              <el-table-column label="数量" width="100">
                <template slot-scope="{ row }">
                  <el-input-number v-model="row.quantity" :min="1" :controls="false" style="width: 100%" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template slot-scope="{ $index }">
                  <el-button type="text" size="mini" @click="removeMaterial($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-col>
          <el-col :span="8">
            <el-form-item label="人工费" prop="laborCost">
              <el-input-number v-model="acceptForm.laborCost" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="材料费" prop="materialCost">
              <el-input-number v-model="acceptForm.materialCost" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="其他费用" prop="extraCost">
              <el-input-number v-model="acceptForm.extraCost" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="acceptOpen = false">取消</el-button>
        <el-button type="primary" @click="submitAccept">确认验收</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { download } from '@/utils/request'
import ImagePreview from '@/components/ImagePreview'
import ImageUpload from '@/components/ImageUpload'
import { listUser, getUserProfile, deptTreeSelect } from '@/api/system/user'
import {
  getWorkOrder,
  assignWorkOrder,
  reassignWorkOrder,
  acceptWorkOrder,
  closeWorkOrder
} from '@/api/maintenance/workorder'

export default {
  name: 'MaintenanceWorkorderDetail',
  components: { ImagePreview, ImageUpload },
  data() {
    return {
      loading: false,
      assignOpen: false,
      acceptOpen: false,
      workOrder: {
        materials: [],
        progressList: []
      },
      deptOptions: [],
      userOptions: [],
      currentUser: {},
      assignForm: {
        maintenanceDeptId: undefined,
        maintenanceUnit: '',
        leaderUserId: undefined,
        maintenanceUserId: undefined,
        expectedCompletionTime: ''
      },
      acceptForm: {
        id: undefined,
        acceptUserId: undefined,
        acceptUserName: '',
        repairImages: '',
        laborCost: 0,
        materialCost: 0,
        extraCost: 0,
        materials: []
      },
      assignRules: {
        maintenanceDeptId: [{ required: true, message: '请选择维修部门', trigger: 'change' }],
        maintenanceUserId: [{ required: true, message: '请选择维修人员', trigger: 'change' }],
        expectedCompletionTime: [{ required: true, message: '请选择预计完成时间', trigger: 'change' }]
      },
      acceptRules: {
        repairImages: [{ required: true, message: '请上传维修反馈图片', trigger: 'change' }]
      },
      statusTagMap: {
        pending: 'danger',
        processing: 'warning',
        acceptance: 'primary',
        finished: 'success',
        closed: 'info'
      },
      urgencyTagMap: {
        normal: 'info',
        urgent: 'warning',
        critical: 'danger'
      }
    }
  },
  computed: {
    currentId() {
      return this.$route.query.id || this.$route.params.id
    },
    filteredUserOptions() {
      if (!this.assignForm.maintenanceDeptId) {
        return this.userOptions
      }
      const deptId = Number(this.assignForm.maintenanceDeptId)
      return this.userOptions.filter(item => Number(item.deptId) === deptId)
    }
  },
  created() {
    this.loadDepts()
    this.loadUsers()
    this.loadProfile()
    this.getDetail()
  },
  methods: {
    getDetail() {
      if (!this.currentId) {
        return
      }
      this.loading = true
      getWorkOrder(this.currentId).then(response => {
        this.workOrder = response.data || { materials: [], progressList: [] }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    loadDepts() {
      deptTreeSelect().then(response => {
        this.deptOptions = this.flattenDeptTree(response.data || [])
      })
    },
    loadUsers() {
      listUser({ pageNum: 1, pageSize: 200 }).then(response => {
        this.userOptions = response.rows || []
      })
    },
    loadProfile() {
      getUserProfile().then(response => {
        this.currentUser = response.data || {}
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
    imageList(value) {
      return value ? value.split(',').filter(Boolean) : []
    },
    openAssignDialog() {
      this.assignForm = {
        maintenanceDeptId: this.workOrder.maintenanceDeptId,
        maintenanceUnit: this.workOrder.maintenanceUnit || '',
        leaderUserId: this.workOrder.leaderUserId,
        maintenanceUserId: this.workOrder.maintenanceUserId,
        expectedCompletionTime: this.workOrder.expectedCompletionTime || ''
      }
      this.assignOpen = true
    },
    handleAssignDeptChange(value) {
      const target = this.deptOptions.find(item => Number(item.id) === Number(value))
      this.assignForm.maintenanceUnit = target ? target.label : ''
      if (this.filteredUserOptions.every(item => Number(item.userId) !== Number(this.assignForm.maintenanceUserId))) {
        this.assignForm.maintenanceUserId = undefined
      }
      if (this.filteredUserOptions.every(item => Number(item.userId) !== Number(this.assignForm.leaderUserId))) {
        this.assignForm.leaderUserId = undefined
      }
    },
    submitAssign() {
      this.$refs.assignFormRef.validate(valid => {
        if (!valid) {
          return
        }
        const payload = {
          id: this.workOrder.id,
          maintenanceDeptId: this.assignForm.maintenanceDeptId,
          maintenanceUnit: this.assignForm.maintenanceUnit,
          leaderUserId: this.assignForm.leaderUserId,
          maintenanceUserId: this.assignForm.maintenanceUserId,
          expectedCompletionTime: this.assignForm.expectedCompletionTime
        }
        const request = this.workOrder.status === 'pending'
          ? assignWorkOrder(payload)
          : reassignWorkOrder(payload)
        request.then(() => {
          this.$modal.msgSuccess(this.workOrder.status === 'pending' ? '分配成功' : '重新分配成功')
          this.assignOpen = false
          this.getDetail()
        })
      })
    },
    openAcceptDialog() {
      this.acceptForm = {
        id: this.workOrder.id,
        acceptUserId: this.currentUser.userId,
        acceptUserName: this.currentUser.nickName || this.currentUser.userName || '',
        repairImages: this.workOrder.repairImages || '',
        laborCost: Number(this.workOrder.laborCost || 0),
        materialCost: Number(this.workOrder.materialCost || 0),
        extraCost: Number(this.workOrder.extraCost || 0),
        materials: JSON.parse(JSON.stringify(this.workOrder.materials || []))
      }
      if (!this.acceptForm.materials.length) {
        this.addMaterial()
      }
      this.acceptOpen = true
    },
    addMaterial() {
      this.acceptForm.materials.push({
        materialName: '',
        materialSpec: '',
        quantity: 1
      })
    },
    removeMaterial(index) {
      this.acceptForm.materials.splice(index, 1)
    },
    submitAccept() {
      this.$refs.acceptFormRef.validate(valid => {
        if (!valid) {
          return
        }
        const payload = {
          id: this.acceptForm.id,
          acceptUserId: this.acceptForm.acceptUserId,
          acceptUserName: this.acceptForm.acceptUserName,
          repairImages: this.acceptForm.repairImages,
          laborCost: this.acceptForm.laborCost,
          materialCost: this.acceptForm.materialCost,
          extraCost: this.acceptForm.extraCost,
          materials: this.acceptForm.materials.filter(item => item.materialName)
        }
        acceptWorkOrder(payload).then(() => {
          this.$modal.msgSuccess('验收成功')
          this.acceptOpen = false
          this.getDetail()
        })
      })
    },
    handleExport() {
      download('/maintenance/workorder/export', { selectedIds: String(this.workOrder.id) }, `${this.workOrder.workOrderId || 'workorder'}.xlsx`)
    },
    handleClose() {
      this.$modal.confirm(`确认关闭工单“${this.workOrder.workOrderId}”吗？`).then(() => {
        return closeWorkOrder(this.workOrder.id)
      }).then(() => {
        this.$modal.msgSuccess('工单已关闭')
        this.getDetail()
      }).catch(() => {})
    },
    money(value) {
      return Number(value || 0).toFixed(2)
    },
    timelineType(value) {
      return {
        success: 'success',
        warning: 'warning',
        info: 'primary'
      }[value] || 'primary'
    },
    reportTypeLabel(value) {
      return {
        user: '用户报修',
        inspection: '巡检上报',
        backend: '后台上报'
      }[value] || '-'
    },
    faultTypeLabel(value) {
      return {
        device: '设备故障',
        facility: '设施损坏',
        pipe: '管道漏水',
        circuit: '电路问题',
        other: '其他'
      }[value] || value || '-'
    },
    statusLabel(value) {
      return {
        draft: '草稿',
        pending: '待处理',
        processing: '处理中',
        acceptance: '待验收',
        finished: '已完成',
        closed: '已关闭'
      }[value] || value || '-'
    },
    urgencyLabel(value) {
      return {
        normal: '一般',
        urgent: '紧急',
        critical: '特急'
      }[value] || value || '-'
    },
    priorityLabel(value) {
      return {
        low: '低',
        medium: '中',
        high: '高',
        urgent: '紧急'
      }[value] || value || '-'
    },
    impactLabel(value) {
      return {
        minor: '轻微',
        medium: '中等',
        serious: '严重',
        critical: '重大'
      }[value] || value || '-'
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
.maintenance-detail-page {
  background:
    radial-gradient(circle at top left, rgba(63, 124, 255, 0.12), transparent 26%),
    linear-gradient(180deg, #f5f7fb 0%, #edf2fb 100%);
  min-height: calc(100vh - 84px);
}

.hero {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  margin-bottom: 16px;
  padding: 22px 24px;
  border-radius: 22px;
  background: linear-gradient(135deg, #24324a, #314764 56%, #466b8a 110%);
  color: #fff;
}

.breadcrumb-text {
  font-size: 12px;
  letter-spacing: 0.12em;
  opacity: 0.72;
  margin-bottom: 10px;
}

.hero h1 {
  margin: 0 0 12px;
  font-size: 30px;
}

.hero-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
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
  font-size: 16px;
  font-weight: 600;
  color: #24324a;
}

.fault-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 14px;
}

.fault-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f6f8fc;
}

.fault-item span {
  display: block;
  margin-bottom: 6px;
  color: #8c94a3;
  font-size: 13px;
}

.fault-item strong {
  color: #24324a;
}

.desc-block {
  padding: 16px;
  border-radius: 16px;
  background: #fbfcfe;
  border: 1px solid #eef1f6;
  margin-bottom: 12px;
}

.desc-block:last-child {
  margin-bottom: 0;
}

.desc-block h4 {
  margin: 0 0 10px;
  color: #24324a;
}

.desc-block p {
  margin: 0;
  color: #5f6b80;
  line-height: 1.8;
}

.image-grid {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.cost-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.cost-card {
  padding: 16px;
  border-radius: 16px;
  background: #f6f8fc;
}

.cost-card span {
  display: block;
  color: #7d8695;
  margin-bottom: 8px;
}

.cost-card strong {
  color: #24324a;
  font-size: 20px;
}

.cost-card.total {
  background: linear-gradient(135deg, #ffefe3, #fff8f1);
}

.cost-card.total strong {
  color: #d97706;
}

.side-card {
  position: sticky;
  top: 20px;
}

.timeline-title {
  font-weight: 600;
  color: #24324a;
}

.timeline-meta {
  color: #8c94a3;
  font-size: 12px;
  margin-top: 4px;
}

.timeline-content {
  margin-top: 6px;
  color: #5f6b80;
  line-height: 1.6;
}

.status-summary {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.summary-line {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eef1f6;
  color: #5f6b80;
}

.summary-line:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.summary-line strong {
  color: #24324a;
}

.accept-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: 600;
  color: #24324a;
}

@media (max-width: 1200px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .side-card {
    position: static;
  }

  .fault-grid,
  .cost-grid {
    grid-template-columns: 1fr;
  }
}
</style>
