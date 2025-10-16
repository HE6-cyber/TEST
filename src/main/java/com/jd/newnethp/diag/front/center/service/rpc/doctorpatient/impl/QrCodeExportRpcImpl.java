package com.jd.newnethp.diag.front.center.service.rpc.doctorpatient.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.QrCodeExport;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.dto.GetQrCodeImageDTO;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.param.GetQrCodeImageParam;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctorpatient.QrCodeExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class QrCodeExportRpcImpl implements QrCodeExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private QrCodeExport qrCodeExport;

    @JProfiler(jKey = "rpc.doctorpatient.impl.QrCodeExportRpcImpl.getQrCodeImage", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public GetQrCodeImageDTO getQrCodeImage(GetQrCodeImageParam param) {
        try {
            logger.info("QrCodeExportRpcImpl->getQrCodeImage,param={}", JsonUtil.toJSONString(param));
            Result<GetQrCodeImageDTO> qrCodeImage = qrCodeExport.getQrCodeImage(param, RxClientUtil.getRxClientDTO(""));
            logger.info("QrCodeExportRpcImpl->getQrCodeImage,qrCodeImage={}", JsonUtil.toJSONString(qrCodeImage));
            if(qrCodeImage != null && Objects.equals(qrCodeImage.getCode(), "0000")){
                return qrCodeImage.getData();
            }
        } catch (Exception e) {
            logger.error("QrCodeExportRpcImpl->getQrCodeImage,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
