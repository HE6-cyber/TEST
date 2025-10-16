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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 获取热门城市
 * @author yaohongwei1
 * @date 2023/5/6 10:59
 */
public class DoctorFilterBarHotCity extends SingletonScript {

    @Autowired
    private AreaService areaService;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorFilterBarHotCity script->binging={}", JsonUtil.toJSONString(binding));

        String businessSource = null;
        if (Objects.nonNull(binding.getVariable("businessSource"))) {
            businessSource = (String) binding.getVariable("businessSource");
        }
        if (Objects.equals("suyuHospital", businessSource)) {
            logger.info("DoctorFilterBarHotCity->宿豫医院不展示地区信息！");
            return null;
        }

        DoctorFilterBarDTO doctorFilterBarDTO = null;
        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }

        // 热门城市
        List<AreaDTO> hotCityList = getHotCity();

        doctorFilterBarDTO.setHotCity(hotCityList);

        logger.info("DoctorFilterBarHotCity doctorFilterBarDTO={}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }


    /**
     * 热门城市
     *
     * @return
     */
    private List<AreaDTO> getHotCity() {
        // 热门城市
        List<AreaDTO> hotCityList = Objects.nonNull(areaService.getHotCityList()) ? areaService.getHotCityList() : new ArrayList<>();
        // 添加全国标签
        hotCityList.add(new AreaDTO.Builder().id(0).name("全国").build());
        return hotCityList.stream().sorted(Comparator.comparing(AreaDTO::getId))
                .collect(Collectors.toList());
    }
}
