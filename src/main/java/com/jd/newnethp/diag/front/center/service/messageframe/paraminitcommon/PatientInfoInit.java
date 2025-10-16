package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PatientInfoExpendDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.contact.PatientContactInfoDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 问诊单信息详情（含自定义扩展信息）初始化
 *
 * @author chaijin12
 * @date 2021-04-12 18:27
 */
@Service
public class PatientInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(PatientInfoInit.class);

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        PatientInfoExpendDTO patientInfoExpendDTO = new PatientInfoExpendDTO();
        patientInfoExpendDTO.setInfoComplete(false);
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("PatientInfoInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (diagInfo.getPatientId() != null) {
                logger.debug("PatientInfoInit#initData -> orderServiceRpc.getNethpDiagDetailByDiagId 入参 parentDiagId={}, userPin={}", diagInfo.getPatientId(), diagInfo.getUserPin());
                Long patientId = diagInfo.getPatientId();
                String userPin = diagInfo.getUserPin();
                IntHosPatientInfoDTO intHosPatientInfoDTO = patientHealthRecordRpc.getPatientDetailByPatientId(patientId,userPin);
                if(intHosPatientInfoDTO==null){
                    return patientInfoExpendDTO;
                }
                patientInfoExpendDTO = new PatientInfoExpendDTO(intHosPatientInfoDTO);
                patientInfoExpendDTO.setInfoComplete(false);
                Set<Integer> contactTypes = new HashSet<>();
                //1为患者紧急联系人
                contactTypes.add(1);
                List<PatientContactInfoDTO> patientContacts = patientHealthRecordRpc.queryPatientContactList(patientId,contactTypes);
                if (patientContacts != null && patientContacts.size()>0) {
                    patientInfoExpendDTO.setPatientContactInfos(patientContacts);
                    patientInfoExpendDTO.setInfoComplete(true);
                }
            }
        } catch (Exception e) {
            logger.error("ParentDiagInfoInit#initData -> has error", e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
        logger.info("ParentDiagInfoInit#initData -> parentDiagInfo={}", JsonUtil.toJSONString(patientInfoExpendDTO));
        return patientInfoExpendDTO;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_PATIENT_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_PATIENT_DATA_INIT.getKey();
    }

}
