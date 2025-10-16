package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import java.util.Arrays;

/**
 * @Description: 医生介绍卡片信息 消息推送实体
 */
public class DoctorOtherInfoDTO {

    //营销类标签
    private String[] marketingLabels;

    //固定标签
    private String[] commonLabels;

    //好评率
    private String goodRatio;

    //接单数
    private String orderReceiveNum;

    //跳转链接
    private  String jumpUrl;

    public DoctorOtherInfoDTO() {
    }

    public String[] getMarketingLabels() {
        return marketingLabels;
    }

    public void setMarketingLabels(String[] marketingLabels) {
        this.marketingLabels = marketingLabels;
    }

    public String[] getCommonLabels() {
        return commonLabels;
    }

    public void setCommonLabels(String[] commonLabels) {
        this.commonLabels = commonLabels;
    }

    public String getGoodRatio() {
        return goodRatio;
    }

    public void setGoodRatio(String goodRatio) {
        this.goodRatio = goodRatio;
    }

    public String getOrderReceiveNum() {
        return orderReceiveNum;
    }

    public void setOrderReceiveNum(String orderReceiveNum) {
        this.orderReceiveNum = orderReceiveNum;
    }

    public String getJumpUrl() {
        return jumpUrl;
    }

    public void setJumpUrl(String jumpUrl) {
        this.jumpUrl = jumpUrl;
    }

    @Override
    public String toString() {
        return "DoctorOtherInfoDTO{" +
                "marketingLabels=" + Arrays.toString(marketingLabels) +
                ", commonLabels=" + Arrays.toString(commonLabels) +
                ", goodRatio='" + goodRatio + '\'' +
                ", orderReceiveNum='" + orderReceiveNum + '\'' +
                ", jumpUrl='" + jumpUrl + '\'' +
                '}';
    }
}
