package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.diag.core.export.im.dto.DoctorDiagImButtonInfoDTO;
import com.jd.nethp.doctor.diag.core.export.im.param.CheckDoctorDiagImButtonParam;
import com.jd.nethp.doctor.diag.core.export.im.service.DoctorDiagImExtendExport;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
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
 * 便捷复诊2期-A单消息发送规则
 * @author 张凯
 */
@Component("convenientFollowUpMsgSendRule")
public class ConvenientFollowUpMsgSendRule extends AbstractSendMsgRule{

    private final static Logger logger = LoggerFactory.getLogger(ConvenientFollowUpMsgSendRule.class);

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorDiagImExtendExport doctorDiagImExtendExport;

    /**
     * doctor  医生在医生端白名单
     */
    public static final Integer DOCTOR_ARE_ON_THE_WHITELIST_ON_THE_DOCTOR_END = 1;


    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (messageDataMap == null) {
            logger.warn("convenientFollowUpMsgSendRule#executing -> 订单信息为空，convenientFollowUpMsgSendRule，不发送此规则消息");
            return false;
        }
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
        logger.debug("ConvenientFollowUpMsgSendRule#executing -> 上下文获取 diagInfoTransferDTO={}", JsonUtil.toJSONString(diagInfoTransferDTO));
        if (Objects.isNull(diagInfoTransferDTO)) {
            logger.error("ConvenientFollowUpMsgSendRule#executing -> 上下文中不存在问诊单信息，diagInfoTransferDTO，不发送此规则消息");
            return false;
        }
        DoctorOpenServiceClientDTO doctorOpenServiceClientDTO = (DoctorOpenServiceClientDTO) messageDataMap.get(MessageDataInitEnum.PRI_DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_INIT.getKey());
        logger.debug("ConvenientFollowUpMsgSendRule#executing -> 上下文获取 doctorOpenServiceClientDTO={}", JsonUtil.toJSONString(diagInfoTransferDTO));
        if (Objects.isNull(doctorOpenServiceClientDTO)) {
            logger.error("ConvenientFollowUpMsgSendRule#executing -> 上下文中不存在问诊单信息，doctorOpenServiceClientDTO，不发送此规则消息");
            return false;
        }
        return this.timeCheck(diagInfoTransferDTO) &&
               this.doctorServiceCheck(doctorOpenServiceClientDTO) &&
               this.doctorCheck(diagInfoTransferDTO);
    }

    /**
     * 医生反向白名单
     * @param diagInfoTransferDTO
     * @return
     */
    private boolean doctorCheck(DiagInfoTransferDTO diagInfoTransferDTO){
        CheckDoctorDiagImButtonParam checkDoctorDiagImButtonParam = new CheckDoctorDiagImButtonParam();
        checkDoctorDiagImButtonParam.setDoctorPin(diagInfoTransferDTO.getDoctorPin());
        checkDoctorDiagImButtonParam.setDiagId(diagInfoTransferDTO.getPlatformDiagId());
        checkDoctorDiagImButtonParam.setButtonId("remindReturnDiagButton");
        try{
            logger.info("ConvenientFollowUpMsgSendRule -> doctorCheck, checkDoctorDiagImButtonParam={}", JSON.toJSONString(checkDoctorDiagImButtonParam));
            JsfResult<DoctorDiagImButtonInfoDTO> doctorDiagImButtonInfoDTOJsfResult = doctorDiagImExtendExport.checkDoctorDiagImButton(checkDoctorDiagImButtonParam);
            logger.info("ConvenientFollowUpMsgSendRule -> doctorCheck, doctorDiagImButtonInfoDTOJsfResult={}", JSON.toJSONString(doctorDiagImButtonInfoDTOJsfResult));
            if(Objects.nonNull(doctorDiagImButtonInfoDTOJsfResult) && doctorDiagImButtonInfoDTOJsfResult.isSuccess()){
                DoctorDiagImButtonInfoDTO data = doctorDiagImButtonInfoDTOJsfResult.getData();
                if (Objects.nonNull(data)){
                    // 医生pin在医生端白名单的，则在这取反
                    return !DOCTOR_ARE_ON_THE_WHITELIST_ON_THE_DOCTOR_END.equals(data.getButtonStatus());
                }
            }

        }catch (Throwable t){
            logger.error("ConvenientFollowUpMsgSendRule -> doctorCheck error", t);
        }
        return true;
    }

    /**
     * 时间校验
     */
    private boolean timeCheck(DiagInfoTransferDTO diagInfoTransferDTO){
        // 持续时长
        Integer diagLimitTimes = diagInfoTransferDTO.getDiagLimitTimes();
        // 预约时间
        Date appointmentTime = diagInfoTransferDTO.getAppointmentTime();
        // 问诊开始时间
        Date diagnoseStartTime = diagInfoTransferDTO.getDiagnoseStartTime();
        if (Objects.isNull(diagLimitTimes)) {
            logger.debug("ConvenientFollowUpMsgSendRule#timeCheck -> diagLimitTimes is null, return false");
            return false;
        }
        Date startTime = diagnoseStartTime;
        // 电话的和视频的要计算预约时间
        if (Objects.equals(DiagTypeEnum.PHONE.getId(), diagInfoTransferDTO.getDiagType())
                || Objects.equals(DiagTypeEnum.VIDEO.getId(), diagInfoTransferDTO.getDiagType())
        ) {
            if (Objects.isNull(appointmentTime)) {
                logger.debug("ConvenientFollowUpMsgSendRule#timeCheck -> appointmentTime is null, return false");
                return false;
            }
            if (appointmentTime.getTime() > diagnoseStartTime.getTime()) {
                startTime = appointmentTime;
            }
        }
        // 用问诊开始时间+持续时长 算出来最终结束的时间
        Date endTime = DateUtil.addMinutes(startTime, diagLimitTimes);
        // 用最终结束的时间减去当当前时间,看是否大于10分钟
        Date now = new Date();
        long subTimeNanoseconds = endTime.getTime() - now.getTime();
        long subTimeSecond = subTimeNanoseconds / 1000L;
        String sendTime = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_UP_SEND_TIME, "600");
        boolean timeCheck = subTimeSecond >= Long.parseLong(sendTime);
        logger.debug("ConvenientFollowUpMsgSendRule#timeCheck -> timeCheck={}", timeCheck);
        return timeCheck;
    }

    /**
     * 医生是否开通便捷复诊服务
     */
    private boolean doctorServiceCheck(DoctorOpenServiceClientDTO doctorOpenServiceClientDTO) {
        boolean doctorServiceCheck = Objects.equals(DiagOrderConstants.SERVICE_ON_SELL_STATUS, doctorOpenServiceClientDTO.getOnSellStatus());
        logger.debug("ConvenientFollowUpMsgSendRule#doctorServiceCheck -> doctorServiceCheck={}", doctorServiceCheck);
        return doctorServiceCheck;
    }

}