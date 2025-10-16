package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.SubmitOrderPageServiceExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处方卡片 - 健康档案信息
 *
 * @author shizhanwei3
 * @date 2021-11-01 9:15 上午
 **/
@Slf4j
@Service("pageSupportSubmitOrderCardInfoInit")
public class PageSupportSubmitOrderCardInfoInitServiceImpl implements PageSupportInitData {

    @Autowired
    private SubmitOrderPageServiceExportRpc submitOrderPageServiceExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String userPin = pageSupportContext.getUserPin();
        ShowSkuInfoDTO submitOrderCardInfo = submitOrderPageServiceExportRpc.getSubmitOrderCardInfo(userPin, 27);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_SUBMIT_ORDER_CARD_INFO, submitOrderCardInfo);
    }
}
