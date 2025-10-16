package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Description:  非医 主站 消息 推送 订单场景值：297、347、348  问诊渠道（channel）=2、3；2-手机；3-M站
 *   医生有新的回复，患者离开问诊界面【IM离线消息】；首次触发
 *
 *   距离首次触发10分钟后，若医生有新的回复，且患者离开问诊界面【IM离线消息】，且问诊未结束；二次触发
 *
 *   注：同一个会话，上限2条，每次间隔必须10分钟；用户未离线不触发；
 * @Author:liuliangliang1
 * @date:2022/9/7 13:56
 */
@Component("doctorReplyWhenUserOfflineOtherMessagePushSendRule")
public class DoctorReplyWhenUserOfflineOtherMessagePushSendRule extends AbstractSendMsgRule {

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DongDongMessageExport dongDongMessageExport;

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private static final String MAIN_CACHE = "whethersendtimes_main_%s_%s";
    private static final String TEN_CACHE = "whethersendtimes_ten_%s_%s";


    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        logger.info("进入非医生规则1");

        if (sendMessageData == null || sendMessageData.getParam() == null) {
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        if (messageDataMap == null) {
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 订单信息为空，不发送此规则消息");
            return false;
        }

        ChatMessage chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
        logger.info("进入非医生规则2 chatMessage={}",JsonUtil.toJSONString(chatMessage));
        Long diagId = Long.valueOf(chatMessage.getBody().getChatinfo().getDiagId());
        //获取问诊单信息
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, null);
        logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 上下文获取 diagInfoDTO={}", JsonUtil.toJSONString(diagInfoDTO));
        //排除不发送的问诊单channel 不包含就不发送  问诊渠道（channel）=2、3；2-手机；3-M站
        List<String> allowDiagChannels = getAllowDiagChannels();
        if (!allowDiagChannels.contains(diagInfoDTO.getChannel().toString())) {
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 问诊单channel不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
        //获取发送消息的场景值 不包含就不发送  订单场景值：297、347、348
//        List<String> allowDiagBusinessScene = getAllowDiagBusinessScenes();
//        if (!allowDiagBusinessScene.contains(JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData()).getString("businessScene"))) {
//            logger.error("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 问诊单场景值不在此次允许范围中，校验不通过，不发送此规则消息");
//            return false;
//        }

        //医生有新的回复，患者离开问诊界面【IM离线消息】首次触发
        // 判断用户是否离线
        if (whetherOnline(diagInfoDTO.getUserPin())) {
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 用户在线, 取消本次消息发送, diagId={}", diagInfoDTO.getPlatformDiagId());
            return false;
        }

        //校验问诊单状态 问诊单结束了不发送消息
        if(diagInfoDTO.getDiagnoseStatus() == 11){
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 问诊单,已结束,不发送消息   diagId={}", diagInfoDTO.getPlatformDiagId());
            return false;
        }

//        //距离首次触发10分钟后，若医生有新的回复，且患者离开问诊界面【IM离线消息】，且问诊未结束；二次触发
//        //超过2次 不发送
//        if (!sendIsMoreThanTwoTimes(diagId, diagInfoDTO.getUserPin())){
//            return false;
//        }
//
//        //第二次发送间隔小于10分钟 不发送
//        if (!sendMsgIsMoreThanTenMinutes(diagId, diagInfoDTO.getUserPin())){
//            return false;
//        }
//
//        //设置缓存记录消息发送时间
//        setRedisKey(diagId,diagInfoDTO.getUserPin());

        // 每天第一次发送后，10分钟后才能发送第二次，每日最多2次
        if (!whetherSendTimes(diagId, diagInfoDTO.getUserPin())){
            return false;
        }
        logger.info("进入非医生规则3  校验通过");
        return true;
    }

    private boolean whetherSendTimes(Long diagId, String userPin) {
        if (diagId == null || StringUtil.isBlank(userPin)) {
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#whetherSendTimes -> 参数错误");
            return false;
        }
        String mainCacheKey = String.format(MAIN_CACHE, diagId, userPin);
        String tenCacheKey = String.format(TEN_CACHE, diagId, userPin);
        if (jimRedisService.exsits(mainCacheKey)) {
            String mainCache = jimRedisService.get(mainCacheKey);
            if (Integer.parseInt(mainCache) > 1) {
                return false;
            }
            if (jimRedisService.exsits(tenCacheKey)) {
                return false;
            }
            jimRedisService.incBy(mainCacheKey, 1);
            return true;
        } else {
            jimRedisService.setEx(mainCacheKey, "1", getSurplusOfDay(), TimeUnit.SECONDS);
            jimRedisService.setEx(tenCacheKey, "1", 10, TimeUnit.MINUTES);
            return true;
        }

    }

    private Long getSurplusOfDay() {
        Calendar dayEnd = Calendar.getInstance();
        dayEnd.set(Calendar.HOUR_OF_DAY, 23);
        dayEnd.set(Calendar.MINUTE, 59);
        dayEnd.set(Calendar.SECOND, 59);
        return (dayEnd.getTimeInMillis() - System.currentTimeMillis()) / 1000;
    }



//    private boolean sendIsMoreThanTwoTimes(Long diagId, String userPin) {
//        String redisKey =  "DoctorReplyWhenUserOfflineOtherMessagePushSendRule_" + diagId + "_" + userPin;
//        String value = jimRedisService.get(redisKey);
//        logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> sendIsMoreThanTwoTimes -> value={}", value);
//        //value不为空说明发送过消息  count==2说明发送过2次 则不发送
//        if (!StringUtil.isEmpty(value) && value.split(",").length == 2 && value.split(",")[1].equals("2")){
//            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 当前问诊单已经发送2次消息 不再发送 diagId={},value={}", diagId,value);
//            return false;
//        }
//        return true;
//
//    }
//
//
//    private boolean sendMsgIsMoreThanTenMinutes(Long diagId, String userPin){
//        String redisKey =  "DoctorReplyWhenUserOfflineOtherMessagePushSendRule_" + diagId + "_" + userPin;
//        String value = jimRedisService.get(redisKey);
//        //如果是第二次发送
//        if (!StringUtil.isEmpty(value) && value.split(",")[1].equals("1")){
//            //发送间隔不超过十分钟不发送
//            if ((System.currentTimeMillis() - Long.valueOf(value.split(",")[1])) < 60 * 10 * 1000){
//                logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#executing -> 发送间隔不超过十分钟  不发送 diagId={},value={}", diagId,value);
//                return false;
//            }
//        }
//        return true;
//    }
//
//    private void setRedisKey(Long diagId, String userPin){
//        //发送消息 记录发送时间和发送次数
//        String redisKey =  "DoctorReplyWhenUserOfflineOtherMessagePushSendRule_" + diagId + "_" + userPin;
//        String value = jimRedisService.get(redisKey);
//        //如果不存在key 说明该问诊单是第一次发短信  key：value ---> key：当前时间戳long,第几次发送count
//        if (StringUtil.isEmpty(value)){
//            jimRedisService.setEx(redisKey, System.currentTimeMillis() + "," + 1, 1, TimeUnit.DAYS);
//        }else {
//            //存在说明该问诊单发过短信，需要判断是否是第二次，如果已经发了2次，则不记录缓存
//            String[] split = value.split(",");
//            //上次发送时间戳
//            Long sendtime = Long.valueOf(split[1]);
//            //当前是第几次
//            String sendCount = split[1];
//            //第二次发送 sendCount=1 说明已经发过一次
//            if ("1".equals(sendCount)){
//                //判断上次发送时间距离现在是否超过十分钟
//                long diff = System.currentTimeMillis() - sendtime;
//                if (diff > 10 * 60 * 1000){
//                    jimRedisService.setEx(redisKey, System.currentTimeMillis() + "," + 2, 1, TimeUnit.DAYS);
//                }
//            }
//        }
//    }




    private boolean whetherOnline(String userPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("sendrule.NPSLastTenMinutesSendRule.whetherOnline");
        boolean result = false;
        logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#whetherOnline -> userPin:{}", userPin);
        try {
            Result<Boolean> jsfResult = dongDongMessageExport.whetherOnline(RxClientUtil.getRxClientDTO(null), userPin, "PATIENT");
            logger.info("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#whetherOnline -> jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                result = jsfResult.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorReplyWhenUserOfflineOtherMessagePushSendRule#whetherOnline -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }


    //获取允许发送的问诊单channel集合
    private List<String> getAllowDiagChannels(){
        List<String> allowChannels = new ArrayList<>();
        allowChannels.add(DiagChannelEnum.MC.getChannel().toString());
        allowChannels.add(DiagChannelEnum.MP.getChannel().toString());
        return allowChannels;
    }

//    //获取允许发送的问诊单场景值集合
//    private List<String> getAllowDiagBusinessScenes(){
//        List<String> allowScenes = new ArrayList<>();
//        allowScenes.add("297");
//        allowScenes.add("347");
//        allowScenes.add("348");
//        return allowScenes;
//    }
}
