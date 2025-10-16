package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.service.DiagOrderDataService;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单，是否购药，依赖问诊单id
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class WhetherPurchaseDrugInit implements MessageDataInit {

    /**
     * 问诊单查询
     */
    @Autowired
    private DiagOrderDataService diagOrderDataService;
    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(WhetherPurchaseDrugInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Object diagId=sendMessageData.getParam().get(MessageConstants.MSG_PARAM_DIAG_ID);
            return diagOrderDataService.whetherPurchaseDrug(Long.valueOf(diagId.toString()));
        } catch (Exception de) {
            logger.error("WhetherPurchaseDrugInit#initData -> has error", de);
        }
        return false;

    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.WHETHER_PURCHASE_DRUG_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.WHETHER_PURCHASE_DRUG_INIT.getKey();
    }

}