package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * businessData初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class BusinessDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(BusinessDataInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        JSONObject businessData = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("BusinessDataInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            businessData = JsonUtil.parseObject(diagInfo.getBusinessData());
        } catch (DataInitException de) {
            logger.error("BusinessDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("BusinessDataInit#initData -> has error", e);
        }
        logger.info("BusinessDataInit#initData -> businessData={}", JsonUtil.toJSONString(businessData));
        return businessData;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey();
    }

}