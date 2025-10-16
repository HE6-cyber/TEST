package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.ColorRequest;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.JdDoctorRecommendService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 京医速诊落地页,医生列表信息查询服务
 *
 * @author jianyuxia
 * @date 2022/3/28 2:47 下午
 */
@Service
public class JdDoctorRecommendServiceImpl implements JdDoctorRecommendService {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 互医AI,医生推荐服务
     */
    @Resource
    private NethpAICenterRpc nethpAICenterRpc;

    /**
     * 医生信息接口文档
     * https://cf.jd.com/pages/viewpage.action?pageId=400959756
     */
    @Resource
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;
    /**
     * 缓存过期时间
     */
    private static final Integer cacheTime = 2;

    /**
     * ducc配置
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 医院信息查询服务
     */
    @Resource
    private HospitalInfoSearchExportClient hospitalInfoSearchExportClient;

    /**
     * 缓存服务
     */
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private DoctorListService doctorListService;

    /**
     * 京医速诊落地页,医生列表信息
     * 1 rpc查询推荐医生列表接口（推荐组计相坤提供: https://cf.jd.com/pages/viewpage.action?pageId=658221584）
     * 2 查询主数据接口，补全医生信息：医生信息，大头像，医院名称跳转地址等 (https://cf.jd.com/pages/viewpage.action?pageId=400959756)
     * 3 缓存医生信息（1分钟）
     * 4 组装返回数据
     */
    @Override
    public List<DoctorRecommendResultDTO> queryJdDoctorRecommendList(Map map) {
        logger.info("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList start map:{}", JsonUtil.toJSONString(map));
        paramCheck(map);
        List<DoctorRecommendResultDTO> resultList = new ArrayList<>();
        ColorRequest jsfGwRequest = new ColorRequest(map);
        JSONObject jsonObject = JsonUtil.parseObject(jsfGwRequest.getBody());
        String userPin = jsfGwRequest.getPin();
        String departId = jsonObject.getString("departId");
        Integer recommendCount = jsonObject.getInteger("recommendCount");
        String sceneCode = jsonObject.getString("sceneCode");
        String tenantId = jsonObject.getString("tenantId");

        List<Long> doctorIds = new ArrayList<>();
        List<DoctorInfoClientDTO> doctorBaseList = new ArrayList<>();

        Map param = new HashMap();
        // 首页改版二期-登录后置，无pin传入设备号
        if (StringUtil.isNotBlank(userPin)) {
            param.put("pin", userPin);
        } else {
            String deviceNo = DeviceNumUtil.getDeviceNumFromRequest(DeviceNumUtil.getAgent(map));
            if (StringUtil.isNotBlank(deviceNo)) {
                param.put("deviceNo", deviceNo);
            }
        }
        param.put("departId", departId);
        param.put("recommendCount", recommendCount);
        param.put("useScene", "homePage");
        // 查询医生推荐列表
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOS = nethpAICenterRpc.doctorRecommend(sceneCode, param);
        logger.info("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList doctorRecommendRankDTOS:{}", JsonUtil.toJSONString(doctorRecommendRankDTOS));
        Map<Long, String> doctorOnlineMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(doctorRecommendRankDTOS)) {
            for (DoctorRecommendRankDTO dto : doctorRecommendRankDTOS) {
                Long doctorId = null;
                if (StringUtil.isNotBlank(dto.getDoctorId())) {
                    doctorId = Long.parseLong(dto.getDoctorId());
                    doctorOnlineMap.put(doctorId, dto.getOnline());
                    // 查缓存
                    String redisDoctorInfo = jimRedisService.get(RedisConstant.RECOMMEND_DOCTOR_INFO_CACHE_PREFIX + doctorId);
                    if (StringUtil.isBlank(redisDoctorInfo)) {
                        // 缓存null
                        doctorIds.add(doctorId);
                        continue;
                    }
                    DoctorInfoClientDTO redisDoctorInfoClientDTO = JsonUtil.parseObject(redisDoctorInfo, DoctorInfoClientDTO.class);
                    doctorBaseList.add(redisDoctorInfoClientDTO);
                }
            }
        }
        // 根据医生id批量查询医生信息
        List<DoctorInfoClientDTO> doctorBaseDTOS = queryDoctorInfoByIdList(doctorIds, tenantId);
        logger.info("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList doctorBaseDTOS:{}", JsonUtil.toJSONString(doctorBaseDTOS));

        // 缓存
        doctorBaseDTOS.forEach(doctorModule -> {
            try {
                String key = RedisConstant.RECOMMEND_DOCTOR_INFO_CACHE_PREFIX + doctorModule.getDocId();
                jimRedisService.setEx(key, JsonUtil.toJSONString(doctorModule), cacheTime, TimeUnit.MINUTES);
            } catch (Exception e) {
                logger.error("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList --> cacheDoctor error ", e);
            }
        });

        doctorBaseList.addAll(doctorBaseDTOS);

        if (CollectionUtil.isEmpty(doctorBaseList)) {
            return null;
        }
        // 查询医院跳转信息 key:医院id，value：跳转连接
        Map<Long, String> doctorHospitalTurnOutUrl = queryDoctorHospitalTurnOutUrl(doctorBaseList);

        List<DoctorListItemDTO> doctorListItemDtos = Lists.newLinkedList();
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT,jsonObject.get("lat"));
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG,jsonObject.get("lon"));
        doctorBaseList.forEach(doctorInfo -> {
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
            doctorListItemDtos.add(doctorListItem);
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
        doctorListSearchSuppor.setDoctorListConfig(configMap);
        doctorListSearchSuppor.setDoctorModuleList(doctorListComponentList);
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorBaseList, doctorListSearchSuppor, doctorListItemDtos);

        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return null;
        }

        // 组装返回数据
        Map<Long, DoctorRecommendResultDTO> mapRecommendDoctor = buildResultData(doctorListItemDtos, doctorOnlineMap, doctorBaseList, doctorHospitalTurnOutUrl);
        logger.info("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList mapRecommendDoctor:{}", JsonUtil.toJSONString(mapRecommendDoctor));
        for (DoctorRecommendRankDTO doctorRecommendRankDTO : doctorRecommendRankDTOS) {
            String doctorId = doctorRecommendRankDTO.getDoctorId();
            if (mapRecommendDoctor.containsKey(Long.parseLong(doctorId))) {
                DoctorRecommendResultDTO recommendResultDTO = mapRecommendDoctor.get(Long.parseLong(doctorId));
                recommendResultDTO.setDoctorId(Long.parseLong(doctorId));
                boolean notReturnPin = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "queryJdDoctorRecommendList_not_return_pin", true);
                if (notReturnPin) {
                    recommendResultDTO.setDoctorPin(doctorRecommendRankDTO.getDoctorPin());
                }
                resultList.add(recommendResultDTO);
            }
        }
        logger.info("JdDoctorRecommendServiceImpl-> queryJdDoctorRecommendList resultList:{}", JsonUtil.toJSONString(resultList));
        return resultList;
    }

    /**
     * 组装参数
     *
     * @param doctorListItemDtos
     * @param doctorOnlineMap
     * @param doctorBaseList
     * @param doctorHospitalTurnOutUrl
     * @return Map<doctorId, DoctorRecommendResultDTO>
     */
    private Map<Long, DoctorRecommendResultDTO> buildResultData(List<DoctorListItemDTO> doctorListItemDtos, Map<Long, String> doctorOnlineMap, List<DoctorInfoClientDTO> doctorBaseList, Map<Long, String> doctorHospitalTurnOutUrl) {
        logger.info("JdDoctorRecommendServiceImpl-> buildResultData param doctorListItemDtos:{},doctorOnlineMap:{},doctorBaseList:{},doctorHospitalTurnOutUrl:{}", JsonUtil.toJSONString(doctorListItemDtos), JsonUtil.toJSONString(doctorOnlineMap), JsonUtil.toJSONString(doctorBaseList), JsonUtil.toJSONString(doctorHospitalTurnOutUrl));
        Map<Long, DoctorRecommendResultDTO> mapRecommendDoctor = new HashMap<>();

        // 医生大图map
        Map<Long, List<DoctorInfoClientDTO>> promotionalPhotoMap = doctorBaseList.stream().collect(Collectors.groupingBy(DoctorInfoClientDTO::getDocId));
        logger.info("JdDoctorRecommendServiceImpl-> buildResultData promotionalPhotoMap:{}", JsonUtil.toJSONString(promotionalPhotoMap));

        for (DoctorListItemDTO doctorListItemDTO : doctorListItemDtos) {
            Long doctorId = doctorListItemDTO.getDoctorId();
            Long hospitalId = doctorListItemDTO.getHospitalInfo().getHospitalId();

            DoctorRecommendResultDTO doctorRecommendResultDTO = new DoctorRecommendResultDTO();
            BeanUtil.copyProperties(doctorListItemDTO, doctorRecommendResultDTO);

            // 补充是否在线
            if(doctorOnlineMap != null && doctorOnlineMap.containsKey(doctorId)){
                doctorRecommendResultDTO.getDoctorInfo().setOnline(doctorOnlineMap.get(doctorId));
            }

            // 补充医生大图
            if (promotionalPhotoMap.containsKey(doctorId) && CollectionUtil.isNotEmpty(promotionalPhotoMap.get(doctorId))) {
                logger.info("JdDoctorRecommendServiceImpl-> buildResultData DoctorInfoClientDTO:{}",JsonUtil.toJSONString(promotionalPhotoMap.get(doctorId).get(0)));
                JSONObject extAttrJson = JsonUtil.parseObject(promotionalPhotoMap.get(doctorId).get(0).getExtAttr());
                logger.info("JdDoctorRecommendServiceImpl-> buildResultData extAttrJson:{}",extAttrJson);
                if(Objects.nonNull(extAttrJson) && extAttrJson.containsKey("promotionalPhoto")){
                    String promotionalPhoto = extAttrJson.getString("promotionalPhoto");
                    doctorRecommendResultDTO.getDoctorInfo().setPromotionalPhoto(StringUtil.isNotBlank(promotionalPhoto) ? promotionalPhoto : "");
                }
            }

            // 补充医院跳转连接信息
            if (doctorHospitalTurnOutUrl != null && doctorHospitalTurnOutUrl.containsKey(hospitalId)) {
                doctorRecommendResultDTO.getHospitalInfo().setHospitalTurnOutUrl(doctorHospitalTurnOutUrl.get(hospitalId));
            }
            logger.info("JdDoctorRecommendServiceImpl-> buildResultData doctorRecommendResultDTO:{}",JsonUtil.toJSONString(doctorRecommendResultDTO));
            mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(), doctorRecommendResultDTO);
        }
        return mapRecommendDoctor;
    }

    /**
     * 调主数据接口，查询医生信息
     *
     * @param doctorIds
     * @param tenantId
     */
    private List<DoctorInfoClientDTO> queryDoctorInfoByIdList(List<Long> doctorIds, String tenantId) {
        logger.info("JdDoctorRecommendServiceImpl-> queryDoctorInfoByIdList param tenantId:{},doctorIds = {}", tenantId, JsonUtil.toJSONString(doctorIds));
        List<DoctorInfoClientDTO> doctorInfoClientResult = new ArrayList<>();
        if (!CollectionUtils.isEmpty(doctorIds)) {
            DoctorBatchClientParam doctorBatchClientParam = new DoctorBatchClientParam();
            doctorBatchClientParam.setDoctorIdSet(new HashSet<>(doctorIds));
            doctorBatchClientParam.setTenantId(tenantId);
            JsfResult<List<DoctorInfoClientDTO>> listJsfResult = doctorInfoSearchExportClient.queryDoctorInfoByIdList(doctorBatchClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("JdDoctorRecommendServiceImpl-> queryDoctorInfoByIdList listJsfResult = {}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                List<DoctorInfoClientDTO> doctorBaseDTOList = listJsfResult.getData();
                if (doctorBaseDTOList != null && doctorBaseDTOList.size() > 0) {
                    doctorInfoClientResult = doctorBaseDTOList;
                }
            }
        }
        logger.info("JdDoctorRecommendServiceImpl-> queryDoctorInfoByIdList result doctorInfoClientResult = {}", JsonUtil.toJSONString(doctorInfoClientResult));
        return doctorInfoClientResult;
    }

    /**
     * 医生列表中，医院名称可点击，获取相应的跳转连接
     *
     * @param doctorBaseList
     */
    private Map<Long, String> queryDoctorHospitalTurnOutUrl(List<DoctorInfoClientDTO> doctorBaseList) {
        logger.info("JdDoctorRecommendServiceImpl-> queryDoctorHospitalTurnOutUrl param doctorBaseList = {}", JsonUtil.toJSONString(doctorBaseList));
        Map<Long, String> doctorHospitalTurnOutUrl = new HashMap<>();
        if (CollectionUtil.isEmpty(doctorBaseList)) {
            return doctorHospitalTurnOutUrl;
        }
        // 取医院id
        List<Long> hospitalIdList = doctorBaseList.stream().map(DoctorInfoClientDTO::getHospitalId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(hospitalIdList)) {
            return doctorHospitalTurnOutUrl;
        }
        // 去重
        hospitalIdList = hospitalIdList.stream().distinct().collect(Collectors.toList());
        HospitalInfoListQueryClientParam param = new HospitalInfoListQueryClientParam();
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setHospitalIdSet(new HashSet<>(hospitalIdList));
        NhpClientInfo clientInfo = RxClientUtil.getNhpClientInfo();
        // rpc接口调用
        JsfResult<Pagination<HospitalDetailInfoClientDTO>> hospitalInfoJfsResult = hospitalInfoSearchExportClient.queryHospitalInfoListFromEs(param, clientInfo);
        logger.info("JdDoctorRecommendServiceImpl-> queryDoctorHospitalTurnOutUrl hospitalInfoJfsResult = {}", JsonUtil.toJSONString(hospitalInfoJfsResult));

        if (hospitalInfoJfsResult != null && BusinessErrorCode.SUCCESS.getCode().equals(hospitalInfoJfsResult.getCode()) && hospitalInfoJfsResult.getData() != null) {
            List<HospitalDetailInfoClientDTO> hospitalDetailInfoClientDTOList = hospitalInfoJfsResult.getData().getData();
            if (hospitalDetailInfoClientDTOList != null && hospitalDetailInfoClientDTOList.size() > 0) {

                for (HospitalDetailInfoClientDTO dto : hospitalDetailInfoClientDTOList) {
                    // 组装返回数据
                    doctorHospitalTurnOutUrl.put(dto.getHospitalId(), dto.getTurnOutwardUrl());
                }
            }
        }
        return doctorHospitalTurnOutUrl;
    }

    /**
     * 入参校验
     * @param map
     */
    private void paramCheck(Map map) {
        if (map == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ColorRequest jsfGwRequest = new ColorRequest(map);
        JSONObject jsonObject = JsonUtil.parseObject(jsfGwRequest.getBody());
        if (Objects.isNull(jsonObject)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 首页改版二期-登录后置，去除pin校验
//        String userPin = jsfGwRequest.getPin();
//        if (StringUtil.isBlank(userPin)) {
//            throw BusinessException.asBusinessException(BusinessErrorCode.INVALID_PIN);
//        }
        if (!jsonObject.containsKey("departId") || StringUtil.isBlank(jsonObject.getString("departId"))) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "departId为空");
        }
        if (!jsonObject.containsKey("recommendCount") || jsonObject.getInteger("recommendCount") == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "recommendCount为空");
        }
        if (!jsonObject.containsKey("sceneCode") || StringUtil.isBlank(jsonObject.getString("sceneCode"))) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "sceneCode为空");
        }
        if (!jsonObject.containsKey("tenantId") || StringUtil.isBlank(jsonObject.getString("tenantId"))) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "tenantId为空");
        }
    }
}
