package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;

import java.util.Objects;

public class RobotMsgParseUtil {

    /**
     * 获取消息中携带的业务参数
     *
     * @return
     */
    public static JSONObject parseNodeDataObj(CommonChatMessage chatMessage,String nodeName) {
        if (Objects.isNull(chatMessage)) {
            return null;
        }

        if (StringUtil.isBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
            return null;
        }
        JSONObject customJsonData = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
        //获取业务标识
        if (customJsonData.containsKey(nodeName)) {
            String msgBizData = customJsonData.getString(nodeName);
            if (StringUtil.isNotEmpty(msgBizData)) {
                return JsonUtil.parseObject(msgBizData);
            }
        }
        return null;
    }
    public static JSONObject parseBizDataObj(CommonChatMessage chatMessage) {
        return parseNodeDataObj(chatMessage,"customBiz");
    }

    public static JSONObject parseBizResultObj(CommonChatMessage chatMessage) {
        return parseNodeDataObj(chatMessage,"bizResult");
    }

    /**
     * 从sse的query中提取customJsonData
     * @param param
     * @return
     */
    public static JSONObject parseQueryCustomBizObj(ChatbotStreamRequestParam param){
        if (Objects.isNull(param)){
            return null;
        }
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)){
            return null;
        }
        String customJsonDataStr = query.getCustomJsonData();
        if (StringUtil.isBlank(customJsonDataStr)){
            return null;
        }
        JSONObject customJsonData = JsonUtil.parseObject(customJsonDataStr);
        if (customJsonData.containsKey("customBiz")) {
            String msgBizData = customJsonData.getString("customBiz");
            if (StringUtil.isNotEmpty(msgBizData)) {
                return JsonUtil.parseObject(msgBizData);
            }
        }
        return null;
    }

    public static ChatbotBizCodeEnum  getBizCode(JSONObject customJsonData){
        if (Objects.isNull(customJsonData)){
            return null;
        }
        String bizCode = customJsonData.getString("bizCode");
        ChatbotBizCodeEnum bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
        return bizCodeEnum;
    }


    public static JSONObject parseQueryBizDataObj(ChatbotStreamRequestParam param){
        if (Objects.isNull(param)){
            return null;
        }
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)){
            return null;
        }
        String customJsonDataStr = query.getCustomJsonData();
        if (StringUtil.isBlank(customJsonDataStr)){
            return null;
        }
        JSONObject customJsonData = JsonUtil.parseObject(customJsonDataStr);
        if (customJsonData.containsKey("bizData")) {
            String msgBizData = customJsonData.getString("bizData");
            if (StringUtil.isNotEmpty(msgBizData)) {
                return JsonUtil.parseObject(msgBizData);
            }
        }
        return null;
    }
}
