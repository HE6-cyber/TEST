package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;


/**
 * diagReplyFastDiagMsgSysMsgPatientFirst初始化
 *
 * @author chenweixu3
 * @date 2021-04-23 18:27
 */
@Service
public class DiagReplyFastDiagMsgSysMsgPatientFirstInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyFastDiagMsgSysMsgPatientFirstInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String diagReplyFastDiagMsgSysMsgPatientFirst = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyFastDiagMsgSysMsgPatientFirstInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_TRANSFERAPPLY_OF_MESSAGE_DATA_INIT.getKey());
            if (null == innerBusinessData) {
                logger.debug("DiagReplyFastDiagMsgSysMsgPatientFirstInit#initData -> 上下文中不存在innerBusinessData");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "上下文中不存在innerBusinessData");
            }
            if (BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(innerBusinessData.getBusinessScene())) {
                diagReplyFastDiagMsgSysMsgPatientFirst = diagInfo.getDoctorName() + "营养师领取了您的问题，开始向营养师提问吧";
            } else if (Integer.valueOf(99).equals(innerBusinessData.getBusinessScene()) && DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId().equals(diagInfo.getDiagType())) {
                diagReplyFastDiagMsgSysMsgPatientFirst = "您好，我是京东大药房中药房执业药师，很高兴为您服务！您的抓药需求我已收到，请稍等，我正在详细查看您的处方。";
            } else {
                diagReplyFastDiagMsgSysMsgPatientFirst = diagInfo.getDoctorName() + "医生领取了您的问题，开始向医生提问吧";
            }
        } catch (DataInitException de) {
            logger.error("DiagReplyFastDiagMsgSysMsgPatientFirstInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyFastDiagMsgSysMsgPatientFirstInit#initData -> has error", e);
        }
        logger.info("DiagReplyFastDiagMsgSysMsgPatientFirstInit#initData -> diagReplyFastDiagMsgSysMsgPatientFirst={}", diagReplyFastDiagMsgSysMsgPatientFirst);
        return diagReplyFastDiagMsgSysMsgPatientFirst;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGSYSMSGPATIENTFIRST_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGSYSMSGPATIENTFIRST_OF_MESSAGE_DATA_INIT.getKey();
    }

}