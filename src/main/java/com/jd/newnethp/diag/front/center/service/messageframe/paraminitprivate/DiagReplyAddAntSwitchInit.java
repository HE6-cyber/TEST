package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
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
 * diagReplyAddAntSwitch初始化
 *
 * @author chenweixu3
 * @date 2021-04-27 20:27
 */
@Service
public class DiagReplyAddAntSwitchInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyAddAntSwitchInit.class);

    // 慢病权益ducc开关
    private final String MAYI_BENEFICIAL_SWITCH = "mayi_beneficial_switch";

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String diagReplyAddAntSwitch = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyAddAntSwitchInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            logger.debug("DiagReplyAddAntSwitchInit#initData -> 上下文获取 innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
            if (null == innerBusinessData) {
                logger.debug("DiagReplyAddAntSwitchInit#initData -> 上下文中不存在innerBusinessData");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "上下文中不存在innerBusinessData");
            }
            Boolean config = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MAYI_BENEFICIAL_SWITCH, false);
            return config && BusinessSceneEnum.MA_YI_CHRONIC_DISEASE_RIGHT.getType().equals(innerBusinessData.getBusinessScene());
        } catch (DataInitException de) {
            logger.error("DiagReplyAddAntSwitchInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.warn("DiagReplyAddAntSwitchInit#initData -> has error", e);
        }
        logger.info("DiagReplyAddAntSwitchInit#initData -> diagReplyAddAntSwitch={}", diagReplyAddAntSwitch);
        return diagReplyAddAntSwitch;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYADDANTSWITCH_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYADDANTSWITCH_OF_MESSAGE_DATA_INIT.getKey();
    }

}