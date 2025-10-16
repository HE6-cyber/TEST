package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.CheckProductReceivedParam;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 商品收货信息
 * @author xuheng21
 * @date 2022年10月30日
 */
@Component("pageSupportProductReceivedInit")
public class PageSupportProductReceivedInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private OrderServiceRpc orderServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long diagId = paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
        Long orderId = paramMap.get("orderId") != null ? Long.valueOf(paramMap.get("orderId").toString()) : null;
        Boolean productReceived = checkProductReceived(orderId, diagId, pageSupportContext.getUserPin());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_PRODUCTRECEIVED,productReceived);

    }

    /**
     * 是否待收货状态
     *
     * @param orderId  订单id
     * @param diagId  问诊单id
     * @param userPin 用户pin
     * @return 是否确认收货
     */
    private Boolean checkProductReceived(Long orderId,Long diagId, String userPin) {
        CheckProductReceivedParam checkProductReceivedParam = new CheckProductReceivedParam();
        checkProductReceivedParam.setOrderId(orderId);
        checkProductReceivedParam.setDiagId(diagId);
        checkProductReceivedParam.setUserPin(userPin);
        Boolean aBoolean = orderServiceRpc.checkProductReceived(ClientUtil.buildNhpClientInfo(null), checkProductReceivedParam);
        return BooleanUtils.isTrue(aBoolean);
    }

}
