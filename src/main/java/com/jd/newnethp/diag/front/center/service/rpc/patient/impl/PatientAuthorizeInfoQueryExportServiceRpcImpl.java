package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import com.jd.pop.patient.client.service.authorize.PatientAuthorizeInfoCommandExportService;
import com.jd.pop.patient.client.service.authorize.PatientAuthorizeInfoQueryExportService;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 查询医患是否授权
 *
 * @author zhaobaolin1
 * @date 2022-07-05 11:31 上午
 **/
@Service
public class PatientAuthorizeInfoQueryExportServiceRpcImpl implements PatientAuthorizeInfoQueryExportServiceRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PatientAuthorizeInfoQueryExportServiceRpcImpl.class);

    @Resource
    private PatientAuthorizeInfoQueryExportService patientAuthorizeInfoQueryExportService;
    @Resource
    private PatientAuthorizeInfoCommandExportService patientAuthorizeInfoCommandExportService;

    @Override
    @JProfiler(jKey = "PatientAuthorizeInfoQueryExportServiceRpcImpl.queryAuthorizeRelation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean queryAuthorizeRelation(PatientAuthorizeInfoClientDTO param) {
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryAuthorizeRelation", null);

        try {
            logger.info("PatientAuthorizeInfoQueryExportServiceRpcImpl->queryAuthorizeRelation,param={}", JsonUtil.toJSONString(param));
            JsfResult<Boolean> result = patientAuthorizeInfoQueryExportService.queryAuthorizeRelation(param, jsfClientInfo);
            logger.info("PatientAuthorizeInfoQueryExportServiceRpcImpl->queryAuthorizeRelation,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Throwable e) {
            logger.error("PatientAuthorizeInfoQueryExportServiceRpcImpl->queryAuthorizeRelation,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "PatientAuthorizeInfoQueryExportServiceRpcImpl.addAuthorizeRelationInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addAuthorizeRelationInfo(PatientAuthorizeInfoClientDTO param) {
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("PatientAuthorizeInfoQueryExportServiceRpcImpl.addAuthorizeRelationInfo", null);
        try {
            logger.info("PatientAuthorizeInfoQueryExportServiceRpcImpl->addAuthorizeRelationInfo->param={}", JsonUtil.toJSONString(param));
            JsfResult<Boolean> result = patientAuthorizeInfoCommandExportService.addAuthorizeRelationInfo(param, jsfClientInfo);
            logger.info("PatientAuthorizeInfoQueryExportServiceRpcImpl->addAuthorizeRelationInfo->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            logger.error("PatientAuthorizeInfoQueryExportServiceRpcImpl->addAuthorizeRelationInfo->error=", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
