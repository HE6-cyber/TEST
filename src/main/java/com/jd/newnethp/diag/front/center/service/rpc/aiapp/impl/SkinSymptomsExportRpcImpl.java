package com.jd.newnethp.diag.front.center.service.rpc.aiapp.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.ai.export.dto.SkinSymptomsDTO;
import com.jd.nethp.ai.export.param.SkinSymptomsQueryParam;
import com.jd.nethp.ai.export.param.SkinSymptomsSaveParam;
import com.jd.nethp.ai.export.service.SkinSymptomsExportService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.SkinSymptomsExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class SkinSymptomsExportRpcImpl implements SkinSymptomsExportRpc {
    @Resource
    private SkinSymptomsExportService skinSymptomsExportService;

    @Override
    @JProfiler(jKey = "rpc.screen.SkinSymptomsExportRpcImpl.pageListScreenRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SkinSymptomsDTO getSkinDetectionInfo(String userPin, Long patientId, String diseaseId) {
        log.info("SkinSymptomsExportRpcImpl#getSkinDetectionInfo -> userPin={},patientId={},diseaseId={}", userPin, patientId, diseaseId);
        if (StringUtil.isBlank(userPin) || Objects.isNull(patientId) || StringUtil.isBlank(diseaseId)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        SkinSymptomsQueryParam skinSymptomsQueryParam = new SkinSymptomsQueryParam();
        skinSymptomsQueryParam.setDiseaseId(diseaseId);
        skinSymptomsQueryParam.setPid(patientId);
        skinSymptomsQueryParam.setUserPin(userPin);
        JsfResult<SkinSymptomsDTO> skinDetectionInfoResult = skinSymptomsExportService.getSkinDetectionInfo(skinSymptomsQueryParam);
        log.info("SkinSymptomsExportRpcImpl#getSkinDetectionInfo -> result={}", JsonUtil.toJSONString(skinDetectionInfoResult));
        if (Objects.nonNull(skinDetectionInfoResult) && BusinessErrorCode.SUCCESS.getCode().equals(skinDetectionInfoResult.getCode())) {
            return skinDetectionInfoResult.getData();
        } else {
            throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.screen.SkinSymptomsExportRpcImpl.saveSkinDetectionInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long saveSkinDetectionInfo(List<SkinSymptomsSaveParam> saveParams) {
        log.info("SkinSymptomsExportRpcImpl#saveSkinDetectionInfo -> saveParams={}", JsonUtil.toJSONString(saveParams));
        JsfResult<Long> saveResult = skinSymptomsExportService.saveSkinDetectionInfo(saveParams);
        log.info("SkinSymptomsExportRpcImpl#saveSkinDetectionInfo -> result={}", JsonUtil.toJSONString(saveResult));
        if (Objects.nonNull(saveResult) && BusinessErrorCode.SUCCESS.getCode().equals(saveResult.getCode()) && Objects.nonNull(saveResult.getData())) {
            return saveResult.getData();
        } else {
            throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
        }
    }
}
