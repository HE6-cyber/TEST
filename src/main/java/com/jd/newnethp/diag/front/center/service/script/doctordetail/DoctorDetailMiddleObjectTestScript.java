package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

/**
 * 医生主页前置数据处理测试脚本
 * @author pengdeman
 */
public class DoctorDetailMiddleObjectTestScript extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        DoctorDetailModuleDTO moduleInfo = (DoctorDetailModuleDTO) binding.getVariable("doctorDetailModuleDTO");
        moduleInfo.addMiddle("middleData", "middleDataTestttttttt!!!!");
        return null;
    }
}
