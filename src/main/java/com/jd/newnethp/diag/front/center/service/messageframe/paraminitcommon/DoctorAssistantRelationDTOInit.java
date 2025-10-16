package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.pop.nethp.base.export.dto.DoctorAssistantRelationDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * doctorAssistantRelationDTOS初始化
 *
 * @author chenweixu3
 * @date 2021-08-12 12:30
 */
@Service
public class DoctorAssistantRelationDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorAssistantRelationDTOInit.class);

    @Autowired
    private DoctorTeamService doctorTeamService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DoctorAssistantRelationDTO[] doctorAssistantRelationDTOS = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DoctorAssistantRelationDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (!StringUtils.isEmpty(diagInfo.getDoctorPin())) {
                List<DoctorAssistantRelationDTO> doctorAssistantRelationDTOList = doctorTeamService.queryAssistantDoctorByPin(diagInfo.getDoctorPin(), true);
                if (!CollectionUtils.isEmpty(doctorAssistantRelationDTOList)) {
                    doctorAssistantRelationDTOS = doctorAssistantRelationDTOList.toArray(new DoctorAssistantRelationDTO[0]);
                } else {
                    logger.debug("DoctorAssistantRelationDTOInit#initData -> queryAssistantDoctorByPin is empty");
                }
            }
        } catch (DataInitException de) {
            logger.error("DoctorAssistantRelationDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DoctorAssistantRelationDTOInit#initData -> has error", e);
        }
        logger.info("DoctorAssistantRelationDTOInit#initData -> doctorAssistantRelationDTOS={}", Arrays.toString(doctorAssistantRelationDTOS));
        return doctorAssistantRelationDTOS;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORASSISTANTRELATIONDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORASSISTANTRELATIONDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}