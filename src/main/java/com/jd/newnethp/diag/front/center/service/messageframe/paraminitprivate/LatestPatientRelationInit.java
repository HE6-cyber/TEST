package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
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
 * LatestSidInit,获取最近医患关系
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class LatestPatientRelationInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(LatestPatientRelationInit.class);
    /**
     * 会话查询
     */
    @Autowired
    private ReportExportRpc reportExportRpc;

    /**
     * 会话查询
     */
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.error("LatestPatientRelationInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String latestSid = reportExportRpc.getLatestSid(diagInfo.getDoctorPin(),diagInfo.getPatientId());
            PatientRelationBaseDTO patientRelationBaseDTO=imMessageExportRpc.getPatientRelationBysid(latestSid);
            return patientRelationBaseDTO;
        } catch (Exception de) {
            logger.error("LatestPatientRelationInit#initData -> has error", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.LATEST_PATIENT_RELATION_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.LATEST_PATIENT_RELATION_INIT.getKey();
    }

}