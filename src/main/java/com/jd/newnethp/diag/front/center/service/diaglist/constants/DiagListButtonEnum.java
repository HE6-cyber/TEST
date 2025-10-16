package com.jd.newnethp.diag.front.center.service.diaglist.constants;


/**
 * 问诊单列表-按钮枚举
 * @author chenweixu3
 * @date 2023/3/14 3:02 PM
 **/
public enum DiagListButtonEnum {

    CANCEL("cancel", "取消"),
    DELETE("delete", "删除"),
    SHOW_RX("showRx", "查看用药"),
    SHOW_SUGGESTED("showSuggested", "查看用药"),
    ENTER_DIAG("enterDiag", "进入问诊"),
    EVALUATE_DETAIL("evaluateDetail", "评价详情"),
    EVALUATE("evaluate", "评价"),
    REVIEW("review", "复诊"),
    GO_PAY("goPay", "去支付"),
    RE_ASK("reAsk", "重新提问"),
    VIEW_INVOICE("viewInvoice", "查看发票"),
    SHOW_CONSULTATION("showConsultation", "查看报告"),
    VISIABLE("visiable", "设置可见"),
    DISVISIABLE("disvisiable", "设置不可见"),
    ENTER_SERVICE("enterService", "进入服务"),
    ADD_AGAIN("addAgain", "再次加入"),
    SERVICE_FEEDBACK("feedback", "服务反馈"),

    ;

    /**
     * 编号
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    DiagListButtonEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static DiagListButtonEnum fromId(String code) {
        if (code == null) {
            return null;
        }
        for (DiagListButtonEnum target : DiagListButtonEnum.values()) {
            if (target.code.equals(code)) {
                return target;
            }
        }
        return null;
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