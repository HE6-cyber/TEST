package com.jd.newnethp.diag.front.center.script.doctorfilterbar;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 获取所有省份
 * @author yaohongwei1
 * @date 2023/5/6 10:57
 */
public class DoctorFilterBarArea extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AreaService areaService;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorFilterBarArea script->binging={}", JsonUtil.toJSONString(binding));

        String businessSource = null;
        if (Objects.nonNull(binding.getVariable("businessSource"))) {
            businessSource = (String) binding.getVariable("businessSource");
        }
        if (Objects.equals("suyuHospital", businessSource)) {
            logger.info("DoctorFilterBarArea->宿豫医院不展示地区信息！");
            return null;
        }

        DoctorFilterBarDTO doctorFilterBarDTO = null;
        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }

        // 所有省份
        List<AreaDTO> provinces = areaService.getAllProvinces();
        provinces.add(new AreaDTO.Builder().id(0).name("热门城市").build());
        List<AreaDTO> areaDTOS = provinces.stream().sorted(Comparator.comparing(AreaDTO::getId)).collect(Collectors.toList());

        doctorFilterBarDTO.setProvince(areaDTOS);
        return doctorFilterBarDTO;
    }
}
