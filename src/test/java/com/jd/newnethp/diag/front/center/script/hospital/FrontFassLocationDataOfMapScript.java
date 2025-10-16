package com.jd.newnethp.diag.front.center.script.hospital;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.material.InstitutionDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.material.LocationDTO;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.CountInstitutionByRegionUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchCountClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchCountResultClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchQueryClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchInfoClientParam;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.mapdata.NethpMapDataInfoSearchQueryClient;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijingyi30
 * @date 2023-06-07 15:15
 */
public class FrontFassLocationDataOfMapScript extends SingletonScript {
    /**
     * 日志
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    private String LOCATION_DATA_OF_MAP_="location_data_of_map_";
    @Autowired
    JimRedisService jimRedisService;
    @Autowired
    NethpMapDataInfoSearchQueryClient nethpMapDataInfoSearchQueryClient;
    @Autowired
    HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Autowired
    FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding){
        //校验项目病种id和租户
        if(!binding.hasVariable("projectId")||!binding.hasVariable("tenantId")){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,String> locationMap = new HashMap<>();
        //地图入参为空，默认全国
        if(binding.hasVariable("locationMap")){
            locationMap = (Map) binding.getVariable("locationMap");
        }
        Long projectId = Long.parseLong((String) binding.getVariable("projectId"));
        String tenantId = (String) binding.getVariable("tenantId");

        logger.info("FrontFassLocationDataOfMapScript -> run,projectId={},tenantId={},locationMap={}",projectId,tenantId,locationMap);
        logger.info("FrontFassLocationDataOfMapScript -> run,binding={}",JsonUtil.toJSONString(binding));
        LocationDTO locationDTO = new LocationDTO();
        if(!ObjectUtils.isEmpty(locationMap)){
            locationDTO = mapBuild(locationMap);
        }

        //搜索条件获取实现
        List<SearchTab> searchTabList = getSearch(binding);

        //租户+项目id+搜索条件
        String cacheKey = LOCATION_DATA_OF_MAP_+tenantId+"_"+projectId+"_"+JsonUtil.toJSONString(locationMap)+"_"+JsonUtil.toJSONString(searchTabList);
        HashMap<String,List<Map<String,Object>>> map = null;
        try {
//            List<Map<String,Object>> institutionNumber = mapParamBuild(projectId,tenantId,locationDTO);
            List<Map<String,Object>> institutionNumber = getMapDataCount(projectId,tenantId,locationDTO,searchTabList);
            if (CollectionUtil.isNotEmpty(institutionNumber)){
                map = new HashMap<>();
                map.put("institutionList",institutionNumber);
                jimRedisService.setEx(cacheKey,JsonUtil.toJSONString(map),1,TimeUnit.HOURS);
            }
            return map;
        }catch (Exception e){
            logger.error("FrontFassLocationDataOfMapScript -> run,主数据查询接口异常",e);
            String s = jimRedisService.get(cacheKey);
            Map result = null;
            if (StringUtil.isNotEmpty(s)){
                result = JsonUtil.parseObject(s, Map.class);
            }
            return result;
        }
    }

    /**
     * 主数据获取各地区满足条件的机构数量
     * @param projectId
     * @param tenantId
     * @param locationIntMap
     * @param searchTabList
     * @return
     */
    private List<Map<String, Object>> getMapDataCount(Long projectId, String tenantId, LocationDTO locationIntMap, List<SearchTab> searchTabList) {
        MapDataSearchQueryClientParam param = new MapDataSearchQueryClientParam();
        param.setMapProjectId(projectId);
        param.setTenantId(tenantId);
        param.setProvinceId(locationIntMap.getProvinceId());
        param.setCityId(locationIntMap.getCityId());
        param.setRegionId(locationIntMap.getRegionId());
        List<MapDataSearchInfoClientParam> paramList = SearchTab.toMapDataSearchInfoClientParamListNew(searchTabList);
        param.setSearchInfoList(paramList);
        MapDataSearchCountResultClientDTO resultClientDTO = hospitalBaseSearchGWExportRpc.queryMapDataCountInfo(param);
        List<Map<String,Object>> list = new ArrayList<>();
        if (resultClientDTO != null && CollectionUtil.isNotEmpty(resultClientDTO.getInstitutionList())){
            for (MapDataSearchCountClientDTO mapDataSearchCountClientDTO : resultClientDTO.getInstitutionList()) {
                if (mapDataSearchCountClientDTO!= null && mapDataSearchCountClientDTO.getCount()!= null){
                    Map map = JsonUtil.parseObject(JsonUtil.toJSONString(mapDataSearchCountClientDTO), Map.class);
                    list.add(map);
                }
            }
        }
        return list;
    }

    /**
     * 获取检索条件
     * @param binding
     * @return List<SearchTab>
     */
    private List<SearchTab> getSearch(Binding binding) {
        List<SearchTab> searchTabList = null;
        if (binding.hasVariable("searchTabList")){
            Object searchTabList1 = binding.getVariable("searchTabList");
            searchTabList = JsonUtil.parseArray(JsonUtil.toJSONString(searchTabList1), SearchTab.class);
        }
        //首次进入页面未加载检索项，服务端获取默认检索条件
        if (CollectionUtil.isEmpty(searchTabList) && binding.hasVariable("url")){
            Map<String,Object> faasParam = Maps.newHashMap();
            faasParam.put("url",binding.getVariable("url"));
            Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("FrontFassHospitalMapSearchTabVega"));
            if (MapUtils.isNotEmpty(map)){
                searchTabList = (List<SearchTab>) map.get("searchTabList");
            }
        }
        return searchTabList;
    }

    //地图入参value值string转Integer
    private LocationDTO mapBuild(Map<String,String> locationMap){
        LocationDTO locationDTO = new LocationDTO();
        locationDTO.setProvinceId(Integer.getInteger(locationMap.get("provinceId")));
        locationDTO.setCityId(Integer.getInteger(locationMap.get("cityId")));
        locationDTO.setRegionId(Integer.getInteger(locationMap.get("regionId")));
        return locationDTO;
    }

    //根据地址统计向下一级的机构数量工具的参数构造
    private List<Map<String,Object>> mapParamBuild(Long projectId,String tenantId,LocationDTO locationIntMap){
        //查询地图数据
        List<MapDataSearchQueryClientDTO> resultList = queryAllMapDataListRPC(projectId,tenantId);
        if (CollectionUtil.isEmpty(resultList)){
            return null;
        }
        //将查找到的数据构造成map
        List<InstitutionDTO> mapList = resultList.stream()
                .filter(dto -> StringUtil.isNotBlank(dto.getCoordinate()))
                .map(dto -> {
                    InstitutionDTO institutionDTO = new InstitutionDTO();
                    institutionDTO.setCityId(dto.getCityId());
                    institutionDTO.setProvinceId(dto.getProvinceId());
                    institutionDTO.setRegionId(dto.getRegionId());
                    institutionDTO.setInstitutionId(dto.getInstitutionId());
                    institutionDTO.setCoordinate(dto.getCoordinate());
                    institutionDTO.setCity(dto.getCity());
                    institutionDTO.setProvince(dto.getProvince());
                    institutionDTO.setRegion(dto.getRegion());
                    return institutionDTO;
                })
                .collect(Collectors.toList());
        logger.info("FrontFassLocationDataOfMapScript -> run,jsf after,mapList={}",JsonUtil.toJSONString(mapList));
        List<Map<String,Object>> institutionNumber= CountInstitutionByRegionUtil.countInstitutionNumber(locationIntMap,mapList);
        logger.info("FrontFassLocationDataOfMapScript -> run,jsf after,institutionNumber={}",JsonUtil.toJSONString(institutionNumber));
        return institutionNumber;
    }

    //查询地图数据接口调用
    private List<MapDataSearchQueryClientDTO> queryAllMapDataListRPC(Long projectId,String tenantId){
        MapDataSearchQueryClientParam param = new MapDataSearchQueryClientParam();
        param.setMapProjectId(projectId);
        param.setTenantId(tenantId);
        logger.info("FrontFassLocationDataOfMapScript -> run,jsf before,param={},client={}",JsonUtil.toJSONString(param),JsonUtil.toJSONString(ClientUtil.buildNhpClientInfo()));
        try {
            Future<JsfResult<List<MapDataSearchQueryClientDTO>>> future = queryAllMapDataList(param,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID));
            //超时时间
            JsfResult<List<MapDataSearchQueryClientDTO>> jsfResult = future.get(300, TimeUnit.MILLISECONDS);
            logger.info("FrontFassLocationDataOfMapScript -> run,jsf after,jsfResult={}",JsonUtil.toJSONString(jsfResult));
            if(ObjectUtils.isEmpty(jsfResult)||!BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())){
                logger.error("FrontFassLocationDataOfMapScript -> run,查找地图数据异常");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                        String.format("记忆地图查找数据异常, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            List<MapDataSearchQueryClientDTO> resultList = jsfResult.getData();
            return resultList;
        }catch (Exception e){
            logger.error("DoctorListSortByPaiBanImpl.aysnQueryMultipleOrderRpc,查找地图数据异常！");
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                    String.format("记忆地图查找数据异常, logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Async("threadPoolTaskExecutor")
    private Future<JsfResult<List<MapDataSearchQueryClientDTO>>> queryAllMapDataList(MapDataSearchQueryClientParam param, String logId, String traceId) {
        try{
            //设置logId traceId
            LogSDKUtil.setTraceId(logId, traceId);
            JsfResult<List<MapDataSearchQueryClientDTO>> jsfResult = nethpMapDataInfoSearchQueryClient.queryAllMapDataList(param,ClientUtil.buildNhpClientInfo());
            return new AsyncResult<>(jsfResult);
        }catch (Exception e){
            logger.error("FrontFassLocationDataOfMapScript -> run -> 执行异常", e);
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }


}
