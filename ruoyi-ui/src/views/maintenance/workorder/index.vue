<template>
  <div class="app-container maintenance-workorder-page">
    <el-row :gutter="16" class="stats-row">
      <el-col v-for="item in statCards" :key="item.key" :xs="24" :sm="12" :lg="4">
        <div class="stat-card">
          <div class="stat-icon" :style="{ background: item.bg, color: item.color }">
            <i :class="item.icon" />
          </div>
          <div class="stat-main">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="never" class="panel-card">
      <div class="panel-header">
        <div class="title-wrap">
          <h2>维修工单管理</h2>
          <p>联通报修上报、人员分配、验收闭环和图片附件。</p>
        </div>
        <div class="toolbar">
          <el-button type="primary" icon="el-icon-plus" size="mini" @click="goReport">新建上报</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="handleRefresh">刷新</el-button>
          <el-button icon="el-icon-download" size="mini" @click="handleExport">导出</el-button>
        </div>
      </div>

      <div class="status-tabs">
        <button
          v-for="item in statusTabs"
          :key="item.value"
          type="button"
          class="status-tab"
          :class="{ active: activeStatusTab === item.value }"
          @click="handleTabClick(item.value)"
        >
          {{ item.label }}
        </button>
      </div>

      <el-form ref="queryForm" :inline="true" :model="queryParams" label-width="82px" class="query-form">
        <el-form-item label="工单编号">
          <el-input v-model="queryParams.workOrderId" clearable placeholder="请输入工单编号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="报修人">
          <el-input v-model="queryParams.reporterName" clearable placeholder="请输入报修人" style="width: 180px" />
        </el-form-item>
        <el-form-item label="故障位置">
          <el-input v-model="queryParams.faultLocation" clearable placeholder="请输入故障位置" style="width: 180px" />
        </el-form-item>
        <el-form-item label="故障类型">
          <el-select v-model="queryParams.faultType" clearable placeholder="全部" style="width: 180px">
            <el-option v-for="item in faultTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="工单状态">
          <el-select v-model="queryParams.status" clearable placeholder="全部" style="width: 180px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-select v-model="queryParams.urgencyLevel" clearable placeholder="全部" style="width: 180px">
            <el-option v-for="item in urgencyOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="queryDateRange"
            type="daterange"
            value-format="yyyy-MM-dd"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh-left" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="panel-card table-card">
      <div class="table-toolbar">
        <div class="selected-info">已选 {{ multipleSelection.length }} 条</div>
        <div class="toolbar-actions">
          <el-button
            size="mini"
            plain
            :disabled="!multipleSelection.length"
            @click="openAssignDialog()"
          >
            批量分配
          </el-button>
          <el-button
            size="mini"
            plain
            :disabled="!multipleSelection.length"
            @click="handleBatchClose"
          >
            批量关闭
          </el-button>
          <el-button
            size="mini"
            plain
            :disabled="!multipleSelection.length"
            @click="handleExportSelected"
          >
            导出选中
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="workOrderList"
        row-key="id"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="workOrderId" label="工单编号" min-width="150">
          <template slot-scope="{ row }">
            <el-link type="primary" :underline="false" @click="handleDetail(row)">
              {{ row.workOrderId }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="报修信息" min-width="170">
          <template slot-scope="{ row }">
            <div class="reporter-cell">
              <div class="avatar-circle">{{ row.reporterName ? row.reporterName.slice(0, 1) : '报' }}</div>
              <div>
                <div class="reporter-name">{{ row.reporterName || '-' }}</div>
                <div class="reporter-sub">{{ row.reporterPhone || '-' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="上报来源" width="110">
          <template slot-scope="{ row }">
            <el-tag size="mini" effect="plain">{{ reportTypeLabel(row.reportType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporterDeptName" label="报修部门" min-width="120" />
        <el-table-column prop="faultLocation" label="故障位置" min-width="160" show-overflow-tooltip />
        <el-table-column prop="faultDevice" label="故障设备" min-width="120" show-overflow-tooltip />
        <el-table-column label="故障类型" width="110">
          <template slot-scope="{ row }">
            <el-tag size="mini" :type="faultTypeTagMap[row.faultType] || 'info'">
              {{ faultTypeLabel(row.faultType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="紧急程度" width="100">
          <template slot-scope="{ row }">
            <el-tag size="mini" effect="dark" :type="urgencyTagMap[row.urgencyLevel] || 'info'">
              {{ urgencyLabel(row.urgencyLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="工单状态" width="100">
          <template slot-scope="{ row }">
            <el-tag size="mini" effect="dark" :type="statusTagMap[row.status] || 'info'">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceUnit" label="维修部门" min-width="120" show-overflow-tooltip />
        <el-table-column prop="maintenanceUserName" label="维修人员" min-width="110" />
        <el-table-column label="发现时间" min-width="160">
          <template slot-scope="{ row }">
            {{ parseTime(row.discoveryTime, '{y}-{m}-{d} {h}:{i}') || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="预计完成" min-width="160">
          <template slot-scope="{ row }">
            {{ parseTime(row.expectedCompletionTime, '{y}-{m}-{d} {h}:{i}') || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template slot-scope="{ row }">
            <el-button size="mini" type="text" @click="handleDetail(row)">详情</el-button>
            <el-button size="mini" type="text" @click="openAssignDialog(row)">分配</el-button>
            <el-button size="mini" type="text" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="mini" type="text" @click="handleClose(row)">关闭</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />
    </el-card>

    <el-dialog
      :title="assignForm.ids.length > 1 ? '批量分配工单' : '分配工单'"
      :visible.sync="assignOpen"
      width="520px"
    >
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
            placeholder="请选择预计完成时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="assignOpen = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="编辑工单" :visible.sync="editOpen" width="640px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工单编号">
              <el-input v-model="editForm.workOrderId" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工单状态" prop="status">
              <el-select v-model="editForm.status" style="width: 100%">
                <el-option v-for="item in statusOptions" :key="'edit-' + item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急程度" prop="urgencyLevel">
              <el-select v-model="editForm.urgencyLevel" style="width: 100%">
                <el-option v-for="item in urgencyOptions" :key="'urgency-' + item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priorityLevel">
              <el-select v-model="editForm.priorityLevel" style="width: 100%">
                <el-option v-for="item in priorityOptions" :key="'priority-' + item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="故障位置" prop="faultLocation">
              <el-input v-model="editForm.faultLocation" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="故障设备" prop="faultDevice">
              <el-input v-model="editForm.faultDevice" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="故障描述" prop="faultDescription">
              <el-input v-model="editForm.faultDescription" type="textarea" :rows="4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计完成">
              <el-date-picker
                v-model="editForm.expectedCompletionTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高优先级">
              <el-switch v-model="editForm.highPriority" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="editForm.remark" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="editOpen = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { download } from '@/utils/request'
import Pagination from '@/components/Pagination'
import { listUser } from '@/api/system/user'
import { deptTreeSelect } from '@/api/system/user'
import {
  listWorkOrder,
  getWorkOrder,
  getWorkOrderStats,
  assignWorkOrder,
  updateWorkOrder,
  closeWorkOrder,
  batchAssignWorkOrder,
  batchCloseWorkOrder
} from '@/api/maintenance/workorder'

export default {
  name: 'MaintenanceWorkorder',
  components: { Pagination },
  data() {
    return {
      loading: false,
      assignOpen: false,
      editOpen: false,
      total: 0,
      activeStatusTab: 'all',
      workOrderList: [],
      multipleSelection: [],
      queryDateRange: this.getDefaultDateRange(),
      stats: {
        pendingCount: 0,
        processingCount: 0,
        finishedCount: 0,
        acceptanceCount: 0,
        urgentCount: 0,
        highPriorityCount: 0
      },
      deptOptions: [],
      userOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        workOrderId: '',
        reporterName: '',
        faultLocation: '',
        faultType: '',
        status: '',
        urgencyLevel: '',
        beginDate: '',
        endDate: '',
        selectedIds: ''
      },
      assignForm: {
        ids: [],
        maintenanceDeptId: undefined,
        maintenanceUnit: '',
        leaderUserId: undefined,
        maintenanceUserId: undefined,
        expectedCompletionTime: ''
      },
      editForm: {
        id: undefined,
        workOrderId: '',
        status: 'pending',
        urgencyLevel: 'normal',
        priorityLevel: 'medium',
        faultLocation: '',
        faultDevice: '',
        faultDescription: '',
        expectedCompletionTime: '',
        highPriority: false,
        remark: ''
      },
      statusTabs: [
        { label: '全部工单', value: 'all' },
        { label: '待处理', value: 'pending' },
        { label: '处理中', value: 'processing' },
        { label: '待验收', value: 'acceptance' },
        { label: '已完成', value: 'finished' },
        { label: '已关闭', value: 'closed' }
      ],
      faultTypeOptions: [
        { label: '设备故障', value: 'device' },
        { label: '设施损坏', value: 'facility' },
        { label: '管道漏水', value: 'pipe' },
        { label: '电路问题', value: 'circuit' },
        { label: '其他', value: 'other' }
      ],
      statusOptions: [
        { label: '待处理', value: 'pending' },
        { label: '处理中', value: 'processing' },
        { label: '待验收', value: 'acceptance' },
        { label: '已完成', value: 'finished' },
        { label: '已关闭', value: 'closed' },
        { label: '草稿', value: 'draft' }
      ],
      urgencyOptions: [
        { label: '一般', value: 'normal' },
        { label: '紧急', value: 'urgent' },
        { label: '特急', value: 'critical' }
      ],
      priorityOptions: [
        { label: '低', value: 'low' },
        { label: '中', value: 'medium' },
        { label: '高', value: 'high' },
        { label: '紧急', value: 'urgent' }
      ],
      faultTypeTagMap: {
        device: 'warning',
        facility: 'primary',
        pipe: 'danger',
        circuit: 'success',
        other: 'info'
      },
      urgencyTagMap: {
        normal: 'info',
        urgent: 'warning',
        critical: 'danger'
      },
      statusTagMap: {
        pending: 'danger',
        processing: 'warning',
        acceptance: 'primary',
        finished: 'success',
        closed: 'info',
        draft: ''
      },
      assignRules: {
        maintenanceDeptId: [
          { required: true, message: '请选择维修部门', trigger: 'change' }
        ],
        maintenanceUserId: [
          { required: true, message: '请选择维修人员', trigger: 'change' }
        ],
        expectedCompletionTime: [
          { required: true, message: '请选择预计完成时间', trigger: 'change' }
        ]
      },
      editRules: {
        status: [{ required: true, message: '请选择工单状态', trigger: 'change' }],
        urgencyLevel: [{ required: true, message: '请选择紧急程度', trigger: 'change' }],
        priorityLevel: [{ required: true, message: '请选择优先级', trigger: 'change' }],
        faultLocation: [{ required: true, message: '请输入故障位置', trigger: 'blur' }],
        faultDevice: [{ required: true, message: '请输入故障设备', trigger: 'blur' }],
        faultDescription: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
      }
    }
  },
  computed: {
    statCards() {
      return [
        { key: 'pending', label: '待处理', value: this.stats.pendingCount || 0, icon: 'el-icon-s-order', bg: '#fff3ef', color: '#ff6a57' },
        { key: 'processing', label: '处理中', value: this.stats.processingCount || 0, icon: 'el-icon-setting', bg: '#fff8e8', color: '#f59a23' },
        { key: 'acceptance', label: '待验收', value: this.stats.acceptanceCount || 0, icon: 'el-icon-s-check', bg: '#eef5ff', color: '#3f7cff' },
        { key: 'finished', label: '已完成', value: this.stats.finishedCount || 0, icon: 'el-icon-circle-check', bg: '#edf9ef', color: '#31b66a' },
        { key: 'urgent', label: '紧急工单', value: this.stats.urgentCount || 0, icon: 'el-icon-warning-outline', bg: '#fff1f1', color: '#eb5757' },
        { key: 'priority', label: '高优先级', value: this.stats.highPriorityCount || 0, icon: 'el-icon-star-on', bg: '#f4f0ff', color: '#805ad5' }
      ]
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
    this.getStats()
    this.getList()
    this.loadDeptOptions()
    this.loadUserOptions()
  },
  methods: {
    getDefaultDateRange() {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 30)
      return [this.parseTime(start, '{y}-{m}-{d}'), this.parseTime(end, '{y}-{m}-{d}')]
    },
    buildQuery() {
      const params = { ...this.queryParams }
      params.beginDate = this.queryDateRange && this.queryDateRange.length ? this.queryDateRange[0] : ''
      params.endDate = this.queryDateRange && this.queryDateRange.length ? this.queryDateRange[1] : ''
      return params
    },
    getList() {
      this.loading = true
      listWorkOrder(this.buildQuery()).then(response => {
        this.workOrderList = response.rows || []
        this.total = response.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    getStats() {
      getWorkOrderStats().then(response => {
        this.stats = response.data || this.stats
      })
    },
    loadDeptOptions() {
      deptTreeSelect().then(response => {
        const rows = response.data || []
        this.deptOptions = this.flattenDeptTree(rows)
      })
    },
    loadUserOptions() {
      listUser({ pageNum: 1, pageSize: 200 }).then(response => {
        this.userOptions = response.rows || []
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
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        workOrderId: '',
        reporterName: '',
        faultLocation: '',
        faultType: '',
        status: '',
        urgencyLevel: '',
        beginDate: '',
        endDate: '',
        selectedIds: ''
      }
      this.queryDateRange = this.getDefaultDateRange()
      this.activeStatusTab = 'all'
      this.multipleSelection = []
      this.getList()
    },
    handleTabClick(value) {
      this.activeStatusTab = value
      this.queryParams.status = value === 'all' ? '' : value
      this.queryParams.pageNum = 1
      this.getList()
    },
    handleSelectionChange(selection) {
      this.multipleSelection = selection || []
    },
    handleRefresh() {
      this.getStats()
      this.getList()
      this.$message.success('工单数据已刷新')
    },
    handleExport() {
      download('/maintenance/workorder/export', this.buildQuery(), `workorder_${Date.now()}.xlsx`)
    },
    handleExportSelected() {
      if (!this.multipleSelection.length) {
        this.$message.warning('请先选择工单')
        return
      }
      const params = this.buildQuery()
      params.selectedIds = this.multipleSelection.map(item => item.id).join(',')
      download('/maintenance/workorder/export', params, `workorder_selected_${Date.now()}.xlsx`)
    },
    goReport() {
      this.$router.push('/maintenance/report')
    },
    handleDetail(row) {
      this.$router.push({
        path: '/maintenance/workorder-detail',
        query: { id: row.id }
      })
    },
    openAssignDialog(row) {
      const ids = row ? [row.id] : this.multipleSelection.map(item => item.id)
      if (!ids.length) {
        this.$message.warning('请先选择要分配的工单')
        return
      }
      this.assignForm = {
        ids,
        maintenanceDeptId: row ? row.maintenanceDeptId : undefined,
        maintenanceUnit: row ? row.maintenanceUnit : '',
        leaderUserId: row ? row.leaderUserId : undefined,
        maintenanceUserId: row ? row.maintenanceUserId : undefined,
        expectedCompletionTime: row ? row.expectedCompletionTime : ''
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
          ids: this.assignForm.ids,
          maintenanceDeptId: this.assignForm.maintenanceDeptId,
          maintenanceUnit: this.assignForm.maintenanceUnit,
          leaderUserId: this.assignForm.leaderUserId,
          maintenanceUserId: this.assignForm.maintenanceUserId,
          expectedCompletionTime: this.assignForm.expectedCompletionTime
        }
        const request = payload.ids.length > 1
          ? batchAssignWorkOrder(payload)
          : assignWorkOrder({
              id: payload.ids[0],
              maintenanceDeptId: payload.maintenanceDeptId,
              maintenanceUnit: payload.maintenanceUnit,
              leaderUserId: payload.leaderUserId,
              maintenanceUserId: payload.maintenanceUserId,
              expectedCompletionTime: payload.expectedCompletionTime
            })
        request.then(() => {
          this.$modal.msgSuccess('分配成功')
          this.assignOpen = false
          this.getStats()
          this.getList()
        })
      })
    },
    openEditDialog(row) {
      getWorkOrder(row.id).then(response => {
        const data = response.data || {}
        this.editForm = {
          id: data.id,
          workOrderId: data.workOrderId,
          status: data.status || 'pending',
          urgencyLevel: data.urgencyLevel || 'normal',
          priorityLevel: data.priorityLevel || 'medium',
          faultLocation: data.faultLocation || '',
          faultDevice: data.faultDevice || '',
          faultDescription: data.faultDescription || '',
          expectedCompletionTime: data.expectedCompletionTime || '',
          highPriority: !!data.highPriority,
          remark: data.remark || ''
        }
        this.editOpen = true
      })
    },
    submitEdit() {
      this.$refs.editFormRef.validate(valid => {
        if (!valid) {
          return
        }
        updateWorkOrder(this.editForm).then(() => {
          this.$modal.msgSuccess('保存成功')
          this.editOpen = false
          this.getStats()
          this.getList()
        })
      })
    },
    handleClose(row) {
      this.$modal.confirm(`确认关闭工单“${row.workOrderId}”吗？`).then(() => {
        return closeWorkOrder(row.id)
      }).then(() => {
        this.$modal.msgSuccess('工单已关闭')
        this.getStats()
        this.getList()
      }).catch(() => {})
    },
    handleBatchClose() {
      if (!this.multipleSelection.length) {
        this.$message.warning('请先选择工单')
        return
      }
      const ids = this.multipleSelection.map(item => item.id)
      this.$modal.confirm(`确认批量关闭 ${ids.length} 条工单吗？`).then(() => {
        return batchCloseWorkOrder({ ids })
      }).then(() => {
        this.$modal.msgSuccess('批量关闭成功')
        this.getStats()
        this.getList()
      }).catch(() => {})
    },
    reportTypeLabel(value) {
      return {
        user: '用户报修',
        inspection: '巡检上报',
        backend: '后台上报'
      }[value] || '用户报修'
    },
    faultTypeLabel(value) {
      return {
        device: '设备故障',
        facility: '设施损坏',
        pipe: '管道漏水',
        circuit: '电路问题',
        other: '其他'
      }[value] || value
    },
    statusLabel(value) {
      return {
        draft: '草稿',
        pending: '待处理',
        processing: '处理中',
        acceptance: '待验收',
        finished: '已完成',
        closed: '已关闭'
      }[value] || value
    },
    urgencyLabel(value) {
      return {
        normal: '一般',
        urgent: '紧急',
        critical: '特急'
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
.maintenance-workorder-page {
  background: #f5f7fb;
  min-height: calc(100vh - 84px);
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  height: 92px;
  margin-bottom: 16px;
  padding: 18px 20px;
  border: 1px solid #eef1f6;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(15, 35, 95, 0.06);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}

.stat-label {
  font-size: 14px;
  color: #7d8695;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 34px;
  line-height: 1;
  font-weight: 700;
  color: #1f2d3d;
}

.panel-card {
  margin-bottom: 16px;
  border: 1px solid #eef1f6;
  border-radius: 18px;
  box-shadow: 0 10px 28px rgba(15, 35, 95, 0.06);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.title-wrap h2 {
  margin: 0 0 8px;
  font-size: 22px;
  color: #24324a;
}

.title-wrap p {
  margin: 0;
  color: #7d8695;
}

.toolbar {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: flex-start;
}

.status-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.status-tab {
  padding: 10px 14px;
  border: 0;
  border-radius: 999px;
  background: #f3f6fb;
  color: #546075;
  cursor: pointer;
  font-weight: 600;
}

.status-tab.active {
  background: linear-gradient(135deg, #ff9a3c, #ff7b54);
  color: #fff;
}

.query-form {
  display: flex;
  flex-wrap: wrap;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.selected-info {
  color: #7d8695;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.reporter-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar-circle {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4b8bff, #76a8ff);
  color: #fff;
  font-weight: 700;
}

.reporter-name {
  color: #24324a;
  font-weight: 600;
}

.reporter-sub {
  margin-top: 2px;
  font-size: 12px;
  color: #8c94a3;
}

@media (max-width: 1200px) {
  .panel-header,
  .table-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
