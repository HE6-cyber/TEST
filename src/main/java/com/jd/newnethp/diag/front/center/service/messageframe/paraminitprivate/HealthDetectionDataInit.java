package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.patient.param.PatientInquiryDoctorCardParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PatientInquiryDoctorCard;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientHealthDetectionDataRpc;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.Objects;

/**
 * 获取问医生卡片数据（随访任务-健康检测数据页面-问医生-发送数据卡片）
 *
 * @author chenweixu3
 * @date 2022-10-27 19:47
 */
@Slf4j
@Service
public class HealthDetectionDataInit implements MessageDataInit {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private PatientHealthDetectionDataRpc patientHealthDetectionDataRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        log.info("HealthDetectionDataInit#initData -> sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
        PatientInquiryDoctorCard result = null;
        try {
            Map<String, Object> param = sendMessageData.getParam();
            if (CollectionUtils.isEmpty(param)) {
                log.info("HealthDetectionDataInit#initData -> param is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String inquiryDoctorParamStr = Objects.nonNull(param.get("inquiryDoctorParamStr")) ? param.get("inquiryDoctorParamStr") + "" : null;
            if (StringUtil.isBlank(inquiryDoctorParamStr)) {
                log.info("HealthDetectionDataInit#initData -> inquiryDoctorParamStr is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            PatientInquiryDoctorCardParam patientInquiryDoctorCardParam = new PatientInquiryDoctorCardParam();
            patientInquiryDoctorCardParam.setParamStr(inquiryDoctorParamStr);
            com.jd.health.patient.dto.PatientInquiryDoctorCardDTO healthDetectionData = patientHealthDetectionDataRpc.getInquiryDoctorCard(patientInquiryDoctorCardParam);
            if (Objects.nonNull(healthDetectionData)) {
                result = new PatientInquiryDoctorCard();
                BeanUtil.copyProperties(healthDetectionData, result);
                setIcon(result);
                DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
                if (Objects.nonNull(diagInfo)) {
                    result.setDoctorId(diagInfo.getDoctorId());
                }
            }
        } catch (DataInitException de) {
            log.error("HealthDetectionDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("HealthDetectionDataInit#initData -> has error", e);
        }
        log.info("HealthDetectionDataInit#initData -> result={}", JsonUtil.toJSONString(result));
        return Objects.nonNull(result) ? JsonUtil.toJSONString(result) : result;
    }

    public static void main(String[] args) {
        System.out.println(JsonUtil.toJSONString(null));
    }

    private void setIcon(PatientInquiryDoctorCard result) {
        if (Objects.isNull(result)) {
            return;
        }
        if (Objects.isNull(result.getDataType())) {
            return;
        }
        String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.HEALTH_DETECTION_DATA_CARD_ICON, "");
        if (StringUtil.isBlank(stringConfig)) {
            return;
        }
        JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
        if (Objects.isNull(jsonObject)) {
            return;
        }
        String icon = jsonObject.getString(result.getDataType() + "");
        if (StringUtil.isNotBlank(icon)) {
            result.setIcon(icon);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.HEALTH_DETECTION_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.HEALTH_DETECTION_DATA_INIT.getKey();
    }

}