package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListInnerParam;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.common.utils.PatientAgeUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.*;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListForDoctorPlatDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListForDoctorPlatParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.identify.export.dto.AliveDiagInfo;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryAliveDiagInfoParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryRecentDiagInfoParam;
import com.jd.newnethp.trade.center.identify.export.service.DoctorPatientExport;
import com.jd.newnethp.trade.center.identify.export.service.doctor.MyDiagInfoExport;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/23 14:40
 */
@Service
public class DiagInfoQueryExportRpcImpl implements DiagInfoQueryExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DiagInfoQueryExport diagInfoQueryExport;
    @Autowired
    private MyDiagInfoExport myDiagInfoExport;
    @Autowired
    private DoctorPatientExport doctorPatientExport;


    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExportRpcImpl.getNethpDiagInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO getDiagInfoByDiagIdAndUserPin(Long diagId, String userPin) {

        DiagQueryParam diagQueryParam=new DiagQueryParam();
        diagQueryParam.setDiagId(diagId);
        diagQueryParam.setUserPin(userPin);
        logger.info("DiagInfoQueryExportRpcImpl-->getDiagInfoByDiagIdAndUserPin diagId:{},userPin={}", diagId, userPin);
        Result<DiagInfoDTO> diagInfoDTO = diagInfoQueryExport.getNethpDiagInfoByDiagId(RxClientUtil.getNhpClientInfo(), diagQueryParam);
        logger.info("DiagInfoQueryExportRpcImpl-->getDiagInfoByDiagIdAndUserPin diagInfoDTO:{}", JsonUtil.toJSONString(diagInfoDTO));

        if(diagInfoDTO !=null && BusinessErrorCode.SUCCESS.getCode().equals(diagInfoDTO.getCode()) && diagInfoDTO.getData()!=null){
            DiagInfoDTO data = diagInfoDTO.getData();
            DiagInfoUtil.setDoctorMsg(data);
            return diagInfoDTO.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExportRpcImpl.queryNethpDiagInfoListForDoctorPlat", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<QueryDiagListForDoctorPlatDTO> queryNethpDiagInfoListForDoctorPlat(QueryEsListForDoctorPlatParam param) {
        try {
            logger.info("DiagInfoQueryExportRpcImpl-->queryNethpDiagInfoListForDoctorPlat param:{}", JsonUtil.toJSONString(param));
            Result<Pagination<QueryDiagListForDoctorPlatDTO>> result = diagInfoQueryExport.queryNethpDiagInfoListForDoctorPlat(RxClientUtil.getNhpClientInfo(), param);
            logger.info("DiagInfoQueryExportRpcImpl-->queryNethpDiagInfoListForDoctorPlat result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->queryNethpDiagInfoListForDoctorPlat exception:", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExportRpcImpl.getNethpDiagInfoByOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO getDiagInfoByOrderIdAndUserPin(Long orderId, String userPin) {
        DiagQueryParam diagQueryParam=new DiagQueryParam();
        diagQueryParam.setOrderId(orderId);
        diagQueryParam.setUserPin(userPin);
        logger.info("DiagInfoQueryExportRpcImpl-->DiagInfoQueryExportRpcImpl diagQueryParam:{}", JsonUtil.toJSONString(diagQueryParam));
        Result<DiagInfoDTO> diagInfoDTO = diagInfoQueryExport.getNethpDiagInfoByOrderId(RxClientUtil.getNhpClientInfo(), diagQueryParam);
        logger.info("DiagInfoQueryExportRpcImpl-->getDiagInfoByOrderIdAndUserPin diagInfoDTO:{}", JsonUtil.toJSONString(diagInfoDTO));

        if(diagInfoDTO !=null && BusinessErrorCode.SUCCESS.getCode().equals(diagInfoDTO.getCode()) && diagInfoDTO.getData()!=null){
            DiagInfoDTO data = diagInfoDTO.getData();
            DiagInfoUtil.setDoctorMsg(data);
            return diagInfoDTO.getData();
        }
        return null;
    }
    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExport.queryNethpDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<QueryDiagListDTO> queryNethpDiagInfoList(QueryEsListParam queryEsListParam) {
        try {
            logger.info("DiagInfoQueryExportRpcImpl->queryNethpDiagInfoList, userPin:{} queryEsListParam:{}", queryEsListParam.getUserPin(),JsonUtil.toJSONString(queryEsListParam));
            Result<Pagination<QueryDiagListDTO>> response = diagInfoQueryExport.queryNethpDiagInfoList(RxClientUtil.getNhpClientInfo(), queryEsListParam);
            logger.info("DiagInfoQueryExportRpcImpl->queryNethpDiagInfoList, userPin:{} response:{}", queryEsListParam.getUserPin(),JsonUtil.toJSONString(response));
            if (response != null && BusinessErrorCode.SUCCESS.getCode().equals(response.getCode()) || response.getData() != null) {
                return response.getData();
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->queryNethpDiagInfoList,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExport.queryDoctorDiagCount", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AliveDiagInfo> queryDoctorDiagCount(List<Long> doctorIdList, List<Integer> diagTypeList) {
        QueryAliveDiagInfoParam param=new QueryAliveDiagInfoParam();
        param.setDiagTypeList(diagTypeList);
        param.setDoctorIdList(doctorIdList);
        logger.info("DiagInfoQueryExportRpcImpl-->queryDoctorDiagCount param:{}", param);
        JsfResult<List<AliveDiagInfo>> result = myDiagInfoExport.queryAliveDiagInfoList(param,RxClientUtil.getNhpClientInfo());
        logger.info("DiagInfoQueryExportRpcImpl-->queryDoctorDiagCount result:{}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return new ArrayList<>(0);
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExport.queryDoctorUserRelations", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagDoctorUserRelationInfo> queryDoctorUserRelations(QueryDoctorUserRelationParam queryDoctorUserRelationParam) {
        try {
            logger.info("DiagInfoQueryExportRpcImpl->queryDoctorUserRelations, userPin:{} queryEsListParam:{}", queryDoctorUserRelationParam.getUserPin(),JsonUtil.toJSONString(queryDoctorUserRelationParam));
            JsfResult<List<DiagDoctorUserRelationInfo>> response = myDiagInfoExport.queryDoctorUserRelations(queryDoctorUserRelationParam, RxClientUtil.getNhpClientInfo());
            logger.info("DiagInfoQueryExportRpcImpl->queryDoctorUserRelations, userPin:{} response:{}", queryDoctorUserRelationParam.getUserPin(),JsonUtil.toJSONString(response));
            if (response != null && BusinessErrorCode.SUCCESS.getCode().equals(response.getCode()) || response.getData() != null) {
                return response.getData();
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->queryDoctorUserRelations,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagInfoQueryExport.queryRecentDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CriticalDiagInfo> queryRecentDiagInfoList(QueryRecentDiagInfoParam queryRecentDiagInfoParam) {
        try {
            logger.info("DiagInfoQueryExportRpcImpl->queryRecentDiagInfoList, queryRecentDiagInfoParam:{}", JsonUtil.toJSONString(queryRecentDiagInfoParam));
            if (Objects.isNull(queryRecentDiagInfoParam.getDoctorId())) {
                return null;
            }
            JsfResult<List<CriticalDiagInfo>> response = myDiagInfoExport.queryRecentDiagInfoList(queryRecentDiagInfoParam, RxClientUtil.getNhpClientInfo());
            logger.info("DiagInfoQueryExportRpcImpl->queryRecentDiagInfoList, response:{}", JsonUtil.toJSONString(response));
            if (response != null && BusinessErrorCode.SUCCESS.getCode().equals(response.getCode()) || response.getData() != null) {
                return response.getData();
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->queryRecentDiagInfoList,系统异常.", e);
        }
        return null;
    }

    /**
     * 查询医生问诊单列表
     * @param doctorId
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.trade.impl.DiagInfoQueryExportRpcImpl.getDoctorDiagList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CriticalDiagInfo> getDoctorDiagList(Long doctorId) {
        try {
            QueryRecentDiagInfoParam param = new QueryRecentDiagInfoParam();
            param.setDoctorId(doctorId);
            logger.info("DiagInfoQueryExportRpcImpl->getDoctorDiagList, param:{}",JsonUtil.toJSONString(param));
            JsfResult<List<CriticalDiagInfo>> result = myDiagInfoExport.queryRecentDiagInfoList(param, RxClientUtil.getNhpClientInfo());
            logger.info("DiagInfoQueryExportRpcImpl->getDoctorDiagList, doctorId:{} result:{}", doctorId,JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() != null) {
                return result.getData();
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->getDoctorDiagList,系统异常.", e);
        }
        return null;
    }

    /**
     * 根据用户pin和医生id查询用户未评论的问诊单列表(未评论)
     * @param diagOrderListInnerParam
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.trade.impl.DiagInfoQueryExportRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<QueryDiagListDTO> queryDiagInfoList(DiagOrderListInnerParam diagOrderListInnerParam) {
        try {
            logger.info("DiagInfoQueryExportRpcImpl->queryDiagInfoList,diagOrderListInnerParam:{}", JsonUtil.toJSONString(diagOrderListInnerParam));
            QueryDoctorPatientDiagParam patientDiagParam = new QueryDoctorPatientDiagParam();
            patientDiagParam.setUserPin(diagOrderListInnerParam.getUserPin());
            patientDiagParam.setDoctorId(diagOrderListInnerParam.getDoctorId());
            patientDiagParam.setType(diagOrderListInnerParam.getType());
            logger.info("DiagInfoQueryExportRpcImpl->queryDiagInfoList, patientDiagParam:{}",JsonUtil.toJSONString(patientDiagParam));
            logger.info("DiagInfoQueryExportRpcImpl->queryDiagInfoList, NhpClientInfo:{}",JsonUtil.toJSONString(RxClientUtil.getNhpClientInfoForOrderCenterWithToken()));
            JsfResult<List<Map<String, Object>>> result = doctorPatientExport.queryDiagInfoList(patientDiagParam, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("DiagInfoQueryExportRpcImpl->queryDiagInfoList,result:{}",JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return convertToDiagOrderList(result.getData());
            }
        }catch (Throwable e){
            logger.error("DiagInfoQueryExportRpcImpl-->queryDiagInfoList,系统异常.", e);
        }
        return null;
    }

    /**
     * 获取指定医患问诊单数据列表
     * @param queryDoctorPatientDiagParam
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.DiagInfoQueryExportRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<QueryDiagListDTO> queryDiagInfoList(QueryDoctorPatientDiagParam queryDoctorPatientDiagParam) {
        logger.info("DiagInfoQueryExportRpcImpl#queryDiagInfoList -> queryDoctorPatientDiagParam:{}", JsonUtil.toJSONString(queryDoctorPatientDiagParam));
        try {
            if (Objects.isNull(queryDoctorPatientDiagParam) || Objects.isNull(queryDoctorPatientDiagParam.getDoctorId()) || Objects.isNull(queryDoctorPatientDiagParam.getUserPin())) {
                logger.info("DiagInfoQueryExportRpcImpl#queryDiagInfoList -> 查询入参错误");
            }
            JsfResult<List<Map<String, Object>>> result = doctorPatientExport.queryDiagInfoList(queryDoctorPatientDiagParam, RxClientUtil.getNhpClientInfoForOrderCenterWithToken());
            logger.info("DiagInfoQueryExportRpcImpl#queryDiagInfoList -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return Objects.isNull(result.getData()) ? null : convertToDiagOrderList(result.getData());
            }
        } catch (Throwable e) {
            logger.error("DiagInfoQueryExportRpcImpl#queryDiagInfoList -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DIAG_INFO_QUERY_DATA_CHANGE_NUM_RPC, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer queryDataChangeNum(DiagChangeNumParam diagChangeNumParam) {
        logger.info("DiagInfoQueryExportRpcImpl->queryDataChangeNum->diagChangeNumParam={}", JsonUtil.toJSONString(diagChangeNumParam));
        try {
            Result<Integer> result = diagInfoQueryExport.queryDataChangeNum(RxClientUtil.getNhpClientInfoForOrderCenterWithToken(), diagChangeNumParam);
            logger.info("DiagInfoQueryExportRpcImpl->queryDataChangeNum->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), result.getCode())) {
                return Objects.isNull(result.getData()) ? null : result.getData();
            }
        } catch (Exception e) {
            logger.error("DiagInfoQueryExportRpcImpl->queryDataChangeNum->error=", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, e.getMessage());
        }
        return null;
    }

    private List<QueryDiagListDTO> convertToDiagOrderList(List<Map<String, Object>> list) {
        List<QueryDiagListDTO> diagList =  Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(list)){
            list.forEach(map->{
                if(map.values() != null){
                    QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(JsonUtil.toJSONString(map), QueryDiagListDTO.class);
                    if(StringUtil.isNotBlank(queryDiagListDTO.getPatientBirthday())){
                        String age = DateUtils.birthdayToAge(new Date(Long.valueOf(queryDiagListDTO.getPatientBirthday())), new Date());
                        queryDiagListDTO.setPatientAgeString(age);
                    }
                    diagList.add(queryDiagListDTO);
                }
            });
        }
        logger.info("DiagInfoQueryExportRpcImpl->queryDiagInfoList,diagList:{}",JsonUtil.toJSONString(diagList));
        return diagList;
    }

}