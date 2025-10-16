package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.RecommendDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 推荐医生接口实现
 *
 * @author chenweixu3
 * @date 2022/4/7 11:08 AM
 **/
@Service
public class RecommendDoctorServiceImpl implements RecommendDoctorService {

    /**
     * 日志
     */
    private final static Logger logger = LogUtil.getLogger(RecommendDoctorServiceImpl.class);

    @Autowired
    private GenericService genericService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorListService doctorListService;

    @Override
    public List<IMRecommendDoctorListItem> commonRecommendDoc(GenericDTO genericDTO) {
        // 参数校验
        checkParam(genericDTO);
        // 泛化调用
        logger.info("RecommendDoctorServiceImpl#commonRecommendDoc -> genericDTO:{}", JsonUtil.toJSONString(genericDTO));
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
        logger.info("RecommendDoctorServiceImpl#commonRecommendDoc -> resMap:{}", JsonUtil.toJSONString(resMap));
        // 泛化调用结果校验
        if (resMap == null || resMap.get("resKey") == null) {
            return null;
        }
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOList = JSONArray.parseArray(resMap.get("resKey").toString(), DoctorRecommendRankDTO.class);
        if (CollectionUtil.isEmpty(doctorRecommendRankDTOList)) {
            return null;
        }
        // 遍历结果，获取doctorIds
        String traceId = null;
        List<Long> doctorIds = new ArrayList<>();
        for (DoctorRecommendRankDTO item : doctorRecommendRankDTOList) {
            if (StringUtil.isNotBlank(item.getDoctorId())) {
                doctorIds.add(Long.parseLong(item.getDoctorId()));
            }
            if (StringUtil.isNotBlank(item.getTraceId()) && StringUtil.isBlank(traceId)) {
                traceId = item.getTraceId();
            }
        }
        logger.info("RecommendDoctorServiceImpl#commonRecommendDoc -> doctorIds:{}", JsonUtil.toJSONString(doctorIds));
        // 查询医生信息
        List<DoctorInfoClientDTO> doctorInfoClientDTOs = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, TenantTypeEnum.JD_JD.getCode());
        logger.info("RecommendDoctorServiceImpl#commonRecommendDoc -> doctorInfoClientDTOS:{}", JsonUtil.toJSONString(doctorInfoClientDTOs));
        if (CollectionUtil.isEmpty(doctorInfoClientDTOs)) {
            return null;
        }
        // 属性转换，放入map
        List<DoctorListItemDTO> doctorListItemDTOs = Lists.newLinkedList();
        // 调用组件，构建医生信息
        DoctorListSearchSupportDTO doctorListSearchSupport = new DoctorListSearchSupportDTO();
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT,genericDTO.getLat());
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG,genericDTO.getLon());
        doctorInfoClientDTOs.forEach(doctorInfo -> {
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = new ArrayList<>();
                doctorInfo.getDoctorServiceInfoList().forEach(doctorServiceInfoClientDTO -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                    serviceInfo.setJdPrice(doctorServiceInfoClientDTO.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                });
                doctorListItem.setServiceList(servicesList);
            }
            doctorListItemDTOs.add(doctorListItem);
        });
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.IM_RECOMMEND_DOCTOR_LIST, "");
        if (StringUtil.isBlank(stringConfig)) {
            return null;
        }
        Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
        if (MapUtils.isEmpty(configMap) || Objects.isNull(configMap.get(DoctorListConfigConstants.FLOOR_SHOW))) {
            return null;
        }
        List<String> doctorListComponentList = (List<String>) configMap.get(DoctorListConfigConstants.FLOOR_SHOW);
        doctorListSearchSupport.setDoctorListConfig(configMap);
        doctorListSearchSupport.setDoctorModuleList(doctorListComponentList);
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfoClientDTOs, doctorListSearchSupport, doctorListItemDTOs);

        if (CollectionUtil.isEmpty(doctorListItemDTOs)) {
            return null;
        }
        // 根据算法推荐排序
        List<IMRecommendDoctorListItem> imRecommendDoctorListItems = new ArrayList<>();
        Map<Long, IMRecommendDoctorListItem> mapRecommendDoctor = new HashMap();
        for (DoctorListItemDTO doctorListItemDTO : doctorListItemDTOs) {
            if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                continue;
            }
            IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
            BeanUtil.copyProperties(doctorListItemDTO, imRecommendDoctorListItem);
            imRecommendDoctorListItem.setTraceId(traceId);
            mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(), imRecommendDoctorListItem);
        }
        for (Long doctorId : doctorIds){
            if (mapRecommendDoctor.containsKey(doctorId)) {
                imRecommendDoctorListItems.add(mapRecommendDoctor.get(doctorId));
            }
        }
        logger.info("RecommendDoctorServiceImpl#commonRecommendDoc -> imRecommendDoctorListItems:{}", JsonUtil.toJSONString(imRecommendDoctorListItems));
        return imRecommendDoctorListItems;
    }

    @Override
    public List<DoctorRecommendRankDTO> generalizationCallRecommend(String genericId, Map param) {
        GenericDTO genericDTO = new GenericDTO();
        genericDTO.setGenericId(genericId);
        JSONObject paramsJson = new JSONObject();
        List<Object> params = new ArrayList<>();
        params.add(param.get("sceneCode").toString());
        params.add(param);
        paramsJson.put("queryParam", params);
        genericDTO.setGenericParam(paramsJson.toJSONString());
        logger.info("RecommendDoctorServiceImpl->generalizationCallRecommend->genericDTO={}", JsonUtil.toJSONString(genericDTO));
        Map<String,Object> result = genericService.getGenericResult(genericDTO);
        logger.info("RecommendDoctorServiceImpl->generalizationCallRecommend->result={}", JsonUtil.toJSONString(result));
        if (Objects.isNull(result) || Objects.isNull(result.get("resKey"))) {
            return null;
        }
        return JSONArray.parseArray(result.get("resKey").toString(), DoctorRecommendRankDTO.class);
    }

    @Override
    public List<DoctorListItemDTO> buildRecommendDoctorInfoList(String config, List<Long> doctorIds, Map param) {
        //调用批量查询医生接口
        List<DoctorInfoClientDTO> doctorInfos = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, TenantTypeEnum.JD_JD.getCode());
        logger.info("RecommendDoctorServiceImpl->buildRecommendDoctorInfoList->doctorInfos={}", JsonUtil.toJSONString(doctorInfos));
        if (CollectionUtil.isEmpty(doctorInfos)) {
            return null;
        }
        List<DoctorListItemDTO> doctorListItemDtos = Lists.newLinkedList();
        //调用组件，构建医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT, param.get("lat"));
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG, param.get("lon"));
        doctorInfos.forEach(doctorInfo -> {
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = Lists.newArrayListWithCapacity(8);
                doctorInfo.getDoctorServiceInfoList().forEach(doctorServiceInfoClientDTO -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                    serviceInfo.setJdPrice(doctorServiceInfoClientDTO.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                });
                doctorListItem.setServiceList(servicesList);
            }
            doctorListItemDtos.add(doctorListItem);
        });
        if (StringUtil.isBlank(config)) {
            return null;
        }
        Map<String, Object> configMap = JsonUtil.parseObject(config, Map.class);
        if (MapUtils.isEmpty(configMap) || Objects.isNull(configMap.get(DoctorListConfigConstants.FLOOR_SHOW))) {
            return null;
        }
        List<String> doctorListComponentList = (List<String>) configMap.get(DoctorListConfigConstants.FLOOR_SHOW);
        doctorListSearchSuppor.setDoctorListConfig(configMap);
        doctorListSearchSuppor.setDoctorModuleList(doctorListComponentList);
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfos, doctorListSearchSuppor, doctorListItemDtos);

        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return null;
        }
        return doctorListItemDtos;
    }

    private void checkParam(GenericDTO genericDTO) {
        // 校验参数
        logger.info("RecommendDoctorServiceImpl#checkParam -> genericDTO:{}", JsonUtil.toJSONString(genericDTO));
        if (genericDTO == null || StringUtil.hasBlank(genericDTO.getGenericId(), genericDTO.getGenericParam(), genericDTO.getPin())) {
            logger.info("RecommendDoctorServiceImpl#checkParam -> genericDTO has blank field");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject genericParam = JsonUtil.parseObject(genericDTO.getGenericParam());
        String sceneCode = genericParam.getString("sceneCode");
        JSONObject paramJson = JsonUtil.parseObject(genericParam.getString("paramJson"));
        if (StringUtil.isBlank(sceneCode) ||
                StringUtil.hasBlank(paramJson.getString("patientId"), paramJson.getString("useScene")) ||
                paramJson.getInteger("recommendCount") == null
        ) {
            logger.info("RecommendDoctorServiceImpl#checkParam -> genericParam has blank field");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 补全用户pin
        paramJson.put("pin", genericDTO.getPin());
        // 组装返回数据
        JSONObject paramsJson = new JSONObject();
        List<Object> params = new ArrayList<>();
        params.add(sceneCode);
        params.add(JsonUtil.parseObject(paramJson.toJSONString(), Map.class));
        paramsJson.put("queryParam", params);
        genericDTO.setGenericParam(paramsJson.toJSONString());
    }

}