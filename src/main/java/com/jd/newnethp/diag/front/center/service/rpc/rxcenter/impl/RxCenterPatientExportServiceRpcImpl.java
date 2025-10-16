package com.jd.newnethp.diag.front.center.service.rpc.rxcenter.impl;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.nethp.rx.doctor.export.common.JsfClientInfo;
import com.jd.nethp.rx.doctor.export.dto.DrugInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.DrugSkuInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.PatientDrugStockDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuAdjustApplyResultsDTO;
import com.jd.nethp.rx.doctor.export.param.*;
import com.jd.nethp.rx.doctor.export.service.patient.PatientRxExportService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.nethp.auditrx.export.common.Page;
import com.jd.pop.nethp.auditrx.export.dto.DiagListQueryDrugDTO;
import com.jd.pop.nethp.auditrx.export.dto.PatientRxInfoDTO;
import com.jd.pop.nethp.auditrx.export.dto.RxInfoDTO;
import com.jd.pop.nethp.auditrx.export.dto.RxDetailDTO;
import com.jd.pop.nethp.auditrx.export.param.DrugUrlParam;
import com.jd.pop.nethp.auditrx.export.param.RxInfoParam;
import com.jd.pop.nethp.auditrx.export.service.center.RxCenterPatientExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 描述
 * @author zhangshaodi
 * @date 2021/8/23 10:11
 */
@Service
public class RxCenterPatientExportServiceRpcImpl implements RxCenterPatientExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private RxCenterPatientExportService rxCenterPatientExportService;
    @Autowired
    private PatientRxExportService patientRxExportService;


    @Override
    @JProfiler(jKey = "rpc.rx.CenterPatientExportService.countRxToUseByTenantType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer getRxNumByPin(PersonalCenterParam personalCenterParam) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->countRxToUseByTenantType, userPin:{} personalCenterParam:{}", personalCenterParam.getUserPin(),JsonUtil.toJSONString(personalCenterParam));
            JsfResult<Integer> integerJsfResult = rxCenterPatientExportService.countRxToUseByTenantType(personalCenterParam.getUserPin(),
                    TenantTypeEnum.JD_JD.getCode().equals(personalCenterParam.getTenantType()) ? null : personalCenterParam.getTenantType());
            logger.info("RxCenterPatientExportServiceRpcImpl->countRxToUseByTenantType, userPin:{} integerJsfResult:{}", personalCenterParam.getUserPin(), JsonUtil.toJSONString(integerJsfResult));
            if(null!=integerJsfResult && integerJsfResult.isSuccess()){
                return integerJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl-->getRxNumByPin,系统异常.", e);
        }
        return null;
    }


    @Override
    @JProfiler(jKey = "rpc.rx.CenterPatientExportService.getRxDetailByRxId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxDetailDTO getRxDetailByRxId(Long rxId, String patientPin) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->getRxDetailByRxId, rxId:{} patientPin:{}", rxId, patientPin);
            JsfResult<RxDetailDTO> rxDetailResult = rxCenterPatientExportService.getRxDetailByRxId(rxId, patientPin);
            logger.info("RxCenterPatientExportServiceRpcImpl->getRxDetailByRxId, rxDetailResult:{}", JsonUtil.toJSONString(rxDetailResult));
            if (null != rxDetailResult && rxDetailResult.isSuccess()) {
                return rxDetailResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl-->getRxNumByPin,系统异常.", e);
        }
        return null;
    }

    @Override
    public List<PatientRxInfoDTO> findRxInfoList(RxInfoParam rxInfoParam) {
        try {
            com.jd.pop.nethp.auditrx.export.common.JsfClientInfo jsfClientInfo = new com.jd.pop.nethp.auditrx.export.common.JsfClientInfo();
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("RxCenterPatientExportServiceRpcImpl.findRxInfoList");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            logger.info("RxCenterPatientExportServiceRpcImpl->findRxInfoList, rxInfoParam:{}", JSON.toJSONString(rxInfoParam));
            final JsfResult<Page<PatientRxInfoDTO>> rxInfoList = rxCenterPatientExportService.findRxInfoList(rxInfoParam, jsfClientInfo);
            logger.info("RxCenterPatientExportServiceRpcImpl->findRxInfoList, rxInfoList:{}", JsonUtil.toJSONString(rxInfoList));
            if (null != rxInfoList && rxInfoList.isSuccess()) {
                if (Objects.isNull(rxInfoList.getData())) {
                    return null;
                }
                if (CollectionUtil.isNotEmpty(rxInfoList.getData().getData())) {
                    return rxInfoList.getData().getData();
                }
                return null;
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl-->findRxInfoList,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.CenterPatientExportService.findRxInfoListByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<RxInfoDTO> findRxInfoListByDiagId(Long diagId, String userPin) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->findRxInfoListByDiagId, userPin:{} diagId:{}", userPin, diagId);
            JsfResult<List<RxInfoDTO>> result = rxCenterPatientExportService.findRxInfoListByDiagId(diagId, userPin);
            logger.info("RxCenterPatientExportServiceRpcImpl->findRxInfoListByDiagId, diagId:{} result:{}", diagId, JsonUtil.toJSONString(result));
            if(null!=result && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl-->findRxInfoListByDiagId,系统异常.", e);
        }
        return null;
    }

    @Override
    @NhpJProfiler(jKey = "rpc.rx.CenterPatientExportService.saveRxSkuAdjust", mState = {JProEnum.TP, JProEnum.FunctionError},ignoreCodes = {"40207"})
    public Boolean saveRxSkuAdjust(SaveRxSkuAdjustApplyParam saveRxSkuAdjustApplyParam) {
        logger.info("RxCenterPatientExportServiceRpcImpl->saveRxSkuAdjust, saveRxSkuAdjustApplyParam:{}", JsonUtil.toJSONString(saveRxSkuAdjustApplyParam));
        JsfClientInfo jsfClientInfo = new JsfClientInfo();
        jsfClientInfo.setAppName(FrontConstant.APP_NAME);
        jsfClientInfo.setSourceMethod("RxCenterPatientExportServiceRpcImpl.saveRxSkuAdjust");
        jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        JsfResult<Boolean> result = patientRxExportService.saveRxSkuAdjustApply(saveRxSkuAdjustApplyParam, jsfClientInfo);
        logger.info("RxCenterPatientExportServiceRpcImpl->saveRxSkuAdjust, result:{}", JsonUtil.toJSONString(result));
        if(null!=result && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        logger.info("RxCenterPatientExportServiceRpcImpl-->saveRxSkuAdjust errorMsg:{}",JsonUtil.toJSONString(rpcResultErrorCode));
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @JProfiler(jKey = "rpc.rx.CenterPatientExportService.selectRxSkuAdjustApply", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxSkuAdjustApplyResultsDTO selectRxSkuAdjustApply(SelectRxSkuAdjustApplyParam selectRxSkuAdjustApplyParam) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->selectRxSkuAdjustApply, selectRxSkuAdjustApplyParam:{}", JsonUtil.toJSONString(selectRxSkuAdjustApplyParam));
            JsfClientInfo jsfClientInfo = new JsfClientInfo();
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("RxCenterPatientExportServiceRpcImpl.selectRxSkuAdjustApply");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            JsfResult<RxSkuAdjustApplyResultsDTO> result = patientRxExportService.selectRxSkuAdjustApply(selectRxSkuAdjustApplyParam, jsfClientInfo);
            if(null!=result && result.isSuccess()){
                return result.getData();
            }
            logger.info("RxCenterPatientExportServiceRpcImpl->selectRxSkuAdjustApply, result:{}", JsonUtil.toJSONString(result));
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl-->selectRxSkuAdjustApply,系统异常.", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    public List<DrugSkuInfoDTO> queryReDrugInfo(QueryReDrugParam queryReDrugParam) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->queryReDrugInfo, queryReDrugParam={}", JsonUtil.toJSONString(queryReDrugParam));
            JsfResult<List<DrugSkuInfoDTO>> result = patientRxExportService.queryReDrugInfo(queryReDrugParam, buildClientInfo("RxCenterPatientExportServiceRpcImpl.queryReDrugInfo"));
            logger.info("RxCenterPatientExportServiceRpcImpl->queryReDrugInfo, result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_RX_REPEAT_PURCHASE_DRUG_INFO_ERROR, System.currentTimeMillis(), String.format("query rx repeat purchase drug info list is null，queryReDrugParam = %s", JsonUtil.toJSONString(queryReDrugParam)));
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl->queryReDrugInfo error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_RX_REPEAT_PURCHASE_DRUG_INFO_ERROR, System.currentTimeMillis(), String.format("query rx repeat purchase drug info list error, error info = %s", e));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.CenterPatientExportService.searchDrugInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DrugInfoDTO> searchDrugInfo (List<DrugSearchParam> paramList) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->searchDrugInfo, paramList={}", JsonUtil.toJSONString(paramList));
            JsfResult<List<DrugInfoDTO>> result = patientRxExportService.searchDrugInfo( paramList,buildClientInfo("RxCenterPatientExportServiceRpcImpl.searchDrugInfo"));
            logger.info("RxCenterPatientExportServiceRpcImpl->searchDrugInfo, result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_RX_DRUG_LIMIT_INFO_ERROR, System.currentTimeMillis(), "query rx searchDrugInfo  is null");
            }
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl->searchDrugInfo error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_RX_DRUG_LIMIT_INFO_ERROR, System.currentTimeMillis(), String.format("query rx searchDrugInfo  error, error info = %s", e));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterPatientExportServiceRpcImpl.queryPatientDrugStock", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientDrugStockDTO queryPatientDrugStock(queryPatientDrugStockParam param) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->queryPatientDrugStock, paramList={}", JsonUtil.toJSONString(param));
            JsfResult<PatientDrugStockDTO> result = patientRxExportService.queryPatientDrugStock( param,buildClientInfo("RxCenterPatientExportServiceRpcImpl.queryPatientDrugStock"));
            logger.info("RxCenterPatientExportServiceRpcImpl->queryPatientDrugStock, result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            logger.info("RxCenterPatientExportServiceRpcImpl-->queryPatientDrugStock errorMsg:{}",JsonUtil.toJSONString(rpcResultErrorCode));
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        } catch (Throwable e) {
            logger.error("RxCenterPatientExportServiceRpcImpl->queryPatientDrugStock error=", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.rxCenterPatientExportService.queryDrugDTOByTenantType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagListQueryDrugDTO queryDrugDTOByTenantType(String userPin,Long diagId,String tenantType) {

        try {
            com.jd.pop.nethp.auditrx.export.common.JsfClientInfo jsfClientInfo = new com.jd.pop.nethp.auditrx.export.common.JsfClientInfo();
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("RxCenterPatientExportServiceRpcImpl.selectRxSkuAdjustApply");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
            DrugUrlParam param = new DrugUrlParam();

            param.setTenantType(tenantType);
            param.setDiagId(diagId);
            param.setPin(userPin);
            JsfResult<DiagListQueryDrugDTO> diagListQueryDrugDTOJsfResult = rxCenterPatientExportService.queryDrugDTOByTenantType(param, jsfClientInfo);
            logger.info("RxCenterPatientExportServiceRpcImpl->queryDrugDTOByTenantType, userPin:{} integerJsfResult:{}", userPin, JsonUtil.toJSONString(diagListQueryDrugDTOJsfResult));
            if(null!=diagListQueryDrugDTOJsfResult && diagListQueryDrugDTOJsfResult.isSuccess()){
                return diagListQueryDrugDTOJsfResult.getData();
            }

        }catch (Exception e){
            logger.error("RxCenterPatientExportServiceRpcImpl->queryDrugDTOByTenantType error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUGDTO_BY_TENANTTYPE_ERROR, String.format("RxCenterPatientExportServiceRpcImpl->queryDrugDTOByTenantType error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.rxCenterPatientExportService.getLastRxInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxInfoDTO getLastRxInfoByDiagId(Long diagId, String patientPin) {
        try {
            logger.info("RxCenterPatientExportServiceRpcImpl->getLastRxInfoByDiagId->diagId={}, patientPin={}", diagId, patientPin);
            JsfResult<RxInfoDTO> result = rxCenterPatientExportService.getLastRxInfoByDiagId(diagId, patientPin);
            logger.info("RxCenterPatientExportServiceRpcImpl->getLastRxInfoByDiagId->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("RxCenterPatientExportServiceRpcImpl->getLastRxInfoByDiagId error", e);
        }
        return null;
    }


    /**
     * 构建调用方信息
     *
     * @param sourceMethod 调用来源方法
     * @return 调用方信息
     */
    private JsfClientInfo buildClientInfo(String sourceMethod) {
        JsfClientInfo jsfClientInfo = new JsfClientInfo();
        jsfClientInfo.setAppName(FrontConstant.APP_NAME);
        jsfClientInfo.setSourceMethod(sourceMethod);
        jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        return jsfClientInfo;
    }
}
