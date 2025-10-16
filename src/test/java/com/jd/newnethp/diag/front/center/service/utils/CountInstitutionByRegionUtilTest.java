package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.material.InstitutionDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.material.LocationDTO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lijingyi30
 * @date 2023-06-09 15:35
 */
public class CountInstitutionByRegionUtilTest {
    private static final String AREA_KEY = "regionId";
    private static final String CITY_KEY = "cityId";
    private static final String PROVINCE_KEY = "provinceId";
    @Test
    public void test(){
//        HashMap param = new HashMap();
//        param.put(PROVINCE_KEY,123);
//        param.put(CITY_KEY,1);
////        param.put(AREA_KEY,1);
//        HashMap param1 = new HashMap<>();
//        param1.put(CITY_KEY,2);
//        param1.put(PROVINCE_KEY,123);
//        param1.put("regionId",1);
//        param1.put("coordinate","1");
//        HashMap param2 = new HashMap<>();
//        param2.put(CITY_KEY,1);
//        param2.put(PROVINCE_KEY,123);
//        param2.put("机构名","省医院");
//        param2.put(AREA_KEY,1);
//        HashMap param3 = new HashMap<>();
//        param3.put(PROVINCE_KEY,123);
//        param3.put(CITY_KEY,2);
//        param3.put("机构名","协和医院");
//        param3.put(AREA_KEY,1);
//        HashMap param4 = new HashMap<>();
//        param4.put(PROVINCE_KEY,456);
//        param4.put(CITY_KEY,2);
//        param4.put(AREA_KEY,1);
//        param4.put("机构名","协和医院");
//        List<Map<String,Object>> paramList = new ArrayList<>();
//        paramList.add(param1);
//        paramList.add(param2);
//        paramList.add(param3);
//        paramList.add(param4);
        LocationDTO locationDTO = new LocationDTO();
        locationDTO.setProvinceId(123);
        locationDTO.setCityId(1);
//        locationDTO.setRegionId(1);
        List<InstitutionDTO> InstitutionList = new ArrayList<>();
        InstitutionDTO institutionDTO1 = new InstitutionDTO();
        institutionDTO1.setCityId(2);
        institutionDTO1.setProvinceId(123);
        institutionDTO1.setRegionId(2);
        institutionDTO1.setCoordinate("123.456.789");
        InstitutionDTO institutionDTO2 = new InstitutionDTO();
        institutionDTO2.setProvinceId(123);
        institutionDTO1.setCityId(1);
        institutionDTO1.setRegionId(3);
        InstitutionDTO institutionDTO3 = new InstitutionDTO();
        institutionDTO3.setProvinceId(123);
        institutionDTO3.setCityId(2);
        institutionDTO3.setRegionId(4);
        InstitutionDTO institutionDTO4 = new InstitutionDTO();
        institutionDTO4.setProvinceId(456);
        institutionDTO4.setCityId(2);
        institutionDTO4.setRegionId(4);
        InstitutionList.add(institutionDTO3);
        InstitutionList.add(institutionDTO4);
        InstitutionList.add(institutionDTO1);
        InstitutionList.add(institutionDTO2);
        System.out.println(JsonUtil.toJSONString(CountInstitutionByRegionUtil.countInstitutionNumber(locationDTO,InstitutionList)));
    }
}
