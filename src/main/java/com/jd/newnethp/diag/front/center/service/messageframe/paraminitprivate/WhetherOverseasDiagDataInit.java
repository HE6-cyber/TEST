package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.CustomerTagEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * WhetherOverseasDiagDataInit初始化
 *
 * @author chenweixu3
 * @date 2021-09-16 11:21
 */
@Service
public class WhetherOverseasDiagDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(WhetherOverseasDiagDataInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Boolean whetherOverseasDiag = false;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("WhetherOverseasDiagDataInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessData = diagInfo.getInnerBusinessDataObj();
            if (innerBusinessData != null && innerBusinessData.getCustomerTags() != null && innerBusinessData.getCustomerTags().contains(CustomerTagEnum.OVERSEA.getTagType())) {
                whetherOverseasDiag = true;
            }
        } catch (DataInitException de) {
            logger.error("WhetherOverseasDiagDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("WhetherOverseasDiagDataInit#initData -> has error", e);
        }
        logger.info("WhetherOverseasDiagDataInit#initData -> whetherOverseasDiag={}", whetherOverseasDiag);
        return whetherOverseasDiag;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_WHETHEROVERSEASDIAG_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_WHETHEROVERSEASDIAG_DATA_INIT.getKey();
    }

}