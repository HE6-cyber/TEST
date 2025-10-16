package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.front.center.common.utils.ErrorCodeUtils;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientGuardianDTO;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientGuardianInfoRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.PatientGuardianInfoDTO;
import com.jd.pop.patient.client.domain.guardian.PatientGuardiadQueryParam;
import com.jd.pop.patient.client.service.guardian.PatientGuardianCommandExportService;
import com.jd.pop.patient.client.service.guardian.PatientGuardianQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author yinqikuo
 * @create 2022/12/6
 * @description: 患者监护人信息
 */
@Service
public class PatientGuardianInfoRpcImpl implements PatientGuardianInfoRpc {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(PatientGuardianInfoRpcImpl.class);

    @Autowired
    private PatientGuardianQueryExportService patientGuardianQueryExportService;

    @Autowired
    private PatientGuardianCommandExportService patientGuardianCommandExportService;

    /**
     * 查询患者监护人信息
     *
     * @param userPin
     * @param patientId
     * @return
     */
    @Override
    @JProfiler(jKey = "PatientGuardianInfoRpcImpl.queryPatientGuardianInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientGuardianDTO queryPatientGuardianInfo(String userPin, Long patientId) {
        PatientGuardiadQueryParam patientGuardiadQueryParam = new PatientGuardiadQueryParam();
        patientGuardiadQueryParam.setUserPin(userPin);
        patientGuardiadQueryParam.setPatientId(patientId);

        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientGuardianInfo", null);
        logger.info("PatientGuardianInfoRpcImpl->queryPatientGuardianInfo,patientGuardiadQueryParam={}", JsonUtil.toJSONString(patientGuardiadQueryParam));
        JsfResult<PatientGuardianInfoDTO> result = patientGuardianQueryExportService.queryPatientGuardianInfo(patientGuardiadQueryParam, jsfClientInfo);
        logger.info("PatientGuardianInfoRpcImpl->queryPatientGuardianInfo,result={}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            PatientGuardianDTO patientGuardianDTO = convertToPatientGuardianDTO(result.getData());
            return patientGuardianDTO;
        }

        throw BusinessException.asBusinessException(ErrorCodeUtils.getErrorCode(result));
    }

    /**
     * 数据转换
     *
     * @param patientGuardianInfoDTO
     * @return
     */
    private PatientGuardianDTO convertToPatientGuardianDTO(PatientGuardianInfoDTO patientGuardianInfoDTO) {
        if (ObjectUtils.isEmpty(patientGuardianInfoDTO)) {
            return null;
        }

        PatientGuardianDTO patientGuardianDTO = new PatientGuardianDTO();
        BeanUtil.copyProperties(patientGuardianInfoDTO, patientGuardianDTO);
        return patientGuardianDTO;
    }

    /**
     * 新增/修改患者信息
     *
     * @param patientGuardianDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "PatientGuardianInfoRpcImpl.addOrUpdatePatientGuardianInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addOrUpdatePatientGuardianInfo(PatientGuardianDTO patientGuardianDTO) {
        PatientGuardianInfoDTO patientGuardianInfoDTO = convertToPatientGuardianInfoDTO(patientGuardianDTO);
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("addOrUpdatePatientGuardianInfo", null);

        logger.info("PatientGuardianInfoRpcImpl->addOrUpdatePatientGuardianInfo,patientGuardianInfoDTO={}", JsonUtil.toJSONString(patientGuardianInfoDTO));
        JsfResult<PatientGuardianInfoDTO> result = patientGuardianCommandExportService.addOrUpdatePatientGuardianInfo(patientGuardianInfoDTO, jsfClientInfo);
        logger.info("PatientGuardianInfoRpcImpl->addOrUpdatePatientGuardianInfo,result={}", JsonUtil.toJSONString(result));

        if (result != null && result.isSuccess()) {
            return true;
        }

        throw BusinessException.asBusinessException(ErrorCodeUtils.getErrorCode(result));
    }

    /**
     * 数据转换
     *
     * @param patientGuardianDTO
     * @return
     */
    private PatientGuardianInfoDTO convertToPatientGuardianInfoDTO(PatientGuardianDTO patientGuardianDTO) {
        if (ObjectUtils.isEmpty(patientGuardianDTO)) {
            return null;
        }

        PatientGuardianInfoDTO patientGuardianInfoDTO = new PatientGuardianInfoDTO();
        BeanUtil.copyProperties(patientGuardianDTO, patientGuardianInfoDTO);
        return patientGuardianInfoDTO;
    }
}
