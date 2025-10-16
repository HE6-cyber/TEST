package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处方卡片 - 健康档案信息
 *
 * @author shizhanwei3
 * @date 2021-11-01 9:15 上午
 **/
@Slf4j
@Service("pageSupportRxPatientInit")
public class PageSupportRxPatientInitServiceImpl implements PageSupportInitData {

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        RxInfoDTO rxInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, RxInfoDTO.class);
        Long patientId = rxInfoDTO.getPatientId();
        log.info("PageSupportRxPatientInitServiceImpl->initData：patientId：{}", patientId);
        Long venderId = rxInfoDTO.getVenderId();
        log.info("PageSupportRxPatientInitServiceImpl->initData：venderId：{}", venderId);
        if (patientId == null) {
            return;
        }
        IntHosPatientInfoDTO intHosPatientInfoDTO  = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setPatientId(patientId);
        intHosPatientInfoDTO.setVenderId(venderId);
        intHosPatientInfoDTO.setUserPin(pageSupportContext.getUserPin());
        IntHosPatientInfoDTO patientDetailInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_PATIENT_INFO, patientDetailInfo);
    }
}
