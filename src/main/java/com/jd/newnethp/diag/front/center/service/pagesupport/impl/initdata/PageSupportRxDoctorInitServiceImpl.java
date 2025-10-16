package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportRxDoctorInit")
public class PageSupportRxDoctorInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportRxDoctorInitServiceImpl.class);

    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        //设置默认值
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_APPLY_OPEN_RX_ENABLE, false);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportRxDoctorInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        String doctorPin = diagInfoDTO.getReceptionDoctorPin() != null ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin();
        //医生是否有处方权
        Boolean rxEnable = rxCenterDoctorExportServiceRpc.applyOpenRxEnable(doctorPin, diagInfoDTO.getPatientId());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_APPLY_OPEN_RX_ENABLE, rxEnable);
    }
}
