package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.InDiagMobileExportRpc;
import com.jd.newnethp.in.diag.export.media.dto.AppointmentChangeRecordDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * @ClassName : OldAppointmentTimeInit
 * @Description :旧的预约时间初始化
 * @Author : ext.guoshuai5
 * @Date: 2022/7/12 15:05
 */
@Service
public class OldAppointmentTimeInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(OldAppointmentTimeInit.class);

    @Autowired
    private InDiagMobileExportRpc inDiagMobileExportRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            // 获取问诊单事件上的原始预约时间
            try {
                Map<String, Object> param = sendMessageData.getParam();
                logger.info("OldAppointmentTimeInit#initData -> param:{}", JSONObject.toJSONString(param));
                NethpDiagEventParam nethpDiagEventParam = (NethpDiagEventParam) param.get("diagEventParam");
                if (null == nethpDiagEventParam) {
                    logger.debug("OldAppointmentTimeInit#initData -> 上下文中不存在NethpDiagEventParam信息");
                    throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
                }
                String passParam = nethpDiagEventParam.getPassParam();
                if (StringUtil.isBlank(passParam)) {
                    logger.debug("OldAppointmentTimeInit#initData -> 不存在passParam信息");
                    throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
                }
                JSONObject jsonObject = JsonUtil.parseObject(passParam);
                Object oldAppointmentTimeObj = jsonObject.get("oldAppointmentTime");
                if (null == oldAppointmentTimeObj) {
                    logger.debug("OldAppointmentTimeInit#initData -> passParam中不存在oldAppointmentTime信息");
                    throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
                } else {
                    String oldAppointmentTimeStr = oldAppointmentTimeObj + "";
                    Date date = new Date(Long.parseLong(oldAppointmentTimeStr));
                    DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String format = formatter.format(date);
                    String oldAppointmentTimeStrFormat = FrontDateUtil.localDateTimeFormat(FrontDateUtil.formatToLocalDateTime(format));
                    logger.info("OldAppointmentTimeInit#initData -> oldAppointmentTimeStrFormat:{}", JSONObject.toJSONString(oldAppointmentTimeStrFormat));
                    return oldAppointmentTimeStrFormat;
                }
            } catch (Exception e) {
                logger.info("OldAppointmentTimeInit#initData -> 获取问诊单事件上的原始预约时间 has error", e);
            }
            // 兜底：问诊单事件无法获取元素预约时间，调用诊中接口查询
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("OldAppointmentTimeInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            List<AppointmentChangeRecordDTO> appointmentChangeRecordDTOS = inDiagMobileExportRpc.queryAppointTimeRecordList(diagInfo.getPlatformDiagId());
            if (CollectionUtil.isNotEmpty(appointmentChangeRecordDTOS)) {
                Optional<AppointmentChangeRecordDTO> max = appointmentChangeRecordDTOS.stream().max(Comparator.comparing(AppointmentChangeRecordDTO::getCreated));
                if (max.isPresent()) {
                    Date oldAppointmentTime = max.get().getOldAppointmentTime();
                    String oldAppointmentTimeStr = FrontDateUtil.localDateTimeFormat(FrontDateUtil.dateToLocalDateTime(oldAppointmentTime));
                    logger.info("OldAppointmentTimeInit#initData -> oldAppointmentTimeStrFormat:{}", JSONObject.toJSONString(oldAppointmentTimeStr));
                    return oldAppointmentTimeStr;
                }
            }
        } catch (Exception e) {
            logger.info("OldAppointmentTimeInit#initData -> 问诊单事件无法获取元素预约时间，调用诊中接口查询 has error", e);
        }
        logger.info("OldAppointmentTimeInit#initData -> oldAppointmentTimeStrFormat:{}", "null");
        return null;
    }


    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.OLD_APPOINTMENT_TIME_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.OLD_APPOINTMENT_TIME_INIT.getKey();
    }

}