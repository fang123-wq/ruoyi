package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.MtWorkOrder;

public interface IMtWorkOrderService
{
    MtWorkOrder selectWorkOrderById(Long id);

    List<MtWorkOrder> selectWorkOrderList(MtWorkOrder workOrder);

    Map<String, Object> selectWorkOrderStats();

    int saveDraftWorkOrder(MtWorkOrder workOrder, Long userId, String userName, Long deptId);

    int submitReportWorkOrder(MtWorkOrder workOrder, Long userId, String userName, Long deptId);

    int updateWorkOrder(MtWorkOrder workOrder);

    int assignWorkOrder(MtWorkOrder workOrder, String updateBy);

    int reassignWorkOrder(MtWorkOrder workOrder, String updateBy);

    int acceptWorkOrder(MtWorkOrder workOrder, String updateBy);

    int closeWorkOrder(Long id, String updateBy);

    int batchAssignWorkOrder(Long[] ids, MtWorkOrder template, String updateBy);

    int batchCloseWorkOrder(Long[] ids, String updateBy);
}
