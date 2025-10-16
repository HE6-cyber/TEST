package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceEnum;
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceMarkDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 问诊记录会话详情页医生服务
 * 非主详情-diag_doctor_detail_config
 * 后面需求不用使用该组件-逻辑较老
 *
 * @author dupenglun
 * @date 2021-12-13 20:31
 */
@Deprecated
@Component("dialogServiceList")
public class DialogDoctorDetailServiceListImpl implements DoctorDetailServiceUnit {

    Logger logger = LoggerFactory.getLogger(DialogDoctorDetailServiceListImpl.class);

    /**
     * schedulePlanExportService
     */
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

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
     * 组装医生服务信息
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_dialogServiceList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctor_detail_frame_dialogServiceList->doctorId={}, tenantId={}, serviceList={}", doctorDetail.getDoctorId(), doctorDetail.getTenantId(), JsonUtil.toJSONString(doctorDetail.getDoctorServiceInfoClientDTO()));
            logger.info("doctor_detail_frame_dialogServiceList->doctorDetailResponse={}", JsonUtil.toJSONString(doctorDetailResponse));
            logger.info("doctor_detail_frame_dialogServiceList->doctorDetailConfigModule.getDoctorDetailConfig()={}", doctorDetailConfigModule.getDoctorDetailConfig());
            Object doctorServiceObj = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
            if (Objects.isNull(doctorServiceObj)) {
                logger.error("doctor_detail_frame_dialogServiceList->doctorService config is empty");
                return;
            }
            Map<String, Object> doctorService = (Map<String, Object>) doctorServiceObj;
            Map<String, DoctorServiceInfoConfig> duccDoctorService = getServiceConfigList(doctorService);
            if (CollectionUtils.isEmpty(duccDoctorService)) {
                logger.error("doctor_detail_frame_dialogServiceList->doctorService is null");
                return;
            }

            Map<String, List<Services>> serviceMap = builderServiceMap(doctorDetail, duccDoctorService, doctorService);
            logger.info("doctor_detail_frame_dialogServiceList->serviceMap val={}",JSON.toJSONString(serviceMap));
            Collection<Services> sortedServiceList = getSortedServiceVal(doctorService, serviceMap);
            // 设置角标
            setComerMarkType(sortedServiceList, doctorDetail.getDoctorServiceInfoClientDTO());

            logger.info("doctor_detail_frame_dialogServiceList->sortedServiceList val={}",JSON.toJSONString(sortedServiceList));
            doctorDetailResponse.setServiceList(new ArrayList<>(sortedServiceList));
        } catch (Exception e) {
            logger.error("医生服务接口解析失败", e);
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
        List<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<K, V>>()
        {
            @Override
            public int compare(Map.Entry<K, V> o1, Map.Entry<K, V> o2)
            {
                int compare = (o1.getValue()).compareTo(o2.getValue());
                return compare;
            }
        });

        Map<K, V> result = new LinkedHashMap<K, V>();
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
    private Collection<Services> getSortedServiceVal(Map<String, Object> doctorService, Map<String, List<Services>> doctorDetailMap) {
        Object serviceSort = doctorService.get(DoctorDetailConstant.SERVICE_SORT_KEY);
        LinkedList<Services> result = new LinkedList<>();
        if (Objects.isNull(serviceSort)) {
            for (Map.Entry<String, List<Services>> item : doctorDetailMap.entrySet()) {
                result.addAll(item.getValue());
            }
            return result;
        }

        Map<String, Integer> serviceSortMap = (Map<String, Integer>) serviceSort;
        //根据value排序
        Map<String, Integer> sortedServiceMap = sortByValueAscending(serviceSortMap);
        logger.info("doctor_detail_frame_dialogServiceList->getSortedServiceVal sorted service sortedServiceMap={}",JSON.toJSONString(sortedServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, Integer> item : sortedServiceMap.entrySet()) {
            String key = item.getKey();
            if (doctorDetailMap.containsKey(key)) {
                result.addAll(doctorDetailMap.get(key));
            }
        }
        logger.info("doctor_detail_frame_dialogServiceList->getSortedServiceVal result val={}",JSON.toJSONString(result));
        return result;
    }


    /**
     * * 装组服务
     * * 查询的结果与ducc匹配，能够匹配上的则显示
     * * 先匹配服务大类()的，再匹配小的，同时匹配要排除的项
     *
     * @param dto
     * @param duccDoctorService
     * @param doctorService
     */
    private Map<String, List<Services>> builderServiceMap(DoctorInfoDetailClientDTO dto, Map<String, DoctorServiceInfoConfig> duccDoctorService, Map<String, Object> doctorService) {
        List<DoctorServiceInfoClientDTO> serviceInfoList = dto.getDoctorServiceInfoClientDTO();
        //服务对应关系
        Map<String, List<Services>> servicesMap = new HashMap<>();
        Long doctorId = dto.getDoctorId();
        Map<String, String> excludeSceneMap = getExcludeScene(doctorService);
        //获取租户对应医生来源配置
        Map<String, Integer> tenantSourceMap = getTenantSource(doctorService);
        logger.info("doctor_detail_frame_dialogServiceList->过滤场景的scene val={}",JSON.toJSONString(excludeSceneMap));
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return servicesMap;
        }
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            //忽略非上架状态服务
            if (!DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfoDTO.getOnSellStatus())) {
                continue;
            }
            //不带场景
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            if (!duccDoctorService.containsKey(serviceKey)) {
                logger.info("doctor_detail_frame_dialogServiceList->在ducc中找不到配置的服务,serviceInfoDTO val={}", JSON.toJSONString(serviceInfoDTO));
                continue;
            }
            //屏蔽指定场景
            if (excludeSceneMap.containsKey(serviceInfoDTO.getSceneCode())) {
                continue;
            }
            //如果查询到的结果不为空，添加到服务列表中，否则跳过
            if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(serviceInfoDTO.getBusinessTypeId())) {
                String skuId = serviceInfoDTO.getSkuId().toString();
                ClientInfo clientInfo = getClientInfo();
                Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId.toString(), skuId, clientInfo);
                if (schedulePlanListByOrgId == null || schedulePlanListByOrgId.getData() == null || schedulePlanListByOrgId.getData().isEmpty()) {
                    continue;
                }
            }
            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.ROUND.getCode().equals(serviceInfoDTO.getSceneCode())){
                serviceKey = serviceSceneKey;
            }
            //设置问诊时长
            DoctorServiceInfoConfig doctorServiceConfig = duccDoctorService.get(serviceKey);
            serviceInfoDTO.setServiceTypeName(doctorServiceConfig.getName());
            Services services = builderServices(dto.getDoctorId(), serviceInfoDTO);
            services.setSkuImg(doctorServiceConfig.getIcon());
            setServiceDiagTime(doctorServiceConfig, serviceSceneKey, services);
            //设置分隔符
            services.setSplitChar(doctorServiceConfig.getSplitChar());
            services.setDesc(doctorServiceConfig.getDesc());
            services.setPriceDesc(doctorServiceConfig.getPriceDesc());
            //根据租户获取配置中"医生来源"信息
            if (tenantSourceMap.containsKey(dto.getTenantId())) {
                services.setSourceId(tenantSourceMap.get(dto.getTenantId()));
            }
            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
                servicesMap.get(serviceKey).add(services);
            }else {
                keepMinPriceService(servicesMap,services,serviceKey);
            }
        }
        String commonTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType();
        String roundTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType() + SPLIT_STR + SceneCodeEnum.ROUND.getCode();
        if (servicesMap.containsKey(commonTextService) && servicesMap.containsKey(roundTextService)) {
            servicesMap.remove(commonTextService);
        }
        return servicesMap;
    }

    /**
     * 取价格最低的一个
     * @param servicesMap
     * @param currentService
     * @param serviceKey
     */
    private void keepMinPriceService(Map<String, List<Services>> servicesMap,Services currentService,String serviceKey){
        List<Services> services = servicesMap.get(serviceKey);
        String oldCurrentPriceStr = services.get(0).getCurrentPrice();
        String newCurrentPriceStr = currentService.getCurrentPrice();
        if(StringUtils.isEmpty(oldCurrentPriceStr) || StringUtils.isEmpty(newCurrentPriceStr)){
            return;
        }
        Double  oldCurrPriceD= Double.parseDouble(oldCurrentPriceStr);
        Integer oldCurrPrice=oldCurrPriceD.intValue();
        Double newCurrPriceD = Double.parseDouble(newCurrentPriceStr);
        Integer newCurrPrice= newCurrPriceD.intValue();
        if(newCurrPrice < oldCurrPrice){
            servicesMap.remove(serviceKey).get(0);
            servicesMap.computeIfAbsent(serviceKey,s->new ArrayList<>());
            servicesMap.get(serviceKey).add(currentService);
        }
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
            logger.error("doctor_detail_frame_dialogServiceList->setServiceDiagTime->未设置问诊时长");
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
                }else {
                    serviceDiagTime = minuteToHour(minute);
                }
                break;
            }
        }
        if (!existsSubScene) {
            logger.warn("doctor_detail_frame_dialogServiceList->未匹配上场景，场景为"+serviceSceneKey);
            logger.warn("doctor_detail_frame_dialogServiceList->未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceConfig));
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
     * 获取租户sourceID配置
     *
     * @param doctorService
     * @return
     */
    private Map<String, Integer> getTenantSource(Map<String, Object> doctorService) {
        Map<String, Integer> sourceMap = new HashMap<>();
        Object tenantSource = doctorService.get(DoctorDetailConstant.TENANT_SOURCE);
        if (Objects.isNull(tenantSource)) {
            return sourceMap;
        }
        try {
            return (Map<String, Integer>) tenantSource;
        } catch (Exception e) {
            logger.error("DoctorDetailServiceListImpl-->getTenantSource, error");
        }
        return sourceMap;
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
            logger.info("doctor_detail_frame_dialogServiceList->getServiceKey->serviceTypeId or businessTypeId is null");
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
        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (CollectionUtils.isEmpty(doctorService)) {
            logger.error("doctor_detail_frame_dialogServiceList->getServiceConfigList->doctorService is null");
            return doctorServiceInfoMap;
        }
        Object showServiceListObj = doctorService.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);
        if (showServiceListObj == null) {
            logger.error("doctor_detail_frame_dialogServiceList->getServiceConfigList->医生服务为null");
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
        logger.info("doctor_detail_frame_dialogServiceList->doctorServiceInfoMap val={}",JSON.toJSONString(doctorServiceInfoMap));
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
     * @return
     */
    private Services builderServices(Long doctorId, DoctorServiceInfoClientDTO item) {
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
            return null;
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0";
        }
        return price.setScale(2, BigDecimal.ROUND_UP).toString();
    }

    /**
     * 设置服务角标类型
     * @param sortedServiceList
     */
    private void setComerMarkType(Collection<Services> sortedServiceList, List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO){
        if (CollectionUtil.isEmpty(sortedServiceList)) {
            return;
        }
        Map<String, String> contentMap = new HashMap<>();
        for (DoctorServiceInfoClientDTO doctorServiceInfo : doctorServiceInfoClientDTO) {
            String contentKey = doctorServiceInfo.getServiceTypeId() + SPLIT_STR + doctorServiceInfo.getBusinessTypeId();
            if (doctorServiceInfo.getTelephoneServiceLength() == null) {
                continue;
            }
            String diagServiceLength = String.valueOf(doctorServiceInfo.getTelephoneServiceLength() / 60);
            if (contentMap.containsKey(contentKey)) {
                contentMap.put(contentKey, contentMap.get(contentKey) + "/" + diagServiceLength);
                continue;
            }
            contentMap.put(contentKey, diagServiceLength);
        }
        logger.info("doctor_detail_frame_dialogServiceList->setComerMarkType, contentMap={}", JsonUtil.toJSONString(contentMap));
        for (Services services : sortedServiceList) {
            if (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(services.getSceneCode())) {
                services.setComerMarkType(4);
                continue;
            }
            if (ActivityTypeEnum.VOLUNTEER_DIAG.getId().equals(services.getActivityType())) {
                services.setComerMarkType(1);
                continue;
            }
            String contentKey = services.getServiceTypeId() + SPLIT_STR + services.getBusinessTypeId();
            if (DoctorServiceEnum.SERVICE_TYPE_PHONE.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_PHONE.getBusinessType().equals(services.getBusinessTypeId())) {
                services.setComerMarkType(2);
            }
            if (contentMap.containsKey(contentKey)) {
                services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(contentMap.get(contentKey) + "分钟"));
            }

        }
    }
}
