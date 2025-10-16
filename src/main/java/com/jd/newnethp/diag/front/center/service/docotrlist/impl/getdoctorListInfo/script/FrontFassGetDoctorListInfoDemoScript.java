package com.jd.newnethp.diag.front.center.service.docotrlist.impl.getdoctorListInfo.script;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用医生列表获取医生集合信息脚本Demo
 * 可以通过写脚本构建通用医生列表的医生信息集合信息
 *
 * @author pengdeman
 */
public class FrontFassGetDoctorListInfoDemoScript extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetDoctorListInfoDemoScript->param={}", JsonUtil.toJSONString(binding));
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(347612671201L);
        doctorListInfo.setDoctorIds(doctorIds);
        doctorListInfo.setDoctorInfos(null);
        return doctorListInfo;
    }
}
