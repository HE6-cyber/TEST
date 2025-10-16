package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.spring.util.RedisLock
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.message.frame.domain.MessageSendResultData
import com.jdh.nethp.message.frame.domain.SendMessageData
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.text.SimpleDateFormat
import java.util.concurrent.TimeUnit

/**
 * 健管权益项变更事件（私人医生权益到账提醒）
 * @author chenweixu3
 * @date 2023/5/13 4:06 PM
 **/
class SendRightsStatusChangeEventMsgFass extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RedisLock redisLock;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private MessageFrameUtil messageFrameUtil;


    @Override
    Object run(Binding binding) {
        String text = binding.getVariable("text");
        logger.info("SendRightsStatusChangeEventMsgFass#run -> text:{}", text);
        // 参数解析
        if (StringUtil.isEmpty(text)) {
            logger.info("SendRightsStatusChangeEventMsgFass#run -> 参数错误");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return true;
        }
        JSONObject textJson = JsonUtil.parseObject(text);
        if (Objects.isNull(textJson)) {
            logger.info("SendRightsStatusChangeEventMsgFass#run -> 参数错误-json转换异常");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误-json转换异常,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return true;
        }
        Long orderId = textJson.getLong("orderId");
        String userPin = textJson.getString("userPin");
        Integer rightProvider = textJson.getInteger("rightProvider");
        Integer flag = textJson.getInteger("flag");
        Integer messageType = textJson.getInteger("messageType");
        Integer eventType = textJson.getInteger("eventType");
        Long packageId = textJson.getLong("packageId");
        if (Objects.isNull(orderId)
                || StringUtil.isBlank(userPin)
                || Objects.isNull(rightProvider)
                || Objects.isNull(flag)
                || Objects.isNull(messageType)
                || Objects.isNull(eventType)
                || Objects.isNull(packageId)
        ) {
            logger.info("SendRightsStatusChangeEventMsgFass#run -> 参数错误-必要参数缺失");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_ERROR, "参数错误-必要参数缺失,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return true;
        }
        // 事件过滤 只消费权益私人医生的周期性权益项发放事件
        boolean beneficialPrivateDoctorFlag = Objects.equals(208, rightProvider)
                && Objects.equals(2, flag)
                && Objects.equals(31, messageType)
                && Objects.equals(7, eventType);
        if (!beneficialPrivateDoctorFlag) {
            return true;
        }
        // 幂等处理
        // 健管的事件是权益项维度的，我们发送的消息是服务包维度的，也就是说一个服务包如果配置了多项权益会有多次事件，所以要进行幂等处理。
        // 幂等缓存的时间建议3天，周期性事件，当前发送的私人医生权益到账提醒是以月为维度的。
        String cacheKey = String.format(RedisConstant.BENEFICIAL_PRIVATE_DOCTOR_RIGHTS_CHANGE_PACKAGE_ID, packageId);
        if (jimRedisService.exsits(cacheKey)) {
            logger.info("SendRightsStatusChangeEventMsgFass#run -> 触发幂等逻辑");
            return true;
        }
        // 发送消息
        String lockKey = String.format(RedisConstant.BENEFICIAL_PRIVATE_DOCTOR_RIGHTS_CHANGE_LOCK_KEY, userPin, orderId);
        String uuid = UUID.randomUUID().toString();
        boolean lockResult = redisLock.tryLock(lockKey, uuid, 3L, TimeUnit.MINUTES);
        Boolean result = false;
        try {
            if (lockResult) {
                result = sendRightsStatusChangeMsg(orderId, userPin);
            }
        } catch (Exception e) {
            logger.error("SendRightsStatusChangeEventMsgFass#run -> has error", e);
        } finally {
            if (lockResult) {
                redisLock.unLock(lockKey, uuid);
            }
        }
        if (result) {
            jimRedisService.setEx(cacheKey, "1", 3, TimeUnit.DAYS);
        }
        return result;
    }

    private boolean sendRightsStatusChangeMsg(Long orderId, String userPin) {
        boolean result = true;
        com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        if (Objects.isNull(diagDetailDTO) || Objects.isNull(diagDetailDTO.getDiagInfoDTO())) {
            logger.info("SendRightsStatusChangeEventMsgFass#sendRightsStatusChangeMsg -> 问诊单信息查询失败");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_SEND_MSG_ERROR, "权益私人医生权益到账提醒消息发送失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return false;
        }
        DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
        queryParam.setDoctorPin(diagDetailDTO.getDiagInfoDTO().getDoctorPin());
        queryParam.setTenantId(diagDetailDTO.getDiagInfoDTO().getTenantType());
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
        if (Objects.isNull(doctorBaseInfoClientDTO)) {
            logger.info("SendRightsStatusChangeEventMsgFass#sendRightsStatusChangeMsg -> 医生信息查询失败");
            Profiler.businessAlarm(UmpCustomKeyConstant.RIGHTS_STATUS_CHANGE_SEND_MSG_ERROR, "权益私人医生权益到账提醒消息发送失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
            return false;
        }
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("diagInfoForRightsChange", diagDetailDTO.getDiagInfoDTO());
            param.put("doctorBaseInfoClientDTO", doctorBaseInfoClientDTO);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd");
            String nowStr = simpleDateFormat.format(new Date());
            Calendar nowPlus30Days = Calendar.getInstance();
            nowPlus30Days.add(Calendar.DAY_OF_MONTH, 30);
            String nowPlus30DaysStr = simpleDateFormat.format(new Date(nowPlus30Days.getTimeInMillis()));
            param.put("rightsStatusChangeMsgNowStr", nowStr);
            param.put("rightsStatusChangeMsgNowPlus30DaysStr", nowPlus30DaysStr);
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("rights_status_change");
            sendMessageData.setEventType("rights_status_change_beneficial_private_doctor");
            sendMessageData.setParam(param);
            logger.info("SendRightsStatusChangeEventMsgFass#sendRightsStatusChangeMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("SendRightsStatusChangeEventMsgFass#sendRightsStatusChangeMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
        } catch (Throwable t) {
            logger.error("SendRightsStatusChangeEventMsgFass#sendRightsStatusChangeMsg -> 消息发送失败", t);
            result = false;
        }
        return result;
    }

}