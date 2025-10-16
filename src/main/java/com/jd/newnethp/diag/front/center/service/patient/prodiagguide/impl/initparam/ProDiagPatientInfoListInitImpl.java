package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 获取患者档案初始化数据
 * @author zhangkai317
 * @data 2021年07月01日
 */
@Component("proDiagPatientInfoListInit")
public class ProDiagPatientInfoListInitImpl implements ProDiagInitParam {

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        if(StringUtil.isBlank(proDiagGuideContext.getUserPin())){
            return;
        }
        List<PatientInfoListItemDTO> patientInfo = getPatientList(proDiagGuideContext.getUserPin());
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO,CollectionUtil.isNotEmpty(patientInfo));
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST,patientInfo);
    }

    /**
     * 获取患者档案
     * @param userPin
     * @return
     */
    private List<PatientInfoListItemDTO> getPatientList(String userPin) {
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = new ArrayList<>();
        if (!CollectionUtil.isEmpty(intHosPatientInfoDTOS)) {
            for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                patientInfoListItemDTOList.add(buildPatientInfoListItemDTO(intHosPatientInfoDTO));
            }
        }
        return patientInfoListItemDTOList;
    }

    /**
     * 通过 IntHosPatientInfoDTO 对象构造 PatientInfoListItemDTO 对象 收敛返回字段
     *
     * @param intHosPatientInfoDTO
     * @return PatientInfoListItemDTO
     */
    private PatientInfoListItemDTO buildPatientInfoListItemDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        PatientInfoListItemDTO patientInfoListItemDTO = new PatientInfoListItemDTO();
        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoListItemDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoListItemDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoListItemDTO.setPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        if (intHosPatientInfoDTO.getBirthday() != null){
            Date date = DateUtil.parseDateWithPatterns(intHosPatientInfoDTO.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE);
            patientInfoListItemDTO.setBirthday(DateUtil.formatDate(date,"yyyy-MM-dd HH:mm:ss"));
        }

        return patientInfoListItemDTO;
    }
}
