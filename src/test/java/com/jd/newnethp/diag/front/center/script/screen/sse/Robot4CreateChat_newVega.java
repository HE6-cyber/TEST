package com.jd.newnethp.diag.front.center.script.screen.sse;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.application.front.dto.memory.ChatMemoryIdDTO;
import com.jdh.application.front.dto.memory.CreateMemoryIdParamDTO;
import groovy.lang.Binding;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 算法创建会话脚本
 * @date 2024/4/21 17:51
 */
public class Robot4CreateChat_newVega extends SingletonScript {

    private final String CREATE_CHAT_URL = "/chat/create";

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;

    @Autowired
    private static final String newTopicSysMsg = "{\"text\": \"换个话题聊聊吧\",\"msgType\": \"text\",\"render\": \"sys\",\"divider\": true,\"newTopic\": true,\"robotSceneFlag\":\"%s\"}";


    @Override
    public Object run(Binding binding) {
        logger.info("Robot4CreateChatVega -> run | binding:{}", JSON.toJSONString(binding));
        Map map = new HashMap();
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_ROBOT_CREATE_CHAT_CODE);
        try {
            Object pinObj = binding.getVariable("userPin");
            if (Objects.isNull(pinObj)) {
                logger.error("Robot4CreateChatVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object sidObj = binding.getVariable("sid");
            if (Objects.isNull(sidObj)) {
                logger.error("Robot4CreateChatVega sid is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("Robot4CreateChatVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String  chatCodeSessionId = null;
            if (binding.hasVariable("chatCodeSessionId")){
                chatCodeSessionId = (String) binding.getVariable("chatCodeSessionId");
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String pin = (String) pinObj;
            String sid = (String) sidObj;
            logger.info("Robot4CreateChatVega -> run | screenItemInfo:{}", JSON.toJSONString(screenItemInfo));

            //创建chatCode时间，单位分钟
            Integer chatCodeDuration = 0;
            String chatCodeDurationConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG,"screenTool_chatCode_duration_config","");
            if (StringUtil.isNotBlank(chatCodeDurationConfig)){
                Map<String,Object> chatCodeDurationConfigMap = JsonUtil.parseObject(chatCodeDurationConfig,Map.class);
                chatCodeDuration = (Integer) chatCodeDurationConfigMap.getOrDefault("chatCodeDuration","43200");
            }
            String chatBotPin = screenItemInfo.getChatBotPin();
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                if (MapUtil.isNotEmpty(sceneMap)){
                    sceneCode = sceneMap.get(chatBotPin);
                }
                if (StringUtil.isBlank(sceneCode)){
                    Map<String, Object> parameterMap = screenItemInfo.getParameterMap();
                    if (!CollectionUtil.isEmpty(parameterMap)){
                        sceneCode = (String) parameterMap.getOrDefault("sceneCode",null);
                    }
                }
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Boolean isNewTopic = (Boolean) binding.getVariable("isNewTopic");
            //如果是创建新话题触发的脚本，并且这个record中，用户已经发送过消息，才可以发送新话题卡片消息
            if (isNewTopic) {
                JSONObject msgObj = JsonUtil.parseObject(String.format(newTopicSysMsg, screenItemInfo.getRobotSceneFlag()));
                msgObj.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(msgObj);
                Long mid = messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
                if (mid == null) {
                    logger.error("Robot4CreateChatVega#run send newtopic sys msg error");
                }
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            if (Objects.equals(screenItemInfo.getScreenItemId(), 173L)) {
                jsonObject.put("app_key", "369eb8ca-018a-4306-b5f1-f0919c016a5e");
            }
            jsonObject.put("pin", pin);
            jsonObject.put("scene_code", sceneCode);
            jsonObject.put("chat_ttl", chatCodeDuration * 60 );
            long  currentTime = System.currentTimeMillis();
            Long screenRecordId = screenItemInfo.getScreenRecordId();
            if (Objects.isNull(screenRecordId)){
                screenRecordId =0L;
            }
            String  sessionId =screenRecordId + "_" + sid + "_" + currentTime;
            if (StringUtil.isNotBlank(chatCodeSessionId)){
                 sessionId = chatCodeSessionId;
            }
            jsonObject.put("session_id", sessionId);
            final String res = sendPostReq(propertyUtil.getJdh_model_gateway_url() + CREATE_CHAT_URL, jsonObject.toJSONString());
            final String chatCode = extractChatCode(res);
            jimRedisService.del("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
            // 创建自己的sessionId
            CreateMemoryIdParamDTO params =new CreateMemoryIdParamDTO();
            params.setTenantId("JD8888");
            params.setBusinessScene("ai_assistant_agent");
            params.setPin(screenItemInfo.getPin());
            if(supportNewFlow(screenItemInfo.getScreenItemId())) {
                ChatMemoryIdDTO chatMemoryIdDTO = aiChatMemoryServiceClientRpc.createMemoryId(params);
                if (Objects.nonNull(chatMemoryIdDTO)) {
                    map.put("aiMemoryId", chatMemoryIdDTO.getMemoryId());
                }
            }
            map.put("chatCode", chatCode);
            map.put("chatCodeTime",currentTime);
            map.put("chatCodeSessionId",sessionId);
            map.put("chatCodeDuration",chatCodeDuration);
        } catch (Exception e) {
            logger.error("Robot4CreateChatVega#run error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return map;
    }


    private  boolean  supportNewFlow(Long screenItemId){
        DuccUtil  duccUtil = SpringContextHolder.getBean(DuccUtil.class);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_item_new_flow_gray_config");
        if (StringUtil.isBlank(config)){
            logger.info("Robot4CreateChatVega.supportNewFlow config为空");
            return false;
        }
        Map<String, Map<String,String>> configMap = JsonUtil.parseObject(config, Map.class);
        String screenItemIdStr = String.valueOf(screenItemId);
        Map<String, String> shuntMap = configMap.get(screenItemIdStr);
        if (MapUtil.isEmpty(shuntMap)){
            logger.info("Robot4CreateChatVega.supportNewFlow itemId={}暂不支持新流程编排",screenItemIdStr);
            return false;
        }
        String open = shuntMap.getOrDefault("open", "false");
        if (Objects.equals(open, "false")){
            return false;
        }
        return true;
    }

    private String sendPostReq(String url, String jsonStr) {
        logger.info("Robot4CreateChatVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_ROBOT_CREATE_CHAT_CODE_RPC);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("Robot4GuessWantVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("Robot4GuessWantVega -> sendPostReq | error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("Robot4CreateChatVega -> sendPostReq | result:{}", result);
        return result;
    }

    private String extractChatCode(String jsonResponse) {

        final JSONObject parseObject = JSON.parseObject(jsonResponse);

        int code = parseObject.getInteger("code");

        if (code == 0) {
            JSONObject data = parseObject.getJSONObject("data");
            return data.getString("chat_code");
        } else {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
