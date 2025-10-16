package com.jd.newnethp.diag.front.center.service.rpc.aiapp.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.application.front.client.memory.AiChatMemoryServiceClient;
import com.jdh.application.front.dto.memory.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName AiChatMemoryServiceClientRpcImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 18:00 2025/6/20
 **/
@Service
@Slf4j
public class AiChatMemoryServiceClientRpcImpl implements AiChatMemoryServiceClientRpc {


    @Autowired
    private AiChatMemoryServiceClient aiChatMemoryServiceClient;


    @Override
    @JProfiler(jKey = "AiChatMemoryServiceClientRpcImpl.createMemoryId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ChatMemoryIdDTO createMemoryId(CreateMemoryIdParamDTO params) {
        try {
            log.info("AiChatMemoryServiceClientRpcImpl.createMemoryId params={}", JsonUtil.toJSONString(params));
            NhpClientInfo jsfClientInfo = RxClientUtil.getNhpClientInfo("createMemoryId", null);

            JsfResult<ChatMemoryIdDTO>  result = aiChatMemoryServiceClient.createMemoryId(params,jsfClientInfo);
            log.info("AiChatMemoryServiceClientRpcImpl.createMemoryId result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }catch (Throwable ex){
            log.error("AiChatMemoryServiceClientRpcImpl.createMemoryId ex",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "AiChatMemoryServiceClientRpcImpl.addChatMessages", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addChatMessages(AddChatMessageParamDTO params) {
        try {
            log.info("AiChatMemoryServiceClientRpcImpl.addChatMessages params={}", JsonUtil.toJSONString(params));
            NhpClientInfo jsfClientInfo = RxClientUtil.getNhpClientInfo("addChatMessages", null);

            JsfResult<Boolean>  result = aiChatMemoryServiceClient.addChatMessages(params,jsfClientInfo);
            log.info("AiChatMemoryServiceClientRpcImpl.addChatMessages result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }catch (Throwable ex){
            log.error("AiChatMemoryServiceClientRpcImpl.addChatMessages ex",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "AiChatMemoryServiceClientRpcImpl.getChatMessages", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MemoryChatMessageDTO getChatMessages(GetChatMessageParamDTO param) {
        try {
            log.info("AiChatMemoryServiceClientRpcImpl.getChatMessages params={}", JsonUtil.toJSONString(param));
            NhpClientInfo jsfClientInfo = RxClientUtil.getNhpClientInfo("getChatMessages", null);

            JsfResult<MemoryChatMessageDTO>  result = aiChatMemoryServiceClient.getChatMessages(param,jsfClientInfo);
            log.info("AiChatMemoryServiceClientRpcImpl.getChatMessages result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }catch (Throwable ex){
            log.error("AiChatMemoryServiceClientRpcImpl.getChatMessages ex",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "AiChatMemoryServiceClientRpcImpl.clearChatMessages", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean clearChatMessages(ChatMemoryIdDTO param) {
        try {
            log.info("AiChatMemoryServiceClientRpcImpl.clearChatMessages params={}", JsonUtil.toJSONString(param));
            NhpClientInfo jsfClientInfo = RxClientUtil.getNhpClientInfo("clearChatMessages", null);

            JsfResult<Boolean>  result = aiChatMemoryServiceClient.clearChatMessages(param,jsfClientInfo);
            log.info("AiChatMemoryServiceClientRpcImpl.clearChatMessages result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }catch (Throwable ex){
            log.error("AiChatMemoryServiceClientRpcImpl.clearChatMessages ex",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
