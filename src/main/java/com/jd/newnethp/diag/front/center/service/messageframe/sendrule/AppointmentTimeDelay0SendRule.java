package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
* @ClassName : AppointmentTimeDelay0SendRule 
* @Description :  预约时间延时规则
* @Author : ext.guoshuai5
* @Date: 2022/9/26 18:19 
*/
@Component("appointmentTimeDelaySendRule")
public class AppointmentTimeDelay0SendRule extends AbstractSendMsgRule {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private static final long ONE_MINUTES_IN_MILLISECOND = 60 * 1000L;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    /**
     * 判断是否在预约时间一分钟之内开关 ducc
     */
    private final static String CHECK_APPOINTMENT_TIME_ONE_MINUTES_SWITCH = "check_appointment_time_one_minutes_switch";

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        logger.info("AppointmentTimeDelay0SendRule#executing -> 进入系统发起视频来电规则, sendMessageData:{}", JsonUtil.toJSONString(sendMessageData));
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeDelay0SendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        if (diagInfoTransferDTO == null) {
            logger.error("AppointmentTimeDelay0SendRule#executing -> 上下文中不存在问诊单信息，NPSLastTenMinutesSendRule校验不通过，不发送此规则短信");
            return false;
        }
        DiagQueryParam param = new DiagQueryParam();
        param.setDiagId(diagInfoTransferDTO.getPlatformDiagId());
        DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
        if (nethpDiagInfoByDiagId == null) {
            logger.error("AppointmentTimeDelay0SendRule#executing -> 问诊单信息为空, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断订单是否是问诊中
        if (!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfoByDiagId.getDiagnoseStatus())) {
            logger.info("AppointmentTimeDelay0SendRule#executing -> 问诊单已不是问诊中状态, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断订单是否取消
        if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(nethpDiagInfoByDiagId.getCancelStatus()) || CancelStatusEnum.CANCELED.getCancelStatus().equals(nethpDiagInfoByDiagId.getCancelStatus())) {
            logger.info("AppointmentTimeDelay0SendRule#executing -> 问诊单取消, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 获取快照预约时间，和（查询最新订单数据）的预约时间，如果不一致，则不发送
        Date snapshotAppointmentTime = diagInfoTransferDTO.getAppointmentTime();
        Date newestAppointmentTime = nethpDiagInfoByDiagId.getAppointmentTime();
        if (Objects.isNull(snapshotAppointmentTime) || Objects.isNull(newestAppointmentTime)) {
            logger.info("AppointmentTimeDelay0SendRule#executing -> , 预约时间为空, 放弃本次发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        logger.info("AppointmentTimeDelay0SendRule#executing -> snapshotAppointmentTime={}, newestAppointmentTime={}", snapshotAppointmentTime, newestAppointmentTime);
        if (snapshotAppointmentTime.getTime() != newestAppointmentTime.getTime()) {
            logger.info("AppointmentTimeDelay0SendRule#executing -> , 新旧预约时间不一致, 放弃本次发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断当前发送时间是否大于最新预约时间，大于一分钟则不发送
        if (System.currentTimeMillis() - newestAppointmentTime.getTime() > ONE_MINUTES_IN_MILLISECOND) {
            logger.info("AppointmentTimeDelay0SendRule#executing -> , 系统当前时间大于最新预约时间超过一分钟, 则不发送该消息, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, CHECK_APPOINTMENT_TIME_ONE_MINUTES_SWITCH, false);
        logger.info("AppointmentTimeDelay0SendRule#executing -> booleanConfig={}", JsonUtil.toJSONString(booleanConfig));
        if (booleanConfig) {
            long timeDifference = System.currentTimeMillis() - newestAppointmentTime.getTime();
            if (timeDifference >= ONE_MINUTES_IN_MILLISECOND || timeDifference <= -ONE_MINUTES_IN_MILLISECOND) {
                logger.info("AppointmentTimeDelay0SendRule#executing -> , 系统当前时间大于最新预约时间超过一分钟或者小于最新预约时间超过一分钟, 则不发送该消息, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
                return false;
            }
        }
        logger.info("AppointmentTimeDelay0SendRule#executing -> 校验通过, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
        return true;
    }

}