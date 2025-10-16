package com.jd.newnethp.diag.front.center.script.screen.common;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolServiceImpl;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.NethpDiagEvent;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.DongDongMsgQueryExport;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.order.center.deal.export.enums.DiagEventTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * RobotDiagEndSendWelcomeMsgVega
 * 监听问诊事件，处理问诊结束、取消事件
 * 判断是否符合圈选条件：
 *  1、互医可运营问诊单，且问诊单结束或取消
 *  2、最近30天内未向患者发送过主动问候&患者未主动与大为进行过会话
 * @author lihongdou3
 * @date 2025/6/9
 */
public class RobotDiagEndSendWelcomeMsgVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc  screenToolExportRpc;

    @Resource
    private JimRedisService jimRedisAiRobotService;

    @Autowired
    private DongDongMsgQueryExport dongDongMsgQueryExport;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private ScreenToolServiceImpl screenToolService;

    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;

    private static final List<Long> screenItemIdList = Arrays.asList(174L);
    private static final List<Integer> diagTypeList = Arrays.asList(10000,10003,10010,10013,20000,20003,30000,30003,10037);
    private static final String sendDaWeiWelcomeKey = "sendDaWeiWelcomeKey";
    private static final List<String> whitePinList = new ArrayList<>();

    static {
        whitePinList.add("anyongcong000");
        whitePinList.add("hyxinren190");
        whitePinList.add("jd_7c8826239152c");
        whitePinList.add("plus-154");
        whitePinList.add("jd_EKskxxCJZaWj");
    }



    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        result.put("data", false);
        try {
            logger.info("RobotDiagEndSendWelcomeMsgVega -> run:{}", JsonUtil.toJSONString(binding));
            Map variables = binding.getVariables();
            if (MapUtils.isEmpty(variables)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 获取参数
            NethpDiagEvent nethpDiagEvent = JsonUtil.parseObject(JsonUtil.toJSONString(variables), NethpDiagEvent.class);
            // 预发只处理白名单pin
            if (CollectionUtil.isNotEmpty(whitePinList) && !whitePinList.contains(nethpDiagEvent.getUserPin())){
                logger.info("RobotDiagEndSendWelcomeMsgVega-->run end, 非测试pin不处理，userPin={}", nethpDiagEvent.getUserPin());
                result.put("data", true);
                return result;
            }
            // 过滤不处理的事件类型，只处理问诊结束、取消事件
            if (!Arrays.asList(DiagEventTypeEnum.CANCALED.getCode(), DiagEventTypeEnum.FINISH.getCode()).contains(nethpDiagEvent.getEventType())){
                result.put("data", true);
                return result;
            }
            // 发送大为问候语
            boolean sendMsg = sendDaWeiWelcomeMsg(nethpDiagEvent);
            result.put("data", sendMsg);
            return result;
        }catch (Throwable throwable) {
            logger.error("RobotDiagEndSendWelcomeMsgVega.error", throwable);
            result.put("data", false);
            return result;
        }
    }

    private boolean sendDaWeiWelcomeMsg(NethpDiagEvent nethpDiagEvent) {
        logger.info("RobotDiagEndSendWelcomeMsgVega-->sendDaWeiWelcomeMsg start, nethpDiagEvent={}", JsonUtil.toJSONString(nethpDiagEvent));
        try {
            // 获取满足圈选条件的检测单信息
            ScreenItemInfo screenItemInfo = buildUserScreenItemInfoWithCondition(nethpDiagEvent);
            if (screenItemInfo == null) {
                logger.info("RobotDiagEndSendWelcomeMsgVega-->sendDaWeiWelcomeMsg end, 不满足圈选条件，不处理");
                return true;
            }
            // 发送大为问候语
            doSendDaWeiWelcomeMsg(nethpDiagEvent, screenItemInfo);
            // 设置发送问候语缓存30天
            jimRedisAiRobotService.setEx(getDaWeiWelcomeKey(nethpDiagEvent.getUserPin()), "1", 30*24*60*60, TimeUnit.SECONDS);
            return true;
        }catch (Exception e){
            logger.error("RobotDiagEndSendWelcomeMsgVega-->sendDaWeiWelcomeMsg exception:", e);
            return false;
        }
    }

    private void doSendDaWeiWelcomeMsg(NethpDiagEvent nethpDiagEvent, ScreenItemInfo info) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "我是大为医生，后续我将您提供健康咨询、用药指导等服务，您有健康问题都可以问我。");
        jsonObject.put("screenRecordId", info.getScreenRecordId());
        jsonObject.put("screenChatSort", info.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = info.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }

    private String getDaWeiWelcomeKey(String userPin) {
        return String.format("%s_%s", sendDaWeiWelcomeKey, userPin.toLowerCase());
    }


    /**
     * 校验是否满足圈选条件
     *
     * @param nethpDiagEvent
     * @return
     */
    private ScreenItemInfo buildUserScreenItemInfoWithCondition(NethpDiagEvent nethpDiagEvent) {
        // 过滤不处理的问诊类型
        if (StringUtil.isBlank(nethpDiagEvent.getUserPin())){
            return null;
        }
        if (!diagTypeList.contains(nethpDiagEvent.getDiagType())) {
            return null;
        }
        // 查询缓存30天内是否向患者发送过主动问候
        if (jimRedisAiRobotService.exsits(getDaWeiWelcomeKey(nethpDiagEvent.getUserPin()))){
            logger.info("RobotDiagEndSendWelcomeMsgVega-->checkUserCondition end, 30天内已向患者发送过主动问候，不再发送");
            return null;
        }

        // 查询174的用户会话是否存在，如果有174的会话，查询30天内患者未主动与大为进行过会话，否则直接创建174的检测单并返回
        ScreenItemInfo screenItemInfo = screenItemConfigInfoCacheService.getScreenItemConfig(174L);
        ScreenItemInfo screenItemInfoHistory = getDaWei174ScreenItemInfo(nethpDiagEvent, screenItemInfo);
        if (screenItemInfoHistory != null) {
            // 查询30天内患者未主动与大为进行过会话
            ChatMessage userLastMsg = getUserLastMsg(nethpDiagEvent.getUserPin(), screenItemInfoHistory.getSid());
            // userLastMsg 不为空，表示30天内患者主动与大为进行过会话
            if (userLastMsg != null) {
                logger.info("RobotDiagEndSendWelcomeMsgVega-->buildUserScreenItemInfoWithCondition end, 30天内患者主动与大为进行过会话，不再发送");
                return null;
            }
            logger.info("RobotDiagEndSendWelcomeMsgVega-->buildUserScreenItemInfoWithCondition end, 30天内患者没有与大为进行过会话，screenItemInfoHistory={}", JsonUtil.toJSONString(screenItemInfoHistory));
            return screenItemInfoHistory;
        }
        // 如果没有174的用户会话，则创建174的会话
        String url = "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=174&biz=HY&page_sourceid=ZDCD";
        screenItemInfo.setPin(nethpDiagEvent.getUserPin());
        screenToolService.createScreenRecord(screenItemInfo, url);
        logger.info("RobotDiagEndSendWelcomeMsgVega-->buildUserScreenItemInfoWithCondition end, 患者没有与大为进行过会话，screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
        return screenItemInfo;
    }

    private ChatMessage getUserLastMsg(String pin, String sid) {
        try {
            //判断用户，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(pin);
            queryMsgParam.setSid(sid);
            queryMsgParam.setCount(20);
            logger.info("RobotPageConfigBuildVega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(pin.toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    ChatMessage chatMessage = firstMsg.get();
                    Long startTime = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000L;
                    if (chatMessage.getTimestamp() > startTime) {
                        return chatMessage;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuildVega#run getUserLastMsg error", e);
        }
        return null;
    }

    /**
     * 如果有174的会话，则直接使用发送，如果没有需要创建174的会话
     *
     * @param nethpDiagEvent
     * @param screenItemInfo
     * @return
     */
    private ScreenItemInfo getDaWei174ScreenItemInfo(NethpDiagEvent nethpDiagEvent, ScreenItemInfo screenItemInfo) {
        // 查询174的用户会话是否存在
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(nethpDiagEvent.getUserPin());
        param.setScreenItemIds(Arrays.asList(174L));
        param.setIndex(1);
        param.setPageSize(1);
        //查询当前流程中按照starTime时间最近的一条
        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination == null || CollectionUtil.isEmpty(pagination.getData())) {
            return null;
        }
        ScreenRecordDTO screenRecordDTO = pagination.getData().get(0);
        screenItemInfo.setScreenRecordId(screenRecordDTO.getScreenRecordId());
        screenItemInfo.setSid(screenRecordDTO.getSid());
        screenItemInfo.setPin(screenRecordDTO.getUserPin());
        screenItemInfo.setStartTime(screenRecordDTO.getStartTime());
        screenItemInfo.setRecordExtInfo(screenRecordDTO.getExtInfo());
        return screenItemInfo;
    }

    public List<ChatMessage> queryMsgDesc(QueryMsgParam queryMsgParam) {
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        Result<List<ChatMessage>> result;
        try{
            result = dongDongMsgQueryExport.pageMsgDesc(clientDTO, queryMsgParam);
            logger.info("DongDongMessageExportRpcImpl-->queryMsgDesc,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }


}
