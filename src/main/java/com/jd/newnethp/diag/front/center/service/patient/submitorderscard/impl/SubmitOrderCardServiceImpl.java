package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl;

import IceInternal.Ex;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.CardLevelData;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentTemplateExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.template.CommonComponentAsyncExecuteTemplate;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.*;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 提单卡片信息处理实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class SubmitOrderCardServiceImpl implements SubmitOrderCardService {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    @Autowired
    private Map<String, GetCardInfoService> getCardInfoServiceMap;

    @Autowired
    private Map<String, CheckCardShowRuleService> checkCardShowRuleServiceMap;

    @Autowired
    private Map<String, FilterCardRuleService> filterCardRuleServiceMap;

    @Autowired
    private Map<String, AssembleCardDataService> assembleCardDataServiceMap;
    @Autowired
    private VegaService vegaService;

    /**
     * 前台公共线程池 taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource(name = "submitOrderCardInitDataAsyncExecuteTemplate")
    private CommonComponentAsyncExecuteTemplate submitOrderCardInitDataAsyncExecuteTemplate;

    @Resource
    private ExecutorService proDiagThreadPoolTaskExecutor;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public CardResultDTO getSubmitOrdersCardInfo(SubmitOrderCardParam submitOrdersCardParam, String cardScene) {

        log.info("SubmitOrderCardServiceImpl -> getSubmitOrdersCardInfo -> submitOrdersCardParam={}, cardScene={}", JsonUtil.toJSONString(submitOrdersCardParam), cardScene);
        String submitOrderCardConfig = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, DuccConstant.SUBMIT_ORDER_CARD_INFO_PREFIX + cardScene, "");
        if (StringUtils.isBlank(submitOrderCardConfig)) {
            return null;
        }
        log.info("SubmitOrderCardServiceImpl->getSubmitOrdersCardInfo|duccKey:{}, submitOrderCardConfig:{}", DuccConstant.SUBMIT_ORDER_CARD_INFO_PREFIX + cardScene, submitOrderCardConfig);

        Map<String, Object> cardConfigMap = JSON.parseObject(submitOrderCardConfig, Map.class);
        if (MapUtils.isEmpty(cardConfigMap) || Objects.isNull(cardConfigMap.get("cardList"))) {
            return null;
        }
        submitOrdersCardParam.setTenantType(StringUtil.isNotBlank(submitOrdersCardParam.getTenantType()) ? submitOrdersCardParam.getTenantType() : "JD8888");
        // 服务卡片排序处理
        List<SubmitOrderCardInfo> cardList = JSON.parseArray(cardConfigMap.get("cardList").toString(), SubmitOrderCardInfo.class);
        List<SubmitOrderCardInfo> sortedCardList = cardList.stream().sorted(Comparator.comparing(SubmitOrderCardInfo::getSort)).collect(Collectors.toList());
        Map<String,Object> paramMap = Maps.newHashMap();
        paramMap.put(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM,submitOrdersCardParam);
        paramMap.put(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_CONFIG,sortedCardList);
        // 带全局初始化配置的处理
        SubmitOrderCardInitDataContext context = SubmitOrderCardInitDataContext.builder()
                .userPin(submitOrdersCardParam.getUserPin())
                .scene(cardScene)
                .logId(MDC.get(SystemConstant.RX_LOGID))
                .nhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID))
                .paramMap(paramMap)
                .contextParam(Maps.newConcurrentMap())
                .businessModuleEnum(BusinessModuleEnum.SUBMIT_ORDER_CARD_INIT_DATA)
                .build();
        boolean newVersion = cardConfigMap.containsKey("initDataList");
        // 是否开启多线程
        Boolean openMultithreading = (Boolean) cardConfigMap.get("openMultithreading");
        if(newVersion){
            ComponentTemplateExecuteParam componentTemplateExecuteParam =
                    ComponentTemplateExecuteParam.builder()
                            .executeBeanGroups(JSON.parseObject(cardConfigMap.get("initDataList").toString(),new TypeReference<List<Set<BeanDependencyNode>>>(){}))
                            .componentBaseContext(context)
                            .build();
            submitOrderCardInitDataAsyncExecuteTemplate.executeByConfig(componentTemplateExecuteParam);
            log.info("SubmitOrderCardServiceImpl -> getSubmitOrdersCardInfo -> initDataContext:{}",JsonUtil.toJSONString(context.getContextParam()));
        }
        // 医生服务卡片
        List<DoctorServiceCard> cardInfoListResult = Lists.newArrayListWithCapacity(cardList.size());
        Map<Long, DoctorDiagDTO> doctorInfoMap = Maps.newHashMapWithExpectedSize(cardList.size());
        List<CompletableFuture<DoctorServiceCard>> futureList = Lists.newArrayList();
        for (SubmitOrderCardInfo cardConfigInfo : sortedCardList) {
            if(newVersion){
                if(Objects.equals(openMultithreading,Boolean.TRUE)){
                    log.info("提单卡组装卡片信息开启多线程");
                    CompletableFuture<DoctorServiceCard> completableFuture = CompletableFuture.supplyAsync(() -> {
                        MDC.put(SystemConstant.RX_LOGID, context.getLogId());
                        MDC.put(SystemConstant.NHP_TRACE_LOGID,MDC.get(SystemConstant.NHP_TRACE_LOGID));
                        return buildCardInfoListResultNewVersionMultithreading(submitOrdersCardParam,cardConfigInfo,context);
                    }, PfinderContext.executorServiceWrapper(proDiagThreadPoolTaskExecutor));
                    completableFuture.exceptionally((e)->{
                        log.info("SubmitOrderCardServiceImpl--> executeByConfig component error",e);
                        return null;
                    });
                    futureList.add(completableFuture);
                }else{
                    buildCardInfoListResultNewVersion(submitOrdersCardParam,cardInfoListResult,cardConfigInfo,context);
                }
            }else{
                buildCardInfoListResult(cardInfoListResult, cardConfigInfo, doctorInfoMap, submitOrdersCardParam);
            }
            // 下面这个逻辑如果用新的先做初始化的模式后面可以废弃掉
            if (cardConfigInfo.isRunEnd() && CollectionUtil.isNotEmpty(cardInfoListResult)) {
                break;
            }
        }
        // 开启多线程后的提单卡获取和重排序处理
        if(newVersion && Objects.equals(openMultithreading,Boolean.TRUE)){
            List<DoctorServiceCard> list = Lists.newArrayList();
            for (CompletableFuture<DoctorServiceCard> completableFuture : futureList){
                try{
                    DoctorServiceCard doctorServiceCard = completableFuture.get(1500, TimeUnit.MILLISECONDS);
                    if(Objects.nonNull(doctorServiceCard)){
                        list.add(doctorServiceCard);
                    }

                }catch (Throwable e){
                    log.error("getSubmitOrdersCardInfo--> futureMap.getError",e);
//                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRAGMENTATION_EXECUTE_ERROR,
//                            String.format("组件发生异常,请关注!! logId[%s], pin:[%s], 模块:[%s], 场景:[%s], 组件:[%s]", RxLogUtil.getCurrentLogid(),context.getUserPin(),
//                                    context.getBusinessModuleEnum().getBusinessModule(),context.getScene(),componentKey));
//                    if(e instanceof BusinessException){
//                        logger.error("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig businessError 执行异常",e);
//                        businessExceptionHandle(componentKey,param,(BusinessException)e);
//                    }else{
//                        logger.error("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig error 执行异常,pin:{},模块:{},场景:{},组件:{}",context.getUserPin(),context.getBusinessModuleEnum().getBusinessModule(),context.getScene(),componentKey,e);
//                        throwableHandle(componentKey,param,e);
//                    }
                }
            }
            if(CollectionUtils.isNotEmpty(list)){
                cardInfoListResult = list.stream().sorted(Comparator.comparing(DoctorServiceCard::getSort)).collect(Collectors.toList());
            }
        }
        log.info("SubmitOrderCardServiceImpl -> getSubmitOrdersCardInfo -> cardInfoListResult={}", JSON.toJSONString(cardInfoListResult));
        // 过滤规则
        List<DoctorServiceCard> filterResult = filterCardInfoList(cardConfigMap, cardInfoListResult);
        log.info("SubmitOrderCardServiceImpl -> getSubmitOrdersCardInfo -> filterResult={}", JSON.toJSONString(filterResult));
        // 老的流程
        if(!newVersion && CollectionUtil.isNotEmpty(filterResult)){
            // 过滤plus提单卡
            DoctorServiceCard doctorServiceCard = filterResult.stream().filter(f -> Objects.equals(f.getSceneCode(),"plus") || Objects.equals(f.getSceneCode(),"plusNightDiag")).findFirst().orElse(null);
            String integralExchangeStatus = null;
            // 如果当前有plus卡，将plus卡上的真假权益标记取出，这个标记就是用户plus服务包的真假标记
            if(Objects.nonNull(doctorServiceCard)){
                integralExchangeStatus = doctorServiceCard.getExtendsInfo().get("integralExchangeStatus");
            }
            // 如果plus提单卡有真假plus标记再做plus兑换卡片的打标记逻辑
            UserBeneficialDTO userBeneficialDTO = null;
            for(DoctorServiceCard d : filterResult){
                // 支持plus兑换的提单卡处理
                if(MapUtils.isNotEmpty(d.getExtendsInfo()) && Objects.equals(d.getExtendsInfo().get("suportPlusExchange"),"true")){
                    // 当支持plus兑换的卡组里有plus卡的时候直接用plus的标记
                    if(StringUtil.isNotBlank(integralExchangeStatus)){
                        d.getExtendsInfo().put("integralExchangeStatus",integralExchangeStatus);
                    }else{
                        // 当没有plus标记的时候需要重新查询下plus权益
                        if(Objects.isNull(userBeneficialDTO)){
                            try {
                                List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(submitOrdersCardParam.getUserPin());
                                userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
                            } catch (Exception e) {
                                log.error("SubmitOrderCardServiceImpl -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials error", e);
                            }
                        }
                        // 找到了plus具体权益
                        if(Objects.nonNull(userBeneficialDTO)){
                            Map<String, Object> extend = userBeneficialDTO.getExtend();
                            d.getExtendsInfo().put("integralExchangeStatus","1");
                            if(MapUtils.isNotEmpty(extend) && extend.containsKey("specialFlag") && Objects.equals("virtualRight",extend.get("specialFlag"))){
                                d.getExtendsInfo().put("integralExchangeStatus","2");
                            }
                        }
                    }
                }
            }
//            }
        }
        CardResultDTO showSkuResultDTO = new CardResultDTO();
        showSkuResultDTO.setUserPin(submitOrdersCardParam.getUserPin());
        showSkuResultDTO.setDoctorServiceCardList(filterResult);
        showSkuResultDTO.setCardStyle((Integer) cardConfigMap.get("cardStyle"));
        Object finalResult = CovertResultUtil.getFinalResult(cardConfigMap.get("cardExtendInfo"));
        if(Objects.nonNull(finalResult)){
            Map<String,Object> cardExtendInfo = (Map<String, Object>) finalResult;
            if(MapUtils.isNotEmpty(cardExtendInfo)){
                // 处理扩展信息
                dealCardExtendInfo(cardExtendInfo, submitOrdersCardParam,context);
                showSkuResultDTO.setCardExtendInfo(cardExtendInfo);
                // processList是用于代码执行的，不用返回给前端，返回前移除掉。
                cardExtendInfo.remove("processList");
            }
        }
        this.cardLevelProcess(cardConfigMap,showSkuResultDTO,cardScene,context);
        ConcurrentMap<String, Object> contextParam = context.getContextParam();
        contextParam.put(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM,submitOrdersCardParam);
        showSkuResultDTO.setContextParam(contextParam);
        this.processFastDiagNewUserCouponLabel(submitOrdersCardParam, showSkuResultDTO);
        return showSkuResultDTO;
    }

    /**
     * 处理极速新人券标签
     * @param submitOrdersCardParam
     * @param showSkuResultDTO
     */
    private void processFastDiagNewUserCouponLabel(SubmitOrderCardParam submitOrdersCardParam, CardResultDTO showSkuResultDTO) {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("submitOrdersCardParam", submitOrdersCardParam);
            param.put("showSkuResultDTO", showSkuResultDTO);
            vegaService.executeScript("SubmitOrderCardProcessFastDiagNewUserCouponLabelScript", param);
        } catch (Exception e) {
            log.error("SubmitOrderCardServiceImpl -> processFastDiagNewUserCouponLabel error", e);
            Profiler.businessAlarm("UmpCustom_SubmitOrderCard_ProcessFastDiagNewUserLabel_Error", String.format("预问诊服务卡片构建极速新人券标签异常！ logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
    }

    /**
     * 处理扩展信息
     * @param cardExtendInfo
     * @param submitOrdersCardParam
     */
    private void dealCardExtendInfo(Map<String,Object> cardExtendInfo, SubmitOrderCardParam submitOrdersCardParam,SubmitOrderCardInitDataContext context) {
        if(MapUtils.isNotEmpty(cardExtendInfo) && CollectionUtil.isNotEmpty((List) cardExtendInfo.get("processList"))){
            List<Map<String, Object>> processList = (List<Map<String, Object>>) cardExtendInfo.get("processList");
            for (Map<String, Object> processItem : processList) {
                String component = (String) processItem.get("processor");
                Map<String, Object> param = new HashMap<>();
                param.put("submitOrdersCardParam", submitOrdersCardParam);
                param.put("data", processItem.get("data"));
                param.put("context",context);
                Map<String, Object> res = (Map<String, Object>) vegaService.executeScript(component, param);
                if(MapUtils.isNotEmpty(res)){
                    res.forEach((k,v)->{
                        cardExtendInfo.put(k, v);
                    });
                }
            }
        }
    }

    /**
     * 层级处理
     * @param cardConfigMap
     * @param showSkuResultDTO
     */
    private void cardLevelProcess(Map<String, Object> cardConfigMap,CardResultDTO showSkuResultDTO,String cardScene,SubmitOrderCardInitDataContext context){
        Object cardLevelList = cardConfigMap.get("cardLevelList");
        List<DoctorServiceCard> doctorServiceCardList = showSkuResultDTO.getDoctorServiceCardList();
        if(Objects.isNull(cardLevelList) || CollectionUtils.isEmpty(doctorServiceCardList) || Objects.isNull(showSkuResultDTO.getCardStyle())){
            return;
        }
        List<CardLevelData> cardLevelDataList = JSON.parseArray(cardConfigMap.get("cardLevelList").toString(), CardLevelData.class);
        if(CollectionUtils.isEmpty(cardLevelDataList)){
            return;
        }
        // 先把卡片做成set
        Set<String> cardIdSet = doctorServiceCardList.stream().map(DoctorServiceCard::getCardId).collect(Collectors.toSet());
        log.info("SubmitOrderCardServiceImpl->cardLevelProcess, 卡片id集合:{}",JsonUtil.toJSONString(cardIdSet));
        // 层级从子节点到根节点 level3--level2--level1
        cardLevelDataList.sort((o1, o2) -> o2.getLevel().compareTo(o1.getLevel()));
        // 转map key--levelId,value 对象
        Map<String,CardLevelData> levelIdMap = cardLevelDataList.stream().collect(Collectors.toMap(CardLevelData::getLevelId, Function.identity()));
        for(CardLevelData cardLevelData : cardLevelDataList){
            List<String> cardIdList = cardLevelData.getCardIdList();
            List<String> levelIdList = cardLevelData.getSubLevel();
            if(CollectionUtils.isEmpty(cardIdList) && CollectionUtils.isEmpty(levelIdList)){
                levelIdMap.remove(cardLevelData.getLevelId());
                continue;
            }
            // 叶子节点,有卡片
            if(CollectionUtils.isNotEmpty(cardIdList)){
                // 卡片Id做交集
                Collection<String> intersection = CollectionUtils.intersection(cardIdSet, cardIdList);
                if(CollectionUtils.isEmpty(intersection)){
                    // map中删除
                    levelIdMap.remove(cardLevelData.getLevelId());
                }else{
                    // 卡片要保证顺序
                    List<String> sortCardIdList = Lists.newArrayList();
                    if(intersection.size() > 1){
                        Set<String> intersectionSet = Sets.newHashSet(intersection);
                        for(String cardId : cardIdList){
                            if(intersectionSet.contains(cardId)){
                                sortCardIdList.add(cardId);
                            }
                        }
                    }else{
                        sortCardIdList.addAll(intersection);
                    }
                    levelIdMap.get(cardLevelData.getLevelId()).setCardIdList(sortCardIdList);
                }
                continue;
            }
            // 获取子节点
            if(CollectionUtils.isNotEmpty(levelIdList)){
                // 层级节点id做交集
                Collection<String> intersection = CollectionUtils.intersection(levelIdMap.keySet(), levelIdList);
                if(CollectionUtils.isEmpty(intersection)){
                    // map中删除
                    levelIdMap.remove(cardLevelData.getLevelId());
                }else{
                    levelIdMap.get(cardLevelData.getLevelId()).setSubLevel(Lists.newArrayList(intersection));
                }
            }
        }
        log.info("SubmitOrderCardServiceImpl->cardLevelProcess, 最终层级关系:{}",JsonUtil.toJSONString(levelIdMap));
        if(MapUtils.isEmpty(levelIdMap)){
            log.error("SubmitOrderCardServiceImpl->cardLevelProcess,cardLevelEmpty,pin:{},cardScene:{}",showSkuResultDTO.getUserPin(),cardScene);
            // 自定义报警
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_CARD_LEVEL_EMPTY, String.format("预问诊卡片层级为空,请查看配置，pin:[%s],cardScene:[%s],logId:[%s]",showSkuResultDTO.getUserPin(),cardScene,MDC.get(SystemConstant.RX_LOGID)));
            return;
        }
        Collection<CardLevelData> values = levelIdMap.values();
        for(CardLevelData cardLevel : values){
            if(StringUtil.isNotBlank(cardLevel.getAssembleCardLevelData())){
                Map<String, Object> param = new HashMap<>();
                param.put("cardLevelData",cardLevel);
                param.put("context",context);
                vegaService.executeScript(cardLevel.getAssembleCardLevelData(), param);
            }
        }
        showSkuResultDTO.setCardLevelDataList(Lists.newArrayList(values));
    }

    /**
     * 构建服务卡集合结果集
     *
     * @param cardInfoListResult 服务卡片集合结果集容器
     * @param cardConfigInfo 服务卡片配置信息
     * @param context 服务卡片入参对象
     */
    private DoctorServiceCard buildCardInfoListResultNewVersionMultithreading(SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo,
                                         SubmitOrderCardInitDataContext context) {
        // 先做数据卡片校验
        if (!verifyShowNewVersion(submitOrdersCardParam,cardConfigInfo,context)) {
            return null;
        }
        log.info("SubmitOrderCardServiceImpl -> buildCardInfoListResultNewVersionMultithreading -> scene={}, ", cardConfigInfo.getScene());

        return buildCardInfoNewVersion(cardConfigInfo,context);

    }

    /**
     * 构建服务卡集合结果集
     *
     * @param cardInfoListResult 服务卡片集合结果集容器
     * @param cardConfigInfo 服务卡片配置信息
     * @param context 服务卡片入参对象
     */
    private void buildCardInfoListResultNewVersion(SubmitOrderCardParam submitOrdersCardParam,List<DoctorServiceCard> cardInfoListResult, SubmitOrderCardInfo cardConfigInfo,
                                                   SubmitOrderCardInitDataContext context) {
        // 先做数据卡片校验
        if (!verifyShowNewVersion(submitOrdersCardParam,cardConfigInfo,context)) {
            return;
        }
        log.info("SubmitOrderCardServiceImpl -> buildCardInfoListResultNewVersion -> scene={}, ", cardConfigInfo.getScene());

        DoctorServiceCard doctorServiceCard = buildCardInfoNewVersion(cardConfigInfo,context);
        if(Objects.isNull(doctorServiceCard)){
            return;
        }
        //6、组装最终卡片对象
        cardInfoListResult.add(doctorServiceCard);
    }

    /**
     * 构建服务卡集合结果集
     *
     * @param cardInfoListResult 服务卡片集合结果集容器
     * @param cardConfigInfo 服务卡片配置信息
     * @param doctorInfoMap 医生信息容器
     * @param submitOrdersCardParam 服务卡片入参对象
     */
    private void buildCardInfoListResult(List<DoctorServiceCard> cardInfoListResult, SubmitOrderCardInfo cardConfigInfo,
                                         Map<Long, DoctorDiagDTO> doctorInfoMap, SubmitOrderCardParam submitOrdersCardParam) {
        // 构建上下文数据
        SubmitOrderCardContext submitOrderCardContext = new SubmitOrderCardContext();
        submitOrderCardContext.setUserPin(submitOrdersCardParam.getUserPin());
        submitOrderCardContext.setSkuId(submitOrdersCardParam.getSkuId());
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        contextMap.put("originalParam",submitOrdersCardParam);
        submitOrderCardContext.setContextParam(contextMap);

        // 1、存入beneficialProvider
        if (Objects.nonNull(cardConfigInfo.getParam()) && Objects.nonNull(cardConfigInfo.getParam().get("beneficialProvider"))) {
            Integer beneficialProvider = Integer.parseInt(cardConfigInfo.getParam().get("beneficialProvider"));
            submitOrderCardContext.setBeneficialProvider(beneficialProvider);
        }

        // 2、查询医生信息
        DoctorDiagDTO doctorDiag = getDoctorDiag(doctorInfoMap, cardConfigInfo,submitOrderCardContext);
        if (Objects.isNull(doctorDiag)) {
            return;
        }
        submitOrderCardContext.put(SubmitOrderCardConstant.DOCTOR_ID, doctorDiag.getDoctorId());
        submitOrderCardContext.put(SubmitOrderCardConstant.DOCTOR_DIAG_DTO,doctorDiag);
        if(CollectionUtil.isNotEmpty(doctorDiag.getProfessionInfoList())){
            contextMap.put("doctorProfessionInfo",doctorDiag.getProfessionInfoList().get(0));
        }
        // 3、获取医生服务信息
        DoctorSKUDTO doctorSku = getDoctorSkuInfo(doctorDiag, cardConfigInfo,submitOrderCardContext);
        if (Objects.isNull(doctorSku)) {
            return;
        }

        // 4、获取要执行的查询实例保存进上下文
        List<String> skuGetServices = cardConfigInfo.getSkuGetService();
        if(CollectionUtils.isNotEmpty(skuGetServices)){
            skuGetServices.forEach(skuGetService -> {
                GetCardInfoService getCardInfoService = getCardInfoServiceMap.get(skuGetService);
                if (Objects.nonNull(getCardInfoService)) {
                    getCardInfoService.buildCardInfo(submitOrderCardContext, submitOrdersCardParam, cardConfigInfo);
                }else{
                    Map<String, Object> param = new HashMap<>();
                    param.put("cardConfigInfo", cardConfigInfo);
                    param.put("submitOrdersCardParam", submitOrdersCardParam);
                    param.put("submitOrderCardContext", submitOrderCardContext);
                    vegaService.executeScript(SubmitOrderCardConstant.FAAS_PREFIX+skuGetService, param);
                }
            });
        }
        log.info("SubmitOrderCardServiceImpl -> buildCardInfoListResult -> scene={}, submitOrderCardContext={}, ", cardConfigInfo.getScene(), JSON.toJSONString(submitOrderCardContext));

        // 5、校验是否展示
        if (!verifyShow(cardConfigInfo, doctorSku, doctorDiag, submitOrdersCardParam, submitOrderCardContext)) {
            return;
        }

        DoctorServiceCard doctorServiceCard = buildCardInfo(doctorDiag, doctorSku, cardConfigInfo, submitOrdersCardParam,submitOrderCardContext);
        if(Objects.isNull(doctorServiceCard)){
            return;
        }
        //6、组装最终卡片对象
        cardInfoListResult.add(doctorServiceCard);
    }

    /**
     * 过滤规则
     *
     * @param cardConfigMap 卡片配置信息
     * @param cardInfoList 卡片信息集合
     * @return 过滤后的卡片信息集合
     */
    private List<DoctorServiceCard> filterCardInfoList(Map<String, Object> cardConfigMap, List<DoctorServiceCard> cardInfoList) {

        Map<String, Object> filterCardRuleConfigMap = (Map<String, Object>) cardConfigMap.get("filterCardRule");
        log.info("SubmitOrderCardServiceImpl -> filterCardInfoList -> filterCardRuleConfigMap={}", JSON.toJSONString(filterCardRuleConfigMap));
        if (MapUtils.isEmpty(filterCardRuleConfigMap)) {
            return cardInfoList;
        }

        for (Map.Entry<String, Object> entry : filterCardRuleConfigMap.entrySet()) {
            FilterCardRuleService filterCardRuleService = filterCardRuleServiceMap.get(entry.getKey());
            if (Objects.nonNull(entry.getValue()) && Objects.nonNull(filterCardRuleService)) {
                Map<String, Object> filterCardRuleParamMap = JSON.parseObject(entry.getValue().toString(), Map.class);
                cardInfoList = filterCardRuleService.filterCardRule(filterCardRuleParamMap, cardInfoList);
            }
        }

        return cardInfoList;
    }

    /**
     * 组装最终卡片数据
     *
     *
     * @param cardConfigInfo 卡片配置信息
     * @return 组装的卡片信息
     */
    private DoctorServiceCard buildCardInfoNewVersion(
                                            SubmitOrderCardInfo cardConfigInfo,
                                            SubmitOrderCardInitDataContext context) {
        DoctorServiceCard showSkuInfoDTO = new DoctorServiceCard();
        showSkuInfoDTO.setScene(cardConfigInfo.getScene());
        showSkuInfoDTO.setSort(cardConfigInfo.getSort());
        if(Objects.nonNull(cardConfigInfo.getDoctorType())){
            DoctorDiagDTO doctorDiag = context.findContextVal("virtualDoctorType"+cardConfigInfo.getDoctorType(),DoctorDiagDTO.class);
            if(Objects.isNull(doctorDiag)){
                return null;
            }
            Map<String,DoctorSKUDTO> skuMap = context.findContextVal("virtualSkuMap"+cardConfigInfo.getDoctorType(),Map.class);
            if(MapUtils.isEmpty(skuMap)){
                return null;
            }
            DoctorSKUDTO doctorSku = skuMap.get(cardConfigInfo.getServiceType() + "_" + cardConfigInfo.getBusinessType() + "_" + cardConfigInfo.getSceneCode());
            if(Objects.isNull(doctorSku)){
                return null;
            }
            showSkuInfoDTO.setSkuId(doctorSku.getSkuId());
            showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic());
            showSkuInfoDTO.setServiceSwitch(cardConfigInfo.getServiceSwitch());
            showSkuInfoDTO.setDoctorId(doctorDiag.getDoctorId());
            showSkuInfoDTO.setPrice(doctorSku.getOriginPrice());
            showSkuInfoDTO.setOriginalPrice(doctorSku.getOriginPrice());
        }
//        if(Objects.nonNull(cardConfigInfo.getDoctorType()) &&
//                StringUtil.isNotBlank(cardConfigInfo.getExtraType()) &&
//                StringUtil.isNotBlank(cardConfigInfo.getSceneType())){
//            Map<String, FrontNethpPlatformDiagFeeDTO> extraMap = context.findContextVal("fastDiagExtraPriceMap",Map.class);
//            Map<String, FrontNethpDiscountDiagFeeDTO> discountMap = context.findContextVal("fastDiagDiscountPriceMap",Map.class);
//            if (MapUtils.isNotEmpty(extraMap) && MapUtils.isNotEmpty(discountMap)){
//                FrontNethpPlatformDiagFeeDTO extraPriceInfo = extraMap.get(cardConfigInfo.getExtraType());
//                FrontNethpDiscountDiagFeeDTO discountPriceInfo = discountMap.get(cardConfigInfo.getExtraType());
//                if(Objects.nonNull(extraPriceInfo) && Objects.nonNull(discountPriceInfo)){
//                    showSkuInfoDTO.setExtraPrice(extraPriceInfo.getPrice());
//                    showSkuInfoDTO.setDiscountPrice(discountPriceInfo.getPrice());
//                    BigDecimal price = showSkuInfoDTO.getPrice().add(extraPriceInfo.getPrice()).subtract(discountPriceInfo.getPrice());
//                    if(price.compareTo(BigDecimal.ZERO) < 0){
//                        showSkuInfoDTO.setPrice(BigDecimal.ZERO);
//                    }else{
//                        showSkuInfoDTO.setPrice(price);
//                    }
//                }
//            }
//        }
        showSkuInfoDTO.setActivityIdType(cardConfigInfo.getActivityIdType());
        showSkuInfoDTO.setServiceSwitch(cardConfigInfo.getServiceSwitch());
        showSkuInfoDTO.setInitialPrice(cardConfigInfo.getInitialPrice());
        showSkuInfoDTO.setDuration(cardConfigInfo.getDuration());
        showSkuInfoDTO.setSceneCode(cardConfigInfo.getSceneCode());
        showSkuInfoDTO.setTitle(cardConfigInfo.getTitle());
        showSkuInfoDTO.setSubtitle(cardConfigInfo.getSubtitle());
        showSkuInfoDTO.setThirdTitle(cardConfigInfo.getThirdTitle());
        showSkuInfoDTO.setSupportCoupon(cardConfigInfo.getSupportCoupon());
        showSkuInfoDTO.setAutoSelectCoupon(cardConfigInfo.getAutoSelectCoupon());
        showSkuInfoDTO.setRecommend(cardConfigInfo.getRecommend());
        showSkuInfoDTO.setDoctorType(cardConfigInfo.getDoctorType());
        showSkuInfoDTO.setShowNumber(cardConfigInfo.getShowNumber());
        showSkuInfoDTO.setSkuImage(cardConfigInfo.getSkuImage());
        showSkuInfoDTO.setRemainingNum(cardConfigInfo.getRemainingNum());
        showSkuInfoDTO.setDesc(cardConfigInfo.getDesc());
        showSkuInfoDTO.setCardId(cardConfigInfo.getCardId());
        showSkuInfoDTO.setExtendsInfo(cardConfigInfo.getExtendsInfo());
        showSkuInfoDTO.setCardUrl(cardConfigInfo.getCardUrl());
        showSkuInfoDTO.setOccupyCodeS(getOccupyCodeS(cardConfigInfo));
        showSkuInfoDTO.setExpId(cardConfigInfo.getExpId());
        showSkuInfoDTO.setBuriedStr(cardConfigInfo.getBuriedStr());
        showSkuInfoDTO.setCardLabel(cardConfigInfo.getCardLabel());
        showSkuInfoDTO.setSubtitleList(cardConfigInfo.getSubtitleList());
        showSkuInfoDTO.setFeeType(cardConfigInfo.getFeeType());
        showSkuInfoDTO.setExtraType(cardConfigInfo.getExtraType());
        showSkuInfoDTO.setSceneType(cardConfigInfo.getSceneType());
        showSkuInfoDTO.setCouponService(cardConfigInfo.getCouponService());
        showSkuInfoDTO.setExtendsDataInfo(cardConfigInfo.getExtendsDataInfo());
        if (StringUtil.isNotBlank(cardConfigInfo.getPromotionText())) {
            showSkuInfoDTO.setPromotionText(cardConfigInfo.getPromotionText());
        }
        showSkuInfoDTO.setCardName(cardConfigInfo.getCardName());
//        if (Objects.nonNull(submitOrderCardContext.getBeneficialProvider())) {
//            showSkuInfoDTO.setBeneficialProvider(submitOrderCardContext.getBeneficialProvider().toString());
//        }
//        if (Objects.nonNull(submitOrderCardContext.getUserBeneficialDetail())) {
//            showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getUserBeneficialDetail().getBeneficialId());
//            showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getUserBeneficialDetail().getTotalCount());
//            showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getUserBeneficialDetail().getResidueCount());
//        }
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
        if (Objects.nonNull(userBeneficialDTO)) {
            Boolean virtual = Boolean.FALSE;
            Map<String, Object> extend = userBeneficialDTO.getExtend();
            if (MapUtils.isNotEmpty(extend) && extend.containsKey("specialFlag") && Objects.equals("virtualRight", extend.get("specialFlag"))) {
                virtual = Boolean.TRUE;
            }
            // 如果是plus卡片直接翻入对应的权益信息
            if(Objects.equals(showSkuInfoDTO.getSceneCode(),"plus") || Objects.equals(showSkuInfoDTO.getSceneCode(),"plusNightDiag")){
                Map<String, String> extendsInfo = showSkuInfoDTO.getExtendsInfo();
                if(MapUtils.isEmpty(extendsInfo)){
                    extendsInfo = Maps.newHashMap();
                }
                extendsInfo.put("integralExchangeStatus",virtual ? "2" : "1");
                showSkuInfoDTO.setBeneficialId(userBeneficialDTO.getBeneficialId());
                showSkuInfoDTO.setRightsTotalNum(userBeneficialDTO.getTotalCount());
                showSkuInfoDTO.setRightsResidueNum(userBeneficialDTO.getResidueCount());
                showSkuInfoDTO.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider().toString());
                showSkuInfoDTO.setExtendsInfo(extendsInfo);
            }
            Map<String, String> extendsInfo = showSkuInfoDTO.getExtendsInfo();
            if(MapUtils.isNotEmpty(extendsInfo)){
                // 支持plus兑换的提单卡 加是否虚拟的标记
                if(Objects.equals(extendsInfo.get("suportPlusExchange"),"true")){
                    extendsInfo.put("integralExchangeStatus",virtual ? "2" : "1");
                }
            }
            Map<String, Object> extendsDataInfo = showSkuInfoDTO.getExtendsDataInfo();
            if(MapUtils.isNotEmpty(extendsDataInfo)){
                // 支持plus兑换的提单卡 加是否虚拟的标记
                if(Objects.equals(extendsDataInfo.get("suportPlusExchange"),"true")){
                    extendsDataInfo.put("integralExchangeStatus",virtual ? "2" : "1");
                }
            }
        }
//        if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial())) {
//            showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getFamilyServiceCardBeneficial().getBeneficialId());
//            showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getTotalCount());
//            showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getResidueCount());
//            if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle())){
//                showSkuInfoDTO.setTitle(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle());
//            }
//        }
        List<String> assembleCardServiceList = cardConfigInfo.getAssembleCardDataServiceList();
        if(CollectionUtil.isEmpty(assembleCardServiceList)){
            return showSkuInfoDTO;
        }
        for(String assembleCardService : assembleCardServiceList){
            Map<String, Object> param = new HashMap<>();
            param.put("cardConfigInfo",cardConfigInfo);
            param.put("context",context);
            param.put("showSkuInfoDTO",showSkuInfoDTO);
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("param", context.getParamMap());
            monitorParams.put("componentName",assembleCardService);
            long startTime = System.currentTimeMillis();
            try{
                showSkuInfoDTO = (DoctorServiceCard) vegaService.executeScript(assembleCardService, param);
                monitorParams.put("result",showSkuInfoDTO);
                monitorParams.put("runTime",System.currentTimeMillis()-startTime);
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("SubmitOrderCardServiceImpl.buildCardInfoNewVersion")
                        .businessData(monitorParams)
                        .diagId(context.getScene())
                        .orderId(context.getScene())
                        .traceId(TraceUtils.getTraceId())
                        .userPin(context.getUserPin())
                        .businessQuota("提单卡卡片内组件出入参").level("1").build());
            }catch (Exception e){
                log.error("SubmitOrderCardServiceImpl.buildCardInfoNewVersion-->error",e);
                monitorParams.put("runTime",System.currentTimeMillis()-startTime);
                monitorParams.put("errorMsg",e.getMessage());
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("SubmitOrderCardServiceImpl.buildCardInfoNewVersion")
                        .businessData(monitorParams)
                        .diagId(context.getScene())
                        .orderId(context.getScene())
                        .traceId(TraceUtils.getTraceId())
                        .userPin(context.getUserPin())
                        .businessQuota("提单卡卡片内组件异常").level("1").build());
                return null;
            }
        }
        return showSkuInfoDTO;
    }

    /**
     * 组装最终卡片数据
     *
     *
     * @param doctorDiag
     * @param doctorSku 医生信息
     * @param cardConfigInfo 卡片配置信息
     * @param submitOrderCardContext 提单卡片上下文容器
     * @return 组装的卡片信息
     */
    private DoctorServiceCard buildCardInfo(DoctorDiagDTO doctorDiag, DoctorSKUDTO doctorSku,
                                            SubmitOrderCardInfo cardConfigInfo,
                                            SubmitOrderCardParam submitOrdersCardParam,
                                            SubmitOrderCardContext submitOrderCardContext) {
        DoctorServiceCard showSkuInfoDTO = null;
        String assembleCardService = cardConfigInfo.getAssembleCardDataService();
        if(StringUtil.isNotBlank(assembleCardService)){
            AssembleCardDataService ruleService = assembleCardDataServiceMap.get(assembleCardService);
            if (Objects.isNull(ruleService)) {
                // 本地组件找不到，可能是vega组件，调用vega
                Map<String, Object> param = new HashMap<>();
                param.put("cardConfigInfo", cardConfigInfo);
                param.put("doctorSku", doctorSku);
                param.put("doctorDiag", doctorDiag);
                param.put("submitOrdersCardParam", submitOrdersCardParam);
                param.put("submitOrderCardContext", submitOrderCardContext);
                showSkuInfoDTO = (DoctorServiceCard) vegaService.executeScript(SubmitOrderCardConstant.FAAS_PREFIX+assembleCardService, param);
                return showSkuInfoDTO;
            } else {
                showSkuInfoDTO = ruleService.assemble(cardConfigInfo,doctorSku,doctorDiag,submitOrdersCardParam,submitOrderCardContext);
                return showSkuInfoDTO;
            }
        }
        if (StringUtil.isNotEmpty(cardConfigInfo.getCardJslt())){
            Map map = new HashMap();
            map.put("doctorDiag",doctorDiag);
            map.put("doctorSku",doctorSku);
            map.put("cardConfigInfo",cardConfigInfo);
            map.put("submitOrderCardContext",submitOrderCardContext);
            log.info("SubmitOrderCardServiceImpl -> buildCardInfo -> scene={}, map={}, ", cardConfigInfo.getScene(), JsonUtil.toJSONStringWithDateFormat(map,false));
            String s = JSLTUtil.jsonAdapt(cardConfigInfo.getCardJslt(), cardConfigInfo.getCardJslt(), JsonUtil.toJSONStringWithDateFormat(map,false));
            showSkuInfoDTO = JsonUtil.parseObject(s, DoctorServiceCard.class);
        }else {
            showSkuInfoDTO = new DoctorServiceCard();
            showSkuInfoDTO.setScene(cardConfigInfo.getScene());
            showSkuInfoDTO.setSkuId(doctorSku.getSkuId());
            showSkuInfoDTO.setDoctorId(doctorDiag.getDoctorId());
            showSkuInfoDTO.setActivityIdType(cardConfigInfo.getActivityIdType());
            showSkuInfoDTO.setDoctorHeadPic(doctorDiag.getDoctorHeadPic());
            showSkuInfoDTO.setServiceSwitch(cardConfigInfo.getServiceSwitch());
            showSkuInfoDTO.setPrice(doctorSku.getOriginPrice());
            showSkuInfoDTO.setInitialPrice(cardConfigInfo.getInitialPrice());
            showSkuInfoDTO.setDuration(cardConfigInfo.getDuration());
            showSkuInfoDTO.setSceneCode(cardConfigInfo.getSceneCode());
            showSkuInfoDTO.setTitle(cardConfigInfo.getTitle());
            showSkuInfoDTO.setSubtitle(cardConfigInfo.getSubtitle());
            showSkuInfoDTO.setThirdTitle(cardConfigInfo.getThirdTitle());
            showSkuInfoDTO.setSupportCoupon(cardConfigInfo.getSupportCoupon());
            showSkuInfoDTO.setAutoSelectCoupon(cardConfigInfo.getAutoSelectCoupon());
            showSkuInfoDTO.setRecommend(cardConfigInfo.getRecommend());
            showSkuInfoDTO.setDoctorType(cardConfigInfo.getDoctorType());
            showSkuInfoDTO.setShowNumber(cardConfigInfo.getShowNumber());
            showSkuInfoDTO.setSkuImage(cardConfigInfo.getSkuImage());
            showSkuInfoDTO.setRemainingNum(cardConfigInfo.getRemainingNum());
            showSkuInfoDTO.setDesc(cardConfigInfo.getDesc());
            showSkuInfoDTO.setCardId(cardConfigInfo.getCardId());
            showSkuInfoDTO.setExtendsInfo(cardConfigInfo.getExtendsInfo());
            showSkuInfoDTO.setCardUrl(cardConfigInfo.getCardUrl());
            showSkuInfoDTO.setOccupyCodeS(getOccupyCodeS(cardConfigInfo));
            showSkuInfoDTO.setExpId(cardConfigInfo.getExpId());
            showSkuInfoDTO.setBuriedStr(cardConfigInfo.getBuriedStr());
            showSkuInfoDTO.setCardLabel(cardConfigInfo.getCardLabel());
            showSkuInfoDTO.setSubtitleList(cardConfigInfo.getSubtitleList());
            if (StringUtil.isNotBlank(cardConfigInfo.getPromotionText())) {
                showSkuInfoDTO.setPromotionText(cardConfigInfo.getPromotionText());
            }
            if (Objects.nonNull(submitOrderCardContext.getBeneficialProvider())) {
                showSkuInfoDTO.setBeneficialProvider(submitOrderCardContext.getBeneficialProvider().toString());
            }
            if (Objects.nonNull(submitOrderCardContext.getUserBeneficialDetail())) {
                showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getUserBeneficialDetail().getBeneficialId());
                showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getUserBeneficialDetail().getTotalCount());
                showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getUserBeneficialDetail().getResidueCount());
            }
            if (Objects.nonNull(submitOrderCardContext.getPlusUserBeneficial())) {
                UserBeneficialDTO plusUserBeneficial = submitOrderCardContext.getPlusUserBeneficial();
                showSkuInfoDTO.setBeneficialId(plusUserBeneficial.getBeneficialId());
                showSkuInfoDTO.setRightsTotalNum(plusUserBeneficial.getTotalCount());
                showSkuInfoDTO.setRightsResidueNum(plusUserBeneficial.getResidueCount());
                Map<String, Object> extend = plusUserBeneficial.getExtend();
                Map<String, String> extendsInfo = showSkuInfoDTO.getExtendsInfo();
                if(MapUtils.isEmpty(extendsInfo)){
                    extendsInfo = Maps.newHashMap();
                }
                showSkuInfoDTO.setExtendsInfo(extendsInfo);
                extendsInfo.put("integralExchangeStatus","1");
                if(MapUtils.isNotEmpty(extend) && extend.containsKey("specialFlag") && Objects.equals("virtualRight",extend.get("specialFlag"))){
                    extendsInfo.put("integralExchangeStatus","2");
                }
            }
            if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial())) {
                showSkuInfoDTO.setBeneficialId(submitOrderCardContext.getFamilyServiceCardBeneficial().getBeneficialId());
                showSkuInfoDTO.setRightsTotalNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getTotalCount());
                showSkuInfoDTO.setRightsResidueNum(submitOrderCardContext.getFamilyServiceCardBeneficial().getResidueCount());
                if (Objects.nonNull(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle())){
                    showSkuInfoDTO.setTitle(submitOrderCardContext.getFamilyServiceCardBeneficial().getDiagCardTitle());
                }
            }
            showSkuInfoDTO.setCardName(cardConfigInfo.getCardName());
        }
        return showSkuInfoDTO;
    }

    private List<String> getOccupyCodeS(SubmitOrderCardInfo cardConfigInfo){
        Map<String, String> param = cardConfigInfo.getParam();
        if(MapUtils.isEmpty(param)){
            return null;
        }
        String epidemicChannel = param.get("epidemicChannel");
        if(StringUtil.isBlank(epidemicChannel)){
            return null;
        }
        List<String> codes = Lists.newArrayList();
        String allCode = param.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_ALL);
        if(StringUtil.isNotBlank(allCode)){
            codes.add(allCode);
        }
        String pinCode = param.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_PIN);
        if(StringUtil.isNotBlank(pinCode)){
            codes.add(pinCode);
        }
        if(CollectionUtil.isNotEmpty(codes)){
            return codes;
        }else{
            return null;
        }
    }

    /**
     * 校验显示
     *
     * @param cardConfigInfo 卡片配置信息
     * @return 是否显示
     */
    private boolean verifyShowNewVersion(SubmitOrderCardParam submitOrdersCardParam,SubmitOrderCardInfo cardConfigInfo, SubmitOrderCardInitDataContext context) {
        boolean result = true;
        if (CollectionUtils.isNotEmpty(cardConfigInfo.getCheckRule())) {
            List<String> checkRuleList = cardConfigInfo.getCheckRule();
            for (String checkRule : checkRuleList) {
                // 本地组件找不到，可能是vega组件，调用vega
                Map<String, Object> param = new HashMap<>();
                param.put("submitOrdersCardParam",submitOrdersCardParam);
                param.put("cardConfigInfo", cardConfigInfo);
                param.put("context", context);
                Boolean checked = (Boolean) vegaService.executeScript(checkRule, param);
                log.info("SubmitPageSkuServiceImpl-->getShowSkuResult,vega,verify,cardId:{}, checkRule={}, checked:{}", cardConfigInfo.getCardId(), checkRule, checked);
                if (!checked) {
                    result = false;
                    break;
                }
            }
        }
        if (result && (StringUtils.isNotBlank(cardConfigInfo.getCheckRuleEl()))) {
            try {
                result = (Boolean) AviatorEvaluator.execute(cardConfigInfo.getCheckRuleEl(), context.getContextParam(), true);
            } catch (Throwable e) {
                log.error("SubmitOrderCardServiceImpl->verifyShow,e", e);
                result= false;
            }
            log.info("SubmitOrderCardServiceImpl -> verifyShow -> getCheckRuleEl={}, result={}", cardConfigInfo.getCheckRuleEl(), result);
        }
        return result;
    }

    /**
     * 校验显示
     *
     * @param cardConfigInfo 卡片配置信息
     * @return 是否显示
     */
    private boolean verifyShow(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        boolean result = true;
        if (CollectionUtils.isNotEmpty(cardConfigInfo.getCheckRule())) {
            List<String> checkRuleList = cardConfigInfo.getCheckRule();
            for (String checkRule : checkRuleList) {
                CheckCardShowRuleService ruleService = checkCardShowRuleServiceMap.get(checkRule);
                if (Objects.isNull(ruleService)) {
                    // 本地组件找不到，可能是vega组件，调用vega
                    Map<String, Object> param = new HashMap<>();
                    param.put("cardConfigInfo", cardConfigInfo);
                    param.put("doctorSku", doctorSku);
                    param.put("doctorDiag", doctorDiag);
                    param.put("submitOrdersCardParam", submitOrdersCardParam);
                    param.put("submitOrderCardContext", submitOrderCardContext);
                    Boolean checked = (Boolean) vegaService.executeScript(checkRule, param);
                    log.info("SubmitPageSkuServiceImpl-->getShowSkuResult,vega,verify,cardId:{}, checkRule={}, checked:{}", cardConfigInfo.getCardId(), checkRule, checked);
                    if (!checked) {
                        result = false;
                        break;
                    }
                } else if (!ruleService.runCheck(cardConfigInfo, doctorSku, doctorDiag, submitOrdersCardParam,submitOrderCardContext)) {
                    log.info("SubmitPageSkuServiceImpl-->getShowSkuResult verify checkRule={}  return false", checkRule);
                    result = false;
                    // 有一个false就全false
                    break;
                }
            }
        }

        if (result && (StringUtils.isNotBlank(cardConfigInfo.getCheckRuleEl()) || StringUtils.isNotBlank(cardConfigInfo.getCheckRuleElV2()))) {
            try {
                String contextParamData = JsonUtil.toJSONStringWithDateFormat(submitOrderCardContext);
                if(StringUtils.isNotBlank(cardConfigInfo.getCheckRuleElV2())){
                    result = (Boolean) AviatorEvaluator.execute(cardConfigInfo.getCheckRuleElV2(), JsonUtil.parseObject(contextParamData), true);
                } else {
                    result = ParseParamterUtil.elExpressHandle(cardConfigInfo.getCheckRuleEl(), contextParamData);
                }
            } catch (Throwable e) {
                log.error("SubmitOrderCardServiceImpl->verifyShow,e", e);
                result= false;
            }
            log.info("SubmitOrderCardServiceImpl -> verifyShow -> getCheckRuleEl={}, result={}", cardConfigInfo.getCheckRuleEl(), result);
        }

        return result;
    }

    /**
     * 获取医生服务信息
     *
     * @param doctorDiag 医生信息
     * @param cardConfigInfo 提单卡片配置信息
     * @param submitOrderCardContext
     * @return 医生服务信息
     */
    private DoctorSKUDTO getDoctorSkuInfo(DoctorDiagDTO doctorDiag, SubmitOrderCardInfo cardConfigInfo, SubmitOrderCardContext submitOrderCardContext) {

        if (Objects.isNull(doctorDiag) || CollectionUtils.isEmpty(doctorDiag.getSkus())) {
            return null;
        }

        List<DoctorSKUDTO> skus = null;
        if (Objects.nonNull(cardConfigInfo.getSceneCode())
                && Objects.nonNull(cardConfigInfo.getServiceType())
                && Objects.nonNull(cardConfigInfo.getBusinessType())) {
            skus = doctorDiag.getSkus().stream().filter(sku -> cardConfigInfo.getServiceType().equals(sku.getServiceTypeId())
                    && cardConfigInfo.getBusinessType().equals(sku.getBusinessType())
                    && cardConfigInfo.getSceneCode().equals(sku.getSceneCode())).collect(Collectors.toList());
        } else if (Objects.nonNull(cardConfigInfo.getSceneCode())){
            // 过滤只要图文并且符合场景的
            skus = doctorDiag.getSkus().stream().filter(sku -> ServiceTypeEnum.fromId(sku.getServiceTypeId()) == ServiceTypeEnum.IMAGE_TEXT
                    && cardConfigInfo.getSceneCode().equals(sku.getSceneCode())).collect(Collectors.toList());
        } else if (Objects.nonNull(submitOrderCardContext.getSkuId())){
            skus = doctorDiag.getSkus().stream().filter(sku -> submitOrderCardContext.getSkuId().equals(sku.getSkuId())).collect(Collectors.toList());
        }

        DoctorSKUDTO doctorSKUDTO = CollectionUtils.isNotEmpty(skus) ? skus.get(0) : null;
        submitOrderCardContext.put(SubmitOrderCardConstant.DOCTOR_SKU_DTO, doctorSKUDTO);

        log.info("SubmitOrderCardServiceImpl->getDoctorSkuInfo->serviceType:{}, businessType:{}, sceneCode:{}, doctorSKUDTO:{}, doctorDiag:{}",
                cardConfigInfo.getServiceType(), cardConfigInfo.getBusinessType(), cardConfigInfo.getSceneCode(), JsonUtil.toJSONString(doctorSKUDTO), Objects.nonNull(doctorSKUDTO) ? "不打印" : JsonUtil.toJSONString(doctorDiag));
        return doctorSKUDTO;

    }

    /**
     * 获取医生信息
     *
     * @param doctorMap 医生信息容器
     * @param cardConfigInfo 提单卡片配置信息
     * @param submitOrderCardContext
     * @return 医生信息
     */
    private DoctorDiagDTO getDoctorDiag(Map<Long, DoctorDiagDTO> doctorMap, SubmitOrderCardInfo cardConfigInfo, SubmitOrderCardContext submitOrderCardContext) {
        DoctorDiagDTO doctorDiag = null;
        if (Objects.nonNull(cardConfigInfo.getDoctorType())) {
            doctorDiag = doctorMap.get(cardConfigInfo.getDoctorType());
            if (Objects.isNull(doctorDiag)) {
                doctorDiag = doctorInfoForSearchExportServiceRpc.getVirtualDoctor(cardConfigInfo.getDoctorType());
                doctorMap.put(cardConfigInfo.getDoctorType().longValue(), doctorDiag);
            }
        }
        if (Objects.nonNull(submitOrderCardContext.getSkuId())) {
            doctorDiag = doctorMap.get(submitOrderCardContext.getSkuId());
            if (Objects.isNull(doctorDiag)) {
                DoctorAllInfo doctorAllInfo = doctorBaseInfoService.getDoctorBySkuId(submitOrderCardContext.getSkuId());
                if (doctorAllInfo != null){
                    doctorDiag = doctorAllInfo.getDoctorDiagDTO();
                    doctorMap.put(submitOrderCardContext.getSkuId(), doctorDiag);
                }
            }
        }
        log.info("SubmitOrderCardServiceImpl->getDoctorDiag|doctorType:{}, skuId:{}, doctorDiag:{}",
                cardConfigInfo.getDoctorType(),submitOrderCardContext.getSkuId(), JsonUtil.toJSONString(doctorDiag));
//        log.info("getDoctorDiag doctorDiag={}",JsonUtil.toJSONString(doctorDiag));
        return doctorDiag;
    }
}
