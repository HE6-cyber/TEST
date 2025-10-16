package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.RecommendDoctorInfo;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.FloatingWindowTypeEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.FilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.TextDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.HomeMiniPageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingWindowOptionDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorRecommendInfoService;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.follow.DoctorFollowService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.*;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.UserFollowRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PatientDoctorSimpleDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PdSimpleDelParam;
import com.jd.newnethp.diag.patient.center.export.core.service.mydiag.PatientDoctorRelationExport;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.seckill.rpc.model.UserFollowParam;
import com.jd.seckill.rpc.model.UserFollowResult;
import com.jd.service.api.LngLatService;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 首页service
 * @author madekai
 * @date 2020-03-27 17:36
 */
@Service
public class PageIndexServiceImpl implements PageIndexService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 首页医生楼层医生数量
     */
    private static final Integer INDEX_DOCTOR_NUM = 5;
    private static final String FLOOR_NAME_VERSION_NEW = "-versionNew";
    @Value("${clientid}")
    private String clientid;
    @Value("${configUrl}")
    private String configUrl;

    @Resource
    private PatientDoctorRelationExport patientDoctorRelationExport;
    @Autowired
    private DoctorFollowService doctorFollowService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private LbsServiceRpc lbsServiceRpc;
    @Autowired
    private UserFollowRpc userFollowRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private Map<String, FloorElementService> floorElementServiceMap;
    @Autowired
    private Map<String, FloorService> floorServiceMap;
    @Autowired
    private List<FloorDataService> floorDataServiceList;

    @Autowired
    private DoctorRecommendInfoService doctorRecommendInfoService;

    @Autowired
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Autowired
    private List<FloorDataWrapperUnit> wrapperDoctorTagUnits;

    @Autowired
    private VegaService vegaService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ExecutorService vegaScriptThreadPoolTaskExecutor;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Resource
    private PennantService pennantService;

    @Override
    public Result<List<PatientDoctorSimpleDTO>> getPatientDoctorSimpleEfficacious(String userPin, String tenantType) {
        logger.info("PageIndexServiceImpl-->getPatientDoctorSimpleEfficacious userPin:{},tenantType:{},num:{}", userPin, tenantType, INDEX_DOCTOR_NUM);
        Result<List<PatientDoctorSimpleDTO>> result = patientDoctorRelationExport.getPatientDoctorSimpleEfficacious(RxClientUtil.getRxClientDTO(null), userPin, tenantType, INDEX_DOCTOR_NUM);
        logger.info("PageIndexServiceImpl-->getPatientDoctorSimpleEfficacious result:{}", JsonUtil.toJSONString(result));
        if (result != null && result.getData() != null) {
            for (PatientDoctorSimpleDTO patientDoctorSimpleDTO : result.getData()) {
                patientDoctorSimpleDTO.setDoctorPin(null);
                hospitalBaseInfoService.replaceHospital(Arrays.asList(patientDoctorSimpleDTO),Arrays.asList("hospital"),String.valueOf(patientDoctorSimpleDTO.getHospitalId()),PatientDoctorSimpleDTO.class);

            }
        }
        return result;
    }

    @Override
    public Result<Boolean> deletePDoctorSimple(PdSimpleDelParam pdSimpleDelParam) {
        logger.info("PageIndexServiceImpl-->deletePDoctorSimple param:{}", JsonUtil.toJSONString(pdSimpleDelParam));
        Result<Boolean> result = patientDoctorRelationExport.deletePDoctorSimple(RxClientUtil.getRxClientDTO(null), pdSimpleDelParam);
        logger.info("PageIndexServiceImpl-->deletePDoctorSimple result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    public List<FloatingDTO> getFloatingWindow(FloatingParam floatingParam) {
        logger.info("PageIndexServiceImpl-->getfloatingWindow param={}", JsonUtil.toJSONString(floatingParam));

        List<FloatingDTO> floatings = new CopyOnWriteArrayList<>();
        String floatingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FLOATING_WINDOW);
        logger.info("PageIndexServiceImpl-->getfloatingWindow floatingConfig={},floatingConfig={}", JsonUtil.toJSONString(floatingParam),JsonUtil.toJSONString(floatingConfig));

        Map<String, Object> configMap = JsonUtil.parseObject(floatingConfig, Map.class);
        Map<String, Object> floatingPageConfig = (Map<String, Object>) configMap.get(floatingParam.getPage());
        if (MapUtils.isEmpty(floatingPageConfig)) {
            return floatings;
        }
        //医院及关联医生的信息加载
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",floatingParam);
        faasParam.put("floatings",floatings);

        List<String> scriptList = new ArrayList<>();
        floatingPageConfig.forEach((k,v)->{
            //"skinHospital":{
            //    "channel":[],
            //    "faas":true,
            // }
            Map<String, Object> config = JsonUtil.parseObject(v.toString(), Map.class);
            if (config.containsKey("faas")){
                scriptList.add(k);
            }
        });
        //浮窗脚本列表newnethp-diag-front-center-service/src/test/java/com/jd/newnethp/diag/front/center/script/floatingWindow
        fassExecuteService.executeFaasScriptList(faasParam,scriptList);

        floatingPageConfig.forEach((k, v) -> {
            Map<String, Object> config = JsonUtil.parseObject(v.toString(), Map.class);
            Boolean checkChannel = checkChannel(config, floatingParam);
            if (checkChannel) {
                FloatingDTO floating;
                if (DuccConstant.DOCTOR_FOLLOWERS.equals(k)) {
                    floating = getDoctorFollowers(floatingParam, config);
                } else if (DuccConstant.DOCTOR_DETAIL_OPTION.equals(k)) {
                    floating = getDoctorDetailOption(config);
                } else if (FloatingWindowTypeEnum.DOCTOR_PENNANT_ENTRY.getTypeKey().equals(k)) {
                    floating = getDoctorPennantEntry(config, floatingParam);
                }else {
                    floating = getCommonFloating(config);
                }
                if(floating != null) {
                    floatings.add(floating);
                }
            }
        });

        executePostProcessorsScript(floatings,floatingParam);

        return floatings;
    }
    private void executePostProcessorsScript (List<FloatingDTO> floatings,FloatingParam floatingParam) {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("floatingParam", floatingParam);
            param.put("floatings", floatings);
            vegaService.executeScript("DoctorMainPageFloatingWindowPostProcessorsScript", param);
        }catch (Exception e){
            logger.error("PageIndexServiceImpl->executePostProcessorsScript error 执行异常", e);
        }
    }

    private FloatingDTO getDoctorPennantEntry(Map<String, Object> config, FloatingParam floatingParam) {
        FloatingDTO build = new FloatingDTO.Builder()
                .imageUrl(Objects.isNull(config.get("imageUrl")) ? null : config.get("imageUrl").toString())
                .targetUrl(Objects.isNull(config.get("targetUrl")) ? null : config.get("targetUrl").toString())
                .windowType(Objects.isNull(config.get("windowType")) ? null : config.get("windowType").toString())
                .floatingName(Objects.isNull(config.get("floatingName")) ? null : config.get("floatingName").toString())
                .build();
        build.setCheckPennantEntry(Boolean.FALSE);
        FloatingDTO floatingDTO = pennantService.doctorPennantService(floatingParam);
        if(floatingDTO.getCheckPennantEntry() == null || Boolean.FALSE.equals(floatingDTO.getCheckPennantEntry())) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(floatingDTO));
        JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(build));
        jsonObject1.putAll(jsonObject);
        build = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject1), FloatingDTO.class);
        return build;
    }

    /**
     * 通用浮窗信息构建
     * @param config 配置
     * @return 浮窗信息
     */
    private FloatingDTO getCommonFloating(Map<String, Object> config) {
        return new FloatingDTO.Builder()
                .imageUrl(Objects.isNull(config.get("imageUrl")) ? null : config.get("imageUrl").toString())
                .targetUrl(Objects.isNull(config.get("targetUrl")) ? null : config.get("targetUrl").toString())
                .windowType(Objects.isNull(config.get("windowType")) ? null : config.get("windowType").toString())
                .floatingName(Objects.isNull(config.get("floatingName")) ? null : config.get("floatingName").toString())
                .build();
    }

    /**
     * 构建医生主页-操作浮窗信息
     * @param config 配置
     * @return 浮窗信息
     */
    private FloatingDTO getDoctorDetailOption(Map<String, Object> config) {
        List<Map<String, String>> options = (List<Map<String, String>>) config.get("floatingWindowOption");

        List<FloatingWindowOptionDTO> floatingWindowOptions = Lists.newArrayListWithCapacity(options.size());
        options.forEach(op -> {
            FloatingWindowOptionDTO floatingWindowOption = new FloatingWindowOptionDTO();
            floatingWindowOption.setOptionName(op.get("optionName"));
            floatingWindowOption.setOptionImgUrl(op.get("optionImgUrl"));
            floatingWindowOption.setOptionTargetUrl(op.get("optionTargetUrl"));
            floatingWindowOption.setOptionKey(op.get("optionKey"));
            floatingWindowOptions.add(floatingWindowOption);
        });

        return new FloatingDTO.Builder().floatingWindowOptions(floatingWindowOptions)
                .windowType(Objects.isNull(config.get("windowType")) ? null : config.get("windowType").toString())
                .floatingName(Objects.isNull(config.get("floatingName")) ? null : config.get("floatingName").toString())
                .imageUrl(Objects.isNull(config.get("imageUrl")) ? null : config.get("imageUrl").toString())
                .build();
    }

    /**
     * 构建医生列表-医生关注数浮窗信息
     * @param floatingParam 参数
     * @param config        配置
     * @return 浮窗信息
     */
    private FloatingDTO getDoctorFollowers(FloatingParam floatingParam, Map<String, Object> config) {
        int followers;
        /*String cacheNumber = jimRedisService.get(floatingParam.getUserPin());

        if(StringUtils.isNotBlank(cacheNumber)){
            followers = Integer.parseInt(cacheNumber);
        } else {*/
        DoctorFollowQueryDTO doctorFollowQueryDTO = new DoctorFollowQueryDTO();
        doctorFollowQueryDTO.setUserPin(floatingParam.getUserPin());
        followers = doctorFollowService.countDoctorFollow(doctorFollowQueryDTO);
        //jimRedisService.setEx(floatingParam.getUserPin(), String.valueOf(number),10, TimeUnit.SECONDS);
        //followers = number;
        //}

        return new FloatingDTO.Builder()
                .imageUrl(Objects.isNull(config.get("imageUrl")) ? null : config.get("imageUrl").toString())
                .targetUrl(Objects.isNull(config.get("targetUrl")) ? null : config.get("targetUrl").toString())
                .windowType(Objects.isNull(config.get("windowType")) ? null : config.get("windowType").toString())
                .floatingName(Objects.isNull(config.get("floatingName")) ? null : config.get("floatingName").toString())
                .followNumber(followers).build();
    }

    /**
     * 检验渠道
     * @param config 渠道配置
     * @return 校验结果
     */
    private Boolean checkChannel(Map<String, Object> config, FloatingParam floatingParam) {
        if (MapUtils.isEmpty(config)) {
            return false;
        }
        List<Integer> channels = (List<Integer>) config.get("channel");
        if (CollectionUtils.isEmpty(channels) || !channels.contains(floatingParam.getChannel())) {
            return false;
        }
        return true;
    }

    @Override
    public DoctorFilterBarDTO getDoctorFilterBar(Integer channel, Integer selectedProvince, String gis) {
        logger.info("PageIndexServiceImpl getDoctorFilterBar clientid{}, configUrl{}", clientid, configUrl);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        // 筛选
        String bar = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIST_FILTER_BAR);
        if (StringUtils.isEmpty(bar)) {
            return doctorFilterBarDTO;
        }
        JSONObject barJson = JsonUtil.parseObject(bar);
        if (!ObjectUtils.isEmpty(barJson)) {
            // 获取预选省份城市列表
            List<AreaDTO> selectedProvinceCites = getSelectedProvinceCites(selectedProvince);
            // 定位城市
            AreaDTO gpsCity = new AreaDTO();
            if (!StringUtils.isEmpty(gis)) {
                gpsCity = getLocationCity(gis);
            }
            // 所有省份
            List<AreaDTO> provinces = areaService.getAllProvinces();
            provinces.add(new AreaDTO.Builder().id(0).name("热门城市").build());
            List<AreaDTO> areaDTOS = provinces.stream().sorted(Comparator.comparing(AreaDTO::getId)).collect(Collectors.toList());
            // 热门城市
            List<AreaDTO> hotCityList = getHotCity();
            // 所有部门
            List<AllDepartmentDTO> allDepartment = getAllDepartment();
            List<TextDTO> doctorSortBar = JsonUtil.parseArray(barJson.getString("doctorSortBar"), TextDTO.class);
            FilterBarDTO doctorFilterBar = JsonUtil.parseObject(barJson.getString("doctorFilterBar"), FilterBarDTO.class);
            if (channel != null && channel == 7 && !ObjectUtils.isEmpty(doctorFilterBar) && !ObjectUtils.isEmpty(doctorFilterBar.getServiceTypes())) {
                doctorFilterBar.getServiceTypes().remove(1);
            }
            List<TextDTO> hospitalSortBar = JsonUtil.parseArray(barJson.getString("hospitalSortBar"), TextDTO.class);
            FilterBarDTO hospitalFilterBar = JsonUtil.parseObject(barJson.getString("hospitalFilterBar"), FilterBarDTO.class);
            doctorFilterBarDTO = new DoctorFilterBarDTO.Builder()
                    .gpsCity(gpsCity)
                    .hotCity(hotCityList)
                    .province(areaDTOS)
                    .department(allDepartment)
                    .doctorFilterBar(doctorFilterBar)
                    .doctorSortBar(doctorSortBar)
                    .hospitalFilterBar(hospitalFilterBar)
                    .hospitalSortBar(hospitalSortBar)
                    .selectedProvinceCites(selectedProvinceCites)
                    .build();
        }
        logger.info("PageIndexServiceImpl getDoctorFilterBar doctorFilterBarDTO{}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }

    @Override
    public DoctorFilterBarDTO getDoctorFilterBarByFaasScript(Integer channel, Integer selectedProvince, String gis) {
        logger.info("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->channel={}, selectedProvince={}, gis={}", channel, selectedProvince, gis);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        // 获取ducc配置要执行的筛选信息组件集合
        List<String> scriptNameList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_FILTER_BAR_FAAS_SCRIPT_LIST, String.class);
        if (CollectionUtils.isEmpty(scriptNameList)) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->faas script config is null!!!");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GET_DOCTOR_FILTER_BAR_BY_FAAS_SCRIPT_ERROR, String.format("获取医生列表筛选栏信息异常，没有配置脚本信息。traceId=%s", MDC.get(SystemConstant.RX_LOGID)));
            return doctorFilterBarDTO;
        }

        Map<String, Object> scriptParam = new HashMap<>();
        scriptParam.put("channel", channel);
        scriptParam.put("selectedProvince", selectedProvince);
        scriptParam.put("gis", gis);
        scriptParam.put("doctorFilterBarDTO", doctorFilterBarDTO);

        List<CompletableFuture<Void>> list = new ArrayList<>();
        scriptNameList.forEach(scriptName -> {
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                vegaService.executeScript(scriptName, scriptParam);
                return null;
            }, PfinderContext.executorServiceWrapper(vegaScriptThreadPoolTaskExecutor));
            list.add(completableFuture);
        });
        CompletableFuture<Void> completableFuture = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_FILTER_BAR_FAAS_SCRIPT_EXECUTE_TIMEOUT, 1000);
        try {
            completableFuture.get(timeout, TimeUnit.MILLISECONDS);
        } catch (BusinessException e) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript businessError 执行异常", e);
        } catch (Throwable e) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript error 执行异常", e);
        }

        logger.info("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->doctorFilterBarDTO={}", doctorFilterBarDTO);
        return doctorFilterBarDTO;
    }

    @Override
    public DoctorFilterBarDTO getDoctorFilterBarByFaasScript(Integer channel, Integer selectedProvince, String gis, String tenantId, String businessSource) {
        logger.info("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->channel={}, selectedProvince={}, gis={}", channel, selectedProvince, gis);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        // 获取ducc配置要执行的筛选信息组件集合
        List<String> scriptNameList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_FILTER_BAR_FAAS_SCRIPT_LIST, String.class);
        if (CollectionUtils.isEmpty(scriptNameList)) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->faas script config is null!!!");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GET_DOCTOR_FILTER_BAR_BY_FAAS_SCRIPT_ERROR, String.format("获取医生列表筛选栏信息异常，没有配置脚本信息。traceId=%s", MDC.get(SystemConstant.RX_LOGID)));
            return doctorFilterBarDTO;
        }

        Map<String, Object> scriptParam = new HashMap<>();
        scriptParam.put("channel", channel);
        scriptParam.put("selectedProvince", selectedProvince);
        scriptParam.put("gis", gis);
        scriptParam.put("doctorFilterBarDTO", doctorFilterBarDTO);
        scriptParam.put("tenantId", tenantId);
        scriptParam.put("businessSource", businessSource);

        List<CompletableFuture<Void>> list = new ArrayList<>();
        scriptNameList.forEach(scriptName -> {
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                vegaService.executeScript(scriptName, scriptParam);
                return null;
            }, PfinderContext.executorServiceWrapper(vegaScriptThreadPoolTaskExecutor));
            list.add(completableFuture);
        });
        CompletableFuture<Void> completableFuture = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_FILTER_BAR_FAAS_SCRIPT_EXECUTE_TIMEOUT, 1500);
        try {
            completableFuture.get(timeout, TimeUnit.MILLISECONDS);
        } catch (BusinessException e) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript businessError 执行异常", e);
        } catch (Throwable e) {
            logger.error("PageIndexServiceImpl->getDoctorFilterBarByFaasScript error 执行异常", e);
        }
        if (CollectionUtil.isEmpty(doctorFilterBarDTO.getDepartmentAndDiseaseList())) {
            String msg = new StringBuilder("垂搜拆选项中没有科室和疾病,logId:").append(MDC.get(SystemConstant.RX_LOGID)).toString();
            Profiler.businessAlarm("UmpCustom_doctorFilterBar.DepartmentAndDiseaseList.null", msg);
        }

        logger.info("PageIndexServiceImpl->getDoctorFilterBarByFaasScript->doctorFilterBarDTO={}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }

    /**
     * 热门城市
     * @return
     */
    private List<AreaDTO> getHotCity() {
        // 热门城市
        List<AreaDTO> hotCityList = Objects.nonNull(areaService.getHotCityList()) ? areaService.getHotCityList() : new ArrayList<>();
        // 添加全国标签
        hotCityList.add(new AreaDTO.Builder().id(0).name("全国").build());
        return hotCityList.stream().sorted(Comparator.comparing(AreaDTO::getId))
                .collect(Collectors.toList());
    }

    /**
     * 所有部门
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartment() {
        // 所有部门
        List<AllDepartmentDTO> allDepartment = departmentService.getAllDepartment();
        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());
                List<AllDepartmentDTO> departmentDTOS = allDepartmentDTO.getSubDepartList().stream().sorted(Comparator.comparing(AllDepartmentDTO::getId))
                        .collect(Collectors.toList());
                allDepartmentDTO.setSubDepartList(departmentDTOS);
            }
            a.add(new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        return allDepartment != null ? allDepartment.stream().sorted(Comparator.comparing(AllDepartmentDTO::getId))
                .collect(Collectors.toList()) : new ArrayList<>();
    }

    /**
     * 定位城市
     * @param gis
     * @return
     */
    private AreaDTO getLocationCity(String gis) {
        if (StringUtils.isEmpty(gis)) {
            return null;
        }
        //获取定位城市
        AreaDTO gpsCity = new AreaDTO();
        try {
            //gps服务切换，下次上线一尺else内容
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GPS_SERVICE_SWITCH, false)) {
                JSONObject jsonObject = JsonUtil.parseObject(gis);
                P2pServiceRequest request = new P2pServiceRequest();
                Double lng = jsonObject.getDouble("lng");
                Double lat = jsonObject.getDouble("lat");
                if (lng != null && lat != null) {
                    request.setLongitude(lng);
                    request.setLatitude(lat);
                    request.setLbsType(LbsTypeEnum.JD_TYPE);
                    Division divisionByP2p = lbsServiceRpc.getDivisionByP2p(request);
                    if (divisionByP2p != null) {
                        gpsCity.setId(Integer.valueOf(divisionByP2p.getCityId()));
                        gpsCity.setName(divisionByP2p.getCity());
                    }
                }
            } else {
                boolean config = LngLatService.initConfig(clientid, configUrl);
                logger.info("PitManageServiceImpl getDoctorFilterBar gps{}", config);

                if (config) {
                    String gps = LngLatService.getResult(gis);
                    logger.info("PitManageServiceImpl getDoctorFilterBar gps{}", gps);
                    if (StringUtils.isNotBlank(gps)) {
                        gpsCity.setId(JSONObject.parseObject(gps).getInteger("cityid"));
                        gpsCity.setName(JSONObject.parseObject(gps).getString("city"));
                    }
                }
            }
        } catch (Exception e) {
            logger.error("PitManageServiceImpl getDoctorFilterBar getGpsCityError", e);
        }
        return gpsCity;
    }

    /**
     * 获取预选省份城市列表
     * @param selectedProvince
     * @return
     */
    private List<AreaDTO> getSelectedProvinceCites(Integer selectedProvince) {
        if (selectedProvince == null) {
            logger.info("PageIndexServiceImpl#getSelectedProvinceCites -> selectedProvince is mull");
            return null;
        }
        List<AreaDTO> result = new ArrayList<>();
        switch (selectedProvince) {
            case 1:
                AreaDTO beijing = new AreaDTO();
                beijing.setId(-1);
                beijing.setName("全部");
                result.add(beijing);
                return result;
            case 2:
                AreaDTO shanghai = new AreaDTO();
                shanghai.setId(-2);
                shanghai.setName("全部");
                result.add(shanghai);
                return result;
            case 3:
                AreaDTO tianjin = new AreaDTO();
                tianjin.setId(-3);
                tianjin.setName("全部");
                result.add(tianjin);
                return result;
            case 4:
                AreaDTO chongqing = new AreaDTO();
                chongqing.setId(-4);
                chongqing.setName("全部");
                result.add(chongqing);
                return result;
            default:
                List<AreaDTO> cityListByProvince = areaService.getCityListByProvince(selectedProvince);
                AreaDTO other = new AreaDTO();
                other.setId(-selectedProvince);
                other.setName("全部");
                cityListByProvince.add(other);
                result.addAll(cityListByProvince);
                return result;
        }
    }

    /**
     * 获取页面楼层信息
     * <p>
     * 1、用户请求
     * 2、适配楼层-构建元素、脱敏处理等
     * 3、楼层策略-获取元素信息
     * @param map
     * @return
     */
    @Override
    public Object getPageFloorElement(Map map) {
        logger.info("PageIndexServiceImpl-->getPageFloorElement param:{}", JsonUtil.toJSONString(map));
        Object floorName = map.get("floorName");
        if (map.get("channel") == null) {
            map.put("channel", "h5");
        }
        if (map.get("page") == null) {
            map.put("page", "home");
        }
        if (floorName == null) {
            floorName = "floorElement";
        }
        String floorNameStr = floorName.toString().replace(FLOOR_NAME_VERSION_NEW, "");
        UmpUtil.getInstance().startAndEnd(UmpKeyConstant.GET_PAGE_FLOOR_ELEMENT_PREFIX+floorNameStr);
        FloorElementService floorElementService = floorElementServiceMap.get(floorNameStr);
        Object element = null;
        if (Objects.nonNull(floorElementService)){
             element = floorElementService.getElement(map);
        }else {
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("paramMap",map);
            element = vegaService.executeScript(floorName+"Script", scriptParam);
        }
        logger.info("PageIndexServiceImpl-->getPageFloorElement result:{}", JsonUtil.toJSONString(element));
        return element;
    }

    /**
     * 获取页面楼层信息
     * @param map 入参信息
     * @return
     */
    @Override
    public Object getPageFloor(Map map) {
        logger.info("PageIndexServiceImpl-->getPageFloor param:{}", JsonUtil.toJSONString(map));

        if (map.get("channel") == null) {
            map.put("channel", "h5");
        }
        if (map.get("page") == null) {
            map.put("page", "home");
        }
        //默认楼层数据源
        String floorSource = "baseData";

        //获取楼层数据源配置，key:channel-page,value:floorSource
        String floorWordConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FLOOR_DATA_SOURCE_CONFIG, "");
        Map<String, String> floorWordMap = JsonUtil.parseObject(floorWordConfig, Map.class);
        String dataSourceKey = String.format("%s-%s", map.get("channel").toString(), map.get("page").toString());
        logger.info("PageIndexServiceImpl-->getPageFloor dataSourceKey:{}", dataSourceKey);
        if (floorWordMap.containsKey(dataSourceKey)) {
            floorSource = floorWordMap.get(dataSourceKey);
        }
        Object floor = floorServiceMap.get(floorSource.toString()).getFloor(map);
        logger.info("PageIndexServiceImpl-->getPageFloor result:{}", JsonUtil.toJSONString(floor));
        return floor;
    }

    @Override
    public UserFollowResult userFollow(UserFollowParam userFollowParam) {
        return userFollowRpc.userFollow(userFollowParam);
    }

    /***
     * 基于科室的坑位数据
     * @param map
     * @return
     */
    @Override
    public Object getDynamicData(Map map) {
        if (CollectionUtils.isEmpty(floorDataServiceList)) {
            return null;
        }
        for (FloorDataService floorDataService : floorDataServiceList) {
            if (floorDataService.isAccept(map)) {
                return floorDataService.getFloorData(map);
            }
        }
        return null;
    }

    @Override
    public List<HomeMiniPageDoctorDetailDTO> homePageInfoDoctorDetail(String userPin, Long departId, Integer doctorNum, ParamContext paramContext) {
        logger.info("PatientIndexGwServiceImpl-->homePageInfoDoctorDetail,userPin={},departId={}", userPin, departId);
        if (departId == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        DepartmentDoctorRecommend departmentDoctorRecommend = doctorRecommendInfoService.getDepartmentDoctorRecommendByPin(userPin, departId, doctorNum);

        if (null == departmentDoctorRecommend || CollectionUtil.isEmpty(departmentDoctorRecommend.getDoctorList())) {
            return null;
        }

        List<Long> doctorIdList = new ArrayList<>();

        for (RecommendDoctorInfo recommendDoctorInfo : departmentDoctorRecommend.getDoctorList()) {
            doctorIdList.add(recommendDoctorInfo.getDoctorId());
        }

        HashMap<Long, Double> positiveByDoctorIds = doctorEvaluationRemoteService.getPositiveByDoctorIds(doctorIdList);

        List<HomeMiniPageDoctorDetailDTO> homePageDoctorDetailDTOList = new ArrayList<>();

        for (RecommendDoctorInfo recommendDoctorInfo : departmentDoctorRecommend.getDoctorList()) {
            HomeMiniPageDoctorDetailDTO homePageDoctorDetailDTO = new HomeMiniPageDoctorDetailDTO();
            homePageDoctorDetailDTO.setDoctorId(recommendDoctorInfo.getDoctorId());
            homePageDoctorDetailDTO.setDoctorName(recommendDoctorInfo.getDoctorName());
            homePageDoctorDetailDTO.setDoctorTitleName(recommendDoctorInfo.getDoctorTitleName());
            //因为前端页面只展示三甲的，不展示其他等级的医院，由于主数据那边名称为：三级甲等，所以在这里写死文案
            if (recommendDoctorInfo.getHospitalGradeId() != null && recommendDoctorInfo.getHospitalGradeId() == 3) {
                homePageDoctorDetailDTO.setHospitalGradeName("三甲医生");
            }
            homePageDoctorDetailDTO.setDepartName(recommendDoctorInfo.getDepartmentName());
            homePageDoctorDetailDTO.setDoctorHeadPic(recommendDoctorInfo.getDoctorHeadPic());
            homePageDoctorDetailDTO.setDoctorGoodAt(recommendDoctorInfo.getDoctorGoodAt());
            homePageDoctorDetailDTO.setFamous(recommendDoctorInfo.getFamous());
            homePageDoctorDetailDTO.setHospitalName(recommendDoctorInfo.getHospitalName());
            if (null != positiveByDoctorIds && !positiveByDoctorIds.isEmpty()) {
                homePageDoctorDetailDTO.setPositiveRatio(positiveByDoctorIds.get(recommendDoctorInfo.getDoctorId()));
            }
            homePageDoctorDetailDTO.setFastRx(recommendDoctorInfo.getFastRx());
            homePageDoctorDetailDTO.setFullRecommend(recommendDoctorInfo.getFullRecommend());
            homePageDoctorDetailDTOList.add(homePageDoctorDetailDTO);
        }
        //填充在线合本地标签
        try {
            paramContext.putObject(DoctorCompConstants.MINI_HOME_RETURN_DATA_KEY, homePageDoctorDetailDTOList);
            for (FloorDataWrapperUnit unit : wrapperDoctorTagUnits) {
                unit.wrapperData(paramContext);
            }
        } catch (Exception e) {
            logger.error("PageIndexServiceImpl.homePageInfoDoctorDetail,填充组件异常", e);
        }
        return homePageDoctorDetailDTOList;
    }

}