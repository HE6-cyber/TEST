package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.pop.nethp.base.export.dto.DoctorAssistantRelationDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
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
import java.util.Objects;

/**
 * 便捷复诊医生服务
 *
 * @author zhangkai317
 * @date 2022年08月10日11:24:06
 */
@Service
public class DoctorServiceConvenientFollowUpInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorServiceConvenientFollowUpInit.class);

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DoctorOpenServiceClientDTO doctorOpenServiceClientDTOInit = null;
        try {
            DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            Long doctorId = diagInfoTransferDTO.getDoctorId();
            if(Objects.isNull(doctorId) || doctorId <= 0){
                return null;
            }
            DoctorServiceQueryClientParam param = new DoctorServiceQueryClientParam();
            param.setDocId(doctorId);
            param.setServiceGroupList(Lists.newArrayList(FrontConstant.DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_CODE));
            param.setTurnAllService(true);
            List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(param);
            if(CollectionUtil.isNotEmpty(doctorOpenServiceClientDTOS)){
                DoctorOpenServiceClientDTO doctorOpenServiceClientDTO = doctorOpenServiceClientDTOS.get(0);
                if (Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,doctorOpenServiceClientDTO.getOnSellStatus())) {
                    doctorOpenServiceClientDTOInit = doctorOpenServiceClientDTO;
                }

            }
        } catch (DataInitException de) {
            logger.error("DoctorServiceConvenientFollowUpInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DoctorServiceConvenientFollowUpInit#initData -> has error", e);
        }
        logger.info("DoctorServiceConvenientFollowUpInit#initData -> doctorOpenServiceClientDTO={}", JSONObject.toJSONString(doctorOpenServiceClientDTOInit));
        return doctorOpenServiceClientDTOInit;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_INIT.getKey();
    }

}