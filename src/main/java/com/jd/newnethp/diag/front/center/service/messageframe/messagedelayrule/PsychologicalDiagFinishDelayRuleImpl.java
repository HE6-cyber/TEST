package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.Random;

/**
 * 用户召回延迟消息
 *
 * @author anyongcong
 * @date 2023-07-21 20:17
 */
@Component("psychologicalDiagFinishDelayRule")
public class PsychologicalDiagFinishDelayRuleImpl implements MessageDelayRuleService {

    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(PsychologicalDiagFinishDelayRuleImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    /**
     * 延迟规则
     * 问诊单完成x日之后
     * 如果发送的时间为晚上11点-7点，自动挪到早上7点进行发送
     * @param sendMessageData
     * @param messageConfig
     * @return
     */
    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeDelayRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        try {
            // 如果当前时间为当天的7点~23点之间，延迟x天发送，否则延迟到第x+1的7点随机分钟发送
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO diagInfoDTO = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (diagInfoDTO == null) {
                logger.error("PsychologicalDiagFinishDelayRuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
            Date now = new Date();
            //ducc配置延迟时间，单位是秒
            Integer delaySeconds = duccUtil.getIntegerConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.PSYCHOLOGICAL_DIAG_FINISH_DELAY_TIME, 86400);
            if (delaySeconds == 0){
                return result;
            }
            int delayDay = delaySeconds / 24 / 60 / 60;
            if (this.getHour() >= 7 && this.getHour() < 23) {
                result = (DateUtil.addSeconds(diagInfoDTO.getDiagnoseEndTime(), delaySeconds).getTime() - now.getTime())/1000;
            } else if (this.getHour() < 7){
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DAY_OF_MONTH, delayDay);
                cal.set(Calendar.HOUR_OF_DAY, 7);
                cal.set(Calendar.MINUTE, getRandomMS());
                cal.set(Calendar.SECOND, getRandomMS());
                result = (cal.getTimeInMillis() - now.getTime()) / 1000;
            } else if (this.getHour() >= 23) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DAY_OF_MONTH, delayDay + 1);
                cal.set(Calendar.HOUR_OF_DAY, 7);
                cal.set(Calendar.MINUTE, getRandomMS());
                cal.set(Calendar.SECOND, getRandomMS());
                result = (cal.getTimeInMillis() - now.getTime()) / 1000;
            }
        }catch (Exception e) {
            logger.error("PsychologicalDiagFinishDelayRuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("PsychologicalDiagFinishDelayRuleImpl#executeRule -> result:{}", result);
        return result;
    }

    private static int getRandomMS() {
        int max = 59;
        int min = 0;
        Random r = new Random();
        return r.nextInt(max - min + 1) + min;
    }

    private Integer getHour() {
        return Integer.valueOf(DateUtil.formatDate(new Date(), "HH"));
    }
}
