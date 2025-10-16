package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * DoctorInfoSearchInit
 *
 * @author niutieliang
 * @date 2022-07-06 19:43
 */
@Service
public class DoctorInfoSearchInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorInfoSearchInit.class);

    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            ChatMessage chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
            String doctorPin;
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.OFFLINE_REMIND_QUERY_DOCTOR_SWITCH, true) &&
                    Objects.nonNull(chatMessage) &&
                    Objects.nonNull(chatMessage.getBody()) &&
                    Objects.nonNull(chatMessage.getBody().getChatinfo()) &&
                    Objects.nonNull(chatMessage.getBody().getChatinfo().getDoctorPin())
            ) {
                doctorPin = chatMessage.getBody().getChatinfo().getDoctorPin();
            } else {
                doctorPin = chatMessage.getFrom().getPin();
            }
            DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
            clientParam.setDoctorPin(doctorPin);
            clientParam.setTenantId("JD8888");
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(clientParam);
            return doctorBaseInfoClientDTO;
        } catch (Exception e) {
            logger.error("DoctorInfoSearchInit.initData error", e);
        }
        return null;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT.getKey();
    }
}

