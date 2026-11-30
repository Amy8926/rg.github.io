package com.campus.workorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.constant.OrderConst;
import com.campus.common.result.Result;
import com.campus.workorder.dto.UserDTO;
import com.campus.workorder.entity.Knowledge;
import com.campus.workorder.entity.WorkOrder;
import com.campus.workorder.feign.AiClient;
import com.campus.workorder.feign.NoticeClient;
import com.campus.workorder.feign.UserClient;
import com.campus.workorder.mapper.KnowledgeMapper;
import com.campus.workorder.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class WorkOrderService {

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private KnowledgeMapper knowledgeMapper;

    @Resource
    private AiClient aiClient;

    @Resource
    private UserClient userClient;

    @Resource
    private NoticeClient noticeClient;

    /**
     * 提交工单：自动调用 AI 服务完成分类、定级、摘要、相似案例，然后入库
     */
    public Result<WorkOrder> submit(WorkOrder order) {
        if (order.getFaultDesc() == null || order.getFaultDesc().trim().isEmpty()) {
            return Result.fail("故障描述不能为空");
        }
        order.setId(null);
        order.setOrderNo("WO" + System.currentTimeMillis());
        order.setOrderStatus(OrderConst.WAIT_DISPATCH);
        order.setCreateTime(LocalDateTime.now());

        // ---- 调用 AI 辅助服务 ----
        try {
            Map<String, String> body = new HashMap<>();
            body.put("text", order.getFaultDesc()
                    + (order.getFaultLocation() == null ? "" : " " + order.getFaultLocation()));
            Result<Map<String, Object>> aiResult = aiClient.analyze(body);
            if (aiResult != null && aiResult.getData() != null) {
                Map<String, Object> data = aiResult.getData();
                order.setAiClassify(str(data.get("classify")));
                order.setAiLevel(str(data.get("level")));
                order.setAiSummary(str(data.get("summary")));
                order.setAiCase(str(data.get("historyCase")));
            }
        } catch (Exception e) {
            // AI 服务不可用时降级：不影响工单正常提交，由管理员人工分类
            log.warn("调用 AI 服务失败，使用降级方案: {}", e.getMessage());
            order.setAiClassify("其他");
            order.setAiLevel("MID");
            order.setAiSummary(order.getFaultDesc().length() > 40
                    ? order.getFaultDesc().substring(0, 40) : order.getFaultDesc());
            order.setAiCase("暂无相似案例");
        }

        workOrderMapper.insert(order);
        log.info("工单提交成功: {} -> {}", order.getOrderNo(), order.getAiClassify());
        return Result.ok("工单提交成功", order);
    }

    /** 工单列表：按角色/状态过滤 */
    public List<WorkOrder> list(Long userId, Long repairUserId, String status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .orderByDesc(WorkOrder::getCreateTime);
        if (userId != null) {
            wrapper.eq(WorkOrder::getUserId, userId);
        }
        if (repairUserId != null) {
            wrapper.eq(WorkOrder::getRepairUserId, repairUserId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(WorkOrder::getOrderStatus, status);
        }
        return workOrderMapper.selectList(wrapper);
    }

    public List<WorkOrder> all() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .orderByDesc(WorkOrder::getCreateTime));
    }

    public WorkOrder detail(Long id) {
        return workOrderMapper.selectById(id);
    }

    /** 管理员派单 */
    public Result<WorkOrder> dispatch(Long orderId, Long repairUserId, String repairUserName) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return Result.fail("工单不存在");
        }
        if (!OrderConst.WAIT_DISPATCH.equals(order.getOrderStatus())
                && !OrderConst.WAIT_ACCEPT.equals(order.getOrderStatus())) {
            return Result.fail("当前工单状态不可派单");
        }
        order.setRepairUserId(repairUserId);
        order.setRepairUserName(repairUserName);
        order.setOrderStatus(OrderConst.WAIT_ACCEPT);
        workOrderMapper.updateById(order);
        notice(repairUserId, "新工单派单通知",
                "您有一条新工单：" + order.getAiClassify() + " / " + order.getFaultLocation());
        return Result.ok("派单成功", order);
    }

    /** 维修人员接单 */
    public Result<WorkOrder> accept(Long orderId, Long repairUserId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return Result.fail("工单不存在");
        }
        if (!OrderConst.WAIT_ACCEPT.equals(order.getOrderStatus())) {
            return Result.fail("该工单当前状态不可接单");
        }
        order.setOrderStatus(OrderConst.REPAIRING);
        order.setAcceptTime(LocalDateTime.now());
        if (repairUserId != null) {
            order.setRepairUserId(repairUserId);
        }
        workOrderMapper.updateById(order);
        return Result.ok("接单成功", order);
    }

    /** 维修完成：标记待评价，并自动沉淀知识库 */
    public Result<WorkOrder> finish(Long orderId, String repairResult, String repairImgUrl) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return Result.fail("工单不存在");
        }
        if (OrderConst.WAIT_DISPATCH.equals(order.getOrderStatus())
                || OrderConst.CANCELED.equals(order.getOrderStatus())) {
            return Result.fail("该工单当前状态不可完工");
        }
        order.setRepairResult(repairResult);
        order.setRepairImgUrl(repairImgUrl);
        order.setOrderStatus(OrderConst.WAIT_EVALUATE);
        order.setFinishTime(LocalDateTime.now());
        workOrderMapper.updateById(order);

        saveKnowledge(order);
        notice(order.getUserId(), "维修完成通知",
                "您的工单 " + order.getOrderNo() + " 已维修完成，请前往评价");
        return Result.ok("维修完成，已通知报修人", order);
    }

    /** 报修人评价，评价后工单闭环 */
    public Result<WorkOrder> evaluate(Long orderId, Integer score, String commentContent) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return Result.fail("工单不存在");
        }
        if (!OrderConst.WAIT_EVALUATE.equals(order.getOrderStatus())
                && !OrderConst.FINISHED.equals(order.getOrderStatus())) {
            return Result.fail("该工单当前状态不可评价");
        }
        if (score == null || score < 1 || score > 5) {
            return Result.fail("评分需在 1~5 之间");
        }
        order.setScore(score);
        order.setCommentContent(commentContent);
        order.setEvaluateTime(LocalDateTime.now());
        order.setOrderStatus(OrderConst.FINISHED);
        workOrderMapper.updateById(order);
        return Result.ok("评价成功，工单已闭环", order);
    }

    /** 报修人撤销工单（仅待派单状态可撤销） */
    public Result<WorkOrder> cancel(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return Result.fail("工单不存在");
        }
        if (!OrderConst.WAIT_DISPATCH.equals(order.getOrderStatus())) {
            return Result.fail("工单已派单，无法撤销");
        }
        order.setOrderStatus(OrderConst.CANCELED);
        workOrderMapper.updateById(order);
        return Result.ok("已撤销", order);
    }

    /** 维修人员列表（供管理员派单下拉使用） */
    public Result<List<UserDTO>> repairUserList() {
        return userClient.listByRole(OrderConst.ROLE_REPAIR);
    }

    /** 工单闭环后自动写入知识库（后台自动任务，无独立界面） */
    private void saveKnowledge(WorkOrder order) {
        if (order.getRepairResult() == null || order.getRepairResult().trim().isEmpty()) {
            return;
        }
        Knowledge knowledge = new Knowledge();
        knowledge.setFaultType(order.getAiClassify());
        knowledge.setFaultDesc(order.getAiSummary());
        knowledge.setSolveMethod(order.getRepairResult());
        knowledge.setRefCount(0);
        knowledge.setCreateTime(LocalDateTime.now());
        knowledgeMapper.insert(knowledge);
    }

    private void notice(Long userId, String title, String content) {
        if (userId == null) {
            return;
        }
        try {
            noticeClient.send(userId, title, content);
        } catch (Exception e) {
            log.warn("通知发送失败: {}", e.getMessage());
        }
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    /** 供统计服务使用的工单时长计算（小时） */
    public double durationHours(WorkOrder order) {
        if (order.getCreateTime() == null || order.getFinishTime() == null) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(order.getCreateTime(), order.getFinishTime()) / 60.0;
    }
}
