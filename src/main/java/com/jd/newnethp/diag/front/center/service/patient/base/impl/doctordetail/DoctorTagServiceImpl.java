package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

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
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * 医生标签组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("doctorTags")
public class DoctorTagServiceImpl implements DoctorDetailServiceUnit {
    @Resource
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorTags", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        Map<String, Object> param = new HashMap<>(8);
        param.put("doctorDetail", doctorDetail);
        param.put("doctorDetailResponse", doctorDetailResponse);
        vegaService.executeScript("DoctorDetailLabelScript", param);
        log.info("doctor_detail_frame_doctorTags, doctorTagList:{}", JsonUtil.toJSONString(doctorDetailResponse.getDoctorTagList()));
    }
}
