package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.ElectricMedicalRecordDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.color.PatientHealthRecordFrontService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 电子病例
 * author zhangshaodi
 *
 * @date 2022/1/12 20:00
 */
@Service
public class PatientHealthRecordFrontServiceImpl implements PatientHealthRecordFrontService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ElectricMedicalRecordServiceRpc electricMedicalRecordServiceRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public ElectricMedicalRecordDetailDTO queryElectricMedicalRecordDetail(Long electricMedicalRecordId,String userPin) {
        ElectricMedicalRecordDetailDTO electricMedicalRecordDetailDTO = new ElectricMedicalRecordDetailDTO();

        if(!authorityVerification(userPin)){
            logger.info("PatientHealthRecordFrontServiceImpl-->queryElectricMedicalRecordDetail authorityVerification error");
            return electricMedicalRecordDetailDTO;
        }

        Boolean electricMedicalRecordSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ELECTRIC_MEDICAL_RECORD_SWITCH, false);
        ElectricMedicalRecordDTO electricMedicalRecordDTO = null;
        if(electricMedicalRecordSwitch){
            electricMedicalRecordDTO = electricMedicalRecordServiceRpc.queryElectricMedicalRecordByIdAndPatientPin(electricMedicalRecordId,userPin);
            electricMedicalRecordDTO = checkUser(electricMedicalRecordDTO,userPin);
        }else {
            electricMedicalRecordDTO = electricMedicalRecordServiceRpc.queryElectricMedicalRecordDetail(electricMedicalRecordId);
        }

        if(electricMedicalRecordDTO == null){
            logger.info("PatientHealthRecordFrontServiceImpl-->queryElectricMedicalRecordDetail electricMedicalRecordDTO is null");
            return electricMedicalRecordDetailDTO;
        }

        BeanUtil.copyProperties(electricMedicalRecordDTO, electricMedicalRecordDetailDTO);
        //患者手机号掩码
        String patientPhone = electricMedicalRecordDetailDTO.getPatientPhone();
        if(StringUtil.isNotBlank(patientPhone)){
            MaskDTO maskIndex = getMaskIndex(patientPhone);
            int length = patientPhone.length();
            electricMedicalRecordDetailDTO.setPatientPhone(MaskUtil.mask(maskIndex.getMaskStart(), length-maskIndex.getMaskEnd(), patientPhone));
        }
        //患者身份证号掩码
        String patientIdCard = electricMedicalRecordDetailDTO.getPatientIdCard();
        if(StringUtil.isNotBlank(patientIdCard)){
            MaskDTO maskIndex = getMaskIndex(patientPhone);
            int length = patientIdCard.length();
            electricMedicalRecordDetailDTO.setPatientIdCard(MaskUtil.mask(maskIndex.getMaskStart(), length - maskIndex.getMaskEnd(), patientIdCard));
        }
        logger.info("PatientHealthRecordFrontServiceImpl-->queryElectricMedicalRecordDetail electricMedicalRecordDetailDTO={}", JsonUtil.toJSONString(electricMedicalRecordDetailDTO));
        return electricMedicalRecordDetailDTO;
    }

    /**
     * 权限校验
     * @param userPin
     * @return
     */
    public Boolean authorityVerification(String userPin){
        Boolean authorityVerificationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.AUTHORITY_VERIFICATION_SWITCH, false);
        if(authorityVerificationSwitch && StringUtil.isBlank(userPin)){
            return false;
        }
        return true;
    }


    /**
     * 校验查询用户和返回用户是否一致
     * @param electricMedicalRecordDTO
     * @param userPin
     * @return
     */
    public ElectricMedicalRecordDTO checkUser(ElectricMedicalRecordDTO electricMedicalRecordDTO,String userPin){
        if(electricMedicalRecordDTO != null && StringUtil.isNotBlank(userPin)){
            String patientPin = electricMedicalRecordDTO.getPatientPin();
            if(StringUtil.isNotBlank(patientPin) && !userPin.equals(patientPin)){
                return null;
            }
        }
        return electricMedicalRecordDTO;
    }


    /**
     * 获取掩码下标
     * @param name
     * @return
     */
    public MaskDTO getMaskIndex(String name){
        String maskConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MASK_CONFIG,"");
        logger.info("GrayscaleServiceImpl-->simpleGrayscale maskConfig:{}",maskConfig);
        MaskDTO maskDTO = new MaskDTO();
        if(StringUtil.isBlank(maskConfig)){
            maskDTO.setMaskStart(3);
            maskDTO.setMaskEnd(4);
            return maskDTO;
        }

        JSONObject maskConfigObject = JsonUtil.parseObject(maskConfig);
        JSONObject nameObject = maskConfigObject.getJSONObject(name);
        if(nameObject == null){
            maskDTO.setMaskStart(3);
            maskDTO.setMaskEnd(4);
            return maskDTO;
        }

        maskDTO = maskConfigObject.getObject(name, MaskDTO.class);
        return maskDTO;
    }
}
