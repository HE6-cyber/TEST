package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.ai.export.service.gw.cbt.CBTChatGwExport;
import com.jd.nethp.ai.export.service.gw.cbt.dto.CBTChatInfoDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.MapDataConfigClientDTO;
import com.jd.newnethp.diag.front.center.common.domain.MapDataConfigValueClientDTO;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * @Classname ScreenCBTCourseVega
 * @Description CBT数字疗法
 * @Data
 * @Created
 */
public class ScreenCBTCourseVega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Value('${ducc-env}')
    private String env;

    @Autowired
    private CBTChatGwExport chatGwExport;

    private static Map<String,String> searchTabTitleMap = new HashMap();
    static {
        searchTabTitleMap.put("SEL-SINGLE-TEXT","单选");
        searchTabTitleMap.put("SEL-MULTI-TEXT","多选");
        searchTabTitleMap.put("SEL-SINGLE-PIC","单选");
        searchTabTitleMap.put("SEL-MULTI-PIC","多选");
        searchTabTitleMap.put("FILL-TEXT","填空");
        searchTabTitleMap.put("SP-SLIDER","请选择您的情绪");
    }

    /**
     * 用户
     */
    private static Map<String,String> searchTabTitleExtMap = new HashMap();
    static {
        searchTabTitleExtMap.put("SEL-SINGLE-TEXT","(请选择一个答案)");
        searchTabTitleExtMap.put("SEL-MULTI-TEXT","(可选择多个答案)");
        searchTabTitleExtMap.put("SEL-SINGLE-PIC","(请选择一个答案)");
        searchTabTitleExtMap.put("SEL-MULTI-PIC","(可选择多个答案)");
        searchTabTitleExtMap.put("FILL-TEXT","(请填写您的答案)");
        searchTabTitleExtMap.put("SP-SLIDER","");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenCBTCourseVega-->inter={}",JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenCBTCourseVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String streamChatFinish = "";
            if (binding.hasVariable("streamChatFinish")) {
                streamChatFinish = binding.getVariable("streamChatFinish").toString();
            }
            String streamChatShowEnd = "";
            if (binding.hasVariable("streamChatShowEnd")) {
                streamChatShowEnd = binding.getVariable("streamChatShowEnd").toString();
            }
            logger.info("ScreenCBTCourseVega.run,streamChatFinish={},streamChatShowEnd={}",streamChatFinish,streamChatShowEnd);
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String sceneCode = null;
            logger.info("ScreenCBTCourseVega 1111" + duccUtil);
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)){
                sceneCode =(String) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            }
            if (StringUtil.isBlank(sceneCode)) {
                return map;
            }
            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }

            if (chatMessage != null) {//正常用户回复
                streamChat(screenItemInfo, chatMessage, map,sceneCode);
            } else if (chatMessage == null && Long.valueOf(143).equals(screenItemInfo.getScreenItemId())) {
                logger.info("进入到首次聊天。。。");//目前是第一次聊天
                sendCBTQuestion(screenItemInfo, map, sceneCode);
                logger.info("进入到兜底聊天处理后。。。{}", map);//目前是第一次聊天
                return map;
            } else {//其他分支
                //首次推送 第一道题
                logger.error("ScreenCBTCourseVega--> 进入到未知兜底分支。。。{}");
            }

        } catch (Exception e) {
            logger.error("ScreenCBTCourseVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENCBTCOURSEVEGA_ERROR, String.format("ScreenCBTCourseVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private void sendCBTQuestion(ScreenItemInfo screenItemInfo, Map map, String sceneCode) {
        //返回的map就是 customJsonData的数据
        //content控制 输出内容  customJsonData的数据控制卡片的展示
        Map extInfo = screenItemInfo.getExtInfo();
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy4");
        Object durationObj = objectMap.get("duration");
        ScreenRecordDTO screenItemDTO = getScreenItemDTO(screenItemInfo);
        JSONObject extInfoObj = JSON.parseObject(screenItemDTO.getExtInfo());
        Map req = new HashMap();//req数据获取 前端是否能够上送过来
        req.put("userPin", screenItemInfo.getPin());
        req.put("userPid", screenItemInfo.getPid());
        req.put("classId", extInfo.get("classId"));
        req.put("chapterId", extInfo.get("chapterId"));
        req.put("chapterSessionId", screenItemInfo.getSid());//screenItemInfo.getSid()
        req.put("sidCreateTime",extInfoObj.getString("sidCreateTime"));//SID创建时间
        req.put("duration", durationObj);//SID创建时间

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("role", "user");
        jsonObject.put("content", "");
        req.put("messages", Arrays.asList(jsonObject));

        JsfResult<CBTChatInfoDTO> chatResult = chatGwExport.chat(req);
        if(!chatResult.isSuccess()){
            logger.error("获取CBT下一问题失败");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "获取CBTMODEL返回异常");
        }
        logger.info("sendCBTQuestion-> CBT MODEL response {}", chatResult);
        CBTChatInfoDTO cbtChatInfoDTO = chatResult.getData();
        CBTChatInfoDTO.DataContent content = cbtChatInfoDTO.getContent();
        CBTChatInfoDTO.UserSystemInfo systemInfo = content.getSystemInfo();//系统发送信息
        CBTChatInfoDTO.UserSystemInfo userInfo = content.getUserInfo();//用户展示组件信息

        List<CBTChatInfoDTO.ChatInfo> systemBody = systemInfo.getBody();
        List<CBTChatInfoDTO.ChatInfo> userBody = userInfo.getBody();
        List list = new ArrayList();

        //先处理systemInfo  最后一条记录增加上userinfo
        CBTChatInfoDTO.ChatInfo lastSystemUserInfo = systemBody.remove(systemBody.size() - 1);
        logger.info("测试打印{}", systemBody);
        systemBody.stream().forEach(chatInfo -> {
            list.add(buildMsg(chatInfo));
        });
        CBTChatInfoDTO.Progress progress = content.getProgress();
        progress.setCurrentNum(progress.getCurrentNum());
        progress.setTotalNum(progress.getTotalNum());
        //处理最后一条系统消息和用户组件消息
        list.add(buildComponentMsg(lastSystemUserInfo, userBody, progress, false));
        map.put("resultAddChatList", list);
    }

    private ScreenRecordDTO getScreenItemDTO(ScreenItemInfo screenItemInfo) {
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        screenRecordParam.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null){
            return null;
        }
        return screenRecord;
    }

    private Map buildMsg(CBTChatInfoDTO.ChatInfo chatInfo) {
        Map map = new HashMap();

        //判断系统消息类型
        switch (chatInfo.getInfoType()){
            case "TEXT":
                map.put("msgType", "text");
                map.put("text", chatInfo.getInfoContent().get(0).getText());
                map.put("isEvaluation",true);
                break;
            case "PIC":
                map.put("msgType", "image");
                map.put("url", chatInfo.getInfoContent().get(0).getResourceUrl());//单图片
                map.put("width", "50");
                map.put("height", "50");
                break;
            case "VIDEO":
                map.put("msgType", "template2");
                map.put("nativeId","00010198");
                map.put("url", chatInfo.getInfoContent().get(0).getResourceUrl());//单视频地址
                map.put("coverImage", chatInfo.getInfoContent().get(0).getCoverImage());//单视频地址
                map.put("width", "50");
                map.put("height", "50");
                break;
            case "PIC-GROUP"://组图
                map.put("msgType", "template2");//自定义消息
                map.put("nativeId","00010197");

                //customJsonData参数
                map.put("infoContent", chatInfo.getInfoContent());
                map.put("size", chatInfo.getInfoContent().size());
                map.put("width", "50");
                map.put("height", "50");
                break;
            case "SP-CURVE"://滑块
                map.put("msgType", "template2");//自定义消息
                map.put("nativeId","00010196");

                //customJsonData参数
                map.put("infoContent", chatInfo.getInfoContent());
                break;
            default:
                break;
        }
        return map;
    }

    private void streamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map map, String sceneCode) {
        logger.info("进入到正常聊天有前置screenItemInfo：{} ------ chatMessage：{}", screenItemInfo, chatMessage.getBody().getChatinfo().getCustomJsonData());

        Map extInfo = screenItemInfo.getExtInfo();
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy4");
        Object durationObj = objectMap.get("duration");
        ScreenRecordDTO screenItemDTO = getScreenItemDTO(screenItemInfo);
        JSONObject extInfoObj = JSON.parseObject(screenItemDTO.getExtInfo());
        Map req = new HashMap();//req数据获取 前端是否能够上送过来
        req.put("userPin", screenItemInfo.getPin());
        req.put("userPid", screenItemInfo.getPid());
        req.put("classId", extInfo.get("classId"));
        req.put("chapterId", extInfo.get("chapterId"));
        req.put("chapterSessionId", screenItemInfo.getSid());//screenItemInfo.getSid()
        req.put("sidCreateTime",extInfoObj.getString("sidCreateTime"));//SID创建时间
        req.put("duration", durationObj);//SID创建时间

        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJson = JSON.parseObject(customJsonData);
        String inputValue = customJson.getString("inputValue");
        String oriProgress = customJson.getString("progress");
        String mid = customJson.getString("mid");

        JSONObject searchTab = customJson.getJSONObject("searchTab");
        searchTab.put("inputValue", inputValue);
        searchTab.put("progress", oriProgress);
        searchTab.put("mid", mid);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("role", "user");
        jsonObject.put("content", searchTab);
        req.put("messages", Arrays.asList(jsonObject));
        JsfResult<CBTChatInfoDTO> chatResult = chatGwExport.chat(req);
        if(!chatResult.isSuccess()){
            if("10002".equals(chatResult.getCode())){
                logger.error("重复请求CBT");
                return;
            }
            logger.error("获取CBT下一问题失败");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "获取CBTMODEL返回异常");
        }
        logger.info("streamChat-> CBT MODEL response {}", chatResult.getData().toString());
        CBTChatInfoDTO cbtChatInfoDTO = chatResult.getData();
        CBTChatInfoDTO.DataContent content = cbtChatInfoDTO.getContent();
        CBTChatInfoDTO.UserSystemInfo systemInfo = content.getSystemInfo();//系统发送信息
        CBTChatInfoDTO.UserSystemInfo userInfo = content.getUserInfo();//用户展示组件信息

        List<CBTChatInfoDTO.ChatInfo> systemBody = systemInfo.getBody();
        List<CBTChatInfoDTO.ChatInfo> userBody = userInfo.getBody();
        CBTChatInfoDTO.ChatInfo lastSystemUserInfo = null;
        List list = new ArrayList();
        if(!systemBody.isEmpty()){
            //先处理systemInfo  最后一条记录增加上userinfo
            lastSystemUserInfo = systemBody.remove(systemBody.size() - 1);
            logger.info("测试打印content{}", content);
        }

        if(systemBody.size() >= 1){
            systemBody.stream().forEach(chatInfo -> {
                list.add(buildMsg(chatInfo));
            });
        }
        CBTChatInfoDTO.Progress progress = content.getProgress();
        progress.setCurrentNum(progress.getCurrentNum());
        progress.setTotalNum(progress.getTotalNum());
        Boolean isChapterEnd = content.getIsChapterEnd();
        //处理最后一条系统消息和用户组件消息
        Map map1 = buildComponentMsg(lastSystemUserInfo, userBody, progress, isChapterEnd);
        list.add(map1);
        map.put("chatStatus",map1.get("chatStatus"));
        map.put("resultAddChatList", list);
    }

    private Map buildComponentMsg(CBTChatInfoDTO.ChatInfo lastSystemUserInfo, List<CBTChatInfoDTO.ChatInfo> userBody, CBTChatInfoDTO.Progress progress, Boolean isChapterEnd) {
        CBTChatInfoDTO.ChatInfo chatInfo = null;
        if(null != userBody && !userBody.isEmpty()){
            chatInfo = userBody.get(0);
        }
        Integer type = 0;
        if(isChapterEnd){//标准转换 4代表最后一条消息
            type = 4;
        }
        if (Integer.valueOf(4).equals(type)){//会话结束
            Map resultAddChat = new HashMap();
            logger.info("CBT当前为最后一题，拼接结束参数");
            resultAddChat.put("screenResult",JsonUtil.toJSONString(lastSystemUserInfo));
            resultAddChat.put("chatStatus","finish");
            return resultAddChat;
        }
        Map resultAddChat = buildMsg(lastSystemUserInfo);
        Map progressMap = new HashMap();
        progressMap.put("currentNum",progress.getCurrentNum());
        progressMap.put("totalNum",progress.getTotalNum());
        resultAddChat.put("progress", progressMap);
        resultAddChat.put("actionType","selectQuestion");
        resultAddChat.put("chatStatus","ing");

        //判断系统消息类型
        switch (chatInfo.getInfoType()){
            case "SEL-SINGLE-TEXT"://单选文字
                type = 1;//单选文字
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            case "SEL-MULTI-TEXT"://多选文字
                type = 2;//多选文字
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            case "SEL-SINGLE-PIC"://单选图片
                type = 6;
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            case "SEL-MULTI-PIC"://多选图片
                type = 7;
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            case "FILL-TEXT"://填空题
                type = 9;
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            case "SP-SLIDER"://滑块
                type = 8;
                buildUserSelectQuestion(chatInfo, resultAddChat, type);
                break;
            default:
                break;
        }

        return resultAddChat;
    }

    private void buildUserSelectQuestion(CBTChatInfoDTO.ChatInfo chatInfo, Map resultAddChat, Integer type) {
        resultAddChat.put("type","template");
        resultAddChat.put("_type",type);
        resultAddChat.put("renderType",chatInfo.getRenderType());
        resultAddChat.put("delimiter",chatInfo.getDelimiter());

        String title = searchTabTitleMap.get(chatInfo.getInfoType());
        String subTitle = searchTabTitleExtMap.get(chatInfo.getInfoType());

        //适配
        List<String> stringList = new ArrayList<>();
        List list = new ArrayList();
        chatInfo.getInfoContent().stream().forEach(infoContentEntity -> {
            if(Objects.equals(type,1) || Objects.equals(type,2)){
                stringList.add(infoContentEntity.getText());
                MapDataConfigValueClientDTO dto1 = new MapDataConfigValueClientDTO();
                dto1.setCode(infoContentEntity.getText());
                dto1.setName(infoContentEntity.getText());
                dto1.setSort(0);
                list.add(dto1);
            }
            if(Objects.equals(type,6) || Objects.equals(type,7)){
                MapDataConfigValueClientDTO dto1 = new MapDataConfigValueClientDTO();
                dto1.setCode(infoContentEntity.getResourceUrl());
                dto1.setName(infoContentEntity.getText());
                dto1.setSort(0);
                list.add(dto1);
            }
        });
        resultAddChat.put("options",stringList);
        if(Objects.equals(type,8)){
            Map slider = new HashMap();
            slider.put("defaultValue", chatInfo.getInfoContent().get(0).getDefaultValue());
            slider.put("startValue", chatInfo.getInfoContent().get(0).getStartValue());
            slider.put("endValue", chatInfo.getInfoContent().get(0).getEndValue());
            slider.put("scaleValue", chatInfo.getInfoContent().get(0).getScaleValue());
            resultAddChat.put("slider",slider);
        }
        MapDataConfigClientDTO dto = new MapDataConfigClientDTO();
        dto.setType(title);
        dto.setTypeName(title);
        dto.setSubType(subTitle);
        dto.setSubTypeName(subTitle);
        dto.setSelectType(type);
        dto.setRenderType(chatInfo.getRenderType());
        dto.setDelimiter(chatInfo.getDelimiter());
        dto.setPlaceholder(chatInfo.getInfoContent().get(0).getPlaceholder());
        dto.setMinWordCount(chatInfo.getInfoContent().get(0).getMinWordCount());
        dto.setMaxWordCount(chatInfo.getInfoContent().get(0).getMaxWordCount());
        if(Objects.equals(type,9)){
            //文本输入
            dto.setPlaceholder(chatInfo.getInfoContent().get(0).getPlaceholder());
            dto.setMinWordCount(chatInfo.getInfoContent().get(0).getMinWordCount());
            dto.setMaxWordCount(chatInfo.getInfoContent().get(0).getMaxWordCount());
        }

        dto.setConfigValue(list);
        dto.setSort(0);
        SearchTab searchTab = new SearchTab().build(dto);
        resultAddChat.put("searchTab",searchTab);
    }

}