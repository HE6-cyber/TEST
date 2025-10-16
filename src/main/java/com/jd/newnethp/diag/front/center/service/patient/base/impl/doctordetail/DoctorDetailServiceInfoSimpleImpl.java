package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生主页-医生服务信息，简化信息，只有普通定向图文、普通定向电话、普通定向视频
 *
 * @author zhangyafeng1
 * @date 2024-01-19 17:22
 */
@Service("doctorDetailServiceInfoSimpleImpl")
public class DoctorDetailServiceInfoSimpleImpl implements DoctorDetailServiceUnit {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DoctorDetailServiceInfoSimpleImpl.class);

    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private BusinessSourceService businessSourceService;

    /**
     * 组装相关业务数据
     * 各组件名称以doctor_detail_frame_开头，日志均以doctor_detail_frame_+组件名开头便于日志排查问题
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     * @param queryDoctorDetailParam   查询入参
     */
    @Override
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        logger.info("DoctorDetailServiceInfoSimpleImpl->buildDoctorDetailInfo->doctorDetail:{}, doctorDetailResponse:{}, doctorDetailConfigModule:{}, queryDoctorDetailParam:{}", JsonUtil.toJSONString(doctorDetail), JsonUtil.toJSONString(doctorDetailResponse), JsonUtil.toJSONString(doctorDetailConfigModule), JsonUtil.toJSONString(queryDoctorDetailParam));
        // 获取配置信息中的医生服务信息部分
        Map<String, Object> doctorServiceConfigMap = (Map<String, Object>) doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
        if (Objects.isNull(doctorServiceConfigMap) || doctorServiceConfigMap.size() < 0) {
            logger.error("doctor_detail_frame_DoctorDetailServiceInfoSimpleImpl->医生主页服务配置中展示服务配置解析失败！！！");
            return;
        }
//        doctorServiceListConfig.stream().collect(Collectors.toMap("", e -> e, (k1,k2) -> k1))

        // 先从医生服务中找出所有上架的服务
        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
        logger.info("DoctorDetailServiceInfoSimpleImpl->buildDoctorDetailInfo->serviceInfoList:{}, doctorDetail:{}, doctorServiceConfigMap:{}",
                JsonUtil.toJSONString(serviceInfoList), JsonUtil.toJSONString(doctorDetail), JsonUtil.toJSONString(doctorServiceConfigMap));

        // 按照配置中的分组处理每个分组，并返回最终的服务结果
        List<Services> doctorServiceList = dealServiceByGroup(doctorDetail, serviceInfoList, queryDoctorDetailParam, doctorServiceConfigMap);
        logger.info("DoctorDetailServiceInfoSimpleImpl->buildDoctorDetailInfo->doctorServiceList:{}", JsonUtil.toJSONString(doctorServiceList));
        doctorDetailResponse.setServiceList(new ArrayList<>(doctorServiceList));

        // 获取服务最低价格sku，这个东西目前好像只有前端埋点用
        this.getServiceLowPrice(serviceInfoList, doctorDetailResponse);
    }

    /**
     * 按照配置中的分组处理每个分组，并返回最终的服务结果
     * @param serviceInfoList 医生的sku列表
     * @param doctorServiceConfigMap 医生主页配置中的医生服务部分
     * @return
     */
    private List<Services> dealServiceByGroup(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceInfoClientDTO> serviceInfoList, QueryDoctorDetailParam queryDoctorDetailParam, Map doctorServiceConfigMap) {
        if (Objects.isNull(doctorServiceConfigMap) || doctorServiceConfigMap.size() == 0 || CollectionUtils.isEmpty(serviceInfoList)) {
            return new ArrayList<>();
        }
        List<Services> finalServiceList = new ArrayList<>();
        // 循环配置中的分组，按配置的顺序处理
        List<Map> doctorServiceGroupListConfigList = (List<Map>) doctorServiceConfigMap.get("groupList");
        for (Map doctorServiceGroupListItemConfigMap : doctorServiceGroupListConfigList) {
            List<DoctorServiceInfoClientDTO> doctorServiceList = new ArrayList<>();
//            List list = (List) doctorServiceGroupListItemConfigMap.get("serviceList");
//            Object o = list.get(0);
//            if (o instanceof String) {
//                logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->serviceList item is String");
//            } else if (o instanceof JSONObject) {
//                logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->serviceList item is JSONObject");
//            } else if (o instanceof Map) {
//                logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->serviceList item is Map");
//            } else {
//                logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->serviceList item is {}", o.getClass().getName());
//            }
            Set<Object> skuKeySet = ((List<JSONObject>) doctorServiceGroupListItemConfigMap.get("serviceList")).stream().map(e -> e.getString("skuKey")).collect(Collectors.toSet());
            logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->skuKeySet:{}", JsonUtil.toJSONString(skuKeySet));
            for (DoctorServiceInfoClientDTO dto : serviceInfoList) {
                String docServiceKey = new StringBuilder().append(dto.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                        .append(dto.getBusinessTypeId()).append(FrontConstant.UNDER_LINE)
                        .append(dto.getSceneCode()).toString();
                logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->docServiceKey:{}", docServiceKey);
                if (skuKeySet.contains(docServiceKey)) {
                    doctorServiceList.add(dto);
                }
            }
            logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceByGroup->doctorServiceList:{}", JsonUtil.toJSONString(doctorServiceList));
            if (CollectionUtil.isNotEmpty(doctorServiceList)) {
                // 这个组分好了，继续处理这个分组并得到这个分组最终的一条doctorService
                Services services = this.dealServiceGroupItem(doctorDetail, doctorServiceList, queryDoctorDetailParam, doctorServiceGroupListItemConfigMap, doctorServiceConfigMap);
                if (Objects.nonNull(services)) {
                    finalServiceList.add(services);
                }
            }
        }
        return finalServiceList;
    }

    /**
     *
     * @param doctorDetail 医生详情
     * @param doctorServiceList 医生sku列表(已经处理过的)
     * @param doctorServiceGroupListItemConfigMap 医生主页配置中的医生服务部分中的groupList中的一个item
     * @param doctorServiceConfigMap 医生主页配置中的医生服务部分
     * @return
     */
    private Services dealServiceGroupItem(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceInfoClientDTO> doctorServiceList, QueryDoctorDetailParam queryDoctorDetailParam,
                                          Map doctorServiceGroupListItemConfigMap, Map doctorServiceConfigMap) {
        logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceGroupItem->doctorServiceList:{}", JsonUtil.toJSONString(doctorServiceList));
        if (CollectionUtil.isEmpty(doctorServiceList)) {
            return null;
        }
        // 获取处理这组服务的脚本，如果存在就执行脚本，如果不存在，就走默认的
        String dealServiceScriptId = (String) doctorServiceGroupListItemConfigMap.get("dealService");
        if (StringUtil.isNotBlank(dealServiceScriptId)) {
            Map<String, Object> param = new HashMap<>();
            param.put("doctorServiceList", doctorServiceList);
            param.put("doctorServiceGroupListItemConfigMap", doctorServiceGroupListItemConfigMap);
            param.put("doctorServiceConfigMap", doctorServiceConfigMap);
            Services services = (Services) vegaService.executeScript(dealServiceScriptId, param);
            return services;
        }
        // 没配置脚本，就走默认的:处理义诊 -> 处理优惠券 -> 按价格和服务时长排序 -> 获取0号元素

        Map<String, Map> skuConfigMap = ((List<Map>) doctorServiceGroupListItemConfigMap.get("serviceList")).stream().collect(Collectors.toMap(e -> (String) e.get("skuKey"), e -> e, (k1, k2) -> k1));
        // 处理义诊
        Object openDoctorActivity = doctorServiceConfigMap.get("openDoctorActivity");
        if (Objects.nonNull(openDoctorActivity) && ((Boolean) openDoctorActivity)) {
            // 本需求不涉及，循环doctorServiceGroupList，找出参加义诊的sku，价格更改为义诊价格
        }

        List<Services> servicesList = new ArrayList<>();
        for (DoctorServiceInfoClientDTO dto : doctorServiceList) {
            String docServiceKey = new StringBuilder().append(dto.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                    .append(dto.getBusinessTypeId()).append(FrontConstant.UNDER_LINE)
                    .append(dto.getSceneCode()).toString();
            Map doctorServiceGruopListItemServiceListItemMap = skuConfigMap.get(docServiceKey);

            // 对象转换
            Services services = this.convertToServices(doctorDetail, dto, queryDoctorDetailParam, doctorServiceGroupListItemConfigMap, (Map) doctorServiceConfigMap.get("tenantSource"), doctorServiceGruopListItemServiceListItemMap);
            // 计算优惠券券后价
            Object openCoupon = doctorServiceGruopListItemServiceListItemMap.get("openCoupon");
            if (Objects.nonNull(openCoupon) && ((Boolean) openCoupon)) {
                // 本需求不涉及，计算优惠券，并将sku价格置为券后价
            }
            servicesList.add(services);

        }
        logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceGroupItem->排序前->servicesList:{}", JsonUtil.toJSONString(servicesList));
        // 排序
        servicesList.sort(new Comparator<Services>() {
            @Override
            public int compare(Services o1, Services o2) {
                return o1.getCurrentPrice().compareTo(o2.getCurrentPrice());
            }
        });
        logger.info("DoctorDetailServiceInfoSimpleImpl->dealServiceGroupItem->排序后->servicesList:{}", JsonUtil.toJSONString(servicesList));
        // 对象转化
        Services services = servicesList.get(0);
        return services;
    }

    /**
     * 医生服务转化为出参对象
     * @param doctorDetail 医生详情
     * @param doctorServiceInfo 医生sku列表(已经处理过的)
     * @param doctorServiceGroupListItemConfigMap 医生主页配置中的医生服务部分中的groupList中的一个item
     * @param doctorServiceTenantSourceConfigMap 医生主页配置中的医生服务部分中的tenantSource
     * @param doctorServiceGruopListItemServiceListItemMap 医生主页配置中的医生服务部分中的groupList中的一个item中的serviceList下的一个item
     * @return
     */
    private Services convertToServices(DoctorInfoDetailClientDTO doctorDetail, DoctorServiceInfoClientDTO doctorServiceInfo, QueryDoctorDetailParam queryDoctorDetailParam,
                                       Map doctorServiceGroupListItemConfigMap, Map doctorServiceTenantSourceConfigMap, Map doctorServiceGruopListItemServiceListItemMap) {
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(doctorServiceInfo.getCurrentPrice()));
        sers.setJdPrice(processPrice(doctorServiceInfo.getJdPrice()));
        sers.setServiceTypeId(doctorServiceInfo.getServiceTypeId());
        // 非医职业服务名称特殊处理
        if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList())
                && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != null
                && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1
                && StringUtil.isNotBlank((String) doctorServiceGroupListItemConfigMap.get("name2"))){
            sers.setServiceTypeName((String) doctorServiceGroupListItemConfigMap.get("name2"));
        } else {
            sers.setServiceTypeName((String) doctorServiceGroupListItemConfigMap.get("name"));
        }
        sers.setSkuId(doctorServiceInfo.getSkuId());
        sers.setSourceId(doctorServiceInfo.getSourceId());
        sers.setSourceName(doctorServiceInfo.getSourceName());
        sers.setSkuImg(doctorServiceInfo.getSkuImg());
        sers.setSkuName(doctorServiceInfo.getSkuName());
        sers.setServiceUserNum(doctorServiceInfo.getServiceUserNum());
        sers.setOnSellStatus(doctorServiceInfo.getOnSellStatus());
        sers.setSceneCode(doctorServiceInfo.getSceneCode());
        sers.setBusinessTypeId(doctorServiceInfo.getBusinessTypeId());
        sers.setTeamId(doctorServiceInfo.getTeamId());
        sers.setTeamName(doctorServiceInfo.getTeamName());
        sers.setTeamMemberAmount(doctorServiceInfo.getTeamMemberAmount());
        sers.setMainSceneCode(doctorServiceInfo.getSceneCode());
        sers.setServiceGroupId(doctorServiceInfo.getServiceGroupId());
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        sers.setDoctorId(doctorDetail.getDoctorId());
        sers.setSkuImg((String) doctorServiceGroupListItemConfigMap.get("icon"));
        sers.setDesc((String) doctorServiceGroupListItemConfigMap.get("desc"));
        sers.setExtDesc((String) doctorServiceGroupListItemConfigMap.get("extDesc"));
        String skuLinkUrl = (String) doctorServiceGroupListItemConfigMap.get("skuLinkUrl");
        if(StringUtil.isNotBlank(skuLinkUrl)){
            // 医生主页的定向图文以后会跳极速预问诊页，当医生主页外投时，每个外部场景对应的inquiryGuideScene都不同，配置在ducc中
            if (Objects.nonNull(queryDoctorDetailParam.getSourceId()) && skuLinkUrl.contains("inquiryGuideScene")) {
                QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
                param.setBusinessSource(queryDoctorDetailParam.getBusinessSource());
                Map<String, Object> sourceMappingInfo = businessSourceService.queryBusinessSourceMappingInfo(param);
                if (Objects.nonNull(sourceMappingInfo)) {
                    if (skuLinkUrl.contains("&")) {
                        skuLinkUrl = skuLinkUrl + "&businessSource=" + queryDoctorDetailParam.getBusinessSource();
                    } else {
                        skuLinkUrl = skuLinkUrl + "?businessSource=" + queryDoctorDetailParam.getBusinessSource();
                    }
                    Map<String, Object> doctorServiceList = (Map<String, Object>) sourceMappingInfo.get("doctorServiceList");
                    if (MapUtils.isNotEmpty(doctorServiceList)) {
                        String key = new StringBuilder().append(sers.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                                .append(sers.getBusinessTypeId()).append(FrontConstant.UNDER_LINE).append(sers.getSceneCode()).toString();
                        Map<String, Object> doctorServiceConfig = (Map<String, Object>) doctorServiceList.get(key);
                        Integer inquiryGuideScene = (Integer) doctorServiceConfig.get("inquiryGuideScene");
                        sers.setInquiryGuideScene(inquiryGuideScene);
                    }
                }
            }
            skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(sers));
            if (Objects.nonNull(queryDoctorDetailParam.getSourceId())) {
                if (skuLinkUrl.contains("&")) {
                    skuLinkUrl = skuLinkUrl + "&sourceId=" + queryDoctorDetailParam.getSourceId();
                } else {
                    skuLinkUrl = skuLinkUrl + "?sourceId=" + queryDoctorDetailParam.getSourceId();
                }
            }

            sers.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
        }
        if (sers.getCurrentPrice() != null) {
            //设置分隔符
            sers.setSplitChar((String)doctorServiceGroupListItemConfigMap.get("splitChar"));
            sers.setPriceDesc((String)doctorServiceGroupListItemConfigMap.get("priceDesc"));
        }
        Object o = doctorServiceTenantSourceConfigMap.get(doctorDetail.getTenantId());
        if (Objects.nonNull(o)) {
            sers.setSourceId((Integer) o);
        }

        // 处理问诊服务时长
        Map serviceLengthMap = (Map) doctorServiceGruopListItemServiceListItemMap.get("serviceLength");
        String dealType = (String) serviceLengthMap.get("dealType");
        switch (dealType) {
            case "useMainDoctor":
                // 单位是秒
                Integer serviceLength = 0;
                if (sers.getServiceTypeId() == 1) {
                    serviceLength = doctorServiceInfo.getServiceLength();
                } else {
                    serviceLength = doctorServiceInfo.getTelephoneServiceLength();
                }
                if (serviceLength != null && serviceLength > 300) {
                    Integer minute = serviceLength / 60;
                    String hour = minuteToHour(minute);
                    sers.setServiceSceneTime(hour);
                }
                break;
            case "useConfig":
                String serviceSceneTime = (String) serviceLengthMap.get("serviceSceneTime");
                sers.setServiceSceneTime(serviceSceneTime);
                break;


        }
        // 重置extDesc
        if (StringUtil.isNotBlank(sers.getExtDesc()) && sers.getExtDesc().contains("${")) {
            // 先通用处理一下，后面会按职业类型再处理，没配置的职业类型就走这个通用的
            String replace = FrontParseParamterUtil.findParamAndReplace(sers.getExtDesc(), JsonUtil.toJSONString(sers));
            logger.info("DoctorDetailServiceInfoSimpleImpl->convertToServices->1,extDesc:{}, replace:{}", sers.getExtDesc(), replace);
            sers.setExtDesc(replace);
        }
        Map extMap = (Map) doctorServiceGroupListItemConfigMap.get("ext");
        if (Objects.nonNull(extMap)) {
            // 处理desc
            Map descMap = (Map) extMap.get("desc");
            if (Objects.nonNull(descMap)) {
                 String desc = (String) descMap.get(doctorDetail.getProfessionInfoList().get(0));
                 if (StringUtil.isNotBlank(desc)) {
                     String replace = FrontParseParamterUtil.findParamAndReplace(desc, JsonUtil.toJSONString(sers));
                     logger.info("DoctorDetailServiceInfoSimpleImpl->convertToServices->2,professionType:{}, desc:{}, desc:{}, replace:{}", doctorDetail.getProfessionInfoList().get(0), desc, sers.getDesc(), replace);
                     sers.setDesc(replace);
                 }
            }
            // 处理extDesc
            Map extDescMap = (Map) extMap.get("extDesc");
            if (Objects.nonNull(extDescMap)) {
                String extDesc = (String) extDescMap.get(doctorDetail.getProfessionInfoList().get(0));
                if (StringUtil.isNotBlank(extDesc)) {
                    String replace = FrontParseParamterUtil.findParamAndReplace(extDesc, JsonUtil.toJSONString(sers));
                    logger.info("DoctorDetailServiceInfoSimpleImpl->convertToServices->3,professionType:{}, extDesc:{} extDesc:{}, replace:{}", doctorDetail.getProfessionInfoList().get(0), extDesc, sers.getExtDesc(), replace);
                    sers.setExtDesc(replace);
                }
            }
        }
        return sers;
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
     * 价格四舍五入，并去掉小数点
     * @param price 价格
     * @return 处理后价格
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

    /**
     * 获取最低价
     *
     * @param serviceInfoList 服务集合
     */
    private void getServiceLowPrice(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorDetailConfigDTO doctorDetailResponse) {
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
            logger.error("DoctorDetailServiceInfoSimpleImpl->getServiceLowPrice->业务异常, serviceInfoList:{}, doctorDetailResponse:{}",
                    JsonUtil.toJSONString(serviceInfoList), JsonUtil.toJSONString(doctorDetailResponse), e);
        }
        logger.info("DoctorDetailServiceInfoSimpleImpl->getServiceLowPrice->查询获取的最低价sku为=:{}", JSON.toJSONString(lowestSku));
        doctorDetailResponse.setLowestSku(lowestSku);
    }

}
