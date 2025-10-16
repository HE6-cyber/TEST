package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SkuKnowledgeBaseDto implements Serializable {

    /**
     * skuId
     */
    private Long skuId;
    /**
     * 产品名
     */
    private String productName;
    /**
     * 品牌名
     */
    private String productBrandName;
    /**
     * 规格
     */
    private String productSpec;
    /**
     * 国产/进口
     */
    private String productDomesticImported;
    /**
     * 用法用量
     */
    private String productDosage;
    /**
     * 产品功效
     */
    private String productFunction;
    /**
     * 成分
     */
    private String productElement;
    /**
     * 适用人群
     */
    private String productSuitablePeople;
    /**
     * 不适宜人群
     */
    private String productNotSuitablePeople;
    /**
     * 主要原料
     */
    private String productMaterials;
    /**
     * 辅料
     */
    private String productExcipients;
    /**
     * 注意事项
     */
    private String productNotice;
    /**
     * 储藏方法
     */
    private String productStorage;
    /**
     * 致敏提示
     */
    private String productAllergy;
    /**
     * 产品卖点
     */
    private String productSelling;
    /**
     * 批准文号
     */
    private String productApprovalNo;
    /**
     * 保质期
     */
    private String productShelfLife;
    /**
     * 扩展字段
     */
    private String extendsInfo;
    /**
     * 如果本skuid无说明书信息，则返回的是同品skuId的说明书信息
     */
    private Long knowledgeSkuId;
    /**
     * 产品功能
     */
    private String productFeatures;
    /**
     * 规格型号
     */
    private String productModel;
    /**
     * 主要组成与结构
     */
    private String productStructure;
    //商品名
    private String skuName;
    //三级类目
    private String catid;
    private String catidName;
    //二级类目
    private String cid2;
    private String cid2Name;
    //一级类目
    private String cid1;
    private String cid1Name;

    //好评率
    private String goodRateShow;
    //优惠
    private String discountStr;
    //运营池标签
    private String label;
}
