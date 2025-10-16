package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.nethp.doctor.side.front.export.gdiag.service.jsf.NethpGdiagInfoExportService;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.NethpGdiagInfoRPC;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2020-05-20 14:43
 */
@Service
public class NethpGdiagInfoRPCImpl implements NethpGdiagInfoRPC {

    /***/
    private Logger logger = LogUtil.getLogger(NethpGdiagInfoRPCImpl.class);
    /**
     * nethpGdiagInfoExportService
     */
    @Autowired
    private NethpGdiagInfoExportService nethpGdiagInfoExportService;

    @Override
    public ConsultationInfoDTO getConsultationDetail(String doctorPin, Long gdiagId) {
        logger.info("NethpGdiagInfoRPCImpl-->getConsultationDetail rpc pin={},gdiagId={}", doctorPin, gdiagId);
        Result<ConsultationInfoDTO> result = nethpGdiagInfoExportService.getConsultationDetail(doctorPin, gdiagId);
        logger.info("NethpGdiagInfoRPCImpl-->getConsultationDetail rpc gdiagId={},result={}", gdiagId, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
