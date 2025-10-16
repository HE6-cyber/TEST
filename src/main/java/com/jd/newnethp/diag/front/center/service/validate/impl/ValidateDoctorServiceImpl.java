package com.jd.newnethp.diag.front.center.service.validate.impl;

import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.validate.ValidateParameterService;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 校验医生实现
 *
 * @author pengdeman
 */
@Slf4j
@Component("validateDoctorService")
public class ValidateDoctorServiceImpl implements ValidateParameterService {

    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Override
    public boolean validateParameter(Map map) {
        Long doctorId = (Long) map.get("doctorId");
        DoctorBaseDTO doctorInfo = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
        log.info("ValidateDoctorServiceImpl -> validateParameter doctorType:{}", doctorInfo.getDoctorType());
        // 校验医生是兼职医生
        return doctorInfo.getDoctorType() == 11;
    }
}
