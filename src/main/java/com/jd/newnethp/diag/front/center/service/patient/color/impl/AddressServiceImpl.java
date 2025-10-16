package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.CityDTO;
import com.jd.newnethp.diag.front.center.export.dto.CountyDTO;
import com.jd.newnethp.diag.front.center.export.dto.ProvinceDTO;
import com.jd.newnethp.diag.front.center.service.patient.color.AddressService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AreaExportClientRpc;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.AreaDTO;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarEntry;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/1/14 18:26
 */
@Service
public class AddressServiceImpl implements AddressService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private AreaExportClientRpc AreaExportClientRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public List<ProvinceDTO> getAddress() {
        logger.info("AddressServiceImpl-->getAddress");
        List<ProvinceDTO> list = new ArrayList();

        String addressValue = jimRedisService.get(RedisConstant.GET_ADDRESS_KEY);
        if(StringUtil.isNotBlank(addressValue)){
            logger.info("AddressServiceImpl-->getAddress from catch");
            list = JSONArray.parseArray(addressValue,ProvinceDTO.class);
            return list;
        }

        //区域ID, 中国-4744
        Long areaId = 4744L;
        List<AreaDTO> province = AreaExportClientRpc.searchAreaByParam(areaId);
        if(CollectionUtils.isEmpty(province)){
            return list;
        }
        for(AreaDTO areaProvinceDTO:province){
            ProvinceDTO provinceDTO = new ProvinceDTO();
            provinceDTO.setLabel(areaProvinceDTO.getName());
            provinceDTO.setValue(areaProvinceDTO.getName());
            List<CityDTO> cityList = new ArrayList();
            List<AreaDTO> city = AreaExportClientRpc.searchAreaByParam(areaProvinceDTO.getId());
            if(CollectionUtils.isEmpty(city)){
                continue;
            }

            for(AreaDTO areaCityDTO:city){
                CityDTO cityDTO = new CityDTO();
                cityDTO.setLabel(areaCityDTO.getName());
                cityDTO.setValue(areaCityDTO.getName());
                List<CountyDTO> countyList = new ArrayList();
                List<AreaDTO> county = AreaExportClientRpc.searchAreaByParam(areaCityDTO.getId());
                if(CollectionUtils.isEmpty(county)){
                    continue;
                }
                for(AreaDTO areaCountyDTO : county){
                    CountyDTO countyDTO = new CountyDTO();
                    countyDTO.setValue(areaCountyDTO.getName());
                    countyDTO.setLabel(areaCountyDTO.getName());
                    countyList.add(countyDTO);
                }
                cityDTO.setChildren(countyList);

                cityList.add(cityDTO);
            }
            provinceDTO.setChildren(cityList);
            list.add(provinceDTO);

        }

        //缓存地址信息
        logger.info("AddressServiceImpl-->getAddress put address to catch");
        jimRedisService.setEx(RedisConstant.GET_ADDRESS_KEY, JsonUtil.toJSONString(list), 1, TimeUnit.DAYS);

        return list;
    }

    @Override
    public Boolean deleteAddressCatch() {
        return jimRedisService.del(RedisConstant.GET_ADDRESS_KEY);
    }
}
