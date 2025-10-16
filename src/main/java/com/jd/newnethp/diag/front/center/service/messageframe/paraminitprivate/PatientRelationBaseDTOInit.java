package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.in.diag.export.im.ImMessageExport;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * patientRelationBaseDTO初始化
 *
 * @author chenweixu3
 * @date 2021-06-16 16:27
 */
@Service
public class PatientRelationBaseDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(PatientRelationBaseDTOInit.class);

    @Autowired
    private ImMessageExport imMessageExport;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        PatientRelationBaseDTO patientRelationBaseDTO = null;
        try {
            NewnethpFamilyDoctorFirstOrderDTO familyDoctorFirstOrderDTO = (NewnethpFamilyDoctorFirstOrderDTO) messageDataMap.get(MessageDataInitEnum.PRI_FAMILYDOCTORFIRSTORDERDTO_OF_MESSAGE_DATA_INIT.getKey());
            if (Objects.nonNull(familyDoctorFirstOrderDTO)) {
                patientRelationBaseDTO = getPatientRelationBaseDTO(familyDoctorFirstOrderDTO.getSid());
            }
        } catch (DataInitException de) {
            logger.error("PatientRelationBaseDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("PatientRelationBaseDTOInit#initData -> has error", e);
        }
        logger.info("PatientRelationBaseDTOInit#initData -> patientRelationBaseDTO={}", JsonUtil.toJSONString(patientRelationBaseDTO));
        return patientRelationBaseDTO;
    }

    public PatientRelationBaseDTO getPatientRelationBaseDTO(String sid) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.PatientRelationBaseDTOInit.getPatientRelationBaseDTO");
        logger.debug("PatientRelationBaseDTOInit#getPatientRelationBaseDTO -> sid={}", sid);
        Result<PatientRelationBaseDTO> jsfResult = null;
        try {
            jsfResult = imMessageExport.getPatientRelationBysid(sid);
            logger.debug("PatientRelationBaseDTOInit#getPatientRelationBaseDTO -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("PatientRelationBaseDTOInit#getPatientRelationBaseDTO -> cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.newnethp.in.diag.export.im.ImMessageExport.getPatientRelationBysid error, success return, not expect result.");
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_PATIENTRELATIONBASEDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_PATIENTRELATIONBASEDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}