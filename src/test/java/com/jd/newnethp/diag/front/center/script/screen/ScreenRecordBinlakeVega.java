package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgSubTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author gaoyanguo3
 * @Classname ScreenMiddlePageVega
 * @Description 检测工具-中间页脚
 * @date
 */
public class ScreenRecordBinlakeVega extends SingletonScript {

    @Resource
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;

    private static final String CONTENT_ICON1 = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
    private static final String CONTENT_ICON2 = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
    private static final String CONTENT_ICON3 = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
    private static final String CONTENT_ICON4 = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
    private static final String CONTENT_ICON5 = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
    private static final String PSYCHOLOGICAL_EVALUATION_CARD_BGIMG = "https://img11.360buyimg.com/imagetools/jfs/t1/207975/14/39928/112665/65f8100bF9367260e/0db08420c647bf73.png";


    private static final Map<String, String> roleIdNameMap = new HashMap<>();

    private static final long user_message_min_limit = 3;

    private static final Map<String, String> roleIconMap = new HashMap<>();

    @Autowired
    private VegaService vegaService;

    static {
        roleIdNameMap.put("1", "悦悦");
        roleIdNameMap.put("2", "晓可");
        roleIdNameMap.put("3", "Joyee");
        roleIdNameMap.put("4", "江涛");
        roleIdNameMap.put("5", "和君");
    }

    static {
        roleIconMap.put("1", "https://img13.360buyimg.com/imagetools/jfs/t1/228470/21/15010/10084/65f84abcFfc215702/71fcf3529503bfb4.png");
        roleIconMap.put("2", "https://img12.360buyimg.com/imagetools/jfs/t1/151442/39/35397/10718/65f84abcF99088e2b/102904699becdee0.png");
        roleIconMap.put("3", "https://img11.360buyimg.com/imagetools/jfs/t1/235788/14/15120/11526/65f84abcF86219f6b/26c52dbc15ab1a3b.png");
        roleIconMap.put("4", "https://img10.360buyimg.com/imagetools/jfs/t1/231746/11/14986/9947/65f84abcFfa0e9c3f/c7847f6d08fdbbd0.png");
        roleIconMap.put("5", "https://img11.360buyimg.com/imagetools/jfs/t1/134730/23/43731/8992/65f84abcF8c281ece/6383cfc81e5a4e22.png");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenRecordBinlakeVega-->start execute");
        Map<String, Boolean> resultMap = new HashMap<>();
        try {
            //获取参数
            String userPin = (String) binding.getVariable("userPin");
            String screenItemId = (String) binding.getVariable("screenItemId");
            String screenRecordId = (String) binding.getVariable("screenRecordId");
            String sessionId = (String) binding.getVariable("sid");
            String extInfo = (String) binding.getVariable("extInfo");
            String startTime = (String) binding.getVariable("startTime");
            String endTime = (String) binding.getVariable("endTime");
            String sendFlag = jimRedisService.get("screenTool_psy_eva_flag_" + screenRecordId);
            // 如果已经发送过，就直接返回
            if (Objects.equals(sendFlag, "true")) {
                resultMap.put("success", true);
                return resultMap;
            }


            String key = getScreenItemInfoCacheKey(userPin, screenRecordId);
            String value = jimRedisService.get(key);

            if (StringUtil.isBlank(value)) {
                resultMap.put("success", true);
                return resultMap;
            }

            ScreenItemInfo info = JsonUtil.parseObject(value, ScreenItemInfo.class);


            List<JSONObject> recommend = getRecommend(sessionId, userPin, Long.valueOf(screenRecordId), extInfo, screenItemId, info, startTime, endTime);
            Boolean res = true;
            for (JSONObject jsonObject : recommend) {
                DongDongMsgChannelDTO dongDongMsgChannelDTO = info.buildTextMessage(jsonObject);
                res = res && messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            }
            jimRedisService.setEx("screenTool_psy_eva_flag_" + screenRecordId, String.valueOf(res), 1, TimeUnit.DAYS);
            //发送event事件
            Map<String, String> map1 = new HashMap<>();
            map1.put("sendType", "LLM");
            map1.put("scene", "psychology");
            map1.put("actionCode", "10001");
            msgChannelExportRpc.sendEventMessage(info.buildEventMessage(map1));
            resultMap.put("success", res);
            return resultMap;
        } catch (Exception e) {
            logger.error("ScreenRecordBinlakeVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDETAILTITLEVEGA_ERROR, String.format("ScreenRecordBinlakeVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            resultMap.put("success", false);
            return resultMap;
        }
    }


    private String getScreenItemInfoCacheKey(String pin, String screenRecordId) {
        String key = "screenBaseInfo_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    private List<JSONObject> getRecommend(String sid, String userPin, Long screenRecordId, String extInfo, String screenItemId, ScreenItemInfo screenItemInfo, String startTime, String endTime) {
        List result = new ArrayList<>();
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("userPin", userPin);
        paramsMap.put("sessionId", sid);
        paramsMap.put("screenRecordId", screenRecordId);

        JSONObject jsonObject = JsonUtil.parseObject(extInfo);

        String roleId = jsonObject.getString("role");

        String tenantType = jsonObject.getString("tenantType");

        Boolean sendEvaCard = true;
        try {
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(userPin);
            queryMsgParam.setSid(sid);
            if (StringUtil.hasBlank(startTime, endTime)) {
            } else {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date date = dateFormat.parse(startTime);
                long startTimeLong = date.getTime();
                queryMsgParam.setStartTime(startTimeLong);
                Date endDate = dateFormat.parse(endTime);
                long endTimeLong = endDate.getTime();
                queryMsgParam.setEndTime(endTimeLong);
                List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
                if (CollectionUtil.isEmpty(chatMessages)) {
                    chatMessages = new ArrayList<>();
                }
                long count = chatMessages.stream().filter(a -> Objects.equals(a.getFrom().getApp(), DongDongAppEnum.JD_NETHP.getPatientApp())).count();
                if (count < user_message_min_limit) {
                    logger.info("ScreenRecordBinlakeVega.getRecommend==>用户发送对话条数={} 小于限制的数量 limit={}", count, user_message_min_limit);
                    sendEvaCard = false;
                }
            }
        } catch (Throwable ex) {
            logger.error("com.jd.newnethp.diag.front.center.script.screen.ScreenRecordBinlakeVega.getRecommend==>error", ex);
            sendEvaCard = false;
        }
        if (sendEvaCard) {
            final Map map = buildHelpChat(roleId, sid, userPin, screenRecordId, tenantType, screenItemInfo);
            result.add(map);
        }


        //推送每日超限文案
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy2");
        int serviceTotalNum = 1;
        if (objectMap.containsKey("isMultiService") && (Boolean) objectMap.get("isMultiService")) {
            Map<String,Object> limitTimesParam =new HashMap<>();
            limitTimesParam.put("screenItemId",screenItemInfo.getScreenItemId());
            limitTimesParam.put("userPin",screenItemInfo.getPin());
            Object serviceTotalNumObj = objectMap.get("serviceTotalNum");
            if (Objects.nonNull(serviceTotalNumObj)) {
                serviceTotalNum = (Integer) serviceTotalNumObj;
            }
            Object object = vegaService.executeScript("ScreenPsychologyGetTotalLimitTimesVega", limitTimesParam);
            if (Objects.nonNull(object)){
                serviceTotalNum = (int) object;
            }
        }

        ScreenRecordPageParam param1 = new ScreenRecordPageParam();
        param1.setUserPin(userPin);
        param1.setScreenItemIds(Lists.newArrayList(Long.valueOf(screenItemId)));
        param1.setIndex(1);
        param1.setPageSize(serviceTotalNum);
        Pagination<ScreenRecordDTO> pagination1 = screenToolExportRpc.pageListScreenRecord(param1);

        final Integer retainTimes = judgeCanCreatService(pagination1, serviceTotalNum);
        logger.info("剩余服务次数：{}", retainTimes);
        final Map<String, Object> limitMsg = buildLimitMsg(retainTimes, sid, userPin, screenRecordId, screenItemInfo);
        result.add(limitMsg);


        return result;
    }


    /**
     * 判断当天是否还能创建几个服务
     *
     * @param pagination
     * @return
     */
    private Integer judgeCanCreatService(Pagination<ScreenRecordDTO> pagination, Integer serviceTotalNum) {
        if (CollectionUtil.isEmpty(pagination.getData())) {
            return serviceTotalNum;
        }
        int totalNum = 0;

        final List<ScreenRecordDTO> data = pagination.getData();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date startOfToday = calendar.getTime(); // 当天开始时间

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        Date endOfToday = calendar.getTime(); // 当天结束时间


        for (ScreenRecordDTO datum : data) {
            final Date startTime = datum.getStartTime();
            if (startTime.after(startOfToday) && startTime.before(endOfToday)) {
                logger.info("judgeCanCreatService:{}", JSON.toJSONString(datum));
                totalNum++;
            }

        }

        return serviceTotalNum - totalNum;
    }


    private Map<String, Object> buildLimitMsg(Integer times, String sid, String userPin, Long screenRecordId, ScreenItemInfo screenItemInfo) {
        Map<String, Object> resultAddChat = new HashMap(4);
        resultAddChat.put("render", ImMsgSubTypeEnum.sys.getCode());
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", TimeUtil.dateToString(new Date(), "yyyy-MM-dd") + " 今日聊天次数剩余" + times + "次");
        resultAddChat.put("sId", sid);
        resultAddChat.put("userPin", userPin);
        resultAddChat.put("screenRecordId", screenRecordId);
        if (screenItemInfo.getScreenItemId() >= 162) {
            resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
        } else {
            resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega"));
        }
        if (times == 0) {
            logger.info("ScreenRecordBinlakeVega.buildLimitMsg===>当前剩余次数为 0次,设置输入框禁用缓存 userPin={}",userPin);
            resultAddChat.put("tempShowInput", true);
            resultAddChat.put("hideInput", true);
            jimRedisService.setEx("psychology_robot_current_time_run_out_" + screenItemInfo.getScreenItemId() + "_" + DateUtil.getShortDate(), "1", 1L, TimeUnit.DAYS);
        }

        return resultAddChat;
    }


    private Map buildHelpChat(String roleId, String sid, String userPin, Long screenRecordId, String tenantType, ScreenItemInfo screenItemInfo) {

        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010187");
        resultAddChat.put("templateData", buildTemplateData10187(roleId,screenItemInfo));
        resultAddChat.put("sId", sid);
        resultAddChat.put("userPin", userPin);
        resultAddChat.put("screenRecordId", screenRecordId);
        resultAddChat.put("tenantType", tenantType);
        //此处不需要回调，用户说话去ScreenPsychologyChatVega
        try {
            if (screenItemInfo.getScreenItemId() >= 162) {
                resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
            }
            resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega"));
        } catch (Throwable ex) {
            logger.error("com.jd.newnethp.diag.front.center.script.screen.ScreenRecordBinlakeVega.buildHelpChat===>error", ex);
        }

        return resultAddChat;
    }

    private final static String template = "{\"evaluateItems\":[{\"score\":0,\"itemName\":\"舒缓情绪\"},{\"score\":0,\"itemName\":\"问题解决\"},{\"score\":0,\"itemName\":\"新奇有趣\"}],\"role\":{\"role\":3,\"roleName\":\"AI聊愈师小鱼\",\"roleUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/171981/15/43215/7782/65f3ecdcFd4c138af/4b074912914ec936.png\"},\"ratingLevels\":[{\"score\":1,\"imageUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/98142/14/36279/3076/65f12145Fbf13beaa/038b184593db2b90.png\",\"topImageUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/103549/2/40627/290354/65f83cfaF2bd12503/ec94fbbd2ca73e89.gif\",\"content\":\"差评您来吐吐槽，帮助我们改进\",\"desc\":\"差\",\"selectedImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/127710/3/43602/5571/65f1211cFf2abb532/e7658d2cd00ef2ad.png\"},{\"score\":2,\"imageUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/98142/26/36092/2761/65f12148F00aa5334/038b184593db2b90.png\",\"topImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/228050/18/15235/91613/65f83cfbFe83dbf79/9caffc38e70319d3.gif\",\"content\":\"差评您来吐吐槽，帮助我们改进\",\"desc\":\"一般\",\"selectedImageUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/239464/26/5289/5532/65f12115F9c12c40b/6f27e927cf85ab19.png\"},{\"score\":3,\"imageUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/208410/17/31552/2996/65f1214bF0b023236/389bfd978d6c6620.png\",\"topImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/209418/23/39211/488115/65f83cfaF973d6c54/f6b063d77fda3fb5.gif\",\"content\":\"差评您来吐吐槽，帮助我们改进\",\"desc\":\"还不错\",\"selectedImageUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/243201/19/5456/5172/65f120f2F31dd7311/dce28eb850b57f84.png\"},{\"score\":4,\"imageUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/134416/16/39211/3235/65f1214eF87d48f5b/38b1c17677341693.png\",\"topImageUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/158722/10/44351/855753/65f83cfbF2dfaf65d/e5b341165dbfbeaf.gif\",\"content\":\"满意您就夸一夸\",\"desc\":\"很满意\",\"selectedImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/123875/8/39615/5437/65f1211fF56b7623c/8193e887a31c7b98.png\"},{\"score\":5,\"imageUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/227435/10/15275/3721/65f12150Fc48e3512/8d8e552418676c2a.png\",\"topImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/198982/7/37468/778616/65f841e0Fc54dc95b/c30eb069fb4212df.gif\",\"content\":\"满意您就夸一夸\",\"desc\":\"非常满意\",\"selectedImageUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/243046/13/5933/5567/65f12122F5e6a6379/a15996c21fe822dd.png\"}],\"title\":\"请对我的本次服务进行评价\"}\n";

    private Object buildTemplateData10187(String roleId,ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getExtInfo();
        Object roleName = screenDetailsExt.getOrDefault("roleInfo",new HashMap<>()).getOrDefault("roleName","小鱼");
        String evaluateCardRoleImg = (String) screenDetailsExt.getOrDefault("roleInfo",new HashMap<>()).getOrDefault("evaluateCardRoleImg",null);
        //header
        Map header = new HashMap();
        header.put("title", "请您对" + roleName + "的服务进行评价哦～");
        if (StringUtil.isBlank(evaluateCardRoleImg)){
            evaluateCardRoleImg = roleIconMap.get(roleId);
        }
        header.put("leftIcon", evaluateCardRoleImg);
        templateData.put("header", header);
        final JSONObject jsonObject = JSON.parseObject(template);
        templateData.put("content", jsonObject);

        //背景
        String bgImg = PSYCHOLOGICAL_EVALUATION_CARD_BGIMG;
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }


}
