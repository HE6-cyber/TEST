package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;

/**
 * @Author zhangqi1011
 * @Date 2023/2/17 16:31
 * @PackageName:com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto
 * @ClassName: AdviceAssociate
 * @Description:
 * @Version 1.0
 */
public class AdviceAssociate {

    /**
     * 非医付费 0 否 1是
     */
    private Integer payType;

    /**
     * 实验方案
     *1、不直接引导
     *
     * 2、直接引导
     *
     * 3、ai识别后收集患者信息
     *
     * 4、ai识别后提示升级
     *
     * 5、仅医生
     *
     * 6、二合一
     * @return
     */
    private Integer experimentalScheme;

    /*  卡片信息 */

    /**
     * 标题
     */
    private String title;
    /**
     * 副标题
     */
    private String subtitle;

    /**
     * 副标题2
     */
    private String thirdTitle;

    /**
     * 图片url
     */
    private String skuImage;


    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getExperimentalScheme() {
        return experimentalScheme;
    }

    public void setExperimentalScheme(Integer experimentalScheme) {
        this.experimentalScheme = experimentalScheme;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getThirdTitle() {
        return thirdTitle;
    }

    public void setThirdTitle(String thirdTitle) {
        this.thirdTitle = thirdTitle;
    }

    public String getSkuImage() {
        return skuImage;
    }

    public void setSkuImage(String skuImage) {
        this.skuImage = skuImage;
    }
}
