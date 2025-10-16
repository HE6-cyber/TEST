package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.media.diag.export.media.enums.BusinessTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
* @ClassName : AppointmentTimeCallRecordSendRule 
* @Description :  预约时间呼叫记录规则
* @Author : ext.guoshuai5
* @Date: 2023/5/22 10:32 
*/
@Component("appointmentTimeCallRecordSendRule")
public class AppointmentTimeCallRecordSendRule extends AbstractSendMsgRule {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final long TWELVE_MINUTES_IN_MILLISECOND = 12 * 60 * 1000L;

    /**
     * 通话时长判断节点
     */
    private static final Integer TIME_LIMIT = 120;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private RecordExportRpc recordExportRpc;

    @Override
    public Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeCallRecordSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        if (diagInfoTransferDTO == null) {
            logger.error("AppointmentTimeCallRecordSendRule#executing -> 上下文中不存在问诊单信息，NPSLastTenMinutesSendRule校验不通过，不发送此规则短信");
            return false;
        }
        logger.info("AppointmentTimeCallRecordSendRule#executing -> sendRule开始处理, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
        DiagQueryParam param = new DiagQueryParam();
        param.setDiagId(diagInfoTransferDTO.getPlatformDiagId());
        DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
        if (nethpDiagInfoByDiagId == null) {
            logger.error("AppointmentTimeCallRecordSendRule#executing -> 问诊单信息为空, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断订单是否是问诊中
        if (!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfoByDiagId.getDiagnoseStatus())) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> 问诊单已不是问诊中状态, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断订单是否取消
        if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(nethpDiagInfoByDiagId.getCancelStatus()) || CancelStatusEnum.CANCELED.getCancelStatus().equals(nethpDiagInfoByDiagId.getCancelStatus())) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> 问诊单取消, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 获取快照预约时间，和（查询最新订单数据）的预约时间，如果不一致，则不发送
        Date snapshotAppointmentTime = diagInfoTransferDTO.getAppointmentTime();
        Date newestAppointmentTime = nethpDiagInfoByDiagId.getAppointmentTime();
        if (Objects.isNull(snapshotAppointmentTime) || Objects.isNull(newestAppointmentTime)) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> , 预约时间为空, 放弃本次发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        logger.info("AppointmentTimeCallRecordSendRule#executing -> snapshotAppointmentTime={}, newestAppointmentTime={}", snapshotAppointmentTime, newestAppointmentTime);
        if (snapshotAppointmentTime.getTime() != newestAppointmentTime.getTime()) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> , 新旧预约时间不一致, 放弃本次发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断当前发送时间是否大于最新预约时间，大于则不发送（已经过了预约时间，再发送前10分钟提醒，影响用户体验）
        if (System.currentTimeMillis() > newestAppointmentTime.getTime()) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> , 系统当前时间大于最新预约时间, 则不发送该消息, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        // 判断当前发送时间是否小于最新预约时间超过12分钟（短信内容是前10分钟，过早提醒，影响用户体验）
        if (newestAppointmentTime.getTime() - System.currentTimeMillis() > TWELVE_MINUTES_IN_MILLISECOND) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> 系统当前时间早于预约时间超过12分钟, 则不发送该消息, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        //判断是否有有效呼叫记录
        boolean checkCallRecordBoolean = checkCallRecord(diagInfoTransferDTO);
        logger.info("AppointmentTimeCallRecordSendRule#executing -> 判断是否有有效呼叫记录, diagId={}, checkCallRecordBoolean={}", diagInfoTransferDTO.getPlatformDiagId(), checkCallRecordBoolean);
        if (checkCallRecordBoolean) {
            logger.info("AppointmentTimeCallRecordSendRule#executing -> 有有效呼叫记录,不发送, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
            return false;
        }
        logger.info("AppointmentTimeCallRecordSendRule#executing -> 校验通过, diagId={}", diagInfoTransferDTO.getPlatformDiagId());
        return true;
    }


    /**
     * 判断是否有有效呼叫记录
     * @param diagInfoTransferDTO
     * @return
     */
    private boolean checkCallRecord(DiagInfoTransferDTO diagInfoTransferDTO) {
        logger.info("AppointmentTimeCallRecordSendRule#executeRule -> businessId={}, businessType={}", diagInfoTransferDTO.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
        List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = recordExportRpc.queryRecordSumByBusIdAndType(diagInfoTransferDTO.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
        logger.info("AppointmentTimeCallRecordSendRule#executeRule -> meetingCallRecordSumDTOS={}", JsonUtil.toJSONString(meetingCallRecordSumDTOS));
        if (!CollectionUtils.isEmpty(meetingCallRecordSumDTOS)) {
            for (MeetingCallRecordSumDTO item : meetingCallRecordSumDTOS) {
                if (item.getTalkedTime() != null && item.getTalkedTime() > TIME_LIMIT) {
                    return true;
                }
            }
        }
        return false;
    }
}