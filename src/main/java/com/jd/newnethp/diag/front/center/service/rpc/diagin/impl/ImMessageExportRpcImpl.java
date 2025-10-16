package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.in.diag.export.im.DiagSessionReplyExport;
import com.jd.newnethp.in.diag.export.im.ImMessageExport;
import com.jd.newnethp.in.diag.export.im.dto.*;
import com.jd.newnethp.in.diag.export.im.enums.PinToPinRelationEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;


/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/27 21:48
 */
@Service
public class ImMessageExportRpcImpl implements ImMessageExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ImMessageExport imMessageExport;

    @Autowired
    private DiagSessionReplyExport diagSessionReplyExport;

    /**
     * 查询首次会话记录
     *
     * @param diagId
     * @param type
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.queryByDiagIdAndType", mState = {JProEnum.TP, JProEnum.FunctionError})
     public DiagSessionReplyDTO queryByDiagIdAndType(Long diagId, Integer type){
        try {
            logger.info("ImMessageExportRpcImpl->queryByDiagIdAndType,diagId={},type={}", diagId, type);
            Result<DiagSessionReplyDTO> result = diagSessionReplyExport.queryByDiagIdAndType(ClientUtil.getRxClientDTO(null), diagId, type);
            logger.info("ImMessageExportRpcImpl->queryByDiagIdAndType,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("ImMessageExportRpcImpl->queryByDiagIdAndType,error",e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.getPatientRelationBysid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientRelationBaseDTO getPatientRelationBysid(String sid) {
        logger.info("ImMessageExportRpcImpl-->getNethpPatientRelation sid:{}",sid);
        try {
            Result<PatientRelationBaseDTO> patientRelationBysid = imMessageExport.getPatientRelationBysid(sid);
            logger.info("ImMessageExportRpcImpl-->getNethpPatientRelation patientRelationBysid:{}", JsonUtil.toJSONString(patientRelationBysid));
            if (patientRelationBysid != null && BusinessErrorCode.SUCCESS.getCode().equals(patientRelationBysid.getCode()) && patientRelationBysid.getData() != null) {
                return patientRelationBysid.getData();
            }
        }catch (Exception e){
            logger.error("ImMessageExportRpcImpl-->getNethpPatientRelation error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.getNethpPatientRelationId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientRelationBaseDTO getNethpPatientRelationId(Long relationId) {
        logger.info("ImMessageExportRpcImpl-->getNethpPatientRelationId relationId:{}", relationId);
        Result<PatientRelationBaseDTO> patientRelation = imMessageExport.getPatientRelationByRid(new RxClientDTO(), relationId);
        logger.info("ImMessageExportRpcImpl-->getNethpPatientRelationId patientRelation:{}", JsonUtil.toJSONString(patientRelation));
        if (patientRelation != null && BusinessErrorCode.SUCCESS.getCode().equals(patientRelation.getCode()) && patientRelation.getData() != null) {
            return patientRelation.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.getRelationInfoByTenantInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientRelationBaseDTO getRelationInfoByTenantInfo(Long patientId, String doctorPin, String tenantType) {
        logger.info("ImMessageExportRpcImpl->getRelationInfoByTenantInfo|patientId:{},doctorPin:{},tenantType:{}", patientId, doctorPin, tenantType);
        Result<PatientRelationBaseDTO> patientRelation = imMessageExport.getRelationInfoByTenantInfo(patientId, doctorPin, tenantType);
        logger.info("ImMessageExportRpcImpl->getRelationInfoByTenantInfo|patientRelation:{}", JsonUtil.toJSONString(patientRelation));
        if (patientRelation == null || !BusinessErrorCode.SUCCESS.getCode().equals(patientRelation.getCode())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return patientRelation.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.getBatchRelation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientRelationBaseDTO> getBatchRelation(List<DoctorPinPatientIdParam> var2) {
        logger.info("ImMessageExportRpcImpl->getBatchRelation|request:{}", JsonUtil.toJSONString(var2));
        RxClientDTO rxClientDTO = new RxClientDTO();
        Result<List<PatientRelationBaseDTO>> jsfResult = imMessageExport.getBatchRelation(rxClientDTO, var2);
        logger.info("ImMessageExportRpcImpl->getBatchRelation|返回内容:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return jsfResult.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.isDoctorNewPatient", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isDoctorNewPatient(String userPin, String doctorPin) {
        logger.info("ImMessageExportRpcImpl#isDoctorNewPatient -> userPin:{},doctorPin:{}", userPin, doctorPin);
        if (StringUtil.hasBlank(userPin, doctorPin)) {
            logger.info("ImMessageExportRpcImpl#isDoctorNewPatient -> 参数错误");
            return null;
        }
        try {
            Result<PatientDoctorRelationPinDTO> result = imMessageExport.isDoctorNewPatient(userPin, doctorPin);
            logger.info("ImMessageExportRpcImpl#isDoctorNewPatient -> result:{}", JsonUtil.toJSONString(result));
            if (
                    result == null
                            || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())
                            || result.getData() == null
                            || result.getData().getBusinessFlag() == null
            ) {
                return true;
            }
            // 有诊后管理的单子，是老用户
            return !PinToPinRelationEnum.getFlag(result.getData().getBusinessFlag(), PinToPinRelationEnum.HAS_AFTER_DIAG);
        } catch (Exception e) {
            logger.error("ImMessageExportRpcImpl#isDoctorNewPatient -> has error", e);
            return true;
        }
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.checkDiagIdNull", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long checkDiagIdNull(String userPin, String doctorPin) {

        logger.info("ImMessageExportRpcImpl#checkDiagIdNull -> userPin:{},doctorPin:{}", userPin, doctorPin);
        if (StringUtil.hasBlank(userPin, doctorPin)) {
            logger.info("ImMessageExportRpcImpl#checkDiagIdNull -> 参数错误");
            return null;
        }
        try {
            Result<PatientDoctorRelationPinDTO> result = imMessageExport.isDoctorNewPatient(userPin, doctorPin);
            logger.info("ImMessageExportRpcImpl#checkDiagIdNull -> result:{}", JsonUtil.toJSONString(result));
            if (Objects.isNull(result)
                    || !Objects.equals(BusinessErrorCode.SUCCESS.getCode(), result.getCode())
                    || Objects.isNull(result.getData())
                    || Objects.isNull(result.getData().getDiagId())) {
                return null;
            }
            return result.getData().getDiagId();
        } catch (Exception e) {
            logger.error("ImMessageExportRpcImpl#checkDiagIdNull -> has error", e);
            return null;
        }
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImMessageExportRpcImpl.getPDPinNewSession", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NethpNewSessionDto getPDPinNewSession(String userPin, String doctorPin, String tenantId) {
        logger.info("ImQueryExportRpcImpl-->getPDPinNewSession userPIn={},doctorPin={}", userPin,doctorPin);
        NethpNewSessionParam param = new NethpNewSessionParam();
        param.setDoctorPin(doctorPin);
        param.setUserPin(userPin);
        param.setTenantType(tenantId);
        Result<NethpNewSessionDto> pdPinNewSession = imMessageExport.getPDPinNewSession(ClientUtil.getRxClientDTO(null), param);
        logger.info("ImQueryExportRpcImpl-->getPDPinNewSession queryRelationResult={}", JsonUtil.toJSONString(pdPinNewSession));
        if (pdPinNewSession != null && BusinessErrorCode.SUCCESS.getCode().equals(pdPinNewSession.getCode()) && pdPinNewSession.getData() != null) {
            return pdPinNewSession.getData();
        }
        return null;
    }

}
