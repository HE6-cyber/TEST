package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;


/**
* @ClassName : OutboundPhoneNumberInit
* @Description :  外呼电话号码初始化
* @Author : ext.guoshuai5
* @Date: 2022/7/27 17:40
*/
@Service
public class OutboundPhoneNumberInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(OutboundPhoneNumberInit.class);

    private static final String OLD_PHONE  = "010 8648 4107";

    private static final String NEW_PHONE  = "950619";

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String outboundPhoneNumber = NEW_PHONE;
        try{
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            logger.debug("OutboundPhoneNumberInit#executing -> 上下文获取 diagInfo={}", JsonUtil.toJSONString(diagInfo));
            if (null == diagInfo) {
                logger.info("OutboundPhoneNumberInit#executing -> 上下文中不存在问诊单信息，OutboundPhoneNumberInit校验不通过，不发送此规则短信");
                return outboundPhoneNumber;
            }
            //灰度标
            String businessGraySign = diagInfo.getBusinessGraySign();
            if (StringUtil.isNotBlank(businessGraySign)) {
                if (!judge950(businessGraySign)) {
                    outboundPhoneNumber = OLD_PHONE;
                }
            }
        } catch (Exception e) {
            logger.error("OutboundPhoneNumberInit#executing -> has error", e);
        }
        logger.info("OutboundPhoneNumberInit#executing -> outboundPhoneNumber={}", outboundPhoneNumber);
        return outboundPhoneNumber;
    }


    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.OUTBOUND_PHONE_NUMBER_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.OUTBOUND_PHONE_NUMBER_INIT.getKey();
    }

    private boolean judge950(String businessGraySign) {
        char[] target = businessGraySign.toCharArray();
        int index = target.length - 1;
        return "1".equals(String.valueOf(target[index]));
    }
    
}