package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.MtWorkOrder;
import com.ruoyi.system.domain.MtWorkOrderMaterial;
import com.ruoyi.system.domain.MtWorkOrderProgress;
import com.ruoyi.system.mapper.MtWorkOrderMapper;
import com.ruoyi.system.service.IMtWorkOrderService;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysUserService;

@Service
public class MtWorkOrderServiceImpl implements IMtWorkOrderService
{
    private static final TypeReference<List<MtWorkOrderMaterial>> MATERIAL_TYPE =
        new TypeReference<List<MtWorkOrderMaterial>>() {};

    private static final TypeReference<List<MtWorkOrderProgress>> PROGRESS_TYPE =
        new TypeReference<List<MtWorkOrderProgress>>() {};

    @Autowired
    private MtWorkOrderMapper workOrderMapper;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public MtWorkOrder selectWorkOrderById(Long id)
    {
        return enrichWorkOrder(workOrderMapper.selectWorkOrderById(id), true);
    }

    @Override
    public List<MtWorkOrder> selectWorkOrderList(MtWorkOrder workOrder)
    {
        List<MtWorkOrder> list = workOrderMapper.selectWorkOrderList(workOrder);
        for (MtWorkOrder item : list)
        {
            enrichWorkOrder(item, false);
        }
        return list;
    }

    @Override
    public Map<String, Object> selectWorkOrderStats()
    {
        Map<String, Object> stats = workOrderMapper.selectWorkOrderStats();
        return stats == null ? new HashMap<>() : stats;
    }

    @Override
    public int saveDraftWorkOrder(MtWorkOrder workOrder, Long userId, String userName, Long deptId)
    {
        prepareForCreate(workOrder, userId, userName, deptId, "draft");
        return workOrderMapper.insertWorkOrder(workOrder);
    }

    @Override
    public int submitReportWorkOrder(MtWorkOrder workOrder, Long userId, String userName, Long deptId)
    {
        prepareForCreate(workOrder, userId, userName, deptId, "pending");
        return workOrderMapper.insertWorkOrder(workOrder);
    }

    @Override
    public int updateWorkOrder(MtWorkOrder workOrder)
    {
        MtWorkOrder origin = workOrderMapper.selectWorkOrderById(workOrder.getId());
        if (origin == null)
        {
            return 0;
        }

        mergeUnchangedFields(workOrder, origin);
        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        List<MtWorkOrderProgress> progressList = readProgress(origin);
        if (StringUtils.isNotEmpty(workOrder.getStatus()) && !StringUtils.equals(workOrder.getStatus(), origin.getStatus()))
        {
            progressList.add(buildProgressNode(
                workOrder.getStatus(),
                getNodeLabel(workOrder.getStatus()),
                StringUtils.defaultIfEmpty(workOrder.getUpdateBy(), origin.getUpdateBy()),
                getTone(workOrder.getStatus()),
                new Date(),
                "工单状态已更新为" + getNodeLabel(workOrder.getStatus())));
        }
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
        return workOrderMapper.updateWorkOrder(workOrder);
    }

    @Override
    public int assignWorkOrder(MtWorkOrder workOrder, String updateBy)
    {
        MtWorkOrder origin = workOrderMapper.selectWorkOrderById(workOrder.getId());
        if (origin == null)
        {
            return 0;
        }

        mergeUnchangedFields(workOrder, origin);
        workOrder.setStatus("processing");
        workOrder.setAssignTime(new Date());
        workOrder.setUpdateBy(updateBy);
        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        List<MtWorkOrderProgress> progressList = readProgress(origin);
        progressList.add(buildProgressNode(
            "assigned",
            "已分配",
            updateBy,
            "success",
            workOrder.getAssignTime(),
            "工单已分配到" + StringUtils.defaultIfEmpty(workOrder.getMaintenanceUnit(), "维修部门")));
        progressList.add(buildProgressNode(
            "processing",
            "处理中",
            workOrder.getMaintenanceUserName(),
            "warning",
            workOrder.getAssignTime(),
            "维修人员开始处理工单"));
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
        return workOrderMapper.assignWorkOrder(workOrder);
    }

    @Override
    public int reassignWorkOrder(MtWorkOrder workOrder, String updateBy)
    {
        MtWorkOrder origin = workOrderMapper.selectWorkOrderById(workOrder.getId());
        if (origin == null)
        {
            return 0;
        }

        mergeUnchangedFields(workOrder, origin);
        workOrder.setStatus("processing");
        workOrder.setAssignTime(new Date());
        workOrder.setUpdateBy(updateBy);
        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        List<MtWorkOrderProgress> progressList = readProgress(origin);
        progressList.add(buildProgressNode(
            "reassign",
            "重新分配",
            updateBy,
            "warning",
            workOrder.getAssignTime(),
            "工单责任人已调整为" + StringUtils.defaultIfEmpty(workOrder.getMaintenanceUserName(), "待指派")));
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
        return workOrderMapper.assignWorkOrder(workOrder);
    }

    @Override
    public int acceptWorkOrder(MtWorkOrder workOrder, String updateBy)
    {
        MtWorkOrder origin = workOrderMapper.selectWorkOrderById(workOrder.getId());
        if (origin == null)
        {
            return 0;
        }

        mergeUnchangedFields(workOrder, origin);
        workOrder.setStatus("finished");
        workOrder.setAcceptTime(new Date());
        if (workOrder.getFinishTime() == null)
        {
            workOrder.setFinishTime(workOrder.getAcceptTime());
        }
        workOrder.setUpdateBy(updateBy);
        if (workOrder.getAcceptUserId() == null && StringUtils.isEmpty(workOrder.getAcceptUserName()))
        {
            workOrder.setAcceptUserName(updateBy);
        }
        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        List<MtWorkOrderProgress> progressList = readProgress(origin);
        progressList.add(buildProgressNode(
            "acceptance",
            "验收确认",
            workOrder.getAcceptUserName(),
            "success",
            workOrder.getAcceptTime(),
            "工单已完成验收"));
        progressList.add(buildProgressNode(
            "finished",
            "已完成",
            workOrder.getAcceptUserName(),
            "success",
            workOrder.getAcceptTime(),
            "维修流程已完成"));
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
        return workOrderMapper.acceptWorkOrder(workOrder);
    }

    @Override
    public int closeWorkOrder(Long id, String updateBy)
    {
        MtWorkOrder origin = workOrderMapper.selectWorkOrderById(id);
        if (origin == null)
        {
            return 0;
        }

        MtWorkOrder workOrder = new MtWorkOrder();
        workOrder.setId(id);
        workOrder.setStatus("closed");
        workOrder.setUpdateBy(updateBy);
        workOrder.setCloseTime(new Date());
        workOrder.setMaterials(readMaterials(origin));

        List<MtWorkOrderProgress> progressList = readProgress(origin);
        progressList.add(buildProgressNode(
            "closed",
            "已关闭",
            updateBy,
            "success",
            workOrder.getCloseTime(),
            "工单已关闭"));
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
        return workOrderMapper.closeWorkOrder(workOrder);
    }

    @Override
    public int batchAssignWorkOrder(Long[] ids, MtWorkOrder template, String updateBy)
    {
        int rows = 0;
        for (Long id : ids)
        {
            MtWorkOrder item = new MtWorkOrder();
            item.setId(id);
            item.setMaintenanceDeptId(template.getMaintenanceDeptId());
            item.setMaintenanceUnit(template.getMaintenanceUnit());
            item.setLeaderUserId(template.getLeaderUserId());
            item.setMaintenanceUserId(template.getMaintenanceUserId());
            item.setExpectedCompletionTime(template.getExpectedCompletionTime());
            rows += assignWorkOrder(item, updateBy);
        }
        return rows;
    }

    @Override
    public int batchCloseWorkOrder(Long[] ids, String updateBy)
    {
        int rows = 0;
        for (Long id : ids)
        {
            rows += closeWorkOrder(id, updateBy);
        }
        return rows;
    }

    private void prepareForCreate(MtWorkOrder workOrder, Long userId, String userName, Long deptId, String status)
    {
        Date now = new Date();
        workOrder.setStatus(status);
        workOrder.setCreateBy(userName);
        workOrder.setUpdateBy(userName);
        if (workOrder.getCreateTime() == null)
        {
            workOrder.setCreateTime(now);
        }
        if (StringUtils.isEmpty(workOrder.getWorkOrderId()))
        {
            workOrder.setWorkOrderId(generateWorkOrderId());
        }
        if (workOrder.getReporterUserId() == null)
        {
            workOrder.setReporterUserId(userId);
        }
        if (workOrder.getReporterDeptId() == null)
        {
            workOrder.setReporterDeptId(deptId);
        }
        if (workOrder.getDiscoveryTime() == null)
        {
            workOrder.setDiscoveryTime(now);
        }
        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        List<MtWorkOrderProgress> progressList = new ArrayList<>();
        if ("draft".equals(status))
        {
            progressList.add(buildProgressNode("draft", "草稿保存", userName, "info", now, "工单已保存为草稿"));
        }
        else
        {
            progressList.add(buildProgressNode(
                "submitted",
                "已提交",
                userName,
                "success",
                now,
                getReportTypeLabel(workOrder.getReportType()) + "已进入待处理队列"));
        }
        workOrder.setProgressList(progressList);
        serializeEmbeddedFields(workOrder);
    }

    private MtWorkOrder enrichWorkOrder(MtWorkOrder workOrder, boolean detail)
    {
        if (workOrder == null)
        {
            return null;
        }

        resolveRelations(workOrder);
        syncCostAndPriority(workOrder);

        if (detail)
        {
            List<MtWorkOrderMaterial> materials = readMaterials(workOrder);
            if (materials.isEmpty())
            {
                materials = buildDefaultMaterials(workOrder);
            }
            workOrder.setMaterials(materials);

            List<MtWorkOrderProgress> progressList = readProgress(workOrder);
            if (progressList.isEmpty())
            {
                progressList = buildDefaultProgress(workOrder);
            }
            workOrder.setProgressList(progressList);

            if (StringUtils.isEmpty(workOrder.getRepairImages()) &&
                StringUtils.equalsAny(workOrder.getStatus(), "finished", "closed"))
            {
                workOrder.setRepairImages(workOrder.getFaultImages());
            }
        }
        return workOrder;
    }

    private void mergeUnchangedFields(MtWorkOrder target, MtWorkOrder origin)
    {
        if (StringUtils.isEmpty(target.getWorkOrderId()))
        {
            target.setWorkOrderId(origin.getWorkOrderId());
        }
        if (StringUtils.isEmpty(target.getReportType()))
        {
            target.setReportType(origin.getReportType());
        }
        if (target.getReporterUserId() == null)
        {
            target.setReporterUserId(origin.getReporterUserId());
        }
        if (target.getReporterDeptId() == null)
        {
            target.setReporterDeptId(origin.getReporterDeptId());
        }
        if (StringUtils.isEmpty(target.getReporterDeptName()))
        {
            target.setReporterDeptName(origin.getReporterDeptName());
        }
        if (StringUtils.isEmpty(target.getReporterName()))
        {
            target.setReporterName(origin.getReporterName());
        }
        if (StringUtils.isEmpty(target.getReporterPhone()))
        {
            target.setReporterPhone(origin.getReporterPhone());
        }
        if (StringUtils.isEmpty(target.getEmergencyContact()))
        {
            target.setEmergencyContact(origin.getEmergencyContact());
        }
        if (StringUtils.isEmpty(target.getFaultLocation()))
        {
            target.setFaultLocation(origin.getFaultLocation());
        }
        if (StringUtils.isEmpty(target.getFaultDevice()))
        {
            target.setFaultDevice(origin.getFaultDevice());
        }
        if (StringUtils.isEmpty(target.getFaultType()))
        {
            target.setFaultType(origin.getFaultType());
        }
        if (StringUtils.isEmpty(target.getFaultDescription()))
        {
            target.setFaultDescription(origin.getFaultDescription());
        }
        if (target.getDiscoveryTime() == null)
        {
            target.setDiscoveryTime(origin.getDiscoveryTime());
        }
        if (StringUtils.isEmpty(target.getImpactScope()))
        {
            target.setImpactScope(origin.getImpactScope());
        }
        if (StringUtils.isEmpty(target.getRootCauseAnalysis()))
        {
            target.setRootCauseAnalysis(origin.getRootCauseAnalysis());
        }
        if (StringUtils.isEmpty(target.getPriorityLevel()))
        {
            target.setPriorityLevel(origin.getPriorityLevel());
        }
        if (StringUtils.isEmpty(target.getFaultImages()))
        {
            target.setFaultImages(origin.getFaultImages());
        }
        if (StringUtils.isEmpty(target.getRepairImages()))
        {
            target.setRepairImages(origin.getRepairImages());
        }
        if (StringUtils.isEmpty(target.getUrgencyLevel()))
        {
            target.setUrgencyLevel(origin.getUrgencyLevel());
        }
        if (StringUtils.isEmpty(target.getStatus()))
        {
            target.setStatus(origin.getStatus());
        }
        if (target.getMaintenanceDeptId() == null)
        {
            target.setMaintenanceDeptId(origin.getMaintenanceDeptId());
        }
        if (StringUtils.isEmpty(target.getMaintenanceUnit()))
        {
            target.setMaintenanceUnit(origin.getMaintenanceUnit());
        }
        if (target.getLeaderUserId() == null)
        {
            target.setLeaderUserId(origin.getLeaderUserId());
        }
        if (StringUtils.isEmpty(target.getLeaderName()))
        {
            target.setLeaderName(origin.getLeaderName());
        }
        if (target.getMaintenanceUserId() == null)
        {
            target.setMaintenanceUserId(origin.getMaintenanceUserId());
        }
        if (StringUtils.isEmpty(target.getMaintenanceUserName()))
        {
            target.setMaintenanceUserName(origin.getMaintenanceUserName());
        }
        if (target.getAcceptUserId() == null)
        {
            target.setAcceptUserId(origin.getAcceptUserId());
        }
        if (StringUtils.isEmpty(target.getAcceptUserName()))
        {
            target.setAcceptUserName(origin.getAcceptUserName());
        }
        if (StringUtils.isEmpty(target.getMaintenanceType()))
        {
            target.setMaintenanceType(origin.getMaintenanceType());
        }
        if (target.getAssignTime() == null)
        {
            target.setAssignTime(origin.getAssignTime());
        }
        if (target.getExpectedCompletionTime() == null)
        {
            target.setExpectedCompletionTime(origin.getExpectedCompletionTime());
        }
        if (target.getFinishTime() == null)
        {
            target.setFinishTime(origin.getFinishTime());
        }
        if (target.getAcceptTime() == null)
        {
            target.setAcceptTime(origin.getAcceptTime());
        }
        if (target.getCloseTime() == null)
        {
            target.setCloseTime(origin.getCloseTime());
        }
        if (target.getLaborCost() == null)
        {
            target.setLaborCost(origin.getLaborCost());
        }
        if (target.getMaterialCost() == null)
        {
            target.setMaterialCost(origin.getMaterialCost());
        }
        if (target.getExtraCost() == null)
        {
            target.setExtraCost(origin.getExtraCost());
        }
        if (target.getTotalCost() == null)
        {
            target.setTotalCost(origin.getTotalCost());
        }
        if (target.getHighPriority() == null)
        {
            target.setHighPriority(origin.getHighPriority());
        }
        if ((target.getMaterials() == null || target.getMaterials().isEmpty()) && StringUtils.isEmpty(target.getMaterialsJson()))
        {
            target.setMaterials(readMaterials(origin));
        }
        if ((target.getProgressList() == null || target.getProgressList().isEmpty()) && StringUtils.isEmpty(target.getProgressJson()))
        {
            target.setProgressList(readProgress(origin));
        }
        if (StringUtils.isEmpty(target.getRemark()))
        {
            target.setRemark(origin.getRemark());
        }
    }

    private void resolveRelations(MtWorkOrder workOrder)
    {
        if (workOrder.getReporterUserId() != null)
        {
            SysUser reporter = userService.selectUserById(workOrder.getReporterUserId());
            if (reporter != null)
            {
                if (StringUtils.isEmpty(workOrder.getReporterName()))
                {
                    workOrder.setReporterName(StringUtils.defaultIfEmpty(reporter.getNickName(), reporter.getUserName()));
                }
                if (StringUtils.isEmpty(workOrder.getReporterPhone()))
                {
                    workOrder.setReporterPhone(reporter.getPhonenumber());
                }
                if (workOrder.getReporterDeptId() == null)
                {
                    workOrder.setReporterDeptId(reporter.getDeptId());
                }
                if (StringUtils.isEmpty(workOrder.getReporterDeptName()) && reporter.getDept() != null)
                {
                    workOrder.setReporterDeptName(reporter.getDept().getDeptName());
                }
            }
        }

        if (workOrder.getReporterDeptId() != null && StringUtils.isEmpty(workOrder.getReporterDeptName()))
        {
            SysDept dept = deptService.selectDeptById(workOrder.getReporterDeptId());
            if (dept != null)
            {
                workOrder.setReporterDeptName(dept.getDeptName());
            }
        }

        if (workOrder.getMaintenanceDeptId() != null)
        {
            SysDept dept = deptService.selectDeptById(workOrder.getMaintenanceDeptId());
            if (dept != null)
            {
                workOrder.setMaintenanceUnit(dept.getDeptName());
            }
        }

        if (workOrder.getLeaderUserId() != null)
        {
            SysUser leader = userService.selectUserById(workOrder.getLeaderUserId());
            if (leader != null)
            {
                workOrder.setLeaderName(StringUtils.defaultIfEmpty(leader.getNickName(), leader.getUserName()));
            }
        }

        if (workOrder.getMaintenanceUserId() != null)
        {
            SysUser worker = userService.selectUserById(workOrder.getMaintenanceUserId());
            if (worker != null)
            {
                workOrder.setMaintenanceUserName(StringUtils.defaultIfEmpty(worker.getNickName(), worker.getUserName()));
            }
        }

        if (workOrder.getAcceptUserId() != null)
        {
            SysUser acceptUser = userService.selectUserById(workOrder.getAcceptUserId());
            if (acceptUser != null)
            {
                workOrder.setAcceptUserName(StringUtils.defaultIfEmpty(acceptUser.getNickName(), acceptUser.getUserName()));
            }
        }
    }

    private void syncCostAndPriority(MtWorkOrder workOrder)
    {
        if (StringUtils.isEmpty(workOrder.getUrgencyLevel()))
        {
            workOrder.setUrgencyLevel("normal");
        }
        if (StringUtils.isEmpty(workOrder.getPriorityLevel()))
        {
            if ("critical".equals(workOrder.getUrgencyLevel()))
            {
                workOrder.setPriorityLevel("urgent");
            }
            else if ("urgent".equals(workOrder.getUrgencyLevel()))
            {
                workOrder.setPriorityLevel("high");
            }
            else
            {
                workOrder.setPriorityLevel("medium");
            }
        }
        if (workOrder.getHighPriority() == null)
        {
            workOrder.setHighPriority(isHighPriority(workOrder.getPriorityLevel(), workOrder.getUrgencyLevel()));
        }

        BigDecimal labor = defaultDecimal(workOrder.getLaborCost());
        BigDecimal material = defaultDecimal(workOrder.getMaterialCost());
        BigDecimal extra = defaultDecimal(workOrder.getExtraCost());
        workOrder.setLaborCost(labor);
        workOrder.setMaterialCost(material);
        workOrder.setExtraCost(extra);
        workOrder.setTotalCost(labor.add(material).add(extra));
    }

    private void serializeEmbeddedFields(MtWorkOrder workOrder)
    {
        workOrder.setMaterialsJson(writeValueAsString(workOrder.getMaterials()));
        workOrder.setProgressJson(writeValueAsString(workOrder.getProgressList()));
    }

    private List<MtWorkOrderMaterial> readMaterials(MtWorkOrder workOrder)
    {
        if (workOrder == null)
        {
            return new ArrayList<>();
        }
        if (workOrder.getMaterials() != null && !workOrder.getMaterials().isEmpty())
        {
            return workOrder.getMaterials();
        }
        if (StringUtils.isEmpty(workOrder.getMaterialsJson()))
        {
            return new ArrayList<>();
        }
        try
        {
            return objectMapper.readValue(workOrder.getMaterialsJson(), MATERIAL_TYPE);
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    private List<MtWorkOrderProgress> readProgress(MtWorkOrder workOrder)
    {
        if (workOrder == null)
        {
            return new ArrayList<>();
        }
        if (workOrder.getProgressList() != null && !workOrder.getProgressList().isEmpty())
        {
            return workOrder.getProgressList();
        }
        if (StringUtils.isEmpty(workOrder.getProgressJson()))
        {
            return new ArrayList<>();
        }
        try
        {
            return objectMapper.readValue(workOrder.getProgressJson(), PROGRESS_TYPE);
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    private List<MtWorkOrderMaterial> buildDefaultMaterials(MtWorkOrder workOrder)
    {
        MtWorkOrderMaterial item1 = new MtWorkOrderMaterial();
        MtWorkOrderMaterial item2 = new MtWorkOrderMaterial();

        if ("pipe".equals(workOrder.getFaultType()))
        {
            item1.setMaterialName("水管接头");
            item1.setMaterialSpec("DN25");
            item1.setQuantity(2);

            item2.setMaterialName("密封胶");
            item2.setMaterialSpec("防水型");
            item2.setQuantity(1);
        }
        else if ("circuit".equals(workOrder.getFaultType()))
        {
            item1.setMaterialName("电缆线");
            item1.setMaterialSpec("RVV 3x4mm2");
            item1.setQuantity(20);

            item2.setMaterialName("绝缘胶带");
            item2.setMaterialSpec("黑色");
            item2.setQuantity(3);
        }
        else
        {
            item1.setMaterialName("通用维修配件");
            item1.setMaterialSpec("标准件");
            item1.setQuantity(1);

            item2.setMaterialName("辅材");
            item2.setMaterialSpec("常规");
            item2.setQuantity(2);
        }

        List<MtWorkOrderMaterial> list = new ArrayList<>();
        list.add(item1);
        list.add(item2);
        return list;
    }

    private List<MtWorkOrderProgress> buildDefaultProgress(MtWorkOrder workOrder)
    {
        List<MtWorkOrderProgress> list = new ArrayList<>();
        Date reportTime = defaultDate(workOrder.getCreateTime(), new Date());

        list.add(buildProgressNode(
            "submitted",
            "已提交",
            workOrder.getReporterName(),
            "success",
            reportTime,
            getReportTypeLabel(workOrder.getReportType()) + "已提交"));

        if (workOrder.getAssignTime() != null || StringUtils.equalsAny(workOrder.getStatus(), "processing", "acceptance", "finished", "closed"))
        {
            list.add(buildProgressNode(
                "assigned",
                "已分配",
                StringUtils.defaultIfEmpty(workOrder.getLeaderName(), workOrder.getUpdateBy()),
                "success",
                defaultDate(workOrder.getAssignTime(), reportTime),
                "工单已分配"));
        }

        if (StringUtils.equalsAny(workOrder.getStatus(), "processing", "acceptance", "finished", "closed"))
        {
            list.add(buildProgressNode(
                "processing",
                "处理中",
                workOrder.getMaintenanceUserName(),
                "warning",
                defaultDate(workOrder.getAssignTime(), reportTime),
                "维修处理中"));
        }

        if ("acceptance".equals(workOrder.getStatus()))
        {
            list.add(buildProgressNode(
                "acceptance",
                "待验收",
                StringUtils.defaultIfEmpty(workOrder.getAcceptUserName(), "待指派"),
                "info",
                defaultDate(workOrder.getFinishTime(), reportTime),
                "等待验收确认"));
        }

        if (StringUtils.equalsAny(workOrder.getStatus(), "finished", "closed"))
        {
            list.add(buildProgressNode(
                "finished",
                "已完成",
                StringUtils.defaultIfEmpty(workOrder.getAcceptUserName(), workOrder.getMaintenanceUserName()),
                "success",
                defaultDate(workOrder.getFinishTime(), reportTime),
                "维修任务已完成"));
        }

        if ("closed".equals(workOrder.getStatus()))
        {
            list.add(buildProgressNode(
                "closed",
                "已关闭",
                StringUtils.defaultIfEmpty(workOrder.getUpdateBy(), "系统"),
                "success",
                defaultDate(workOrder.getCloseTime(), reportTime),
                "工单已关闭"));
        }
        return list;
    }

    private MtWorkOrderProgress buildProgressNode(
        String nodeStatus,
        String nodeLabel,
        String operatorName,
        String tone,
        Date actionTime,
        String content)
    {
        MtWorkOrderProgress progress = new MtWorkOrderProgress();
        progress.setNodeStatus(nodeStatus);
        progress.setNodeLabel(nodeLabel);
        progress.setActionType(nodeLabel);
        progress.setOperatorName(StringUtils.defaultIfEmpty(operatorName, "系统"));
        progress.setTone(tone);
        progress.setActionTime(actionTime);
        progress.setContent(content);
        return progress;
    }

    private String getNodeLabel(String status)
    {
        if ("draft".equals(status))
        {
            return "草稿";
        }
        if ("pending".equals(status))
        {
            return "待处理";
        }
        if ("processing".equals(status))
        {
            return "处理中";
        }
        if ("acceptance".equals(status))
        {
            return "待验收";
        }
        if ("finished".equals(status))
        {
            return "已完成";
        }
        if ("closed".equals(status))
        {
            return "已关闭";
        }
        return status;
    }

    private String getTone(String status)
    {
        if (StringUtils.equalsAny(status, "processing", "reassign"))
        {
            return "warning";
        }
        if (StringUtils.equalsAny(status, "acceptance", "draft"))
        {
            return "info";
        }
        return "success";
    }

    private String getReportTypeLabel(String reportType)
    {
        if ("inspection".equals(reportType))
        {
            return "巡检上报";
        }
        if ("backend".equals(reportType))
        {
            return "后台上报";
        }
        return "用户报修";
    }

    private boolean isHighPriority(String priorityLevel, String urgencyLevel)
    {
        return StringUtils.equalsAny(priorityLevel, "high", "urgent")
            || StringUtils.equalsAny(urgencyLevel, "urgent", "critical");
    }

    private String generateWorkOrderId()
    {
        return "WO-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    private String writeValueAsString(Object value)
    {
        if (value == null)
        {
            return "[]";
        }
        try
        {
            return objectMapper.writeValueAsString(value);
        }
        catch (Exception e)
        {
            return "[]";
        }
    }

    private BigDecimal defaultDecimal(BigDecimal value)
    {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Date defaultDate(Date value, Date fallback)
    {
        return value == null ? fallback : value;
    }
}
