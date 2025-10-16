package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.SessionTenantExport;
import com.jd.newnethp.in.diag.export.im.dto.*;
import com.jd.newnethp.in.diag.export.im.query.IMQueryParamDTO;
import com.jd.newnethp.in.diag.export.im.query.IMUnReadParamDTO;
import com.jd.newnethp.in.diag.export.im.query.ImQueryExport;
import com.jd.newnethp.in.diag.export.im.query.TenantSessionQueryExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 诊中会话查询rpc
 * <p>
 * author zhangshaodi
 *
 * @date 2022/7/5 17:32
 */
@Service
public class ImQueryExportRpcImpl implements ImQueryExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ImQueryExport imQueryExport;
    @Resource
    private TenantSessionQueryExport tenantSessionQueryExport;
    @Autowired
    private SessionTenantExport sessionTenantExport;


    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.queryCurrentSessionList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CurrentContentDTO> queryCurrentSessionList(IMQueryParamDTO iMQueryParamDTO) {
        try {
            logger.info("ImQueryExportRpcImpl-->queryCurrentSessionList iMQueryParamDTO={}", JsonUtil.toJSONString(iMQueryParamDTO));
            Result<List<CurrentContentDTO>> listResult = imQueryExport.queryCurrentSessionList(RxClientUtil.getNhpClientInfo(), iMQueryParamDTO);
            logger.info("ImQueryExportRpcImpl-->queryCurrentSessionList listResult={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && listResult.getData() != null) {
                return listResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->queryCurrentSessionList error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    public TenantSessionDTO queryTenantSession(String userPin, String sid, Integer type) {
        try {
            logger.info("ImQueryExportRpcImpl->queryTenantSession,userPin={},sid={}", userPin, sid);
            Result<TenantSessionDTO> result = tenantSessionQueryExport.queryTenantSession(RxClientUtil.getNhpClientInfo(), userPin, sid, type);
            logger.info("ImQueryExportRpcImpl->queryTenantSession,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            return null;
        } catch (Throwable e) {
            logger.error("ImQueryExportRpcImpl->queryTenantSession,error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public List<TenantSessionDTO> queryTenantSessions(String userPin, Integer type) {
        try {
            logger.info("ImQueryExportRpcImpl->queryTenantSessions,userPin={},type={}", userPin, type);
            Result<List<TenantSessionDTO>> result = tenantSessionQueryExport.queryTenantSessions(RxClientUtil.getNhpClientInfo(), userPin, type);
            logger.info("ImQueryExportRpcImpl->queryTenantSessions,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            return null;
        } catch (Throwable e) {
            logger.error("ImQueryExportRpcImpl->queryTenantSessions,error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.queryUserUnReadNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryUserUnReadNum(IMUnReadParamDTO imUnReadParamDTO) {
        try {
            logger.info("ImQueryExportRpcImpl-->queryUserUnReadNum imUnReadParamDTO={}", JsonUtil.toJSONString(imUnReadParamDTO));
            Result<Long> longResult = imQueryExport.queryUserUnReadNum(RxClientUtil.getNhpClientInfo(), imUnReadParamDTO);
            logger.info("ImQueryExportRpcImpl-->queryUserUnReadNum longResult={}", JsonUtil.toJSONString(longResult));
            if (longResult != null && BusinessErrorCode.SUCCESS.getCode().equals(longResult.getCode()) && longResult.getData() != null) {
                return longResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->queryUserUnReadNum error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.queryRelation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientDoctorRelationPinDTO queryRelation(String userPin, String doctorPin) {
        try {
            logger.info("ImQueryExportRpcImpl-->queryRelation userPIn={},doctorPin={}", userPin,doctorPin);
            Result<PatientDoctorRelationPinDTO> queryRelationResult = imQueryExport.queryRelation(RxClientUtil.getNhpClientInfo(), userPin, doctorPin);
            logger.info("ImQueryExportRpcImpl-->queryRelation queryRelationResult={}", JsonUtil.toJSONString(queryRelationResult));
            if (queryRelationResult != null && BusinessErrorCode.SUCCESS.getCode().equals(queryRelationResult.getCode()) && queryRelationResult.getData() != null) {
                return queryRelationResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->queryRelation error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IMQUERYEXPORT_QUERYRELATION,String.format("查医患会话异常", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.createGroup", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String createGroup(SessionTenantParam param) {
        try {
            logger.info("ImQueryExportRpcImpl-->createGroup param={}", JsonUtil.toJSONString(param));
            if (param == null
                    || StringUtil.isAnyBlank(param.getOperatePin(), param.getGroupAvatar(), param.getTenantType(), param.getAddressBookType(), param.getBusinessId(), param.getSessionName())
                    || !checkSessionTenantItemList(param.getSessionTenantItemList())) {
                return null;
            }

            Result<String> result = sessionTenantExport.createGroup(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.diagin.impl.ImQueryExportRpcImpl.createGroup"), param);
            logger.info("ImQueryExportRpcImpl-->createGroup result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->createGroup error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IMQUERYEXPORT_CREATEGROUP, String.format("创建会话异常", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.updateMsgByMid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean updateMsgByMid(SessionMidParam param) {
        try {
            logger.info("ImQueryExportRpcImpl-->updateMsgByMid param={}", JsonUtil.toJSONString(param));
            if (param == null
                    || StringUtil.isAnyBlank(param.getApp(),param.getChangeJson(),param.getMid(),param.getClientType(),param.getPin(),param.getSid())) {
                return false;
            }
            if (param.getTimeStamp() == null){
                param.setTimeStamp(System.currentTimeMillis());
            }
            Result<Boolean> result = sessionTenantExport.updateSessionMid(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.diagin.impl.ImQueryExportRpcImpl.updateMsgByMid"), param);
            logger.info("ImQueryExportRpcImpl-->updateMsgByMid result={}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || !result.getData()) {
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return true;
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->updateMsgByMid error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IMQUERYEXPORT_UPDATEMSGBYMID, String.format("更新会话异常", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
    /**
     * 参数校验
     *
     * @param sessionTenantItemList
     * @return
     */
    private boolean checkSessionTenantItemList(List<SessionTenantItem> sessionTenantItemList) {
        if (CollectionUtil.isEmpty(sessionTenantItemList)) {
            return false;
        }
        for (SessionTenantItem sessionTenantItem : sessionTenantItemList) {
            if (sessionTenantItem == null || StringUtil.isBlank(sessionTenantItem.getPin()) || sessionTenantItem.getType() == null) {
                return false;
            }
        }
        return true;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.queryRelationCache", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientDoctorRelationPinDTO queryRelationCache(String userPin, String doctorPin) {
        try {
            logger.info("ImQueryExportRpcImpl-->queryRelationCache userPIn={},doctorPin={}", userPin,doctorPin);
            Result<PatientDoctorRelationPinDTO> queryRelationResult = imQueryExport.queryRelationCache(RxClientUtil.getNhpClientInfo(), userPin, doctorPin);
            logger.info("ImQueryExportRpcImpl-->queryRelationCache queryRelationResult={}", JsonUtil.toJSONString(queryRelationResult));
            if (queryRelationResult != null && BusinessErrorCode.SUCCESS.getCode().equals(queryRelationResult.getCode()) && queryRelationResult.getData() != null) {
                return queryRelationResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl-->queryRelationCache error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IMQUERYEXPORT_QUERYRELATION_CACHE,String.format("查医患会话异常", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 更新会话指定mid的消息（追加更新change）
     * 接口超时 5000， todo
     */
    @Override
    @JProfiler(jKey = "rpc.diagIn.imQueryExport.updateMergeChangeSessionByMid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateMergeChangeSessionByMid(SessionMidParam param) {
        logger.info("ImQueryExportRpcImpl -> updateMergeChangeSessionByMid start, param={}", JsonUtil.toJSONString(param));
        if (param == null){
            return false;
        }
        try {
            Result<Boolean> jsfResult = sessionTenantExport.updateMergeChangeSessionByMid(RxClientUtil.getRxClientDTO(null), param);
            logger.info("ImQueryExportRpcImpl -> updateMergeChangeSessionByMid, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("ImQueryExportRpcImpl -> updateMergeChangeSessionByMid error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_INDIAG_SESSION_UPDATEMERGECHANGESESSIONBYMID_ERROR,String.format("更新会话指定mid的消息异常", MDC.get(SystemConstant.RX_LOGID)));
        }
        return false;
    }

}
