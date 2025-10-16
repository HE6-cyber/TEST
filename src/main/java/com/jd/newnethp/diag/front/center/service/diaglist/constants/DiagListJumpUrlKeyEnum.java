package com.jd.newnethp.diag.front.center.service.diaglist.constants;

/**
 * 问诊单列表-跳转链接key枚举
 * @author chenweixu3
 * @date 2023/3/14 9:55 PM
 **/
public enum DiagListJumpUrlKeyEnum {

    EVALUATE_URL("evaluateUrl", "去评价-跳转链接"),
    EVALUATE_DETAIL_URL("evaluateDetailUrl", "查看评价详情-跳转链接"),
    DOCTOR_EVALUATE_URL("doctorEvaluateUrl", "卫材去评价-跳转链接"),
    DOCTOR_EVALUATE_DETAIL_URL("doctorEvaluateDetailUrl", "卫材查看评价详情-跳转链接"),
    VIEW_MEDICATION_URL("viewMedicationUrl", "查看用药-跳转链接"),
    VIEW_REPORT_URL("viewReportUrl", "查看报告-跳转链接"),
    FINANCIAL_MEMBER_ASK_AGAIN_URL("financialMemberAskAgainUrl", "金融会员重新提问-跳转链接"),
    ASK_AGAIN_URL_YBDW("askAgainUrl_ybdw", "一病多问重新提问-跳转链接"),
    ASK_AGAIN_URL("askAgainUrl", "重新提问-跳转链接"),
    IMAGE_TEXT_EXPERT_CONSULTATION_TO_PAY_BACK_URL("imageTextExpertConsultationToPayBackUrl", "专家会诊去支付-跳转链接"),
    CARE_TO_PAY_BACK_URL("careToPayBackUrl", "关爱卡去支付-跳转链接"),
    QUICKVIDEO_TOPAYBACKURL("quickVideo675ToPayBackUrl", "极速视频去支付-跳转链接"),
    PRIVATE_DOCTOR_TO_PAY_BACK_URL("privateDoctorToPayBackUrl", "私人医生去支付-跳转链接"),
    REVIEW_DIAG_TYPE_URL("reviewDiagTypeUrl", "专家会诊复诊-跳转链接"),
    REVIEW_SERVICE_TYPE_URL("reviewServiceTypeUrl", "补充订单复诊-跳转链接"),
    ADD_AGAIN_URL("addAgainUrl", "随访再次加入-跳转链接"),
    ENTER_SERVICE_URL("enterServiceUrl", "随访进入服务-跳转链接"),
    FEED_BACK_URL("feedbackUrl", "随访服务反馈-跳转链接"),
    AFTER_PAY_URL("afterPayUrl", "支付完成后-跳转链接"),
    WC_AFTER_PAY_URL("wcAfterPayUrl", "卫材支付完成后-跳转链接"),
    FZ_AFTER_PAY_URL("fzAfterPayUrl", "卫材复诊续方支付完成后-跳转链接"),
    NO_WC_FZ_AFTER_PAY_URL("noWcFzAfterPayUrl", "非卫材支付完成后-跳转链接"),
    DRUG_TRIAGE_SCHEDULE_URL("drugTriageScheduleUrl", "-跳转链接"),
    NIGHT_FAST_DIAG_TRIAGE_SCHEDULE_URL("nightFastDiagTriageScheduleUrl", "-跳转链接"),
    QUICK_TRIAGE_SCHEDULE_URL("quickTriageScheduleUrl", "-跳转链接"),
    ANSWER_DETAIL_URL("answerDetailUrl", "-跳转链接"),
    VIEW_MEDICATION_NEW_URL("viewMedicationNewUrl", "查看用药-跳转链接"),
    CANCEL_RETENTION_URL("cancelRetentionUrl", "订单取消-跳挽留页链接"),
    PENNANT_CHINESE_NEW_YEAR_URL("pennantOfChineseNewYear", "新春送锦旗按钮"),
    REVIEW_DOCTOR_HOME_URL("review", "门诊加号复诊-跳转链接"),
    NORMAL_ORDER_DETAIL_URL("normalOrderDetailUrl", "门诊加号查看详情"),
    WEICAI_ORDER_DETAIL_URL("weicaiOrderDetailUrl", "卫材门诊加号查看详情"),
    REVIEW_QIAN_REN_URL("reviewQianRenUrl", "千人千价主单-跳转链接"),
    ;

    /**
     * 编号
     */
    private String key;
    /**
     * 描述
     */
    private String desc;

    DiagListJumpUrlKeyEnum(String code, String desc) {
        this.key = code;
        this.desc = desc;
    }

    public static DiagListJumpUrlKeyEnum fromId(String code) {
        if (code == null) {
            return null;
        }
        for (DiagListJumpUrlKeyEnum target : DiagListJumpUrlKeyEnum.values()) {
            if (target.key.equals(code)) {
                return target;
            }
        }
        return null;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}