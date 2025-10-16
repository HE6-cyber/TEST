package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;

/**
 * 主站订单详情页
 * @author zhangkai317
 * 2022年08月02日10:55:38
 */
public interface MainOrderDetailService {

    /**
     * 根据订单ID获取跳转类型，依据问诊单类型来判断跳转哪个订单详情页面（普通订单详情页和家庭服务卡详情页）
     * @return
     */
    Integer queryOrderJumpType(Long orderId, String userPin);

    /**
     *
     * @param orderDetailParam
     * @return
     */
    MainOrderDetailDTO queryPrimarySiteOrderDetailV2(OrderDetailParam orderDetailParam);

}