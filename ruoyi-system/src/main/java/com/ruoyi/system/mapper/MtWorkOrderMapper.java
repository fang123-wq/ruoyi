package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.MtWorkOrder;

public interface MtWorkOrderMapper
{
    MtWorkOrder selectWorkOrderById(Long id);

    List<MtWorkOrder> selectWorkOrderList(MtWorkOrder workOrder);

    Map<String, Object> selectWorkOrderStats();

    int insertWorkOrder(MtWorkOrder workOrder);

    int updateWorkOrder(MtWorkOrder workOrder);

    int assignWorkOrder(MtWorkOrder workOrder);

    int acceptWorkOrder(MtWorkOrder workOrder);

    int closeWorkOrder(MtWorkOrder workOrder);
}
