package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.nethp.rx.doctor.export.param.PageSupportParam;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处方按钮
 *
 * @author zhaobaolin1
 * @date 2022-08-17 10:58 上午
 **/
@Slf4j
@Service("pageSupportRxPageSupportInit")
public class PageSupportRxPageSupportInitServiceImpl implements PageSupportInitData {

    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    private static final String RX_PAGE_SUPPORT_PAGE_ID_IM = "patientIm";

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String userPin = pageSupportContext.getUserPin();
        PageSupportParam pageSupportParam = new PageSupportParam();
        pageSupportParam.setPin(userPin);
        pageSupportParam.setPageId(RX_PAGE_SUPPORT_PAGE_ID_IM);
        pageSupportParam.setParams(pageSupportContext.getContextParam());
        pageSupportParam.setRequest(pageSupportContext.getRequest());
        Object result = rxCenterDoctorExportServiceRpc.pageSupport(pageSupportParam);
        pageSupportContext.put(PageSupportConstant.RX_PAGE_SUPPORT_PAGE_IM_RESULT, result);
    }
}
