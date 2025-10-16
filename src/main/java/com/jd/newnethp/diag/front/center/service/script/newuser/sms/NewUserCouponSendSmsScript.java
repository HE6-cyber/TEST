package com.jd.newnethp.diag.front.center.service.script.newuser.sms;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.message.MessagePlatFormExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.message.platform.trigger.dto.RequestMessage;
import com.jd.newnethp.diag.message.platform.trigger.dto.ResponseMessage;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 极速新人+定向新人发送领券短信
 * 发送规则：
 * 1、延时3天发送
 * 2、同一用户pin只能收到一次短信
 * 3、真实发送时判断用户是否IM在线，如果在线则不发送短信
 * 4、发送短信时间控制在9:00~9:30之间
 * 5、发送短信模版id为：【20371】，短信内容：”您还有{0}元的问诊券未使用，如有健康需求，在线问医生，点{1}立即咨询。拒收请回复R“
 *    其中{0}为定向券和极速券面值总价，{1}为DUCC配置的活动链接
 *
 * @author pengdeman
 */
public class NewUserCouponSendSmsScript extends SingletonScript {

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private MessagePlatFormExportRpc messagePlatFormExportRpc;
    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("userPin")) {
            logger.error("NewUserCouponSendSmsScript->userPin is null!");
            return null;
        }
        String userPin = (String) binding.getVariable("userPin");
        logger.info("NewUserCouponSendSmsScript->开始执行短信流程-》userPin={}", userPin);
        UserOperateMarkDTO readUserOperateMarkDTO = new UserOperateMarkDTO();
        readUserOperateMarkDTO.setPin(userPin);
        readUserOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        readUserOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        readUserOperateMarkDTO.setOperateType(81L);
        Boolean isReadResult = userOperateMarkExportRpc.isRead(readUserOperateMarkDTO);
        if (isReadResult) {
            logger.info("NewUserCouponSendSmsScript->该用户发送过新人券短信-》userPin={}", userPin);
            return null;
        }
        RequestMessage requestMessage = new RequestMessage();
        requestMessage.setModuleId("2403");
        requestMessage.setTriggerName("活动");
        requestMessage.setTriggerPoint("极速新人发券提醒");
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("userPin", userPin);
        requestMessage.setParam(paramMap);
        ResponseMessage responseMessage = messagePlatFormExportRpc.sendMessage(requestMessage);
        if (Objects.nonNull(responseMessage) && CollectionUtil.isNotEmpty(responseMessage.getSuccessList())) {
            UserOperateMarkDTO markUserOperateMark = new UserOperateMarkDTO();
            markUserOperateMark.setPin(userPin);
            markUserOperateMark.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            markUserOperateMark.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            markUserOperateMark.setOperateType(81L);
            userOperateMarkExportRpc.markRead(markUserOperateMark);
            logger.info("NewUserCouponSendSmsScript->发送成功-》userPin={}", userPin);
        }
        return null;
    }
}
