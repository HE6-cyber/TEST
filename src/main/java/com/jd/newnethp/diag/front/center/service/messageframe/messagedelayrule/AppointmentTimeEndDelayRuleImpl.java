package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
* @ClassName : AppointmentTimeEndDelayRuleImpl
* @Description :预约时间结束延迟参数
* @Author : lihongdou3
* @Date: 2023/9/6 16:24
*/
@Component("appointmentTimeEndDelayRule")
public class AppointmentTimeEndDelayRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(AppointmentTimeEndDelayRuleImpl.class);

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeEndDelayRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        try {
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO diagInfoDTO = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (diagInfoDTO != null) {
                Date appointmentTime = diagInfoDTO.getAppointmentTime();
                if (appointmentTime != null) {
                    Integer telephoneServiceLength = null;
                    logger.info("AppointmentTimeEndDelayRuleImpl.inner:{},appointTime:{}",diagInfoDTO.getInnerBusinessData(),diagInfoDTO.getAppointmentTime());
                    InnerBusinessData innerBusinessData = diagInfoDTO.getInnerBusinessData() != null ? JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class) : null;
                    if(Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getTelephoneServiceLength())){
                        telephoneServiceLength = innerBusinessData.getTelephoneServiceLength();
                    }else {
                        telephoneServiceLength = 900;
                    }
                    long now = System.currentTimeMillis();
                    result = (appointmentTime.getTime() + telephoneServiceLength * 1000 - now) / 1000;
                }

            } else {
                logger.error("AppointmentTimeEndDelayRuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
        } catch (Exception e) {
            logger.error("AppointmentTimeEndDelayRuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("AppointmentTimeEndDelayRuleImpl#executeRule -> result:{}", result);
        return result;
    }

}