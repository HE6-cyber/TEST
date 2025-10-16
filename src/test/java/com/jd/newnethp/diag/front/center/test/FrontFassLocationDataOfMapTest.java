package com.jd.newnethp.diag.front.center.test;
import com.google.common.collect.Lists;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.hospital.FrontFassLocationDataOfMapScript;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchCountResultClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchQueryClientDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.when;

/**
 * @author lijingyi30
 * @date 2023-06-09 18:10
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassLocationDataOfMapTest {
    private static final String AREA_KEY = "regionId";
    private static final String CITY_KEY = "cityId";
    private static final String PROVINCE_KEY = "provinceId";
    @InjectMocks
    private FrontFassLocationDataOfMapScript fass;
    @Mock
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Mock
    private JimRedisService jimRedisService;
    @Mock
    FassExecuteService fassExecuteService;
    @Test
    public void faasTest() {
        Binding binding = this.createBinding();
        MapDataSearchCountResultClientDTO countResultClientDTO = new MapDataSearchCountResultClientDTO();
        countResultClientDTO.setInstitutionList(Lists.newArrayList());
        countResultClientDTO.setMapProjectId(123L);
        countResultClientDTO.setTenantId("");

        PowerMockito.when(hospitalBaseSearchGWExportRpc.queryMapDataCountInfo(Mockito.any())).thenReturn(countResultClientDTO);
        when(fassExecuteService.executeFaasScriptList(Mockito.any(),Mockito.anyList())).thenReturn(null);
        HashMap locationMap = new HashMap<>();
        String cacheKey = JsonUtil.toJSONString(locationMap);
        PowerMockito.when(jimRedisService.exsits(Mockito.any())).thenReturn(true);
        String value = "[{\"count\":1,\"cityId\":1,\"coordinate\":\"123.456.789\",\"provinceId\":123}]";
        PowerMockito.when(jimRedisService.setEx(cacheKey,value,1L, TimeUnit.HOURS)).thenReturn(true);
        PowerMockito.when(jimRedisService.get(Mockito.any())).thenReturn(value);
        fass.run(binding);
        System.out.println("-----------------------------");
        System.out.println(JsonUtil.toJSONString(binding));
        System.out.println(JsonUtil.toJSONString(fass.run(binding)));
    }
    private Binding createBinding() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("tenantId","JD8888");
        HashMap locationMap = new HashMap<>();
        locationMap.put("provinceId","123");
        binding.setVariable("locationMap",locationMap);
        binding.setVariable("projectId","123");
        return binding;
    }
    private List<MapDataSearchQueryClientDTO> buildParam(){
        MapDataSearchQueryClientDTO mapDataSearchQueryClientDTO1 = new MapDataSearchQueryClientDTO();
        mapDataSearchQueryClientDTO1.setProvinceId(123);
        mapDataSearchQueryClientDTO1.setCityId(1);
        mapDataSearchQueryClientDTO1.setRegionId(1);
        mapDataSearchQueryClientDTO1.setCoordinate("123.456.789");
        List<MapDataSearchQueryClientDTO> paramList = new ArrayList<>();
        paramList.add(mapDataSearchQueryClientDTO1);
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
//
//        paramList.add(param2);
//        paramList.add(param3);
//        paramList.add(param4);
        return paramList;
    }
}
