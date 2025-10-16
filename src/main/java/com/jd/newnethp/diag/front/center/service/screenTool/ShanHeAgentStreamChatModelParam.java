package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jdh.application.front.dto.memory.ChatMessageDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ShanHeAgentStreamChatModelParam
 * @Author gaoyanguo3
 * @Description
 * @Date 14:32 2025/7/7
 **/
@Data
public class ShanHeAgentStreamChatModelParam implements Serializable {

    /**
     * 会话id，可以为空，如果想保持会话，后续对话必须传递。
     */
    private String conversationId;

    /**
     * 用户的请求input
     */
    private String query;

    /**
     * 应用Id
     */
    private Long appId;

    /**
     * 用户
     */
    private String userPin;

    /**
     * 租户
     */
    private String tenantId = "JD8888";


    /**
     * 业务参数
     */
    private Map<String, Object> businessData = new HashMap<>();
    /**
     * 业务场景
     */
    private String businessScene;

    /**
     * 支持文件类型
     */
    private String fileType = "image";
    /**
     * 文件的链接
     */
    private List<String> fileUrl;
    /**
     * 用户输入的变量
     */
    private Map<String,Object> userInputs = new HashMap<>();
    /**
     * 历史会话信息 标准openAi的协议格式
     */
    private List<ChatMessageDTO> historyMessages;
    /**
     * 当前会话信息 标准openAi的协议格式
     */
    private List<ChatMessageDTO> messages;
    /**
     * 空间Id
     */
    private Long    spaceId;
    /**
     * router编码
     */
    private String  routerCode;
    /**
     * bizCode
     */
    private String  bizCode;
    /**
     * 环境 1:生产 2:预发
     */
    private Integer envType;
    /**
     * app版本Id
     */
    private Long    appVersionId;
    /**
     * 应用token
     */
    private String  appToken;

    private String  apiHttpUrl;

    /**
     * json的位置 json在开头的 start  在后面的就用  end
     */
    private String  jsonPosition;
    /**
     * json标记 一般可用： ```,```json,{
     */
    private String  jsonFlag;
    /**
     * 超时时间 单位ms
     */
    private Integer timeout;
    /**
     * 助手的请求Id
     */
    private String  streamChatId;

}
