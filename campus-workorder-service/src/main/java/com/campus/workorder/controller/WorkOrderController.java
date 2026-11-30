package com.campus.workorder.controller;

import com.campus.common.result.Result;
import com.campus.workorder.dto.UserDTO;
import com.campus.workorder.entity.WorkOrder;
import com.campus.workorder.service.WorkOrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workorder")
public class WorkOrderController {

    @Resource
    private WorkOrderService workOrderService;

    /** 提交报修工单（自动触发 AI 分析） */
    @PostMapping("/submit")
    public Result<WorkOrder> submit(@RequestBody WorkOrder order) {
        return workOrderService.submit(order);
    }

    /** 工单列表（按报修人 / 维修人 / 状态过滤） */
    @GetMapping("/list")
    public Result<List<WorkOrder>> list(@RequestParam(required = false) Long userId,
                                        @RequestParam(required = false) Long repairUserId,
                                        @RequestParam(required = false) String status) {
        return Result.ok(workOrderService.list(userId, repairUserId, status));
    }

    /** 全部工单（管理端 + 统计服务使用） */
    @GetMapping("/all")
    public Result<List<WorkOrder>> all() {
        return Result.ok(workOrderService.all());
    }

    @GetMapping("/{id}")
    public Result<WorkOrder> detail(@PathVariable Long id) {
        return Result.ok(workOrderService.detail(id));
    }

    /** 管理员派单 */
    @PostMapping("/dispatch")
    public Result<WorkOrder> dispatch(@RequestParam Long orderId,
                                      @RequestParam Long repairUserId,
                                      @RequestParam(required = false) String repairUserName) {
        return workOrderService.dispatch(orderId, repairUserId, repairUserName);
    }

    /** 维修人员接单 */
    @PostMapping("/accept")
    public Result<WorkOrder> accept(@RequestParam Long orderId,
                                    @RequestParam(required = false) Long repairUserId) {
        return workOrderService.accept(orderId, repairUserId);
    }

    /** 提交维修结果并完工 */
    @PostMapping("/finish")
    public Result<WorkOrder> finish(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(String.valueOf(body.get("orderId")));
        String repairResult = body.get("repairResult") == null ? null : body.get("repairResult").toString();
        String repairImgUrl = body.get("repairImgUrl") == null ? null : body.get("repairImgUrl").toString();
        return workOrderService.finish(orderId, repairResult, repairImgUrl);
    }

    /** 报修人评价 */
    @PostMapping("/evaluate")
    public Result<WorkOrder> evaluate(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(String.valueOf(body.get("orderId")));
        Integer score = Integer.valueOf(String.valueOf(body.get("score")));
        String comment = body.get("commentContent") == null ? "" : body.get("commentContent").toString();
        return workOrderService.evaluate(orderId, score, comment);
    }

    /** 撤销工单 */
    @PostMapping("/cancel/{id}")
    public Result<WorkOrder> cancel(@PathVariable Long id) {
        return workOrderService.cancel(id);
    }

    /** 维修人员下拉列表 */
    @GetMapping("/repairUsers")
    public Result<List<UserDTO>> repairUsers() {
        return workOrderService.repairUserList();
    }
}
