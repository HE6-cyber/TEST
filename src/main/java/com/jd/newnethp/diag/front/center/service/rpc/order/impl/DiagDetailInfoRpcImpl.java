package com.jd.newnethp.diag.front.center.service.rpc.order.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.domain.NhpDiagOrderGroupDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.order.center.query.export.DiagDetailInfoExport;
import com.jd.newnethp.order.center.query.export.DiagInfoExport;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagOrderGroupDTO;
import com.jd.newnethp.order.center.query.export.model.DiagSupplyInfoDTO;
import com.jd.newnethp.order.center.query.export.param.*;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaobaolin1
 * @date 2021-11-29 3:51 下午
 **/
@Service
public class DiagDetailInfoRpcImpl implements DiagDetailInfoRpc {

    private static Logger logger = LogUtil.getLogger(DiagDetailInfoRpcImpl.class);
    private final static String DIAGDETAILEXPORT_TOKEN = "8080186649774336839";

    @Autowired
    private DiagDetailInfoExport diagDetailInfoExport;
    @Autowired
    private DiagInfoExport diagInfoExport;



    /**
     * 根据单号获取问诊补充信息
     * @return
     */
    @Override
    @JProfiler(jKey = "DiagDetailInfoRpcImpl.queryDiagSupplyInfoListByDiagId")
    public List<DiagSupplyInfoDTO> queryDiagSupplyInfoListByDiagId(QueryDiagSupplyInfoListParam queryDiagSupplyInfoListParam) {
        logger.info("DiagDetailInfoRpcImpl -> queryDiagSupplyInfoListByDiagId start, queryDiagSupplyInfoListParam={}", JsonUtil.toJSONString(queryDiagSupplyInfoListParam));
        try{
            JsfResult<List<DiagSupplyInfoDTO>> jsfResult = diagInfoExport.queryDiagSupplyInfoListByDiagId(queryDiagSupplyInfoListParam, ClientUtil.buildClientInfo(""));
            logger.info("DiagDetailInfoRpcImpl -> queryDiagSupplyInfoListByDiagId end, result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable t){
            Profiler.businessAlarm("diagInfoExport.queryDiagSupplyInfoListByDiagId", System.currentTimeMillis(),
                    "获取资料信心异常，queryDiagSupplyInfoListParam="+JsonUtil.toJSONString(queryDiagSupplyInfoListParam)+",logId="+ MDC.get("logid"));
            logger.error("DiagDetailInfoRpcImpl -> queryDiagInfoListByDiagIds 系统异常, exception", t);
            return null;
        }
    }


    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryDiagInfoByDiagId(String userPin, Long diagId) {
        if (!NumberUtil.isGreaterThanZero(diagId)) return null;
        try {
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoByDiagId,diagId={}", JsonUtil.toJSONString(diagId));
            QueryDiagInfoByDiagIdParam diagIdParam = new QueryDiagInfoByDiagIdParam();
            diagIdParam.setUserPin(userPin);
            diagIdParam.setDiagId(diagId);
            JsfResult<Map<String, Object>> result = diagDetailInfoExport.queryDiagInfoByDiagId(diagIdParam, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoByDiagId result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                Map<String, Object> data = result.getData();
                if (MapUtils.isNotEmpty(data)) {
                    DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(data), DiagInfoDTO.class);
                    DiagInfoUtil.setDoctorMsg(diagInfoDTO);
                    logger.info("DiagDetailInfroRpcImpl->queryDiagInfoByDiagId,diagInfoDTO:{}",JsonUtil.toJSONString(diagInfoDTO));
                    return diagInfoDTO;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            logger.error("DiagOrderInfoExport->queryDiagInfoByDiagId出错，diagId:{}",diagId);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);


    }

    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagStatusByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryDiagInfoByOrderId(String userPin, Long diagId) {
        if (!NumberUtil.isGreaterThanZero(diagId)) return null;
        try {
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoByOrderId,diagId={}", JsonUtil.toJSONString(diagId));
            QueryDiagInfoByOrderIdParam orderIdParam = new QueryDiagInfoByOrderIdParam();
            orderIdParam.setOrderId(diagId);
            orderIdParam.setUserPin(userPin);
            JsfResult<Map<String, Object>> result = diagDetailInfoExport.queryDiagInfoByOrderId(orderIdParam, RxClientUtil.getNhpDiagStatusForOrderCenterWithToken());
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                Map<String, Object> data = result.getData();
                if (Objects.nonNull(data)) {
                    DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(data), DiagInfoDTO.class);
                    DiagInfoUtil.setDoctorMsg(diagInfoDTO);
                    logger.info("DiagDetailInfroRpcImpl->queryDiagInfoByOrderId,diagInfoDTO:{}",JsonUtil.toJSONString(diagInfoDTO));
                    return diagInfoDTO;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            logger.error("DiagOrderInfoExport->queryDiagInfoByOrderId，error，diagId:{}",diagId);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagStatusByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryDiagInfoDetailByOrderId(String userPin, Long diagId) {
        if (!NumberUtil.isGreaterThanZero(diagId)) return null;
        try {
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoDetailByOrderId,diagId={}", JsonUtil.toJSONString(diagId));
            QueryDiagInfoByOrderIdParam orderIdParam = new QueryDiagInfoByOrderIdParam();
            orderIdParam.setOrderId(diagId);
            orderIdParam.setUserPin(userPin);
            JsfResult<Map<String, Object>> result = diagDetailInfoExport.queryDiagInfoByOrderId(orderIdParam, RxClientUtil.getNhpDiagInfoDetailForOrderCenterWithToken());
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                Map<String, Object> data = result.getData();
                if (Objects.nonNull(data)) {
                    DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(data), DiagInfoDTO.class);
                    logger.info("DiagDetailInfroRpcImpl->queryDiagInfoDetailByOrderId,diagInfoDTO:{}",JsonUtil.toJSONString(diagInfoDTO));
                    return diagInfoDTO;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            logger.error("DiagOrderInfoExport->queryDiagInfoByOrderId，error，diagId:{}",diagId);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagInfoListByDiagIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Map<String, Object>> queryDiagInfoListByDiagIds(List<Long> diagIdList) {
        try {
            NhpClientInfo nhpClientInfo = new NhpClientInfo();
            nhpClientInfo.setAppCode(FrontConstant.JDOS_APP_NAME);
            nhpClientInfo.setAppToken(DIAGDETAILEXPORT_TOKEN);
            nhpClientInfo.setClientIp(IpUtil.getInetAddressNoException(false));
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoListByDiagIds,diagIdList={}", JsonUtil.toJSONString(diagIdList));
            JsfResult<List<Map<String, Object>>> result = diagDetailInfoExport.queryDiagInfoListByDiagIds(diagIdList, nhpClientInfo);
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoListByDiagIds,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                List<Map<String, Object>> data = result.getData();
                if (CollectionUtil.isNotEmpty(data)) {
                    data.forEach(DiagInfoUtil::setDoctorMsg);
                }
                return data;
            }
        } catch (Throwable e) {
            logger.error("DiagDetailInfroRpcImpl->queryDiagInfoListByDiagIds,error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagDetailListByParentDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagInfoDTO> queryDiagDetailListByParentDiagId(QueryDiagInfoListByParentDiagIdParam query) {
        try {
            NhpClientInfo nhpClientInfo = new NhpClientInfo();
            nhpClientInfo.setAppCode(FrontConstant.JDOS_APP_NAME);
            nhpClientInfo.setAppToken(DIAGDETAILEXPORT_TOKEN);
            nhpClientInfo.setClientIp(IpUtil.getInetAddressNoException(false));
            logger.info("DiagDetailInfroRpcImpl->queryDiagDetailListByParentDiagId,param={}", JsonUtil.toJSONString(query));
            JsfResult<List<Map<String, Object>>> result = diagDetailInfoExport.queryDiagInfoListByParentDiagId(query, nhpClientInfo);
            logger.info("DiagDetailInfroRpcImpl->queryDiagDetailListByParentDiagId,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                List<Map<String,Object>> list = result.getData();
                if(CollectionUtil.isEmpty(list)){
                    return null;
                }
                List<DiagInfoDTO> diagList = Lists.newArrayList();
                for(Map<String,Object> diag : list){
                    DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(diag), DiagInfoDTO.class);
                    DiagInfoUtil.setDoctorMsg(diagInfoDTO);
                    diagList.add(diagInfoDTO);
                }
                return diagList;
            }
        } catch (Throwable e) {
            logger.error("DiagDetailInfroRpcImpl->queryDiagInfoListByDiagIds,error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "front.rpc.DiagDetailInfoRpcImpl.selectByGroupIdAndUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NhpDiagOrderGroupDTO> selectByGroupIdAndUserPin(String userPin, String groupId, String groupType) {
        NhpClientInfo clientInfo = RxClientUtil.getNhpClientInfo("front.selectByGroupIdAndUserPin","");
        QueryDiagGroupParam diagGroupParam = new QueryDiagGroupParam();
        diagGroupParam.setGroupId(groupId);
        diagGroupParam.setUserPin(userPin);
        diagGroupParam.setGroupType(groupType);


        JsfResult<List<DiagOrderGroupDTO>> result = diagInfoExport.queryByGroupIdAndUserPin(diagGroupParam, clientInfo);
        List<DiagOrderGroupDTO> data = result.getData();
        if (CollectionUtil.isNotEmpty(data)) {
            List<NhpDiagOrderGroupDTO> nhpDiagOrderGroupDTOS = new ArrayList<>();

            NhpDiagOrderGroupDTO diagOrderGroupDTO;
            for (DiagOrderGroupDTO groupDTO : data) {
                if (groupDTO == null) {
                    continue;
                }
                diagOrderGroupDTO = new NhpDiagOrderGroupDTO();
                BeanUtil.copyProperties(groupDTO, diagOrderGroupDTO);

                nhpDiagOrderGroupDTOS.add(diagOrderGroupDTO);
            }
            return nhpDiagOrderGroupDTOS;

        }

        return new ArrayList<>();


    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DIAG_DETAIL_INFO_QUERY_BY_DIAG_ID, mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagDetailDTO queryDiagDetailByDiagId(QueryDiagDetailByDiagIdParam param) {
        logger.info("DiagDetailInfoRpcImpl->queryDiagDetailByDiagId->param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<Map<String, Object>> jsfResult = diagDetailInfoExport.queryDiagDetailByDiagId(param, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("DiagDetailInfoRpcImpl->queryDiagDetailByDiagId->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                Map<String, Object> data = jsfResult.getData();
                if (Objects.nonNull(data)) {
                    DiagDetailDTO diagDetail = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(data), DiagDetailDTO.class);
                    DiagInfoUtil.setDoctorMsg(diagDetail);
                    logger.info("DiagDetailInfoRpcImpl->queryDiagDetailByDiagId, diagDetail={}",JsonUtil.toJSONString(diagDetail));
                    return diagDetail;
                } else {
                    return null;
                }
            }
        } catch (Exception e) {
            logger.error("DiagOrderInfoExport->queryDiagDetailByDiagId，error，diagId:{}", param.getDiagId());
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR, e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.message.DiagDetailInfoRpcImpl.queryDiagInfoListByOrderIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Map<String, Object>> queryDiagInfoListByOrderIds(List<Long> orderIdList) {
        try {
            NhpClientInfo nhpClientInfo = new NhpClientInfo();
            nhpClientInfo.setAppCode(FrontConstant.JDOS_APP_NAME);
            nhpClientInfo.setAppToken(DIAGDETAILEXPORT_TOKEN);
            nhpClientInfo.setClientIp(IpUtil.getInetAddressNoException(false));
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoListByOrderIds,orderIdList={}", JsonUtil.toJSONString(orderIdList));
            JsfResult<List<Map<String, Object>>> result = diagDetailInfoExport.queryDiagInfoListByOrderIds(orderIdList, nhpClientInfo);
            logger.info("DiagDetailInfroRpcImpl->queryDiagInfoListByOrderIds,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                List<Map<String, Object>> data = result.getData();
                if (CollectionUtil.isNotEmpty(data)) {
                    data.forEach(DiagInfoUtil::setDoctorMsg);
                }
                return data;
            }
        } catch (Throwable e) {
            logger.error("DiagDetailInfroRpcImpl->queryDiagInfoListByOrderIds,error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

}