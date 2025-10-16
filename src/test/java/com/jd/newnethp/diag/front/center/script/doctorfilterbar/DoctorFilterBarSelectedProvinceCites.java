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
import java.util.List;
import java.util.Objects;

/**
 * 获取预选省份城市列表
 */
public class DoctorFilterBarSelectedProvinceCites extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AreaService areaService;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorFilterBarSelectedProvinceCites script->binging={}", JsonUtil.toJSONString(binding));

        String businessSource = null;
        if (Objects.nonNull(binding.getVariable("businessSource"))) {
            businessSource = (String) binding.getVariable("businessSource");
        }
        if (Objects.equals("suyuHospital", businessSource)) {
            logger.info("DoctorFilterBarSelectedProvinceCites->宿豫医院不展示地区信息！");
            return null;
        }

        Integer selectedProvince = null;
        DoctorFilterBarDTO doctorFilterBarDTO = null;

        if (Objects.nonNull(binding.getVariable("selectedProvince"))) {
            selectedProvince = (Integer) binding.getVariable("selectedProvince");
        }

        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }

        List<AreaDTO> selectedProvinceCites = this.getSelectedProvinceCites(selectedProvince);
        doctorFilterBarDTO.setSelectedProvinceCites(selectedProvinceCites);

        logger.info("DoctorFilterBarSelectedProvinceCites script->selectedProvinceCites={}", JsonUtil.toJSONString(selectedProvinceCites));
        return doctorFilterBarDTO;
    }

    /**
     * 获取预选省份城市列表
     * @param selectedProvince
     * @return
     */
    private List<AreaDTO> getSelectedProvinceCites(Integer selectedProvince) {
        if (selectedProvince == null) {
            logger.info("PageIndexServiceImpl#getSelectedProvinceCites -> selectedProvince is mull");
            return null;
        }
        List<AreaDTO> result = new ArrayList<>();
        switch (selectedProvince) {
            case 1 :
                AreaDTO beijing = new AreaDTO();
                beijing.setId(-1);
                beijing.setName("全部");
                result.add(beijing);
                return result;
            case 2 :
                AreaDTO shanghai = new AreaDTO();
                shanghai.setId(-2);
                shanghai.setName("全部");
                result.add(shanghai);
                return result;
            case 3 :
                AreaDTO tianjin = new AreaDTO();
                tianjin.setId(-3);
                tianjin.setName("全部");
                result.add(tianjin);
                return result;
            case 4 :
                AreaDTO chongqing = new AreaDTO();
                chongqing.setId(-4);
                chongqing.setName("全部");
                result.add(chongqing);
                return result;
            default :
                List<AreaDTO> cityListByProvince = areaService.getCityListByProvince(selectedProvince);
                AreaDTO other = new AreaDTO();
                other.setId(-selectedProvince);
                other.setName("全部");
                cityListByProvince.add(other);
                result.addAll(cityListByProvince);
                return result;
        }
    }
}
