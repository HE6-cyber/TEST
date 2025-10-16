package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 咨询方式
 * author zhangshaodi
 * {
 *             "title":"咨询方式",
 *             "content":"取心理咨询师的咨询方式字段"
 *         }
 *
 * @date 2023/5/22 17:03
 */
public class DoctorDetailVegaConsultationMode extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;

        if(Objects.isNull(binding.hasVariable("originalDoctorDetail"))){
            logger.info("DoctorDetailVegaGoodAtTag script originalDoctorDetail is null");
            return result;
        }

        originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");

        if (Objects.isNull(originalDoctorDetail) || Objects.isNull(originalDoctorDetail.getConsultationMode())) {
            logger.info("DoctorDetailVegaGoodAtTag script originalDoctorDetail or consultationMode is null");
            return result;
        }

        Map consultationMode = new HashMap();
        consultationMode.put("title","服务说明");
        consultationMode.put("content",originalDoctorDetail.getConsultationMode());
        result.put("consultationMode",consultationMode);
        return result;
    }
}
