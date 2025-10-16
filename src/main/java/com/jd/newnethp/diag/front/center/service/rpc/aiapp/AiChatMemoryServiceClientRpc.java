package com.jd.newnethp.diag.front.center.service.rpc.aiapp;

import com.jdh.application.front.dto.memory.*;

/**
 * ai 记忆rpc
 */
public interface AiChatMemoryServiceClientRpc {
    /**
     * 创建会话ID
     * @param params
     * @return
     */
    ChatMemoryIdDTO createMemoryId(CreateMemoryIdParamDTO params);

    /**
     * 添加会话
     * @param params
     * @return
     */
    Boolean addChatMessages(AddChatMessageParamDTO params);

    /**
     * 查询上下文消息
     * @param param
     * @return
     */
    MemoryChatMessageDTO getChatMessages(GetChatMessageParamDTO param);

    /**
     * 清空会话
     * @param param
     * @return
     */
    Boolean  clearChatMessages(ChatMemoryIdDTO param);
}
