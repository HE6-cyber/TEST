package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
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
@Service("pageSupportIsNewUserInit")
public class PageSupportIsNewUserInitServiceImpl implements PageSupportInitData {

    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String userPin = pageSupportContext.getUserPin();
        Boolean newUser = orderRightsExportRpc.isNewUser(userPin);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_NEW_USER, newUser);
    }
}
