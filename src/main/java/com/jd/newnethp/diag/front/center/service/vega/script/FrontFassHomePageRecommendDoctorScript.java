package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlCallable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.index.IndexService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.NethpDoctorTagRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpDoctorTagQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 互医首页推荐医生
 *
 * @author zhangyafeng1
 * @date 2024-05-13 18:47
 */
public class FrontFassHomePageRecommendDoctorScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassHomePageRecommendDoctorScript.class);

    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DoctorActiveService doctorActiveService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private IndexService indexService;
    @Autowired
    private NethpDoctorTagRpc nethpDoctorTagRpc;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public Object run(Binding binding) {
        Map result = new HashMap();
        logger.info("FrontFassHomePageRecommendDoctorScript->run->binding:{}", JsonUtil.toJSONString(binding));
        try {
            String tenantId = binding.hasVariable("tenantId") ? (String) binding.getVariable("tenantId") : null;
            String pin = binding.hasVariable("pin") ? (String) binding.getVariable("pin") : null;
            String pvId = binding.hasVariable("pvId") ? (String) binding.getVariable("pvId") : null;
            Integer departId = binding.hasVariable("departId") ? (Integer) binding.getVariable("departId") : null;
            Integer departLevel = binding.hasVariable("departLevel") ? (Integer) binding.getVariable("departLevel") : null;
            Integer channel = binding.hasVariable("channel") ? (Integer) binding.getVariable("channel") : null;
            String page = binding.hasVariable("page") ? (String) binding.getVariable("page") : null;
            String floorName = binding.hasVariable("floorName") ? (String) binding.getVariable("floorName") : null;
            String latitudeStr = binding.hasVariable("latitude") ? (String) binding.getVariable("latitude") : null;
            String longitudeStr = binding.hasVariable("longitude") ? (String) binding.getVariable("longitude") : null;
            Integer provinceId = binding.hasVariable("provinceId") ? (Integer) binding.getVariable("provinceId") : null;
            Integer cityId = binding.hasVariable("cityId") ? (Integer) binding.getVariable("cityId") : null;
            String latStr = binding.hasVariable("lat") ? (String) binding.getVariable("lat") : null;
            String lngStr = binding.hasVariable("lng") ? (String) binding.getVariable("lng") : null;
            Integer paramType = binding.hasVariable("paramType") ? (Integer) binding.getVariable("paramType") : null;
            Integer dataType = binding.hasVariable("dataType") ? (Integer) binding.getVariable("dataType") : null;
            String ip = binding.hasVariable("ip") ? (String) binding.getVariable("ip") : null;
            String agent = binding.hasVariable("agent") ? (String) binding.getVariable("agent") : null;

            Double latitude = null;
            Double longitude = null;
            Double lat = null;
            Double lng = null;
            if (StringUtil.isNotBlank(latitudeStr)) {
                latitude = Double.valueOf(latitudeStr);
            }
            if (StringUtil.isNotBlank(longitudeStr)) {
                longitude = Double.valueOf(longitudeStr);
            }
            if (StringUtil.isNotBlank(latStr)) {
                lat = Double.valueOf(latStr);
            }
            if (StringUtil.isNotBlank(lngStr)) {
                lng = Double.valueOf(lngStr);
            }


            // 先做实验
            // 如果用户未登录，用ip当做pin使用
            String expPin = Objects.nonNull(pin) ? pin : (String) binding.getVariable("ip");
            expPin = Objects.nonNull(expPin) ? expPin : UUID.randomUUID().toString();
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(expPin, "pageJdhIndex", null, true);
            logger.info("FrontFassHomePageRecommendDoctorScript->run->expPin:{}, grayResult:{}", expPin, JsonUtil.toJSONString(pageTouchstoneResult));
            Integer grayscaleResultInt = pageTouchstoneResult.getGrayscaleResultInt();
            switch (grayscaleResultInt) {
                case 4:
                    // 【新样式】+【新科室列表】+【新推荐医生列表】,由于这个脚本中只处理推荐医生列表，不涉及样式和科室列表，所以1、2、3和default处理的方式相同，4处理的方式相同
                    List<JSONObject> doctorList = getDoctorList(pin, pvId, tenantId, departLevel, departId);
                    result.put("doctorList", doctorList);
                    logger.info("FrontFassHomePageRecommendDoctorScript->run->result-new:{}", JsonUtil.toJSONString(result));
                    break;
                case 2:
                    // 【新样式】+老科室列表+老推荐医生列表
                case 3:
                    // 【新样式】+【新科室列表】+老推荐医生列表
                case 1:
                    // 老样式+老科室列表+老推荐医生列表
                default:
                    // 老样式+老科室列表+老推荐医生列表
                    HomePageDoctorInfoDTO doctorListOld = getDoctorListOld(pin, channel, page, floorName, latitude, longitude, provinceId, cityId, lat, lng, paramType, dataType, tenantId, departLevel, departId, ip, agent);
                    logger.info("FrontFassHomePageRecommendDoctorScript->run->result-old-doctorListOld:{}", JsonUtil.toJSONString(doctorListOld));
                    if (Objects.nonNull(doctorListOld)) {
                        result.put("doctorList", doctorListOld.getHomePageDoctorDetailDTOList());
                        result.put("moreDoctorButtonJumpUrl", doctorListOld.getMoreDoctorButtonJumpUrl());
                    }
                    logger.info("FrontFassHomePageRecommendDoctorScript->run->result-old:{}", JsonUtil.toJSONString(result));
            }
            result.put("grayLabel", pageTouchstoneResult.getLabel());
        } catch (Exception e) {
            logger.error("FrontFassHomePageRecommendDoctorScript->run->业务异常, binding:{}", JsonUtil.toJSONString(binding), e);
        }
        return result;
    }

    /**
     * 新的获取推荐医生列表
     *
     * @param pin
     * @param pvId
     * @param tenantId
     * @param departLevel
     * @param departId
     * @return
     */
    private List<JSONObject> getDoctorList(String pin, String pvId, String tenantId, Integer departLevel, Integer departId) {
        List<JSONObject> doctorList = new ArrayList<>();

        // 构造推荐参数
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("pin", pin);
        paramMap.put("pvId", pvId);
        paramMap.put("tenantIds", Lists.newArrayList(tenantId));

        if (Objects.equals(NumberUtil.INTEGER_ONE, departLevel)) {
            paramMap.put("departmentId", departId);
        } else {
            paramMap.put("secondDepartmentId", departId);
        }
        paramMap.put("pageSize", 4);

        // 获取推荐的医生，并提取推荐医生的id
        Map<String, Object> recommendDoctorMap = unifiedSearchPortalExportRpc.search("inHomePageDoctorSearch", paramMap);
        List<Long> recommendDoctorIdList = null;
        if (MapUtils.isNotEmpty(recommendDoctorMap) && recommendDoctorMap.containsKey("doctorInfoList")) {
            List<Map<String, Object>> recommendDoctorList = (List<Map<String, Object>>) recommendDoctorMap.get("doctorInfoList");
            if (CollectionUtil.isNotEmpty(recommendDoctorList)) {
                recommendDoctorIdList = new ArrayList<>();
                for (Map<String, Object> doctor : recommendDoctorList) {
                    recommendDoctorIdList.add(Long.valueOf((String) doctor.get("doctorId")));
                }
            }
        }
        // 通过推荐的医生，组装出参数据
        if (CollectionUtil.isNotEmpty(recommendDoctorIdList)) {
            // 先查询医生信息，后面都依赖医生的信息
            List<DoctorInfoClientDTO> doctorInfoClientDTOList = doctorSearchRpc.queryDoctorInfoByIdList(recommendDoctorIdList, tenantId);
            if (CollectionUtil.isNotEmpty(doctorInfoClientDTOList)) {

                // 先构造一部分出参数据，顺便构造查医院简称和医生在线状态的接口入参
                List<Long> fullTimeDoctorIdList = new ArrayList<>();
                List<Long> partTimeDoctorIdList = new ArrayList<>();
                Set<Long> hospitalIdSet = new HashSet<>();
                Set<Long> doctorIdSet = new HashSet<>();
                for (DoctorInfoClientDTO doctorDto : doctorInfoClientDTOList) {
                    JSONObject doctorJson = new JSONObject();
                    doctorJson.put("doctorId", doctorDto.getDocId());
                    doctorJson.put("hospitalId", doctorDto.getHospitalId());
                    doctorJson.put("doctorHeadPic", doctorDto.getDocHeadPic());
                    doctorJson.put("doctorName", doctorDto.getDocName());
                    doctorJson.put("doctorTitleName", doctorDto.getDocTitleName());
                    doctorJson.put("hospitalName", doctorDto.getHospitalName());
                    doctorJson.put("hospitalGrade", doctorDto.getHospitalGrade());

                    List<Map> tagList = new ArrayList<>();
                    doctorJson.put("doctorTagList", tagList);
                    doctorList.add(doctorJson);

                    if (Objects.equals(doctorDto.getJobType(), NumberUtil.INTEGER_ONE)) {
                        partTimeDoctorIdList.add(doctorDto.getDocId());
                    } else if (Objects.equals(doctorDto.getJobType(), NumberUtil.INTEGER_TWO)) {
                        fullTimeDoctorIdList.add(doctorDto.getDocId());
                    }
                    hospitalIdSet.add(doctorDto.getHospitalId());
                    doctorIdSet.add(doctorDto.getDocId());
                }


                // 启动任务查询医生所属医院的简称
                LogIdTtlCallable<Map<Long, String>> hospitalDescOneCallable = LogIdTtlCallable.get(() -> {
                    Map<Long, String> map = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);
                    return map;
                });

                // 启动任务查询医生在线状态
                LogIdTtlCallable<Map<Long, Boolean>> doctorOnlineCallable = LogIdTtlCallable.get(() -> {
                    Map<Long, Boolean> map = doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList, partTimeDoctorIdList);
                    return map;
                });

                // 启动任务查询医生标签
                LogIdTtlCallable<Map<Long, List<EntityTagRelationDTO>>> doctorTagCallable = LogIdTtlCallable.get(() -> {
                    NethpDoctorTagQueryParam param = new NethpDoctorTagQueryParam();
                    param.setDoctorIds(doctorIdSet);
                    Map<Long, List<EntityTagRelationDTO>> map = nethpDoctorTagRpc.queryDoctorTagAggList(param);
                    return map;
                });

                // 获取异步执行的结果
                Map<Long, String> hospitalDescOneMap = getHospitalDescOne(hospitalDescOneCallable);
                Map<Long, Boolean> doctorOnlineMap = getDoctorOnlineStatus(doctorOnlineCallable);
                Map<Long, List<EntityTagRelationDTO>> doctorTagMap = getDoctorTag(doctorTagCallable);

                //医院名称隐藏
                doctorList.forEach(temp -> {
                    // 处理在线状态
                    Boolean isOnline = doctorOnlineMap.get(temp.getLong("doctorId"));
                    if (isOnline != null && isOnline) {
                        temp.put("onlineTag", buildOnlineStatus());
                    }
                    // 处理标签
                    List<Map> tagList = (List<Map>) temp.get("doctorTagList");
                    Map map = buildTag(doctorTagMap.get((Long) temp.get("doctorId")), (Integer) temp.get("hospitalGrade"));
                    if (Objects.nonNull(map) && map.size() > 0) {
                        tagList.add(map);
                    }


                    // 设置医院简称中的第一个简称
                    temp.put("hospitalDescOne", hospitalDescOneMap.get(temp.getLong("hospitalId")));
                    // 替换医院名称
                    hospitalBaseInfoService.replaceHospital(Arrays.asList(temp), Arrays.asList("hospitalName", "hospitalDescOne"), String.valueOf(temp.getLong("hospitalId")), temp.getClass());
                });

            }
        }
        if (CollectionUtil.isEmpty(doctorList)) {
            Profiler.businessAlarm("UmpCustom_FrontFassHomePageRecommendDoctorScript", "首页推荐[新]医生没有医生，logId:" + MDC.get(SystemConstant.RX_LOGID));
        }
        return doctorList;

    }

    private Map<Long, String> getHospitalDescOne(LogIdTtlCallable<Map<Long, String>> callable) {
        Future<Map<Long, String>> hospitalDescOneFuture = threadPoolTaskExecutor.submit(callable);
        try {
            Map<Long, String> map = hospitalDescOneFuture.get(200, TimeUnit.MILLISECONDS);
            return map;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private Map<Long, Boolean> getDoctorOnlineStatus(LogIdTtlCallable<Map<Long, Boolean>> callable) {
        Future<Map<Long, Boolean>> future = threadPoolTaskExecutor.submit(callable);
        try {
            Map<Long, Boolean> map = future.get(200, TimeUnit.MILLISECONDS);
            return map;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private Map<Long, List<EntityTagRelationDTO>> getDoctorTag(LogIdTtlCallable<Map<Long, List<EntityTagRelationDTO>>> callable) {
        Future<Map<Long, List<EntityTagRelationDTO>>> future = threadPoolTaskExecutor.submit(callable);
        try {
            Map<Long, List<EntityTagRelationDTO>> map = future.get(200, TimeUnit.MILLISECONDS);
            return map;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    /**
     * 老的获取推荐医生列表，以后不做实验以后可以删除
     *
     * @param pin
     * @param channel
     * @param page
     * @param floorName
     * @param latitude
     * @param longitude
     * @param provinceId
     * @param cityId
     * @param lat
     * @param lng
     * @param paramType
     * @param dataType
     * @param tenantId
     * @param departLevel
     * @param departId
     * @return
     */
    private HomePageDoctorInfoDTO getDoctorListOld(String pin, Integer channel, String page, String floorName,
                                                   Double latitude, Double longitude,
                                                   Integer provinceId, Integer cityId, Double lat, Double lng,
                                                   Integer paramType, Integer dataType,
                                                   String tenantId, Integer departLevel, Integer departId, String ip, String
        agent) {
        Map map = new HashMap();
        Map bodyMap = new HashMap();
        bodyMap.put("channel", channel);
        bodyMap.put("page", page);
        bodyMap.put("floorName", floorName);
        bodyMap.put("latitude", latitude);
        bodyMap.put("longitude", longitude);
        bodyMap.put("provinceId", provinceId);
        bodyMap.put("cityId", cityId);
        bodyMap.put("lat", lat);
        bodyMap.put("lng", lng);
        bodyMap.put("paramType", paramType);
        bodyMap.put("dataType", dataType);
        bodyMap.put("tenantId", tenantId);
        bodyMap.put("departLevel", departLevel);
        bodyMap.put("departId", departId);

        map.put("pin", pin);
        map.put("body", JsonUtil.toJSONString(bodyMap));
        HomePageDoctorInfoDTO homePageDoctorInfoDTO = indexService.homePageInfoDoctorInfoByDepId(map);
        if (Objects.isNull(homePageDoctorInfoDTO) || CollectionUtil.isEmpty(homePageDoctorInfoDTO.getHomePageDoctorDetailDTOList())) {
            Profiler.businessAlarm("UmpCustom_FrontFassHomePageRecommendDoctorScript", "首页推荐[老]医生没有医生，logId:" + MDC.get(SystemConstant.RX_LOGID));
        }
        return homePageDoctorInfoDTO;
    }

    private static Map buildOnlineStatus() {
        Map map = new HashMap();
        map.put("tagField", "doctorOnline");
        map.put("tagType", 1);
        map.put("tagContent", "在线");
        map.put("tagUrl", "");
        map.put("tagBackgroundUrl", "");
        map.put("tagSort", 0);
        return map;
    }

    private static Map buildTag(List<EntityTagRelationDTO> doctorTagList, Integer hospitalGrade) {
        // tagId=10574 表示可处方标签，首页推荐不要这个标签，如果没查到任何标签且医生是三甲医生时，就出三甲标签
        Map map = null;
        boolean needDeallHospitalGrade3 = false;
        if (CollectionUtil.isNotEmpty(doctorTagList)) {
            EntityTagRelationDTO dto = doctorTagList.get(0);
            if (Objects.equals(dto.getTagId(), "10574")) {
                needDeallHospitalGrade3 = true;
            } else {
                map = new HashMap();
                map.put("tagContent", dto.getTagName());
            }
        }
        if (needDeallHospitalGrade3) {
            // 三甲标签按照线上原来的接口(NHFIndex_DoctorListByDepId)返回结构返回，这样前端直接能兼容，本次需求新增加的标签，就只返回tagContent字段
            if (Objects.equals(hospitalGrade, Integer.valueOf(3))) {
                map = new HashMap();
                map.put("tagContent", "三甲");
                map.put("tagSort", 1);
                map.put("tagType", 2);
            }
        }
        return map;
    }
}
