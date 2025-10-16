package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Lists;
import com.jd.newnethp.diag.front.center.service.patient.base.AbstractPhoneService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("phoneDiagnoseService")
public class PhoneServiceImpl extends AbstractPhoneService {




    @Override
    protected DoctorServiceQueryClientParam buildParam(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = super.buildParam(param);
        doctorServiceQueryClientParam.setServiceGroupList(Lists.newArrayList(3, 3001));
        return doctorServiceQueryClientParam;
    }

}
