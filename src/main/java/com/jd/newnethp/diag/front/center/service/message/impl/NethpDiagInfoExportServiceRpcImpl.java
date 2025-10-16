package com.jd.newnethp.diag.front.center.service.message.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.beneficial.BeneficialDoctorDTO;
import com.jd.newnethp.diag.front.center.service.message.NethpDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 15:53
 */
@Service
@Slf4j
public class NethpDiagInfoExportServiceRpcImpl implements NethpDiagInfoExportServiceRpc {

    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.message.impl.NethpDiagInfoExportServiceRpcImpl.getNethpDiagInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO getNethpDiagInfoByDiagId(Long diagId, String userPin) {
        try {
            log.info("NethpDiagInfoExportServiceRpcImpl->getNethpDiagInfoByDiagId rpc call com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService.getNethpDiagInfoByDiagId,param diagId:{},userPin:{}",diagId,userPin);
            Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
            log.info("NethpDiagInfoExportServiceRpcImpl->getNethpDiagInfoByDiagId rpc call com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService.getNethpDiagInfoByDiagId,result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("MessageServiceImpl-->getNethpDiagInfoByDiagId,cause error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.message.impl.NethpDiagInfoExportServiceRpcImpl.queryDiagDoctorInfoByBeneficialId",mState = {JProEnum.TP, JProEnum.FunctionError})
    public BeneficialDoctorDTO queryDiagDoctorInfoByBeneficialId(String userPin, Long beneficialId) {
        try {
            Result<com.jd.newnethp.diag.patient.center.export.core.dto.BeneficialDoctorDTO> result = nethpDiagInfoExportService
                    .queryDiagDoctorInfoByBeneficialId(userPin, beneficialId);
            log.info("NethpDiagInfoExportServiceRpcImpl.queryDiagDoctorInfoByBeneficialId|result:{}",
                    JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                BeneficialDoctorDTO beneficialDoctor = null;
                if (Objects.nonNull(result.getData())) {
                    beneficialDoctor = new BeneficialDoctorDTO();
                    BeanUtil.copyProperties(result.getData(), beneficialDoctor);
                }
                return beneficialDoctor;
            }
        }catch (Exception e){
            log.error("NethpDiagInfoExportServiceRpcImpl.queryDiagDoctorInfoByBeneficialId|error:",e);
        }
        return null;
    }
}
