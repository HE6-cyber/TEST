package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 新版本医生标签组件
 * 年度好医生可点击，专科前十+百强医院标签移动到营销标签中
 *
 * @author pengdeman
 */
@Slf4j
@Component("doctorDetailLabel")
public class DoctorDetailLabelImpl implements DoctorDetailServiceUnit {

    @Autowired
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorDetailLabel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
        param.put("doctorDetail", doctorDetail);
        param.put("doctorDetailResponse", doctorDetailResponse);
        vegaService.executeScript("FrontFassDoctorDetailLabelScript", param);
        log.info("doctor_detail_frame_doctorDetailLabel, doctorTagList:{}", JsonUtil.toJSONString(doctorDetailResponse.getDoctorLabel()));
    }
}
