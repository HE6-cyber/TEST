package com.jd.newnethp.diag.front.center.service.docotrlist.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.disease.DiseaseServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.YellowPageDoctorInfoSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 查找seo医生列表
 * @author lijingyi30
 * @date 2023-12-15 19:33
 */
public class FrontFassTwoInOneDoctorListScript extends SingletonScript {
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private YellowPageDoctorInfoSearchRpc yellowPageDoctorInfoSearchRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DiseaseServiceRpc diseaseServiceRpc;
    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Override
    public Object run(Binding binding) {
        Map<String, Object> param = binding.getVariables();
        JSONObject paramJson = JsonUtil.parseObject(JsonUtil.toJSONString(param));
        Long drugskuId = paramJson.getLong("drugskuId");
        String querySentence = paramJson.getString("queryWord");
        Map resMap = new HashMap();
        if(drugskuId == null && StringUtil.isBlank(querySentence)){
            return resMap;
        }
        String pin = paramJson.getString("pin");
        Double lat = paramJson.getDouble("lat");
        Double lon = paramJson.getDouble("lon");
        Integer channel = paramJson.getInteger("channel");
        //接口文档：https://joyspace.jd.com/pages/X1C5PbnZ7BT2VGWa1swL
        String sceneCode = "goodsDetailDoctorConsultList";
        Map<String, Object> searchParamMap = this.searchParamMap(paramJson);
        Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search(sceneCode, searchParamMap);
        if (Objects.isNull(searchResult)) {
            return resMap;
        }
        resMap.put("reportABSet", searchResult.get("reportABSet"));
        if (Objects.isNull(searchResult.get("doctorInfoList"))) {
            return resMap;
        }
        List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
        List<Long> doctorIds = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
        if(CollectionUtil.isEmpty(doctorIds)){
            return resMap;
        }
        String configString = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, "DOCTOR_LIST_search_doctor_list_two_in_one", "");
        // 构建医生列表上下文
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setTenantId("JD8888");
        doctorListSearchSuppor.setQueryDoctorListParam(queryDoctorListParam);
        doctorListSearchSuppor.setChannel(channel);
        doctorListSearchSuppor.setPin(pin);
        if (lat != null) {
            doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT, lat);
        }
        if (lon != null) {
            doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG, lon);
        }
        doctorListSearchSuppor.setLogId(MDC.get(SystemConstant.RX_LOGID));
        doctorListSearchSuppor.setNhpTraceLogid(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        doctorListSearchSuppor.putParamContextObject("tenantType", TenantTypeEnum.JD_JD.getCode());
        List<DoctorListItemDTO> queryResult = doctorListService.queryDoctorListFrame(configString, doctorIds, null, doctorListSearchSuppor, null);
        // 按搜索顺序重排序
        List<DoctorListItemDTO> doctorList = new LinkedList<>();
        Map<Long, DoctorListItemDTO> doctorMap = queryResult.stream().collect(Collectors.toMap(DoctorListItemDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        doctorIds.forEach(doctorId -> {
            if (doctorId != null && doctorMap.containsKey(doctorId)) {
                DoctorListItemDTO doctorItemDto = doctorMap.get(doctorId);
                doctorItemDto.setBackgroundImg(null);
                Map<String, Object> extendInfo = doctorItemDto.getExtendInfo();
                if(extendInfo != null && extendInfo.get("showServiceInfo") != null){
                    Object showServiceInfo = extendInfo.get("showServiceInfo");
                    List<DoctorServiceInfo> showServiceInfoJson = JsonUtil.parseArray(JsonUtil.toJSONString(showServiceInfo), DoctorServiceInfo.class);
                    Iterator<DoctorServiceInfo> iterator = showServiceInfoJson.iterator();
                    while (iterator.hasNext()){
                        //二合一页面推荐医生，只展示图文入口，所有在这里屏蔽其他数据
                        DoctorServiceInfo doctorServiceInfo = iterator.next();
                        String key = doctorServiceInfo.getServiceTypeId() + "-" + doctorServiceInfo.getBusinessType();
                        //只要是图文服务都展示服务价格标签
                        if("1-0".equals(key)){
                            String jumpUrl = doctorServiceInfo.getJumpUrl();
                            //点击跳转时需要拼接上药品信息
                            if(StringUtil.isNotBlank(jumpUrl) && drugskuId != null){
                                jumpUrl = jumpUrl + "&drugskuId=" + drugskuId;
                                doctorServiceInfo.setJumpUrl(jumpUrl);
                            }
                        } else {
                            iterator.remove();
                        }

                    }

                    extendInfo.put("showServiceInfo", showServiceInfoJson);
                }
                doctorList.add(doctorItemDto);
            }
        });
        resMap.put("doctorList", doctorList);
        Map<String, Object> extendInfo = doctorListSearchSuppor.getExtendInfo();
        resMap.put("extendInfo", extendInfo);
        resMap.put("title", "更多专家推荐");
        String searchQuery =  querySentence;
        if(StringUtil.isBlank(querySentence)){
            Object queryExplain = searchResult.get("queryExplain");
            if(queryExplain != null){
                JSONObject queryExplainJson = JsonUtil.parseObject(JsonUtil.toJSONString(queryExplain));
                searchQuery = queryExplainJson.getString("searchQuery");
            }

        }
        String titleIcon = "https://m.healthjd.com/doctorHospitalList/1?saveDoctorListClickHistory=true";
        if(StringUtil.isNotBlank(searchQuery)){
            titleIcon = titleIcon + "&querySentence=" + searchQuery;
        }
        resMap.put("titleJumpUrl", titleIcon);
        return resMap;
    }

    private Map<String, Object> searchParamMap(JSONObject paramJson){
        Long drugskuId = paramJson.getLong("drugskuId");
        String querySentence = paramJson.getString("queryWord");
        String pin = paramJson.getString("pin");
        Double lat = paramJson.getDouble("lat");
        Double lon = paramJson.getDouble("lon");
        Integer pageSize = paramJson.getInteger("pageSize");
        Map<String, Object> searchParamMap = new HashMap<>();
        if(StringUtil.isNotBlank(pin)){
            searchParamMap.put("pin", pin);
        } else {
            searchParamMap.put("uuid", UUID.randomUUID().toString());
        }
        searchParamMap.put("pageNo", 1);
        if(StringUtil.isNotBlank(querySentence)){
            searchParamMap.put("querySentence", querySentence);
        }
        searchParamMap.put("pageSize", pageSize != null ? pageSize : 3);
        searchParamMap.put("templateCode", "goodsHomePageDoctorConsultEntry");

        Map<String, Object> coordinate = new HashMap<>();
        coordinate.put("longitude", lon);
        coordinate.put("latitude", lat);
        Map<String, Object> ext = new HashMap<>();
        if (drugskuId != null) {
            Map<String, Object> skuInfo = new HashMap<>();
            skuInfo.put("skuId", drugskuId);
            ext.put("skuInfo", skuInfo);
        }
        ext.put("coordinate", coordinate);
        searchParamMap.put("ext", ext);
        Set<Integer> doctorServiceTypeIds = new HashSet<>();
        doctorServiceTypeIds.add(1);
        searchParamMap.put("doctorServiceTypeIds", doctorServiceTypeIds);
        return searchParamMap;
    }
}
