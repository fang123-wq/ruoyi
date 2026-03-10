package com.ruoyi.web.controller.maintenance;

import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.MtWorkOrder;
import com.ruoyi.system.service.IMtWorkOrderService;

@RestController
@RequestMapping("/maintenance/workorder")
public class MtWorkOrderController extends BaseController
{
    @Autowired
    private IMtWorkOrderService workOrderService;

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:list')")
    @GetMapping("/list")
    public TableDataInfo list(MtWorkOrder workOrder)
    {
        startPage();
        List<MtWorkOrder> list = workOrderService.selectWorkOrderList(workOrder);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        return success(workOrderService.selectWorkOrderStats());
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(workOrderService.selectWorkOrderById(id));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:export')")
    @Log(title = "维修工单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MtWorkOrder workOrder)
    {
        List<MtWorkOrder> list = workOrderService.selectWorkOrderList(workOrder);
        ExcelUtil<MtWorkOrder> util = new ExcelUtil<>(MtWorkOrder.class);
        util.exportExcel(response, list, "维修工单数据");
    }

    @PreAuthorize("@ss.hasPermi('maintenance:report:add')")
    @Log(title = "维修工单", businessType = BusinessType.INSERT)
    @PostMapping("/draft")
    public AjaxResult saveDraft(@RequestBody MtWorkOrder workOrder)
    {
        return toAjax(workOrderService.saveDraftWorkOrder(workOrder, getUserId(), getUsername(), getDeptId()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:report:add')")
    @Log(title = "维修工单", businessType = BusinessType.INSERT)
    @PostMapping("/report")
    public AjaxResult report(@RequestBody MtWorkOrder workOrder)
    {
        return toAjax(workOrderService.submitReportWorkOrder(workOrder, getUserId(), getUsername(), getDeptId()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:edit')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MtWorkOrder workOrder)
    {
        workOrder.setUpdateBy(getUsername());
        return toAjax(workOrderService.updateWorkOrder(workOrder));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:assign')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/assign")
    public AjaxResult assign(@RequestBody MtWorkOrder workOrder)
    {
        return toAjax(workOrderService.assignWorkOrder(workOrder, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:assign')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PutMapping("/reassign")
    public AjaxResult reassign(@RequestBody MtWorkOrder workOrder)
    {
        return toAjax(workOrderService.reassignWorkOrder(workOrder, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:edit')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/accept")
    public AjaxResult accept(@RequestBody MtWorkOrder workOrder)
    {
        return toAjax(workOrderService.acceptWorkOrder(workOrder, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:close')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/close/{id}")
    public AjaxResult close(@PathVariable Long id)
    {
        return toAjax(workOrderService.closeWorkOrder(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:assign')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/batch/assign")
    public AjaxResult batchAssign(@RequestBody Map<String, Object> payload)
    {
        Long[] ids = ((List<?>) payload.get("ids")).stream()
            .map(item -> Long.valueOf(String.valueOf(item)))
            .toArray(Long[]::new);

        MtWorkOrder template = new MtWorkOrder();
        if (payload.get("maintenanceDeptId") != null && StringUtils.isNotEmpty(String.valueOf(payload.get("maintenanceDeptId"))))
        {
            template.setMaintenanceDeptId(Long.valueOf(String.valueOf(payload.get("maintenanceDeptId"))));
        }
        if (payload.get("maintenanceUnit") != null && StringUtils.isNotEmpty(String.valueOf(payload.get("maintenanceUnit"))))
        {
            template.setMaintenanceUnit(String.valueOf(payload.get("maintenanceUnit")));
        }
        if (payload.get("leaderUserId") != null && StringUtils.isNotEmpty(String.valueOf(payload.get("leaderUserId"))))
        {
            template.setLeaderUserId(Long.valueOf(String.valueOf(payload.get("leaderUserId"))));
        }
        if (payload.get("maintenanceUserId") != null && StringUtils.isNotEmpty(String.valueOf(payload.get("maintenanceUserId"))))
        {
            template.setMaintenanceUserId(Long.valueOf(String.valueOf(payload.get("maintenanceUserId"))));
        }
        if (payload.get("expectedCompletionTime") != null && StringUtils.isNotEmpty(String.valueOf(payload.get("expectedCompletionTime"))))
        {
            template.setExpectedCompletionTime(DateUtils.parseDate(String.valueOf(payload.get("expectedCompletionTime"))));
        }
        return toAjax(workOrderService.batchAssignWorkOrder(ids, template, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('maintenance:workorder:close')")
    @Log(title = "维修工单", businessType = BusinessType.UPDATE)
    @PostMapping("/batch/close")
    public AjaxResult batchClose(@RequestBody Map<String, Object> payload)
    {
        Long[] ids = ((List<?>) payload.get("ids")).stream()
            .map(item -> Long.valueOf(String.valueOf(item)))
            .toArray(Long[]::new);
        return toAjax(workOrderService.batchCloseWorkOrder(ids, getUsername()));
    }
}
