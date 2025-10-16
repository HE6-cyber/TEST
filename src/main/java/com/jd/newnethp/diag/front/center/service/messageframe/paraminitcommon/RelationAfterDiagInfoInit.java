package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 诊后报道关系初始化
 * @author songyuntong1
 * @date 2022-09-16 14:50
 */
@Service
public class RelationAfterDiagInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(RelationAfterDiagInfoInit.class);

    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        logger.info("AfterDiagRelationInit#initData -> 初始化诊后报道关系");
        String userPin = null;
        Long doctorId = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (Objects.isNull(diagInfo)) {
                logger.info("AfterDiagRelationInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            userPin = diagInfo.getUserPin();
            doctorId = diagInfo.getDoctorId();
            if (StringUtil.isNotBlank(userPin) && NumberUtil.isGreaterThanZero(doctorId)) {
                List<Map<String, Object>> maps = queryDiagAfterOrder(userPin, doctorId);
                if (CollectionUtil.isNotEmpty(maps)) {
                    logger.info("AfterDiagRelationInit#initData -> 存在诊后报道关系 userPin:{}, doctorId:{}", userPin, doctorId);
                    return Boolean.TRUE.toString();
                }
            }
        } catch (DataInitException de) {
            logger.error("AfterDiagRelationInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("AfterDiagRelationInit#initData -> has error", e);
        }
        logger.info("AfterDiagRelationInit#initData -> 不存在诊后报道关系 userPin:{},doctorId:{}", userPin, doctorId);
        return Boolean.FALSE.toString();
    }

    private List<Map<String, Object>> queryDiagAfterOrder(String patientPin, Long doctorId) {
        logger.info("AfterDiagRelationInit->queryDiagAfterOrder->patientPin={}, doctorId={}", patientPin, doctorId);
        List<Map<String, Object>> diagInfoList = null;
        try {
            diagInfoList = doctorPatientExportRpc.queryDiagAfterOrder(patientPin, doctorId);
        } catch (Exception e) {
            logger.error("AfterDiagRelationInit->queryDiagAfterOrder->error=", e);
        }
        return diagInfoList;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTOR_PATIENT_AFTER_DIAG_RELATION_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTOR_PATIENT_AFTER_DIAG_RELATION_INIT.getKey();
    }

}