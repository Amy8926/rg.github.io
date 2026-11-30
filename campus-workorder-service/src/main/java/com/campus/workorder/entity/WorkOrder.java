package com.campus.workorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    /** 报修人 */
    private Long userId;
    private String userName;
    private String userPhone;

    private String faultDesc;
    private String imgUrl;

    /** 具体位置，如 东校区3号楼302 */
    private String faultLocation;
    /** 场地类型：宿舍/教室/实验室/公共区域 */
    private String locationType;
    private String remark;

    /** 待派单/待接单/维修中/待评价/已闭环/已撤销 */
    private String orderStatus;

    /** 维修人员 */
    private Long repairUserId;
    private String repairUserName;

    /** ===== AI 辅助结果（工单提交时由 AI 服务自动回填） ===== */
    private String aiClassify;
    private String aiLevel;
    private String aiSummary;
    private String aiCase;

    private LocalDateTime createTime;
    private LocalDateTime acceptTime;
    private LocalDateTime finishTime;

    private String repairResult;
    private String repairImgUrl;

    /** 评价 */
    private Integer score;
    private String commentContent;
    private LocalDateTime evaluateTime;
}
