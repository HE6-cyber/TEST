package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.MatchingMapInfo;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.GreetingList;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dispatch.CommonComponentBusinessDispatch;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessResult;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideRoute;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideService;
import com.jd.newnethp.diag.front.center.service.prediagguide.config.PreDiagGuideConfigPretreatment;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.DrugCommodityInfoInnerData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ProDiagGuideServiceImpl implements ProDiagGuideService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());


    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Autowired
    private ABTestService abTestService;

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    @Autowired
    private OrderListService orderListService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ProDiagGuideUtils proDiagGuideUtils;

    @Resource
    private CommonComponentBusinessDispatch preDiagGuideBusinessDispatchImpl;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private PreDiagGuideConfigPretreatment preDiagGuideConfigPretreatment;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public ProDiagGuideResultDTO proDiagGuide(ProDiagGuideParamDTO proDiagGuideParamDTO) {
        Map<String,Object> pageParamMap = proDiagGuideParamDTO.getParamMap();
        if(Objects.isNull(pageParamMap)){
            pageParamMap = Maps.newHashMap();
        }
        // 解决前端url带channel参数为字符串异常的问题
        if (proDiagGuideParamDTO != null && proDiagGuideParamDTO.getChannel() != null){
            pageParamMap.put(ProDiagGuideConstant.CHANNEL,proDiagGuideParamDTO.getChannel());
        }

        // 获取预问诊导诊语配置
        BusinessConfig config = proDiagConfigurable.getGuideCore();

        // 获取导诊语业务关键参数key集合 路由匹配参数 paramRoute.matching
        List<String> list = config.getList(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_MATCHING);

        //加强路由匹配参数 paramRoute.matchingMap
        List<JSONObject> matchingMapInfos = config.getList(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_MATCHING_MAP);

        Map<String,MatchingMapInfo> matchingMapInfoMap = null;
        if(CollectionUtil.isNotEmpty(matchingMapInfos)){
            List<MatchingMapInfo> mapInfoList = JsonUtil.parseObject(JsonUtil.toJSONString(matchingMapInfos),new TypeReference<List<MatchingMapInfo>>(){});
            //数据转换 mainKey为key  MatchingMapInfo为value
            matchingMapInfoMap = mapInfoList.stream().collect(Collectors.toMap(MatchingMapInfo::getMainKey,a->a,(k1,k2)->k1));
        }

        ProDiagGuideRoute proDiagGuideRoute = null;
        StringBuilder specialParam = null;
        //ab 路由 paramRoute.routeAB  目前都为空
        JSONObject routeAB = config.getJsonConfig(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_ROUTE_AB);

        //路由匹配参数  目前只配了  一个4
        List<String> inquiryGuideScene = config.getList(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE);

        //获取页面路由  目前只有待接诊页有此配置
        String route = this.getPageRoute(proDiagGuideParamDTO,config);
        ProDiagGuideContext proDiagGuideContext = getProDiagGuideContext(proDiagGuideParamDTO,config);
        boolean openNew = false;
        try{

            if(StringUtil.isNotBlank(route)){
                specialParam = new StringBuilder(route);
                specialParam = proDiagGuideUtils.specialParamRouteAB(specialParam,routeAB,proDiagGuideContext);
                String routeBean = config.getString(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_ROUTE+"."+specialParam.toString());
                proDiagGuideRoute = SpringContextHolder.getBean(routeBean);
            }else{
                // 有特殊标记
                if(pageParamMap.containsKey(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE) &&
                        CollectionUtil.isNotEmpty(inquiryGuideScene) &&
                        inquiryGuideScene.contains(pageParamMap.get(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE).toString())){
                    int scene = Integer.parseInt(pageParamMap.get(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE).toString());
                    if(scene >=42){
                        openNew = true;
                    }
                    specialParam = new StringBuilder(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE).
                            append(pageParamMap.get(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE));
                    specialParam = proDiagGuideUtils.specialParamRouteAB(specialParam,routeAB,proDiagGuideContext);
                    // 这里不需要路由bean了
                    if(!openNew){
                        // 具体导诊语处理逻辑--路由
                        String routeBean = config.getString(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_ROUTE+"."+specialParam.toString());
                        proDiagGuideRoute = SpringContextHolder.getBean(routeBean);
                    }
                }else{
                    // 无特殊标记--老逻辑
                    specialParam = this.getOldRouteSpecialParam(list,pageParamMap,matchingMapInfoMap);
                    // ab处理
                    specialParam = proDiagGuideUtils.specialParamRouteAB(specialParam,routeAB,proDiagGuideContext);
                    String routeBean = config.getString(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_ROUTE+"."+specialParam.toString());
                    proDiagGuideRoute = SpringContextHolder.getBean(routeBean);
                }
            }
        }catch (Exception e){
            logger.info("ProDiagGuideServiceImpl-->proDiagGuide proDiagGuideRoute and specialParam get error {}",JsonUtil.toJSONString(pageParamMap),e);
            specialParam = new StringBuilder(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
        }
        // 获取不到将走默认逻辑
        if(proDiagGuideRoute == null && !openNew){
            // 默认导诊语处理逻辑
            proDiagGuideRoute = SpringContextHolder.getBean(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
        }

        Map paramMonitor = Maps.newHashMap();
        paramMonitor.put("scene",specialParam);
        paramMonitor.put("param",proDiagGuideParamDTO.getParamMap());
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.PRE_DIAG_GUIDE+"_"+specialParam);
        try{
            boolean preDiagSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.PRE_DIAG_SWITCH+specialParam, StringUtil.isBlank(proDiagGuideParamDTO.getUserPin()) ? "null-pin" : proDiagGuideParamDTO.getUserPin(), false);
            if(preDiagSwitch || openNew){
                String specialParamStr = specialParam.toString();
                try{

                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,specialParam:{}",specialParamStr);
                    BusinessResult result = preDiagGuideBusinessDispatchImpl.businessDispatchExecute(
                            BusinessParam.builder()
                                    .paramMap(proDiagGuideParamDTO.getParamMap())
                                    .contextParam(buildContextMap(proDiagGuideContext))
                                    .userPin(proDiagGuideParamDTO.getUserPin()).scene(specialParamStr).build());
                    paramMonitor.put("result",result);
                    Long monitorStartTime = System.currentTimeMillis();
                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,try monitor start.");
                    monitor.infoBusiness(BusiTagMonitor.builder()
                            .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                            .businessData(paramMonitor)
                            .level("2")
                            .userPin(proDiagGuideParamDTO.getUserPin())
                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_GUIDE_PARAM_MONITOR)
                            .build());
                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,try monitor end:{}", (System.currentTimeMillis()-monitorStartTime));
                    return (ProDiagGuideResultDTO) result.getResult().get("preDiagResult");
                }catch (Throwable e){
                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,发生异常,specialParam:{}",specialParamStr,e);
                    PreDiagGuideConfigPretreatment.PreDiagSceneDemotionConfig demotionConfig = preDiagGuideConfigPretreatment.getDemotionConfig(specialParamStr);
                    Map data = Maps.newHashMap();
                    data.put("sourceScene",specialParamStr);
                    data.put("demotionScene",demotionConfig.getFinalDemotionScene());
                    data.put("errorMsg",e.getMessage());
                    data.put("process","new");
                    data.put("throw",false);
                    if(demotionConfig.getIsAlarmWarning()){
                        demotionWarning(proDiagGuideParamDTO.getUserPin(),specialParamStr);
                    }
                    if(demotionConfig.getIsThrowError()){
                        logger.error("ProDiagGuideServiceImpl-->proDiagGuide,demotion cause error", e);
                        UmpUtil.getInstance().error(callerInfo);
                        data.put("throw",true);
                        monitor.infoBusiness(BusiTagMonitor.builder()
                                .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                                .businessData(paramMonitor)
                                .level("2")
                                .userPin(proDiagGuideParamDTO.getUserPin())
                                .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_GUIDE_PARAM_MONITOR)
                                .build());
                        monitor.infoBusiness(BusiTagMonitor.builder()
                                .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                                .businessData(data)
                                .level("2")
                                .userPin(proDiagGuideParamDTO.getUserPin())
                                .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                                .build());
                        throw e;
                    }
                    monitor.infoBusiness(BusiTagMonitor.builder()
                            .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                            .businessData(data)
                            .level("2")
                            .userPin(proDiagGuideParamDTO.getUserPin())
                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_SCENE_DEMOTION)
                            .build());

                    BusinessResult result = preDiagGuideBusinessDispatchImpl.businessDispatchExecute(
                            BusinessParam.builder()
                                    .paramMap(proDiagGuideParamDTO.getParamMap())
                                    .userPin(proDiagGuideParamDTO.getUserPin()).scene(demotionConfig.getFinalDemotionScene()).build());

                    ProDiagGuideResultDTO proDiagGuideResultDTO = (ProDiagGuideResultDTO) result.getResult().get("preDiagResult");
                    proDiagGuideResultDTO.setDemotionFlag(1);
                    proDiagGuideResultDTO.setInquiryGuideScene(demotionConfig.getFinalDemotionScene());
                    paramMonitor.put("result",result);
                    Long monitorStartTime = System.currentTimeMillis();
                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,cache monitor start.");
                    monitor.infoBusiness(BusiTagMonitor.builder()
                            .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                            .businessData(paramMonitor)
                            .level("2")
                            .userPin(proDiagGuideParamDTO.getUserPin())
                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_GUIDE_PARAM_MONITOR)
                            .build());
                    logger.info("ProDiagGuideServiceImpl-->proDiagGuide 预问诊新流程,cache monitor end:{}", (System.currentTimeMillis()-monitorStartTime));
                    return proDiagGuideResultDTO;
                }
            }
            logger.info("ProDiagGuideServiceImpl-->proDiagGuide specialParam:{},", specialParam);
            List<String> notCheckPinSpecialList = config.getList(ProDiagGuideConstant.PARAM_ROUTE_NOT_CHECK_PIN);
            if(CollectionUtil.isEmpty(notCheckPinSpecialList) || !notCheckPinSpecialList.contains(specialParam.toString())){
                if(StringUtil.isBlank(proDiagGuideParamDTO.getUserPin())){
                    throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
                }
            }
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,specialParam.toString());
            // 获取导诊语结果
            ProDiagGuideResultDTO proDiagGuideResultDTO = proDiagGuideRoute.screening(proDiagGuideContext);
            this.setGreetingMap(proDiagGuideResultDTO);
            proDiagGuideResultDTO.setPatientInfoListItemDTOList(proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST,List.class));
            paramMonitor.put("result",proDiagGuideResultDTO);
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("ProDiagGuideServiceImpl.proDiagGuide")
                    .businessData(paramMonitor)
                    .level("2")
                    .userPin(proDiagGuideParamDTO.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_GUIDE_PARAM_MONITOR)
                    .build());
            return proDiagGuideResultDTO;
        }catch (BusinessException e) {
            String ignoreCode = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.PRO_DIAG_GUIDE_IGNORE_CODE,"");
            if (StringUtil.isBlank(ignoreCode) || !Lists.newArrayList(ignoreCode.split(",")).contains(e.getErrorCode().getCode())){
                logger.info("ProDiagGuideServiceImpl-->proDiagGuide,cause,businessException,errorCode={},errorMessage={},预问诊获取失败",e.getErrorCode().getCode(),e.getErrorCode().getDescription(), e);
                UmpUtil.getInstance().error(callerInfo);
            }
            throw e;
        } catch (Throwable e) {
            logger.error("ProDiagGuideServiceImpl-->proDiagGuide,cause error", e);
            UmpUtil.getInstance().error(callerInfo);
            throw e;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private ConcurrentHashMap<String,Object> buildContextMap(ProDiagGuideContext context){
        ConcurrentHashMap<String,Object>  map = new ConcurrentHashMap<>();
        if (Objects.nonNull(context)){
            Map<String, Object> contextParam = context.getContextParam();
            map.putAll(contextParam);
        }
        return map;
    }

    public void demotionWarning(String userPin,String specialParam){
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PRE_DIAG_GUIDE_DEMOTION_WARNING,
                String.format("预问诊场景发生降级,请关注!! logId[%s], pin:[%s], 场景:[%s] ,", RxLogUtil.getCurrentLogid(),userPin,specialParam));
    }

    private ProDiagGuideResultDTO getProDiagGuideResultDTO(String specialParam,BusinessConfig config,
                                                           ProDiagGuideParamDTO proDiagGuideParamDTO, ProDiagGuideContext proDiagGuideContext,
                                                           ProDiagGuideRoute proDiagGuideRoute){
        logger.info("ProDiagGuideServiceImpl-->proDiagGuide specialParam:{},", specialParam);
        List<String> notCheckPinSpecialList = config.getList(ProDiagGuideConstant.PARAM_ROUTE_NOT_CHECK_PIN);
        if(CollectionUtil.isEmpty(notCheckPinSpecialList) || !notCheckPinSpecialList.contains(specialParam.toString())){
            if(StringUtil.isBlank(proDiagGuideParamDTO.getUserPin())){
                throw new BusinessException(AppBusinessErrorCode.NEED_LOGIN);
            }
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,specialParam.toString());
        // 拼装上下文参数
//        ProDiagGuideContext proDiagGuideContext = getProDiagGuideContext(proDiagGuideParamDTO,config, specialParam.toString());
        // 获取导诊语结果
        ProDiagGuideResultDTO proDiagGuideResultDTO = proDiagGuideRoute.screening(proDiagGuideContext);
        this.setGreetingMap(proDiagGuideResultDTO);
        proDiagGuideResultDTO.setPatientInfoListItemDTOList(proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST,List.class));
        return proDiagGuideResultDTO;
    }

    @Override
    public DrugInDiagResultDTO drugInDiag(String userPin, DrugInDiagParamDTO drugInDiagParamDTO) {
        DrugInDiagResultDTO drugInDiagResultDTO = new DrugInDiagResultDTO();
        // 查询订单-根据userPin和订单类型- 订单状态待接诊，诊中
        isHaveSameDrugDiagOrder(userPin, drugInDiagResultDTO, drugInDiagParamDTO);
        return drugInDiagResultDTO;
    }

    /**
     * 有同一药品在进行中的问诊单
     *
     * @param userPin
     * @param drugInDiagResultDTO
     * @param drugInDiagParamDTO
     */
    private void isHaveSameDrugDiagOrder(String userPin,DrugInDiagResultDTO drugInDiagResultDTO,DrugInDiagParamDTO drugInDiagParamDTO) {
        logger.info("PreDiagServiceImpl-->isHaveSameDrugDiagOrder param userPin:{},drugInDiagParamDTO:{}", userPin, JsonUtil.toJSONString(drugInDiagParamDTO));
        drugInDiagResultDTO.setStatus(DrugInDiagResultDTO.STATUS_NOTHING);
        // 查询订单-根据userPin和订单类型- 订单状态待接诊，诊中
        List<NethpDiagInfo> diagList = orderListService.getDiagInfoUnFinishedByUserPin(userPin, null);
        if(CollectionUtil.isEmpty(diagList)){
            return;
        }
        List<Integer> recommendedScene = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.RECOMMENDED_SCENE, Integer.class);
        for (NethpDiagInfo nethpDiagInfo : diagList) {
            InnerBusinessData innerBusinessData = nethpDiagInfo.getInnerBusinessDataInfo();
            // 获取不到场景值直接跳过循环
            if(Objects.isNull(innerBusinessData) ||
                    Objects.isNull(innerBusinessData.getBusinessScene())){
                continue;
            }
            // 没有匹配的场景直接跳过循环
            if(!recommendedScene.contains(innerBusinessData.getBusinessScene())){
                continue;
            }
            // sku
            if(Objects.nonNull(drugInDiagParamDTO.getDrugSkuId())){
                DrugCommodityInfoInnerData drugCommodityInfoInnerData = innerBusinessData.getDrugCommodityInfoInnerData();
                // 药品信息为空 或不匹配入参药品
                if (Objects.isNull(drugCommodityInfoInnerData) ||
                        !Objects.equals(drugInDiagParamDTO.getDrugSkuId(),drugCommodityInfoInnerData.getSkudId())) {
                    continue;
                }
                this.setDrugInDiagResultDTO(drugInDiagResultDTO,nethpDiagInfo);
                return;
            }
            // 关键词
            if(StringUtil.isNotBlank(drugInDiagParamDTO.getMaterial())){
                String businessData = nethpDiagInfo.getBusinessData();
                if(StringUtil.isBlank(businessData)){
                    continue;
                }
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                String queryWord = jsonObject.getString("queryWord");
                // 能够匹配Query词
                if(Objects.equals(queryWord,drugInDiagParamDTO.getMaterial())){
                    this.setDrugInDiagResultDTO(drugInDiagResultDTO,nethpDiagInfo);
                    return;
                }
            }
        }
    }

    private void setDrugInDiagResultDTO(DrugInDiagResultDTO drugInDiagResultDTO,NethpDiagInfo nethpDiagInfo){
        drugInDiagResultDTO.setStatus(DrugInDiagResultDTO.STATUS_FAKE_IM);
        // 问诊中的
        if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfo.getDiagnoseStatus())) {
            drugInDiagResultDTO.setStatus(DrugInDiagResultDTO.STATUS_REAL_IM);
        }
        drugInDiagResultDTO.setVenderId(nethpDiagInfo.getVenderId());
        drugInDiagResultDTO.setDiagOrderId(nethpDiagInfo.getPlatformDiagId());
        drugInDiagResultDTO.setOrderId(nethpDiagInfo.getOrderId());
    }

    private String getPageRoute(ProDiagGuideParamDTO proDiagGuideParamDTO,BusinessConfig config){
        if(StringUtil.isBlank(proDiagGuideParamDTO.getPageId())){
            return null;
        }
        String route = config.getString(ProDiagGuideConstant.PARAM_ROUTE+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_PAGE_ROUTE+".pageId-"+proDiagGuideParamDTO.getPageId());
        if(StringUtil.isBlank(route)){
            return null;
        }
        return route;
    }

    /**
     * 无标准规则入参处理逻辑
     * @param list
     * @param pageParamMap
     * @param matchingMapInfoMap
     * @return
     */
    private StringBuilder getOldRouteSpecialParam(List<String> list,Map<String,Object> pageParamMap,
                                                  Map<String,MatchingMapInfo> matchingMapInfoMap){
        // 无特殊标记--老逻辑
        StringBuilder specialParam = null;
        if(CollectionUtil.isNotEmpty(list)){
            for(String matching : list){
                if(pageParamMap.containsKey(matching)){
                    specialParam = new StringBuilder(matching);
                    // matchingMap不为空
                    if(MapUtils.isNotEmpty(matchingMapInfoMap)){
                        // 匹配matching
                        MatchingMapInfo matchingMapInfo = matchingMapInfoMap.get(matching);
                        if(Objects.nonNull(matchingMapInfo)){
                            if(ProDiagGuideConstant.MATCHING_RULE_VALUE.equals(matchingMapInfo.getMainKeyRule()) ||
                                    ProDiagGuideConstant.MATCHING_RULE_KEY_VALUE.equals(matchingMapInfo.getMainKeyRule())){
                                specialParam.append(pageParamMap.get(matchingMapInfo.getMainKey()));
                            }
                            if(CollectionUtil.isNotEmpty(matchingMapInfo.getSubKeyList()) &&
                                    CollectionUtil.isNotEmpty(matchingMapInfo.getSubKeyRuleList()) &&
                                    matchingMapInfo.getSubKeyList().size() == matchingMapInfo.getSubKeyRuleList().size()){
                                // 子规则处理
                                for(int i = 0;i < matchingMapInfo.getSubKeyList().size();i++){
                                    String subKey = matchingMapInfo.getSubKeyList().get(i);
                                    if(Objects.nonNull(pageParamMap.get(subKey))){
                                        if(ProDiagGuideConstant.MATCHING_RULE_KEY.equals(matchingMapInfo.getSubKeyRuleList().get(i))){
                                            specialParam.append(subKey);
                                        }else if(ProDiagGuideConstant.MATCHING_RULE_VALUE.equals(matchingMapInfo.getSubKeyRuleList().get(i))){
                                            specialParam.append(pageParamMap.get(subKey));
                                        }else if(ProDiagGuideConstant.MATCHING_RULE_KEY_VALUE.equals(matchingMapInfo.getSubKeyRuleList().get(i))){
                                            specialParam.append(subKey).append(pageParamMap.get(subKey));
                                        }else {
                                            specialParam.append(subKey);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    break;
                }
            }
        }
        return specialParam;
    }

    /**
     * 导诊语结果转换
     * @param proDiagGuideResultDTO
     */
    private void setGreetingMap(ProDiagGuideResultDTO proDiagGuideResultDTO){
        List<GreetingList> greetingLists = proDiagGuideResultDTO.getGreetings();
        if(CollectionUtil.isNotEmpty(greetingLists)){
            proDiagGuideResultDTO.setGreetingListMap(greetingLists.stream().collect(Collectors.toMap(GreetingList::getAction,a->a,(k1,k2)->k1)));
        }
    }


    /**
     * 导诊语上下文
     * @param proDiagGuideParamDTO
     * @param config
     * @return
     */
    private ProDiagGuideContext getProDiagGuideContext(ProDiagGuideParamDTO proDiagGuideParamDTO, BusinessConfig config){
        ProDiagGuideContext proDiagGuideContext = new ProDiagGuideContext();
        proDiagGuideContext.setUserPin(proDiagGuideParamDTO.getUserPin());
        proDiagGuideContext.setParamMap(proDiagGuideParamDTO.getParamMap());
        proDiagGuideContext.setBusinessConfig(config);
        proDiagGuideContext.setPageId(proDiagGuideParamDTO.getPageId());
        Map<String,Object> contextParam = new ConcurrentHashMap<>();
        contextParam.put(ProDiagGuideConstant.CONTEXT_PARAM_ORIGINAL_PARAM,proDiagGuideParamDTO.getParamMap());
        if (proDiagGuideParamDTO != null && proDiagGuideParamDTO.getChannel() != null){
            contextParam.put(ProDiagGuideConstant.CHANNEL,proDiagGuideParamDTO.getChannel());
        }
        if(StringUtil.isNotBlank(proDiagGuideParamDTO.getUserPin())) {
            contextParam.put(ProDiagGuideConstant.CONTEXT_PARAM_USER_PIN, proDiagGuideParamDTO.getUserPin());
        }
        this.getHello(config,contextParam);
        proDiagGuideContext.setContextParam(contextParam);
        return proDiagGuideContext;
    }

    /**
     * 获取问候语
     * @param config
     * @param contextParam
     */
    private void getHello(BusinessConfig config,Map<String,Object> contextParam){
        Map<String,Object> helloMap = config.getMap(ProDiagGuideConstant.HELLO_CONFIG);
        if(MapUtils.isEmpty(helloMap)){
            contextParam.put(ProDiagGuideConstant.CONTEXT_PARAM_HELLO_CONTENT,"你好");
            return;
        }
        LocalDateTime localDateTime = LocalDateTime.now();
        int hour = localDateTime.getHour();
        for(String helloKey : helloMap.keySet()){
            String[] time = helloKey.split(",");
            List<String> timeList = Arrays.asList(time);
            if(timeList.contains(hour+"")){
                contextParam.put(ProDiagGuideConstant.CONTEXT_PARAM_HELLO_CONTENT,helloMap.get(helloKey));
                break;
            }
        }
    }

}
