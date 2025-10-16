package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

@Data
public class RobotGiftPlanSkuDTO {
    //解决方案编号
    private String code;
    //营养素
    private String title;
    private String skuId;
    //商品价格
    private Double showPrice;
    //推荐理由
    private String desc;
}
