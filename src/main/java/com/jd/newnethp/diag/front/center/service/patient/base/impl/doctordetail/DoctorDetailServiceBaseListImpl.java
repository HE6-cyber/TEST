package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;

/**
 * 基础问诊能力
 */
@Component("doctorServiceBaseList")
public class DoctorDetailServiceBaseListImpl implements DoctorDetailServiceUnit {

    Logger logger = LoggerFactory.getLogger(DoctorDetailServiceBaseListImpl.class);

    /**
     * schedulePlanExportService
     */
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    /**
     * 医生服务包
     */
    @Resource
    private DoctorServicePackageRpc doctorServicePackageRpc;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 异步执行
     */
    @Resource
    private CouponAmountAsyncService couponAmountAsyncService;

    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    /**
     * 服务token
     */
    private final static String TOKEN = "ab321d";
    /**
     * 预约加号业务类型id
     */
    private final static Integer PLUS_SING_DIAG_TYPE_ID = 1102;
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";
    /**
     * 默认问诊时长
     */
    private final static String DEFAULT_DIAG_TIME = "30分钟";

    /**
     * 健康管理服务包key值
     */
    private final static String SERVICE_PACKAGE = "servicePackage";

    /**
     * 组装医生服务信息
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorServiceBaseList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctor_detail_frame_doctorServiceBaseList->doctorId={}, professionInfoList={}, serviceList={}", doctorDetail.getDoctorId(), JsonUtil.toJSONString(doctorDetail.getProfessionInfoList()), JsonUtil.toJSONString(doctorDetail.getDoctorServiceInfoClientDTO()));
            logger.info("doctor_detail_frame_doctorServiceBaseList->doctorDetailResponse={}", JsonUtil.toJSONString(doctorDetailResponse));
            logger.info("doctor_detail_frame_doctorServiceBaseList->doctorDetailConfigModule.getDoctorDetailConfig()={}", doctorDetailConfigModule.getDoctorDetailConfig());
            Object doctorServiceObj = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
            if (Objects.isNull(doctorServiceObj)) {
                logger.error("doctor_detail_frame_doctorServiceBaseList->doctorService config is empty");
                return;
            }
            Map<String, Object> doctorService = (Map<String, Object>) doctorServiceObj;
            Map<String, DoctorServiceInfoConfig> duccDoctorService = getServiceConfigList(doctorService);
            if (CollectionUtils.isEmpty(duccDoctorService)) {
                logger.error("doctor_detail_frame_doctorServiceBaseList->doctorService is null");
                return;
            }
            Map<String, Services> serviceMap = this.builderServiceMap(doctorDetail, duccDoctorService, doctorService,queryDoctorDetailParam);
            logger.info("doctor_detail_frame_doctorServiceBaseList->serviceMap val={}",JSON.toJSONString(serviceMap));
            // 排序
            Collection<Services> sortedServiceList = this.getSortedServiceVal(doctorService, serviceMap);
            setMinPriceServicePackageToService(queryDoctorDetailParam.getDoctorId(), queryDoctorDetailParam.getOnLineChannelName(), sortedServiceList, duccDoctorService);
            logger.info("doctor_detail_frame_doctorServiceBaseList->sorted val={}",JSON.toJSONString(sortedServiceList));
            doctorDetailResponse.setServiceList(new ArrayList<>(sortedServiceList));

            List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO();

            //最低价sku
            Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
            try {
                //服务判空处理
                if(Objects.nonNull(serviceInfoList)){
                    lowestSku = serviceInfoList.stream().filter(service -> Objects.nonNull(service)
                            && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus())
                            && SearchBuriedPointUtil.containsService(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode()))
                            .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice))
                            .map(DoctorServiceInfoClientDTO::getSkuId).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
                }
            } catch (Exception e) {
                logger.error("doctor_detail_frame_doctorServiceBaseList->DoctorDetailServiceListImpl getLowest error", e);
            }
            logger.info("doctor_detail_frame_doctorServiceBaseList->查询获取的最低价sku为={}",JSON.toJSONString(lowestSku));
            doctorDetailResponse.setLowestSku(lowestSku);
        } catch (Exception e) {
            logger.error("doctor_detail_frame_doctorServiceBaseList->医生服务接口解析失败", e);
        }
    }

    /**
     * 分钟转小时
     *
     * @param minute
     * @return
     */
    private String minuteToHour(Integer minute) {

        String resultStr = "";
        String defaultTime = "0时0分";
        String hourStr = "小时";
        String minStr = "分钟";
        int hourUnit = 60;
        if (minute != null) {
            if (minute != 0) {
                if (minute / hourUnit == 0) {
                    resultStr = minute % hourUnit + minStr;
                } else {
                    if (minute % hourUnit == 0) {
                        resultStr = minute / hourUnit + hourStr;
                    } else {
                        resultStr = (minute / hourUnit + hourStr + minute % hourUnit + minStr);
                    }
                }
            } else {
                resultStr = defaultTime;
            }
        } else {
            resultStr = defaultTime;
        }
        return resultStr;
    }

    /**
     * 升序排序
     * @param map
     * @param <K>
     * @param <V>
     * @return
     */
    private  <K, V extends Comparable<? super V>> Map<K, V> sortByValueAscending(Map<K, V> map)
    {
        List<Map.Entry<K, V>> list = new LinkedList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());
        Map<K, V> result = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    /**
     * 获取排序后的值
     *
     * @param doctorService
     * @param doctorDetailMap
     * @return
     */
    private Collection<Services> getSortedServiceVal(Map<String, Object> doctorService, Map<String, Services> doctorDetailMap) {
        Object serviceSort = doctorService.get(DoctorDetailConstant.SERVICE_SORT_KEY);
        LinkedList<Services> result = new LinkedList<>();
        if (Objects.isNull(serviceSort)) {
            for (Map.Entry<String, Services> item : doctorDetailMap.entrySet()) {
                result.add(item.getValue());
            }
            return result;
        }

        Map<String, Integer> serviceSortMap = (Map<String, Integer>) serviceSort;
        //根据value排序
        Map<String, Integer> sortedServiceMap = sortByValueAscending(serviceSortMap);
        logger.info("doctor_detail_frame_doctorServiceBaseList->getSortedServiceVal->sortedServiceMap={}",JSON.toJSONString(sortedServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, Integer> item : sortedServiceMap.entrySet()) {
            String key = item.getKey();
            if (doctorDetailMap.containsKey(key)) {
                result.add(doctorDetailMap.get(key));
            }
        }
        logger.info("doctor_detail_frame_doctorServiceBaseList->getSortedServiceVal->result val={}",JSON.toJSONString(result));
        return result;
    }


    /**
     * * 装组服务
     * * 查询的结果与ducc匹配，能够匹配上的则显示
     * * 先匹配服务大类()的，再匹配小的，同时匹配要排除的项
     *
     * 这一大坨就是在过滤服务和修改服务信息里的部分属性
     *
     * @param dto
     * @param duccDoctorService
     * @param doctorService
     */
    private Map<String, Services> builderServiceMap(DoctorInfoDetailClientDTO dto, Map<String, DoctorServiceInfoConfig> duccDoctorService, Map<String, Object> doctorService,QueryDoctorDetailParam queryDoctorDetailParam) {
        List<DoctorServiceInfoClientDTO> serviceInfoList = dto.getDoctorServiceInfoClientDTO();
        //服务对应关系
        Map<String, List<Services>> servicesMap = new HashMap<>();
        Long doctorId = dto.getDoctorId();
        //获取医生对应的活动信息
        Map<String, String> excludeSceneMap = getExcludeScene(doctorService);
        logger.info("doctor_detail_frame_doctorServiceBaseList->过滤场景的scene val={}",JSON.toJSONString(excludeSceneMap));
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return Maps.newHashMap();
        }
        //查询医生排班开关
        boolean querySchedulePlanSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SCHEDULE_PLAN_SWITCH, false);
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            //忽略非上架状态服务
            if (!DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfoDTO.getOnSellStatus())) {
                continue;
            }
            //不带场景
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            if(duccDoctorService.containsKey(serviceSceneKey)){
                serviceKey = serviceSceneKey;
            }else{
                if(!duccDoctorService.containsKey(serviceKey)){
                    continue;
                }
            }
            //屏蔽指定场景
            if (excludeSceneMap.containsKey(serviceInfoDTO.getSceneCode())) {
                continue;
            }
            // 便捷复诊打开了 这个场景 examineMinutely的屏蔽。非便捷复诊。其他追问场景继续屏蔽
            if (Objects.nonNull(serviceInfoDTO.getSceneCode()) && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())){
                //是否符合展示服务要求
                Boolean examineMinutelyBl = doctorBaseInfoService.checkDoctorShowFastService(dto.getDoctorId(), queryDoctorDetailParam.getPin());
                logger.info("doctor_detail_frame_doctorServiceBaseList->是否符合展示便捷复诊服务要求  doctorId={}, userPin={}, examineMinutelyBl={}", dto.getDoctorId(), queryDoctorDetailParam.getPin(), examineMinutelyBl);
                // 开关打开且不符合要求 不展示服务
                if (!examineMinutelyBl) {
                    continue;
                }
            }
            // 诊后申请开药逻辑，存在申请开药服务且医生和患者存在诊后报道关系才展示服务
            if (Objects.nonNull(serviceInfoDTO.getSceneCode()) && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(serviceInfoDTO.getSceneCode())) {
                if (Objects.isNull(queryDoctorDetailParam.getPin())) {
                    continue;
                }
                // 开药门诊入口开关
                Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.APPLY_PRESCRIBE_MEDICINE_SWITCH, true);
                Boolean openFlag = afterPreDiagorderService.judgePrescriptionClinicShow(queryDoctorDetailParam.getPin(), dto.getDoctorId());
                if (!flag || !openFlag) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }
            //如果查询到的结果不为空，添加到服务列表中，否则跳过
            if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(serviceInfoDTO.getBusinessTypeId()) && querySchedulePlanSwitch) {
                String skuId = serviceInfoDTO.getSkuId().toString();
                ClientInfo clientInfo = getClientInfo();
                Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId.toString(), skuId, clientInfo);
                logger.info("doctor_detail_frame_doctorServiceBaseList->getSchedulePlanListByOrgId->schedulePlanListByOrgId={}", JSON.toJSONString(schedulePlanListByOrgId));
                if (schedulePlanListByOrgId == null || schedulePlanListByOrgId.getData() == null || schedulePlanListByOrgId.getData().isEmpty()) {
                    continue;
                }
            }
            //设置问诊时长
            DoctorServiceInfoConfig doctorServiceConfig = duccDoctorService.get(serviceKey);
            serviceInfoDTO.setServiceTypeName(doctorServiceConfig.getName());
            if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList())
                    && dto.getProfessionInfoList().get(0).getProfessionType() != null
                    && dto.getProfessionInfoList().get(0).getProfessionType() != 1
                    && StringUtil.isNotBlank(doctorServiceConfig.getName2())){
                serviceInfoDTO.setServiceTypeName(doctorServiceConfig.getName2());
            }
            Services services = builderServices(dto.getDoctorId(), serviceInfoDTO, null);
            services.setSkuImg(doctorServiceConfig.getIcon());
            if (services.getCurrentPrice() != null) {
                setServiceDiagTime(doctorServiceConfig, serviceSceneKey, services);
                services.setSplitChar(doctorServiceConfig.getSplitChar());
                services.setPriceDesc(doctorServiceConfig.getPriceDesc());
            }
            services.setDesc(doctorServiceConfig.getDesc());
            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
            }
            String skuLinkUrl = doctorServiceConfig.getSkuLinkUrl();
            if(StringUtil.isNotBlank(skuLinkUrl)){
                skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(services));
                services.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
            }
            services.setBusinessScene(doctorServiceConfig.getBusinessScene());
            services.setCheckSubmitOrder(doctorServiceConfig.getCheckSubmitOrder());
            services.setJudgeInDiag(doctorServiceConfig.getJudgeInDiag());
            servicesMap.get(serviceKey).add(services);
        }
        logger.info("doctor_detail_frame_doctorServiceBaseList->builderServiceMap->servicesMap={}", JsonUtil.toJSONString(servicesMap));
        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
            List<Services> services = listEntry.getValue();
            for(Services service : services){
                //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
                Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(service,queryDoctorDetailParam.getPin(),queryDoctorDetailParam.getChannel(), MDC.get(SystemConstant.RX_LOGID), true);
                futuresAmount.add(amountFuture);
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("doctor_detail_frame_doctorServiceBaseList->queryCouponedAmount --> future.get", e);
            }
        }
        // 最终优惠价格
        Map<String,Services> finalMap = new HashMap<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
            String key = listEntry.getKey();
            List<Services> services = listEntry.getValue();
            BigDecimal cPrice = new BigDecimal(services.get(0).getCurrentPrice());
            finalMap.put(listEntry.getKey(),services.get(0));
            for(Services service : services){
                //计算最低价
                BigDecimal price = new BigDecimal(service.getCurrentPrice());
                // 如果最初的价格大于当前service价格则用最低的
                if(cPrice.compareTo(price) > 0){
                    cPrice = price;
                    finalMap.put(listEntry.getKey(),service);
                }
            }
        }
        return finalMap;
    }

    /**
     * 设置服务问诊时长
     *
     * @param doctorServiceConfig
     * @param serviceSceneKey
     * @param services
     */
    private void setServiceDiagTime(DoctorServiceInfoConfig doctorServiceConfig, String serviceSceneKey, Services services) {
        Map<String, Object> subListInfoMap = doctorServiceConfig.getSubListInfo();
        String serviceDiagTime = DEFAULT_DIAG_TIME;
        boolean existsSubScene = false;
        if (CollectionUtils.isEmpty(subListInfoMap)) {
            logger.error("doctor_detail_frame_doctorServiceBaseList->未设置问诊时长");
            return;
        }
        for (Map.Entry<String, Object> item : subListInfoMap.entrySet()) {
            String subScene = item.getKey();
            Object configMinute = item.getValue();
            Integer minute = Integer.parseInt(configMinute.toString());
            if (subScene.equals(serviceSceneKey)) {
                existsSubScene = true;
                //特殊处理，门诊加号没有问诊时间
                if(minute.equals(0)){
                    serviceDiagTime=null;
                } else {
                    serviceDiagTime = minuteToHour(minute);
                }
                break;
            }
        }
        if (!existsSubScene) {
            logger.warn("doctor_detail_frame_doctorServiceBaseList->未匹配上场景，场景为"+serviceSceneKey);
            logger.warn("doctor_detail_frame_doctorServiceBaseList->未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceConfig));
        } else {
            services.setServiceSceneTime(serviceDiagTime);
        }
    }

    /**
     * 获取排除场景
     *
     * @param doctorService
     * @return
     */
    private Map<String, String> getExcludeScene(Map<String, Object> doctorService) {
        Map<String, String> sceneMap = new HashMap<>();
        Object excludeScene = doctorService.get(DoctorDetailConstant.EXCLUDE_SCENE_KEY);
        if (Objects.isNull(excludeScene)) {
            return sceneMap;
        }
        List<String> sceneList = (List<String>) excludeScene;
        for (String scene : sceneList) {
            sceneMap.put(scene, scene);
        }
        return sceneMap;
    }

    /**
     * 获取服务key
     *
     * @param doctorServiceInfo
     * @return
     */
    private String getServiceKey(DoctorServiceInfoClientDTO doctorServiceInfo, boolean needScene) {
        Integer serviceTypeId = doctorServiceInfo.getServiceTypeId();
        Integer businessTypeId = doctorServiceInfo.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("doctor_detail_frame_doctorServiceBaseList->getServiceKey->serviceTypeId  or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (StringUtils.isNotEmpty(doctorServiceInfo.getSceneCode())) {
                return serviceKey + SPLIT_STR + doctorServiceInfo.getSceneCode();
            }
        }
        return serviceKey;
    }

    /**
     * 获取服务列表list
     *
     * @param doctorService
     * @return
     */
    private Map<String, DoctorServiceInfoConfig> getServiceConfigList(Map<String, Object> doctorService) {
        logger.info("doctor_detail_frame_doctorServiceBaseList->getServiceConfigList doctorService val={}", JSON.toJSONString(doctorService));
        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (CollectionUtils.isEmpty(doctorService)) {
            logger.error("doctor_detail_frame_doctorServiceBaseList->doctorService is null");
            return doctorServiceInfoMap;
        }
        Object showServiceListObj = doctorService.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);
        if (showServiceListObj == null) {
            logger.error("doctor_detail_frame_doctorServiceBaseList->医生服务为null");
            return doctorServiceInfoMap;
        }
        List<Map<String, Object>> showServiceList = (List<Map<String, Object>>) showServiceListObj;
        for (Map<String, Object> item : showServiceList) {
            for (Map.Entry<String, Object> serviceItem : item.entrySet()) {
                String key = serviceItem.getKey();
                if (!doctorServiceInfoMap.containsKey(key)) {
                    DoctorServiceInfoConfig serviceInfo = convertServiceInfo(serviceItem);
                    doctorServiceInfoMap.put(key, serviceInfo);
                }
            }
        }
        logger.info("doctor_detail_frame_doctorServiceBaseList->doctorServiceInfoMap val={}",JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 生成服务信息
     *
     * @param serviceInfo
     * @return
     */
    private DoctorServiceInfoConfig convertServiceInfo(Map.Entry<String, Object> serviceInfo) {
        Map<String, Object> serviceInfoMap = (Map<String, Object>) serviceInfo.getValue();
        DoctorServiceInfoConfig serviceConfig = new DoctorServiceInfoConfig();
        Object icon = serviceInfoMap.get(DoctorDetailConstant.SERVICE_ICON);
        serviceConfig.setIcon(icon == null ? null : icon.toString());
        Object name = serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME);
        serviceConfig.setName(name == null ? null : name.toString());
        Object name2 = serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME2);
        serviceConfig.setName2(name2 == null ? null : name2.toString());
        Object excludeSubList = serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXCLUDE_SUBLIST);
        serviceConfig.setExcludeSubList(excludeSubList == null ? null : (List<String>) excludeSubList);
        Object subListInfo = serviceInfoMap.get(DoctorDetailConstant.SERVICE_SUBLIST_INFO);
        serviceConfig.setSubListInfo(subListInfo == null ? null : (Map<String, Object>) subListInfo);
        Object ext = serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXT);
        serviceConfig.setExt(ext == null ? null : (Map<String, Object>) ext);
        Object splitChar = serviceInfoMap.get(DoctorDetailConstant.SERVICE_SPLIT_CHAR);
        serviceConfig.setSplitChar(splitChar == null ? null : splitChar.toString());
        Object desc= serviceInfoMap.get(DoctorDetailConstant.SERVICE_DESC);
        serviceConfig.setDesc(desc==null?null:desc.toString());
        Object priceDesc= serviceInfoMap.get(DoctorDetailConstant.SERVICE_PRICE_DESC);
        serviceConfig.setPriceDesc(priceDesc==null?null:priceDesc.toString());
        Object customSessionRound= serviceInfoMap.get(DoctorDetailConstant.CUSTOM_SESSION_ROUND);
        serviceConfig.setCustomSessionRound(customSessionRound == null ? null : (Integer) customSessionRound);
        Object skuLinkUrl= serviceInfoMap.get("skuLinkUrl");
        serviceConfig.setSkuLinkUrl(skuLinkUrl == null ? null :String.valueOf(skuLinkUrl));
        Object businessScene= serviceInfoMap.get("businessScene");
        serviceConfig.setBusinessScene(businessScene == null ? null :(Integer) businessScene);
        Object checkSubmitOrder= serviceInfoMap.get("checkSubmitOrder");
        serviceConfig.setCheckSubmitOrder(checkSubmitOrder == null ? null :(Boolean) checkSubmitOrder);
        Object judgeInDiag = serviceInfoMap.get("judgeInDiag");
        serviceConfig.setJudgeInDiag(judgeInDiag == null ? null :(Boolean) judgeInDiag);
        return serviceConfig;
    }

    /**
     * 创建用户参数
     *
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(PLUS_SING_DIAG_TYPE_ID);
        clientInfo.setToken(TOKEN);
        return clientInfo;
    }

    /**
     * 组装服务信息
     *
     * @param doctorId
     * @param item
     * @param activityMap
     * @return
     */
    private Services builderServices(Long doctorId, DoctorServiceInfoClientDTO item, Map<String, ActivitySkuDTO> activityMap) {
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(item.getCurrentPrice()));
        sers.setJdPrice(processPrice(item.getJdPrice()));
        sers.setServiceTypeId(item.getServiceTypeId());
        sers.setServiceTypeName(item.getServiceTypeName());
        sers.setSkuId(item.getSkuId());

        sers.setSourceId(item.getSourceId());
        sers.setSourceName(item.getSourceName());
        sers.setSkuImg(item.getSkuImg());
        sers.setSkuName(item.getSkuName());
        sers.setServiceUserNum(item.getServiceUserNum());
        sers.setOnSellStatus(item.getOnSellStatus());

        sers.setSceneCode(item.getSceneCode());
        sers.setBusinessTypeId(item.getBusinessTypeId());
        sers.setTeamId(item.getTeamId());
        sers.setTeamName(item.getTeamName());
        sers.setTeamMemberAmount(item.getTeamMemberAmount());
        sers.setMainSceneCode(item.getSceneCode());
        sers.setServiceGroupId(item.getServiceGroupId());
        sers.setDoctorId(doctorId);
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        return sers;
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price){
        if(price == null){
            return "0";
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0";
        }
        if(new BigDecimal(price.intValue()).compareTo(price)==0){
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        }else{
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    public void setMinPriceServicePackageToService(Long docId, String onLineChannelName, Collection<Services> sortedServiceList, Map<String, DoctorServiceInfoConfig> duccDoctorService) {
        boolean queryPackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SERVICE_PACKAGE_SWITCH, false);
        if (!queryPackageSwitch) {
            return;
        }
        List<ServicePackageClientDTO> servicePackageClientDTOS = doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(docId, onLineChannelName);
        if (CollectionUtil.isEmpty(servicePackageClientDTOS)) {
            logger.info("doctor_detail_frame_doctorServiceBaseList->setMinPriceServicePackageToService, servicePackageClientDTOS is empty");
            return;
        }
        DoctorServiceInfoConfig doctorServiceInfoConfig = duccDoctorService.get(SERVICE_PACKAGE);
        //获取最低价格服务包，用于医生主页展示
        ServicePackageClientDTO servicePackage = servicePackageClientDTOS.stream().min(Comparator.comparing(ServicePackageClientDTO::getServicePackagePrice)).get();
        sortedServiceList.add(covertServicePackageToService(servicePackage, doctorServiceInfoConfig));
    }

    /**
     * 服务包对象转换为服务对象
     * @param servicePackage 服务包信息
     * @return 服务信息
     */
    private Services covertServicePackageToService(ServicePackageClientDTO servicePackage, DoctorServiceInfoConfig doctorServiceInfoConfig) {
        if (servicePackage == null) {
            return null;
        }
        Services services = new Services();
        if (servicePackage.getServicePackagePrice() != null) {
            services.setJdPrice(servicePackage.getServicePackagePrice().toString());
            services.setCurrentPrice(servicePackage.getServicePackagePrice().toString());
        }
        if (doctorServiceInfoConfig != null) {
            services.setPriceDesc(doctorServiceInfoConfig.getPriceDesc());
            services.setSkuImg(doctorServiceInfoConfig.getIcon());
            services.setServiceTypeName(doctorServiceInfoConfig.getName());
            services.setDesc(doctorServiceInfoConfig.getDesc());
            String skuLinkUrl = doctorServiceInfoConfig.getSkuLinkUrl();
            if(StringUtil.isNotBlank(skuLinkUrl)){
                skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(servicePackage));
                services.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
            }
        }
        services.setServiceName(servicePackage.getServicePackageName());
        services.setSkuId(servicePackage.getServicePackageSku());
        services.setDoctorServiceType(DoctorServiceTypeEnum.HEALTH_MANAGE_PACKAGE.getType());
        return services;
    }
}
