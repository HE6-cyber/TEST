package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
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
 * diagReplyFastDiagMsgGykf2PhaseImFiltered初始化
 *
 * @author chenweixu3
 * @date 2021-04-25 18:27
 */
@Service
public class DiagReplyFastDiagMsgGykf2PhaseImFilteredInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyFastDiagMsgGykf2PhaseImFilteredInit.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String diagReplyFastDiagMsgGykf2PhaseImFiltered = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyFastDiagMsgGykf2PhaseImFilteredInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            diagReplyFastDiagMsgGykf2PhaseImFiltered = Boolean.toString(diagInfo.getReceptionDocJobType() == 2 || isFiltered(diagInfo.getUserPin(), "gykf2PhaseImFunOpen"));
        } catch (DataInitException de) {
            logger.error("DiagReplyFastDiagMsgGykf2PhaseImFilteredInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyFastDiagMsgGykf2PhaseImFilteredInit#initData -> has error", e);
        }
        logger.info("DiagReplyFastDiagMsgGykf2PhaseImFilteredInit#initData -> diagReplyFastDiagMsgGykf2PhaseImFiltered={}", diagReplyFastDiagMsgGykf2PhaseImFiltered);
        return diagReplyFastDiagMsgGykf2PhaseImFiltered;
    }

    /**
     * Method filter
     * 是否被限流 0： 100%被限制
     *
     * @param keyword   of type String
     * @param configKey of type String
     *
     * @return boolean true 被限流  false 未被限流
     */
    private boolean isFiltered(String keyword, String configKey) {
        int last = getLastHashValue(keyword, 4);
        // 配置的值 0 一直返回true
        Integer config = duccUtil.getIntegerConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, configKey, Integer.MAX_VALUE);
        logger.info("DiagReplyFastDiagMsgGykf2PhaseImFilteredInit#isFiltered -> filter, keyword={}, last={}, config={}, result={}", keyword, last, config, last > config);
        return last > config;
    }

    /**
     * Method getLastHashValue
     *
     * @param userPin of type String
     *
     * @return int
     */
    private int getLastHashValue(String userPin, int lastLen) {
        Integer hashCode = userPin.hashCode();
        String string = hashCode.toString();
        int length = string.length();
        if (length > lastLen) {
            // 截取后lastLen位
            String value = string.substring(length - lastLen, length);
            return Integer.parseInt(value);
        } else {
            return hashCode;
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGGYKF2PHASEIMFILTERED_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGGYKF2PHASEIMFILTERED_OF_MESSAGE_DATA_INIT.getKey();
    }

}