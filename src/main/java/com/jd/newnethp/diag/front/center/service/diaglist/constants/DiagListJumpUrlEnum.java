package com.jd.newnethp.diag.front.center.service.diaglist.constants;

/**
 * 问诊单列表-按钮跳转链接枚举
 * @author chenweixu3
 * @date 2023/3/14 9:55 PM
 **/
public enum DiagListJumpUrlEnum {

    EVALUATE_URL("evaluateUrl", "去评价"),
    EVALUATE_DETAIL_URL("evaluateDetailUrl", "查看评价详情"),
    VIEW_MEDICATION_URL("viewMedicationUrl", "查看用药"),
    VIEW_REPORT_URL("viewReportUrl", "查看报告"),
    ASK_AGAIN_URL("askAgainUrl", "重新提问"),
    TO_PAY_BACK_URL("toPayBackUrl", "去支付"),
    TO_PAY_MINI_BACK_URL("toPayMiniBackUrl", "去支付"),
    REVIEW_DIAG_TYPE_URL("reviewDiagTypeUrl", "复诊"),
    REVIEW_SERVICE_TYPE_URL("reviewServiceTypeUrl", "复诊"),
    ADD_AGAIN_URL("addAgainUrl", "再次加入"),
    ENTER_SERVICE_URL("enterServiceUrl", "进入服务"),
    FEED_BACK_URL("feedbackUrl", "服务反馈"),
    AFTER_PAY_URL("afterPayUrl", "支付完成后"),
    TRIAGE_SCHEDULE_URL("triageScheduleUrl", ""),
    ANSWER_DETAIL_URL("answerDetailUrl", ""),
    CANCEL_RETENTION_URL("cancelRetentionUrl", ""),
    PENNANT_CHINESE_NEW_YEAR_URL("pennantOfChineseNewYear", ""),
    NORMAL_ORDER_DETAIL_URL("normalOrderDetailUrl", "查看详情"),
    WEICAI_ORDER_DETAIL_URL("weicaiOrderDetailUrl", "卫材查看详情"),
    REVIEW_DOCTOR_HOME_URL("review", "复诊"),

    ;

    /**
     * 编码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    DiagListJumpUrlEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}