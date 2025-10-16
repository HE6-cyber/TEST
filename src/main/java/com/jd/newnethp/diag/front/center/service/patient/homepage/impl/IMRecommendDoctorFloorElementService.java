package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 预问诊、IM页推荐医生
 *
 * @author dupenglun
 * @date 2021-09-07 14:09
 */
@Service("IMRecommendDoctor")
public class IMRecommendDoctorFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 泛化调用服务
     */
    @Autowired
    private GenericService genericService;

    /**
     * 主数据-搜索医生
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 推荐医生
     */
    private static final String DOCTOR_RECOMMEND_GENERIC_ID = "20";

    private static final String RECOMMEND_ORDER_QUOTA = "预问诊页_推荐医生有序结果";

    private static final String RECOMMEND_NO_ORDER_QUOTA = "预问诊页_推荐医生无序结果";

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private DoctorListService doctorListService;

    @Override
    @SentinelResource(value = "recommendDoctorFloor", defaultFallback = "iMRecommendDoctorFallback", exceptionsToIgnore = {Throwable.class})
    @JProfiler(jKey = "newnethp-diag-front-center.IMRecommendDoctorFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("sceneCode") == null) {
            logger.info("IMRecommendDoctorFloorElementService-->getElement sceneCode is null");
            return null;
        }
        String userPin = map.get("pin") == null ? "" : map.get("pin").toString();
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId(DOCTOR_RECOMMEND_GENERIC_ID);
        JSONObject paramsJson = new JSONObject();
        List params = new ArrayList<>();
        String sceneCode = map.get("sceneCode").toString();
        Object doctorNum = map.get("doctorNum");
        if (doctorNum != null) {
            map.put("doctorNum", getRecDoctorNumByCig(sceneCode, (int) doctorNum));
        }
        params.add(sceneCode);
        params.add(map);
        paramsJson.put("queryParam", params);
        //参数
        genericDTO.setGenericParam(paramsJson.toJSONString());
        logger.info("IMRecommendDoctorFloorElementService-->getElement genericDTO:{}", JsonUtil.toJSONString(genericDTO));
        //泛化调用算法推荐医生接口
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
        logger.info("IMRecommendDoctorFloorElementService-->getElement resMap:{}", JsonUtil.toJSONString(resMap));
        if (resMap == null || resMap.get("resKey") == null) {
            return null;
        }
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOList =
                JSONArray.parseArray(resMap.get("resKey").toString(), DoctorRecommendRankDTO.class);
        if (CollectionUtil.isEmpty(doctorRecommendRankDTOList)) {
            return null;
        }
        //增加测试医生的判断
        String testId=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DOCTOR_TEST_ID_LIST);
        if(StringUtil.isNotBlank(testId)){
            DoctorRecommendRankDTO dto= doctorRecommendRankDTOList.get(0);
            doctorRecommendRankDTOList.addAll(0,Arrays.stream(testId.split(FrontConstant.SYMBAL_COMMA)).map(item->{
                DoctorRecommendRankDTO itemVo=new DoctorRecommendRankDTO();
                BeanUtils.copyProperties(dto,itemVo);
                itemVo.setDoctorId(item);
                return itemVo; }
            ).collect(Collectors.toList()));
        }
        String traceId = null;
        List<Long> doctorIds = new ArrayList<>();
        for (DoctorRecommendRankDTO doctorRecommendRankDTO : doctorRecommendRankDTOList) {
            if (StringUtil.isNotBlank(doctorRecommendRankDTO.getDoctorId())) {
                doctorIds.add(Long.parseLong(doctorRecommendRankDTO.getDoctorId()));
            }
            if (StringUtil.isNotBlank(doctorRecommendRankDTO.getTraceId()) && StringUtil.isBlank(traceId)) {
                traceId = doctorRecommendRankDTO.getTraceId();
            }
        }
        logger.info("IMRecommendDoctorFloorElementService-->getElement doctorIds:{}", JsonUtil.toJSONString(doctorIds));
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT,map.get("lat"));
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG,map.get("lon"));
        // 放入用户pin，后续AB需要使用
        doctorListSearchSuppor.setPin(userPin);
        //调用批量查询医生接口
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, TenantTypeEnum.JD_JD.getCode());
        logger.info("IMRecommendDoctorFloorElementService-->getElement doctorInfoClientDTOS:{}", JsonUtil.toJSONString(doctorInfoClientDTOS));
        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            return null;
        }

        List<DoctorListItemDTO> doctorItemList = Lists.newLinkedList();
        doctorInfoClientDTOS.forEach(doctorInfo -> {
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
            doctorItemList.add(doctorListItem);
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
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfoClientDTOS, doctorListSearchSuppor, doctorItemList);

        if (CollectionUtil.isEmpty(doctorItemList)) {
            return null;
        }
        logger.info("IMRecommendDoctorFloorElementService -> getElement, doctorInfoClientDTOS={}", JSON.toJSONString(doctorInfoClientDTOS));
        List<IMRecommendDoctorListItem> imRecommendDoctorListItems = new ArrayList<>();

//        String quota = RECOMMEND_ORDER_QUOTA;
        boolean orderFlag = grayscaleService.simpleGrayscale(GrayscaleConstants.RECOMMEND_DOCTOR_ORDER, userPin, false);
        if(orderFlag){
            Map<Long,IMRecommendDoctorListItem> mapRecommendDoctor = new HashMap();
            for (DoctorListItemDTO doctorListItemDTO : doctorItemList) {
                if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                    continue;
                }
                IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
                BeanUtil.copyProperties(doctorListItemDTO, imRecommendDoctorListItem);
                imRecommendDoctorListItem.setTraceId(traceId);
                mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(),imRecommendDoctorListItem);
            }
            //白名单医生放前面
            if(!StringUtil.isBlank(testId)){
                String[] doctorIdStrs = testId.split(FrontConstant.SYMBAL_COMMA);
                for (String doctorIdStr : doctorIdStrs){
                    Long doctorId = Long.valueOf(doctorIdStr);
                    if (mapRecommendDoctor.containsKey(doctorId)){
                        imRecommendDoctorListItems.add(mapRecommendDoctor.get(doctorId));
                        doctorIds.remove(doctorId);
                    }

                }

            }
            for (Long doctorId : doctorIds){
                if(mapRecommendDoctor.containsKey(doctorId)){
                    imRecommendDoctorListItems.add(mapRecommendDoctor.get(doctorId));
                }
            }
        }else {
//            quota = RECOMMEND_NO_ORDER_QUOTA;
            for (DoctorListItemDTO doctorListItemDTO : doctorItemList) {
                if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                    continue;
                }
                IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
                BeanUtil.copyProperties(doctorListItemDTO, imRecommendDoctorListItem);
                imRecommendDoctorListItem.setTraceId(traceId);
                imRecommendDoctorListItems.add(imRecommendDoctorListItem);
            }
        }
//        Map<String, Object> businessMap = new HashMap<>();
//        businessMap.put("traceId", traceId);
//        businessMap.put("recommendList", JsonUtil.toJSONString(doctorIds));
//        final  String finalQuata = quota;
//        CompletableFuture.runAsync(LogIdTtlRunable.get(() -> {
//            LogSDKUtil.addCountMonitor("com.jd.newnethp.diag.front.center.service.patient.homepage.impl.IMRecommendDoctorFloorElementService.getElement",
//                    finalQuata, userPin, businessMap);
//        }), threadPoolTaskExecutor);

        logger.info("IMRecommendDoctorFloorElementService-->getElement imRecommendDoctorListItems:{}", JsonUtil.toJSONString(imRecommendDoctorListItems));
        return imRecommendDoctorListItems;
    }

    /**
     * 获取需要推荐的医生数量
     *
     * @param sceneCode
     * @param doctorNum
     * @return
     */
    private Integer getRecDoctorNumByCig(String sceneCode, int doctorNum) {
        String recDoctorCigBySceneCodeString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.RECOMMENDED_DOCTOR_CONFIG_BY_SCENE_CODE, "");
        if (StringUtils.isBlank(recDoctorCigBySceneCodeString)) {
            return doctorNum;
        }
        JSONObject recDoctorCigBySceneCode = JSON.parseObject(recDoctorCigBySceneCodeString);
        JSONObject recDoctorCigJson = recDoctorCigBySceneCode.getJSONObject(sceneCode);
        if (recDoctorCigJson == null) {
            return doctorNum;
        }
        Integer doctorNumConfig = recDoctorCigJson.getInteger("doctorNum");
        return doctorNumConfig == null ? doctorNum : doctorNumConfig;
    }

    /**
     *
     * 返回成功，无数据
     */
    public Object iMRecommendDoctorFallback() {
        logger.warn("IMRecommendDoctorFloorElementService-->iMRecommendDoctorFallback limit");
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_RECOMMENDDOCTORFLOORELEMENT_KEY, "IMRecommendDoctorFloorElementService.getElement");
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVICE_LIMIT);
    }
}
