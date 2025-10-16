package com.jd.newnethp.diag.front.center.service.rpc.ai.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.ai.JDHDoctorAiAvatarClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;
import com.jdh.nethp.doctor.diag.client.aiavatar.service.JDHDoctorAiAvatarClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * AI医生相关接口实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class JDHDoctorAiAvatarClientRpcImpl implements JDHDoctorAiAvatarClientRpc {

    @Autowired
    private JDHDoctorAiAvatarClient jDHDoctorAiAvatarClient;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_AI_AVATAR_DATA_BY_PAGE_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<JDHDoctorAiAvatarInfoDTO> queryAiAvatarDataByPageInfo(String usageScenario, DoctorAiAvatarInQueryParam param) {
        if (StringUtil.isBlank(usageScenario)) {
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryAiAvatarDataByPageInfo->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_AI_AVATAR_DATA_BY_PAGE_INFO+"_"+usageScenario);
            NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryAiAvatarDataByPageInfo, param={}, nhpClientInfo={}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(nhpClientInfo));
            JsfResult<List<JDHDoctorAiAvatarInfoDTO>> result = jDHDoctorAiAvatarClient.queryAiAvatarDataByPageInfo(ClientUtil.buildNhpClientInfo(), param);
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryAiAvatarDataByPageInfo, result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryAiAvatarDataByPageInfo error! param={}, error=", JsonUtil.toJSONString(param), e);
        }finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_DOCTOR_AI_AVATAR_INFO_LIST_BY_ID_OR_PIN, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<JDHDoctorAiAvatarInfoDTO> queryDoctorAiAvatarInfoListByIdOrPin(String usageScenario, DoctorAiAvatarInQueryParam param) {
        if (StringUtil.isBlank(usageScenario)) {
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfoListByIdOrPin->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_DOCTOR_AI_AVATAR_INFO_LIST_BY_ID_OR_PIN+"_"+usageScenario);
            NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfoListByIdOrPin, param={}, nhpClientInfo={}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(nhpClientInfo));
            JsfResult<List<JDHDoctorAiAvatarInfoDTO>> result = jDHDoctorAiAvatarClient.queryDoctorAiAvatarInfoListByIdOrPin(ClientUtil.buildNhpClientInfo(), param);
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfoListByIdOrPin, result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfoListByIdOrPin error! param={}, error=", JsonUtil.toJSONString(param), e);
        }finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_DOCTOR_AI_AVATAR_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public JDHDoctorAiAvatarInfoDTO queryDoctorAiAvatarInfo(String usageScenario, DoctorAiAvatarInQueryParam doctorAiAvatarInQueryParam) {
        if (StringUtil.isBlank(usageScenario)) {
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfo->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.JDH_DOCTOR_AI_AVATAR_QUERY_DOCTOR_AI_AVATAR_INFO+"_"+usageScenario);
            NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfo, param={}, nhpClientInfo={}", JsonUtil.toJSONString(doctorAiAvatarInQueryParam), JsonUtil.toJSONString(nhpClientInfo));
            JsfResult<JDHDoctorAiAvatarInfoDTO> result = jDHDoctorAiAvatarClient.queryDoctorAiAvatarInfo(ClientUtil.buildNhpClientInfo(), doctorAiAvatarInQueryParam);
            log.info("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfo, result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            log.error("JDHDoctorAiAvatarClientRpcImpl->queryDoctorAiAvatarInfo error! param={}, error=", JsonUtil.toJSONString(doctorAiAvatarInQueryParam), e);
        }finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }
}
