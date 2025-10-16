package com.jd.newnethp.diag.front.center.script.screen;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigValueClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchInfoClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname ScreenAIChatVega
 * @Description 检测工具-AI聊天
 * @Date 2023/9/13 2:25 下午
 * @Created by xuheng
 */
public class ScreenAIChatVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private JimRedisService jimRedisService;
    private static Map<Integer,Integer> searchTabTypeMap = new HashMap();
    static {
        searchTabTypeMap.put(0,1);
        searchTabTypeMap.put(1,2);
        searchTabTypeMap.put(2,3);
        searchTabTypeMap.put(3,4);
    }
    private static Map<Integer,String> searchTabTitleMap = new HashMap();
    static {
        searchTabTitleMap.put(0,"请选择（单选）");
        searchTabTitleMap.put(1,"请选择（多选）");
        searchTabTitleMap.put(2,"请选择或输入");
        searchTabTitleMap.put(3,"请选择或输入");
    }
    private static Map<Long, Integer> sceneCodeMap = new HashMap();

    static {
        sceneCodeMap.put(123L, 158);
        sceneCodeMap.put(124L, 158);
        sceneCodeMap.put(128L, 161);
        //不显示提单卡片 161
        //非定向 158
        //有问诊单id推定向164（携带skuId，定向问诊单取下单skuId，非定向问诊单取接诊医生sku），无问诊单id推非定向158
//        sceneCodeMap.put(139L, 164);// 定向提单卡片；
    }
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenAIChatVega-->inter");
        Map map = new HashMap();
        map.put("chatStatus","ing");
        try {
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenAIChatVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo param1 = (ScreenItemInfo) param;
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")){
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }

            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("screenRecordId",param1.getScreenRecordId());
            paramsMap.put("pin",param1.getPin());
            paramsMap.put("version",1);
            paramsMap.put("sessionId",param1.getSid());
            //根据参数中的pid，确定是不是要查询健康档案
            if(Objects.nonNull(param1.getPid())) {
                try {
                    IntHosPatientInfoDTO patientDetailByPatientId = patientHealthRecordRpc.getPatientDetailByPatientId(param1.getPid(), param1.getPin());
                    if (patientDetailByPatientId != null) {
                        Integer sex = patientDetailByPatientId.getSex();
                        paramsMap.put("age", patientDetailByPatientId.getAge());
                        paramsMap.put("gender", Integer.valueOf(1).equals(sex) ? "男" : Integer.valueOf(2).equals(sex) ? "女" : "未知");
                    }
                } catch (Exception e) {
                    logger.error("ScreenAIChatVega#run getPatientDetailByPatientId is error", e);
                }
            }

            Map<String, Object> chatImageParam = null;
            if (chatMessage == null){
                //用户上传的皮肤图片，在皮肤筛选完成消息时缓存图片，此处取缓存图片
                //无法区分是有没有传给算法过，所以每次都传
                chatImageParam = buildImageParam(param1);
            }
            //按照算法要求，转换消息内容为算法入参格式
            Map<String, Object> chatMessageParam = buildParamByChatMessage(chatMessage);
            List list = new ArrayList<>();
            if (chatImageParam != null){
                list.add(chatImageParam);
            }
            if (chatMessageParam != null){
                list.add(chatMessageParam);
            }
            paramsMap.put("chatMessage", list);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene","skin");
            jsonObject.put("chainName","check.self");
            jsonObject.put("body",paramsMap);

            String jsonString = JsonUtil.toJSONString(jsonObject);
            //调用算法接口，获取返回信息
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            map.put("resultAddChat",MapUtils.EMPTY_MAP);
            if (Objects.nonNull(o)){
                List<Map> jsonObjects = JsonUtil.parseArray(JsonUtil.toJSONString(o), Map.class);
                if (CollectionUtil.isNotEmpty(jsonObjects)){
                    //默认取前端返回中的第一个数据，与算法约定好的
                    Map map1 = jsonObjects.stream().findFirst().orElse(new HashMap());
                    //解析算法结果，根据同前端约定的格式生成消息
                    Map map2 = buildChat(param1,map1);
                    map.put("resultAddChat",map2);
                    //如果没构造任何聊天信息则结束
                    if (MapUtils.isEmpty(map2)){
                        map.put("chatStatus","finish");
                    }
                    //如果已经有诊断结果则标记结束
                    if (Integer.valueOf(4).equals(map1.get("_type"))){
                        map.put("screenResult",JsonUtil.toJSONString(map1.get("template")));
                        map.put("chatStatus","finish");
                    }
                }
            }
        } catch (Exception e) {
            logger.error("ScreenAIChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENAICHATVEGA_ERROR, String.format("ScreenAIChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }


    private Map buildChat(ScreenItemInfo param1, Map map) {
        if (MapUtils.isEmpty(map)){
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        Object replyType = map.get("replyType");
        // 0/1分别表示同步和异步
        if (Integer.valueOf(0).equals(replyType)){
            if (searchTabTypeMap.containsKey(map.get("_type"))){
                Object template = map.get("template");
                JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(template));
                resultAddChat.put("msgType","text");
                resultAddChat.put("type",map.get("type"));
                resultAddChat.put("text",jsonObject.get("ques"));
                resultAddChat.put("_type",map.get("_type"));
                resultAddChat.put("actionType","selectQuestion");
                resultAddChat.put("options",jsonObject.get("options"));
                Integer type = searchTabTypeMap.get(map.get("_type"));
                String title = searchTabTitleMap.get(map.get("_type"));

                List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("options")), String.class);
                MapDataConfigClientDTO dto = new MapDataConfigClientDTO();
                dto.setType(title);
                dto.setTypeName(title);
                dto.setSelectType(type);
                List list = new ArrayList();
                for (String s : stringList) {
                    MapDataConfigValueClientDTO dto1 = new MapDataConfigValueClientDTO();
                    dto1.setCode(s);
                    dto1.setName(s);
                    dto1.setSort(0);
                    list.add(dto1);
                }
                dto.setConfigValue(list);
                dto.setSort(0);

                SearchTab searchTab = new SearchTab().build(dto);
                resultAddChat.put("searchTab",searchTab);
            }else if (Integer.valueOf(4).equals(map.get("_type"))){
                resultAddChat.put("msgType","template2");
                resultAddChat.put("type",map.get("type"));
                resultAddChat.put("nativeId","00010166");
                resultAddChat.put("_type",map.get("_type"));
                //检测结果、提单卡片场景、是否评价
                Map map1 = new HashMap();
                map1.put("screenResult",true);
                Integer integer = sceneCodeMap.get(param1.getScreenItemId());
                integer = integer == null ? 161 : integer;
                map1.put("businessScene",integer);//前端需要获取skuId呼起服务推荐卡片
                Map evaluate = new HashMap();
                evaluate.put("title","检测结果有帮助吗？");
                evaluate.put("desc","AI只提供一般性信息，不能替代医生诊断和建议，如有健康问题请及时咨询医生，以确保您的健康和安全");
                map1.put("evaluate",evaluate);
                resultAddChat.put("templateData",map1);
            }else if (Integer.valueOf(5).equals(map.get("_type"))){
                Object template = map.get("template");
                JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(template));
                resultAddChat.put("msgType","text");
                resultAddChat.put("text",jsonObject.get("ques"));
                resultAddChat.put("type",map.get("type"));
                resultAddChat.put("_type",map.get("_type"));
                resultAddChat.put("tempShowInput",true);

            }
        }
        return resultAddChat;
    }

    private Map<String, Object> buildImageParam(ScreenItemInfo param1) {
        if (param1 == null){
            return null;
        }
        String s = jimRedisService.get("chat_image_" + param1.getScreenRecordId());
        if (StringUtil.isBlank(s)){
            return null;
        }
        Map<String, Object> chatMessageParam = new HashMap<>();
        chatMessageParam.put("orderNumber", System.currentTimeMillis());
        chatMessageParam.put("from", "patient");//patient/doctor/ai
        chatMessageParam.put("to", "ai");//patient/doctor/ai
        chatMessageParam.put("type", "image");// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
        chatMessageParam.put("content", s);// text时为患者输入的文本，image时为患者上传的图片链接，template时非必传
        return chatMessageParam;
    }

    private Map<String, Object> buildParamByChatMessage(CommonChatMessage chatMessage) {
        if (chatMessage == null){
            return null;
        }
        Map<String, Object> chatMessageParam = new HashMap<>();
        chatMessageParam.put("orderNumber", System.currentTimeMillis());
        chatMessageParam.put("from", "patient");//patient/doctor/ai
        chatMessageParam.put("to", "ai");//patient/doctor/ai
        chatMessageParam.put("type", chatMessage.getBody().getType());// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)){
            jsonObject = JsonUtil.parseObject(customJsonData1);
        }
        String inputContent = jsonObject.getString("inputValue");
        String content = chatMessage.getBody().getContent();
        String url = chatMessage.getBody().getUrl();
        chatMessageParam.put("content", StringUtil.isNotBlank(inputContent) ? inputContent : StringUtil.isNotBlank(content) ? content : url);// text时为患者输入的文本，image时为患者上传的图片链接，template时非必传
        if (chatMessage != null){
            Map<String, Object> template = new HashMap<>();
            CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
            Object type = JsonUtil.parseObject(chatMsgByMid.getBody().getChatinfo().getCustomJsonData()).get("_type");

            chatMessageParam.put("_type", type);// 0/1/2/3/4分别表示单选/多选/单选+输入/多选+输入/诊断推荐
            boolean b = searchTabTypeMap.containsKey(type);
            if (b){
                chatMessageParam.put("content",inputContent);
            }
            if (chatMsgByMid != null){
                template.put("ques", chatMsgByMid.getBody().getContent());
                String customJsonData = chatMsgByMid.getBody().getChatinfo().getCustomJsonData();
                if (StringUtil.isNotBlank(customJsonData)){
                    JSONObject jsonObject1 = JsonUtil.parseObject(customJsonData);
                    if (Objects.nonNull(jsonObject1.get("type"))){
                        chatMessageParam.put("type", jsonObject1.get("type"));// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
                    }
                    template.put("options", jsonObject1.get("options"));
                    Object searchTab = jsonObject.get("searchTab");
                    if (Objects.nonNull(searchTab)){
                        SearchTab tab = JsonUtil.parseObject(JsonUtil.toJSONString(searchTab), SearchTab.class);
                        List<MapDataSearchInfoClientParam> list = SearchTab.toMapDataSearchInfoClientParamList(Arrays.asList(tab));
                        if (CollectionUtil.isNotEmpty(list)){
                            MapDataSearchInfoClientParam infoClientParam = list.stream().findFirst().orElse(new MapDataSearchInfoClientParam());
                            List<String> selectValues = infoClientParam.getSelectValues();
                            if (CollectionUtil.isNotEmpty(selectValues)){
                                template.put("_options", selectValues);
                            }
                        }
                    }

                }
                chatMessageParam.put("template", template);
            }
        }
        return chatMessageParam;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }
}
