package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.ImDiagQueryExport;
import com.jd.newnethp.in.diag.export.im.dto.*;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 描述 获取会话信息
 * author zhangshaodi
 *
 * @date 2021/6/28 14:54
 */
@Service
public class ImDiagQueryExportRpcImpl implements ImDiagQueryExportRpc {

    public static final String APP_PARAM="TO_PATIENT";
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ImDiagQueryExport imDiagQueryExport;

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImDiagQueryExportRpcImpl.queryPatientNewMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CurrentContentDTO> queryPatientNewMessage(String userPin, List sidList) {
        logger.info("ImDiagQueryExportRpcImpl-->queryPatientNewMessage userPin:{},sidList:{}",userPin,sidList);
        try {
            Result<List<CurrentContentDTO>> listResult = imDiagQueryExport.queryPatientNewMessage(new RxClientDTO(), userPin, sidList);
            logger.info("ImDiagQueryExportRpcImpl-->queryPatientNewMessage listResult={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && CollectionUtil.isNotEmpty(listResult.getData())) {
                return listResult.getData();
            }
        }catch (Exception e){
            logger.error("ImDiagQueryExportRpcImpl-->queryPatientNewMessage error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImDiagQueryExportRpcImpl.queryRecentUserSession", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CurrentContentDTO> queryRecentUserSession(String userPin) {
        if(StringUtil.isEmpty(userPin)){
            return Collections.emptyList();
        }
        CurrentParamLimitDTO param=new CurrentParamLimitDTO();
        param.setPin(userPin);
        param.setApp(APP_PARAM);
        param.setStartNum(0);
        param.setEndNum(2);
        ArrayList<String> tentList=new ArrayList<>();
        tentList.add(TenantTypeRelationEnum.JD_JD.getCode());
        param.setTenantTypes(tentList);
        logger.info("ImDiagQueryExportRpcImpl-->queryRecentUserSession param:{}",JsonUtil.toJSONString(param));
        Result<List<CurrentContentDTO>> listResult = imDiagQueryExport.queryCurrentSessionList(new RxClientDTO(),param);
        logger.info("ImDiagQueryExportRpcImpl-->queryRecentUserSession listResult={}", JsonUtil.toJSONString(listResult));
        if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && CollectionUtil.isNotEmpty(listResult.getData())) {
            return listResult.getData();
        }
        return Collections.emptyList();
    }

    @Override
    @JProfiler(jKey = "rpc.diagIn.ImDiagQueryExportRpcImpl.getImPic", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ImPictureDTO> getImPic(ImPicLimit imPicLimit) {
        if(imPicLimit == null){
            return Collections.emptyList();
        }

        logger.info("ImDiagQueryExportRpcImpl-->getImPic param:{}",JsonUtil.toJSONString(imPicLimit));
        Result<List<ImPictureDTO>> listResult = imDiagQueryExport.getImPic(new RxClientDTO(),imPicLimit);
        logger.info("ImDiagQueryExportRpcImpl-->getImPic listResult={}", JsonUtil.toJSONString(listResult));
        if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && CollectionUtil.isNotEmpty(listResult.getData())) {
            return listResult.getData();
        }
        return Collections.emptyList();
    }

    @Override
    @JProfiler(jKey = "rpc.ImDiagQueryExportRpcImpl.queryCurrentSessionList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CurrentContentDTO> queryCurrentSessionList(CurrentParamLimitDTO currentParamLimitDTO) {
        logger.info("ImDiagQueryExportRpcImpl#queryCurrentSessionList -> currentParamLimitDTO={}", JsonUtil.toJSONString(currentParamLimitDTO));
        if (Objects.isNull(currentParamLimitDTO)) {
            logger.info("ImDiagQueryExportRpcImpl#queryCurrentSessionList -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<CurrentContentDTO> currentContentDTOList = null;
        try {
            Result<List<CurrentContentDTO>> result = imDiagQueryExport.queryCurrentSessionList(ClientUtil.getRxClientDTO(null), currentParamLimitDTO);
            logger.info("ImDiagQueryExportRpcImpl#queryCurrentSessionList -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && CollectionUtil.isNotEmpty(result.getData())) {
                currentContentDTOList = result.getData();
            }
        } catch (Exception e) {
            logger.error("ImDiagQueryExportRpcImpl#queryCurrentSessionList -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return currentContentDTOList;
    }

    @Override
    @JProfiler(jKey = "rpc.imDiagQueryExport.getBatchRelationNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PidDpinNewDTO getBatchRelation(String userPin,String doctorPin,List<Long> pidList) {
        try {
            QueryPidDpinNewParam queryPidDpinNewParam = new QueryPidDpinNewParam();
            queryPidDpinNewParam.setDoctorPin(doctorPin);
            queryPidDpinNewParam.setUserPin(userPin);
            queryPidDpinNewParam.setPidList(pidList);
            logger.info("ImDiagQueryExportRpcImpl#getBatchRelation -> queryPidDpinNewParam={}", JsonUtil.toJSONString(queryPidDpinNewParam));
            Result<PidDpinNewDTO> batchRelationNew = imDiagQueryExport.getBatchRelationNew(new RxClientDTO(), queryPidDpinNewParam);
            logger.info("ImDiagQueryExportRpcImpl#getBatchRelation -> userPin={},batchRelationNew={}",userPin, JsonUtil.toJSONString(batchRelationNew));
            if (batchRelationNew != null && BusinessErrorCode.SUCCESS.getCode().equals(batchRelationNew.getCode()) && batchRelationNew.getData() != null) {
                return batchRelationNew.getData();
            }
        }catch (Exception e){
            logger.error("ImDiagQueryExportRpcImpl#getBatchRelation -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_DIAG_QUERY_EXPORT_GET_BATCH_RELATION_NEW_ERROR, String.format("查患者档案对应的最新会话信息异常，logId=%s, error=%s", MDC.get(SystemConstant.NHP_TRACE_LOGID), e));
        }
        return null;
    }

    public static void main(String[] args) {
        String aa = "{\"code\":\"0000\",\"data\":{},\"msg\":\"OK\",\"success\":true}";
        Result<PidDpinNewDTO> batchRelationNew = JsonUtil.parseObject(aa, new TypeReference<Result<PidDpinNewDTO>>() {});
        System.out.println("2222222"+JsonUtil.toJSONString(batchRelationNew));
        System.out.println("2222222");
        System.out.println("2222222"+batchRelationNew.getData().equals("{}"));
        System.out.println("2222222"+batchRelationNew.getData() != null);
        if (batchRelationNew != null && BusinessErrorCode.SUCCESS.getCode().equals(batchRelationNew.getCode()) && batchRelationNew.getData() != null) {
            PidDpinNewDTO data = batchRelationNew.getData();
            System.out.println("33333:"+data);
        }

    }


}