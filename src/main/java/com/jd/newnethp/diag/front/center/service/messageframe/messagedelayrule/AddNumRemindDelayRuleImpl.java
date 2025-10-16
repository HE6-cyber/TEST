package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Objects;

/**
* @ClassName : AppointmentTimeDelay0RuleImpl
* @Description :系统或医生发起视频来电--公众号订阅消息--{0}{1}向您发起视频呼叫
* @Author : ext.guoshuai5
* @Date: 2022/9/26 15:47
*/
@Component("addNumRemindDelayRule")
public class AddNumRemindDelayRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(AddNumRemindDelayRuleImpl.class);

    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private AutoUmpUtil autoUmpUtil;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AddNumRemindDelayRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        Long diagId = null;
        try {
            diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (Objects.nonNull(nethpDiagInfoByDiagId) && Objects.nonNull(nethpDiagInfoByDiagId.getAppointmentTime())) {
                long currentTime = System.currentTimeMillis();
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(nethpDiagInfoByDiagId.getAppointmentTime());
                calendar.add(Calendar.DATE, -1);
                result = Integer.parseInt((calendar.getTimeInMillis() - currentTime) / 1000 + "");
                if (result < 30) {
                    result = 30;
                }
            } else {
                logger.error("AddNumRemindDelayRuleImpl#executeRule -> 问诊单查询失败 diagId={}, 延时设置为-1", diagId);
            }
        } catch (Exception e) {
            logger.error("AddNumRemindDelayRuleImpl#executeRule -> has error!，延时设置为-1", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.FRONT_MESSAGE_FRAME_PROCESS_ERROR, "diagId=" + diagId + ",addNumRemindDelayRule执行异常");
        }
        logger.info("AddNumRemindDelayRuleImpl#executeRule -> result:{}", result);
        return result;
    }

}