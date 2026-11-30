package com.campus.common.constant;

/**
 * 工单状态、角色等常量
 */
public interface OrderConst {

    /** 待派单 */
    String WAIT_DISPATCH = "WAIT_DISPATCH";
    /** 待接单（已派单） */
    String WAIT_ACCEPT = "WAIT_ACCEPT";
    /** 维修中 */
    String REPAIRING = "REPAIRING";
    /** 待评价（维修完成） */
    String WAIT_EVALUATE = "WAIT_EVALUATE";
    /** 已评价/已闭环 */
    String FINISHED = "FINISHED";
    /** 已撤销 */
    String CANCELED = "CANCELED";

    /** 角色 */
    String ROLE_USER = "ROLE_USER";
    String ROLE_REPAIR = "ROLE_REPAIR";
    String ROLE_ADMIN = "ROLE_ADMIN";
}
