package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlCallable;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname RecommendDoctorFloorElementService
 * @Description 推荐医生楼层
 * eg:{"defaultStrategy":"recommendDoctorFloorStrategy01","rateStrategy":[{"rate":"aaa,111,bbb&200","strategy":"recommendDoctorFloorStrategy02","param":{"recommendScene":"recommendScene01"}}]}
 * @Date 2021/4/13 7:53 PM
 * @Created by xuheng
 */
@Service("recommendDoctorFloor")
public class RecommendDoctorFloorService implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private SensitiveFiltrationUtil sensitiveFiltrationUtil;

    @Autowired
    private Map<String, FloorElementService> floorElementServiceMap;
    /**
     * taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private DoctorBasicService doctorBasicService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RecommendDoctorFloorService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        //获取楼层策略配置
        String stringConfig = duccUtil.getStringConfig(DuccResource.FLOORELEMENT_SYSTEM, "recommendDoctorFloor","{\"defaultStrategy\":\"recommendDoctorFloorStrategy01\",\"rateStrategy\":[{\"rate\":\"&0\",\"strategy\":\"recommendDoctorFloorStrategy02\",\"param\":{\"recommendScene\":\"default\"}}]}");

        JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
        Object pin = map.get("pin");

        //推荐算法
        String recommendScene = null;

        Object element = null;
        if (pin != null){
            JSONArray rateList = jsonObject.getJSONArray("rateStrategy");
            if (CollectionUtil.isNotEmpty(rateList)){
                for (Object o : rateList) {
                    JSONObject object = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                    Boolean rate = cuttingFlowRate(pin.toString(), object.getString("rate"));
                    if (rate){
                        String param = object.getString("param");
                        Map map1 = JsonUtil.parseObject(param, Map.class);
                        map.putAll(map1);
                        //标记算法
                        recommendScene = (String) map.get("recommendScene");
                        FloorElementService strategy = floorElementServiceMap.get(object.getString("strategy"));
                        if (strategy != null){
                            element = strategy.getElement(map);
                        }
                        break;
                    }
                }
            }
        }

        if (element == null){
            //标记算法
            recommendScene = null;
            element = floorElementServiceMap.get(jsonObject.getString("defaultStrategy")).getElement(map);
        }

        List<DoctorBaseDTO> dtos = JsonUtil.parseArray(JsonUtil.toJSONString(element), DoctorBaseDTO.class);
        List<HomePageDoctorDetailDTO> homePageDoctorDetailDTOList = null;
        if (CollectionUtil.isNotEmpty(dtos)){
            //补充医生基础信息
            setDoctorBaseInfo(dtos);
            //获取医生评价数据
            HashMap<Long, Double> positiveByDoctorIds = getDoctorEvaluation(dtos);

            //构建楼层元素
            homePageDoctorDetailDTOList = new ArrayList<>();
            Future<String> future;
            Map<Long,Future> map1 = new HashMap();

            for(DoctorBaseDTO dto : dtos){
                HomePageDoctorDetailDTO homePageDoctorDetailDTO = new HomePageDoctorDetailDTO();
                homePageDoctorDetailDTO.setDoctorId(dto.getDocId());
                homePageDoctorDetailDTO.setDoctorName(dto.getDocName());
                homePageDoctorDetailDTO.setDoctorTitleName(dto.getDocTitleName());
                //因为前端页面只展示三甲的，不展示其他等级的医院，由于主数据那边名称为：三级甲等，所以在这里写死文案
                if(dto.getHospitalGrade() != null && dto.getHospitalGrade() == 3){
                    homePageDoctorDetailDTO.setHospitalGradeName("三甲医生");
                }
                homePageDoctorDetailDTO.setDepartName(dto.getDepartName());
                homePageDoctorDetailDTO.setDoctorHeadPic(dto.getDocHeadPic());
                homePageDoctorDetailDTO.setDoctorGoodAt(dto.getDocGoodAt());
                homePageDoctorDetailDTO.setFamous(Integer.valueOf(1).equals(dto.getIsFamous()));
                homePageDoctorDetailDTO.setHospitalName(dto.getHospitalName());
                if(null != positiveByDoctorIds && !positiveByDoctorIds.isEmpty()){
                    homePageDoctorDetailDTO.setPositiveRatio(positiveByDoctorIds.get(dto.getDocId()));
                }
                homePageDoctorDetailDTO.setFastRx(Integer.valueOf(1).equals(dto.getOperationalOpenRxStatus()));
                homePageDoctorDetailDTO.setFullRecommend(Integer.valueOf(1).equals(dto.getIsFullRecommend()));

                DoctorInfoDetailClientDTO doctorDetailInfo = null;
                try{
                    //查询设置最低价sku
                    DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                    doctorDetailClientParam.setDoctorId(dto.getDocId());
                    if (StringUtil.isBlank(dto.getTenantId())) {
                        doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
                    } else {
                        doctorDetailClientParam.setTenantId(dto.getTenantId());
                    }
                    doctorDetailInfo = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
                }catch (Exception exception){
                    logger.error("com.jd.newnethp.diag.front.center-RecommendDoctorFloorService.doctorDetailInfo,is error", exception);
                }

                Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
                try {
                    //服务判空处理
                    if(Objects.nonNull(doctorDetailInfo) && Objects.nonNull(doctorDetailInfo.getDoctorServiceInfoClientDTO())){
                        lowestSku = doctorDetailInfo.getDoctorServiceInfoClientDTO().stream().filter(service -> Objects.nonNull(service)
                                && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus())
                                && SearchBuriedPointUtil.containsService(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode()))
                                .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice))
                                .map(service -> service.getSkuId()).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
                    }
                } catch (Exception e) {
                    logger.error("com.jd.newnethp.diag.front.center-RecommendDoctorFloorService,getLowestSku is error", e);
                }
                logger.info("查询获取的最低价sku为={}", JSON.toJSONString(lowestSku));
                homePageDoctorDetailDTO.setLowestSku(lowestSku);

                homePageDoctorDetailDTOList.add(homePageDoctorDetailDTO);
                homePageDoctorDetailDTO.setRecommendScene(recommendScene);
                LogIdTtlCallable<String> callable = LogIdTtlCallable.get(() -> maskKeeperDetection(dto.getDocGoodAt(),"recommendDoctorFloor_goodat"));
                future = threadPoolTaskExecutor.submit(callable);
                map1.put(dto.getDocId(),future);

                // 处理医生打标标签【IM、预问诊推荐医生】
                boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
                if (flag) {
                    List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(doctorDetailInfo.getDoctorTagDTOMap(), DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
                    if (CollectionUtil.isNotEmpty(doctorTag)) {
                        doctorTag = doctorTag.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                        homePageDoctorDetailDTO.setDoctorTagList(doctorTag);
                    }
                }
            }
            //组织返回值

            if (CollectionUtil.isNotEmpty(homePageDoctorDetailDTOList)){
                for (HomePageDoctorDetailDTO homePageDoctorDetailDTO : homePageDoctorDetailDTOList) {
                    try {
                        homePageDoctorDetailDTO.setDoctorGoodAt(map1.get(homePageDoctorDetailDTO.getDoctorId()).get(50L,TimeUnit.MILLISECONDS).toString());
                    } catch (Exception e) {
                        logger.error("com.jd.newnethp.diag.front.center-RecommendDoctorFloorService.getElement,is error",e);
                    }
                }
            }
        }

        //楼层元素曝光上报
        Map<String, Object> businessMap = new HashMap<>();
        businessMap.put("inParam", JsonUtil.toJSONString(map));
        businessMap.put("recommendScene", recommendScene);
        businessMap.put("outParam", JsonUtil.toJSONString(homePageDoctorDetailDTOList));
        LogSDKUtil.addCountMonitor("com.jd.newnethp.diag.front.center-RecommendDoctorFloorService.getElement", "recommendDoctorFloor", businessMap);
        return homePageDoctorDetailDTOList;

    }


    private String maskKeeperDetection(String text,String switchSign) {
        return sensitiveFiltrationUtil.maskKeeperDetection(text,switchSign);
    }

    private void setDoctorBaseInfo(List<DoctorBaseDTO> dtoList) {
        List<String> doctorPinList = new ArrayList<>();
        for(DoctorBaseDTO dto : dtoList){
            try {
                doctorPinList.add(dto.getPin());
            } catch (NumberFormatException e) {
            }
        }
        //补充方案1
        List<DoctorBaseDTO> doctorBaseDTOS = doctorSearchRpc.queryBaseInfoByPins(doctorPinList);
        if (CollectionUtil.isNotEmpty(doctorBaseDTOS)){
            Map<String,DoctorBaseDTO> map = new HashMap<>();
            for (DoctorBaseDTO doctorBaseDTO : doctorBaseDTOS) {
                map.put(doctorBaseDTO.getPin(),doctorBaseDTO);
            }
            for (DoctorBaseDTO dto : dtoList) {
                DoctorBaseDTO dto1 = map.get(dto.getPin());
                if (dto1 != null){
                    BeanUtil.copyProperties(dto1,dto);
                }
            }
        }else {

            //补充方案2
            List<Long> doctorIds = new ArrayList<>();
            for(DoctorBaseDTO dto : dtoList){
                try {
                    doctorIds.add(dto.getDocId());
                } catch (NumberFormatException e) {
                }
            }
            List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, "JD8888");
            Map<Long,DoctorInfoClientDTO> map = new HashMap<>();
            for (DoctorInfoClientDTO doctorBaseDTO : doctorInfoClientDTOS) {
                map.put(doctorBaseDTO.getDocId(),doctorBaseDTO);
            }
            for (DoctorBaseDTO dto : dtoList) {
                DoctorInfoClientDTO dto1 = map.get(dto.getDocId());
                if (dto1 != null){
                    BeanUtil.copyProperties(dto1,dto);
                }
            }
        }

    }

    private HashMap<Long, Double> getDoctorEvaluation(List<DoctorBaseDTO> dtoList) {
        List<Long> doctorIdList = new ArrayList<>();
        for(DoctorBaseDTO dto : dtoList){
            try {
                doctorIdList.add(dto.getDocId());
            } catch (NumberFormatException e) {
            }
        }
        return doctorEvaluationRemoteService.getPositiveByDoctorIds(doctorIdList);
    }

    /**
     * 切流量
     */
    private  Boolean cuttingFlowRate(String pin, String userRatio){

        Boolean hasJoinNewSystem = false;
        try {
            int i = userRatio.lastIndexOf("&");
            String baimindan = userRatio.substring(0,i);

            if (StringUtil.isNotBlank(baimindan) && baimindan.contains(pin)){
                return true;
            }

            String retio = userRatio.substring(i+1);


            Integer shuntNum = StringUtil.isNotBlank(retio) ? Integer.valueOf(retio) : 0;
            if(shuntNum >= 1000){
                return true;
            }


            int userPinHashCode = pin.hashCode();
            int absUserPinHashCode = Math.abs(userPinHashCode);
            int numUserPin = absUserPinHashCode % 1000;
            hasJoinNewSystem = numUserPin < shuntNum;
            logger.info("RecommendDoctorFloorService.cuttingFlowRate,pin={},hasJoinNewSystem={}", pin, hasJoinNewSystem);
        } catch (Exception e) {
            logger.info("RecommendDoctorFloorService.cuttingFlowRate, unknown error!! pin={}", pin, e);
        }
        return hasJoinNewSystem;
    }
}
