package com.jd.newnethp.diag.front.center.service.messageframe.util;

/**
 * 常量类
 *
 * @author liujiangshan1
 * @date 2021-11-03 10:04
 */
public class MessageConstants {

    /**
     * 问诊单参数名
     */
    public static final String MSG_PARAM_DIAG_ID="diagId";

    /**
     * 用户pin
     */
    public static final String MSG_PARAM_USER_PIN="userPin";

    /**
     * 问诊单参数复诊提醒参数名
     */
    public static final String MSG_PARAM_REVIEW_CALL="reviewCallParam";

    /**
     * 消息事件-复诊
     */
    public static final String MSG_EVENT_REVIEW="review";

    /**
     * 消息事件类型-复诊提醒
     */
    public static final String MSG_EVENT_TYPE_RE_DIAG_REMIND="RE_DIAG_REMIND";


    /**
     * 消息事件-按钮
     */
    public static final String MSG_EVENT_BUTTON="button";

    /**
     * 消息事件类型-按钮提醒
     */
    public static final String MSG_EVENT_TYPE_RE_DIAG_BUTTON="RE_DIAG_BUTTON_";

    /**
     * 消息事件-线下就诊记录状态变更
     */
    public static final String MSG_EVENT_OFFLINE_MEDICAL_STATUS="offlineMedicalStatus";

    /**
     * 消息事件-线下就诊记录状态变更
     */
    public static final String MSG_EVENT_TYPE_RE_OFFLINE_STSTUS="RE_DIAG_OFFLINE_STATUS_";

    /**
     * 消息事件-复诊资料状态变更事件
     */
    public static final String MSG_EVENT_SUBSEQUENT_VISIT_DATA_STATUS = "subsequentVisitDataStatus";

    /**
     * 消息事件-复诊资料状态变更事件类型前缀
     */
    public static final String MSG_EVENT_SUBSEQUENT_VISIT_DATA_STATUS_PREFIX = "SUBSEQUENT_VISIT_DATA_STATUS_";

    /**
     * 患者端IM点击补充资料后发送消息
     */
    public static final String DISEASE_SUPPLEMENT_DESC = "diseaseSupplementDesc";

    /**
     * 患者端IM点击补充资料后发送消息
     */
    public static final String BUTTON_SEND_DISEASE_SUPPLEMENT_DESC = "buttonSendDiseaseSupplementDesc";

    /**
     * 消息事件-复诊资料事件
     */
    public static final String MSG_EVENT_SUBSEQUENT_VISIT_DATA= "subsequentVisitData";

    /**
     * 消息事件-选择复诊资料事件类
     */
    public static final String MSG_EVENT_SELECT_SUBSEQUENT_VISIT_DATA= "SELECT_SUBSEQUENT_VISIT_DATA";

    /**
     * 发送优惠券，门诊大厅 优惠券详情
     */
    public static final String MSG_PARAM_COUPON="hallCouponDetail";

    /**
     * 发送优惠券，门诊大厅  结束的状态
     */
    public static final String MSG_PARAM_CALL_ERROR="callErrorCode";

    /**
     * 消息自定义事件
     */
    public static final String MSG_EVENT_DIAG="diag";

    /**
     * 消息自定义事件类型
     */
    public static final String MSG_EVENT_TYPE_CANCEL_HALL="diag_cancel_hall";

    /**
     * 消息自定义事件类型
     */
    public static final String MSG_EVENT_TYPE_FINISH_HALL="diag_finish_hall";

    /**
     * 门诊大厅 取消逻辑 busId
     */
    public static final String BUSINESS_ID_HALL_DIAG_ORDER_CANCEL="front_msg_hall_send_coupon_dd";

    /**
     * 门诊大厅 完成逻辑 busId
     */
    public static final String BUSINESS_ID_HALL_DIAG_ORDER_FINISH="front_msg_hall_finish_dd";

    /**
     * 问诊单参数-事件
     */
    public static final String MSG_PARAM_DIAG_EVENT="diagEventParam";

    /**
     * 门诊大厅 医生上线提醒 提醒
     */
    public static final String BUSINESS_ID_HALL_TIP="front_msg_hall_doctor_active_tip";
}
