package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Maps;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 新版医生标签
 * 分为一般标签和营销标签
 *
 * @author pengdeman
 */
@Slf4j
@Component("doctorListLabel")
public class DoctorListLabelUnitImpl implements DoctorListSearchServiceUnit {

    @Autowired
    private VegaService vegaService;

    @Value("${ducc-env}")
    private String env;

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListLabel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("doctor_list_frame_doctorListLabel->componentExecute->userPin={}", doctorListSearchSuppor.getPin());

        Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
        param.put("doctorInfoMap", doctorInfoMap);
        param.put("doctorListSearchSuppor", doctorListSearchSuppor);
        param.put("doctorItemList", doctorItemList);
        param.put("env", env);
        vegaService.executeScript("FrontFassDoctorListLabelScript", param);
    }

    @Override
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {

    }
}
