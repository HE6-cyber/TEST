package com.jd.newnethp.diag.front.center.script.screen;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.patient.dto.SmartAssistantOutputDTO;
import com.jd.health.patient.dto.SmartAssistantOutputDetailDTO;
import com.jd.health.patient.param.SmartAssistantParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientSmartAssistantExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname ScreenHealthRecordChatVega
 * @Description 检测工具-2d档案消息
 * @Date 2023/9/13 2:25 下午
 * @Created by xuheng
 */
public class ScreenHealthRecordChatVega extends SingletonScript {
    @Autowired
    private PatientSmartAssistantExportServiceRpc patientSmartAssistantExportServiceRpc;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    private static Map<Long, String> sceneCodeMap = new HashMap();
    static {
        sceneCodeMap.put(110L, "020000");
        sceneCodeMap.put(130L, "020000");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenHealthRecordChatVega-->inter");
        Map map = new HashMap();
        try {
            Object param = binding.getVariable("param");
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")){
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            if (Objects.isNull(param)) {
                logger.error("ScreenHealthRecordChatVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo param1 = (ScreenItemInfo) param;


            SmartAssistantParam param2 = new SmartAssistantParam();
            param2.setPin(param1.getPin());
            param2.setPatientId(param1.getPid());
            param2.setSessionId(param1.getSid());
            //多轮会话id
            param2.setChatMultiTurnId(getAIChatMultiTurnId(param1));
            String sceneCode = sceneCodeMap.get(param1.getScreenItemId());
            if (StringUtil.isBlank(sceneCode)) {
                sceneCode= "020000";
            }
            param2.setSceneCode(sceneCode);
            if (chatMessage != null){
                String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
                JSONObject jsonObject = new JSONObject();
                param2.setPreMessageId(chatMessage.getMid().toString());
                if (StringUtil.isNotBlank(customJsonData1)){
                    jsonObject = JsonUtil.parseObject(customJsonData1);
                }
                String inputContent = jsonObject.getString("inputValue");
                String content = chatMessage.getBody().getContent();
                String url = chatMessage.getBody().getUrl();
                param2.setInput(StringUtil.isNotBlank(inputContent) ? inputContent : StringUtil.isNotBlank(content) ? content : url);
            }
            Map infoMap = new HashMap();
            String streamChatId = UuidUtils.getUUID();
            infoMap.put("screenRecordId",param1.getScreenRecordId());
            infoMap.put("streamChatId", streamChatId);
            infoMap.put("screenChatSort", param1.getChatIndexByChatBackSource("ScreenHealthRecordChatVega"));
            param2.setInfo(infoMap);//ScreenToolPatientRecordChatMsgListener 监听档案会话事件，更新档案流式消息至streamChatId
            List<SmartAssistantOutputDTO> smartAssistantOutputDTOS = patientSmartAssistantExportServiceRpc.intelligentOutput(param2);
            if (CollectionUtil.isNotEmpty(smartAssistantOutputDTOS)){
                List list = new ArrayList();
                for (SmartAssistantOutputDTO smartAssistantOutputDTO : smartAssistantOutputDTOS) {
                    Map map1 = buildChat(smartAssistantOutputDTO,streamChatId,param1);
                    list.add(map1);
                }
                map.put("resultAddChatList",list);
            }
            map.put("chatStatus","ing");
        } catch (Exception e) {
            logger.error("ScreenHealthRecordChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENHEALTHRECORDCHATVEGA_ERROR, String.format("ScreenHealthRecordChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private Map buildChat(SmartAssistantOutputDTO dto, String streamChatId, ScreenItemInfo param1) {
        if (Objects.isNull(dto)){
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        if (Integer.valueOf(1).equals(dto.getMessageType()) && !Integer.valueOf(3).equals(dto.getContentType())){
            resultAddChat.put("msgType","template2");
//            resultAddChat.put("type",map.get("type"));
            resultAddChat.put("nativeId",dto.getNativeId());
//            resultAddChat.put("_type",map.get("_type"));
            resultAddChat.put("templateData",buildTemplateData(dto));

        } else if (Integer.valueOf(2).equals(dto.getMessageType()) && Integer.valueOf(3).equals(dto.getContentType())){
            resultAddChat.put("msgType","text");
            String content = dto.getContent();
            resultAddChat.put("text",StringUtil.isBlank(content) ? "请稍后..." : content);
            resultAddChat.put("streamChatId",streamChatId);
            resultAddChat.put("screenRecordId",param1.getScreenRecordId());
            resultAddChat.put("isEvaluation",true);
        } else if (Integer.valueOf(1).equals(dto.getMessageType()) && Integer.valueOf(3).equals(dto.getContentType())){
            resultAddChat.put("msgType","text");
            String content = dto.getContent();
            resultAddChat.put("text",StringUtil.isBlank(content) ? "请稍后..." : content);
            resultAddChat.put("isEvaluation",true);
        }else {
            //兜底
            resultAddChat.put("msgType","text");
            resultAddChat.put("text","学习中，请重新提问。");
            resultAddChat.put("isEvaluation",true);
        }
        return resultAddChat;
    }

    private Object buildTemplateData(SmartAssistantOutputDTO dto) {
        String nativeId = dto.getNativeId();
        switch (nativeId){
            case "00010161":return build10161(dto);
            case "00010162":return build10162(dto);
            case "00010170":
            case "00010171":return build10163(dto);
            case "00010163":
                Map map = build10163(dto);
                map.put("bgImg","https://img14.360buyimg.com/imagetools/jfs/t1/233180/9/778/51029/653a0cb2Fa1109d3a/be2d05db6e718b69.png");
                return map;
            case "00010164":return build10164(dto);
        }
        return null;
    }

    /**
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       leftIcon: 'https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png', // 图片路径
     *       title: '异常提醒',
     *     },
     *     content: {
     *       // 黑色文本带色高亮
     *       lightTextArray: [
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案' }, // light特殊高亮文本，值为高亮颜色
     *         { text: 'sdfasdfsd' },
     *       ],
     *       healthList: [
     *         {
     *           text: '舒张压舒张压',
     *           icon: 'url地址',
     *           iconText: '高',
     *           iconClass: 'healthListIconClass',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *         {
     *           text: '舒张压舒张压',
     *           icon: 'url地址',
     *           iconText: '高',
     *           iconClass: 'healthListIconClass',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *       ],
     *     },
     *     action: {
     *       itemClick: (item: any) => {
     *         console.log(1111, item)
     *       }
     *     }
     *   }
     * @param smartAssistantOutputDTO
     * @return
     */
    private Object build10164(SmartAssistantOutputDTO smartAssistantOutputDTO) {
        Map templateData = new HashMap();


        Map lightText = new HashMap();
        lightText.put("text",smartAssistantOutputDTO.getDesc());
        List<Map> lightTextArray = Arrays.asList(lightText);
        List healthList = new ArrayList();
        for (SmartAssistantOutputDetailDTO dto : smartAssistantOutputDTO.getDetail()) {
            Map map = new HashMap();
            map.put("text",dto.getName());
            map.put("iconText",dto.getTag());
            map.put("rightIcon","https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png");
            String clickType = "event";
            if (Integer.valueOf(2).equals(smartAssistantOutputDTO.getContentType())){
                clickType = "link";
            }
            map.put("clickType",clickType);
            map.put("linkUrl",dto.getJumpUrl());
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("lightTextArray",lightTextArray);
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",smartAssistantOutputDTO.getTitle());
        header.put("leftIcon","https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png");



        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("bgImg","https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png");
        templateData.put("theme","green");
        return templateData;
    }

    /**
     *[
     *         {
     *             "messageType": 1,
     *             "class": "com.jd.health.patient.dto.SmartAssistantOutputDTO",
     *             "contentType": 3,
     *             "content": "健康值是京东健康基于牛津健康联盟4-4-60模型，基于您当前的健康档案数据实时评估此数据下的健康状况、疾病风险及健康行为的综合性评估方案。分值越高，代表健康状况越好。\n健康值仅表示您当前档案数据的评估，分值仅供个人健康参考，不代表您的真实健康状况，不具备医学诊疗意义，如您有任何不适请及时就医。"
     *         },
     *         {
     *             "messageType": 1,
     *             "detail": [
     *                 {
     *                     "buttonType": 2,
     *                     "name": "健康值总分538分",
     *                     "tag": "待提升",
     *                     "class": "com.jd.health.patient.dto.SmartAssistantOutputDetailDTO",
     *                     "jumpUrl": "https://laputa-yf.jd.com/healthValue/home/index?patientId=1190361973629&tenantUnid=8888_3_hy-healthValue_2_66aquq"
     *                 }
     *             ],
     *             "nativeId": "00010163",
     *             "title": "健康值",
     *             "class": "com.jd.health.patient.dto.SmartAssistantOutputDTO",
     *             "contentType": 2,
     *             "desc": "Hi，以下是您的分数明细，有疑问可以向我提问噢～"
     *         }
     *     ]
     *
     *
     *
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       leftIcon: 'https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png', // 图片路径
     *       title: '异常提醒',
     *     },
     *     content: {
     *       // 黑色文本带色高亮
     *       lightTextArray: [
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案' }, // light特殊高亮文本，值为高亮颜色
     *         { text: 'sdfasdfsd' },
     *       ],
     *       healthList: [
     *         {
     *           text: '舒张压舒张压舒',
     *           icon: 'url地址',
     *           iconText: '中',
     *           iconClass: 'healthListIconClass',
     *           rightButtonText: '去查看',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         }
     *       ],
     *     }
     *   }
     * @param smartAssistantOutputDTO
     * @return
     */
    private Map build10163(SmartAssistantOutputDTO smartAssistantOutputDTO) {
        Map templateData = new HashMap();


        Map lightText = new HashMap();
        lightText.put("text",smartAssistantOutputDTO.getDesc());
        List<Map> lightTextArray = Arrays.asList(lightText);
        List healthList = new ArrayList();
        for (SmartAssistantOutputDetailDTO dto : smartAssistantOutputDTO.getDetail()) {
            Map map = new HashMap();
            map.put("text",dto.getName());
            map.put("iconText",dto.getTag());
            map.put("rightButtonText",dto.getButtonName());
            if (StringUtil.isBlank(dto.getButtonName())){
                map.put("rightIcon","https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png");
            }
            String clickType = "event";
            if (Integer.valueOf(2).equals(smartAssistantOutputDTO.getContentType())){
                clickType = "link";
            }
            map.put("clickType",clickType);
            map.put("linkUrl",dto.getJumpUrl());
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("lightTextArray",lightTextArray);
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",smartAssistantOutputDTO.getTitle());
        header.put("leftIcon","https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png");



        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("bgImg","https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png");
        templateData.put("theme","green");
        return templateData;
    }

    /**
     * [
     *     {
     *         "contentType":2,
     *         "desc":"Hi，小助手暂时查不到您的指标信息，上传体检报告后小助手讲为您提供更全面的健康解读哦",
     *         "detail":[
     *             {
     *                 "buttonName":"立即上传",
     *                 "buttonType":1,
     *                 "jumpUrl":"https://laputa-yf.jd.com/inspectAfter/inspect/updataMedicalReport?patientId=111111&tenantUnid=8888_3_hy-patient_2_MeeiYm&reportSource=15"
     *             }
     *         ],
     *         "messageType":1,
     *         "nativeId":"00010162",
     *         "title":"上传体检报告"
     *     }
     * ]
     *
     *
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       leftIcon: 'https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png', // 图片路径
     *       title: '任务提醒',
     *     },
     *     content: {
     *       // 黑色文本带色高亮
     *       lightTextArray: [
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案' }, // light特殊高亮文本，值为高亮颜色
     *         { text: 'sdfasdfsd' },
     *       ],
     *       // 内容按钮区
     *       buttonList: [
     *         { text: '立即上传', linkUrl: 'https://m.healthjd.com', type: 'link' },
     *       ],
     *     }
     *   }
     * @param smartAssistantOutputDTO
     * @return
     */
    private static Object build10162(SmartAssistantOutputDTO smartAssistantOutputDTO) {
        Map templateData = new HashMap();
        String title = smartAssistantOutputDTO.getTitle();
        List buttonList = new ArrayList();
        for (SmartAssistantOutputDetailDTO dto : smartAssistantOutputDTO.getDetail()) {
            if (Integer.valueOf(2).equals(smartAssistantOutputDTO.getContentType())){
                String jumpUrl = dto.getJumpUrl();
                String buttonName = dto.getButtonName();
                Map button = new HashMap();
                button.put("text",buttonName);
                button.put("linkUrl",jumpUrl);
                button.put("clickType","link");
                buttonList.add(button);
            }
        }
        Map lightText = new HashMap();
        lightText.put("text",smartAssistantOutputDTO.getDesc());
        List<Map> lightTextArray = Arrays.asList(lightText);
        Map content = new HashMap();
        content.put("lightTextArray",lightTextArray);
        content.put("buttonList",buttonList);
        Map header = new HashMap();
        header.put("title",title);
        header.put("leftIcon","https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png");


        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("bgImg","https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png");
        templateData.put("theme","green");
        return templateData;
    }

    /**
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       title: '猜你想问以下问题',
     *     },
     *     content: {
     *       healthList: [
     *         {
     *           text: '什么是健康值',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *         {
     *           text: '什么是健康值',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *       ],
     *     }
     *   }
     * @param smartAssistantOutputDTO
     * @return
     */
    private static Object build10161(SmartAssistantOutputDTO smartAssistantOutputDTO) {
        Map templateData = new HashMap();
        String title = smartAssistantOutputDTO.getTitle();
        List healthList = new ArrayList();
        for (SmartAssistantOutputDetailDTO dto : smartAssistantOutputDTO.getDetail()) {
            Map map = new HashMap();
            String clickType = "event";
            String rightIcon = "";
            Integer buttonType = dto.getButtonType();
            if (Integer.valueOf(2).equals(smartAssistantOutputDTO.getContentType())){
                clickType = "link";
            }
            if (Integer.valueOf(2).equals(buttonType)){
                rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            }
            String linkUrl = dto.getJumpUrl();
            map.put("text",dto.getName());
            map.put("rightIcon",rightIcon);
            map.put("clickType",clickType);
            map.put("linkUrl",linkUrl);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",title);


        templateData.put("bgImg","https://img11.360buyimg.com/imagetools/jfs/t1/224081/5/1285/9037/653a0badFb010b775/1f976d3a1fa12f8e.png");
        templateData.put("header",header);
        templateData.put("theme","green");
        templateData.put("content",content);
        return templateData;
    }

    public static void main(String[] args) {
        String s = "{\n" +
                "            \"contentType\":1,\n" +
                "            \"desc\":\"Hi，徐恒，我是您的天南星智能小助手，猜您想问以下问题：\",\n" +
                "            \"detail\":[\n" +
                "                {\n" +
                "                    \"name\":\"什么是我的健康值？\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"name\":\"如何提高我的档案完整度？\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"name\":\"我有哪些健康异常？\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"name\":\"我有哪些疾病风险？\"\n" +
                "                }\n" +
                "            ],\n" +
                "            \"messageType\":1,\n" +
                "            \"nativeId\":\"00010161\",\n" +
                "            \"title\":\"猜您想问以下问题:\"\n" +
                "        }";
        SmartAssistantOutputDTO smartAssistantOutputDTO = JsonUtil.parseObject(s, SmartAssistantOutputDTO.class);
        Object o = build10161(smartAssistantOutputDTO);
        System.out.println(JsonUtil.toJSONString(o));
    }

    private String getAIChatMultiTurnId(ScreenItemInfo param1) {
        String aiChatMultiTurnId = null;
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(param1.getScreenRecordId());
        param.setUserPin(param1.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord != null){
            String extInfo = screenRecord.getExtInfo();
            if (StringUtil.isNotBlank(extInfo)){
                JSONObject jsonObject = JsonUtil.parseObject(extInfo);
                if (Objects.nonNull(jsonObject) && jsonObject.containsKey("AIChatMultiTurnId")){
                    aiChatMultiTurnId = jsonObject.getString("AIChatMultiTurnId");
                }
            }
        }
        if (StringUtil.isBlank(aiChatMultiTurnId)){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene","nlpBigModelChatbot");
            jsonObject.put("chainName","startNewMultiTurnChat");

            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("sceneCode","020000");//https://joyspace.jd.com/pages/cMPoiBrZuJv5NPJn28Li?block=iFQNvZ
            paramsMap.put("userPin",param1.getPin());
            paramsMap.put("sessionId",param1.getSid());
            Map map = new HashMap();
            map.put("screenRecordId",param1.getScreenRecordId());
            /**
             * ScreenToolAIChatMsgListener 监听ai轮次会话过期mq,解析处理ai轮次id、检测记录id关系
             * dict, 新开启对话的附加信息，这里的附加信息在推动对话状态的MQ时候会带上
             */
            paramsMap.put("newChatInfo",map);
            jsonObject.put("body",paramsMap);
            String jsonString = JsonUtil.toJSONString(jsonObject);
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            if (Objects.nonNull(o)){
                JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                if (Objects.nonNull(jsonObject1) && jsonObject1.containsKey("newChatMultiTurnId")){
                    aiChatMultiTurnId = jsonObject1.getString("newChatMultiTurnId");
                    //更新最新的ai多轮会话id至检测记录
                    if (screenRecord != null){
                        ScreenRecordParam aiChatMultiTurnIdParam = new ScreenRecordParam();
                        aiChatMultiTurnIdParam.setScreenRecordId(param1.getScreenRecordId());
                        aiChatMultiTurnIdParam.setScreenItemId(param1.getScreenItemId());
                        aiChatMultiTurnIdParam.setUserPin(param1.getPin());

                        String extInfo = screenRecord.getExtInfo();
                        if (StringUtil.isNotBlank(extInfo)){
                                JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
                                jsonObject2.put("AIChatMultiTurnId",aiChatMultiTurnId);
                                aiChatMultiTurnIdParam.setExtInfo(JsonUtil.toJSONString(jsonObject2));
                                screenToolExportRpc.saveScreenRecord(aiChatMultiTurnIdParam);
                        }
                    }
                }
            }
        }
        return aiChatMultiTurnId;
    }
}
