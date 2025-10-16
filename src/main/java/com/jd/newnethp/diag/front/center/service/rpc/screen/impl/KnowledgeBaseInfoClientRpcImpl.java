package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.knowledge.base.client.shanheai.KnowledgeBaseInfoClient;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuImageInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuQaDTO;
import com.jdh.knowledge.base.client.shanheai.dto.SkuKnowledgeAndPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class KnowledgeBaseInfoClientRpcImpl implements KnowledgeBaseInfoClientRpc {

    @Autowired
    private KnowledgeBaseInfoClient knowledgeBaseInfoClient;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchFromBaseKnowledge", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Object> searchFromBaseKnowledge(KnowledgeBaseQueryParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchFromBaseKnowledge param={}", JsonUtil.toJSONString(queryParam));
        try {
            JsfResult<Map<String, Object>> jsfResult = knowledgeBaseInfoClient.searchFromBaseKnowledge(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchFromBaseKnowledge result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() ||Objects.isNull(jsfResult.getData())){
                return new HashMap<>();
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchFromBaseKnowledge ex",ex);
            return new HashMap<>();
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchSkuQaKnowledge", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<KnowledgeSkuQaDTO> searchSkuQaKnowledge(KnowledgeBaseQueryParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuQaKnowledge param={}", JsonUtil.toJSONString(queryParam));
        try {
            JsfResult<List<KnowledgeSkuQaDTO>> jsfResult = knowledgeBaseInfoClient.searchSkuQaKnowledge(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuQaKnowledge result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchSkuQaKnowledge ex",ex);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledgeAndOperaPoolInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SkuKnowledgeAndPoolInfoDTO> searchSkuKnowledgeAndOperaPoolInfo(KnowledgeCellSearchParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledgeAndOperaPoolInfo param={}", JsonUtil.toJSONString(queryParam));
        try {
            JsfResult<List<SkuKnowledgeAndPoolInfoDTO>> jsfResult = knowledgeBaseInfoClient.searchSkuKnowledgeAndOperaPoolInfo(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledgeAndOperaPoolInfo result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledgeAndOperaPoolInfo ex",ex);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    @Override
    public List<KnowledgeNourishmentResultClientDTO> searchSkuKnowledges(SearchSkuKnowledgesParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledges param={}", JsonUtil.toJSONString(queryParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledges");
        try {
            JsfResult<List<KnowledgeNourishmentResultClientDTO>> jsfResult = knowledgeBaseInfoClient.searchSkuKnowledges(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledges result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchSkuKnowledges ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public List<String> searchSameGroupSkuIds(KnowledgeBaseQueryParam queryParam){
        log.info("KnowledgeBaseInfoClientRpcImpl.getSameGroupSkuIds param={}", JsonUtil.toJSONString(queryParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.getSameGroupSkuIds");
        try {
            JsfResult<List<String>> jsfResult = knowledgeBaseInfoClient.searchSameGroupSkuIds(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.getSameGroupSkuIds result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.getSameGroupSkuIds ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public Map<String, Object> searchSkuRawKnowledge(KnowledgeBaseQueryParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuRawKnowledge param={}", JsonUtil.toJSONString(queryParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchSkuRawKnowledge");
        try {
            JsfResult<Map<String, Object>> jsfResult = knowledgeBaseInfoClient.searchSkuFromAiApi(queryParam,new NhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuRawKnowledge result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchSkuRawKnowledge ex",ex);
            UmpUtil.getInstance().error(callerInfo);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public List<KnowledgeCellVectorSearchDto> searchKnowledgeInfo(KnowledgeCellSearchParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchKnowledgeInfo param={}", JsonUtil.toJSONString(queryParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchKnowledgeInfo");
        try {
            JsfResult<List<KnowledgeCellVectorSearchDto>> jsfResult = knowledgeBaseInfoClient.searchKnowledgeInfo(queryParam);
            log.info("KnowledgeBaseInfoClientRpcImpl.searchKnowledgeInfo result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchKnowledgeInfo ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.querySkuImageInfoBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<KnowledgeSkuImageInfoDTO> querySkuImageInfoBySkuId(KnowledgeBaseQueryParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.querySkuImageInfoBySkuId param={}", JsonUtil.toJSONString(queryParam));
        try {
            JsfResult<List<KnowledgeSkuImageInfoDTO>> jsfResult = knowledgeBaseInfoClient.querySkuImageInfoBySkuId(queryParam, new NhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.querySkuImageInfoBySkuId result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.querySkuImageInfoBySkuId ex",ex);
            return null;
        }
    }

    @Override
    public Map<String, Object> searchSkuRelevantKnowledge(KnowledgeBaseQueryParam queryParam) {
        log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuRelevantKnowledge param={}", JsonUtil.toJSONString(queryParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.KnowledgeBaseInfoClientRpcImpl.searchSkuRelevantKnowledge");
        try {
            JsfResult<Map<String, Object>> jsfResult = knowledgeBaseInfoClient.searchSkuRelevantKnowledge(queryParam, RxClientUtil.getNhpClientInfo());
            log.info("KnowledgeBaseInfoClientRpcImpl.searchSkuRelevantKnowledge result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() ||Objects.isNull(jsfResult.getData())){
                return new HashMap<>();
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("KnowledgeBaseInfoClientRpcImpl.searchSkuRelevantKnowledge ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
