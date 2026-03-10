package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 维修工单对象 mt_work_order
 */
public class MtWorkOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "工单编号")
    private String workOrderId;

    @Excel(name = "报修类型")
    private String reportType;

    private Long reporterUserId;

    private Long reporterDeptId;

    private String reporterDeptName;

    @Excel(name = "报修人")
    private String reporterName;

    @Excel(name = "联系电话")
    private String reporterPhone;

    @Excel(name = "紧急联系人")
    private String emergencyContact;

    @Excel(name = "故障位置")
    private String faultLocation;

    @Excel(name = "故障设备")
    private String faultDevice;

    @Excel(name = "故障类型")
    private String faultType;

    @Excel(name = "故障描述")
    private String faultDescription;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "发现时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date discoveryTime;

    @Excel(name = "影响范围")
    private String impactScope;

    @Excel(name = "原因分析")
    private String rootCauseAnalysis;

    @Excel(name = "优先级")
    private String priorityLevel;

    private String faultImages;

    private String repairImages;

    @Excel(name = "紧急程度")
    private String urgencyLevel;

    @Excel(name = "工单状态")
    private String status;

    private Long maintenanceDeptId;

    @Excel(name = "维修单位")
    private String maintenanceUnit;

    private Long leaderUserId;

    @Excel(name = "负责人")
    private String leaderName;

    private Long maintenanceUserId;

    @Excel(name = "维修人员")
    private String maintenanceUserName;

    private Long acceptUserId;

    @Excel(name = "验收人")
    private String acceptUserName;

    @Excel(name = "维修类型")
    private String maintenanceType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "分配时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date assignTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "预计完成时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expectedCompletionTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "完成时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "验收时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date acceptTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "关闭时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date closeTime;

    @Excel(name = "人工费")
    private BigDecimal laborCost;

    @Excel(name = "材料费")
    private BigDecimal materialCost;

    @Excel(name = "其他费用")
    private BigDecimal extraCost;

    @Excel(name = "总费用")
    private BigDecimal totalCost;

    @Excel(name = "高优先级")
    private Boolean highPriority;

    private String materialsJson;

    private String progressJson;

    private List<MtWorkOrderMaterial> materials;

    private List<MtWorkOrderProgress> progressList;

    private Long[] selectedIdsArray;

    private String selectedIds;

    private String beginDate;

    private String endDate;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getWorkOrderId()
    {
        return workOrderId;
    }

    public void setWorkOrderId(String workOrderId)
    {
        this.workOrderId = workOrderId;
    }

    public String getReportType()
    {
        return reportType;
    }

    public void setReportType(String reportType)
    {
        this.reportType = reportType;
    }

    public Long getReporterUserId()
    {
        return reporterUserId;
    }

    public void setReporterUserId(Long reporterUserId)
    {
        this.reporterUserId = reporterUserId;
    }

    public Long getReporterDeptId()
    {
        return reporterDeptId;
    }

    public void setReporterDeptId(Long reporterDeptId)
    {
        this.reporterDeptId = reporterDeptId;
    }

    public String getReporterDeptName()
    {
        return reporterDeptName;
    }

    public void setReporterDeptName(String reporterDeptName)
    {
        this.reporterDeptName = reporterDeptName;
    }

    public String getReporterName()
    {
        return reporterName;
    }

    public void setReporterName(String reporterName)
    {
        this.reporterName = reporterName;
    }

    public String getReporterPhone()
    {
        return reporterPhone;
    }

    public void setReporterPhone(String reporterPhone)
    {
        this.reporterPhone = reporterPhone;
    }

    public String getEmergencyContact()
    {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact)
    {
        this.emergencyContact = emergencyContact;
    }

    public String getFaultLocation()
    {
        return faultLocation;
    }

    public void setFaultLocation(String faultLocation)
    {
        this.faultLocation = faultLocation;
    }

    public String getFaultDevice()
    {
        return faultDevice;
    }

    public void setFaultDevice(String faultDevice)
    {
        this.faultDevice = faultDevice;
    }

    public String getFaultType()
    {
        return faultType;
    }

    public void setFaultType(String faultType)
    {
        this.faultType = faultType;
    }

    public String getFaultDescription()
    {
        return faultDescription;
    }

    public void setFaultDescription(String faultDescription)
    {
        this.faultDescription = faultDescription;
    }

    public Date getDiscoveryTime()
    {
        return discoveryTime;
    }

    public void setDiscoveryTime(Date discoveryTime)
    {
        this.discoveryTime = discoveryTime;
    }

    public String getImpactScope()
    {
        return impactScope;
    }

    public void setImpactScope(String impactScope)
    {
        this.impactScope = impactScope;
    }

    public String getRootCauseAnalysis()
    {
        return rootCauseAnalysis;
    }

    public void setRootCauseAnalysis(String rootCauseAnalysis)
    {
        this.rootCauseAnalysis = rootCauseAnalysis;
    }

    public String getPriorityLevel()
    {
        return priorityLevel;
    }

    public void setPriorityLevel(String priorityLevel)
    {
        this.priorityLevel = priorityLevel;
    }

    public String getFaultImages()
    {
        return faultImages;
    }

    public void setFaultImages(String faultImages)
    {
        this.faultImages = faultImages;
    }

    public String getRepairImages()
    {
        return repairImages;
    }

    public void setRepairImages(String repairImages)
    {
        this.repairImages = repairImages;
    }

    public String getUrgencyLevel()
    {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String urgencyLevel)
    {
        this.urgencyLevel = urgencyLevel;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Long getMaintenanceDeptId()
    {
        return maintenanceDeptId;
    }

    public void setMaintenanceDeptId(Long maintenanceDeptId)
    {
        this.maintenanceDeptId = maintenanceDeptId;
    }

    public String getMaintenanceUnit()
    {
        return maintenanceUnit;
    }

    public void setMaintenanceUnit(String maintenanceUnit)
    {
        this.maintenanceUnit = maintenanceUnit;
    }

    public Long getLeaderUserId()
    {
        return leaderUserId;
    }

    public void setLeaderUserId(Long leaderUserId)
    {
        this.leaderUserId = leaderUserId;
    }

    public String getLeaderName()
    {
        return leaderName;
    }

    public void setLeaderName(String leaderName)
    {
        this.leaderName = leaderName;
    }

    public Long getMaintenanceUserId()
    {
        return maintenanceUserId;
    }

    public void setMaintenanceUserId(Long maintenanceUserId)
    {
        this.maintenanceUserId = maintenanceUserId;
    }

    public String getMaintenanceUserName()
    {
        return maintenanceUserName;
    }

    public void setMaintenanceUserName(String maintenanceUserName)
    {
        this.maintenanceUserName = maintenanceUserName;
    }

    public Long getAcceptUserId()
    {
        return acceptUserId;
    }

    public void setAcceptUserId(Long acceptUserId)
    {
        this.acceptUserId = acceptUserId;
    }

    public String getAcceptUserName()
    {
        return acceptUserName;
    }

    public void setAcceptUserName(String acceptUserName)
    {
        this.acceptUserName = acceptUserName;
    }

    public String getMaintenanceType()
    {
        return maintenanceType;
    }

    public void setMaintenanceType(String maintenanceType)
    {
        this.maintenanceType = maintenanceType;
    }

    public Date getAssignTime()
    {
        return assignTime;
    }

    public void setAssignTime(Date assignTime)
    {
        this.assignTime = assignTime;
    }

    public Date getExpectedCompletionTime()
    {
        return expectedCompletionTime;
    }

    public void setExpectedCompletionTime(Date expectedCompletionTime)
    {
        this.expectedCompletionTime = expectedCompletionTime;
    }

    public Date getFinishTime()
    {
        return finishTime;
    }

    public void setFinishTime(Date finishTime)
    {
        this.finishTime = finishTime;
    }

    public Date getAcceptTime()
    {
        return acceptTime;
    }

    public void setAcceptTime(Date acceptTime)
    {
        this.acceptTime = acceptTime;
    }

    public Date getCloseTime()
    {
        return closeTime;
    }

    public void setCloseTime(Date closeTime)
    {
        this.closeTime = closeTime;
    }

    public BigDecimal getLaborCost()
    {
        return laborCost;
    }

    public void setLaborCost(BigDecimal laborCost)
    {
        this.laborCost = laborCost;
    }

    public BigDecimal getMaterialCost()
    {
        return materialCost;
    }

    public void setMaterialCost(BigDecimal materialCost)
    {
        this.materialCost = materialCost;
    }

    public BigDecimal getExtraCost()
    {
        return extraCost;
    }

    public void setExtraCost(BigDecimal extraCost)
    {
        this.extraCost = extraCost;
    }

    public BigDecimal getTotalCost()
    {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost)
    {
        this.totalCost = totalCost;
    }

    public Boolean getHighPriority()
    {
        return highPriority;
    }

    public void setHighPriority(Boolean highPriority)
    {
        this.highPriority = highPriority;
    }

    public String getMaterialsJson()
    {
        return materialsJson;
    }

    public void setMaterialsJson(String materialsJson)
    {
        this.materialsJson = materialsJson;
    }

    public String getProgressJson()
    {
        return progressJson;
    }

    public void setProgressJson(String progressJson)
    {
        this.progressJson = progressJson;
    }

    public List<MtWorkOrderMaterial> getMaterials()
    {
        return materials;
    }

    public void setMaterials(List<MtWorkOrderMaterial> materials)
    {
        this.materials = materials;
    }

    public List<MtWorkOrderProgress> getProgressList()
    {
        return progressList;
    }

    public void setProgressList(List<MtWorkOrderProgress> progressList)
    {
        this.progressList = progressList;
    }

    public Long[] getSelectedIdsArray()
    {
        return selectedIdsArray;
    }

    public void setSelectedIdsArray(Long[] selectedIdsArray)
    {
        this.selectedIdsArray = selectedIdsArray;
    }

    public String getSelectedIds()
    {
        return selectedIds;
    }

    public void setSelectedIds(String selectedIds)
    {
        this.selectedIds = selectedIds;
    }

    public String getBeginDate()
    {
        return beginDate;
    }

    public void setBeginDate(String beginDate)
    {
        this.beginDate = beginDate;
    }

    public String getEndDate()
    {
        return endDate;
    }

    public void setEndDate(String endDate)
    {
        this.endDate = endDate;
    }
}
