package com.jd.newnethp.diag.front.center.service.pagesupport.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageDisplayParamDTO;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageSupportParamDTO;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.*;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils.DuccShuntParam;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils.DuccShuntUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.PatientImPageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.studio.sdk.core.service.NethpStudioManager;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PageSupportServiceImpl implements PageSupportService {
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ExecutorService pageSupportThreadPoolTaskExecutor;


    @Resource
    private ExecutorService pageDisplayThreadPoolTaskExecutor;


    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Autowired
    private PageSupportHandle pageSupportHandle;

    @Autowired
    private ABTestService abTestService;

    @Autowired
    private Map<String,PageDisplayInitData> pageDisplayInitDataMap;

    @Autowired
    private Map<String, PageSupportInitData> pageSupportInitDataMap;

    @Resource
    @Lazy
    private NethpStudioManager nethpStudioManager;

    @Resource
    private VegaService vegaService;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DuccShuntUtil duccShuntUtil;

    @Resource
    private PatientImPageExportRpc patientImPageExportRpc;

    @Resource
    private FassExecuteService fassExcuteService;


    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object pageSupport(PageSupportParamDTO pageSupportParamDTO) {
        this.allConfigProcess(pageSupportParamDTO);
        if(logger.isInfoEnabled()) {
            logger.info("PageSupportServiceImpl-->pageSupport-->pageId={},userPin={},param:{}", pageSupportParamDTO.getPageId(), pageSupportParamDTO.getPin(), JsonUtil.toJSONString(pageSupportParamDTO));
        }

        // 患者im技改切流
        try{
            if(checkImStudio(pageSupportParamDTO)){
                Object result = getImStudioPageSupport(pageSupportParamDTO);
                if (result != null){
                    return result;
                }
            }
        } catch (Throwable t){
            logger.error("PageSupportServiceImpl -> pageSupport error.", t);
        }
        // 核心配置【依赖的初始化beaninitBeansDependency/组件ID集合componentIds/结果集合模版resultFormat/结果处理脚本类型resultScriptType/结果对象类型resultType】
        JSONObject pageIdConfig;
        // 组件详情配置【每个组件的初始化对象集合initBeans/id/规则校验ruleEl/返回数据结构】
        JSONObject componentConfig;
        List<String> imPageConfig = duccUtil.getListConfig(DuccResource.IM_PAGE, DuccConstant.PAGE_SUPPORT_IM_SPACE_PAGE_ID, String.class);
        if(imPageConfig.contains(pageSupportParamDTO.getPageId())){
            pageIdConfig = duccUtil.getObjectConfig(DuccResource.IM_PAGE, DuccConstant.PAGE_SUPPORT_CORE_CONFIG + "_"+pageSupportParamDTO.getPageId(), JSONObject.class, null);
            componentConfig = duccUtil.getObjectConfig(DuccResource.IM_PAGE,DuccConstant.PAGE_SUPPORT_COMPONENT_CONFIG+"_"+pageSupportParamDTO.getPageId(), JSONObject.class, null);
            //IM页配置文件过大，超出了ducc限制，所以拆分成对个配置
            this.extendComponentConfig(componentConfig, pageSupportParamDTO.getPageId());
        } else {
            pageIdConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SUPPORT_CORE_CONFIG + "_"+pageSupportParamDTO.getPageId(), JSONObject.class, null);
            componentConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM,DuccConstant.PAGE_SUPPORT_COMPONENT_CONFIG+"_"+pageSupportParamDTO.getPageId(), JSONObject.class, null);
        }
        if(MapUtils.isEmpty(pageIdConfig) || MapUtils.isEmpty(componentConfig)){
            return null;
        }
        // 组装上下文信息
        PageSupportContext pageSupportContext = this.getPageSupportContext(pageSupportParamDTO, pageIdConfig, componentConfig);
        pageSupportContext.setGrayscaleSwitch(true);
        // 构建组件ID和组件详情对象【循环核心配置中的组件ID集合，依次拿组件ID从组件详情配置中获取组件配置详情信息构建该对象】
        Map<String,JSONObject> componentMap = Maps.newHashMap();
        // 构建初始化组件集合【抽取所有组件详情配置中的初始化bean-initBeans】
        Set<String> initBeans = Sets.newHashSet();
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        if(CollectionUtil.isEmpty(componentIdList)){
            return null;
        }
        JSONObject finalComponentConfig = componentConfig;
        componentIdList.forEach(componentId -> {
            JSONObject component = finalComponentConfig.getJSONObject(componentId.toString());
            if(Objects.nonNull(component)){
                componentMap.put(componentId.toString(),component);
                if(CollectionUtil.isNotEmpty(component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS))){
                    initBeans.addAll(component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS).stream().map(item -> JsonUtil.parseObject(item.toString()).getString(PageSupportConstant.COMPONENT_INIT_BEAN)).collect(Collectors.toList()));
                }
            }
        });
        // 获取运行时bean
        List<List<String>> executeInitBeans = this.getExecuteInitBeans(initBeans,pageIdConfig);
        // 运行bean
        this.executeInitBeans(executeInitBeans,pageSupportContext, componentMap);
        this.executeScriptContext(componentMap, pageSupportContext);
        if(logger.isInfoEnabled()) {
            logger.info("PageSupportServiceImpl-->pageSupport,contextParamData:{}", JsonUtil.toJSONStringWithDateFormat(pageSupportContext.getContextParam()));
        }
        // 组件处理--获取校验通过的组件对象配置
        Map<String,JSONObject> ruleTrueComponent = this.getRuleTrueComponent(componentMap,pageSupportContext);
        Object result = this.getResult(pageIdConfig, ruleTrueComponent, pageSupportContext);
        Object studioResult = studioResult(result, pageSupportContext);
        if(logger.isInfoEnabled()) {
            logger.info("PageSupportServiceImpl-->pageSupport,studioResult:{}", JsonUtil.toJSONStringWithDateFormat(studioResult));
        }
        this.addPageSupportMonitor(pageSupportParamDTO, studioResult, pageSupportContext);
        return studioResult;
    }

    /**
     * 页面支撑数据上报
     * @param pageSupportParamDTO
     * @param studioResult
     * @param pageSupportContext
     */
    private void addPageSupportMonitor(PageSupportParamDTO pageSupportParamDTO, Object studioResult, PageSupportContext pageSupportContext){
        try {
            Boolean addMonitorSwitch = duccUtil.getBooleanConfig(DuccResource.IM_PAGE, "page_support_add_monitor_switch", true);
            if(!addMonitorSwitch){
                return;
            }
            String diagId = pageSupportParamDTO.getParams().get("diagId") != null ? pageSupportParamDTO.getParams().get("diagId").toString() : null;
            String orderId = pageSupportParamDTO.getParams().get("orderId") != null ? pageSupportParamDTO.getParams().get("orderId").toString() : null;
            JSONObject businessData = new JSONObject();
            if (pageSupportContext != null && pageSupportContext.getContextParam() != null) {
                businessData.put("contextParam", pageSupportContext.getContextParam());
            }
            if (pageSupportParamDTO != null && pageSupportParamDTO.getParams() != null) {
                businessData.put("requestParam", pageSupportParamDTO.getParams());
            }
            if(studioResult != null) {
                businessData.put("result", JsonUtil.parseObject(JsonUtil.toJSONString(studioResult)));
            }
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .businessQuota("patient_front_page_support")
                    .orderId(pageSupportParamDTO.getPageId())
                    .diagId(StringUtil.isNotBlank(diagId)? diagId : orderId)
                    .businessTime(System.currentTimeMillis())
                    .level("1")
                    .classMethods("com.jd.newnethp.diag.front.center.service.pagesupport.impl.PageSupportServiceImpl.pageSupport")
                    .userPin(pageSupportParamDTO.getPin())
                    .businessData(businessData)
                    .traceId(pageSupportContext.getLogId())
                    .build());
        } catch (Throwable t) {
            logger.warn("PageSupportServiceImpl->addPageSupportMonitor,warn", t);
        }
    }


    /**
     * IM页配置文件过大，超出了ducc限制，所以拆分成对个配置
     * @param componentConfig
     * @param pageId
     */
    private void extendComponentConfig(JSONObject componentConfig, String pageId){
        if(componentConfig == null || componentConfig.isEmpty()){
            return;
        }
        JSONObject extendComponentConfig = duccUtil.getObjectConfig(DuccResource.IM_PAGE, DuccConstant.PAGE_SUPPORT_EXTEND_COMPONENT_CONFIG_SUFFIX, JSONObject.class, null);
        if(extendComponentConfig == null || extendComponentConfig.isEmpty()){
            return;
        }
        JSONArray extendComponentConfigSuffixList = extendComponentConfig.getJSONArray(pageId);
        if(extendComponentConfigSuffixList == null || extendComponentConfigSuffixList.isEmpty()){
            return;
        }
        for (Object suffix : extendComponentConfigSuffixList) {
            JSONObject componentConfigSuffix = duccUtil.getObjectConfig(DuccResource.IM_PAGE,DuccConstant.PAGE_SUPPORT_COMPONENT_CONFIG + "_"+ pageId + "_" + suffix.toString(), JSONObject.class, null);
            if(MapUtils.isNotEmpty(componentConfigSuffix)){
                Set<String> keys = componentConfigSuffix.keySet();
                for (String key : keys) {
                    if(componentConfig.containsKey(key)){
                        //IM页拆分两个配置后，对重复key做校验，自定义报警
                        UmpUtil.getInstance().startAndEnd("page_support_component_config_check_key");
                    }
                }
                componentConfig.putAll(componentConfigSuffix);
            }
        }
    }

    /**
     * 判断是否走im的studio方案切量
     */
    private boolean checkImStudio(PageSupportParamDTO pageSupportParamDTO){
        try {
            if (!"im".equals(pageSupportParamDTO.getPageId())) {
                return false;
            }

            Map<String, Object> paramMap = pageSupportParamDTO.getParams();
            Long diagId = paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
            if (diagId == null){
                return false;
            }

            DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, pageSupportParamDTO.getPin());
            if (diagInfoDTO == null) {
                return false;
            }

            JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
            if (jsonObject == null) {
                return false;
            }

            Object studioSolutionId = jsonObject.get("studioSolutionId");
            if (studioSolutionId == null || StringUtil.isBlank((String) studioSolutionId)) {
                return false;
            }

            //切流开关
            String shuntConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.IM_PAGE_SUPPORT_STUDIO_SWITCH,"");
            DuccShuntParam duccShuntParam = JsonUtil.parseObject(shuntConfig, DuccShuntParam.class);
            boolean studioShunt = duccShuntUtil.shuntRule(duccShuntParam, pageSupportParamDTO.getPin(), (String) studioSolutionId);
            return studioShunt;
        }catch (Throwable t){
            logger.error("PageSupportServiceImpl -> checkImStudio error.", t);
            return false;
        }
    }

    /**
     * 获取im的studio方案结果
     */
    private Object getImStudioPageSupport(PageSupportParamDTO pageSupportParamDTO){
        Map<String, Object> paramMap = pageSupportParamDTO.getParams();
        Long diagId = paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
        String userPin = pageSupportParamDTO.getPin();
        return patientImPageExportRpc.pageSupport(diagId,userPin,"patient_h5");
    }

    /**
     * 拼接studio结果集
     */
    private Object studioResult(Object duccResult, PageSupportContext pageSupportContext){
        try {
            if(StringUtil.isBlank(pageSupportContext.getPageId()) || !pageSupportContext.getPageId().equals("im")){
                return duccResult;
            }
            boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.PAGE_SUPPORT_STUTO_SWITCH, pageSupportContext.getUserPin(),false);
            if(!flag){
                return duccResult;
            }
            logger.info("PageSupportServiceImpl->studioResult,duccResult={}", JsonUtil.toJSONString(duccResult));
            String config = nethpStudioManager.getNethpStudioConfigByAbility("JD8888", "500");
            logger.info("PageSupportServiceImpl->studioResult,config={}", config);
            if(StringUtil.isBlank(config)){
                return duccResult;
            }
            List<JSONObject> pageSupportStudioInfos = JsonUtil.parseArray(config, JSONObject.class);
            if(CollectionUtil.isEmpty(pageSupportStudioInfos)){
                return duccResult;
            }
            JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(duccResult));
            DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
            String studioEl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SUPPORT_SUTDIO_PATIENT_IM_EL, "");
            for (JSONObject pageSupportStudioInfo : pageSupportStudioInfos) {
                Map<String, Object> map  = new HashMap();
                map.put("diagInfo", diagInfoDTO);
                map.put("studio", pageSupportStudioInfo);
                map.put("businessScene", diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene());
                Boolean elResult = (Boolean) AviatorEvaluator.execute(studioEl, map, true);
                logger.info("PageSupportServiceImpl->studioResult,elResult={}", elResult);
                if(elResult){
                    JSONObject button = result.getJSONObject(StringUtil.isNotBlank(pageSupportStudioInfo.getString("moduleType"))? pageSupportStudioInfo.getString("moduleType") : "button");
                    String buttonPosition = StringUtil.isNotBlank(pageSupportStudioInfo.getString("buttonPosition")) ? pageSupportStudioInfo.getString("buttonPosition") : "bottom";
                    Map<String,Object> diagAfterInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, Map.class);
                    if(diagAfterInfo != null && diagInfoDTO.getDiagType() != 10004 && diagInfoDTO.getDiagType() != 10005 && diagInfoDTO.getTenantType().equals("JD8888") && buttonPosition.equals("bottom")){
                        //诊后的展示位置不一样
                        buttonPosition = "operation";
                    }

                    JSONArray bottom = button.getJSONArray(buttonPosition);
                    if(bottom == null){
                        bottom = new JSONArray();
                        button.put(buttonPosition, bottom);
                    }
                    bottom.add(pageSupportStudioInfo);
                }
            }
            return result;
        } catch (Throwable e) {
            logger.error("PageSupportServiceImpl->studioResult,error", e);
            return duccResult;
        }
    }
    /**
     * 全配置处理
     * @param pageSupportParamDTO
     */
    private void allConfigProcess(PageSupportParamDTO pageSupportParamDTO){
        BusinessConfig allConfig = pageSupportHandle.getAllConfig();
        this.loginProcess(pageSupportParamDTO,allConfig);
        this.getFinalPageId(pageSupportParamDTO,allConfig);
    }

    /**
     * 获取最终pageId
     * @param pageSupportParamDTO
     * @param config
     */
    private void getFinalPageId(PageSupportParamDTO pageSupportParamDTO,BusinessConfig config){
        JSONObject routeAB = config.getJsonConfig("grayscale");
        if(routeAB != null && routeAB.containsKey(pageSupportParamDTO.getPageId())){
            JSONObject routeABSpecial = routeAB.getJSONObject(pageSupportParamDTO.getPageId());
            try{
                if(StringUtil.isNotBlank(routeABSpecial.getString("finalVersion"))){
                    pageSupportParamDTO.setPageId(routeABSpecial.getString("finalVersion"));
                    return;
                }
                String expId = routeABSpecial.getString("expId");
                UserInfo userInfo = new UserInfo();
                userInfo.setUserPin(pageSupportParamDTO.getPin());
                String label = abTestService.getExpLabel(userInfo, expId, routeABSpecial.getString("defaultLabel"));
                String stringValue = abTestService.getStringValue(expId, label, routeABSpecial.getString("paramName"), routeABSpecial.getString("defaultResult"));
                JSONObject mapping = routeABSpecial.getJSONObject("mapping");
                logger.info("ProDiagGuideServiceImpl-->getFinalPageId routeAB-->pin:{},label:{},value:{},mapping:{}",pageSupportParamDTO.getPin(),label,stringValue,JsonUtil.toJSONString(mapping));
                if(mapping != null && mapping.containsKey(stringValue)){
                    pageSupportParamDTO.setPageId(mapping.getString(stringValue));
                }
            }catch (Exception e){
                logger.info("ProDiagGuideServiceImpl-->getFinalPageId routeAB error",e);
            }
        }
    }

    /**
     * 登录处理
     * @param pageSupportParamDTO
     * @param allConfig
     */
    private void loginProcess(PageSupportParamDTO pageSupportParamDTO,BusinessConfig allConfig){
        // 有pin直接返回
        if(StringUtil.isNotBlank(pageSupportParamDTO.getPin())){
            return;
        }
        // 无配置要登录
        if(Objects.nonNull(allConfig)){
            // 有配置没有noLoginPageIds key需要登录
            List<String> noLoginPageIds = allConfig.getList("noLoginPageIds");
            if(CollectionUtil.isNotEmpty(noLoginPageIds)){
                // 如果包含pageId不校验
                if(noLoginPageIds.contains(pageSupportParamDTO.getPageId())){
                    return;
                }
            }
        }
        throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
    }

    /**
     * 通过脚本初始化上下文
     */
    private void executeScriptContext(Map<String,JSONObject> componentMap,
                                      PageSupportContext pageSupportContext){
        componentMap.forEach((key,val)->{
            try {
                String jslt = val.getString(PageSupportConstant.COMPONENT_JSLT);
                if(StringUtil.isNotBlank(jslt)) {
                    String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(pageSupportContext.getContextParam()));
                    if(logger.isDebugEnabled()) {
                        logger.debug("PageSupportServiceImpl->executeScriptContext,result={}", result);
                    }
                    //因为-在EL表达式中是关键词，所以替换掉
                    pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_JSLT_RESULT+ "_" + key.replaceAll("-", "_"), JsonUtil.parseObject(result));
                }

            } catch (Throwable e) {
                logger.error("PageSupportServiceImpl->executeScriptContext,error", e.getMessage());
            }
        });
    }

    @Override
    public Object pageDisplay(PageDisplayParamDTO pageDisplayParamDTO) {
        logger.info("PageDisplay-->businessId={},userPin={},param:{}", pageDisplayParamDTO.getBusinessId(),pageDisplayParamDTO.getPin(), JsonUtil.toJSONString(pageDisplayParamDTO));
        JSONObject pageIdConfig = pageDisplayHandle.getCoreConfig(pageDisplayParamDTO.getBusinessId());
        if(MapUtils.isEmpty(pageIdConfig)){
            logger.info("PageDisplay,pageIdConfig is null");
            return null;
        }
        //登录校验
        this.loginCheck(pageIdConfig,pageDisplayParamDTO);
        // 校验
        Map map = new HashMap<>();
        pageIdConfig.putAll(pageDisplayParamDTO.getParams());
        map.put("scriptScene","PageDisplayParamCheckVega");
        map.putAll(pageDisplayParamDTO.getParams());
        if(Objects.equals("configLocation",pageDisplayParamDTO.getBusinessId())){
            Map excuteResult = fassExcuteService.executeFaasScript(map);
            Boolean check = (Boolean) excuteResult.get("result");
            if(check){
                return null;
            }
        }else{
            this.paramCheck(pageIdConfig,pageDisplayParamDTO.getParams());
            boolean check = this.returnNullCheck(pageIdConfig,pageDisplayParamDTO.getParams());
            if(check){
                return null;
            }
        }
        // 组装上下文信息
        PageDisplayContext pageDisplayContext = this.getPageDisplayContext(pageDisplayParamDTO, pageIdConfig);
        // 获取运行时bean
        List<List<String>> executeInitBeans = pageIdConfig.getObject(PageDisplayConstant.PAGE_CORE_INIT_BEANS_DEPENDENCY,new TypeReference<List<List<String>>>(){});
        logger.info("PageSupportServiceImpl->pageDisplay|executeInitBeans={}",JsonUtil.toJSONString(executeInitBeans));
        // 运行bean
        this.executePageDisplayInitBeans(executeInitBeans,pageDisplayContext);
        logger.info("PageDisplay,contextParamData:{}",JsonUtil.toJSONStringWithDateFormat(pageDisplayContext.getContextParam()));
        // 处理反参获取校验通过的组件对象配置
        return this.getPageDisplayResult(pageIdConfig, pageDisplayParamDTO.getBusinessId(), pageDisplayContext.getContextParam());
    }

    /**
     * 校验登录
     * @param pageIdConfig
     * @param pageDisplayParamDTO
     */
    private void loginCheck(JSONObject pageIdConfig, PageDisplayParamDTO pageDisplayParamDTO) {
        Boolean loginCheck = pageIdConfig.getBoolean(PageDisplayConstant.PAGE_CORE_LOGIN_CHECK);
        if (Objects.isNull(loginCheck) || loginCheck){
            if (StringUtils.isBlank(pageDisplayParamDTO.getPin())){
                throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
            }
        }
    }

    /**
     * 校验参数
     * @param pageIdConfig
     * @param value
     */
    private void paramCheck(JSONObject pageIdConfig,Map<String,Object> value){
        String paramCheck = pageIdConfig.getString(PageDisplayConstant.PAGE_CORE_PARAM_CHECK);
        if(StringUtil.isNotBlank(paramCheck)){
            boolean check = (Boolean) AviatorEvaluator.execute(paramCheck,value,true);
            logger.info("PageDisplay-->paramCheck rule:{},value:{},result:{}",paramCheck,JsonUtil.toJSONString(value),check);
            if(!check){
                throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
            }
        }
    }
    /**
     * 校验参数是否返回null
     * @param pageIdConfig
     * @param value
     */
    private Boolean returnNullCheck(JSONObject pageIdConfig,Map<String,Object> value){
        String paramCheck = pageIdConfig.getString(PageDisplayConstant.PAGE_CORE_PARAM_RETURN_NULL);
        if(StringUtil.isNotBlank(paramCheck)){
            boolean check = (Boolean) AviatorEvaluator.execute(paramCheck,value,true);
            logger.info("PageDisplay-->returnNullCheck rule:{},value:{},result:{}",paramCheck,JsonUtil.toJSONString(value),check);
            return check;
        }
        return false;
    }

    private Object getPageDisplayResult(JSONObject pageIdConfig,String pageId,Map<String, Object> contextParamData){
        String result = JSLTUtil.jsonAdapt(DuccConstant.PAGE_DISPLAY_RESULT_CONFIG_PREFIX + pageId, pageDisplayHandle.getResultConfig(pageId), JsonUtil.toJSONString(contextParamData));
        logger.info("getPageDisplayResult-->result:{},resultEl:{}",result,pageDisplayHandle.getResultConfig(pageId));
        return getFinalResult(pageIdConfig.getString(PageDisplayConstant.PAGE_CORE_RESULT_TYPE),
                pageIdConfig.getBoolean(PageDisplayConstant.PAGE_CORE_SINGLE_LIST_RESULT_LIST),result);
    }

    private Object getFinalResult(String resultType,Boolean singleListResult,String finalResult){
        logger.info("getPageDisplayResult->getFinalResult :{},singleListResult:{},finalResult:{}",
                JsonUtil.toJSONString(resultType),singleListResult,JsonUtil.toJSONString(finalResult));
        if(StringUtil.isBlank(resultType)){
            return finalResult;
        }else{
            if(PageDisplayHandle.ResultType.RESULT_TYPE_LIST.getName().equals(resultType)){
                List object = JsonUtil.parseObject(finalResult,new TypeReference<List>(){});
                return getFinalResult(object);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_MAP.getName().equals(resultType)){
                Map map = JsonUtil.parseObject(finalResult, new TypeReference<Map>() {
                });
                if (Objects.nonNull(singleListResult) && singleListResult) {
                    return getFinalResultForSingleList(map);
                }else{
                    return getFinalResult(map);
                }
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_LONG.getName().equals(resultType)){
                return Long.valueOf(finalResult);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_BOOLEAN.getName().equals(resultType)){
                return Boolean.valueOf(finalResult);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_DOUBLE.getName().equals(resultType)){
                return Double.valueOf(finalResult);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_FlOAT.getName().equals(resultType)){
                return Float.valueOf(finalResult);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_STRING.getName().equals(resultType)){
                return getStringResult(finalResult);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_BIG_DECIMAL.getName().equals(resultType)){
                return new BigDecimal(resultType);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_BIG_INTEGER.getName().equals(resultType)){
                return new BigInteger(resultType);
            }
            else if(PageDisplayHandle.ResultType.RESULT_TYPE_INTEGER.getName().equals(resultType)){
                return Integer.valueOf(resultType);
            }
        }
        return getStringResult(finalResult);
    }

    /**
     * 当对象项有集合只有一条数据时，也返回集合
     * @param result
     * @return
     */
    private Object getFinalResultForSingleList(Object result) {
        if(Objects.isNull(result)){
            return null;
        }
        if(result instanceof List){
            List emptyList = Lists.newArrayList();
            List listResult = (List)result;
            if(CollectionUtil.isEmpty(listResult)){
                return result;
            }
            listResult.forEach(data->{
                Object element = getFinalResultForSingleList(data);
                if(Objects.nonNull(element)){
                    emptyList.add(element);
                }
            });
            if(CollectionUtil.isNotEmpty(emptyList)){
                if(emptyList.size() == 1){
                    Object em = emptyList.get(0);
                    if(Objects.isNull(em)){
                        return null;
                    }
                }
                return emptyList;
            }else{
                return null;
            }
        }
        if(result instanceof Map){
            Map emptyMap = Maps.newHashMap();
            Map mapResult = (Map) result;
            if(MapUtils.isEmpty(mapResult)){
                return null;
            }
            mapResult.forEach((k,v)->{
                Object element = getFinalResultForSingleList(v);
                if(Objects.nonNull(element)){
                    emptyMap.put(k,element);
                }
            });
            return emptyMap;
        }
        if(StringUtil.isBlank(result.toString())){
            return null;
        }
        return result;
    }


    private String getStringResult(String finalResult){
        if(Objects.isNull(finalResult)){
            return null;
        }else{
            if(finalResult.length() >= 2){
                return finalResult.substring(1,finalResult.length()-1);
            }else{
                return finalResult;
            }
        }
    }


    /**
     * 获取结果
     * @param pageIdConfig
     * @param ruleTrueComponent
     * @return
     */
    private Object getResult(JSONObject pageIdConfig,Map<String,JSONObject> ruleTrueComponent,PageSupportContext pageSupportContext){
        Map<String, Object> contextParamData = pageSupportContext.getContextParam();
        String contextParamDataStr = JsonUtil.toJSONStringWithDateFormat(contextParamData);
        if(logger.isDebugEnabled()) {
            logger.debug("PageSupportServiceImpl->getResult,ruleTrueComponent={}", JsonUtil.toJSONStringWithDateFormat(ruleTrueComponent));
        }
        // 替换最终展示组件配置占位符
        String finalComponentStr = FrontParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(ruleTrueComponent), contextParamDataStr);
        Map<String,JSONObject> jsonObjectMap = JsonUtil.parseObject(finalComponentStr,new TypeReference<Map<String,JSONObject>>(){});
        contextParamData.putAll(jsonObjectMap);
        Integer resultScriptType = pageIdConfig.getInteger(PageSupportConstant.PAGE_CORE_RESULT_SCRIPT_TYPE);
        if(Objects.equals(PageSupportHandle.ResultScriptType.RESULT_SCRIPT_TYPE_JSLT.getType(),resultScriptType)){
            // jslt方式做
            String jsltStr;
            List<String> imPageConfig = duccUtil.getListConfig(DuccResource.IM_PAGE, DuccConstant.PAGE_SUPPORT_IM_SPACE_PAGE_ID, String.class);
            if(imPageConfig.contains(pageSupportContext.getPageId())){
                jsltStr = duccUtil.getStringConfig(DuccResource.IM_PAGE,DuccConstant.PAGE_SUPPORT_RESULT_SCRIPT_JSLT_PREFIX + pageSupportContext.getPageId(), "");
            } else {
                jsltStr = pageSupportHandle.getJsltStr(pageSupportContext.getPageId());
            }
            String resultStr = JSLTUtil.jsonAdapt(DuccConstant.PAGE_SUPPORT_RESULT_SCRIPT_JSLT_PREFIX+pageSupportContext.getPageId(),jsltStr,JsonUtil.toJSONStringWithDateFormat(contextParamData));
            if(logger.isDebugEnabled()) {
                logger.debug("PageSupportServiceImpl->getResult,jsltResult={}", resultStr);
            }
            return this.getFinalResult(transformationTargetObj(pageIdConfig,resultStr));
        }
        // 获取格式转换配置
        Object formatConversionConfigObj = pageIdConfig.get(PageSupportConstant.PAGE_CORE_RESULT_FORMAT);
        if(Objects.isNull(formatConversionConfigObj)){
            return null;
        }
        // 替换
        String contextParamDataStrNew = JsonUtil.toJSONStringWithDateFormat(contextParamData);
        String resultStr = FrontParseParamterUtil.findParamAndReplace(formatConversionConfigObj.toString(), contextParamDataStrNew);
        if(logger.isDebugEnabled()) {
            logger.debug("PageSupportServiceImpl->getResult,resultStr={}", resultStr);
        }
        // 排除空
        return this.getFinalResult(transformationTargetObj(pageIdConfig,resultStr));
    }

    /**
     * 转换目标对象
     * @param pageIdConfig
     * @param resultStr
     * @return
     */
    private Object transformationTargetObj(JSONObject pageIdConfig,String resultStr){
        // 排除空
        String resultType = pageIdConfig.getString(PageSupportConstant.PAGE_CORE_RESULT_TYPE);
        Object result = null;
        if(PageSupportConstant.PAGE_CORE_RESULT_TYPE_MAP.equals(resultType)){
            result = JsonUtil.parseObject(resultStr).getInnerMap();
        }else if(PageSupportConstant.PAGE_CORE_RESULT_TYPE_LIST.equals(resultType)){
            result = JsonUtil.parseObject(resultStr,new TypeReference<List>(){});
        }
        return result;
    }


    /**
     * 获取最终数据格式--递归排重
     * @param result
     * @return
     */
    private Object getFinalResult(Object result){
        if(Objects.isNull(result)){
            return null;
        }
        if(result instanceof List){
            List emptyList = Lists.newArrayList();
            List listResult = (List)result;
            if(CollectionUtil.isEmpty(listResult)){
                return result;
            }
            listResult.forEach(data->{
                Object element = getFinalResult(data);
                if(Objects.nonNull(element)){
                    emptyList.add(element);
                }
            });
            if(CollectionUtil.isNotEmpty(emptyList)){
                if(emptyList.size() == 1){
                    Object em = emptyList.get(0);
                    if(Objects.nonNull(em)){
                        if(!(em instanceof List || em instanceof Map)){
                            return em;
                        }
                    }else{
                        return null;
                    }
                }
                return emptyList;
            }else{
                return null;
            }
        }
        if(result instanceof Map){
            Map emptyMap = Maps.newHashMap();
            Map mapResult = (Map) result;
            if(MapUtils.isEmpty(mapResult)){
                return null;
            }
            mapResult.forEach((k,v)->{
                Object element = getFinalResult(v);
                if(Objects.nonNull(element)){
                    emptyMap.put(k,element);
                }
            });
            return emptyMap;
        }
        if(StringUtil.isBlank(result.toString())){
            return null;
        }
        return result;
    }

    /**
     * 获取校验通过组件
     * @param componentMap
     * @param pageSupportContext
     * @return
     */
    private Map<String,JSONObject> getRuleTrueComponent(Map<String,JSONObject> componentMap,
                                                        PageSupportContext pageSupportContext){
        Map<String,JSONObject> ruleTrueComponent = Maps.newHashMap();
        componentMap.forEach((key,val)->{
            String ruleEl = val.getString(PageSupportConstant.COMPONENT_RULE_EL);
            boolean elResult = true;
            if(StringUtil.isNotBlank(ruleEl)){
                try {
                    elResult = (Boolean) AviatorEvaluator.execute(ruleEl, pageSupportContext.getContextParam(), true);
                    JSONObject itemRuleInfo = new JSONObject();
                    itemRuleInfo.put("ruleEl", ruleEl);
                    itemRuleInfo.put("elResult", elResult);
                    pageSupportContext.put(PageSupportConstant.ITEM_RULE_INFO + key + "_overall", itemRuleInfo);
                    if(logger.isInfoEnabled()) {
                        logger.info("PageSupportServiceImpl-->getRuleTrueComponent-->key:{},ruleEl:{},result:{}", key, ruleEl, elResult);
                    }
                } catch (Exception e) {
                    logger.error("PageSupportServiceImpl->getRuleTrueComponent,key:{}", key, e);
                }
            }

            String ruleBean = val.getString(PageSupportConstant.COMPONENT_RULE_BEAN);
            boolean beanResult = true;
            if(elResult && StringUtil.isNotBlank(ruleBean)){
                try {
                    PageSupportComponentRule pageSupportComponentRule = SpringContextHolder.getBean(ruleBean);
                    beanResult = pageSupportComponentRule.check(pageSupportContext,key);
                }catch (Exception e){
                    logger.error("PageSupportServiceImpl-->getRuleTrueComponent-->ruleBean error",e);
                    // 失败默认false
                    beanResult = false;
                }
            }
            if(elResult && beanResult){
                val.put(PageSupportConstant.COMPONENT_RULE_EL,"");
                val.put(PageSupportConstant.COMPONENT_RULE_BEAN,"");
                val.put(PageSupportConstant.COMPONENT_INIT_BEANS,"");
                val.put(PageSupportConstant.COMPONENT_ID,"");
                val.put(PageSupportConstant.COMPONENT_NAME,"");
                val.put(PageSupportConstant.COMPONENT_JSLT,"");
                ruleTrueComponent.put(key,val);
            }
        });
        return ruleTrueComponent;
    }

    /**
     * 运行初始化bean
     * @param executeInitBeans
     * @param pageDisplayContext
     */
    private void executePageDisplayInitBeans(List<List<String>> executeInitBeans,PageDisplayContext pageDisplayContext){
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM,DuccConstant.PAGE_DISPLAY_TIMEOUT,200);
        if(CollectionUtil.isNotEmpty(executeInitBeans)){
            //初始化全部
            for(List<String> executeBeanList : executeInitBeans){
                if(executeBeanList.size()==1){
                    try {
                        PageDisplayInitData pageDisplayInitData = pageDisplayInitDataMap.get(executeBeanList.get(0));
                        if(Objects.nonNull(pageDisplayInitData)){
                            pageDisplayInitData.initData(pageDisplayContext);
                        }
                    } catch (Exception e) {
                        logger.info("PageDisplay -> executePageDisplayInitBeans -> single getBean error", e);
                    }
                }else{
                    List<CompletableFuture<Void>> list = new ArrayList<>();
                    executeBeanList.forEach(beanName->{
                        try {
                            PageDisplayInitData pageDisplayInitData = pageDisplayInitDataMap.get(beanName);
                            if(Objects.nonNull(pageDisplayInitData)) {
                                CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                                    try{
                                        setPageDisplayTraceId(pageDisplayContext);
                                        pageDisplayInitData.initData(pageDisplayContext);
                                    }catch (BusinessException e) {
                                        logger.error("PageDisplay--> executePageDisplayInitBeans businessError 执行异常,errorBean:{}",beanName,e);
                                        throw e;
                                    } catch (Throwable e){
                                        logger.error("PageDisplay--> executePageDisplayInitBeans error 执行异常,errorBean:{}",beanName,e);
                                        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                                    }finally {
                                        MDC.put(SystemConstant.RX_LOGID, null);
                                        MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
                                    }
                                    return null;
                                }, PfinderContext.executorServiceWrapper(pageDisplayThreadPoolTaskExecutor));
                                list.add(completableFuture);
                            }
                        } catch (Exception e) {
                            logger.info("PageDisplay -> executePageDisplayInitBeans -> batch getBean error", e);
                        }
                    });
                    CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
                    try{
                        f.get(timeout, TimeUnit.MILLISECONDS);
                    }catch (BusinessException e) {
                        logger.error("PageDisplay--> executePageDisplayInitBeans businessError 执行异常",e);
                        throw e;
                    } catch (Throwable e){
                        logger.error("PageDisplay--> executePageDisplayInitBeans error 执行异常",e);
                        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                    }
                }
            }
        }
    }

    /**
     * 执行初始化的bean
     *
     * @param executeInitBeans 执行初始化的bean集合
     * @param pageSupportContext 上下文对象
     * @param componentMap 组件ID和组件详情对象
     */
    private void executeInitBeans(List<List<String>> executeInitBeans,PageSupportContext pageSupportContext, Map<String,JSONObject> componentMap){
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM,DuccConstant.PAGE_SUPPORT_TIMEOUT,200);
        //存储需要执行的initBean，每轮rule后会把校验通过的按钮所依赖的initBean重置此值
        Set<String> needRunBean = new HashSet<>();
        if(CollectionUtil.isNotEmpty(executeInitBeans)){
            //初始化全部
            executeInitBeans.forEach(needRunBean::addAll);
            for(List<String> executeBeanList : executeInitBeans){
                if(logger.isDebugEnabled()) {
                    logger.debug("PageSupportServiceImpl->executeInitBeans,componentMap={}", JsonUtil.toJSONString(componentMap));
                }
                //过滤出来需要再次运行的bean
                List<String> beanList = executeBeanList.stream().filter(item -> needRunBean.contains(item)).collect(Collectors.toList());
                if(CollectionUtil.isNotEmpty(beanList)){
                    if(logger.isDebugEnabled()) {
                        logger.debug("PageSupportServiceImpl->executeInitBeans,beanList={}", JsonUtil.toJSONString(beanList));
                    }
                    List<CompletableFuture<Void>> list = new ArrayList<>();
                    beanList.forEach(beanName->{
                        try {
                            //异步执行初始化bean
                            list.add(asyInitBean(beanName, pageSupportContext));
                        } catch (Exception e) {
                            logger.info("PageSupportServiceImpl -> executeInitBeans -> batch getBean error", e);
                        }
                    });
                    CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
                    try{
                        f.get(timeout, TimeUnit.MILLISECONDS);
                    }catch (BusinessException e) {
                        logger.error("PageSupportServiceImpl--> executeInitBeans businessError 执行异常",e);
                    } catch (Throwable e){
                        logger.error("PageSupportServiceImpl--> executeInitBeans error 执行异常",e);
                    }
                    ruleElAndRemoveComponent(beanList, pageSupportContext, componentMap, needRunBean);
                }
            }
        }
    }

    /**
     * 异步执行bean
     * @param beanName
     * @param pageSupportContext
     * @return
     */
    private CompletableFuture<Void> asyInitBean(String beanName, PageSupportContext pageSupportContext){
        CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
            try{
                setTraceId(pageSupportContext);
                PageSupportInitData pageSupportInitData = pageSupportInitDataMap.get(beanName);
                if(!Objects.isNull(pageSupportInitData)) {
                    pageSupportInitData.initData(pageSupportContext);
                } else {
                    //如果代码里获取不到bean，就去Vega脚本中执行
                    vegaContext(beanName, pageSupportContext);
                }
            }catch (BusinessException e) {
                logger.error("PageSupportServiceImpl--> executeInitBeans businessError 执行异常,errorBean:{}",beanName,e);
            } catch (Throwable e){
                logger.error("PageSupportServiceImpl--> executeInitBeans error 执行异常,errorBean:{}",beanName,e);
            }finally {
                MDC.put(SystemConstant.RX_LOGID, null);
                MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
            }

            return null;
        }, PfinderContext.executorServiceWrapper(pageSupportThreadPoolTaskExecutor));
        return completableFuture;
    }
    /**
     * vega拼接上下文
     */
    private void vegaContext(String beanName, PageSupportContext pageSupportContext){
        try{
            Object data = vegaService.getData(beanName, JsonUtil.parseObject(JsonUtil.toJSONString(pageSupportContext)));
            if(!Objects.isNull(data)){
                Map map = JsonUtil.parseObject(JsonUtil.toJSONString(data), Map.class);
                if(MapUtils.isNotEmpty(map)){
                    map.forEach((key, value)->{
                        String contextVegaKey = "vega_" + key;
                        Object o = pageSupportContext.find(contextVegaKey, Object.class);
                        if(!Objects.isNull(o)){
                            logger.info("PageSupportServiceImpl->executeInitBeans,vegakey已存在，确认是否影响业务");
                            UmpUtil.getInstance().startAndEnd(UmpKeyConstant.PAGE_SUPPORT_VEGA_PUT_CONTEXT_CHECK);
                        }
                        pageSupportContext.put(contextVegaKey, value);
                    });
                }
            }
        }catch (BusinessException e) {
            logger.error("PageSupportServiceImpl--> executeInitBeans businessError 执行异常,errorBean:{}",beanName,e);
        } catch (Throwable e){
            logger.error("PageSupportServiceImpl--> executeInitBeans error 执行异常,errorBean:{}",beanName,e);
        }
    }

    /**
     * 校验rule并且删除校验不通过的组件
     *
     * @param beanList 本次循环要执行的bean集合
     * @param pageSupportContext 上下文对象
     * @param componentMap 组件ID和组件详情对象
     * @param needRunBean 需要执行的bean
     */
    private void ruleElAndRemoveComponent(List<String> beanList, PageSupportContext pageSupportContext, Map<String,JSONObject> componentMap, Set<String> needRunBean){
        if(logger.isDebugEnabled()) {
            logger.debug("PageSupportServiceImpl->executeInitBeans,needRunBean={}", JsonUtil.toJSONString(needRunBean));
        }
        //本轮执行完bean后清除needRunBean，等执行完el表达式后重置里面的数据，提供下轮循环使用
        needRunBean.clear();
        //一维数组initBean执行完毕后，开始对这轮initBean相应的rule校验
        //校验不通过的按钮删除掉。
        Iterator<Map.Entry<String, JSONObject>> componentMapIter = componentMap.entrySet().iterator();
        while(componentMapIter.hasNext()){
            Map.Entry<String, JSONObject> next = componentMapIter.next();
            String key = next.getKey();
            JSONObject value = next.getValue();
            Boolean elResult = true;
            JSONArray initBeans = value.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS);
            //遍历按钮是否包含此次执行的bean，如果包含就执行对应表达式
            for (Object item : initBeans) {
                JSONObject initBeanInfo = JsonUtil.parseObject(item.toString());
                String initBean = initBeanInfo.getString("initBean");
                if(beanList.contains(initBean)){
                    String ruleEl = initBeanInfo.getString(PageSupportConstant.COMPONENT_RULE_EL);
                    try {
                        elResult = (Boolean) AviatorEvaluator.execute(ruleEl, pageSupportContext.getContextParam(), true);
                        JSONObject itemRuleInfo = new JSONObject();
                        itemRuleInfo.put("ruleEl", ruleEl);
                        itemRuleInfo.put("elResult", elResult);
                        pageSupportContext.put(PageSupportConstant.ITEM_RULE_INFO + key + "_" + initBean, itemRuleInfo);
                        if(logger.isInfoEnabled()) {
                            logger.info("PageSupportServiceImpl->executeInitBeans,key={},ruleEl={},elResult={}", key, ruleEl, elResult);
                        }
                        if(elResult == null){
                            Profiler.businessAlarm(UmpCustomKeyConstant.PAGE_SUPPORT_RULE_ERROR, System.currentTimeMillis(), String.format("页面支撑表达式返回空"));
                            elResult = false;
                        }
                    } catch (Throwable e) {
                        elResult = false;
                        logger.info("PageSupportServiceImpl->executeInitBeans,脚本错误,key={},ruleEl={}", key, ruleEl);
                    }
                    if(!elResult){
                        break;
                    }
                }
            }
            if(!elResult){
                componentMapIter.remove();
            } else {
                //把未删除的按钮的 initBean临时存储起来。供下次循环过滤使用
                needRunBean.addAll(initBeans.stream().map(item->JsonUtil.parseObject(item.toString()).getString("initBean")).collect(Collectors.toList()));
            }
        }
    }

    /**
     * 设置logId
     * @param pageSupportContext 入参
     */
    private void setTraceId(PageSupportContext pageSupportContext) {
        if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
            MDC.put(SystemConstant.RX_LOGID, pageSupportContext.getLogId());
        }
        if(StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            MDC.put(SystemConstant.NHP_TRACE_LOGID, pageSupportContext.getNhpTraceLogId());
        }

    }

    /**
     * 设置logId
     */
    private void setPageDisplayTraceId(PageDisplayContext pageDisplayContext) {
        if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
            MDC.put(SystemConstant.RX_LOGID, pageDisplayContext.getLogId());
        }
        if(StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            MDC.put(SystemConstant.NHP_TRACE_LOGID, pageDisplayContext.getNhpTraceLogId());
        }

    }

    /**
     * 获取执行bean列表
     * 规则：
     * 只有组件详情配置initBeans中存在的bean才会被添加到执行列表
     * 核心配置中的initBeansDependency属性作为组件执行顺序控制的作用
     *
     * @param initBeans 组件配置上的初始化bean
     * @param pageIdConfig 核心配置
     * @return
     */
    private List<List<String>> getExecuteInitBeans(Set<String> initBeans,JSONObject pageIdConfig){
        List<List<String>> executeBeans = new ArrayList<>();
        if(CollectionUtil.isNotEmpty(initBeans)){
            Map<String,String> initBeansMap = initBeans.stream().collect(Collectors.toMap(s->s, v->v,(v1, v2)->v1));
            // 获取初始化bean依赖--二维数组
            List<List<String>> dependency = pageIdConfig.getObject(PageSupportConstant.PAGE_CORE_INIT_BEANS_DEPENDENCY,new TypeReference<List<List<String>>>(){});
            if(CollectionUtil.isNotEmpty(dependency)){
                dependency.forEach(d1->{
                    if(CollectionUtil.isNotEmpty(d1)){
                        List<String> d1List = Lists.newArrayList();
                        d1.forEach(d2->{
                            if(initBeansMap.containsKey(d2)){
                                d1List.add(d2);
                            }
                        });
                        executeBeans.add(d1List);
                    }
                });
            }
        }
        return executeBeans;
    }

    /**
     * 获取上下文
     * @return
     */
    private PageDisplayContext getPageDisplayContext(PageDisplayParamDTO pageDisplayParamDTO, JSONObject coreConfig){
        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        pageDisplayContext.setUserPin(pageDisplayParamDTO.getPin());
        pageDisplayContext.setPageDisplayCoreConfig(coreConfig);
//        pageDisplayContext.setPageDisplayResultConfig(resultConfig);
        pageDisplayContext.setParamMap(pageDisplayParamDTO.getParams());
        pageDisplayContext.setBusinessId(pageDisplayParamDTO.getBusinessId());
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        Map<String, Object> params = pageDisplayParamDTO.getParams();
        if(MapUtils.isNotEmpty(params)){
            for(Map.Entry<String,Object> entry : params.entrySet()){
                String key = entry.getKey();
                Object value = entry.getValue();
                if(Objects.nonNull(key) && Objects.nonNull(value)){
                    contextMap.put(key,value);
                }
            }
        }
        if(StringUtil.isNotBlank(pageDisplayParamDTO.getPin())){
            contextMap.put("paramUserPin",pageDisplayParamDTO.getPin());
        }
        pageDisplayContext.setContextParam(contextMap);
        Map request = pageDisplayParamDTO.getRequest();
        if(MapUtils.isNotEmpty(request) && request.containsKey("agent")){
            String agent = request.get("agent").toString();
            pageDisplayContext.setAgent(agent);
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            pageDisplayContext.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        if(StringUtil.isNotBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            pageDisplayContext.setNhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        }
        return pageDisplayContext;
    }

    /**
     * 获取上下文
     * @return
     */
    private PageSupportContext getPageSupportContext(PageSupportParamDTO pageSupportParamDTO,JSONObject coreConfig,JSONObject componentConfig){
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin(pageSupportParamDTO.getPin());
        pageSupportContext.setPageSupportCoreConfig(coreConfig);
        pageSupportContext.setPageSupportComponentConfig(componentConfig);
        Map<String, Object> params = pageSupportParamDTO.getParams();
        pageSupportContext.setParamMap(params);
        pageSupportContext.setPageId(pageSupportParamDTO.getPageId());
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        if(MapUtils.isNotEmpty(params)) {
            //没用putAll原因：contextMap为ConcurrentMap类型，value不能为空，上游调用时 params有时为HashMap，value可以为空，putAll容易空指针
            params.forEach((key, value)->{
                if(Objects.nonNull(value)){
                    contextMap.put(key, value);
                }
            });
        }
        if(StringUtil.isNotBlank(pageSupportParamDTO.getPin())) {
            contextMap.put("userPin", pageSupportParamDTO.getPin());
        }
        pageSupportContext.setContextParam(contextMap);
        Map request = pageSupportParamDTO.getRequest();
        if(MapUtils.isNotEmpty(request)){
            pageSupportContext.setRequest(request);
        }
        if(MapUtils.isNotEmpty(request) && request.containsKey("agent")){
            String agent = request.get("agent").toString();
            pageSupportContext.setAgent(agent);
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            pageSupportContext.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        if(StringUtil.isNotBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            pageSupportContext.setNhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        }
        return pageSupportContext;
    }
}
