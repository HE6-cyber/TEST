package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.PatientImPageExportRpc;
import com.jd.newnethp.in.diag.export.impage.PatientImPageExport;
import com.jd.newnethp.in.diag.export.impage.dto.PatientImPageSwitch;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 互医患者IM页JSF接口
 * @author ：zhangna12
 * @date ：2023/12/4 11:18 下午
 */
@Service
public class PatientImPageExportRpcImpl implements PatientImPageExportRpc {
    private static final Logger log = LoggerFactory.getLogger(PatientImPageExportRpcImpl.class);

    @Resource
    private PatientImPageExport patientImPageExport;

    @Override
    @JProfiler(jKey = "front.center.PatientImPageExportRpcImpl.pageSupport", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object pageSupport(Long diagId, String userPin, String pageId) {
        log.info("PatientImPageExportRpcImpl -> pageSupport start, diagId={},userPin={},pageId={}", diagId,userPin,pageId);
        try {
            Result result = patientImPageExport.pageSupport(diagId, userPin, pageId);
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            log.info("PatientImPageExportRpcImpl -> pageSupport end, result={}", JsonUtil.toJSONString(result));
        }catch (Throwable t){
            log.error("PatientImPageExportRpcImpl -> pageSupport error.", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 患者进入问诊切量接口
     * @param patientImPageSwitchList
     * @return
     */
    @Override
    @JProfiler(jKey = "front.center.PatientImPageExportRpcImpl.getEnterDiagSwitchJsf", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getEnterDiagSwitchJsf(List<PatientImPageSwitch> patientImPageSwitchList) {
        Result sessionList = patientImPageExport.getEnterDiagSwitchJsf(patientImPageSwitchList);
        if (Objects.nonNull(sessionList)) {
            return sessionList.getData();
        }
        return null;
    }

}
