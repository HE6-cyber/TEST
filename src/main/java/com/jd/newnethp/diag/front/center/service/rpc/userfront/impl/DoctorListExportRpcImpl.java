package com.jd.newnethp.diag.front.center.service.rpc.userfront.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.DoctorListExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.user.front.jsf.export.DoctorListExport;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListByIdListParamDTO;
import com.jdh.user.front.jsf.export.dto.SearchAiDoctorListParamDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 医生列表接口RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorListExportRpcImpl implements DoctorListExportRpc {

    @Autowired
    private DoctorListExport doctorListExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_GET_DOCTOR_LIST_BY_ID_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO getDoctorListByIdList(String usageScenario, GetDoctorListByIdListParamDTO getDoctorListByIdListParam) {
        if (log.isInfoEnabled()) {
            log.info("DoctorListExportRpcImpl->getDoctorListByIdList->usageScenario={}, getDoctorListByIdListParam={}", usageScenario, JsonUtil.toJSONString(getDoctorListByIdListParam));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("DoctorListExportRpcImpl->getDoctorListByIdList->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.DOCTOR_LIST_SERVICE_GET_DOCTOR_LIST_BY_ID_LIST + "_" + usageScenario);
            Result<DoctorListResultDTO>  jsfResult = doctorListExport.getDoctorListByIdList(getDoctorListByIdListParam, ClientUtil.buildUserFrontClientInfo());
            if (log.isInfoEnabled()) {
                log.info("DoctorListExportRpcImpl->getDoctorListByIdList->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            log.error("DoctorListExportRpcImpl->getDoctorListByIdList->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_SEARCH_AI_DOCTOR_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO searchAiDoctorList(String usageScenario, SearchAiDoctorListParamDTO param) {
        if (log.isInfoEnabled()) {
            log.info("DoctorListExportRpcImpl->searchAiDoctorList->usageScenario={}, param={}", usageScenario, JsonUtil.toJSONString(param));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("DoctorListExportRpcImpl->searchAiDoctorList->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.DOCTOR_LIST_SERVICE_SEARCH_AI_DOCTOR_LIST + "_" + usageScenario);
            Result<DoctorListResultDTO> jsfResult = doctorListExport.searchAiDoctorList(param, ClientUtil.buildNhpClientInfo());
            if (log.isInfoEnabled()) {
                log.info("DoctorListExportRpcImpl->searchAiDoctorList->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            log.error("DoctorListExportRpcImpl->searchAiDoctorList->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }
}
