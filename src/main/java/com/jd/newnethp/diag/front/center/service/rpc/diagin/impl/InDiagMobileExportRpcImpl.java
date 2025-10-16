package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.InDiagMobileExportRpc;
import com.jd.newnethp.in.diag.export.media.MobileExport;
import com.jd.newnethp.in.diag.export.media.dto.AppointmentChangeRecordDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
* @ClassName : InDiagMobileExportRpcImpl
* @Description :诊中查询历次问诊单修改记录
* @Author : ext.guoshuai5
* @Date: 2022/7/12 14:49
*/
@Service
public class InDiagMobileExportRpcImpl implements InDiagMobileExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private MobileExport mobileExport;


    @Override
    @JProfiler(jKey = "front.center.InDiagMobileExportRpcImpl.queryAppointTimeRecordList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AppointmentChangeRecordDTO> queryAppointTimeRecordList(Long diagId) {
        try {
            logger.info("InDiagMobileExportRpcImpl-->queryAppointTimeRecordList diagId={}", JsonUtil.toJSONString(diagId));
            Result<List<AppointmentChangeRecordDTO>> result = mobileExport.queryAppointTimeRecordList(ClientUtil.getRxClientDTO(null), diagId);
            logger.info("InDiagMobileExportRpcImpl-->queryAppointTimeRecordList result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("InDiagMobileExportRpcImpl#queryAppointTimeRecordList -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
