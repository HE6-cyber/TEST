package com.jd.newnethp.diag.front.center.script.mentalhealth

import com.github.pagehelper.util.StringUtil
import com.google.common.collect.Lists
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.DiseaseLabelsUnitImpl
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 脚本名称：MentalHealthServicesScript
 * 需求文档：https://cf.jd.com/pages/viewpage.action?pageId=1257256552
 * 处理医生服务类型
 * @author wangjunren1
 * @since 2023/5/16
 */
class MentalHealthServicesScriptNew extends SingletonScript {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(MentalHealthServicesScriptNew.class);

    /**
     * DUCC配置项
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 疾病标签原始节点
     */
    @Autowired
    private DiseaseLabelsUnitImpl diseaseLabelsUnit;

    /**
     * 医生信息MAP
     */
    private static final String DOCTOR_INFO_MAP = "doctorInfoMap";

    /**
     * 医生项集合
     */
    private static final String DOCTOR_ITEM_LIST = "doctorItemList";

    /**
     * 医生列表查询补充DTO
     */
    private static final String DOCTOR_LIST_SEARCH_SUPPORT = "doctorListSearchSuppor";

    /**
     * 医生列表查询补充DTO
     */
    private static final String MENTAL_HEALTH_SERVICES_ABLE_FLAG = "mentalHealthServicesAbleFlag";

    /**
     * sceneCodeList 用来过滤Sku的场景
     */
    private static final List<String> SCENE_CODE_LIST = Lists.newArrayList("basic", "customTime");

    /**
     * 脚本入口
     */
    @Override
    Object run(Binding binding) {
        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable(DOCTOR_INFO_MAP);
        List<DoctorListItemDTO> doctorListItemDTOList = (List< DoctorListItemDTO>) binding.getVariable(DOCTOR_ITEM_LIST);
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable(DOCTOR_LIST_SEARCH_SUPPORT);

        logger.info("MentalHealthServices -> run()，脚本逻辑开始执行, doctorInfoDtoMap:{}, doctorListItemDTOList:{}, doctorListSearchSuppor:{}", JsonUtil.toJSONString(doctorInfoDtoMap), JsonUtil.toJSONString(doctorListItemDTOList), JsonUtil.toJSONString(doctorListSearchSuppor));

        if (CollectionUtil.isNotEmpty(doctorListItemDTOList)) {
            //获取医生服务-DUCC配置项
            Map<String, Map<String, Object>> doctorServiceInfoConfig = getDoctorServiceInfoConfig(doctorListSearchSuppor);

            //处理每条医生信息 1、过滤非上架&非定向图文电话视频服务项（对该类医生进行打标） 2、计算并获取上架&非定向图文电话视频最低价格
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemDTOList) {
                if (Objects.isNull(doctorListItemDTO)) {
                    continue;
                }
                //获取当前医生的服务列表
                List<Services> doctorServiceInfoList = doctorListItemDTO.getServiceList();
                //改医生合适的服务列表集合（上架&定向图文电话视频-DUCC配置为准，可动态增加）
                List<DoctorServiceInfoDTO> ableDoctorServiceList = Lists.newArrayList();
                if (CollectionUtil.isNotEmpty(doctorServiceInfoList)) {
                    logger.info("MentalHealthServices -> doctorServiceInfoList1:{}", JsonUtil.toJSONString(doctorServiceInfoList));
                    //过滤出在售的服务
                    doctorServiceInfoList = doctorServiceInfoList.stream().filter(services -> {
                        if (Objects.nonNull(services)) {
                            //判断是上架
                            Boolean onSell = DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(services.getOnSellStatus());
                            //"sceneCode":"customTime" || "sceneCode":"basic"
                            Boolean sceneCodeAble = SCENE_CODE_LIST.contains(services.getSceneCode());
                            return sceneCodeAble & onSell;
                        }
                        return false;
                    }).collect(Collectors.toList());
                    logger.info("MentalHealthServices -> doctorServiceInfoList2:{}", JsonUtil.toJSONString(doctorServiceInfoList));
                    //将服务按照服务[类型_业务类型]的格式进行分组-通过DUCC配置项获取对应的临时服务集合
                    List<TempServiceInfo> tempServiceInfoList = getTempServiceInfos(doctorServiceInfoConfig, doctorServiceInfoList, ableDoctorServiceList);
                    com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO doctorServiceInfoDto = new com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO();
                    if (CollectionUtil.isNotEmpty(tempServiceInfoList)) {
                        //符合条件的临时服务集合不为空-则将该医生打标为符合标准-后续不会被过滤掉-同时包装当前医生拥有的服务描述[图文、电话、视频]
                        List<String> doctorServiceInfoStrList = tempServiceInfoList.stream().sorted(Comparator.comparing(TempServiceInfo::getSort)).map(TempServiceInfo::getServiceName).collect(Collectors.toList());
                        doctorServiceInfoDto.setDoctorServiceInfoList(doctorServiceInfoStrList);
                    }
                    logger.info("MentalHealthServices -> doctorServiceInfoDto3:{}", JsonUtil.toJSONString(doctorServiceInfoDto));
                    //返回符合标准的医生服务Dto-内含对应服务标签描述
                    doctorListItemDTO.setDoctorServiceInfo(doctorServiceInfoDto);
                }

                //映射所有符合标准的服务的JDPrice-准备用来计算最低价
                List<BigDecimal> abelPrice = ableDoctorServiceList.stream().map(DoctorServiceInfoDTO::getJdPrice).collect(Collectors.toList());
                //计算并设置最低价
                setMinPrice(doctorListItemDTO, abelPrice);
            }
        }
    }

    /**
     * 计算并设置最低价
     */
    private void setMinPrice(DoctorListItemDTO doctorListItemDTO, List<BigDecimal> abelPrice) {
        String minPrice = priceProcessing(abelPrice);
        PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = new PriceDiscountsVolunteerDiagDTO();
        priceDiscountsVolunteerDiag.setServiceMinPrice(minPrice);
        doctorListItemDTO.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
    }

    /**
     * 将服务按照服务[类型_业务类型]的格式进行分组-通过DUCC配置项获取对应的临时服务集合
     */
    private List<TempServiceInfo> getTempServiceInfos(Map<String, Map<String, Object>> doctorServiceInfoConfig, List<Services> doctorServiceInfoList, List<DoctorServiceInfoDTO> ableDoctorServiceList) {
        Map<String, List<Services>> doctorServiceGroup = doctorServiceInfoList.stream().collect(Collectors.groupingBy(doctorServiceInfoDTO -> doctorServiceInfoDTO.getServiceTypeId() + "-" + doctorServiceInfoDTO.getBusinessTypeId()));
        logger.info("MentalHealthServices -> run()，脚本逻辑开始执行, doctorServiceGroup:{}", JsonUtil.toJSONString(doctorServiceGroup));
        List<TempServiceInfo> tempServiceInfoList = Lists.newArrayList();
        for (String perKey : doctorServiceInfoConfig.keySet()) {
            logger.info("MentalHealthServices -> run()，perKey:{}; doctorServiceGroup:{}", perKey, JsonUtil.toJSONString(doctorServiceGroup));
            if (doctorServiceGroup.containsKey(perKey)) {
                Map<String, Object> stringObjectMap = doctorServiceInfoConfig.get(perKey);
                TempServiceInfo tempServiceInfo = new TempServiceInfo();
                tempServiceInfo.setServiceName((String) stringObjectMap.get("serviceName"));
                tempServiceInfo.setSort((Integer) stringObjectMap.get("sort"));
                tempServiceInfoList.add(tempServiceInfo);
                List<Services> services = doctorServiceGroup.get(perKey);
                for (Services service : services) {
                    DoctorServiceInfoDTO doctorServiceInfoDTO = new DoctorServiceInfoDTO();
                    doctorServiceInfoDTO.setServiceTypeId(service.getServiceTypeId());
                    doctorServiceInfoDTO.setServiceTypeName(service.getServiceTypeName());
                    String jdPrice = service.getJdPrice();
                    if (StringUtil.isNotEmpty(jdPrice)) {
                        doctorServiceInfoDTO.setJdPrice(new BigDecimal(jdPrice));
                    }
                    String currentPrice = service.getCurrentPrice();
                    if (StringUtil.isNotEmpty(currentPrice)) {
                        doctorServiceInfoDTO.setCurrentPrice(new BigDecimal(currentPrice));
                    }
                    doctorServiceInfoDTO.setSkuId(service.getSkuId());
                    doctorServiceInfoDTO.setOnSellStatus(service.getOnSellStatus());
                    doctorServiceInfoDTO.setServiceUserNum(service.getServiceUserNum());
                    doctorServiceInfoDTO.setBusinessType(service.getBusinessTypeId());
                    String originPrice = service.getOriginPrice();
                    if (StringUtil.isNotEmpty(originPrice)) {
                        doctorServiceInfoDTO.setOriginPrice(new BigDecimal(originPrice));
                    }
                    ableDoctorServiceList.add(doctorServiceInfoDTO);
                }
            }
        }
        return tempServiceInfoList;
    }

    /**
     * 获取医生服务-DUCC配置项
     */
    private Map<String, Map<String, Object>> getDoctorServiceInfoConfig(DoctorListSearchSupportDTO doctorListSearchSuppor) {
        Map<String, Object> doctorServiceInfo = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_SERVICE_CONFIG);
        Map<String, Map<String, Object>> doctorServiceInfoConfig = (Map<String, Map<String, Object>>) doctorServiceInfo.get(DoctorListConfigConstants.DOCTOR_SERVICE_INFO_CONFIG);
        return doctorServiceInfoConfig;
    }

    /**
     * 价格处理
     * 从价格集合中找到最低价格
     * 获取最低价格的小数部分，保留两位小数
     * 如果价格超过1万则按X.X万形式展示
     *
     * @param servicePrices 价格集合
     * @return 处理结果
     */
    private String priceProcessing(List<BigDecimal> servicePrices) {
        logger.info("doctor_list_frame_doctorService -> priceProcessing -> servicePrices={}", JsonUtil.toJSONString(servicePrices));
        String minPriceStr;
        BigDecimal serviceMinPrice = servicePrices.stream().filter(price -> Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) >= 0).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal fractionalPart = serviceMinPrice.divideAndRemainder(BigDecimal.valueOf(1))[1];
        if (fractionalPart.compareTo(BigDecimal.ZERO) > 0) {
            serviceMinPrice = serviceMinPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        BigDecimal divideResult = serviceMinPrice.divide(BigDecimal.valueOf(10000), BigDecimal.ROUND_HALF_DOWN);
        if (divideResult.compareTo(BigDecimal.valueOf(1)) > 0) {
            minPriceStr = "￥"+divideResult.setScale(1, BigDecimal.ROUND_HALF_UP)+"万元起";
        } else {
            minPriceStr = "￥"+serviceMinPrice.stripTrailingZeros().toPlainString()+"元起";
        }
        return minPriceStr;
    }

    /**
     * 临时医生服务信息
     */
    private static class TempServiceInfo {

        /**
         * 服务名称
         */
        private String serviceName;

        /**
         * 排序字段
         */
        private Integer sort;

        String getServiceName() {
            return serviceName;
        }

        void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }

        Integer getSort() {
            return sort;
        }

        void setSort(Integer sort) {
            this.sort = sort;
        }
    }
}
