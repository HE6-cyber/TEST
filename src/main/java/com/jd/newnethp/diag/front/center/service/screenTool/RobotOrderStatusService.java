package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusParam;

public interface RobotOrderStatusService {

    Boolean isUserBuySkuInDays(RobotOrderStatusParam param);

    /**
     * 预问诊页面是否露出智能药师卡片
     *
     * @param param
     * @return
     */
    Boolean isShowInPreInquiryNewPage(RobotOrderStatusParam param);

    /**
     * 获取sku转真人药师预问诊页面的链接地址
     *
     * @param skuId
     * @return
     */
    String getDrugPreInquiryUrl(String skuId, Integer channel, boolean appendPageFrom);



    /**
     * code: 1: 没有命中购前试金石切量-真人-对应之前的购前
     *       2: 购后-智能
     *       3：命中购前试金石切量-智能
     * 预问诊页面是否露出智能药师卡片
     * @param param
     * @return
     */
    RobotOrderStatusDTO showInPreInquiryNewPage(RobotOrderStatusParam param);
}
