package com.jd.newnethp.diag.front.center.service.screenTool.component;

import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jdh.application.front.dto.memory.AddChatMessageParamDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import com.jdh.application.front.dto.memory.MemoryChatMessageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName AiChatMemoryServiceClientComponent
 * @Author gaoyanguo3
 * @Description
 * @Date 20:31 2025/7/15
 **/
@Component
public class AiChatMemoryServiceClientComponent {



    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;

    /**
     * 查询上下文信息
     * @param paramDTO
     * @return
     */
    public List<ChatMessageDTO>  getSessionMemoryChatMessage(GetChatMessageParamDTO paramDTO){
        paramDTO.setTenantId("JD8888");
        if (Objects.isNull(paramDTO.getBusinessScene())){
            paramDTO.setBusinessScene(RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        }
        MemoryChatMessageDTO chatMessages = aiChatMemoryServiceClientRpc.getChatMessages(paramDTO);
        List<ChatMessageDTO> chatMessageDTOS =new ArrayList<>();
        if (Objects.nonNull(chatMessages)){
            chatMessageDTOS = chatMessages.getChatMessages();
        }
        return chatMessageDTOS;
    }

    /**
     * 添加会话
     * @param paramDTO
     * @return
     */
    public Boolean addChatMessages(AddChatMessageParamDTO paramDTO){
        paramDTO.setTenantId("JD8888");
        if (Objects.isNull(paramDTO.getBusinessScene())){
            paramDTO.setBusinessScene(RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        }
        Boolean aBoolean = aiChatMemoryServiceClientRpc.addChatMessages(paramDTO);
        return aBoolean;
    }

}
