package com.jd.newnethp.diag.front.center.script.homepage;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl.UserOperateMarkDTOBuilder;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.HomePageNewUserServiceRPC;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.HomePageNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.BatchDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugInformationDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
/**
 * @author lijingyi30
 * @date 2023-09-14 10:18
 * 获取首页楼层配置
 */
public class FrontFassHomePageScript extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private GrayscaleService grayscaleService;
    /**
     * 获取问诊单信息
     */
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    /**
     * 根据问诊单信息查询处方
     */
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    /**
     * 批量查询药品信息
     */
    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    /**
     * 查询plus权益
     */
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    /**
     * 缓存
     */
    @Autowired
    private JimRedisService jimRedisService;
    /**
     * 活动优惠券业务
     */
    @Autowired
    private ActivityCouponService activityCouponService;
    /**
     * 通用券列表服务
     */
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    /**
     * 查询用户PIN的是否是新人的服务
     */
    @Autowired
    private HomePageNewUserServiceRPC homePageNewUserServiceRPC;
    /**
     * 查询新用户是否关闭了浮层
     */
    @Resource
    private PatientUserOperateMarkServiceRpc patientUserOperateMarkServiceRpc;
    /**
     * 没有新人券缓存key
     */
    private static final String NOT_NEW_USER_COUPON = "notNewUserCoupon_";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassHomePageScript,run->binding={}", JsonUtil.toJSONString(binding));
        if(!binding.hasVariable("tenantId") || !binding.hasVariable("pageId")){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        //从ducc中获取首页楼层配置
        Map<String,Object> homePageDTOS = getHomePageElement(binding);
        return homePageDTOS;

    }

    private Map<String,Object> getHomePageElement(Binding binding){
        try {
            if(StringUtil.isBlank((String) binding.getVariable("tenantId")) && StringUtil.isBlank((String) binding.getVariable("pageId"))){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String userPin;
            if (binding.hasVariable("pin")){
                userPin = (String) binding.getVariable("pin");
            } else {
                userPin = "";
            }
            String duccKey = binding.getVariable("pageId")+"_"+binding.getVariable("tenantId")+"_new";
            logger.info("FrontFassHomePageNewScript->duccKey={}",duccKey);
//            String configString = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey);
//            //将配置转换为有序的 LinkedHashMap
//            ObjectMapper objectMapper = new ObjectMapper();
//            Map<String, Object> configMap = objectMapper.readValue(configString, Map.class);
            String homePageConfigStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey);
            if(homePageConfigStr == null){
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"找不到首页楼层配置！");
            }
            JSONObject configJson = JsonUtil.parseObject(homePageConfigStr);
            Map<String, Object> homePageConfig = (Map<String, Object>) CovertResultUtil.getFinalResult(configJson);
            logger.info("FrontFassHomePageNewScript->homePageConfig={}", JsonUtil.toJSONString(homePageConfig));
            Map<String, Object> resultMap = new HashMap<>();

            if (ObjectUtil.isEmpty(homePageConfig)) {
                return null;
            }

            //判断是否是夜间
            String tenantId = (String) binding.getVariable("tenantId");
            Map<String, Object> param = new HashMap<>();
            param.put("tenantId", tenantId);
            param.put("type", "chechCurrentTimeAtNight");
            Map<String, Object> queryTimeMap = (Map<String, Object>) vegaService.executeScript("GetNightTimePeriod", param);
            Boolean checked = (Boolean) queryTimeMap.get("result");
            boolean recommendedDoctorFloorOn = false;
            boolean recommendedDoctorFloorNewOn = false;
            for (Map.Entry<String, Object> entry : homePageConfig.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (ObjectUtil.isEmpty(value)) {
                    continue;
                }

                if ("top".equals(key)) {
                    Map<String, Object> appTopMap = (Map<String, Object>) value;
                    Object topConfig = checked ? appTopMap.get("night") : appTopMap.get("day");
                    appTopMap.putAll((Map<String, Object>) topConfig);
                    resultMap.put("top", appTopMap);
                    //移除夜间与白天的配置
                    appTopMap.remove("night");
                    appTopMap.remove("day");
                }

                if ("floorConfig".equals(key)) {
                    Map<String, Map<String, Object>> floorMap = (Map<String, Map<String, Object>>) value;
                    //将楼层按sort字段排序
                    floorMap = floorMap.entrySet().stream()
                            .sorted( Comparator.comparing(e -> (Integer) e.getValue().get("sort")))
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    Map.Entry::getValue,
                                    (oldValue, newValue) -> oldValue,
                                    LinkedHashMap::new));
                    if (ObjectUtil.isEmpty(floorMap)) {
                        continue;
                    }
                    List<Map<String, Object>> floorList = new ArrayList<>();
                    // 新找医生楼层，这里单独给一个变量是为了后面方便在楼层内放实验结果，哪天不做实验以后，这个可以去掉
                    Map<String, Object> recommendedDoctorFloorNewFloor = null;
                    for(String floorKey: floorMap.keySet()){
                        logger.info("FrontFassHomePageScript->getHomePageElement floorKey={}", floorKey);
                        Map<String, Object> floor = floorMap.get(floorKey);
                        // 启用开关关闭，该页面屏蔽
                        Object floorAvailable = floor.get("floorAvailable");
                        if (Objects.isNull(floorAvailable)) {
                            continue;
                        }
                        if (floorAvailable instanceof Boolean) {
                            if (!(Boolean) floorAvailable) {
                                continue;
                            }
                        } else if (floorAvailable instanceof Integer) {
                            if (!Objects.equals(floor.get("floorAvailable"), NumberUtil.INTEGER_ONE)) {
                                continue;
                            }
                        }
                        if (floor.isEmpty()) {
                            continue;
                        }

                        if ("recommendedDoctorFloor".equals(floorKey)) {
                            recommendedDoctorFloorOn = true;
                        }
                        if ("recommendedDoctorFloorNew".equals(floorKey)) {
                            recommendedDoctorFloorNewOn = true;
                            recommendedDoctorFloorNewFloor = floor;
                        }

                        // 我的医生楼层登录态校验，未登录则不展示
                        if ("我的医生楼层".equals(floor.get("floorName")) && !binding.hasVariable("pin")) {
                            continue;
                        }
                        //夜间急诊非夜间不展示
                        if ("夜间速诊楼层".equals(floor.get("floorName")) && !checked) {
                            continue;
                        }
                        if ("问诊入口楼层".equals(floor.get("floorName")) && floor.containsKey("inquiryList")) {
                            List<Map<String, Object>> inquiryList = (List<Map<String, Object>>) floor.get("inquiryList");
                            //问诊配置中根据是否夜间选择相应的icon
                            if (inquiryList != null) {
                                inquiryList.parallelStream().forEach(m -> {
                                    m.put("icon", checked ? m.get("nightIcon") : m.get("icon"));
                                    m.put("subTitle", checked ? m.get("nightSubTitle") : m.get("subTitle"));
                                    // 专家在线的直播气泡、问专家权威气泡走这个试金石
                                    if (m.containsKey("bubbleFlag") && (m.get("bubbleFlag").equals("GetExpertOnlineLiveBubble") || m.get("bubbleFlag").equals("GetExpertOnlineAskAuthorityBubble"))){
//                                        PageTouchstoneResult pageTouchstoneResult = expertOnlineCut(userPin);
//                                        if (null != pageTouchstoneResult && pageTouchstoneResult.getGrayscaleResultBool()) {
                                            m.put("jumpUrl","https://m.healthjd.com/doctorHospitalList/2?departName=%E5%85%A8%E7%A7%91&departmentId=-1&secondDepartId=-1&saveDoctorListClickHistory=true&sceneCode=specialistOnlineDoctorSearchV2&sourceFrom=hyhome");
//                                        }
                                    }
                                });
                            }
                        }


                        if ("新用户楼层".equals(floor.get("floorName"))&& binding.hasVariable("pin")) {
                            try{
                                String whitePinList = "jd_szSfhLxzlpxP,plus韦德,15999922034_p";
                                logger.info("FrontFassHomePageNewScript#getHomePageElement -> 患者首页pin={}", userPin);
                                if("null".equals(userPin) || StringUtil.isBlank(userPin)){
                                    logger.info("FrontFassHomePageNewScript#getHomePageElement -> 判断新用户楼层pin为空，不展示");
                                    continue;
                                }
                                // 判断灰度白名单
                                PageTouchstoneResult pageTouchstoneResult = pageCut(userPin);
                                // 不在白名单 不添加
                                if (null != pageTouchstoneResult && !pageTouchstoneResult.getGrayscaleResultBool()) {
                                    continue;
                                }
                                UserOperateMarkDTO userOperateMarkDTO = UserOperateMarkDTOBuilder.buildHomePageNewUserFloatQuery(userPin);
                                logger.info("FrontFassHomePageNewScript#getHomePageElement -> 判断新用户楼层是否isRead param={}", JsonUtil.toJSONString(userOperateMarkDTO));
                                Boolean read = patientUserOperateMarkServiceRpc.isRead(userOperateMarkDTO);
                                logger.info("FrontFassHomePageNewScript#getHomePageElement -> 判断新用户楼层是否isRead read={}", JsonUtil.toJSONString(read));
                                if (read) {
                                    logger.info("FrontFassHomePageNewScript#getHomePageElement -> 用户={}关闭了浮层，不展示", JsonUtil.toJSONString(userPin));
                                    continue;
                                }
                                //  查复诊的数据库（大数据推的数）判断是否展示新人浮层
                                HomePageNewUserDataDTO homePageNewUserDataDTO = homePageNewUserServiceRPC.queryDataInfoByUserPinAndTime(userPin);
                                if(whitePinList.contains(userPin)||null !=homePageNewUserDataDTO && null !=homePageNewUserDataDTO.getDiagId()){
                                    String symptomInfo ="";
                                    Long diagId =null;
                                    if(whitePinList.contains(userPin)){
                                        // 为了测试方便，增加白名单
                                    }else{
                                        diagId = homePageNewUserDataDTO.getDiagId();
                                        logger.info("FrontFassHomePageNewScript-->queryDiagInfoByDiagId,diagid={}", diagId);
                                        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(null, diagId);
                                        if (Objects.isNull(diagInfoDTO) || Objects.isNull(diagInfoDTO.getBusinessData())) {
                                            logger.info("FrontFassHomePageNewScript queryDiagInfoByDiagId 不满足处理逻辑，diagInfo={}", JsonUtil.toJSONString(diagInfoDTO));
                                            continue;
                                        }
                                        JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
                                        // 1.构建副标题文案
                                        // 获取复诊续方的疾病信息
                                        symptomInfo = jsonObject.getString("symptomInfo");
                                    }
                                    if(StringUtil.isNotBlank(symptomInfo)){
                                        RxQueryParam qeQueryParam = new RxQueryParam();
                                        qeQueryParam.setDiagId(diagId);
                                        // 根据问诊单获取处方信息
                                        List<RxDetailDTO> rxInfoByDiagId = rxCenterDoctorExportServiceRpc.newFindRxInfoByDiagId(qeQueryParam);
                                        if(CollectionUtil.isNotEmpty(rxInfoByDiagId)){
                                            // 找出处方上的药品信息，判断该药品的三级类目是否是敏感的类目信息
                                            Set<Long> collect = new HashSet<>();
                                            for (RxDetailDTO rxDetailDTO : rxInfoByDiagId){
                                                for (RxSkuDTO rxSkuDTO : rxDetailDTO.getRxSkuDTOS()){
                                                    collect.add(rxSkuDTO.getMedicineId());
                                                }
                                            }
                                            BatchDrugQueryDTO batchDrugQueryDTO = new BatchDrugQueryDTO();
                                            batchDrugQueryDTO.setDrugIdSet(collect);
                                            // 查询药品库信息
                                            List<DrugInformationDTO> drugInformationDTOS = bpDrugInfoExportRpc.batchQueryDrugInfo(batchDrugQueryDTO);
                                            if(CollectionUtil.isNotEmpty(drugInformationDTOS)){
                                                // 获取到全部的三级类目
                                                for (DrugInformationDTO drugInformationDTO : drugInformationDTOS){
                                                    if(null != drugInformationDTO.getExtInfoMap() && null != drugInformationDTO.getExtInfoMap().get("drugCategory3Id")){
                                                        // 敏感的三级类目信息，万盛提供的 https://joyspace.jd.com/sheets/rJVOKJTy9sxLrOA2gIdx
                                                        String homePageNewPatientFloorDrugCategory3Id = "13316,13317,13318,13320,13322,13323,13325,13327,13328,13329,13330,13331,13332,13333,13355,13361,13368,13373,13375,13387,13389,13390,13391,13392,13393,13394,13395,13396,13397,13399,13401,13402,13403,13404,13405,13406,13407,13408,13412,13414,13415,13416,13417,13419,13421,13422,13423,13427,13460,13490,21914,21915,21916,21920,21921,21923";
                                                        // 判断是否包含敏感三级类目，如果不包含，则展示疾病文案，否则展示兜底文案
                                                        if(!homePageNewPatientFloorDrugCategory3Id.contains(drugInformationDTO.getExtInfoMap().get("drugCategory3Id"))){
                                                            if(symptomInfo.contains(",")){
                                                                String [] str= symptomInfo.split(",");
                                                                String symptomInfoFirst = str[0];
                                                                if(symptomInfoFirst.length()>15){
                                                                    floor.put("askDoctorTSubTitle","咨询“"+symptomInfoFirst.substring(0, 15)+"...”更快恢复");
                                                                }else{
                                                                    floor.put("askDoctorTSubTitle","咨询“"+symptomInfoFirst+"”更快恢复");
                                                                }
                                                            }else{
                                                                if(symptomInfo.length()>15){
                                                                    floor.put("askDoctorTSubTitle","咨询“"+symptomInfo.substring(0, 15)+"...”更快恢复");
                                                                }else{
                                                                    floor.put("askDoctorTSubTitle","咨询“"+symptomInfo+"”更快恢复");
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    // 2.判断按钮：三种按钮文案 ①（plus且有问诊权益）免费问医生，带角标“plus专项” ，角标水滴后台可配②（非plus未领新人券）五折问医生，带角标“低至9.9元”，角标水滴后台可配 ③（非plus且已领新人券）问医生，无角标
                                    PlusBeneficialRemainParamDTO plusParam = new PlusBeneficialRemainParamDTO();
                                    // 查询用户plus权益
                                    plusParam.setUserPin(userPin);
                                    plusParam.setBeneficialProvider(202);
                                    PlusBeneficialRemainDTO plusRes = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(plusParam);
                                    // 如果是plus并且有问诊权益次数
                                    if (Objects.nonNull(plusRes) && plusRes.getCount()>0) {
                                        floor.put("askDoctorButtonDesc",floor.get("plusButtonDesc"));
                                        floor.remove("newNormalButtonDesc");
                                        floor.remove("plusButtonDesc");
                                        floor.remove("normalButtonDesc");
                                        floor.put("askDoctorButtonCornerImg",floor.get("plusCornerImg"));
                                        floor.remove("noPlusCornerImg");
                                        floor.remove("plusCornerImg");
                                        floor.remove("noPlusCornerImg");
                                    }else{
                                        // 判断非plus时候有没有领新人券
                                        boolean isUserCoupon = checkUserCouponCache(userPin);
                                        if(isUserCoupon){
                                            floor.put("askDoctorButtonDesc",floor.get("newNormalButtonDesc"));
                                            floor.remove("newNormalButtonDesc");
                                            floor.remove("plusButtonDesc");
                                            floor.remove("normalButtonDesc");
                                            floor.put("askDoctorButtonCornerImg",floor.get("noPlusCornerImg"));
                                            floor.remove("plusCornerImg");
                                            floor.remove("noPlusCornerImg");
                                        }else{
                                            floor.put("askDoctorButtonDesc",floor.get("normalButtonDesc"));
                                            floor.remove("newNormalButtonDesc");
                                            floor.remove("plusButtonDesc");
                                            floor.remove("normalButtonDesc");
                                            floor.remove("plusCornerImg");
                                            floor.remove("noPlusCornerImg");
                                        }
                                    }
                                    floor.put("diagId",homePageNewUserDataDTO.getDiagId());
                                }else{
                                    logger.info("FrontFassHomePageScript->getHomePageElement->pin:{}, 非新人不展示该浮层", userPin);
                                    // 非新人不展示该浮层
                                    continue;
                                }
                            }catch (Throwable e){
                                logger.error("FrontFassHomePageNewScript->homePageConfig,首页浮层业务异常，自动降级，不展示浮层",e);
                            }
                        }

                        floor.remove("floorAvailable");
                        floor.remove("sort");
                        floor.put("floorKey",floorKey);
                        floorList.add(floor);
                    }
                    // 检查floorList中是否同时存在recommendedDoctorFloor和recommendedDoctorFloorNew楼层，这俩楼层互斥，如果同时存在，通过实验确定展示哪个楼层，实验做完以后水滴运营后台会删除一个楼层，这段代码就可删除了
                    // 虽然银发通也走这个脚本，但是银发通的水滴后台并未配置recommendedDoctorFloorNew楼层，所以不会受到这段代码影响
                    if (recommendedDoctorFloorOn && recommendedDoctorFloorNewOn) {
                        // 如果用户未登录，用ip当做pin使用
                        String pin = (String) (binding.hasVariable("pin") ? binding.getVariable("pin") : binding.getVariable("ip"));
                        pin = Objects.nonNull(pin) ? pin : UUID.randomUUID().toString();
                        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "pageJdhIndex", null, true);
                        logger.info("FrontFassHomePageScript->getHomePageElement->pin:{}, grayResult:{}", pin, JsonUtil.toJSONString(pageTouchstoneResult));
                        Integer grayscaleResultInt = pageTouchstoneResult.getGrayscaleResultInt();
                        switch (grayscaleResultInt) {
                            case 2:
                                // 【新样式】+老科室列表+老推荐医生列表
                            case 3:
                                // 【新样式】+【新科室列表】+老推荐医生列表
                            case 4:
                                // 【新样式】+【新科室列表】+【新推荐医生列表】,由于这个脚本中只处理样式，不涉及科室列表和推荐医生列表，所以2、3、4处理的方式相同，1和default处理的方式相同
                                // 移除掉旧的找医生楼层
                                floorList = floorList.stream().filter(e -> !Objects.equals(e.get("floorKey"), "recommendedDoctorFloor")).collect(Collectors.toList());
                                recommendedDoctorFloorNewFloor.put("buriedStr", pageTouchstoneResult.getBuriedStr());
                                break;
                            case 1:
                                // 老样式+老科室列表+老推荐医生列表
                            default:
                                // 老样式+老科室列表+老推荐医生列表
                                // 移除掉新的找医生楼层
                                floorList = floorList.stream().filter(e -> !Objects.equals(e.get("floorKey"), "recommendedDoctorFloorNew")).collect(Collectors.toList());
                                break;
                        }
                    }

                    if(ObjectUtil.isEmpty(floorList)){
                        return resultMap;
                    }
                    resultMap.put("floorList", floorList);
                }
            }
            logger.info("FrontFassHomePageNewScript->resultMap={}",JsonUtil.toJSONString(resultMap));
            return resultMap;
        }catch (Exception e){
            logger.error("FrontFassHomePageNewScript->homePageConfig,业务异常",e);
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }

    /**
     * 切量
     * @param userPin
     * @return
     */
    private PageTouchstoneResult expertOnlineCut (String userPin){
        try {
            PageTouchstoneResult result = null;
            if (StringUtil.isNotBlank(userPin)){
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPin(userPin);
                pageABTestDTO.setPageName("OnlineVisitSearchList");
                //试金石判断走哪个页面
                result = grayscaleService.pageTouchstone(pageABTestDTO);
            }
            logger.info("FrontFassHomePageScript expertOnlineCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("FrontFassHomePageScript expertOnlineCut error ",e);
        }
        return null;
    }

    /**
     * 切量
     * @param userPin
     * @return
     */
    private PageTouchstoneResult pageCut (String userPin){
        try {
            PageTouchstoneResult result = null;
            if (StringUtil.isNotBlank(userPin)){
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPin(userPin);
                pageABTestDTO.setPageName("homePageNewUserImprove");
                //试金石判断走哪个页面
                result = grayscaleService.pageTouchstone(pageABTestDTO);
            }
            logger.info("FrontFassHomePageScript pageCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("FrontFassHomePageScript pageCut error ",e);
        }
        return null;
    }

    /**
     * 判断新人优惠券
     * @param userPin
     * @return
     */
    private boolean checkUserCouponCache(String userPin){
        String cacheKey = NOT_NEW_USER_COUPON+userPin;
        String notNewUserCouponCache = jimRedisService.get(cacheKey);
        if (StringUtil.isNotEmpty(notNewUserCouponCache)) {
            logger.info("FrontFassHomePageNewScript->existActivityCouponFuture->命中没有新人优惠券缓存，直接返回，userpin={}", userPin);
            return false;
        }
        List<ActivityAttendDetailDTO> activityAttendDetails = activityCouponService.getActivityAttendDetail(userPin, CouponActivityTypeEnum.NEW_USER.getActivityType(), null, null);
        logger.info("FrontFassHomePageNewScript.getActivityAttendDetail.userPin:{},result:{}", userPin, JsonUtil.toJSONString(activityAttendDetails));
        if (CollectionUtils.isEmpty(activityAttendDetails)) {
            return false;
        }
        List<String> couponIds = new ArrayList<>();
        activityAttendDetails.stream().forEach(p -> {
            if (CollectionUtils.isEmpty(p.getResultData())) {
                return;
            }
            p.getResultData().stream().filter(q -> q.get("couponId") != null && q.get("endTime") != null && (long)
                    q.get("endTime") > System.currentTimeMillis()).forEach(q -> {
                couponIds.add(q.get("couponId").toString());
            });
        });
        if (CollectionUtils.isEmpty(couponIds)) {
            // 没有可用的新人券，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
            return false;
        }
        //查询券未使用状态
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(couponIds);
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(userPin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        logger.info("FrontFassHomePageNewScript.getGeneralCouponByCouponId.userPin:{},result:{}", userPin, JsonUtil.toJSONString(couponGenerals));
        if(CollectionUtils.isEmpty(couponGenerals)){
            // 主站未查询到券状态，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
            return false;
        }
        boolean existActivityCoupon = couponGenerals.stream().anyMatch(p -> p.getState() == 2);
        if (!existActivityCoupon) {
            // 新人券过期则永久过期，写入长时间缓存中
            jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
        }
        logger.info("FrontFassHomePageNewScript.getGeneralCouponByCouponId.userPin:{},existActivityCoupon:{}", userPin, JsonUtil.toJSONString(existActivityCoupon));
        return existActivityCoupon;
    }

}