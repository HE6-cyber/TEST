package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * 医生主页后置处理脚本
 * @author pengdeman
 */
public class DoctorDetailAfterProcessScript extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        if (Objects.isNull(binding.getVariable("doctorDetailConfigDTO"))) {
            logger.info("DoctorDetailSetConsultantData script doctorDetailConfigDTO is null");
            return null;
        }
        DoctorDetailConfigDTO doctorDetailConfigDTO = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailConfigDTO");
        doctorDetailConfigDTO.setDoctorPin(null);
        return null;
    }
}
