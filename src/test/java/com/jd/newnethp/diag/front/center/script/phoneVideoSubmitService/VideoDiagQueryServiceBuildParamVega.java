package com.jd.newnethp.diag.front.center.script.phoneVideoSubmitService;

import com.google.common.collect.Lists;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import groovy.lang.Binding;

/**
 * 视频问诊排班页服务条件拼接
 */
public class VideoDiagQueryServiceBuildParamVega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = (DoctorServiceQueryClientParam) binding.getVariable("doctorServiceQueryClientParam");
        doctorServiceQueryClientParam.setServiceGroupList(Lists.newArrayList(2, 2007, 2009));
        return doctorServiceQueryClientParam;
    }
}
