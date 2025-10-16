package com.jd.newnethp.diag.front.center.service.commonlist.constants;

/**
 * 问诊单展示信息配置key枚举
 * @author chenweixu3
 * @date 2023/3/20 4:53 PM
 **/
public enum ShowContentKeyEnum {

    DIAG_LIST("diagList", "问诊单列表"),
    DIAG_CARD_INFO("diagCardInfo", "主诉卡"),
    ORDER_DETAIL("orderDetail", "订单详情页"),

    ;

    /**
     * key
     */
    private String pageSource;
    /**
     * 描述
     */
    private String desc;

    ShowContentKeyEnum(String pageSource, String desc) {
        this.pageSource = pageSource;
        this.desc = desc;
    }

    public String getPageSource() {
        return pageSource;
    }

    public void setPageSource(String pageSource) {
        this.pageSource = pageSource;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}