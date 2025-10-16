package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.logging.rxlog.RxLogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingInfo;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.GreetingList;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class ProDiagGuideUtils {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    @Resource
    private ExecutorService proDiagThreadPoolTaskExecutor;

    @Autowired
    private ABTestService abTestService;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    /**
     * 组装导诊语信息
     * @param proDiagGuideContext
     * @param duccKey
     * @param proDiagGuideResultDTO
     */
    public void assemblyGreeting(ProDiagGuideContext proDiagGuideContext, String duccKey, ProDiagGuideResultDTO proDiagGuideResultDTO){
        try{
            Object sceneObj = proDiagGuideContext.getParamMap().get(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE);
            if(Objects.nonNull(sceneObj)){
                proDiagGuideResultDTO.setInquiryGuideScene(String.valueOf(sceneObj));
            }
            logger.info("ProDiagGuideUtils-->pin:{},duccKey:{}",proDiagGuideContext.getUserPin(),duccKey);
            String contextParamData = JsonUtil.toJSONStringWithDateFormat(proDiagGuideContext.getContextParam());
            logger.info("ProDiagGuideUtils-->assemblyGreeting-->pin:{},contextParamData={}", proDiagGuideContext.getUserPin(),contextParamData);
            GreetingConfig relConfig = proDiagConfigurable.getGuideDetail(duccKey,proDiagGuideContext.getContextParam());
            if(Objects.isNull(relConfig)){
                logger.info("ProDiagGuideUtils-->assemblyGreeting->没有筛选出具体配置!!");
                return;
            }
            //注意aviatorScript语句中不要有花括号{}，这样会导致正则匹配参数失效，用&<&代替{,用&>&代替}
            String relConfigStr = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(relConfig),contextParamData);
            relConfig = JsonUtil.parseObject(relConfigStr,GreetingConfig.class);
            List<GreetingList> greetings = new ArrayList<>();
            for(GreetingInfo greetingInfo : relConfig.getGreetingInfoList()){
                GreetingList greetingList = new GreetingList();
                greetingList.setGreeting(greetingInfo.getGreeting());
                greetingList.setAction(greetingInfo.getAction());
                greetingList.setContinueMode(greetingInfo.getContinueMode());
                greetingList.setRole(greetingInfo.getRole());
                greetingList.setPauseMode(greetingInfo.getPauseMode());
                greetingList.setType(greetingInfo.getType());
                if(MapUtils.isNotEmpty(greetingInfo.getExtendData())){
                    // 注意,这里是为了兼容color,color解析不了JsonObject
                    Map<String,Object> map = (Map<String, Object>) getFinalResult(greetingInfo.getExtendData());
                    greetingList.setExtendData(map);
                }

                greetings.add(greetingList);
            }

            proDiagGuideResultDTO.setGreetings(greetings);
            proDiagGuideResultDTO.setCardBusinessScene(relConfig.getCardBusinessScene());
            proDiagGuideResultDTO.setCardBusinessService(relConfig.getCardBusinessService());
            proDiagGuideResultDTO.setSubmitOrderBusinessScene(relConfig.getSubmitOrderBusinessScene());
            proDiagGuideResultDTO.setRightProvider(StringUtil.isNotBlank(relConfig.getRightProvider())?Integer.parseInt(relConfig.getRightProvider()):null);
            proDiagGuideResultDTO.setRightsTotalNum(StringUtil.isNotBlank(relConfig.getRightsTotalNum())?Integer.parseInt(relConfig.getRightsTotalNum()):null);
            proDiagGuideResultDTO.setRightsResidueNum(StringUtil.isNotBlank(relConfig.getRightsResidueNum())?Integer.parseInt(relConfig.getRightsResidueNum()):null);
            proDiagGuideResultDTO.setDemotionFlag(StringUtil.isNotBlank(relConfig.getDemotionFlag()) ? Integer.parseInt(relConfig.getDemotionFlag()):null);
            if(MapUtils.isNotEmpty(relConfig.getExtendData())){
                // 注意,这里是为了兼容color,color解析不了JsonObject
                Map<String,Object> map = (Map<String, Object>) getFinalResult(relConfig.getExtendData());
                Object cardBusinessScene = map.get("cardBusinessScene");
                if(Objects.nonNull(cardBusinessScene)){
                    proDiagGuideResultDTO.setCardBusinessScene(Integer.valueOf(cardBusinessScene.toString()));
                }
                proDiagGuideResultDTO.setExtendData(map);
            }
        }catch (Exception e){
            logger.info("GreetingUtils-->assemblyGreeting is error,pin:{}",proDiagGuideContext.getUserPin(),e);
        }

    }

    /**
     * 获取最终数据格式--递归排重
     * @param result
     * @return
     */
    public Object getFinalResult(Object result){
        logger.info("ProDiagGuideUtils->getFinalResult|result={}",JsonUtil.toJSONString(result));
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
     * 初始化数据
     * @param proDiagGuideContext
     * @param businessConfig
     * @param configKey
     */
    public void initParamBeans(ProDiagGuideContext proDiagGuideContext,BusinessConfig businessConfig,String configKey){
        String initBeansKey = ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+configKey+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_INIT_BEANS;
        String asyncInitBeansKey = ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+configKey+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_ASYNC_INIT_BEANS;
        List<String> beanNames = businessConfig.getList(initBeansKey);
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
        logger.info("ProDiagGuideUtils->initParamBeans|asyncInitBeansKey={},initBeansKey={}",asyncInitBeansKey,initBeansKey);
        if(CollectionUtil.isNotEmpty(beanNames)){
            // 同步模式
            logger.info("ProDiagGuideUtils-->initParamBeans 同步beans:{}", JsonUtil.toJSONString(beanNames));
            beanNames.forEach(beanName->{
                ProDiagInitParam proDiagInitParam = SpringContextHolder.getBean(beanName);
                proDiagInitParam.initParam(proDiagGuideContext);
            });
        }else {
            // 异步模式
            List<List<String>> asyncBeanNames = businessConfig.getList(asyncInitBeansKey);
            if(CollectionUtil.isNotEmpty(asyncBeanNames)){
                logger.info("ProDiagGuideUtils-->initParamBeans 异步beans:{}",JsonUtil.toJSONString(asyncBeanNames));
                if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    proDiagGuideContext.setLogId(MDC.get(SystemConstant.RX_LOGID));
                }
                if(StringUtil.isNotBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
                    proDiagGuideContext.setNhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID));
                }
                for(List<String> beanList : asyncBeanNames){
                    if(CollectionUtil.isNotEmpty(beanList)){
                        if(beanList.size() == 1){
                            try {
                                ProDiagInitParam proDiagInitParam = SpringContextHolder.getBean(beanList.get(0));
                                if(proDiagInitParam != null){
                                    proDiagInitParam.initParam(proDiagGuideContext);
                                }
                            } catch (Exception e) {
                                Map data = Maps.newHashMap();
                                data.put("scene",specialParam);
                                data.put("componentName",beanList.get(0));
                                data.put("type","非多线程");
                                data.put("errorMsg",e.getMessage());
                                data.put("process","old");
                                data.put("module", BusinessModuleEnum.PRE_DIAG.getBusinessModuleDesc());
                                monitor.infoBusiness(BusiTagMonitor.builder()
                                        .classMethods("ProDiagGuideUtils.initParamBeans")
                                        .businessData(data)
                                        .level("2")
                                        .userPin(proDiagGuideContext.getUserPin())
                                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                        .traceId(TraceUtils.getTraceId())
                                        .build());
                                logger.info("ProDiagGuideUtils -> initParamBeans -> single getBean error", e);

                            }
                        }else{
                            Map<String,CompletableFuture<Void>> futureMap = Maps.newHashMap();
                            beanList.forEach(beanName->{
                                try {
                                    ProDiagInitParam proDiagInitParam = SpringContextHolder.getBean(beanName);
                                    if(Objects.nonNull(proDiagInitParam)) {
                                        CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                                            try{
                                                setTraceId(proDiagGuideContext);
                                                proDiagInitParam.initParam(proDiagGuideContext);
                                            }catch (BusinessException e) {
                                                Map data = Maps.newHashMap();
                                                data.put("scene",specialParam);
                                                data.put("componentName",beanList.get(0));
                                                data.put("type","多线程");
                                                data.put("errorCode",e.getErrorCode().getCode());
                                                data.put("errorMsg",e.getMessage());
                                                data.put("process","old");
                                                data.put("module", BusinessModuleEnum.PRE_DIAG.getBusinessModuleDesc());
                                                monitor.infoBusiness(BusiTagMonitor.builder()
                                                        .classMethods("ProDiagGuideUtils.initParamBeans")
                                                        .businessData(data)
                                                        .level("2")
                                                        .userPin(proDiagGuideContext.getUserPin())
                                                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                                        .traceId(TraceUtils.getTraceId())
                                                        .build());
                                                logger.error("ProDiagAsyncInitParamImpl--> initParamScheduling businessError 执行异常,errorBean:{}",beanName,e);
                                                throw new BusinessException(e.getErrorCode());
                                            } catch (Throwable e){
                                                Map data = Maps.newHashMap();
                                                data.put("scene",specialParam);
                                                data.put("componentName",beanList.get(0));
                                                data.put("type","多线程");
                                                data.put("errorMsg",e.getMessage());
                                                data.put("process","old");
                                                data.put("module", BusinessModuleEnum.PRE_DIAG.getBusinessModuleDesc());
                                                monitor.infoBusiness(BusiTagMonitor.builder()
                                                        .classMethods("ProDiagGuideUtils.initParamBeans")
                                                        .businessData(data)
                                                        .level("2")
                                                        .userPin(proDiagGuideContext.getUserPin())
                                                        .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                                        .traceId(TraceUtils.getTraceId())
                                                        .build());
                                                logger.error("ProDiagAsyncInitParamImpl--> initParamScheduling error 执行异常,errorBean:{}",beanName,e);
                                                throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                                            }finally {
                                                MDC.put(SystemConstant.RX_LOGID, null);
                                                MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
                                            }
                                            return null;
                                        }, proDiagThreadPoolTaskExecutor);
                                        futureMap.put(beanName,completableFuture);
                                    }
                                } catch (Exception e) {
                                    logger.info("ProDiagGuideUtils -> initParamBeans -> batch getBean error", e);
                                }
                            });

                            for (String componentKey : futureMap.keySet()) {
                                CompletableFuture<Void> voidCompletableFuture = futureMap.get(componentKey);
                                try{
                                    voidCompletableFuture.get(3000, TimeUnit.MILLISECONDS);
                                }catch (BusinessException e) {
                                    Map data = Maps.newHashMap();
                                    data.put("scene",specialParam);
                                    data.put("componentName",componentKey);
                                    data.put("type","多线程获取结果");
                                    data.put("process","old");
                                    data.put("errorMsg",e.getMessage());
                                    data.put("module", BusinessModuleEnum.PRE_DIAG.getBusinessModuleDesc());
                                    monitor.infoBusiness(BusiTagMonitor.builder()
                                            .classMethods("ProDiagGuideUtils.initParamBeans")
                                            .businessData(data)
                                            .level("2")
                                            .userPin(proDiagGuideContext.getUserPin())
                                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                            .traceId(TraceUtils.getTraceId())
                                            .build());
                                    logger.error("ProDiagAsyncInitParamImpl1--> initParamScheduling businessError 执行异常",e);
                                    throw new BusinessException(e.getErrorCode());
                                } catch (Throwable e){
                                    Map data = Maps.newHashMap();
                                    data.put("scene",specialParam);
                                    data.put("componentName",componentKey);
                                    data.put("type","多线程获取结果");
                                    data.put("process","old");
                                    data.put("errorMsg",e.getMessage());
                                    data.put("module", BusinessModuleEnum.PRE_DIAG.getBusinessModuleDesc());
                                    monitor.infoBusiness(BusiTagMonitor.builder()
                                            .classMethods("ProDiagGuideUtils.initParamBeans")
                                            .businessData(data)
                                            .level("2")
                                            .userPin(proDiagGuideContext.getUserPin())
                                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                            .traceId(TraceUtils.getTraceId())
                                            .build());
                                    logger.error("ProDiagAsyncInitParamImpl1--> initParamScheduling error 执行异常",e);
                                    throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                                }
                            }
//                            CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
//                            try{
//                                f.get();
//                            }catch (BusinessException e) {
//                                logger.error("ProDiagAsyncInitParamImpl1--> initParamScheduling businessError 执行异常",e);
//                                throw new BusinessException(e.getErrorCode());
//                            } catch (Throwable e){
//                                logger.error("ProDiagAsyncInitParamImpl1--> initParamScheduling error 执行异常",e);
//                                throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
//                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 设置logId
     * @param proDiagGuideContext 入参
     */
    private void setTraceId(ProDiagGuideContext proDiagGuideContext) {
        if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
            MDC.put(SystemConstant.RX_LOGID, proDiagGuideContext.getLogId());
        }
        if(StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            MDC.put(SystemConstant.NHP_TRACE_LOGID, proDiagGuideContext.getNhpTraceLogId());
        }

    }

    /**
     * 兜底逻辑
     * @param proDiagGuideResultDTO
     */
    public void bottomGreeting(ProDiagGuideResultDTO proDiagGuideResultDTO){
        List<GreetingList> greetings = new ArrayList<>();
        GreetingList greetingList1 = new GreetingList();
        greetingList1.setGreeting("尊敬的用户，您好！实名正规执业医师为您提供问诊服务。");
        greetingList1.setAction("greeting");

        GreetingList greetingList2 = new GreetingList();
        greetingList2.setGreeting("就诊前需确认患者信息，请您完善患者信息。");
        greetingList2.setAction("creatPatient");

        GreetingList greetingList3 = new GreetingList();
        greetingList3.setGreeting("请详细描述您的问题，如症状、疾病、患病时长、服用药品等，以便为您安排合适的医生。");
        greetingList3.setAction("symptom");

        GreetingList greetingList4 = new GreetingList();
        greetingList4.setGreeting("请输入病情相关的问题（身体症状、用药情况、持续时长等）");
        greetingList4.setAction("symptomDetail");

        GreetingList greetingList5 = new GreetingList();
        greetingList5.setGreeting("请上传能反应患者病情的相关资料，上传的资料仅自己和医生可见。");
        greetingList5.setAction("uploadImg");
        greetings.add(greetingList1);
        greetings.add(greetingList2);
        greetings.add(greetingList3);
        greetings.add(greetingList4);
        greetings.add(greetingList5);
        proDiagGuideResultDTO.setGreetings(greetings);
        proDiagGuideResultDTO.setCardBusinessScene(118);
    }

    /**
     * 业务线ab
     * @param specialParam
     * @param routeAB
     * @param proDiagGuideContext
     * @return
     */
    public StringBuilder specialParamRouteAB(StringBuilder specialParam, JSONObject routeAB, ProDiagGuideContext proDiagGuideContext){
        if(StringUtil.isBlank(specialParam)){
            // 如果为空默认走default模式
            specialParam = new StringBuilder(ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DEFAULT);
        }
        String userPin = proDiagGuideContext.getUserPin();
        if(MapUtils.isNotEmpty(routeAB) && routeAB.containsKey(specialParam.toString()) && StringUtil.isNotBlank(userPin)){
            JSONObject routeABSpecial = routeAB.getJSONObject(specialParam.toString());
            try{
                String expId = routeABSpecial.getString("expId");
                UserInfo userInfo = new UserInfo();
                userInfo.setUserPin(userPin);
                ExpLabel label = abTestService.getExpLabelInfo(userInfo, expId, routeABSpecial.getString("defaultLabel"));
                String stringValue = abTestService.getStringValue(expId, label.getLabel(), routeABSpecial.getString("paramName"), routeABSpecial.getString("defaultResult"));
                JSONObject mapping = routeABSpecial.getJSONObject("mapping");
                logger.info("ProDiagGuideServiceImpl-->proDiagGuide routeAB-->pin:{},label:{},value:{},mapping:{}",userPin,JsonUtil.toJSONString(label),stringValue,JsonUtil.toJSONString(mapping));
                if(mapping != null && mapping.containsKey(stringValue)){
                    specialParam = new StringBuilder(mapping.getString(stringValue));
                    proDiagGuideContext.put(PreDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB_LABEL,label);
                    proDiagGuideContext.put(PreDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB_VALUE,stringValue);
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB+specialParam+"_label",label);
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB+specialParam+"_value",stringValue);
                }
            }catch (Exception e){
                logger.info("ProDiagGuideServiceImpl-->proDiagGuide routeAB error",e);
            }
        }
        return specialParam;
    }

    public void demotionWarning(String userPin,String specialParam){
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PRE_DIAG_GUIDE_DEMOTION_WARNING,
                String.format("预问诊场景发生降级,请关注!! logId[%s], pin:[%s], 场景:[%s] ,", RxLogUtil.getCurrentLogid(),userPin,specialParam));
    }
}
