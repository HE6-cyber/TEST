package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.gms.reader.dbconfig.DBConfigReader;
import com.jd.health.ai.schedule.api.domain.DoctorBo;
import com.jd.health.ai.schedule.api.domain.PatientBo;
import com.jd.health.ai.schedule.api.domain.PreConversationBo;
import com.jd.health.ai.schedule.api.domain.PreDialogueBo;
import com.jd.health.ai.schedule.api.enums.DialogueRoleEnums;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.delayqueue.export.dto.DelayMessageDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.query.DiagInfoDTOQuery;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.ActivityCouponInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.common.exchange.service.CommonExchangeService;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.CardLevelData;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListQuery;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.dto.AiIdentifyUserIntentResultDTO;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsDTO;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsProDiagDTO;
import com.jd.newnethp.diag.front.center.export.dto.DiagCardDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.showskuinfocard.CardLevelInfoResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.showskuinfocard.CardLevelResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.AiIdentifyUserIntentParam;
import com.jd.newnethp.diag.front.center.service.diag.NethpDiagInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheTypeEnum;
import com.jd.newnethp.diag.front.center.service.order.cache.DiagOrderCacheManager;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.RemindDrugSkuRxCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBits;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsContext;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsLabelRuleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.DelayDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.CommonOrderListService;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.DepartmentResourceInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SupporterResourceInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.SubmitOrderCardParamProcessor;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.SubmitOrderCardService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorResult;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.PreDiagConfigurationDataExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.SubmitSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.*;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PrePopupsActsDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.param.GuideGreetingParam;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.QuickDiagOrderExport;
import com.jd.newnethp.diag.review.center.export.dto.DoctorUsableStatusDTO;
import com.jd.newnethp.diag.review.center.export.dto.PreDiagConfigDTO;
import com.jd.newnethp.diag.review.center.export.service.OrderLimitExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagBaseInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.InnerVisiable;
import com.jd.newnethp.trade.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.triage.export.dto.PatientDrugInfoDepartmentDto;
import com.jdh.nethp.triage.export.param.PatientAndDrugsParam;
import com.jdh.nethp.triage.export.param.SupporterResourceUsageParam;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponInfoConvertUtil.convertCouponResultDTO;

/**
 * 结算-页-服务
 *
 * @author liudehui1
 * @date 2019-11-14 10:25
 */
@Service
public class SubmitOrderPageServiceImpl implements SubmitOrderPageService {
    /***/
    private Logger logger = LogUtil.getLogger(SubmitOrderPageServiceImpl.class);

    private String REMIND_DRUG_SKU_UNAVAILABLE = "remindDrugSkuUnavailable";
    /**
     * SubmitOrderPageServiceExport 结算页患者中心服务
     */
    @Autowired
    private OrderServiceRpc orderServiceRpc;


    /**
     * SubmitOrderPageServiceExport 结算页患者中心服务
     */
    @Autowired
    private CouponInfoService couponInfoService;
    /**
     * taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private OrderLimitExport orderLimitExport;

    @Autowired
    private QuickDiagOrderExport quickDiagOrderExport;

    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    /**
     * 通用订单列表服务
     */
    @Autowired
    private CommonOrderListService commonOrderListService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DepartmentResourceInfoExportRpc departmentResourceInfoExportRpc;

    @Autowired
    private SupporterResourceInfoExportRpc supporterResourceInfoExportRpc;

    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Autowired
    private DiagOrderCacheManager diagOrderCacheManager;
    /**
     * gateExport 延迟
     */
    @Autowired
    private DelayDiagExportRpc delayDiagExportRpc;

    /**
     * 呼吸内科code
     */
    private static final String RESPIRATION_DEPARTMENT_CODE = "7300072";

    @Resource
    private SubmitDiagExportRpc submitDiagExportRpc;

    @Resource
    private SubmitOrderCardService submitOrdersCardService;

    @Resource
    private GrayscaleService grayscaleService;

    @Resource
    private PreDiagConfigurationDataExportRpc preDiagConfigurationDataExportRpc;
    @Autowired
    private CommonExchangeService commonExchangeService;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private NethpDiagInfoService nethpDiagInfoService;

    @Value("${delay.system.diag.submit.autoSubmitDiagTopic}")
    public String topic;

    /**
     * 卡片标签设置
     */
    @Autowired
    private Map<String, ConfigBitsLabelRuleService> ConfigBitsLabelRuleServiceMap;
    @Autowired
    private ProductInfoRpc productInfoRpc;
    @Autowired
    private Map<String, RemindDrugSkuRxCheckRuleService> remindDrugSkuRxCheckRuleService;


    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;


    @Autowired
    private UserInfoSDKService userInfoSDKService;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private SubmitOrderCardParamProcessor submitOrderCardParamProcessor;

    @Autowired
    private VegaService vegaService;


    @Override
    public SkuAndCouponResultDTO getQuickShowSkuInfoList(Integer businessScene, String userPin, String body, Integer channel) {
        CardResultDTO quickShowSkuInfo = orderServiceRpc.getQuickShowSkuInfoTransformation(businessScene, userPin, body);
        if (quickShowSkuInfo == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return getSkuAndCouponResultDTO(quickShowSkuInfo, channel,businessScene);
    }
    @Override
    public SkuAndCouponResultDTO getCardShowSkuInfoList(Integer businessScene, String userPin, Long doctorId, String body,JSONObject bodyJson) {
        JSONObject jsonObject = new JSONObject();
        if(StringUtil.isNotBlank(body)){
            jsonObject = JsonUtil.parseObject(body);
        }
        jsonObject.put("isNewPage",1);
        ShoppingCartParamDTO shoppingCartParamDTO = new ShoppingCartParamDTO();
        shoppingCartParamDTO.setPin(userPin);
        shoppingCartParamDTO.setChannel(bodyJson.getInteger("channel"));
        try{
            submitDiagExportRpc.removeCart(shoppingCartParamDTO);
        }catch (Exception e){
            logger.info("SubmitOrderPageServiceImpl-->getCardShowSkuInfoList--remove cart error:",e);
        }

        SubmitOrderCardParam submitOrdersCardParam = JsonUtil.parseObject(body, SubmitOrderCardParam.class);
        submitOrdersCardParam.setUserPin(userPin);
        Integer cardScene = submitOrdersCardParam.getBusinessScene();
        if((Objects.isNull(submitOrdersCardParam.getBusinessScene()) || Objects.equals(submitOrdersCardParam.getBusinessScene(),0)) && Objects.isNull(submitOrdersCardParam.getSkuId())){
            cardScene = 118;
        }
        CardResultDTO cardResultDTO;
        //现在都走新逻辑
        boolean getQuickSkuSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.SUBMIT_ORDER_CARD_LIMIT+cardScene, userPin, false);
        BusinessTouchstoneResult businessTouchstoneResult = null;
        if (getQuickSkuSwitch || cardScene > 100) {
            // 获取过滤后场景
            CardProcessorResult cardProcessorResult = submitOrderCardParamProcessor.parameterProcessing(CardProcessorParam.builder().cardScene(String.valueOf(cardScene)).submitOrderCardParam(submitOrdersCardParam).build());
            // 获取灰度最终场景值
            businessTouchstoneResult = getBusinessTouchstoneResult(userPin,cardProcessorResult.getCardScene());
            cardResultDTO = submitOrdersCardService.getSubmitOrdersCardInfo(cardProcessorResult.getSubmitOrderCardParam(), getFinalScene(businessTouchstoneResult,cardProcessorResult.getCardScene()));
            logger.info("SubmitOrderPageServiceImpl-->getCardShowSkuInfoList-->cardResult-->source:front,result:{}",JsonUtil.toJSONString(cardResultDTO));
        } else {
            cardResultDTO = orderServiceRpc.getQuickShowSkuInfoTransformation(businessScene, userPin, jsonObject.toJSONString());
            logger.info("SubmitOrderPageServiceImpl-->getCardShowSkuInfoList-->cardResult-->source:patient,result:{}",JsonUtil.toJSONString(cardResultDTO));
        }

        if (cardResultDTO == null) {
            logger.error("SubmitOrderPageServiceImpl-->getCardShowSkuInfoList 卡片为空,pin:{},scene:{}",userPin,cardScene);
            Profiler.businessAlarm(UmpCustomKeyConstant.CARD_SHOW_SKU_INFO_RESULT_IS_NULL_ERROR,
                    String.format("提单卡片数据为空 userPin=%s, cardScene=%s , skuId=%s,logid=%s",userPin,cardScene,
                            submitOrdersCardParam.getSkuId(),MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        cardResultDTO.setUserPin(userPin);
        // 0元开药门诊划线价格特殊处理
        if (Objects.equals(businessScene, 56)) {
            this.rebuildInitialPrice(cardResultDTO, doctorId);
        }
        SkuAndCouponResultDTO skuAndCouponResultDTO = new SkuAndCouponResultDTO();
        Map<String, Object> cardExtendInfo = cardResultDTO.getCardExtendInfo();
        if(MapUtils.isEmpty(cardExtendInfo)){
            cardExtendInfo = Maps.newHashMap();
        }
        cardExtendInfo.put("haveTruePrice",true);        //校验用户PIN
        if (StringUtil.isBlank(userPin)) {
            List<SkuCouponDTO> skuCouponDTOList = new ArrayList<>();
            cardResultDTO.getDoctorServiceCardList().forEach(e->{
                SkuCouponDTO skuCouponDTO = new SkuCouponDTO();
                skuCouponDTO.setShowSkuInfoDTO(getSkuCouponDTO(e));
                skuCouponDTOList.add(skuCouponDTO);
            });
            skuAndCouponResultDTO = new SkuAndCouponResultDTO();
            skuAndCouponResultDTO.setSkuCouponList(skuCouponDTOList);
            cardExtendInfo.put("haveTruePrice",false);
        }else {
            skuAndCouponResultDTO = getSkuAndCouponResultDTO(cardResultDTO, submitOrdersCardParam.getChannel(),cardScene);
            // ducc

        }
        cardHidden(cardResultDTO.getCardExtendInfo(), skuAndCouponResultDTO.getSkuCouponList());
        skuAndCouponResultDTO.setCardStyle(cardResultDTO.getCardStyle());
        // 做层级关系逻辑处理
        skuAndCouponResultDTO.setCardLevelResult(this.getLevelResult(cardResultDTO));
        skuAndCouponResultDTO.setBusinessTouchstoneResult(businessTouchstoneResult);
        skuAndCouponResultDTO.setCardExtendInfo(cardResultDTO.getCardExtendInfo());
        return skuAndCouponResultDTO;
    }
    // assembleCardDataServiceList
    /**
     * 卡片隐藏处理
     */
    private void cardHidden(Map<String, Object> cardExtendInfo, List<SkuCouponDTO> skuCouponDTOList){
        if(MapUtils.isEmpty(cardExtendInfo)){
            return;
        }
        Object hide114Card = cardExtendInfo.get("hide114Card");
        if(Objects.isNull(hide114Card)){
            return;
        }
        Map sceneMap = new HashMap<>();
        //记录卡片为114的卡片价格
        BigDecimal orderSum = null;
        //114和6互斥，都存在则隐藏114，用hideCardId隐藏卡片id,将第114卡片的价格放入6卡片中
        for (SkuCouponDTO SkuCouponDTO : skuCouponDTOList) {
            com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO showSkuInfoDTO = SkuCouponDTO.getShowSkuInfoDTO();
            sceneMap.put(showSkuInfoDTO.getScene(), showSkuInfoDTO);
            if(showSkuInfoDTO.getScene() == 114){
                CouponResultDTO couponResultDTO = SkuCouponDTO.getCouponResultDTO();
                orderSum = couponResultDTO.getOrderSum();
            }
        }
        Set sceneList = sceneMap.keySet();
        if(CollectionUtil.isNotEmpty(sceneList) && sceneList.contains(6) && sceneList.contains(114)){
            if(Objects.nonNull(sceneMap.get(114))){
                com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO doctorServiceCard114 = (com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO) sceneMap.get(114);
                cardExtendInfo.put("hideCardId",doctorServiceCard114.getCardId());
                com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO doctorServiceCard6 = (com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO) sceneMap.get(6);
                Map<String, String> extendsInfo = doctorServiceCard6.getExtendsInfo();
                if (orderSum != null && extendsInfo != null) {
                    extendsInfo.put("114cardPrice",orderSum.toString());
                }

            }
        }
    }

    /**
     * 获取试金石配置
     * @param userPin
     * @param cardScene
     * @return
     */
    private BusinessTouchstoneResult getBusinessTouchstoneResult(String userPin,String cardScene){
        //新逻辑
        BusinessTouchstoneParam businessTouchstoneParam = new BusinessTouchstoneParam();
        businessTouchstoneParam.setModule("submitCard");
        businessTouchstoneParam.setExperimentKey(cardScene);
        businessTouchstoneParam.setExperimenter(userPin);
        businessTouchstoneParam.setDefaultVal(cardScene);
        return grayscaleService.getBusinessTouchstoneResult(businessTouchstoneParam);
    }

    /**
     * 获取灰度最终场景
     * @param businessTouchstoneResult
     * @param cardScene
     * @return
     */
    private String getFinalScene(BusinessTouchstoneResult businessTouchstoneResult,String cardScene){
        String finalCardScene = cardScene;
        if(Objects.nonNull(businessTouchstoneResult) && StringUtil.isNotBlank(businessTouchstoneResult.getGrayscaleResult())){
            finalCardScene = businessTouchstoneResult.getGrayscaleResult();
        }
        return finalCardScene;
    }

    /**
     * 层级处理
     * @param cardResultDTO
     */
    private CardLevelResultDTO getLevelResult(CardResultDTO cardResultDTO){
        List<DoctorServiceCard> doctorServiceCardList = cardResultDTO.getDoctorServiceCardList();
        List<CardLevelData> cardLevelDataList = cardResultDTO.getCardLevelDataList();
        if(CollectionUtil.isEmpty(doctorServiceCardList) || CollectionUtil.isEmpty(cardLevelDataList) || Objects.isNull(cardResultDTO.getCardStyle())){
            return null;
        }
        CardLevelResultDTO cardLevelResultDTO = new CardLevelResultDTO();
        // 按层级排序 level3-->level2-->level1 从子节点倒序排
        cardLevelDataList.sort((o1, o2) -> o2.getLevel().compareTo(o1.getLevel()));
        // key levelId value CardLevelInfoResultDTO
        Map<String,CardLevelInfoResultDTO> levelDataMap = Maps.newHashMap();
        List<CardLevelInfoResultDTO> levelData = Lists.newArrayList();
        for(CardLevelData cardLevelData : cardLevelDataList){
            CardLevelInfoResultDTO cardLevelInfoResultDTO = new CardLevelInfoResultDTO();
            cardLevelInfoResultDTO.setLevel(cardLevelData.getLevel());
            cardLevelInfoResultDTO.setLevelId(cardLevelData.getLevelId());
            cardLevelInfoResultDTO.setCardIdList(cardLevelData.getCardIdList());
            cardLevelInfoResultDTO.setSort(cardLevelData.getSort());
            cardLevelInfoResultDTO.setShowType(cardLevelData.getShowType());
            cardLevelInfoResultDTO.setExtendData(cardLevelData.getExtendData());
            cardLevelInfoResultDTO.setIcon(cardLevelData.getIcon());
            cardLevelInfoResultDTO.setTitle(cardLevelData.getTitle());
            cardLevelInfoResultDTO.setSubTitle(cardLevelData.getSubTitle());
            cardLevelInfoResultDTO.setLabel(cardLevelData.getLabel());
            // 子节点
            List<String> subLevel = cardLevelData.getSubLevel();
            // 子节点不为空
            if(CollectionUtil.isNotEmpty(subLevel)){
                List<CardLevelInfoResultDTO> subLevelList = Lists.newArrayList();
                for(String subLevelId : subLevel){
                    subLevelList.add(levelDataMap.get(subLevelId));
                }
                subLevelList.sort(Comparator.comparing(CardLevelInfoResultDTO::getSort));
                cardLevelInfoResultDTO.setSubLevelList(subLevelList);
            }
            levelDataMap.put(cardLevelInfoResultDTO.getLevelId(),cardLevelInfoResultDTO);
            // 根节点
            if(Objects.equals(cardLevelInfoResultDTO.getLevel(), 1)){
                levelData.add(cardLevelInfoResultDTO);
            }
        }
        //根节点排序
        levelData.sort(Comparator.comparing(CardLevelInfoResultDTO::getSort));
        cardLevelResultDTO.setLevelData(levelData);
        return cardLevelResultDTO;
    }

    /**
     * 0元开药门诊展示划线价格需要查询医生付费开药门诊价格
     *
     * @param quickShowSkuInfo 服务卡信息
     */
    private void rebuildInitialPrice(CardResultDTO quickShowSkuInfo, Long doctorId) {
        try {
            Boolean rebuildInitialPriceSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "rebuild_initialPrice_degradation_switch", Boolean.FALSE);
            if (rebuildInitialPriceSwitch) {
                logger.info("rebuildInitialPrice->trigger degradation");
                return;
            }
            if (Objects.isNull(doctorId)) {
                logger.info("rebuildInitialPrice->doctorId is null");
                return;
            }
            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                logger.info("rebuildInitialPrice->not find doctor");
                return;
            }
            if (CollectionUtil.isEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                logger.info("rebuildInitialPrice->not find doctor service");
                return;
            }
            List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                    .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode())))
                    .collect(Collectors.toList());
            if (CollectionUtil.isEmpty(filterResult) || Objects.isNull(filterResult.get(0).getJdPrice())) {
                logger.info("rebuildInitialPrice->not find doctor applyPrescribe service");
                return;
            }
            // 查询开药门诊原始价格
            if (CollectionUtil.isEmpty(quickShowSkuInfo.getDoctorServiceCardList())) {
                logger.info("rebuildInitialPrice->not find ShowSkuInfoList");
                return;
            }
            quickShowSkuInfo.getDoctorServiceCardList().forEach(showSkuInfoDTO -> showSkuInfoDTO.setInitialPrice(filterResult.get(0).getJdPrice()));
        } catch (Exception e) {
            logger.error("rebuildInitialPrice->error=", e);
        }
    }

    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param quickShowSkuInfoDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.impl.SubmitOrderPageServiceImpl.getQuickShowSkuInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SkuCouponDTO> getQuickShowSkuInfoList(QuickShowSkuInfoDTO quickShowSkuInfoDTO) {
        logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, quickShowSkuInfoDTO={}", JsonUtil.toJSONString(quickShowSkuInfoDTO));
        List<SkuCouponDTO> result = Collections.emptyList();

        PatientAndDrugsParam patientAndDrugsParam = new PatientAndDrugsParam();
        patientAndDrugsParam.setUserPin(quickShowSkuInfoDTO.getUserPin());
        patientAndDrugsParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        patientAndDrugsParam.setBusinessScene(String.valueOf(quickShowSkuInfoDTO.getBusinessScene()));
        patientAndDrugsParam.setDiagType(Long.valueOf(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId()));
        patientAndDrugsParam.setDrugSkuId(quickShowSkuInfoDTO.getDrugSkuId());

        PatientDrugInfoDepartmentDto patientDrugInfoDepartmentDto = departmentResourceInfoExportRpc.queryDepartmentByPatientDrugInfo(patientAndDrugsParam);

        if (patientDrugInfoDepartmentDto == null) {
            logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, 未查询到对应科室信息, result={}", JsonUtil.toJSONString(result));
            return result;
        }

        SupporterResourceUsageParam supporterResourceUsageParam = new SupporterResourceUsageParam();
        supporterResourceUsageParam.setUserPin(quickShowSkuInfoDTO.getUserPin());
        supporterResourceUsageParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        supporterResourceUsageParam.setBusinessScene(String.valueOf(quickShowSkuInfoDTO.getBusinessScene()));
        supporterResourceUsageParam.setDiagType(Long.valueOf(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId()));
        supporterResourceUsageParam.setDepartCode(patientDrugInfoDepartmentDto.getDepartCode());

        Boolean supporterResourceUsageByDepartment = supporterResourceInfoExportRpc.getSupporterResourceUsageByDepartment(supporterResourceUsageParam);

        if (!supporterResourceUsageByDepartment) {
            logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, {}部门下无可进行服务的医生, result={}", patientDrugInfoDepartmentDto.getDepartName(), JsonUtil.toJSONString(result));
            return result;
        }

        //查询是否存在未结束状态的问诊单
        Boolean hasUnfinishedOrder = diagOrderCacheManager.existOrderByBusinessScene(CacheTypeEnum.UnFinishedOrder, quickShowSkuInfoDTO.getUserPin(), FrontConstant.BUY_DRUG_RECOMMEND_DOCTOR_SCENE);

        if (hasUnfinishedOrder) {
            logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, 存在未结束状态的问诊单, result={}", JsonUtil.toJSONString(result));
            return result;
        }

        DoctorSKUDTO virtualDoctorSku = doctorInfoForSearchExportServiceRpc.getVirtualDoctorSku(VirtualDoctorEnum.FAST_VIRTUAL_DOCTOR.getId(), ServiceTypeEnum.IMAGE_TEXT.getId(), BusinessTypeEnum.FAST_DIAG.getType(), FrontConstant.BUY_DRUG_RECOMMEND_DOCTOR_SCENE_CODE);

        if (virtualDoctorSku == null) {
            logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, 未查询到虚拟医生信息, result={}", JsonUtil.toJSONString(result));
            return result;
        }

        SkuCouponDTO skuCouponDTO = new SkuCouponDTO();
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO showSkuInfoDTO = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO();
        showSkuInfoDTO.setScene(quickShowSkuInfoDTO.getBusinessScene());
        showSkuInfoDTO.setSkuId(virtualDoctorSku.getSkuId());
        showSkuInfoDTO.setPrice(virtualDoctorSku.getOriginPrice());
        showSkuInfoDTO.setSceneCode(virtualDoctorSku.getSceneCode());
        showSkuInfoDTO.setTitle(virtualDoctorSku.getSkuName());
        showSkuInfoDTO.setPromotionText(virtualDoctorSku.getSkuName());
        showSkuInfoDTO.setSupportCoupon(false);
        showSkuInfoDTO.setRecommend(false);
        showSkuInfoDTO.setDoctorType(VirtualDoctorEnum.FAST_VIRTUAL_DOCTOR.getId());
        showSkuInfoDTO.setDepartmentCode(patientDrugInfoDepartmentDto.getDepartCode());
        skuCouponDTO.setShowSkuInfoDTO(showSkuInfoDTO);

        result = Arrays.asList(skuCouponDTO);
        logger.info("SubmitOrderPageServiceImpl-->getQuickShowSkuInfoList, result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 快速提问，获取sku及sku选择优惠券信息
     *
     * @param param 请求参数
     * @return
     */
    @Override
    public List<SkuCouponDTO> getSkuList(GuideGreetingParam param) {
        logger.info("SubmitOrderPageServiceImpl-->getSkuList param={}", JsonUtil.toJSONString(param));
        CardResultDTO quickShowSkuInfo = orderServiceRpc.getSkuListTransformation(param);
        if (quickShowSkuInfo == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        SkuAndCouponResultDTO skuAndCouponResultDTO = getSkuAndCouponResultDTO(quickShowSkuInfo, param.getChannel(),0);
        List<SkuCouponDTO> result = skuAndCouponResultDTO.getSkuCouponList();

        logger.info("SubmitOrderPageServiceImpl-->getSkuList, result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    public DoctorUsableStatusDTO getDoctorUsableStatusById(Long doctorId) {
        logger.info("SubmitOrderPageServiceImpl-->getDoctorUsableStatusById doctorId={}", doctorId);
        Result<DoctorUsableStatusDTO> result = orderLimitExport.getDoctorUsableStatusById(doctorId);
        DoctorUsableStatusDTO doctorUsableStatusDTO;
        if (result != null && result.getData() != null) {
            doctorUsableStatusDTO = result.getData();
            if (!doctorUsableStatusDTO.getUsableStatus()) {
                doctorUsableStatusDTO.setDesc("医生此刻正超负荷接诊中，请谅解。您可选择其他医生或稍后再来。");
            }
        } else {
            doctorUsableStatusDTO = new DoctorUsableStatusDTO();
            doctorUsableStatusDTO.setUsableStatus(Boolean.TRUE);
        }
        return doctorUsableStatusDTO;
    }

    @Override
    public SubmitSkuDTO getSkuTypeBySkuId(String pin, String skuId) {
        if (StringUtil.isBlank(skuId)) {
            return null;
        }
        Result<SubmitSkuDTO> rpcResult = quickDiagOrderExport.getSubmitCodeByDrugSkuId(skuId, pin);
        logger.info("SubmitOrderPageServiceImpl-->getSkuTypeBySkuId rpcResult={}", JsonUtil.toJSONString(rpcResult));
        if (rpcResult == null || !rpcResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode()) || rpcResult.getData() == null) {
            return null;
        }
        return rpcResult.getData();
    }

    @Override
    public RedirectPageDTO getRedirectPageInfo(Long diagId, String userPin) {
        //根据问诊单id查询问诊单信息
        logger.info("SubmitOrderPageServiceImpl-->getNethpDiagInfoByDiagId,diagId={},userPin={}", diagId, userPin);
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
        logger.info("SubmitOrderPageServiceImpl-->getNethpDiagInfoByDiagId,result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        if (result.getData() == null) {
            throw new BusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        DiagInfoDTO diagInfo = result.getData();

        Boolean psyBoolean = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "psychological_post_info_redirect_switch", Boolean.FALSE);
        if (Boolean.TRUE.equals(psyBoolean)) {
            logger.info("SubmitOrderPageServiceImpl-->getRedirectPageInfo,预问诊后置开关打开,diagId={},userPin={}", diagId, userPin);

            //冻结状态订单跳转
            String innerBusinessDataString = diagInfo.getInnerBusinessData();
            if(StringUtil.isNotBlank(innerBusinessDataString)){
                InnerBusinessData innerBusinessData = JsonUtil.parseObject(innerBusinessDataString,InnerBusinessData.class);
                Integer businessScene = innerBusinessData.getBusinessScene();
                Integer businessStatus = diagInfo.getBusinessStatus();

                if (businessScene != null && businessStatus != null && Integer.valueOf(32).equals(businessStatus)) {
                    return new RedirectPageDTO(RedirectPageEnum.BENEFICIAL_SUPPLY.getType(), null);
                } else if(businessScene != null && businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)
                        && duccUtil.hasConfigByValue(DuccResource.CORE_SYSTEM, "pre_inquiry_post_info_redirect_businessScene",businessScene) ){
                    return new RedirectPageDTO(RedirectPageEnum.PATIENT_INFO_POST.getType(), null);
                }
            }
        }

        Integer businessStatus = diagInfo.getBusinessStatus();
        if (businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)) {
            return new RedirectPageDTO(RedirectPageEnum.PATIENT_NEED_REPAIR.getType(), null);
        }
        //私人医生的如果解冻了调用这个接口返回5
//        if(DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(diagInfo.getDiagType())){
//            if(BusinessStatusUtil.getPatientStatusFressze(businessStatus)){
//                return new RedirectPageDTO(RedirectPageEnum.PATIENT_NEED_REPAIR.getType(), null);
//            }else{
//                return new RedirectPageDTO(RedirectPageEnum.PATIENT_IS_OK.getType(), null);
//            }
//        }

        //获取科室信息
        Long departmentCode = DiagInfoUtil.getSubmitDepartmentCode(diagInfo);
        logger.info("SubmitOrderPageServiceImpl-->getRedirectPageInfo,departmentCode={}", JsonUtil.toJSONString(departmentCode));
        if (departmentCode == null) {
            return new RedirectPageDTO(RedirectPageEnum.DEFAULT.getType(), null);
        }

        return new RedirectPageDTO(RedirectPageEnum.DEFAULT.getType(), null);
    }

    @Override
    public DrugDiagOrderResultDTO getDiagInfo(DrugDiagOrderParamDTO drugDiagOrderParamDTO) {
        DiagInfoDTOQuery diagInfoDTOParam = new DiagInfoDTOQuery();
        diagInfoDTOParam.setOrderId(drugDiagOrderParamDTO.getDrugOrderId());
        diagInfoDTOParam.setUserPin(drugDiagOrderParamDTO.getUserPin());
        com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO diagInfoDTO = orderServiceRpc.getDiagInfo(diagInfoDTOParam);
        DrugDiagOrderResultDTO dto = new DrugDiagOrderResultDTO();
        BeanUtil.copyProperties(diagInfoDTO,dto);
        if(diagInfoDTO.getDiagId() != null){
            DiagQueryParam diagQueryParam = new DiagQueryParam();
            diagQueryParam.setDiagId(diagInfoDTO.getDiagId());
            diagQueryParam.setInner(InnerVisiable.SHOW.getCode());
            DiagBaseInfoDTO diagBaseInfoDTO = orderServiceRpc.getNethpDiagInfoAndInnerByDiagId(new NhpClientInfo(),diagQueryParam);
            if(diagBaseInfoDTO.getInnerBusinessDataInfo()!=null && diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene()!=null){
                dto.setBusinessScene(diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene());
            }
            dto.setDiagOrderId(diagBaseInfoDTO.getOrderId());
        }
        // 非高危药品且问诊单id为空才走兜底下单
        if(!Integer.valueOf(1).equals(diagInfoDTO.getSpecialMark()) && diagInfoDTO.getDiagId() == null){
            try{
                String autoSubmitDiagConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_AUTO_SUBMIT_DIAG_DELAY_CONFIG,"");
                Integer delay = 60;
                Integer sub = 5;
                if(StringUtil.isNotBlank(autoSubmitDiagConfig)){
                    JSONObject config = JsonUtil.parseObject(autoSubmitDiagConfig);
                    delay = config.getInteger("delayTime");
                    sub = config.getInteger("subTime");
                }
                drugDiagOrderParamDTO.setBusinessScene("144");
                DelayMessageDTO delayMessageDTO = getDelayMessage(drugDiagOrderParamDTO,delay-sub,FrontConstant.DRUG_SUBMIT_DIAG_APP_NAME,topic);
                delayDiagExportRpc.push(delayMessageDTO);
            }catch (Exception e){
                logger.info("SubmitOrderPageServiceImpl-->getDiagInfo send delay error",e);
            }
        }
        StringBuffer buyMedicineInfo = new StringBuffer();
        if (CollectionUtils.isNotEmpty(diagInfoDTO.getDiseaseNameList())) {
            buyMedicineInfo.append("线下确诊疾病为:");
            diagInfoDTO.getDiseaseNameList().forEach(diseaseName -> buyMedicineInfo.append(diseaseName).append("、"));
            buyMedicineInfo.deleteCharAt(buyMedicineInfo.length() - 1);
            buyMedicineInfo.append(";");
        }
        buyMedicineInfo.append("我无禁忌症及不良反应;");
        if (CollectionUtils.isNotEmpty(diagInfoDTO.getDrugInfoDTOList())) {
            buyMedicineInfo.append("想开药:");
            diagInfoDTO.getDrugInfoDTOList().forEach(drugInfo -> buyMedicineInfo.append(drugInfo.getGenericName()).append(drugInfo.getSpecification()).append("X").append(drugInfo.getBuyNum()).append("、"));
            buyMedicineInfo.deleteCharAt(buyMedicineInfo.length() - 1);
            buyMedicineInfo.append("。");
        }
        buyMedicineInfo.append("请医生给予诊疗方案。");
        dto.setBuyMedicineInfo(buyMedicineInfo.toString());
        return dto;
    }


    @Override
    public ConfigBitsProDiagDTO getPreDiagConfig(ConfigBitsContext preDiagContext) {

        //配置位页面信息
        String configBitsPreDiagPage = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONFIG_BITS_PRE_DIAG_PAGE, "");
        logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig configBitsPreDiagPage={}",configBitsPreDiagPage);
        ConfigBitsProDiagDTO configBitsProDiagDTO = JsonUtil.parseObject(configBitsPreDiagPage, new ConfigBitsProDiagDTO().getClass());
        logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig configBitsProDiagDTO={}",JsonUtil.toJSONString(configBitsProDiagDTO));

        List<ConfigBitsDTO> configBitsDTOList = new ArrayList();
        List<Integer> professionIds = preDiagContext.getProfessionIds();
        logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig professionIds={}",JsonUtil.toJSONString(professionIds));

        if(CollectionUtil.isEmpty(professionIds)){
            //获取配置信息
            PreDiagConfigDTO preDiagConfigDTO = getConfigBits(preDiagContext);
            if (preDiagConfigDTO == null || CollectionUtil.isEmpty(preDiagConfigDTO.getProfessionId())) {
                configBitsProDiagDTO.setConfigBitsDTOs(configBitsDTOList);
                return configBitsProDiagDTO;
            }

            professionIds = preDiagConfigDTO.getProfessionId();
        }

        //配置位详情信息
        String configBitsDetailConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONFIG_BITS_DETAIL, "{}");
        logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig,configBitsDetailConfig:{}", configBitsDetailConfig);
        Map<String, JSONObject> configBitsMap = JSONObject.parseObject(configBitsDetailConfig, HashMap.class);

        String configBitsDetailSupplementConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONFIG_BITS_DETAIL_SUPPLEMENT, "{}");
        Map<String,JSONObject> configBitsDetailSupplementMap = JsonUtil.parseObject(configBitsDetailSupplementConfig,new TypeReference<Map<String,JSONObject>>(){});

        for(Integer professionId : professionIds){
            ConfigBits configBits = JSONObject.toJavaObject(configBitsMap.get(professionId+""), ConfigBits.class);
            if(configBits == null){
                continue;
            }

            ConfigBitsDTO configBitsDTO = convertConfigBitsDTO(configBits);
            setConfigBitsLabel(configBitsDTO,configBits,preDiagContext,configBitsDetailSupplementMap);
            configBitsDTOList.add(configBitsDTO);
        }
        configBitsProDiagDTO.setConfigBitsDTOs(configBitsDTOList);

        return configBitsProDiagDTO;
    }

    @Override
    public DrugSkuStatusDTO remindDrugSkuUnavailable(RemindDrugSkuRxParam remindDrugSkuRxParam) {
        DrugSkuStatusDTO drugSkuStatusDTO = new DrugSkuStatusDTO();
        drugSkuStatusDTO.setWhetherRemind(false);


        boolean simpleGrayscale = grayscaleService.simpleGrayscale(REMIND_DRUG_SKU_UNAVAILABLE, remindDrugSkuRxParam.getUserPin(), false);
        if(!simpleGrayscale){
            logger.info("SubmitOrderPageServiceImpl-->remindDrugSkuUnavailable simpleGrayscale={}",simpleGrayscale);
            return drugSkuStatusDTO;
        }

        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REMIND_DRUG_SKU_UNAVAILABLE, "");
        if(StringUtil.isBlank(duccConfig)){
            logger.info("SubmitOrderPageServiceImpl-->remindDrugSkuUnavailable duccConfig is null");
            return drugSkuStatusDTO;
        }
        RemindDrugSkuConfigDTO remindDrugSkuConfigDTO = JsonUtil.parseObject(duccConfig, RemindDrugSkuConfigDTO.class);
        logger.info("SubmitOrderPageServiceImpl-->remindDrugSkuUnavailable remindDrugSkuDTO={}",JsonUtil.toJSONString(remindDrugSkuConfigDTO));
        List<String> checkRules = remindDrugSkuConfigDTO.getCheckRules();
        for (String checkRule : checkRules){
            RemindDrugSkuRxCheckRuleService remindDrugSkuRxCheckRuleService = this.remindDrugSkuRxCheckRuleService.get(checkRule);
            DrugSkuStatusDTO checkRuleResult = remindDrugSkuRxCheckRuleService.checkRule(remindDrugSkuRxParam, remindDrugSkuConfigDTO);
            logger.info("SubmitOrderPageServiceImpl-->remindDrugSkuUnavailable checkRule={},checkRuleResult={}",checkRule,JsonUtil.toJSONString(checkRuleResult));
            if(!checkRuleResult.getContinueOrNot()){
                return checkRuleResult;
            }
        }
        return drugSkuStatusDTO;
    }

    /**
     *  灰度方案 满足返回true
     * @param userPin
     * @return
     */
    private boolean grayBoolSwitch(String userPin) {
        //开始灰度
        com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO dto = new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.SUBMIT_ORDER_REP_CHECK_SWITCH);
        dto.setPin(userPin == null ? GrayscaleConstants.DEFAULT_NULL_PIN : userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        if (grayResult.getGrayscaleResultBool()) {
            return true;
        }
        logger.info("没有满足切量,不执行该组件,grayBoolSwitch");
        return false;
    }

    /**
     * 获取提单前置重复校验结果
     *
     * @param paramDTO
     * @return
     * 需求CF:https://cf.jd.com/pages/viewpage.action?pageId=963160156
     */
    @Override
    public SubmitOrderRepCheckResultDTO submitOrderRepCheck(SubmitOrderRepCheckParamDTO paramDTO) {
        if (StringUtils.isBlank(paramDTO.getPageId()) || null == paramDTO.getParams() || paramDTO.getParams().isEmpty()
                || !paramDTO.getParams().containsKey(DiagOrderConstants.BUSINESS_SCENE)) {
            logger.error("SubmitOrderPageServiceImpl -> submitOrderRepCheck - paramDTO.getPageId() is null val:{}", JSON.toJSONString(paramDTO));
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 没有命中切量直接返回
        if (!grayBoolSwitch(paramDTO.getUserPin())) {
            return null;
        }
        // 获取提单重复校验配置,该配置中有参数校验和输出的格式，不做太多的配置化了，只要出参和入参是活的，第二个需求可再行配置，避免过度设计
        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SUBMIT_ORDER_REP_CHECK + "_" + paramDTO.getPageId(), "");
        if (StringUtils.isBlank(duccConfig)) {
            logger.info("SubmitOrderPageServiceImpl -> submitOrderRepCheck - duccConfig is null val:{}", JSON.toJSONString(paramDTO));
            return null;
        }
        // 总共的配置
        JSONObject configJson = JSONObject.parseObject(duccConfig);
        // 配置参数
        JSONObject paramJsonObject = configJson.getJSONObject("param");
        // 参数中的场景值
        JSONObject businessSceneObj = paramJsonObject.getJSONObject(DiagOrderConstants.BUSINESS_SCENE);
        // 不在这几种场景中的不需要校验
        String businessScene = String.valueOf(paramDTO.getParams().get(DiagOrderConstants.BUSINESS_SCENE));
        if (!businessSceneObj.containsKey(businessScene)) {
            logger.info("SubmitOrderPageServiceImpl -> submitOrderRepCheck - 缺少必要配置，businessScene is null");
            return null;
        }
        // 先查询权益，如果没有命中权益就直接返回
//        if (!userInfoSDKService.isPlus(paramDTO.getUserPin())) {
//            logger.info("SubmitOrderPageServiceImpl-->submitOrderRepCheck isPlus is false");
//            return null;
//        }
        // 查询plus 权益
        List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(paramDTO.getUserPin());
        UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
        if (Objects.isNull(userBeneficialDTO)) {
            logger.info("SubmitOrderPageServiceImpl-->submitOrderRepCheck userBeneficialDTOS is null");
            return null;
        }
        // 获取对应的配置
        JSONObject businessSceneConfig = businessSceneObj.getJSONObject(businessScene);
        // 不同场景对应的参数不同
        JSONArray diagOrderListQueryParam = businessSceneConfig.getJSONArray("diagOrderListQueryParam");
        // 查询进行中的问诊单
        List<NethpDiagInfo> nethpDiagInfos = commonOrderListService.queryDiagListToES(buildDiagOrderListQuery(paramDTO, diagOrderListQueryParam));
        // 如果没有进行中的直接走你
        if (CollectionUtils.isEmpty(nethpDiagInfos)) {
            logger.info("SubmitOrderPageServiceImpl -> submitOrderRepCheck - nethpDiagInfos is null");
            return null;
        }
        // 获取result 格式
        JSONObject resultJsonObject = configJson.getJSONObject("result");
        if (null == resultJsonObject || resultJsonObject.isEmpty()) {
            logger.info("SubmitOrderPageServiceImpl-->submitOrderRepCheck resultJsonObject is null");
            return null;
        }
//        for (UserBeneficialDTO userBeneficialDTO : userBeneficialDTOS) {
//            // 说明有权益次数
//            if (UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO)) {
                for (NethpDiagInfo nethpDiagInfo : nethpDiagInfos) {
                    if (nethpDiagInfo.getInnerBusinessDataInfo() == null || !NumberUtil.isGreaterThanZero(nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene())) {
                        logger.info("SubmitOrderPageServiceImpl -> submitOrderRepCheck - nethpDiagInfo.getInnerBusinessDataInfo() or businessScene is null val:{}", JSON.toJSONString(nethpDiagInfo.getInnerBusinessDataInfo()));
                        continue;
                    }
                    InnerBusinessData innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo();
                    // 科室
                    String triageDepCode = (null == paramDTO.getParams().get("triageDepCode") ? null : String.valueOf(paramDTO.getParams().get("triageDepCode")));
                    // skuId
                    Long skuId = (null == paramDTO.getParams().get("skuId") ? null : Long.valueOf(String.valueOf(paramDTO.getParams().get("skuId"))));
                    Map<String, Object> map = new HashMap<>();
                    map.put("innerBusinessDataInfo", innerBusinessDataInfo);
                    map.put("skuId", skuId);
                    map.put("triageDepCode", triageDepCode);
                    // 命中规则
                    if (hitRule(map, resultJsonObject)) {
                        return resultJsonObject.getJSONObject("resultObj").toJavaObject(SubmitOrderRepCheckResultDTO.class);
                    }
//                }
//            }
            return null;
        }
        return null;
    }

    /**
     * 诊前AI识别用户咨询意图
     * prd: https://cf.jd.com/pages/viewpage.action?pageId=1057004957
     * @param param
     * @return AiIdentifyUserIntentResultDTO
     */
    @Override
    public AiIdentifyUserIntentResultDTO diagBeforeAiIdentifyUserIntent(AiIdentifyUserIntentParam param) {
        AiIdentifyUserIntentResultDTO aiIdentifyUserIntentResultDTO = getAiIdentifyUserIntentResultDTO(param);
        // 走老流程
        if (aiIdentifyUserIntentResultDTO.getIdentifyStatus() != null){
            return aiIdentifyUserIntentResultDTO;
        }
        Map<String, Object> paramMap = getStringObjectMap(param);
        Map<String, Object> stringObjectMap = intentIdentificationExportRpc.intentIdentification(paramMap);
        logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent,stringObjectMap={}", stringObjectMap);
        checkRegResult(param, aiIdentifyUserIntentResultDTO, stringObjectMap);
        // 走老流程
        if (aiIdentifyUserIntentResultDTO.getIdentifyStatus() != null){
            return aiIdentifyUserIntentResultDTO;
        }
        //int regResult = (int) stringObjectMap.get("regResult");
        int regResult = Integer.parseInt(stringObjectMap.get("regResult").toString());
        aiIdentifyUserIntentResultDTO.setAiOriginalResult(regResult);
        // value: 1是问客服；2是有效；不等于1&2的数值是无效哈
        // 不通过-商品咨询
        if (Objects.equals(regResult,AiIntentIdentificationEnum.ASK_CUSTOMER_SERVICE.getIdentifyStatus())) {
            // 商详入口 - 带skuId
            if (Objects.nonNull(param.getSkuId())){
                logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, ai接口返回 问客服意图1，需二次输入主诉 param={}", JSON.toJSONString(param));
                aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.ENTER_FROM_THE_BUSINESS_DETAILS_PAGE.getIdentifyStatus());
                return aiIdentifyUserIntentResultDTO;
            }
            // 非商详入口 - 不带skuId
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.NOT_NEED_AI_IDENTIFY.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        // 通过-有效主诉
        if (Objects.equals(regResult,AiIntentIdentificationEnum.VALID.getIdentifyStatus())){
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, ai接口返回 有效主诉2，继续派单 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.NOT_NEED_AI_IDENTIFY.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        // 不通过-无效主诉
        logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, ai接口返回 无效主诉0，需二次输入主诉 param={}", JSON.toJSONString(param));
        aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.INVALID_CONSULTATION.getIdentifyStatus());
        return aiIdentifyUserIntentResultDTO;
    }

    @Override
    public List<DiagCardDTO> getSubmitOrderActivity(ExchangeableResourcesParam param) {
        // 查询可兑换资源信息
        List<ActivityInfoDTO> resource = (List<ActivityInfoDTO>) commonExchangeService.exchangeableResources(param);
        if (Objects.isNull(resource)) {
            logger.info("SubmitOrderPageServiceImpl->getSubmitOrderActivity->commonExchangeNewService.exchangeableResources is null");
            return null;
        }
        List<DiagCardDTO> list = new ArrayList<>(resource.size());
        Map<String, String> url = getActivityPictureUrl();
        Map<String, BigDecimal> price = activityService.getActivityPrice();
        if (MapUtils.isEmpty(price)){
            //无价格 不可兑换
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GETSUBMITORDERACTIVITY_ERROR, String.format("关爱卡活动无对应sku，兑换列表降级不展示，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
            return null;
        }

        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAGCARD_ACTIVITYID_SKUID,"");
        JSONObject configJson = null;
        if (StringUtil.isNotBlank(config)){
            configJson = JsonUtil.parseObject(config);
        }

        for (ActivityInfoDTO activityInfoDTO : resource) {
            ActivityCouponInfoDTO activityCouponInfo = activityInfoDTO.getActivityCouponInfo();
            if (activityCouponInfo != null){
                DiagCardDTO dto = new DiagCardDTO();
                dto.setActivityId(activityInfoDTO.getActivityId());
                BigDecimal bigDecimal = price.get(activityInfoDTO.getActivityId().toString());
                if (bigDecimal == null){
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GETSUBMITORDERACTIVITY_ERROR, String.format("关爱卡活动无对应sku，兑换列表降级不展示，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
                    continue;
                }
                dto.setPrice(bigDecimal);
                String paramAndReplace = FrontParseParamterUtil.findParamAndReplace("享${discountTimes}次立减${virtualAmount}元 本单可用1次", JsonUtil.toJSONString(activityCouponInfo));
                dto.setTitleName(paramAndReplace);
                dto.setDiscountTimes(activityCouponInfo.getDiscountTimes());
                dto.setVirtualAmount(new BigDecimal(activityCouponInfo.getVirtualAmount()));
                dto.setOverlap(activityCouponInfo.getOverlap());
                dto.setExpiryDate(activityCouponInfo.getEffectiveDays());
                if (MapUtils.isNotEmpty(url)){
                    dto.setPictureUrl(url.get(activityInfoDTO.getActivityId().toString()));
                }
                dto.setActivityType(activityInfoDTO.getActivityType());
                if (Objects.nonNull(configJson)) {
                    dto.setSkuId(configJson.getLong(dto.getActivityId().toString()).toString());
                }
                list.add(dto);
            }
        }
        return list;
    }

    @Override
    public PrePopupsActsDTO getPopupsActs(String userPin, Integer businessSence) {
        String cacheKey = this.getCacheKey(userPin, businessSence);
        Set<String> diagCache = jimRedisService.sMembers(cacheKey);
        if (diagCache == null) {
            return new PrePopupsActsDTO("null");
        }
        if (diagCache.size() == 0) {
            return new PrePopupsActsDTO("null");
        } else if (diagCache.size() == 1) {
            for (String diagId : diagCache) {
                try {
                    NethpDiagInfo nethpDiagInfo = nethpDiagInfoService.queryNethpDiagInfo(Long.parseLong(diagId), userPin);
                    boolean doctorPin = com.jd.jsf.gd.util.StringUtils.isEmpty(nethpDiagInfo.getDoctorPin());
                    boolean receptionDoctorPin = com.jd.jsf.gd.util.StringUtils.isEmpty(nethpDiagInfo.getReceptionDoctorPin());
                    if (doctorPin && receptionDoctorPin) {
                        return new PrePopupsActsDTO("verticalIM", nethpDiagInfo.getPlatformDiagId(), nethpDiagInfo.getOrderId(), nethpDiagInfo.getPatientName(), DateUtil.formatDate(nethpDiagInfo.getOrderTime(), "yyyy-MM-dd HH:mm:ss"));
                    } else {
                        return new PrePopupsActsDTO("im", nethpDiagInfo.getPlatformDiagId(), nethpDiagInfo.getOrderId(), nethpDiagInfo.getPatientName(), DateUtil.formatDate(nethpDiagInfo.getOrderTime(), "yyyy-MM-dd HH:mm:ss"));
                    }
                } catch (Exception e) {
                    logger.error("SubmitOrderPageServiceImpl->getPopupsActs,序列化userDiagInfo异常：", e);
                    throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
                }
            }
            logger.error("SubmitOrderPageServiceImpl->getPopupsActs,异常的输出，理论不应该进入这里");
            return new PrePopupsActsDTO("null");
        } else if (diagCache.size() > 1) {
            return new PrePopupsActsDTO("list");
        } else {
            logger.error("SubmitOrderPageServiceImpl->getPopupsActs,异常的size大小，理论不应该进入这里");
            return new PrePopupsActsDTO("null");
        }
    }

    /**
     * 获取缓存key
     *
     * @param userPin
     * @param businessScene
     * @return
     */
    public String getCacheKey (String userPin, Integer businessScene){

        String cacheKey = RedisConstant.USER_DIAG_CACHE + userPin;
        if(businessScene != null){
            // 判断业务场景值是否家医
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DiagOrderConstants.FAMILY_DOCTOR_BUSINESS_SCENE, businessScene+"")){
                cacheKey = RedisConstant.USER_FAMILY_DIAG_CACHE + userPin;
            }
        }
        return cacheKey;
    }


    private Map<String, String> getActivityPictureUrl() {
        String urlConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SUBMITORDERPAGE_ORDERACTIVITY_PICTUREURL, "{}");
        if (StringUtil.isEmpty(urlConfig)){
            return null;
        }
        Map<String, String> mappingMap = JsonUtil.parseObject(urlConfig, Map.class);
        return mappingMap;
    }

    private void checkRegResult(AiIdentifyUserIntentParam param, AiIdentifyUserIntentResultDTO aiIdentifyUserIntentResultDTO, Map<String, Object> stringObjectMap) {
        if (MapUtils.isEmpty(stringObjectMap)) {
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, ai识别接口异常返回null，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
            return;
        }
        if (Objects.isNull(stringObjectMap.get("regResult"))) {
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, ai识别接口异常返回null，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
        }
    }

    private Map<String, Object> getStringObjectMap(AiIdentifyUserIntentParam param) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("traceId", MDC.get("PFTID"));
        paramMap.put("patientPin", param.getUserPin());
        paramMap.put("patientSex", param.getPatientSex());
        paramMap.put("diseaseDesc", param.getDiseaseDesc());
        paramMap.put("sceneCode", param.getSceneCode());
        paramMap.put("source", param.getSource());
        paramMap.put("sourceAppendMsg", param.getSourceAppendMsg());
        return paramMap;
    }

    /**
     * @param param
     * @return
     */
    private AiIdentifyUserIntentResultDTO getAiIdentifyUserIntentResultDTO(AiIdentifyUserIntentParam param) {
        AiIdentifyUserIntentResultDTO aiIdentifyUserIntentResultDTO = new AiIdentifyUserIntentResultDTO();
        // 获取问诊前AI识别用户意图支持的配置
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_BEFORE_AI_IDENTIFY_USER_INTENT_CONFIG, "");
        if (StringUtil.isBlank(stringConfig)){
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, 配置为空，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        JSONObject configJsonObject = JsonUtil.parseObject(stringConfig);
        Boolean diagAiSwitch = configJsonObject.getBoolean(BusinessConstants.DIAG_AI_SWITCH);
        // 为空想着是后期删除掉  true的时候走老流程
        if (null != diagAiSwitch && diagAiSwitch){
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, 开关打开，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        // supportScene
        String supportSceneString = configJsonObject.getString(BusinessConstants.supportScene);
        if (StringUtil.isBlank(supportSceneString)){
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, 配置为空，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        // 场景值配置list
        List<Integer> sceneConfigList = JsonUtil.parseArray(supportSceneString, Integer.class);
        // 场景 支持ai识别
        Boolean sceneSupportAiIdentify = sceneSupportAiIdentify(param, sceneConfigList);
        // 如果场景不支持
        if (!sceneSupportAiIdentify){
            logger.info("SubmitOrderPageServiceImpl -> diagBeforeAiIdentifyUserIntent, 场景不支持 不支持ai识别，走老流程 param={}", JSON.toJSONString(param));
            aiIdentifyUserIntentResultDTO.setIdentifyStatus(AiIdentifyStatusEnum.FOLLOW_THE_OLD_PROCESS.getIdentifyStatus());
            return aiIdentifyUserIntentResultDTO;
        }
        return aiIdentifyUserIntentResultDTO;
    }

    /**
     * 当前场景值支持ai识别
     * @param param
     * @param sceneConfigList
     * @return
     */
    private Boolean sceneSupportAiIdentify(AiIdentifyUserIntentParam param,  List<Integer> sceneConfigList) {
        if (null != param.getScene()){
            Integer scene = param.getScene();
            return sceneConfigList.contains(scene);
        }
        if (null != param.getCardBusinessScene()){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("isNewPage",1);
            ShowSkuResultDTO quickShowSkuInfo = orderServiceRpc.getQuickShowSkuInfo(param.getCardBusinessScene(), param.getUserPin(), jsonObject.toJSONString());
            if(quickShowSkuInfo == null){
                logger.info("SubmitOrderPageServiceImpl-->sceneSupportAiIdentify quickShowSkuInfo is null,see it as not appointBusinessScene");
                return false;
            }
            List<ShowSkuInfoDTO> showSkuInfoList = quickShowSkuInfo.getShowSkuInfoList();
            if(CollectionUtil.isEmpty(showSkuInfoList)){
                logger.info("SubmitOrderPageServiceImpl-->sceneSupportAiIdentify showSkuInfoList is null,see it as not appointBusinessScene");
                return false;
            }

            for (ShowSkuInfoDTO showSkuInfoDTO:showSkuInfoList){
                if(sceneConfigList.contains(showSkuInfoDTO.getScene())){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 命中规则
     *
     * @param map
     * @param resultJsonObject
     * @return boolean
     * 脚本：
    let diagBusinessScene = innerBusinessDataInfo.businessScene;
    let relueDiagBusinessSceneList = tuple(280, 183, 54);
    if (nil == diagBusinessScene) {return false;}
    if (348 == diagBusinessScene || 114 == diagBusinessScene) {return true;}
    let preTriageBusinessData = innerBusinessDataInfo.preTriageBusinessData;
    if (6 == diagBusinessScene) {
    if (nil != preTriageBusinessData) {
    if (nil != triageDepCode && triageDepCode == preTriageBusinessData.triageDepCode) {
    return true;
    }
    return false;
    }
    }elsif(nil != skuId && include(relueDiagBusinessSceneList, diagBusinessScene)) {
    let drugCommodityInfoInnerData = innerBusinessDataInfo.drugCommodityInfoInnerData;
    if (nil != drugCommodityInfoInnerData && nil != drugCommodityInfoInnerData.skudId) {
    if (skuId == drugCommodityInfoInnerData.skudId) {
    return true;
    }
    }
    }
    return false;
     *
     *
     */
    private boolean hitRule(Map<String, Object> map, JSONObject resultJsonObject) {
        // 获取规则
        String ruleEl = resultJsonObject.getString("resultRule");
        boolean elResult = false;
        if (StringUtil.isNotBlank(ruleEl)) {
            try {
                elResult = (Boolean) AviatorEvaluator.execute(ruleEl, map, true);
                logger.info("SubmitOrderPageServiceImpl-->getRuleTrueComponent-->key:{},ruleEl:{},result:{}", map, ruleEl, elResult);
            } catch (Exception e) {
                logger.error("SubmitOrderPageServiceImpl->getRuleTrueComponent,key:{}", map, e);
            }
        }
        return elResult;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validatePlusUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("SubmitOrderPageServiceImpl--> validatePlusUserBeneficial is error", t);
        }
        return false;
    }


    /**
     * 建立订单列表查询参数
     *
     * @param submitOrderRepCheckParamDTO 提交订单代表检查参数dto
     * @param diagOrderListQueryParam
     * @return {@link DiagOrderListQuery}
     */
    private DiagOrderListQuery buildDiagOrderListQuery(SubmitOrderRepCheckParamDTO submitOrderRepCheckParamDTO, JSONArray diagOrderListQueryParam) {
        DiagOrderListQuery diagOrderListQuery = new DiagOrderListQuery();
        diagOrderListQuery.setOffset(1);
        // 12 单是因为plus 最多下12单，如果plus的下单次数变了，严格来说这里需要修改
        diagOrderListQuery.setPageSize(12);
        diagOrderListQuery.setUserPin(submitOrderRepCheckParamDTO.getUserPin());
        diagOrderListQuery.setAcceptDiagTypes(Arrays.asList(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId()));
        diagOrderListQuery.setAcceptPayStatus(Arrays.asList(82));
        diagOrderListQuery.setAcceptDiagnoseStatus(Arrays.asList(1, 2, 17));
        diagOrderListQuery.setAcceptCancelStatus(Arrays.asList(0, 39, 40));
        diagOrderListQuery.setAcceptBusinessScene(diagOrderListQueryParam.stream().map(scene -> (Integer) scene).collect(Collectors.toList()));
        return diagOrderListQuery;
    }




    public PreDiagConfigDTO getConfigBits(ConfigBitsContext preDiagContext){

        //获取配置信息
        PreDiagConfigDTO preDiagConfigDTO =new PreDiagConfigDTO();
        preDiagConfigDTO.setSkuId(preDiagContext.getSkuId());
        PreDiagConfigDTO configurationData = preDiagConfigurationDataExportRpc.getConfigurationData(preDiagConfigDTO);
        logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig,configurationDataBySku:{}", JsonUtil.toJSONString(configurationData));
        if(configurationData == null){
            // 查询sku信息，获取三级类目
            SkuInfoVO skuInfo = productInfoRpc.getSkuInfoVO(preDiagContext.getSkuId()+"");
            logger.info("SubmitOrderPageServiceImpl-->getPreDiagConfig,skuInfo:{}", JsonUtil.toJSONString(skuInfo));
            if(skuInfo != null){
                //获取三级类目
                Integer cid = skuInfo.getCid();
                Integer goodsType = isOperateOwnBusiness(preDiagContext.getSkuId());
                logger.info("SubmitOrderPageServiceImpl,skuId:{},cid:{},goodsType:{}",preDiagContext.getSkuId(),cid,goodsType);
                if(cid != null && goodsType != null){
                    PreDiagConfigDTO preDiagConfigDTOCid =new PreDiagConfigDTO();
                    preDiagConfigDTOCid.setThirdCategoryId(Long.valueOf(cid));
                    preDiagConfigDTOCid.setSkuType(goodsType+"");
                    configurationData = preDiagConfigurationDataExportRpc.getConfigurationData(preDiagConfigDTOCid);
                    logger.info("SubmitOrderPageServiceImpl,configurationDataByCid:{}", JsonUtil.toJSONString(configurationData));
                }
            }

        }
        logger.info("SubmitOrderPageServiceImpl,configurationData:{}", JsonUtil.toJSONString(configurationData));
        return configurationData;
    }

    /**
     * 是否自营
     * @param drugSkuId
     * @return
     */
    public Integer isOperateOwnBusiness(Long drugSkuId){
        try {
            // 不要创建多个该类实例
            DBConfigReader dbconfigReader = new DBConfigReader();
            // 不要创建多个该类实例
            GoodsTypeDiscerner goodsTypeDiscernerRemote = new GoodsTypeDiscerner(dbconfigReader);
            // 返回结果就是识别出的商品类型   10：自营
            int goodsType = goodsTypeDiscernerRemote.discern(drugSkuId);
            logger.info("SubmitOrderPageServiceImpl-->isOperateOwnBusiness drugSkuId:{},goodsType{}",drugSkuId,goodsType);
            if(goodsType == 10){
                return goodsType;
            }else {
                return 0;
            }
        }catch (Exception e){
            logger.error("SubmitOrderPageServiceImpl-->isOperateOwnBusiness error",e);
        }
        return 0;
    }

    ConfigBitsDTO convertConfigBitsDTO(ConfigBits configBits){

        ConfigBitsDTO configBitsDTO = new ConfigBitsDTO();
        configBitsDTO.setConfigBitId(configBits.getConfigBitId());
        if(configBits.getInquiryGuideScene() != null){
            configBitsDTO.setInquiryGuideScene(configBits.getInquiryGuideScene());
        }
        configBitsDTO.setProfessionId(configBits.getProfessionId());
        configBitsDTO.setTitle(configBits.getTitle());
        configBitsDTO.setSubtitle(configBits.getSubtitle());
        configBitsDTO.setBenefitPoint(configBits.getBenefitPoint());
        configBitsDTO.setPrice(configBits.getPrice());
        configBitsDTO.setInitialPrice(configBits.getInitialPrice());
        configBitsDTO.setButton(configBits.getButton());
        configBitsDTO.setConfigBitImage(configBits.getConfigBitImage());
        if(configBits.getBusinessScene() != null){
            configBitsDTO.setBusinessScene(configBits.getBusinessScene());
        }

        return configBitsDTO;
    }
    /**
     * 设置卡片标签
     */
    private void setConfigBitsLabel(ConfigBitsDTO configBitsDTO,ConfigBits configBits,ConfigBitsContext preDiagContext,Map<String,JSONObject> supplementConfig) {
        logger.info("SubmitOrderPageServiceExportImpl-->setConfigBitsLabel configBits:{},preDiagContext:{}",JsonUtil.toJSONString(configBits),JsonUtil.toJSONString(preDiagContext));
        List<String> cardLabelRuleArray = configBits.getCardLabelRule();
        if(CollectionUtil.isEmpty(cardLabelRuleArray)){
            logger.info("SubmitPageSkuServiceImpl-->setConfigBitsLabel cardLabelRuleArray is null need not check");
            return;
        }
        for (String cardLabelRule : cardLabelRuleArray) {
            ConfigBitsLabelRuleService configBitsLabelRuleService = ConfigBitsLabelRuleServiceMap.get(cardLabelRule);
            if (configBitsLabelRuleService == null) {
                logger.info("SubmitPageSkuServiceImpl-->setConfigBitsLabel verify error");
                return;
            }
            if(configBitsLabelRuleService.runCheck(configBitsDTO,configBits,preDiagContext,supplementConfig)){
                break;
            }
        }
    }

    /**
     *
     * @param drugDiagOrderParamDTO
     * @param delay
     * @param appName
     * @param topic
     * @return
     */
    private DelayMessageDTO getDelayMessage(DrugDiagOrderParamDTO drugDiagOrderParamDTO,Integer delay,String appName,String topic) {
        DelayMessageDTO delayMessageDTO = new DelayMessageDTO();
        String id = String.format("submit_drug_order_%s_%s",
                drugDiagOrderParamDTO.getDrugOrderId(),drugDiagOrderParamDTO.getBusinessScene());
        Map<String, Object> map = new HashMap<>();
        map.put("drugOrderId", drugDiagOrderParamDTO.getDrugOrderId());
        map.put("userPin", drugDiagOrderParamDTO.getUserPin());
        map.put("businessScene", drugDiagOrderParamDTO.getBusinessScene());
        String body = JsonUtil.toJSONString(map);
        delayMessageDTO.setDelay(delay);
        delayMessageDTO.setCreated(System.currentTimeMillis());
        delayMessageDTO.setTtr(10);
        delayMessageDTO.setAppName(appName);
        delayMessageDTO.setTopic(topic);
        delayMessageDTO.setId(id);
        delayMessageDTO.setBody(body);
        return delayMessageDTO;
    }


    /***/
    private SkuAndCouponResultDTO getSkuAndCouponResultDTO(CardResultDTO quickShowSkuInfo, Integer channel,Integer cardScene) {
        //识别判断是否并发计算
        boolean isMoreThread = isMoreThread(quickShowSkuInfo);
        logger.info("SubmitOrderPageServiceImpl-->getSkuAndCouponResultDTO isMoreThread={}", isMoreThread);
        if (isMoreThread) {
            //多线程计算
            return getMoreThreadSkuAndCouponResult(quickShowSkuInfo,channel,cardScene);
        } else {
            //直接计算
            return getOneSkuAndCouponResult(quickShowSkuInfo,channel,cardScene);
        }
    }

    /**
     * 仅存一个，单线程执行
     */
    private SkuAndCouponResultDTO getOneSkuAndCouponResult(CardResultDTO quickShowSkuInfo, Integer channel,Integer cardScene) {

        SkuAndCouponResultDTO skuAndCouponResultDTO = new SkuAndCouponResultDTO();

        List<SkuCouponDTO> skuCouponList = new ArrayList<>();

        List<DoctorServiceCard> skuInfoList = quickShowSkuInfo.getDoctorServiceCardList();
        for (DoctorServiceCard showSkuInfoDTO : skuInfoList) {
            SkuCouponDTO couponDTO = getRecommendResult(showSkuInfoDTO, quickShowSkuInfo.getUserPin(),channel,quickShowSkuInfo,cardScene);
            skuCouponList.add(couponDTO);
        }
        skuAndCouponResultDTO.setSkuCouponList(skuCouponList);
        if (Objects.nonNull(quickShowSkuInfo.getCardExtendInfo())) {
            skuAndCouponResultDTO.setCardExtendInfo(quickShowSkuInfo.getCardExtendInfo());
        }
        return skuAndCouponResultDTO;
    }

    /**
     * 计算skuCoupon结果
     */
    private SkuCouponDTO getRecommendResult(DoctorServiceCard showSkuInfoDTO, String userPin, Integer channel,CardResultDTO quickShowSkuInfo,Integer cardScene) {
        logger.info("SubmitOrderPageServiceImpl-->getRecommendResult{} start={}", userPin, System.currentTimeMillis());

        Long skuId = showSkuInfoDTO.getSkuId();
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setSkuId(skuId);
        couponRequestDTO.setUserPin(userPin);
        couponRequestDTO.setChannel(channel);
        if (showSkuInfoDTO.getExtendsInfo() != null && showSkuInfoDTO.getExtendsInfo().containsKey("initNum")){
            couponRequestDTO.setSkuNum(Integer.valueOf(showSkuInfoDTO.getExtendsInfo().get("initNum")));
        }
        SkuCouponDTO skuCouponDTO = new SkuCouponDTO();
        skuCouponDTO.setShowSkuInfoDTO(getSkuCouponDTO(showSkuInfoDTO));
        skuCouponDTO.setCanUseCouponList(showSkuInfoDTO.getCanUseCouponList());
        skuCouponDTO.setCanNotUseCouponList(showSkuInfoDTO.getCanNotUseCouponList());
        boolean userNewCalculatePrice = this.isUserNewCalculatePrice(cardScene);
        //支持优惠券,优先展示义诊价格[老逻辑]
        if ((showSkuInfoDTO.getAutoSelectCoupon() && showSkuInfoDTO.getActivityId() == null) && !userNewCalculatePrice) {
            CouponResultVO couponResultDTO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
            skuCouponDTO.setCouponResultDTO(convertCouponResultDTO(couponResultDTO));
        }
        // 新逻辑
        if(StringUtil.isNotBlank(showSkuInfoDTO.getCouponService())){
            // 新逻辑 - 有组件时组件处理
            Map<String, Object> param = new HashMap<>();
            param.put("showSkuInfoDTO",showSkuInfoDTO);
            param.put("cardResultDTO",quickShowSkuInfo);
            param.put("couponDTO",skuCouponDTO);
            vegaService.executeScript(showSkuInfoDTO.getCouponService(), param);
        }
        // showSkuInfoDTO 中的CanUseCouponList或者CanNotUseCouponList有一个不为空，可能就需要做对象转换并向结果中赋值
        if (CollectionUtil.isNotEmpty(skuCouponDTO.getCanUseCouponList()) || CollectionUtil.isNotEmpty(skuCouponDTO.getCanNotUseCouponList())) {
            // 如果skuCouponDTO中没有CouponResultDTO，或者CouponResultDTO中既没有CanUseCouponList也没有CanNotUseCouponList，则需要做对象转换
            if (Objects.isNull(skuCouponDTO.getCouponResultDTO()) || (Objects.isNull(skuCouponDTO.getCouponResultDTO().getCanUseCouponList()) && Objects.isNull(skuCouponDTO.getCouponResultDTO().getCanNotUseCouponList()))) {
                CouponResultDTO couponResultDTO = skuCouponDTO.getCouponResultDTO();
                if (Objects.isNull(couponResultDTO)) {
                    couponResultDTO = new CouponResultDTO();
                }
                couponResultDTO.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(skuCouponDTO.getCanUseCouponList()));
                couponResultDTO.setCanNotUseCouponList(FinalPriceCouponDtoConvertor.convert(skuCouponDTO.getCanNotUseCouponList()));
                skuCouponDTO.setCouponResultDTO(couponResultDTO);
            }
        }

        logger.info("SubmitOrderPageServiceImpl-->getRecommendResult{} end={} showSkuInfoDTO={} skuCouponDTO={}", userPin, System.currentTimeMillis(), JsonUtil.toJSONStringWithDateFormat(showSkuInfoDTO), JsonUtil.toJSONStringWithDateFormat(skuCouponDTO));
        return skuCouponDTO;
    }

    /**
     * 提单卡是否使用新的价格计算逻辑处理
     * @return
     */
    private boolean isUserNewCalculatePrice(Integer cardScene){
        if(Objects.isNull(cardScene)){
            return false;
        }
        String switchConfigStr = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.SUBMIT_CARD_CALCULATE_PRICE_SWITCH, "");
        if(StringUtil.isBlank(switchConfigStr)){
            return false;
        }
        try {
            JSONObject switchConfig = JsonUtil.parseObject(switchConfigStr);
            int geSceneUserNew = switchConfig.getIntValue("geSceneUserNew");
            if(cardScene > geSceneUserNew){
                return true;
            }
            List<Integer> switchSceneList = switchConfig.getObject("switchSceneList",new TypeReference<List<Integer>>(){});
            if(switchSceneList.contains(cardScene)){
                return true;
            }
        }catch (Exception e){
            return false;
        }
        return false;
    }

    /**
     * 多线程并发执行
     */
    private SkuAndCouponResultDTO getMoreThreadSkuAndCouponResult(CardResultDTO quickShowSkuInfo, Integer channel,Integer cardScene) {
        SkuAndCouponResultDTO skuAndCouponResultDTO = new SkuAndCouponResultDTO();
        String userPin = quickShowSkuInfo.getUserPin();

        Future<SkuCouponDTO> future;
        List<Future<SkuCouponDTO>> futureList = new ArrayList<>();
        List<DoctorServiceCard> showSkuInfoList = quickShowSkuInfo.getDoctorServiceCardList();
        for (DoctorServiceCard showSkuInfoDTO : showSkuInfoList) {
            FrontCallable<SkuCouponDTO> callable = FrontCallable.get(() -> getRecommendResult(showSkuInfoDTO, userPin, channel,quickShowSkuInfo,cardScene));
            future = threadPoolTaskExecutor.submit(callable);
            futureList.add(future);
        }
        //组织返回值
        List<SkuCouponDTO> skuCouponDTOList = new ArrayList<>();
        for (Future<SkuCouponDTO> dtoFuture : futureList) {
            SkuCouponDTO futureValue = getFutureValue(dtoFuture);
            //超时导致返回为null,arrayList可以为null
            if(futureValue ==null){
                continue;
            }

            skuCouponDTOList.add(futureValue);
        }
        skuAndCouponResultDTO.setSkuCouponList(skuCouponDTOList);
        if (Objects.nonNull(quickShowSkuInfo.getCardExtendInfo())) {
            skuAndCouponResultDTO.setCardExtendInfo(quickShowSkuInfo.getCardExtendInfo());
        }
        return skuAndCouponResultDTO;
    }

    /**
     * 获取结果值
     */
    private SkuCouponDTO getFutureValue(Future<SkuCouponDTO> future) {
        if (future == null) {
            return null;
        }
        SkuCouponDTO skuCouponDTO = null;
        try {
            skuCouponDTO = future.get(500, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            logger.error("SubmitOrderPageServiceImpl-->getFutureValue", e);
        }
        return skuCouponDTO;
    }

    /**
     * 多线程计算优惠券
     * 存在过个支持优惠券sku的时候
     *
     * @param quickShowSkuInfo sku信息
     * @return
     */
    private boolean isMoreThread(CardResultDTO quickShowSkuInfo) {
        List<DoctorServiceCard> temp = new ArrayList<>();
        List<DoctorServiceCard> showSkuInfoList = quickShowSkuInfo.getDoctorServiceCardList();
        for (DoctorServiceCard showSkuInfoDTO : showSkuInfoList) {
            Boolean supportCoupon = showSkuInfoDTO.getAutoSelectCoupon();
            if (supportCoupon) {
                temp.add(showSkuInfoDTO);
            }
        }
        return temp.size() > 1;
    }

    /**
     * 参数转换
     */
    private com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO getSkuCouponDTO(DoctorServiceCard showSkuInfoDTO) {
        com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO resultSku = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO();
        resultSku.setSupportCoupon(showSkuInfoDTO.getSupportCoupon());
        resultSku.setScene(showSkuInfoDTO.getScene());
        resultSku.setSceneCode(showSkuInfoDTO.getSceneCode());
        resultSku.setSkuId(showSkuInfoDTO.getSkuId());
        resultSku.setTitle(showSkuInfoDTO.getTitle());
        resultSku.setSubtitle(showSkuInfoDTO.getSubtitle());
        resultSku.setThirdTitle(showSkuInfoDTO.getThirdTitle());
        resultSku.setPrice(showSkuInfoDTO.getPrice());
        resultSku.setOriginalPrice(showSkuInfoDTO.getOriginalPrice());
        resultSku.setDuration(showSkuInfoDTO.getDuration());
        resultSku.setRightsTotalNum(showSkuInfoDTO.getRightsTotalNum());
        resultSku.setRightsResidueNum(showSkuInfoDTO.getRightsResidueNum());
        resultSku.setBeneficialId(showSkuInfoDTO.getBeneficialId());
        resultSku.setPromotionText(showSkuInfoDTO.getPromotionText());
        resultSku.setInitialPrice(showSkuInfoDTO.getInitialPrice());
        resultSku.setRecommend(showSkuInfoDTO.getRecommend());
        resultSku.setDoctorType(showSkuInfoDTO.getDoctorType());
        resultSku.setDoctorHeadPic(showSkuInfoDTO.getDoctorHeadPic());
        resultSku.setServiceSwitch(showSkuInfoDTO.getServiceSwitch());
        resultSku.setLinePrice(showSkuInfoDTO.getLinePrice());
        resultSku.setActivityId(showSkuInfoDTO.getActivityId());
        resultSku.setShowNumber(showSkuInfoDTO.getShowNumber());
        resultSku.setSkuImage(showSkuInfoDTO.getSkuImage());
        resultSku.setBeneficialProvider(showSkuInfoDTO.getBeneficialProvider());
        resultSku.setRemainingNum(showSkuInfoDTO.getRemainingNum());
        resultSku.setDesc(showSkuInfoDTO.getDesc());
        resultSku.setCardLabel(showSkuInfoDTO.getCardLabel());
        resultSku.setCardUrl(showSkuInfoDTO.getCardUrl());
        resultSku.setExtendsInfo(showSkuInfoDTO.getExtendsInfo());
        resultSku.setCardId(showSkuInfoDTO.getCardId());
        resultSku.setOccupyCodeS(showSkuInfoDTO.getOccupyCodeS());
        resultSku.setExpId(showSkuInfoDTO.getExpId());
        resultSku.setBuriedStr(showSkuInfoDTO.getBuriedStr());
        resultSku.setSubtitleList(showSkuInfoDTO.getSubtitleList());
        resultSku.setFeeType(showSkuInfoDTO.getFeeType());
        resultSku.setExtraType(showSkuInfoDTO.getExtraType());
        resultSku.setSceneType(showSkuInfoDTO.getSceneType());
        resultSku.setExtraPrice(showSkuInfoDTO.getExtraPrice());
        resultSku.setDiscountPrice(showSkuInfoDTO.getDiscountPrice());
        resultSku.setExtendsDataInfo(showSkuInfoDTO.getExtendsDataInfo());
        resultSku.setCardName(showSkuInfoDTO.getCardName());
        resultSku.setCouponDiscountType(showSkuInfoDTO.getCouponDiscountType());
        resultSku.setCouponDiscountPrice(showSkuInfoDTO.getCouponDiscountPrice());
        return resultSku;
    }

    private PreConversationBo buildConversationBo(DiagInfoDTO diagInfo, Long departmentCode) {

        PreConversationBo conversationBo = new PreConversationBo();
        conversationBo.setSessionId(diagInfo.getPlatformDiagId().toString());
        conversationBo.setDepartmentFlag(departmentCode);

        PreDialogueBo dialogueBo = new PreDialogueBo();
        dialogueBo.setDialogueId(UUID.randomUUID().toString().replace("-", ""));
        dialogueBo.setDialogue(diagInfo.getDiseaseDesc());
        dialogueBo.setRole(DialogueRoleEnums.PATIENT.getRoleName());
        dialogueBo.setCreateTime(diagInfo.getOrderTime());
        dialogueBo.setIsSelected(Boolean.FALSE);
        conversationBo.setPreDialogueBo(dialogueBo);

        PatientBo patientBo = new PatientBo();
        patientBo.setPatientPin(diagInfo.getUserPin());
        patientBo.setPatientAge(DateUtils.birthdayToAgeInteger(diagInfo.getPatientBirthday(), diagInfo.getOrderTime()));
        patientBo.setPatientSex(diagInfo.getPatientSex());
        conversationBo.setPatientBo(patientBo);

        //此时医生未接诊，与ai侧沟通使用默认值systemDoctor
        DoctorBo doctorBo = new DoctorBo();
        doctorBo.setDoctorPin("systemDoctor");
        conversationBo.setDoctorBo(doctorBo);

        return conversationBo;
    }

}
