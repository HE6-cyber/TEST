package com.jd.newnethp.diag.front.center.script.doctordetail

import com.alibaba.fastjson.JSON
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam
import org.apache.commons.collections.MapUtils
import org.apache.commons.lang.StringUtils
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 注意：不要在此脚本新增逻辑，正在迁移至FrontFassDoctorDetailServiceExtendScript脚本
 * 新代码定位：com.jd.newnethp.diag.front.center.service.script.doctordetail.FrontFassDoctorDetailServiceExtendScript#serviceTimeProcesser
 *
 * 医生主页设置服务问诊时长
 * author zhangshaodi
 * doctorDetailSetDoctorServiceTime
 * @date 2023/6/20 11:27
 */
class DoctorDetailSetDoctorServiceTime extends SingletonScript {
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";
    /**
     * 默认问诊时长
     */
    private final static String DEFAULT_DIAG_TIME = "30分钟";

    private final static Integer MINUTE = 60;
    private final static Integer FIVE_MINUTE = MINUTE * 5;
    private final static Integer ZERO_MINUTE = 0;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    Object run(Binding binding) {
        logger.info("DoctorDetailSetDoctorServiceTimexuheng script doctorDetailConfigDTO");
        if (Objects.isNull(binding.getVariable("doctorDetailConfigDTO"))) {
            logger.info("DoctorDetailSetDoctorServiceTime script doctorDetailConfigDTO is null");
            return null;
        }
        DoctorDetailConfigDTO response = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailConfigDTO");
        List<Services> serviceList = response.getServiceList();
        if (CollectionUtil.isEmpty(serviceList)) {
            return null;
        }

        if (Objects.isNull(binding.getVariable("doctorDetailModuleDTO"))) {
            logger.info("DoctorDetailSetDoctorServiceTime script doctorDetailModuleDTO is null");
            return null;
        }
        DoctorDetailModuleDTO doctorDetailConfigModule = (DoctorDetailModuleDTO) binding.getVariable("doctorDetailModuleDTO");
        logger.info("DoctorDetailSetDoctorServiceTime script doctorDetailConfigModule={}", JsonUtil.toJSONString(doctorDetailConfigModule));
        //回去ducc配置的服务
        Map<String, DoctorServiceInfoConfig> duccDoctorService = getDuccDoctorService(doctorDetailConfigModule);
        if (MapUtils.isEmpty(duccDoctorService)) {
            logger.error("DoctorDetailSetDoctorServiceTime->duccDoctorService is null");
            return null;
        }
        logger.info("DoctorDetailSetDoctorServiceTime duccDoctorService={}", JsonUtil.toJSONString(duccDoctorService));
        //设置服务时长
        setServiceTime(response, duccDoctorService);
        //设置卖点详情 -已迁移到FrontFassDoctorDetailServiceExtendScript脚本处理
        //setServiceDesc(response, duccDoctorService)
        return response;
    }
    /**
     * 设置服务时长
     * @param response
     * @param duccDoctorService
     */
    private void setServiceTime(DoctorDetailConfigDTO response, Map<String, DoctorServiceInfoConfig> duccDoctorService) {

        List<Services> serviceList = response.getServiceList();
        if (CollectionUtil.isEmpty(serviceList)) {
            return;
        }
        for (Services item : serviceList) {
            // 视频和电话不在此处理服务时长,修改FrontFassDoctorDetailServiceExtendScript脚本实现
            if ((item.getServiceTypeId() == 2 || item.getServiceTypeId() == 3) && item.getBusinessTypeId() == 0) {
                continue;
            }
            // 门诊加号不处理时长
            if (item.getServiceTypeId() == 4 && item.getBusinessTypeId() == 19) {
                continue;
            }
            // 新老私人医生服务不在此脚本处理时长
            if (item.getServiceTypeId() == 1 && (item.getBusinessTypeId() == 8 || item.getBusinessTypeId() == 30)) {
                continue;
            }
            // 专家团队不处理时长
            if (item.getServiceTypeId() == 1 && item.getBusinessTypeId() == 13) {
                continue;
            }
            UmpUtil.getInstance().startAndEnd("DoctorDetailSetDoctorServiceTime_call_monitor");
            try {
                String serviceJoin = item.getServiceTypeId() +"_"+ item.getBusinessTypeId() +"_"+ item.getSceneCode();
                logger.info("DoctorDetailSetDoctorServiceTime->服务【{}】还在执行此脚本逻辑！", serviceJoin);
            } catch (Exception e) {
                logger.error("DoctorDetailSetDoctorServiceTime->服务信息打印发生错误！");
            }
            //获取单个服务对应的配置信息
            DoctorServiceInfoConfig doctorServiceInfoConfig = getDoctorServiceInfoConfig(item, duccDoctorService);
            if (Objects.nonNull(doctorServiceInfoConfig)) {
                //设置本地服务时长
                setConfigServiceTime(doctorServiceInfoConfig, item);

                //设置随访服务时长
                setSurveServiceTime(response, item);

                //查主数据服务时长
                reSetServiceSceneTime(doctorServiceInfoConfig, response, item);
                //义诊活动服务时长-目前只有卫材医生主页在用
                reSetServiceSceneTimeByActivity(doctorServiceInfoConfig, response, item);

                String extDesc = doctorServiceInfoConfig.getExtDesc();
                if (StringUtil.isNotBlank(extDesc) && extDesc.contains("{time}")) {
                    String replace = extDesc.replace("{time}", item.getServiceSceneTime());
                    item.setExtDesc(replace);
                }
            }
        }
    }

    /**
     * 获取服务对应的配置信息
     * @param services
     * @param duccDoctorService
     * @return
     */
    private DoctorServiceInfoConfig getDoctorServiceInfoConfig(Services services, Map<String, DoctorServiceInfoConfig> duccDoctorService) {

        DoctorServiceInfoConfig doctorServiceInfoConfig = null;
        //带场景的服务key拼接
        String serviceSceneKey = getServiceKey(services, true);
        doctorServiceInfoConfig = duccDoctorService.get(serviceSceneKey);
        if (Objects.nonNull(doctorServiceInfoConfig)) {
            return doctorServiceInfoConfig;
        }

        //不带场景的服务key拼接
        String serviceKey = getServiceKey(services, false);
        doctorServiceInfoConfig = duccDoctorService.get(serviceKey);
        if (Objects.nonNull(doctorServiceInfoConfig)) {
            return doctorServiceInfoConfig;
        }
        return null;
    }

    /**
     * 设置配置的服务时长
     * @param doctorServiceInfoConfig
     * @param services
     */
    private void setConfigServiceTime(DoctorServiceInfoConfig doctorServiceInfoConfig, Services services) {

        if (services.getCurrentPrice() == null) {
            logger.info("DoctorDetailSetDoctorServiceTime->setConfigServiceTime->currentPrice is null serviceTypeId={},services={}", services.getServiceTypeId(), JsonUtil.toJSONString(services));
            return;
        }

        Map<String, Object> subListInfoMap = doctorServiceInfoConfig.getSubListInfo();
        String serviceDiagTime = DEFAULT_DIAG_TIME;
        Boolean existsSubScene = false;
        if (MapUtils.isEmpty(subListInfoMap)) {
            logger.error("DoctorDetailSetDoctorServiceTime->setConfigServiceTime->未设置问诊时长");
            return;
        }
        logger.info("DoctorDetailSetDoctorServiceTime->services>setConfigServiceTime->serviceTypeId={},services={}", services.getServiceTypeId(), JsonUtil.toJSONString(services));
        /**
         *
         * countServiceTime是新增字段（私人医生需求中加的），代表本地配置的服务时长是都需要计算
         * 如果某个服务配置的服务时长不需要计算 配上countServiceTime 设为false
         * 线上已有的服务配的服务时长 不用配countServiceTime  默认会计算服务时长，也可以配上countServiceTime 设为true
         *
         * 判断配置的时间是否需要计算下
         * 1、以前是配置的分钟数，获取到后需要计算成小时
         * 2、现在发现这种方式不好使，于是直接配成了最终的时间 比如2小时、1个月等时间
         */
        Boolean countServiceTime = true;
        Boolean countServiceTimeConfig = doctorServiceInfoConfig.getCountServiceTime();
        if (countServiceTimeConfig != null) {
            countServiceTime = countServiceTimeConfig;
        }
        logger.info("DoctorDetailSetDoctorServiceTime->countServiceTime>setConfigServiceTime->serviceTypeId={},countServiceTime={}", services.getServiceTypeId(), countServiceTime);

        //带场景的服务key拼接
        String serviceSceneKey = getServiceKey(services, true);
        for (Map.Entry<String, Object> item : subListInfoMap.entrySet()) {
            String subScene = item.getKey();
            Object configMinute = item.getValue();
            if (Objects.equals(subScene, serviceSceneKey)) {
                existsSubScene = true;

                if (countServiceTime) {
                    Integer minute = Integer.parseInt(configMinute.toString());
                    //特殊处理，门诊加号没有问诊时间
                    if (Integer.valueOf(0).equals(minute)) {
                        serviceDiagTime = null;
                    } else {
                        serviceDiagTime = minuteToHour(minute);
                    }
                } else {
                    String serviceDiagTimeConfig = configMinute.toString();
                    serviceDiagTime = serviceDiagTimeConfig;
                    //特殊处理，门诊加号没有问诊时间
                    if ("0".equals(serviceDiagTimeConfig)) {
                        serviceDiagTime = null;
                    }
                }
                break;
            }
        }

        logger.info("DoctorDetailSetDoctorServiceTime->setConfigServiceTime->serviceTypeId={} businessTypeId={} sceneCode={} serviceDiagTime={}", services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), serviceDiagTime);
        if (!existsSubScene) {
            logger.info("DoctorDetailSetDoctorServiceTime->setConfigServiceTime->未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceInfoConfig));
        } else {
            services.setServiceSceneTime(serviceDiagTime);
        }
    }

    /**
     * 设置随访服务时长
     * @param services
     */
    private void setSurveServiceTime(DoctorDetailConfigDTO response, Services services) {
        String serviceKey = getServiceKey(services, false);
        String key = ServiceTypeEnum.SUPPLEMENT.getId() + SPLIT_STR + BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType();
        if (serviceKey.equals(key)) {
            Integer surveyCount = services.getSurveyCount();
            if (surveyCount == 1) {
                try {
                    DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                    List<Integer> businessTypeList = new ArrayList<>();
                    businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
                    doctorDetailClientParam.setBusinessTypeList(businessTypeList);
                    doctorDetailClientParam.setDoctorId(response.getDoctorId());
                    doctorDetailClientParam.setTenantId(Objects.nonNull(response.getTenantId()) ? response.getTenantId() : TenantTypeEnum.JD_JD.getCode());
                    doctorDetailClientParam.setStatus(-1);
                    DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
                    if (Objects.isNull(doctorInfoDetailClientDTO) || CollectionUtil.isEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())) {
                        return;
                    }
                    List<DoctorServiceInfoClientDTO> serviceInfoList = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> (DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL == serviceInfo.getOnSellStatus()
                            && ServiceTypeEnum.SUPPLEMENT.getId() == serviceInfo.getServiceTypeId() &&
                            BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType() == serviceInfo.getBusinessTypeId()
                            && !"commonZero".equals(serviceInfo.getSceneCode()))).collect(Collectors.toList());
                    if (CollectionUtil.isEmpty(serviceInfoList) || Objects.is(serviceInfoList.get(0)) || Objects.isNull(serviceInfoList.get(0).getSkuId())) {
                        return;
                    }
                    logger.info("serviceInfoList.get(0).getSkuId()={}", serviceInfoList.get(0).getSkuId());
                    // 天处理
                    TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
                    templateQueryBySkuIdParam.setSkuId(Objects.isNull(services.getSkuId()) ? serviceInfoList.get(0).getSkuId() : services.getSkuId());
                    SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
                    if (Objects.nonNull(surveyTemplateDTO)) {
                        services.setServiceSceneTime(surveyTemplateDTO.getTaskDays() + "天");
                    }
                } catch (Exception e) {
                    logger.warn("DoctorDetailSetDoctorServiceTime->setConfigServiceTime->随访模板查询错误", e);
                }
            }
        }
    }


    /**
     * 设置主数据的服务时长
     * @param doctorServiceInfoConfig
     * @param doctorDetailResponse
     * @param services
     */
    private void reSetServiceSceneTime(DoctorServiceInfoConfig doctorServiceInfoConfig, DoctorDetailConfigDTO doctorDetailResponse, Services services) {
        try {
            logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTime serviceTypeId={},services={}", services.getServiceTypeId(), JsonUtil.toJSONString(services));
            /**
             * getMainDataServiceTime 是新增字段 代表是否查主数据的服务时长
             * 如果某个服务需要查主数据服务时长 配上getMainDataServiceTime 设为true
             * 线上已有的服务可以不配 getMainDataServiceTime 默认不查主数据服务时长
             */
            //
            if (!Objects.equals(Boolean.TRUE, doctorServiceInfoConfig.getGetMainDataServiceTime())) {
                return
            }

            //查主数据医生服务信息
            DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = getDoctorServiceInfoClientDTO(doctorDetailResponse, services);
            if (doctorServiceInfoClientDTO == null) {
                logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTime-> doctorServiceInfoClientDTO is null");
                return;
            }

            Integer serviceLength = 0;
            if (services.getServiceTypeId() == 1) {
                serviceLength = doctorServiceInfoClientDTO.getServiceLength();
            } else {
                serviceLength = doctorServiceInfoClientDTO.getTelephoneServiceLength();
            }
            logger.info("DoctorDetailSetDoctorServiceTime->reSetServiceSceneTime->serviceTypeId={} businessTypeId={} sceneCode={} serviceLength={}", services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), serviceLength);

            //大于5分钟才用主数据服务时长
            if (serviceLength != null && serviceLength > FIVE_MINUTE) {
                Integer minute = (serviceLength / MINUTE) as int;
                String hour = minuteToHour(minute);
                logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTime -> hour={}", hour);
                services.setServiceSceneTime(hour);
            }

            String desc = services.getDesc();
            if (StringUtil.isNotBlank(desc) && desc.contains("{time}")) {
                String replace = desc.replace("{time}", services.getServiceSceneTime());
                services.setDesc(replace);
            }
            logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTime-> services={}", JsonUtil.toJSONString(services));
        } catch (Exception e) {
            logger.error("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTime error", e);
        }
    }

    /**
     * 设置主数据的服务时长
     * @param doctorServiceInfoConfig
     * @param doctorDetailResponse
     * @param services
     */
    private void reSetServiceSceneTimeByActivity(DoctorServiceInfoConfig doctorServiceInfoConfig, DoctorDetailConfigDTO doctorDetailResponse, Services services) {
        try {
            logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTimeByActivity serviceTypeId={},services={}," +
                    "doctorServiceInfoConfig={}", services.getServiceTypeId(), JsonUtil.toJSONString(services), JsonUtil.toJSONString(doctorServiceInfoConfig));

            if (!Objects.equals(Boolean.TRUE, doctorServiceInfoConfig.getUseVolunteerActiveDiagTime()) ||
                    null == services.getActivityId() || null == services.getVolunteerActiveDiagTime()) {
                return;
            }

            Integer serviceLength = services.getVolunteerActiveDiagTime() * 60;
            logger.info("DoctorDetailSetDoctorServiceTime->reSetServiceSceneTimeByActivity->serviceTypeId={} businessTypeId={} sceneCode={} serviceLength={}", services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), serviceLength);

            //大于5分钟才用主数据服务时长
            if (serviceLength != null && serviceLength > ZERO_MINUTE) {
                Integer minute = (serviceLength / MINUTE) as int;
                String hour = minuteToHour(minute);
                logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTimeByActivity -> hour={}", hour);
                services.setServiceSceneTime(hour);
            }

            String desc = doctorServiceInfoConfig.getDesc();
            if (StringUtil.isNotBlank(desc) && desc.contains("{time}")) {
                String replace = desc.replace("{time}", services.getServiceSceneTime());
                services.setDesc(replace);
            }
            logger.info("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTimeByActivity-> services={}", JsonUtil.toJSONString(services));
        } catch (Exception e) {
            logger.error("DoctorDetailSetDoctorServiceTime-->reSetServiceSceneTimeByActivity error", e);
        }
    }

    /**
     * 获取主数据医生的服务信息
     * @param doctorDetailResponse
     * @param services
     * @return
     */
    private DoctorServiceInfoClientDTO getDoctorServiceInfoClientDTO(DoctorDetailConfigDTO doctorDetailResponse, Services services) {
        Long doctorId = doctorDetailResponse.getDoctorId();
        String tenantId = doctorDetailResponse.getTenantId();
        Long skuId = services.getSkuId();
        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setSkuId(skuId);
        clientParam.setTenantId(tenantId);
        clientParam.setDocId(doctorId);

        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
        return doctorServiceInfoClientDTO;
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
                if ((minute / hourUnit) as int == 0) {
                    resultStr = minute % hourUnit + minStr;
                } else {
                    if (minute % hourUnit == 0) {
                        resultStr = minute / hourUnit + hourStr;
                    } else {
                        resultStr = ((minute / hourUnit) as int + hourStr + minute % hourUnit + minStr);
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
     * 获取ducc配置服务
     * @param doctorDetailConfigModule
     * @return
     */
    private Map<String, DoctorServiceInfoConfig> getDuccDoctorService(DoctorDetailModuleDTO doctorDetailConfigModule) {
        // 解析ducc医生服务配置
        Object doctorServiceObj = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
        if (Objects.isNull(doctorServiceObj)) {
            logger.error("DoctorDetailSetDoctorServiceTime getDuccDoctorService doctorServiceObj is empty");
            return null;
        }
        Map<String, Object> doctorServiceConfig = (Map<String, Object>) doctorServiceObj;
        Map<String, DoctorServiceInfoConfig> duccDoctorService = this.getServiceConfigList(doctorServiceConfig);
        return duccDoctorService;
    }


    /**
     * 解析医生服务列表配置
     *
     * @param doctorServiceConfig 医生服务配置
     * @return 医生服务类型拼接key，医生配置信息
     */
    private Map<String, DoctorServiceInfoConfig> getServiceConfigList(Map<String, Object> doctorServiceConfig) {
        logger.info("DoctorDetailSetDoctorServiceTime->getServiceConfigList->doctorServiceConfig={}", JSON.toJSONString(doctorServiceConfig));
        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (MapUtils.isEmpty(doctorServiceConfig)) {
            logger.error("DoctorDetailSetDoctorServiceTime->getServiceConfigList->doctorServiceConfig is null");
            return doctorServiceInfoMap;
        }
        Object showServiceListObj = doctorServiceConfig.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);
        if (Objects.isNull(showServiceListObj)) {
            logger.error("DoctorDetailSetDoctorServiceTime->getServiceConfigList->医生服务为null");
            return doctorServiceInfoMap;
        }
        List<Map<String, Object>> showServiceList = (List<Map<String, Object>>) showServiceListObj;
        for (Map<String, Object> item : showServiceList) {
            for (Map.Entry<String, Object> serviceItem : item.entrySet()) {
                String key = serviceItem.getKey();
                if (!doctorServiceInfoMap.containsKey(key)) {
                    Map<String, Object> serviceInfoMap = (Map<String, Object>) serviceItem.getValue();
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
                    Object desc = serviceInfoMap.get(DoctorDetailConstant.SERVICE_DESC);
                    serviceConfig.setDesc(desc == null ? null : desc.toString());
                    Object extDesc = serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXTDESC);
                    serviceConfig.setExtDesc(extDesc == null ? null : extDesc.toString());
                    Object priceDesc = serviceInfoMap.get(DoctorDetailConstant.SERVICE_PRICE_DESC);
                    serviceConfig.setPriceDesc(priceDesc == null ? null : priceDesc.toString());
                    Object customSessionRound = serviceInfoMap.get(DoctorDetailConstant.CUSTOM_SESSION_ROUND);
                    serviceConfig.setCustomSessionRound(customSessionRound == null ? null : (Integer) customSessionRound);
                    Object volunteerActiveDesc = serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEDESC);
                    serviceConfig.setVolunteerActiveDesc(volunteerActiveDesc == null ? null : volunteerActiveDesc.toString());
                    serviceConfig.setSkuLinkUrl(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL).toString());
                    serviceConfig.setSkuReplaceUrl(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL_REPLACE)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL_REPLACE).toString());
                    Object countServiceTime = serviceInfoMap.get(DoctorDetailConstant.COUNT_SERVICE_TIME);
                    logger.info("DoctorDetailSetDoctorServiceTime->countServiceTime={}", countServiceTime);
                    serviceConfig.setCountServiceTime(countServiceTime == null ? null : (Boolean) countServiceTime);
                    Object getMainDataServiceTime = serviceInfoMap.get(DoctorDetailConstant.GET_MAIN_DATA_SERVICE_TIME);
                    logger.info("DoctorDetailSetDoctorServiceTime->getMainDataServiceTime={}", getMainDataServiceTime);
                    serviceConfig.setGetMainDataServiceTime(getMainDataServiceTime == null ? false : (Boolean) getMainDataServiceTime);
                    Object useVolunteerActiveDiagTime = serviceInfoMap.get("useVolunteerActiveDiagTime");
                    serviceConfig.setUseVolunteerActiveDiagTime(null == useVolunteerActiveDiagTime ? false : (Boolean) useVolunteerActiveDiagTime);
                    doctorServiceInfoMap.put(key, serviceConfig);
                }
            }
        }
        logger.info("DoctorDetailSetDoctorServiceTime->getServiceConfigList->doctorServiceInfoMap={}", JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 获取服务确定唯一的key
     *
     * @param services 医生服务信息
     * @param needScene 是否需要场景拼接
     * @return 服务key
     */
    private String getServiceKey(Services services, boolean needScene) {
        Integer serviceTypeId = services.getServiceTypeId();
        Integer businessTypeId = services.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("DoctorDetailSetDoctorServiceTime->getServiceKey->serviceTypeId or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (StringUtils.isNotEmpty(services.getSceneCode())) {
                return serviceKey + SPLIT_STR + services.getSceneCode();
            }
        }
        return serviceKey;
    }

    private void setServiceDesc(DoctorDetailConfigDTO response, Map<String, DoctorServiceInfoConfig> duccDoctorService) {
        if (response == null) {
            return;
        }
        List<Services> services = response.getServiceList()
        if (CollectionUtil.isEmpty(services)) {
            return;
        }
        for (Services item : services) {
            // 以下不在此处理卖点详情,修改FrontFassDoctorDetailServiceExtendScript脚本实现
            if ((item.getServiceTypeId() == 2 || item.getServiceTypeId() == 3) && item.getBusinessTypeId() == 0) {
                continue;
            }
            if (item.getServiceTypeId() == 1 && item.getBusinessTypeId() == 0 && "basic,sessionRound,examineMinutely,applyPrescribe,prePsyCounsel,".contains(item.getSceneCode())) {
                continue;
            }
            if (item.getServiceTypeId() == 1 && (item.getBusinessTypeId() ==8 || item.getBusinessTypeId() ==30 || item.getBusinessTypeId() ==13)) {
                continue;
            }
            if (item.getServiceTypeId() == 4 && (item.getBusinessTypeId() ==19 || item.getBusinessTypeId() ==23)) {
                continue;
            }
            if (Objects.isNull(item.getServiceTypeId()) && Objects.isNull(item.getBusinessTypeId())) {
                continue;
            }
            logger.error("DoctorDetailSetDoctorServiceTime.setServiceDesc,看看还是有哪些场景没有切到FrontFassDoctorDetailServiceExtendScript，加油。item={}",JsonUtil.toJSONString(item));
            //获取单个服务对应的配置信息
            DoctorServiceInfoConfig doctorServiceInfoConfig = getDoctorServiceInfoConfig(item, duccDoctorService);
            if (Objects.nonNull(doctorServiceInfoConfig)) {
                String extDesc = doctorServiceInfoConfig.getExtDesc();
                if (StringUtil.isNotEmpty(extDesc)) {
                    String replace = FrontParseParamterUtil.findParamAndReplace(extDesc, JsonUtil.toJSONString(item));
                    item.setExtDesc(replace);
                }

                Map<String, Object> map = doctorServiceInfoConfig.getExt();
                if (MapUtils.isNotEmpty(map)) {
                    String noDoctorDesc = map.get("serviceDesc")
                    if (StringUtil.isNotEmpty(noDoctorDesc)) {
                        String desc2 = JsonUtil.parseObject(noDoctorDesc).get(response.getProfessionType());
                        if (StringUtil.isNotEmpty(desc2)) {
                            String replace2 = FrontParseParamterUtil.findParamAndReplace(desc2, JsonUtil.toJSONString(item));
                            item.setDesc(replace2);
                        }
                    }
                    String noDoctorExtDesc = map.get("serviceExtDesc")
                    if (StringUtil.isNotEmpty(noDoctorExtDesc)) {
                        String extDesc2 = JsonUtil.parseObject(noDoctorExtDesc).get(response.getProfessionType());
                        if (StringUtil.isNotEmpty(extDesc2)) {
                            String replace2 = FrontParseParamterUtil.findParamAndReplace(extDesc2, JsonUtil.toJSONString(item));
                            item.setExtDesc(replace2);
                        }
                    }
                }
            }
        }
    }
}
