package com.jd.newnethp.diag.front.center.service.screenTool.param;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class ChatbotStreamRequestParam implements Serializable {

    /**
     * 前后端约定的streamChatId
     */
    private String streamChatId;
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 流程id
     */
    private Long   screenItemId;
    /**
     * 检测id
     */
    private Long   screenRecordId;
    /**
     * 会话Id
     */
    private String sid;
    /**
     * 当前用户的消息id
     */
    private Long   mid;
    /**
     * 这个query 是按照咚咚的用户消息体格式解析
     */
    private ChatbotStreamQueryParam query;

    /**
     * unionId
     */
    private String unionId;
    /**
     * 群组ID
     */
    private String groupId;
    /**
     * 其他业务数据，比如黑白名单
     */
    private Map<String,Object>  businessData =new HashMap<>();
    /**
     * 是否流式
     */
    private Boolean stream = true;

    /**
     * 内部服务转发的策略code
     */
    private String  serviceRouterCode;

    /**
     * 是否创建新的检测id
     */
    private Boolean createNewRecord = false;
    /**
     * 算法的routerCode, 后续可能和企业微信账号绑定，一个账号一个code,他们自己会开放给运营维护
     */
    private String  routerCode;
    /**
     * sourceType= "rn" 代表是rn端发起的请求
     * sourceType= "h5" 代表是h5端发起的请求
     */
    private String sourceType;




}
