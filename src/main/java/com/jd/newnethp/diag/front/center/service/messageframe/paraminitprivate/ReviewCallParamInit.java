package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 复诊提醒参数
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class ReviewCallParamInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(ReviewCallParamInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> param= sendMessageData.getParam();
            return param.get(MessageConstants.MSG_PARAM_REVIEW_CALL);
        } catch (Exception de) {
            logger.error("ReviewCallParamInit#initData -> has error", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.REVIEW_CALL_PARAM_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.REVIEW_CALL_PARAM_INIT.getKey();
    }

}