package com.jd.newnethp.diag.front.center.service.screenTool;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * @Classname ChatStreamParam
 * @Description 流式消息参数
 * @Date 2023/10/20 6:46 下午
 * @Created by xuheng
 */
public class ChatStreamParam {
    /**
     * ai场景
     */
    private String sceneCode;
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 机器人pin
     */
    private String chatBotPin;
    /**
     * 会话ID
     */
    private String sessionId;
    /**
     * 消息mid
     */
    private String preMessageId;
    /**
     * 多轮对话ID
     */
    private String chatMultiTurnId;
    /**
     * 输入内容
     */
    private String input;
    /**
     * 商品id
     */
    private List<String> skuIdList;
    /**
     * 扩展信息
     */
    private Map<String, Object> info;
    /**
     * 时间戳
     */
    private Long businessTime;

    /**
     * 算法内容
     */
    private String content;
    /**
     * 是否结束
     */
    private Integer isEnd;

    /**
     * 业务场景
     */
    private String businessScene;
    /**
     * 业务id
     */
    private String businessId;
    /**
     * 流式消息id
     */
    private String chatId;

    private Boolean isError;

    /**
     * 是否是自定义回复文案
     */
    private Integer isCustomText;

    /**
     * 算法返回的意图字段
     */
    private String intent;

    public String getSceneCode() {
        return sceneCode;
    }

    public void setSceneCode(String sceneCode) {
        this.sceneCode = sceneCode;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getChatBotPin() {
        return chatBotPin;
    }

    public void setChatBotPin(String chatBotPin) {
        this.chatBotPin = chatBotPin;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getPreMessageId() {
        return preMessageId;
    }

    public void setPreMessageId(String preMessageId) {
        this.preMessageId = preMessageId;
    }

    public String getChatMultiTurnId() {
        return chatMultiTurnId;
    }

    public void setChatMultiTurnId(String chatMultiTurnId) {
        this.chatMultiTurnId = chatMultiTurnId;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public Map<String, Object> getInfo() {
        return info;
    }

    public void setInfo(Map<String, Object> info) {
        this.info = info;
    }

    public Long getBusinessTime() {
        return businessTime;
    }

    public void setBusinessTime(Long businessTime) {
        this.businessTime = businessTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void checkMustParam() {

        if (StringUtils.isAnyBlank(sceneCode, sessionId, preMessageId, input, userPin, businessScene, businessId, chatId)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    public Integer getIsEnd() {
        return isEnd;
    }

    public void setIsEnd(Integer isEnd) {
        this.isEnd = isEnd;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getBusinessScene() {
        return businessScene;
    }

    public void setBusinessScene(String businessScene) {
        this.businessScene = businessScene;
    }

    public List<String> getSkuIdList() {
        return skuIdList;
    }

    public void setSkuIdList(List<String> skuIdList) {
        this.skuIdList = skuIdList;
    }

    public Boolean getIsError() {
        return isError;
    }

    public void setIsError(Boolean error) {
        isError = error;
    }

    public Integer getIsCustomText() {
        return isCustomText;
    }

    public void setIsCustomText(Integer isCustomText) {
        this.isCustomText = isCustomText;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }
}
