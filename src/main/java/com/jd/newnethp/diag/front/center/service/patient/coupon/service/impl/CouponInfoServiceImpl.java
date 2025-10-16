package com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.coupon.business.record.client.domain.CouponGlobalParam;
import com.jd.coupon.business.record.client.domain.SiteDict;
import com.jd.couponservice.client.dict.CouponAreaTypeDict;
import com.jd.couponservice.client.dict.CouponPlatformRuleDict;
import com.jd.couponservice.client.dict.FlowIdDict;
import com.jd.couponservice.client.dict.PageTypeDict;
import com.jd.couponservice.client.domain.coupon.CategoryInfo;
import com.jd.couponservice.client.domain.coupon.CouponQueryRule;
import com.jd.couponservice.client.domain.coupon.PageCondition;
import com.jd.couponservice.client.domain.coupon.VenderInfo;
import com.jd.couponservice.client.domain.param.OrderFreightParam;
import com.jd.couponservice.client.domain.param.OrderOtherParam;
import com.jd.couponservice.client.domain.param.OrderPriceParam;
import com.jd.couponservice.client.domain.param.TradeQueryParam;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponClient;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponRequestDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.*;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.CouponGeneralListResult;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeEstimateInfoParam;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.common.exchange.dto.plusexchange.PlusExchangeEstimateInfoDTO;
import com.jd.newnethp.diag.common.exchange.dto.plusexchange.PlusExchangeableResourcesDTO;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.common.exchange.service.CommonExchangeService;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.DiagSumDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.GetNethpOrderSumParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.AfterCouponAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.*;
import com.jd.newnethp.diag.front.center.service.patient.coupon.enums.FrontCouponStateEnum;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.EnumTypeExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.utils.CouponOperationUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.utils.CouponUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.coupon.CouponBatchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForDiagExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponVO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.TaskUserRewardsQueryParam;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangmeng247
 * @date 2019/11/13 14:29:26
 */
@Service
public class CouponInfoServiceImpl implements CouponInfoService {

    private final static Logger logger = LogUtil.getLogger(CouponInfoServiceImpl.class);

    /**
     * 是否标记过新人类型
     */
    private static final Long MARK_RECEIVE_TYPE = 21L;
    /**
     * map类型
     */
    private static final TypeReference<LinkedHashMap<String, SimpleCouponInfoDTO>> SIMPLERX_COUPON_TYPE = new TypeReference<LinkedHashMap<String, SimpleCouponInfoDTO>>() {};

    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    CouponRpc couponRpc;
    @Autowired
    OrderServiceRpc orderServiceRpc;
    @Autowired
    ProductInfoRpc productInfoRpc;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private RightsService rightsService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private ActivityCouponService activityCouponService;
    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;
    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;
    /**
     * 主数据医生查询RPC
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private AfterCouponAsyncService afterCouponAsyncService;
    @Autowired
    private CouponBatchExportServiceRpc couponBatchExportServiceRpc;
    /**
     * man端查询枚举
     */
    @Resource
    private EnumTypeExportRpc enumTypeExportRpc;

    @Autowired
    private CommonExchangeService commonExchangeService;

    @Autowired
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    /**
     * 活动位ID,表示从京东健康app下单的订单
     */
    public static final Long DS_HEALTH_APP_PLACE_ID = 1580882392661L;

    @Autowired
    private NethpCouponExport nethpCouponExport;

    /**
     * 新用户判断服务
     */
    @Autowired
    private NewUserService newUserService;

    @Autowired
    private DoctorInfoForDiagExportServiceRpc doctorInfoForDiagExportServiceRpc;

    /**
     * 获取优惠券列表
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    public CouponResultVO getCouponsList(CouponRequestDTO couponRequestDTO) {
        //查询缓存
        Map<String, SimpleCouponInfoDTO> cachedCoupons = getCacheCoupon(couponRequestDTO);
        SkuInfoVO skuInfoVO = getSkuInfo(couponRequestDTO);
        //查询优惠券参数1
        TradeQueryParam tradeQueryParam = createTradeQueryParam(couponRequestDTO, cachedCoupons, null,skuInfoVO);
        if (CollectionUtil.isEmpty(tradeQueryParam.getCategoryInfoSet())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "findAllCoupons tradeQueryParam categoryInfoSet is null");
        }

        //查询优惠券参数2
        PageCondition pageCondition = new PageCondition();
        pageCondition.setPageTypeDict(PageTypeDict.ALL);
        pageCondition.setPageSize(200);
        pageCondition.setPage(1);

        //查询优惠券
        CouponResultVO couponResultVO = couponRpc.findAllCoupons(tradeQueryParam,pageCondition,skuInfoVO);

        //带上缓存的信息
        if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
            for (SimpleCouponInfoDTO simpleRxCoupon : cachedCoupons.values()) {
                couponResultVO.getCacheCoupons().add(simpleRxCoupon);
            }
        }
        if (skuInfoVO.getSkuNum() == null){
            skuInfoVO.setSkuNum(1);
        }
        couponResultVO.setOrderDueSum(skuInfoVO.getJdPrice().multiply(BigDecimal.valueOf(skuInfoVO.getSkuNum())));

        return couponResultVO;
    }

    /**
     * 智能选券
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    public CouponResultVO recommendUsableCoupons(CouponRequestDTO couponRequestDTO) {
        //查询缓存
        Map<String, SimpleCouponInfoDTO> cachedCoupons = getCacheCoupon(couponRequestDTO);
        SkuInfoVO skuInfoVO = getSkuInfo(couponRequestDTO);
        //查询优惠券参数1
        TradeQueryParam tradeQueryParam = createTradeQueryParam(couponRequestDTO, cachedCoupons, null,skuInfoVO);
        if (CollectionUtil.isEmpty(tradeQueryParam.getCategoryInfoSet())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "findAllCoupons tradeQueryParam categoryInfoSet is null");
        }

        //查询优惠券参数2
        PageCondition pageCondition = new PageCondition();
        pageCondition.setPageTypeDict(PageTypeDict.ALL);
        pageCondition.setPageSize(200);
        pageCondition.setPage(1);

        SelectCouponResult selectCouponResult = couponRpc.recommendUsableCoupons(tradeQueryParam,pageCondition,skuInfoVO);

        for (CouponInfoDTO couponInfoDTO : selectCouponResult.getCouponInfoDTOList()) {
            CouponUtil.translateSelectedCoupon(cachedCoupons, couponInfoDTO, tradeQueryParam.getOrderPriceParam().getSkuAfterPromotionPrice());
        }

        logger.info("CouponInfoServiceImpl-->recommendUsableCoupons-->cachedCoupons:{}", JsonUtil.toJSONString(cachedCoupons));

        reCacheCoupons(couponRequestDTO, selectCouponResult, cachedCoupons);

        tradeQueryParam = createTradeQueryParam(couponRequestDTO, cachedCoupons, null,skuInfoVO);
        //查询列表
        CouponResultVO couponResultVO = couponRpc.findAllCoupons(tradeQueryParam,pageCondition,skuInfoVO);
        //带上缓存的信息
        if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
            for (SimpleCouponInfoDTO simpleRxCoupon : cachedCoupons.values()) {
                couponResultVO.getCacheCoupons().add(simpleRxCoupon);
            }
        }
        if (skuInfoVO.getSkuNum() == null){
            skuInfoVO.setSkuNum(1);
        }
        couponResultVO.setOrderDueSum(skuInfoVO.getJdPrice().multiply(BigDecimal.valueOf(skuInfoVO.getSkuNum())));
        return couponResultVO;
    }

    /**
     * 选中优惠券
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    public CouponResultVO selectCoupon(CouponRequestDTO couponRequestDTO) {
        SkuInfoVO skuInfoVO = getSkuInfo(couponRequestDTO);
        //查询优惠券参数1
        TradeQueryParam tradeQueryParam = createTradeQueryParam(couponRequestDTO, null, null,skuInfoVO);
        //查询单张优惠券信息
        tradeQueryParam.setOrderOtherParam(null);
        if (CollectionUtil.isEmpty(tradeQueryParam.getCategoryInfoSet())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "findAllCoupons tradeQueryParam categoryInfoSet is null");
        }

        //查询单张优惠券信息
        CouponInfoDTO couponInfoDTO = couponRpc.findCouponsByIds4MainTrade(couponRequestDTO.getCouponId(),tradeQueryParam,skuInfoVO);
        if (couponInfoDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        //查询缓存
        Map<String, SimpleCouponInfoDTO> cachedCoupons = getCacheCoupon(couponRequestDTO);
        tradeQueryParam = createTradeQueryParam(couponRequestDTO, cachedCoupons, couponInfoDTO,skuInfoVO);
        //验证单张优惠券是否可选
        SelectCouponResult selectCouponResult = couponRpc.checkOrderSelectedCoupons(tradeQueryParam,skuInfoVO);
        //处理选中缓存，如果本次选中不成功，需要删除cachedCoupons中的值
        reCacheCoupons(couponRequestDTO, selectCouponResult, cachedCoupons);

        if (selectCouponResult != null && CollectionUtil.isNotEmpty(selectCouponResult.getCouponInfoDTOList()) && selectCouponResult.isSuccess()) {
            //选中成功，重新查询
            tradeQueryParam = createTradeQueryParam(couponRequestDTO, cachedCoupons, null,skuInfoVO);

            //查询优惠券参数2
            PageCondition pageCondition = new PageCondition();
            pageCondition.setPageTypeDict(PageTypeDict.ALL);
            pageCondition.setPageSize(200);
            pageCondition.setPage(1);

            CouponResultVO couponResultVO = couponRpc.findAllCoupons(tradeQueryParam,pageCondition,skuInfoVO);
            //带上缓存的信息
            if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
                for (SimpleCouponInfoDTO simpleRxCoupon : cachedCoupons.values()) {
                    couponResultVO.getCacheCoupons().add(simpleRxCoupon);
                }
            }
            if (skuInfoVO.getSkuNum() == null){
                skuInfoVO.setSkuNum(1);
            }
            couponResultVO.setOrderDueSum(skuInfoVO.getJdPrice().multiply(BigDecimal.valueOf(skuInfoVO.getSkuNum())));
            return couponResultVO;
        } else {
            logger.warn("CouponInfoServiceImpl-->selectCoupon checkOrderSelectedCoupons error | couponRequestDTO = {}",
                    JsonUtil.toJSONStringWithDateFormat(couponRequestDTO));
            if (selectCouponResult != null && "118".equals(selectCouponResult.getCode())) {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SELECT_COUPONS_ERROR);
            } else if(selectCouponResult != null && "111".equals(selectCouponResult.getCode())){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SELECT_JING_DONG_COUPONS_ERROR);
            } else if(selectCouponResult != null && "120".equals(selectCouponResult.getCode())){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SELECT_DONG_COUPONS_ERROR);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.COUPONS_ERROR);
            }
        }
    }

    private SkuInfoVO getSkuInfo(CouponRequestDTO couponRequestDTO) {
        if (couponRequestDTO.getSkuId() == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Long skuId = couponRequestDTO.getSkuId();
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(skuId.toString());
        if (skuInfoVO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        BigDecimal jdPrice = orderServiceRpc.getSkuJdPrice(skuId);
        skuInfoVO.setJdPrice(jdPrice);
        skuInfoVO.setSkuNum(couponRequestDTO.getSkuNum());

        return skuInfoVO;
    }

    /**
     * 反选中优惠券
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    public CouponResultVO unSelectCoupon(CouponRequestDTO couponRequestDTO) {
        //首先删除缓存中本次反选的优惠券
        unSelectCouponInCache(couponRequestDTO);
        CouponResultVO couponResultDTO = getCouponsList(couponRequestDTO);
        return couponResultDTO;
    }



    /**
     * 清空优惠券缓存信息,失败默认会重试一次
     *
     * @param couponRequestDTO
     */
    @Override
    public void flushCache(CouponRequestDTO couponRequestDTO) {
        if (StringUtil.isBlank(couponRequestDTO.getUserPin()) || couponRequestDTO.getSkuId() == null) {
            return;
        }

        try {
            jimRedisService.del(getCouponCacheKey(couponRequestDTO));
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl-->flushCacheCoupon unknown error! | userPin:{},skuId:{}",
                    couponRequestDTO.getUserPin(),couponRequestDTO.getSkuId(), e);

            try {
                jimRedisService.del(getCouponCacheKey(couponRequestDTO));
            } catch (Exception t) {
                logger.error("CouponInfoServiceImpl-->flushCacheCoupon retry unknown error! | userPin:{},skuId:{}",
                        couponRequestDTO.getUserPin(),couponRequestDTO.getSkuId(), t);
            }
        }
    }


    /**
     * 获取缓存中数据
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    public CouponCacheInfoDTO getCouponCache(CouponRequestDTO couponRequestDTO) {
        Map<String, SimpleCouponInfoDTO> cachedCoupons = getCacheCoupon(couponRequestDTO);
        CouponCacheInfoDTO couponCacheInfoDTO = new CouponCacheInfoDTO();
        List<SimpleCouponInfoDTO> simpleCouponInfoDTOList = new ArrayList<>();
        BigDecimal discount = BigDecimal.ZERO;
        if (MapUtils.isNotEmpty(cachedCoupons)) {
            for (Map.Entry<String, SimpleCouponInfoDTO> entry : cachedCoupons.entrySet()) {
                discount = discount.add(entry.getValue().getDiscount());
                simpleCouponInfoDTOList.add(entry.getValue());
            }
        }
        couponCacheInfoDTO.setDiscount(discount);
        couponCacheInfoDTO.setSimpleCouponInfoDTOList(simpleCouponInfoDTOList);
        return couponCacheInfoDTO;
    }

    /**
     * 优惠券打标签
     *
     * @param userPin
     * @param skuCouponDTO
     * @return
     */
    @Override
    public void setCouponTag(String userPin, SkuCouponDTO skuCouponDTO) {
        try {
            String configInfo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_COUPON_TAG_CONFIGINFO,"{\"isSearch\":true,\"activityType\":\"4\",\"tenantType\":\"JD8888\",\"labelTag\":{\"100\":\"plus\",\"100-1\":\"plus\",\"100-2\":\"plus\"}}");
            CouponTagConfigInfo couponTagConfigInfo = JsonUtil.parseObject(configInfo,CouponTagConfigInfo.class);
            CouponResultDTO couponResultDTO = skuCouponDTO.getCouponResultDTO();
            if (null != couponResultDTO && CollectionUtils.isNotEmpty(couponResultDTO.getAvailableCoupons()) && couponTagConfigInfo!=null && couponTagConfigInfo.getSearch()){
                //优惠券标签
                Map<String,String> CouponIdTag = getCouponIdTag(userPin,couponTagConfigInfo);
                for (CouponInfoDTO couponInfoDTO : skuCouponDTO.getCouponResultDTO().getAvailableCoupons()){
                    if (CouponIdTag.get(couponInfoDTO.getId())!=null){
                        couponInfoDTO.setCouponTag(CouponIdTag.get(couponInfoDTO.getId()));
                    }else {
                        if (couponTagConfigInfo.getLabelTag()!=null){
                            couponInfoDTO.setCouponTag(couponTagConfigInfo.getLabelTag().get(couponInfoDTO.getUserLabel()));
                        }
                    }
                }
            }
        }catch (Throwable throwable){
            logger.error("SubmitOrderPageExportImpl-->setCouponTag,unknown error", throwable);
        }
    }

    @Override
    public List<CouponTemplateVO> queryNewUserCouponShow(String userPin, String tenantType) {
        List<CouponTemplateVO> result = Lists.newArrayListWithCapacity(8);
        try {

            // 试金石实验，true展示券并执行领券逻辑，false直接返回空集合
            if (!this.getNewUserCouponAbResult(userPin)) {
                return result;
            }

            // 查询新人活动优惠券信息
            List<ActivityInfoDTO> activityInfoDTOList = this.queryNewUserActivityCoupon(tenantType);
            if (CollectionUtil.isEmpty(activityInfoDTOList)) {
                logger.info("CouponInfoServiceImpl->queryNewUserCouponShow->activity is null");
                return result;
            }

            // 判断新人活动发券条件：新人+未领取过新人优惠券
            Boolean judgeSendCouponResult = this.judgeSendCoupon(userPin);
            Boolean sendCouponResult = false;
            if (judgeSendCouponResult) {
                // 发券逻辑
                sendCouponResult = this.sendCoupon(userPin);
                if (!sendCouponResult) {
                    return result;
                }
            }

            // 查询发券记录，获取发送成功的券,获取券的有效期和券状态信息
            Map<Long, Map<String, Object>> couponInfo = this.getCouponInfo(userPin);
            if (MapUtils.isEmpty(couponInfo)) {
                return result;
            }

            // 判断券是否在展示周期（可用券的最大截止时间）
            Long maxUsableTime = (Long) couponInfo.values().stream().filter(Objects::nonNull).max(Comparator.comparing(m -> (Long) m.get("endTime"))).map(m -> m.get("endTime")).orElse(0);
            if (maxUsableTime < System.currentTimeMillis()) {
                return result;
            }

            // 标记领取优惠券
            if (sendCouponResult) {
                rightsService.markNewUserCouponAndSendMsg(userPin);
            }

            // 处理返回的优惠券信息
            this.processCoupon(activityInfoDTOList, couponInfo, result);

            // 券排序规则 未使用>未生效>已使用>已过期 同一状态下按照到期时间长短排，endTime越小的排在越前面
            result.sort((o1, o2) -> {
                int i = o1.getCouponStatus() - o2.getCouponStatus();
                if (i == 0) {
                    return (int) (o1.getEndTime() - o2.getEndTime());
                }
                return i;
            });

        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl->queryNewUserCouponShow->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_NEW_USER_COUPON_EXECUTE_MARKETING_ACTIVITY, String.format("通天塔查询新用户活动优惠券异常，traceId=%s，异常=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return result.size() > 5 ? result.subList(0, 4) : result;
    }

    /**
     * 判断新人活动发券条件：新人+未领取过新人优惠券
     *
     * @param userPin 用户pin
     * @return 判断结果
     */
    @Override
    public Boolean judgeSendCoupon(String userPin) {
        logger.info("CouponInfoServiceImpl->judgeSendCoupon->userPin={}", userPin);
        // 查询是否标记过领取新人券
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(MARK_RECEIVE_TYPE);
        UserOperateMarkDTO operateResult = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        if (Objects.nonNull(operateResult)) {
            return false;
        }
        // 判断是否为新人（是否下过可运营问诊单、是否plus、是否发放过新人权益）
        Boolean isNewUser = orderRightsExportRpc.isNewUser(userPin);
        if (!isNewUser) {
            return false;
        }
        return true;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl.CouponInfoServiceImpl.queryCouponList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponOperationDTO queryCouponList(String userPin, Integer channel, Long skuId, String tenantId) {
        logger.info("CouponInfoServiceImpl->queryCouponList->userPin={}, channel={}, skuId={}, tenantId={}", userPin, channel, skuId, tenantId);
        CouponRequestDto couponRequestDto = this.buildCouponRequest(null, channel);
        RxCouponDto rxCouponDto = couponRpc.recommendUsableCoupons(couponRequestDto, userPin, channel);
        if (Objects.isNull(rxCouponDto)) {
            return null;
        }
        CouponOperationDTO couponOperation = CouponOperationUtil.buildCouponOperationDTO(rxCouponDto, duccUtil);
        setCouponTag(userPin,couponOperation);
        logger.info("CouponInfoServiceImpl->queryCouponList->couponOperation={}", JsonUtil.toJSONString(couponOperation));
        return couponOperation;
    }
    @Override
    @JProfiler(jKey = UmpEndPointConstant.COUPON_INFO_SERVICE_BUILD_PLUS_EXCHANGE_COUPON_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO buildPlusExchangeCouponInfo(CouponRequestDTO couponRequest) {
        try {
            com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO couponInfo = new com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO();
            // 查询可兑换资源信息
            ExchangeableResourcesParam param = new ExchangeableResourcesParam();
            param.setUserPin(couponRequest.getUserPin());
            param.setSkuId(couponRequest.getSkuId());
            param.setTenantId(couponRequest.getTenantId());
            param.setDoctorId(couponRequest.getDoctorId());
            param.setExchangeScene("plusExchange");
            PlusExchangeableResourcesDTO resource = (PlusExchangeableResourcesDTO) commonExchangeService.exchangeableResources(param);
            if (Objects.isNull(resource)) {
                logger.info("CouponInfoServiceImpl->buildCouponInfo->commonExchangeNewService.exchangeableResources is null");
                Profiler.businessAlarm(UmpCustomKeyConstant.BUILD_PLUS_EXCHANGE_COUPONINFO_ERROR, String.format("构建plus权益兑换券信息-查询可兑换资源信息异常, logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            // 查询兑换预估信息
            ExchangeEstimateInfoParam estimateInfoPparam = new ExchangeEstimateInfoParam();
            estimateInfoPparam.setUserPin(couponRequest.getUserPin());
            estimateInfoPparam.setSkuId(couponRequest.getSkuId());
            estimateInfoPparam.setTenantId(couponRequest.getTenantId());
            estimateInfoPparam.setDoctorId(couponRequest.getDoctorId());
            estimateInfoPparam.setExchangeScene("plusExchange");
            PlusExchangeEstimateInfoDTO plusExchangeEstimateInfo = (PlusExchangeEstimateInfoDTO) commonExchangeService.exchangeEstimateInfo(estimateInfoPparam);
            if (Objects.isNull(plusExchangeEstimateInfo)) {
                logger.error("CouponInfoServiceImpl->buildCouponInfo->commonExchangeNewService.exchangeEstimateInfo is null");
                Profiler.businessAlarm(UmpCustomKeyConstant.BUILD_PLUS_EXCHANGE_COUPONINFO_ERROR, String.format("构建plus权益兑换券信息-查询兑换后预估信息异常, logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            couponInfo.setPlusTimes(resource.getPlusTimes());
            couponInfo.setId(String.valueOf(resource.getBatchId()));

            // int类型券批次id字段已废弃，过度阶段新增开关，发现问题可重新予以赋值，默认为关闭不赋值
            if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "int_type_batch_id_using", false)) {
                try {
                    couponInfo.setBatchId(Integer.parseInt(resource.getBatchId()));
                } catch (Exception e) {
                    logger.error("CouponInfoServiceImpl->buildCouponInfo->Integer.parseInt error=", e);
                }
            }
            // 使用新的批次id batchIdStr
            couponInfo.setBatchIdStr(String.valueOf(resource.getBatchId()));

            couponInfo.setCouponStyle(resource.getCouponStyle());
            couponInfo.setDiscountFactor(resource.getDiscountFactor());
            couponInfo.setDiscount(new BigDecimal(String.valueOf(resource.getDiscount())));
            couponInfo.setQuota(resource.getQuota());
            couponInfo.setCouponFrontType(1);
            couponInfo.setCardTitle(resource.getCardTitle());
            couponInfo.setCardDesc(resource.getCardDesc());
            couponInfo.setCardSecondDesc(resource.getCardSecondDesc());
            couponInfo.setEstimateCouponAmount(plusExchangeEstimateInfo.getEstimateCouponAmount());
            logger.info("CouponInfoServiceImpl -> buildPlusExchangeCouponInfo, couponInfo={}", JsonUtil.toJSONString(couponInfo));
            return couponInfo;
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl->buildCouponInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.BUILD_PLUS_EXCHANGE_COUPONINFO_ERROR, String.format("构建plus权益兑换券信息异常, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    /**
     * 查询plus权益兑换卡
     * 可兑换的权益卡，进行兑换，
     *
     * @param couponRequestDTO
     * @param request
     * @return
     */
    @Override
    public CouponOperationDTO queryJdPlusBetReCard(CouponRequestDTO couponRequestDTO, Map request) {
        logger.info("[CouponInfoServiceImpl-->queryJdPlusBetReCard]: couponRequestDTO={}", JsonUtil.toJSONString(couponRequestDTO));
        CouponOperationDTO couponResultVO = new CouponOperationDTO();
        try {
            return getCouponOperationDTO(couponRequestDTO, couponResultVO);
        } catch (Exception e) {
            logger.error("[CouponInfoServiceImpl-->queryJdPlusBetReCard]:error", e);
        }
        logger.info("[CouponInfoServiceImpl-->queryJdPlusBetReCard]:result={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }

    @Override
    public DiagSumDTO getNethpOrderSum(GetNethpOrderSumParam param) {
        logger.info("CouponInfoServiceImpl->getNethpOrderSum->param={}", JsonUtil.toJSONString(param));
        DiagSumDTO diagSumDTO = new DiagSumDTO();
        BigDecimal orderDueSum = BigDecimal.ZERO;
        BigDecimal couponSum = BigDecimal.ZERO;
        BigDecimal orderSum = BigDecimal.ZERO;
        Integer skuNum = 1;
        if ( Objects.nonNull(param.getSkuNum()) && param.getSkuNum() > 0){
            skuNum = param.getSkuNum();
        }
        try {
            // 查询商品原价
            BigDecimal originPrice = BigDecimal.ZERO;
            DoctorDiagDTO doctorDetailById = doctorInfoForDiagExportServiceRpc.getDoctorDetailBySkuId(param.getSkuId());
            List<DoctorSKUDTO> skus = doctorDetailById.getSkus();
            if (CollectionUtils.isNotEmpty(skus)) {
                for (DoctorSKUDTO doctorSKUDTO : skus) {
                    if (param.getSkuId().equals(doctorSKUDTO.getSkuId())) {
                        originPrice = doctorSKUDTO.getOriginPrice();
                    }
                }
            }
            orderDueSum = originPrice.multiply(BigDecimal.valueOf(skuNum));
            if (orderDueSum.compareTo(BigDecimal.ZERO) > 0){
                // 支付金额大于0获取使用券金额
                List<SimpleRxCouponDto> couponCache = couponRpc.getCouponCache(param.getUserPin(), param.getChannel());
                if (CollectionUtil.isNotEmpty(couponCache)) {
                    for (SimpleRxCouponDto simpleRxCouponDto : couponCache) {
                        couponSum = couponSum.add(simpleRxCouponDto.getDiscount());
                    }
                }
            }
            orderSum = orderDueSum.subtract(couponSum);
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl->getNethpOrderSum->error", e);
        }
        diagSumDTO.setOrderDueSum(orderDueSum);
        diagSumDTO.setCouponSum(couponSum);
        diagSumDTO.setOrderSum(orderSum);
        logger.info("CouponInfoServiceImpl->getNethpOrderSum->restObj={}", JsonUtil.toJSONString(diagSumDTO));
        return diagSumDTO;
    }

    /**
     * 选中优惠券
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl.CouponInfoServiceImpl.chooseCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponOperationDTO chooseCoupon(CouponRequestDTO couponRequestDTO, Map request) {
        logger.info("[CouponInfoServiceImpl-->chooseCoupon]: couponRequestDTO={}", JsonUtil.toJSONString(couponRequestDTO));
        CouponOperationDTO couponResultVO = null;
        try {
            CouponRequestDto couponRequestDto = buildCouponRequestDto(couponRequestDTO);
            CouponClient couponClient = buildCouponClient(couponRequestDTO);
            RxCouponDto dto = couponRpc.chooseCoupon(couponRequestDto, couponClient);
            if (dto != null) {
                couponResultVO = CouponOperationUtil.buildCouponOperationDTO(dto, duccUtil);
                setCouponTag(couponRequestDTO.getUserPin(),couponResultVO);
                return couponResultVO;
            }
        } catch (Exception e) {
            logger.error("[CouponInfoServiceImpl-->chooseCoupon]:error", e);
        }
        logger.info("[CouponInfoServiceImpl-->chooseCoupon]:couponResultVO={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }

    /**
     * 反选中优惠券
     *
     * @param couponRequestDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl.CouponInfoServiceImpl.cancelCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponOperationDTO cancelCoupon(CouponRequestDTO couponRequestDTO, Map request) {
        logger.info("[CouponInfoServiceImpl-->cancelCoupon]: couponRequestDTO={}", JsonUtil.toJSONString(couponRequestDTO));
        CouponOperationDTO couponResultVO = null;
        try {
            CouponRequestDto couponRequestDto = buildCouponRequestDto(couponRequestDTO);
            CouponClient couponClient = buildCouponClient(couponRequestDTO);
            RxCouponDto dto = couponRpc.cancelCoupon(couponRequestDto, couponClient);
            if (dto != null) {
                couponResultVO = CouponOperationUtil.buildCouponOperationDTO(dto, duccUtil);
                setCouponTag(couponRequestDTO.getUserPin(),couponResultVO);
                return couponResultVO;
            }
        } catch (Exception e) {
            logger.error("[CouponInfoServiceImpl-->cancelCoupon]:error", e);
        }
        logger.info("[CouponInfoServiceImpl-->cancelCoupon]:result={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }

    private CouponOperationDTO getCouponOperationDTO(CouponRequestDTO couponRequestDTO, CouponOperationDTO couponResultVO) {
        if (Objects.nonNull(couponRequestDTO.getSkuId())) {
            com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO couponInfo = this.buildPlusExchangeCouponInfo(couponRequestDTO);
            if (Objects.nonNull(couponInfo)) {
                if (CollectionUtil.isEmpty(couponResultVO.getAvailableCoupons())) {
                    couponResultVO.setAvailableCoupons(new ArrayList<>());
                }
                // plus权益兑换卡片放到第一
                couponResultVO.getAvailableCoupons().add(0, couponInfo);
                // plus兑换卡漏出监控
                UmpUtil.getInstance().startAndEnd("PLUS_EXCHANGE_CARD_SHOW_COUNT");
            }
        }
        logger.info("CouponInfoServiceImpl->getCouponOperationDTO->couponResultVO={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }


    private CouponOperationDTO getRxCouponDtoByNethpCoupon(CouponRequestDTO couponRequestDTO, Map request) {
        logger.info("CouponInfoServiceImpl -> cancelCoupon, couponRequestDTO={},request={}", JsonUtil.toJSONString(couponRequestDTO),JsonUtil.toJSONString(request));
        Result<com.jd.newnethp.diag.patient.center.export.core.dto.coupon.RxCouponDto> result = nethpCouponExport.selectCoupon(request);
        try {
            logger.info("CouponInfoServiceImpl.getRxCouponDtoByNethpCoupon rpc before,param={}",JsonUtil.toJSONString(result));
            if (result != null && result.getCode() != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())
                    && result.getData() != null){
                return CouponOperationUtil.buildRxCouponDto(result.getData());
            }
        } catch (Exception e) {
            logger.error("LbsServiceRpcImpl.getDivisionByP2p is error",e);
        }
        return null;
    }

    private CouponOperationDTO unSelectCoupon(CouponRequestDTO couponRequestDTO, Map request) {
        logger.info("CouponInfoServiceImpl -> cancelCoupon, couponRequestDTO={},request={}", JsonUtil.toJSONString(couponRequestDTO),JsonUtil.toJSONString(request));
        Result<com.jd.newnethp.diag.patient.center.export.core.dto.coupon.RxCouponDto> result = nethpCouponExport.unSelectCoupon(request);
        try {
            logger.info("CouponInfoServiceImpl.getRxCouponDtoByNethpCoupon rpc before,param={}",JsonUtil.toJSONString(result));
            if (result != null && result.getCode() != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())
                    && result.getData() != null){
                return CouponOperationUtil.buildRxCouponDto(result.getData());
            }
        } catch (Exception e) {
            logger.error("LbsServiceRpcImpl.getDivisionByP2p is error",e);
        }
        return null;
    }

    /**
     * 构建CouponRequestDto
     *
     * @param couponRequestDTO couponId 可空
     * @return
     */
    private CouponRequestDto buildCouponRequestDto(CouponRequestDTO couponRequestDTO) {
        CouponRequestDto couponRequestDto = new CouponRequestDto();
        couponRequestDto.setId(couponRequestDTO.getCouponId());
        couponRequestDto.setLocationId(BusinessConstants.NETHPDIAG_CART_LOCATIONID);
        couponRequestDto.setOrderKey(BusinessConstants.NETHPDIAG_COMMONCOUPON_ORDERKEY);
        if (Integer.valueOf(11).equals(couponRequestDTO.getChannel())){
            couponRequestDto.setPlaceId(DS_HEALTH_APP_PLACE_ID);
        }
        return couponRequestDto;
    }

    /**
     * 构建CouponClient
     *
     * @param couponRequestDTO
     * @return
     */
    private CouponClient buildCouponClient(CouponRequestDTO couponRequestDTO) {
        String inetAddressNoException = IpUtil.getInetAddressNoException(true);
        if (StringUtil.isBlank(inetAddressNoException)) {
            inetAddressNoException = "127.0.0.1";
        }
        CouponClient couponClient = new CouponClient();
        couponClient.setUserPin(couponRequestDTO.getUserPin());
        couponClient.setChannel(enumTypeExportRpc.getJdChannel(couponRequestDTO.getChannel()));
        couponClient.setUserIp(inetAddressNoException);
        couponClient.setOrderKey(BusinessConstants.NETHPDIAG_COMMONCOUPON_ORDERKEY);
        return couponClient;
    }

    /**
     * 构建券请求参数
     *
     * @param couponId 券id
     * @param channel 渠道
     * @return 请求对象
     */
    private CouponRequestDto buildCouponRequest(String couponId, Integer channel) {
        CouponRequestDto couponRequestDto = new CouponRequestDto();
        couponRequestDto.setId(couponId);
        couponRequestDto.setLocationId(CouponConstant.NETHPDIAG_CART_LOCATIONID);
        couponRequestDto.setOrderKey(CouponConstant.NETHPDIAG_COMMONCOUPON_ORDERKEY);
        if (Objects.nonNull(channel) && Integer.valueOf(11).equals(channel)){
            couponRequestDto.setPlaceId(DS_HEALTH_APP_PLACE_ID);
        }
        return couponRequestDto;
    }

    /**
     * 报道医生医生、轮次数量
     *
     * @param userPin
     * @return
     */
    @Override
    public DoctorRoundDTO queryDoctorRoundNum(String userPin) {

        DoctorRoundDTO dto = new DoctorRoundDTO(ScanDoctorConstants.DOCTOR_ROUND_NUM, ScanDoctorConstants.DOCTOR_ROUND_NUM);
        // 根据userPin查询报道医生，获取diagId（订单id）
        List<FirstOrderRightsDTO> firstOrderRights = firstOrderRightsRpc.getFirstOrderRights(userPin, null);
        logger.info("CouponInfoServiceImpl->queryDoctorRoundNum -> firstOrderRights={}",  JsonUtil.toJSONString(firstOrderRights));
        if (CollectionUtil.isEmpty(firstOrderRights)) {
            return dto;
        }
        // 根据userPin和diagId查询订单 获取sid集合 (rpc接口限制十条)
        // 取最新的报道医生
        firstOrderRights.sort(Comparator.comparing(FirstOrderRightsDTO::getCreateTime).reversed());
        List<Long> diagIds = firstOrderRights.stream().limit(10).map(FirstOrderRightsDTO::getDiagId).collect(Collectors.toList());
        List<Map<String, Object>> diagInfoListMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
        logger.info("CouponInfoServiceImpl->queryDoctorRoundNum -> diagInfoListMap={}",  JsonUtil.toJSONString(diagInfoListMap));
        List<String> sids = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(diagInfoListMap)) {
            for (Map<String, Object> diagInfoMap : diagInfoListMap) {
                if (Objects.isNull(diagInfoMap.get("innerBusinessData"))) {
                    continue;
                }
                JSONObject jsonObject = JsonUtil.parseObject(String.valueOf(diagInfoMap.get("innerBusinessData")));
                String sid;
                // 以gid为准
                if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("gid"))) {
                    sid = jsonObject.get("gid").toString();
                } else if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("sid"))) {
                    sid = jsonObject.get("sid").toString();
                } else {
                    continue;
                }
                sids.add(sid);
            }
        }
        if (CollectionUtil.isEmpty(sids)) {
            return dto;
        }
        // 根据sid和tenantType查询追问包
        List<RightsPackageDTO> followUpPackageBatch = rightsPackageExportRpc.getFollowUpPackageBatch(sids, "JD8888");
        logger.info("CouponInfoServiceImpl->queryDoctorRoundNum -> followUpPackageBatch={}",  JsonUtil.toJSONString(followUpPackageBatch));
        if (CollectionUtil.isEmpty(followUpPackageBatch)) {
            return dto;
        }
        // 计算轮次总和
        List<RightsPackageDTO> rightsPackageList = followUpPackageBatch.stream().filter(rightsPackageDTO -> Objects.nonNull(rightsPackageDTO.getOriginRights())).collect(Collectors.toList());
        List<RightsPackageDTO> collect = rightsPackageList.stream().filter(rightsPackageDTO -> ScanDoctorConstants.PACKAGE_TYPE.equals(rightsPackageDTO.getPackegeType())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(collect)) {
            dto.setRoundNum(ScanDoctorConstants.PACKAGE_MAX_NUM);
        } else {
            int sum = rightsPackageList.stream().mapToInt(RightsPackageDTO::getOriginRights).sum();
            if (sum > ScanDoctorConstants.PACKAGE_NUM) {
                dto.setRoundNum(ScanDoctorConstants.PACKAGE_MAX_NUM);
            } else {
                dto.setRoundNum(String.valueOf(sum));
            }
        }
        // 根据追问包里的doctorPin获取报道医生数量（有追问包的医生数量）
        Set<String> doctorPins = rightsPackageList.stream().map(RightsPackageDTO::getDoctorPin).collect(Collectors.toSet());
        dto.setDoctorNum(String.valueOf(doctorPins.size()));
        return dto;
    }

    /**
     * 患者优惠券列表调试接口
     * @param type 1:诊后服务中心优惠券列表；2:互医小程序优惠券列表
     */
    @Override
    public PatientCouponDTO queryPatientCoupon(String userPin, Integer type) {
        logger.info("CouponInfoServiceImpl->queryPatientCoupon->userPin={},type={}", userPin, type);
        PatientCouponDTO patientCouponDTO = new PatientCouponDTO(0, 0, 0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        // 默认逻辑：诊后服务中心优惠券列表
        if (type == 1) {
            //获取报道医生
            List<FirstOrderRightsDTO> firstOrders = getfirstOrderRights(userPin);
            if (CollectionUtil.isEmpty(firstOrders)) {
                logger.info("CouponInfoServiceImpl->queryPatientCouponNew->userPin={},firstOrders is null", userPin);
                return patientCouponDTO;
            }
            // 批量获取问诊单信息
            List<Long> diagIds = firstOrders.stream().map(FirstOrderRightsDTO::getDiagId).collect(Collectors.toList());
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> diagIds={}",  JsonUtil.toJSONString(diagIds));
            List<Map<String, Object>> diagInfoListMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> diagInfoListMap={}",  JsonUtil.toJSONString(diagInfoListMap));
            if (CollectionUtil.isEmpty(diagInfoListMap)) {
                return patientCouponDTO;
            }
            //批量获取医生详情
            Map<Long, DoctorInfoClientDTO> maps = getDoctorInfoClientDTOS(diagInfoListMap, userPin);
            if(maps == null){
                logger.warn("CouponInfoServiceImpl-->queryPatientCoupon doctorInfoClientDTOS is empty!!!");
                return patientCouponDTO;
            }
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> maps={}",  JsonUtil.toJSONString(maps));
            // 主站查所有优惠券
            Map<Long, PatientCouponDataDTO> allCoupons = getAllCoupons(userPin);
            if(Objects.isNull(allCoupons)){
                logger.info("CouponInfoServiceImpl->queryPatientCoupon -> allCoupons is null");
                return patientCouponDTO;
            }
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> allCoupons size={}",allCoupons.size());
            // 是否校验 batchId 重复问题
            Map<Long,Long> map = new HashMap<>();
            //异步查诊后权益(问诊券)
            List<CouponDoctorPinVO> couponDoctorPinVOS = new ArrayList<>();
            //获取医生sku信息
            List<CouponForSkuDTO> couponForSkus = getCouponForSkus(diagInfoListMap, maps, userPin);
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> size={}",couponForSkus.size());
            logger.info("CouponInfoServiceImpl->queryPatientCoupon -> couponForSkus={}",  JsonUtil.toJSONString(couponForSkus));
            asyncQueryAfterCoupon(couponDoctorPinVOS,couponForSkus);
            logger.info("CouponInfoServiceImpl->queryPatientCoupon->couponDoctorPinVOS size={}", couponDoctorPinVOS.size());
            logger.info("CouponInfoServiceImpl->queryPatientCoupon->couponDoctorPinVOS={}", JSON.toJSONString(couponDoctorPinVOS));
            List<PatientCouponDataDTO> surveyCoupons = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(couponDoctorPinVOS)) {
                querySurveyCoupons(couponDoctorPinVOS, allCoupons, surveyCoupons, map);
                patientCouponDTO.setSurveyCouponNum(surveyCoupons.size());
                patientCouponDTO.setSurveyCoupons(surveyCoupons);
            }
            logger.info("CouponInfoServiceImpl->queryPatientCoupon-->surveyCoupons size={}",surveyCoupons.size());
            // 购物券
            List<PatientCouponDataDTO> activityCoupons = new ArrayList<>();
            queryActivityCoupins(userPin, activityCoupons, surveyCoupons, allCoupons,map);
            patientCouponDTO.setActivityCouponNum(activityCoupons.size());
            patientCouponDTO.setActivityCoupons(activityCoupons);
            logger.info("CouponInfoServiceImpl->queryPatientCoupon-->activityCoupons size={}",activityCoupons.size());
            List<PatientCouponDataDTO> allCoupon = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(surveyCoupons)) {
                allCoupon.addAll(surveyCoupons);
            }
            if (CollectionUtil.isNotEmpty(activityCoupons)) {
                allCoupon.addAll(activityCoupons);
            }
            patientCouponDTO.setAllCouponNum(allCoupon.size());
            patientCouponDTO.setAllCoupons(allCoupon);
            return patientCouponDTO;
        }
        // 新增逻辑：互医小程序优惠券列表
        else if (type == 2) {
            // 获取用户所有可用优惠券
            List<PatientCouponDataDTO> userAllUsableCoupons = getUserAllUsableCoupons(userPin);
            if (CollectionUtils.isEmpty(userAllUsableCoupons)) {
                logger.info("CouponInfoServiceImpl#queryPatientCoupon -> userAllUsableCoupons is empty");
                return patientCouponDTO;
            }
            // 获取互医优惠券batchId集合
            CouponBatchQueryParam couponBatchQueryParam = new CouponBatchQueryParam();
            couponBatchQueryParam.setTenantId("JD8888");
            List<Long> couponBatchIds = couponBatchExportServiceRpc.queryCouponBatchIds(couponBatchQueryParam);
            // 过滤掉不是互医的券
            List<PatientCouponDataDTO> filterList = Collections.EMPTY_LIST;
            if (CollectionUtils.isNotEmpty(couponBatchIds)) {
                Set<Long> couponBatchIdsSet = new HashSet<>(couponBatchIds);
                Map<Long, Long> couponBatchIdsMap = couponBatchIdsSet.stream().collect(Collectors.toMap(k->k, v->v));
                filterList = userAllUsableCoupons.stream().filter(item -> couponBatchIdsMap.containsKey(item.getBatchId())).collect(Collectors.toList());
            }
            // 组装结果返回
            patientCouponDTO.setAllCoupons(filterList);
            patientCouponDTO.setAllCouponNum(filterList.size());
            logger.info("CouponInfoServiceImpl#queryPatientCoupon -> patientCouponDTO{}", JsonUtil.toJSONString(patientCouponDTO));
            return patientCouponDTO;
        }
        // 其他：返回空列表
        else {
            logger.info("CouponInfoServiceImpl->queryPatientCoupon->type is illegal");
            return patientCouponDTO;
        }
    }

    /**
     * 查询用户所有可用优惠券
     * https://cf.jd.com/pages/viewpage.action?pageId=167650637#id-3.%E6%89%B9%E6%AC%A1%E6%95%B0%E6%8D%AE%E5%AD%97%E5%85%B8Batch-couponStyle
     * 互医只有type0,1 参考上述文档
     */
    @Override
    public List<PatientCouponDataDTO> getUserAllUsableCoupons(String userPin) {
        boolean hasNext = true;
        int pageNo = 1;
        int pageSize = 100;
        List<CouponGeneral> couponGeneralList = new ArrayList<>();
        while (hasNext) {
            CouponGeneralListResult couponGeneralListResult = couponGeneralServiceRpc.getGeneralUsableCouponListByPage(userPin, pageNo, pageSize);
            if (Objects.isNull(couponGeneralListResult)) {
                break;
            }
            List<CouponGeneral> currentResult = couponGeneralListResult.getCouponGeneralList();
            if (CollectionUtil.isEmpty(currentResult)) {
                break;
            }
            couponGeneralList.addAll(currentResult);
            hasNext = couponGeneralListResult.isHasNextPage();
            pageNo++;
        }
        List<PatientCouponDataDTO> patientCouponDataDTOList = new ArrayList<>();
        transferCouponDTO(patientCouponDataDTOList, couponGeneralList);
        return patientCouponDataDTOList;
    }

    private void transferCouponDTO(List<PatientCouponDataDTO> target, List<CouponGeneral> source) {
        for (CouponGeneral coupon : source) {
            // 优惠券状态：可用
            if (coupon.getState() == 2) {
                // type=0：京券-立减券
                // type=1：东券
                Integer type = coupon.getCouponType();
                // couponStyle = 0 ：  满减券
                // couponStyle = 3 ：  折扣券
                // couponStyle = 28： 每满减券
                Integer style = coupon.getCouponStyle();
                // kind=0：全品类
                // kind=1：限品类
                Integer kind = coupon.getCouponKind();
                BigDecimal discount = coupon.getDiscount();
                BigDecimal quota = coupon.getQuota();
                PatientCouponDataDTO patientCouponDataDTO = new PatientCouponDataDTO();
                if (type.equals(0) && style.equals(0)) {
                    patientCouponDataDTO = new PatientCouponDataDTO();
                    getReduceMoney(patientCouponDataDTO, discount, quota);
                    patientCouponDataDTO.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                    if (kind.equals(0)) {
                        patientCouponDataDTO.setCouponTypeDesc("全品类京券");
                    } else if (kind.equals(1)) {
                        patientCouponDataDTO.setCouponTypeDesc("限品类京券");
                    }
                } else if (type.equals(1)) {
                    if (style.equals(0)) {
                        getReduceMoney(patientCouponDataDTO, discount, quota);
                        patientCouponDataDTO.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                    } else if (style.equals(3)) {
                        getDiscountMoney(patientCouponDataDTO, discount, quota);
                        patientCouponDataDTO.setCouponCode(ScanDoctorConstants.COUPON_CODE_ONE);
                    } else if (style.equals(28)) {
                        getReduceMoney(patientCouponDataDTO, discount, quota);
                        patientCouponDataDTO.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                    } else {
                        continue;
                    }
                    if (kind.equals(0)) {
                        patientCouponDataDTO.setCouponTypeDesc("全品类东券");
                    } else if (kind.equals(1)) {
                        patientCouponDataDTO.setCouponTypeDesc("限品类东券");
                    }
                } else {
                    continue;
                }
                patientCouponDataDTO.setBatchId(coupon.getBatchId());
                patientCouponDataDTO.setLimitStr(coupon.getLimitStr());
                patientCouponDataDTO.setCouponType(coupon.getCouponType());
                patientCouponDataDTO.setCouponStyle(coupon.getCouponStyle());
                patientCouponDataDTO.setCouponKind(coupon.getCouponKind());
                patientCouponDataDTO.setBeginTime(coupon.getBeginTime());
                patientCouponDataDTO.setEndTime(coupon.getEndTime());
                patientCouponDataDTO.setCouponId(coupon.getCouponId());
                target.add(patientCouponDataDTO);
            }
        }
    }

    /**
     * 获取医生sku信息
     * @param diagInfoListMap
     * @param maps
     * @param userPin
     * @return
     */
    public List<CouponForSkuDTO> getCouponForSkus(List<Map<String, Object>> diagInfoListMap,Map<Long, DoctorInfoClientDTO> maps,String userPin){
        List<CouponForSkuDTO> couponForSkus = new ArrayList<>();
        diagInfoListMap.forEach(map -> {
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            if (Objects.nonNull(map) && Objects.nonNull(map.get("receptionDoctorId"))) {
                couponForSkuDTO.setDoctorId(Long.valueOf(map.get("receptionDoctorId").toString()));
                couponForSkuDTO.setPin(userPin);
                if (maps.containsKey(Long.valueOf(String.valueOf(map.get("receptionDoctorId"))))) {
                    DoctorInfoClientDTO receptionDoctorId = maps.get(Long.valueOf(String.valueOf(map.get("receptionDoctorId"))));
                    List<Long> skuList = receptionDoctorId.getDoctorServiceInfoList().stream().map(DoctorServiceInfoClientDTO::getSkuId).collect(Collectors.toList());
                    couponForSkuDTO.setSkus(skuList);
                }
            }
            //过滤skus为空的医生
            if(CollectionUtil.isNotEmpty(couponForSkuDTO.getSkus())){
                couponForSkus.add(couponForSkuDTO);
            }
        });
        return couponForSkus;
    }


    /**
     * 批量获取医生详情
     * @param diagInfoListMap
     * @param userPin
     * @return
     */
    public Map<Long, DoctorInfoClientDTO> getDoctorInfoClientDTOS(List<Map<String, Object>> diagInfoListMap,String userPin){

        Set<Long> doctorIdSet = new TreeSet<>();
        diagInfoListMap.forEach(map -> {
            if (Objects.nonNull(map) && Objects.nonNull(map.get("receptionDoctorId"))) {
                doctorIdSet.add(Long.valueOf(map.get("receptionDoctorId").toString()));
            }
        });
        logger.info("CouponInfoServiceImpl->getDoctorInfoClientDTOS -> doctorIdSet size={},doctorIdSet={}", doctorIdSet.size(),JsonUtil.toJSONString(doctorIdSet));

        DoctorListClientParam param = new DoctorListClientParam();
        param.setDoctorIdSet(doctorIdSet);
        param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setStatus(-1);
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByDoctorIdListEs(param);
        logger.info("CouponInfoServiceImpl->userPin={},doctorInfoClientDTOS size={}",userPin,doctorInfoClientDTOS.size());
        logger.info("CouponInfoServiceImpl->getDoctorInfoClientDTOS -> doctorInfoClientDTOS={}",  JsonUtil.toJSONString(doctorInfoClientDTOS));


        List doctorIdList = new ArrayList();
        List doctorPinList = new ArrayList();
        List doctorPinAndDoctorIdList = new ArrayList();
        for (DoctorInfoClientDTO doctorInfoClientDTO : doctorInfoClientDTOS){
            doctorIdList.add(doctorInfoClientDTO.getDocId());
            doctorPinList.add(doctorInfoClientDTO.getPin());
            doctorPinAndDoctorIdList.add(doctorInfoClientDTO.getPin()+"#"+doctorInfoClientDTO.getDocId());
        }
        logger.info("doctorIdList size={},doctorIdList={}",doctorIdList.size(),JsonUtil.toJSONString(doctorIdList));
        logger.info("doctorPinList size={},doctorPinList={}",doctorPinList.size(),JsonUtil.toJSONString(doctorPinList));
        logger.info("doctorPinAndDoctorIdList size={},doctorPinAndDoctorIdList={}",doctorPinList.size(),JsonUtil.toJSONString(doctorPinAndDoctorIdList));

        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            logger.warn("CouponInfoServiceImpl-->getDoctorInfoClientDTOS doctorInfoClientDTOS is empty!!!");
            return null;
        }
        Map<Long, DoctorInfoClientDTO> maps = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (key1, key2) -> key2));
        return maps;
    }


    //主站查所有优惠券
    public Map<Long, PatientCouponDataDTO> getAllCoupons(String userPin){
        // 所有优惠券
        List<PatientCouponDataDTO> allCoupons = new ArrayList<>();
        // 根据userPin获取所有可用优惠券
        CouponGeneralListResult couponGeneralListResult = couponGeneralServiceRpc.getGeneralUsableCouponListByPage(userPin, null, null);
        if (Objects.isNull(couponGeneralListResult)) {
            return null;
        }
        List<CouponGeneral> generalUsableCouponListByPage = couponGeneralListResult.getCouponGeneralList();
        logger.info("CouponInfoServiceImpl->getAllCoupons->generalUsableCouponListByPage={}", JSON.toJSONString(generalUsableCouponListByPage));
        if (CollectionUtil.isEmpty(generalUsableCouponListByPage)) {
            return null;
        }
        // 所有优惠券组装出参
        queryAllCoupons(generalUsableCouponListByPage, allCoupons);
        if (CollectionUtil.isEmpty(allCoupons)) {
            return null;
        }
        logger.info("CouponInfoServiceImpl->getAllCoupons->allCoupons={}", JSON.toJSONString(allCoupons));
        // 所有优惠券批次号
//        List<Long> batchIds = allCoupons.stream().map(PatientCouponDataDTO::getBatchId).collect(Collectors.toList());
        Map<Long, PatientCouponDataDTO> couponMap = allCoupons.stream().collect(Collectors.toMap(PatientCouponDataDTO::getBatchId, Function.identity(), (key1, key2) -> key2));
        return couponMap;
    }

    public List<FirstOrderRightsDTO> getfirstOrderRights(String userPin){
        // 根据userPin查询报道医生，获取diagId（订单id）
        List<FirstOrderRightsDTO> firstOrderRights = firstOrderRightsRpc.getFirstOrderRights(userPin, null);
        logger.info("CouponInfoServiceImpl->getfirstOrderRights -> firstOrderRights={}",  JsonUtil.toJSONString(firstOrderRights));
        if (CollectionUtil.isEmpty(firstOrderRights)) {
            return firstOrderRights;
        }
        // 取最新的报道医生
        firstOrderRights.sort(Comparator.comparing(FirstOrderRightsDTO::getCreateTime).reversed());
        // 加开关，控制查询医生的数量
        Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ALL_COUPON_QUERY_SWITCH,true);
        logger.info("CouponInfoServiceImpl-->getfirstOrderRights duccConfig : {}", flag);
        List<FirstOrderRightsDTO> firstOrders;
        if (flag) {
            firstOrders = firstOrderRights.stream().limit(10).collect(Collectors.toList());
        } else {
            firstOrders = new ArrayList<>(firstOrderRights);
        }
        return firstOrders;
    }


    private void querySurveyCoupons(List<CouponDoctorPinVO> couponDoctorPinVOS,
                                    Map<Long, PatientCouponDataDTO> couponMap,
                                    List<PatientCouponDataDTO> surveyCoupons,
                                    Map<Long,Long> map) {
        for (CouponDoctorPinVO couponDoctorPinVO : couponDoctorPinVOS) {
            if (Objects.isNull(couponDoctorPinVO)) {
                continue;
            }
            List<CouponVO> coupons = couponDoctorPinVO.getCoupons();
            if (CollectionUtil.isEmpty(coupons)) {
                continue;
            }
            List<CouponVO> couponVOS = coupons.stream().filter(vo -> Objects.nonNull(vo.getUserOrFind()) && vo.getUserOrFind().equals(2)).collect(Collectors.toList());
            logger.info("CouponInfoServiceImpl->queryAllCouponsNew->couponVOS={}", JSON.toJSONString(couponVOS));
            if (CollectionUtil.isEmpty(couponVOS)) {
                continue;
            }
            for (CouponVO couponVO : couponVOS) {
                // 是否校验 batchId 重复问题
                Long batchId = couponVO.getBatchId();
                if (Objects.nonNull(batchId) && couponMap.containsKey(batchId) && !map.containsKey(batchId)) {
                    PatientCouponDataDTO patientCouponDataDTO = couponMap.get(batchId);
                    patientCouponDataDTO.setCouponSign(ScanDoctorConstants.COUPON_SIGN_ZERO);
                    surveyCoupons.add(patientCouponDataDTO);
                    map.put(batchId, batchId);
                }
            }
        }
    }

    /**
     * 异步查诊后权益
     * @param listResult
     * @param couponForSkus
     */
    public void asyncQueryAfterCoupon(List<CouponDoctorPinVO> listResult,List<CouponForSkuDTO> couponForSkus){
        Collection<Future<Boolean>> futures = new ArrayList<>();
        //批量异步查询医生信息
        for (CouponForSkuDTO couponForSkuDTO : couponForSkus) {
            List<CouponForSkuDTO> couponForSkuDTORequest= new ArrayList<>();
            couponForSkuDTORequest.add(couponForSkuDTO);
            Future<Boolean> booleanFuture = afterCouponAsyncService.queryCouponsBySkus(listResult,couponForSkuDTORequest);
            futures.add(booleanFuture);
        }
        //阻塞主线程，等到其他线程返回结果才取消阻塞  超时时间设置为1秒
        for (Future<Boolean> future : futures) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("LocalLifeServiceImpl-->getDoctorDetailDataForLocalLifeBatch --> future.get", e);
            }
        }
    }

    /**
     * 获取购物券
     * @param userPin
     * @param activityCoupons
     * @param surveyCoupons
     * @param couponMap
     */
    private void queryActivityCoupins(String userPin,
                                      List<PatientCouponDataDTO> activityCoupons,
                                      List<PatientCouponDataDTO> surveyCoupons,
                                      Map<Long, PatientCouponDataDTO> couponMap,
                                      Map<Long,Long> map) {
        Set<Long> batchIdSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(surveyCoupons)) {
            batchIdSet = surveyCoupons.stream().map(PatientCouponDataDTO::getBatchId).collect(Collectors.toSet());
        }
        TaskUserRewardsQueryParam param = new TaskUserRewardsQueryParam();
        param.setUserPin(userPin);
        param.setRewardType(2);
        logger.info("CouponInfoServiceImpl->queryPatientCoupon->param={}", JSON.toJSONString(param));
        List<SurveyTaskRewardDTO> surveyTaskRewardDTOs = couponRpc.queryUserTaskRewards(param);
        logger.info("CouponInfoServiceImpl->queryPatientCoupon->surveyTaskRewardDTOs={}", JSON.toJSONString(surveyTaskRewardDTOs));
        if (CollectionUtil.isNotEmpty(surveyTaskRewardDTOs)) {
            for (SurveyTaskRewardDTO surveyTaskRewardDTO : surveyTaskRewardDTOs) {
                Map<String, Object> rewardProperty = surveyTaskRewardDTO.getRewardProperty();
                if (Objects.nonNull(rewardProperty) && Objects.nonNull(rewardProperty.get("batchId"))) {
                    Long batchId = Long.valueOf(String.valueOf(rewardProperty.get("batchId")));
                    if (couponMap.containsKey(batchId) && !map.containsKey(batchId) && !batchIdSet.contains(batchId)) {
                        PatientCouponDataDTO patientCouponDataDTO = couponMap.get(batchId);
                        patientCouponDataDTO.setCouponSign(ScanDoctorConstants.COUPON_SIGN_ONE);
                        activityCoupons.add(patientCouponDataDTO);
                        map.put(batchId,batchId);
                    }
                }
            }
        }
    }

    /**
     * 优惠券类型描述
     * @param allCoupon
     * @param kind
     * @param type
     * @param batchId
     */
    private void getCouponTypeDesc(PatientCouponDataDTO allCoupon, Integer kind, Integer type, Long batchId) {
        if (kind.equals(0)) {
            if (type.equals(0)) {
                allCoupon.setCouponTypeDesc("全品类京券");
            } else if (type.equals(1)) {
                allCoupon.setCouponTypeDesc("全品类东券");
            }
        }
        if (kind.equals(1)) {
            if (type.equals(0)) {
                allCoupon.setCouponTypeDesc("限品类京券");
            } else if (type.equals(1)) {
                allCoupon.setCouponTypeDesc("限品类东券");
            }
        }
        allCoupon.setBatchId(batchId);
    }

    private void getDiscountMoney(PatientCouponDataDTO allCoupon, BigDecimal discount, BigDecimal quota) {
        if (quota != null && discount != null && quota.compareTo(BigDecimal.ZERO) > 0 && quota.compareTo(discount) > 0) {
            //计算出折扣
            BigDecimal d = (quota.subtract(discount)).divide(quota, 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(10));
            d = d.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros();
            allCoupon.setDiscount(String.valueOf(d));
            allCoupon.setQuota(quota.setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString());
        }
    }

    private void getReduceMoney(PatientCouponDataDTO allCoupon, BigDecimal discount, BigDecimal quota) {
        if (Objects.nonNull(discount)) {
            allCoupon.setDiscount(discount.setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString());
        }
        if (Objects.nonNull(quota)) {
            allCoupon.setQuota(quota.setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString());
        }
    }

    /**
     * 所有优惠券组装出参
     * @param generalUsableCouponListByPage
     * @param allCoupons
     */
    private void queryAllCoupons(List<CouponGeneral> generalUsableCouponListByPage, List<PatientCouponDataDTO> allCoupons) {
        for (CouponGeneral coupon : generalUsableCouponListByPage) {
            if (coupon.getState() == 2) {
                PatientCouponDataDTO allCoupon = new PatientCouponDataDTO();
                BigDecimal discount = coupon.getDiscount();
                BigDecimal quota = coupon.getQuota();
                Integer Style = coupon.getCouponStyle();
                Integer kind = coupon.getCouponKind();
                Integer type = coupon.getCouponType();
                //3.如果是折扣券，就计算出来折扣
                // {type: 0, couponStyle:0} -> 立减， {type: 1, couponStyle:0} -> 满减， {type: 1, couponStyle:3} -> 折扣， {type: 1, couponStyle:28} -> 每满减
                if (type.equals(0) && Style.equals(0)) { // 立减券
                    // 计算金额
                    getReduceMoney(allCoupon, discount, quota);
                    allCoupon.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                } else if (type.equals(1)) { // 满减券couponStyle.equals(28)
                    if (Style.equals(3)) { // 折扣券
                        // 计算折扣
                        getDiscountMoney(allCoupon, discount, quota);
                        allCoupon.setCouponCode(ScanDoctorConstants.COUPON_CODE_ONE);
                    } else if (Style.equals(0)) { // 满减券
                        // 计算金额
                        getReduceMoney(allCoupon, discount, quota);
                        allCoupon.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                    } else if (Style.equals(28)) { // 每满减
                        // 计算金额
                        getReduceMoney(allCoupon, discount, quota);
                        allCoupon.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                    }
                    allCoupon.setCouponCode(ScanDoctorConstants.COUPON_CODE_TWO);
                } else {
                    continue;
                }
                // kind:0 -> 全品类,kind:1 -> 限品类,type:0 -> 京券,type -> 东券
                getCouponTypeDesc(allCoupon, kind, type, coupon.getBatchId());
                allCoupon.setLimitStr(coupon.getLimitStr());
                allCoupon.setCouponType(coupon.getCouponType());
                allCoupon.setCouponStyle(coupon.getCouponStyle());
                allCoupon.setCouponKind(coupon.getCouponKind());
                allCoupon.setBeginTime(coupon.getBeginTime());
                allCoupon.setEndTime(coupon.getEndTime());
                allCoupons.add(allCoupon);
            }
        }
    }


    /**
     * 京豆及折算金额
     *
     * @param userPin@return
     */
    @Override
    public JingBeanDTO getJingBean(String userPin) {
        JingBeanDTO jingBeanDTO = new JingBeanDTO(0,"0");
        Integer jingBeanNum = jingBeanJsfFacadeRpc.balanceBeans(userPin);
        logger.info("CouponInfoServiceImpl->getJingBean->jingBeanNum={}", jingBeanNum);
        if (Objects.nonNull(jingBeanNum)) {
            jingBeanDTO.setJingBeanNum(jingBeanNum);
            BigDecimal freeAmountBig = new BigDecimal(jingBeanNum);
            BigDecimal temp1 = new BigDecimal(100);
            String jingBeanMoney = freeAmountBig.divide(temp1, 2, RoundingMode.HALF_DOWN).toString();
            jingBeanDTO.setJingBeanMoney(jingBeanMoney);
        }
        return jingBeanDTO;
    }

    /**
     * 订单挽留-试金石灰度结果
     *
     * @param userPin 用户pin
     * @return 灰度结果
     */
    @Override
    public Boolean serviceRecommendAbResult(String userPin) {
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(userPin, GrayscaleConstants.SERVICE_RECOMMEND, null, null);
        logger.info("CouponInfoServiceImpl->plusExchangeCouponAbResult->userPin={}, abResult={}", userPin, pageTouchstoneResult.getGrayscaleResultBool());
        return pageTouchstoneResult.getGrayscaleResultBool();
    }

    @Override
    public FillCouponDetailDTO autoFillCouponByActivityType(List<JSONObject> activityTypeList, String userPin) {
        if(CollectionUtils.isEmpty(activityTypeList)){
            logger.warn("CouponInfoServiceImpl->autoFillCouponByActivityType 未配置活动类型");
            return null;
        }
        ActivityResultDTO activityResultDTO = null;
        JSONObject curr = null;
        for(JSONObject item : activityTypeList){
            Integer activityType = item.getInteger("activityType");
            // 新人活动
            if(Objects.equals(4,activityType)){
                // 预问诊领取新人券使用新接口切量， 新接口为NHPFNewUser_sendCouponAndPop
                PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(userPin, "JDHNethpPatient_75798", null, null);
                if (Objects.isNull(pageTouchstone) || !pageTouchstone.getRunning() || Objects.equals("new1", pageTouchstone.getGrayscaleResultString())) {
                    logger.info("CouponInfoServiceImpl->autoFillCouponByActivityType->切量使用新接口进行发放极速新人券！此处就不进行新人券发放了！");
                    continue;
                }
                Boolean isNewUser = orderRightsExportRpc.isNewUser(userPin);
                // 是新人执行，不是新人不执行脚本
                if(!Objects.equals(isNewUser,Boolean.TRUE)){
                   continue;
                }
            }
            activityResultDTO = activityCouponService.executeMarketingActivity(userPin, item.getInteger("activityType"));
            if(activityResultDTO == null){
                logger.info("CouponInfoServiceImpl->autoFillCouponByActivityType->activityResultDTO is null,userPin={}, activityType={}", userPin, item.getInteger("activityType"));
                continue;
            }
            curr = item;
            break;
        }
        logger.info("CouponInfoServiceImpl->autoFillCouponByActivityType当前活动类型={}",curr == null ? "未匹配到" : curr.toJSONString());
        //curr 如果为null 说明 activityResultDTO 也为null
        if(activityResultDTO == null){
            //如果 list 循环完成后，仍为null 为没有可领取的券
            return null;
        }
        List<ActivityAttendDetailDTO> activityAttendDetail = activityCouponService.getActivityAttendDetail(userPin, curr.getInteger("activityType"), activityResultDTO.getActivityId(), activityResultDTO.getActivityAttendId());
        if(CollectionUtils.isEmpty(activityAttendDetail)){
            logger.error("CouponInfoServiceImpl->autoFillCouponByActivityType领取活动后未查询到活动内容activityResultDTO={}",JSON.toJSONString(activityResultDTO));
            return null;
        }
        //已经传了活动id，可以具体到一条活动，此处返回一条
        ActivityAttendDetailDTO activityAttendDetailDTO = activityAttendDetail.get(0);
        List<Map<String, Object>> resultData = activityAttendDetailDTO.getResultData();
        if(CollectionUtils.isEmpty(resultData)){
            logger.error("CouponInfoServiceImpl->autoFillCouponByActivityType 活动优惠券查询失败，未查询到数据activityAttendDetailDTO={}",JSON.toJSONString(activityAttendDetailDTO));
            return null;
        }
        Map<String, Object> couponMap = resultData.get(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd");
        FillCouponDetailDTO fillCouponDetailDTO = new FillCouponDetailDTO();
        fillCouponDetailDTO.setBackgroundUrl(curr.getString("backgroundUrl"));
        fillCouponDetailDTO.setStyle(couponMap.get("style") == null ? null : Integer.parseInt(couponMap.get("style").toString()));
        fillCouponDetailDTO.setQuota(couponMap.get("quota") == null ? null : couponMap.get("quota").toString());
        fillCouponDetailDTO.setDiscount(couponMap.get("discount") == null ? null : couponMap.get("discount").toString());
        fillCouponDetailDTO.setCouponTittle(couponMap.get("couponTittle") == null ? null : couponMap.get("couponTittle").toString());
        fillCouponDetailDTO.setEndTime(couponMap.get("endTime") == null ? null : Long.parseLong(couponMap.get("endTime").toString()));
        fillCouponDetailDTO.setCouponType(couponMap.get("couponType") == null ? null : Integer.parseInt(couponMap.get("couponType").toString()));
        fillCouponDetailDTO.setBeginTime(couponMap.get("beginTime") == null ? null : Long.parseLong(couponMap.get("beginTime").toString()));
        if (Objects.nonNull(couponMap.get("beginTime")) && Objects.nonNull(couponMap.get("endTime"))) {
            fillCouponDetailDTO.setCouponValidityDesc(sdf.format(couponMap.get("beginTime")) +"-"+ sdf.format(couponMap.get("endTime")));
        }
        fillCouponDetailDTO.setCouponType(curr.getInteger("type"));
        return fillCouponDetailDTO;
    }

    /**
     * 诊前ai识别
     *
     * @param userPin 用户pin
     * @return 灰度结果
     */
    @Override
    public PageTouchstoneResult diagBeforeAi(String userPin) {
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(userPin, GrayscaleConstants.DIAG_BEFORE_AI, null, null);
        logger.info("CouponInfoServiceImpl->diagBeforeAi->userPin={}, pageTouchstoneResult={}", userPin, JsonUtil.toJSONString(pageTouchstoneResult));
        return pageTouchstoneResult;
    }

    /**
     * 处理数据
     *
     * @param activityInfoDTOList 活动优惠券信息
     * @param couponInfo 券的扩展信息（有效期+状态）
     * @param result 返回结果
     */
    private void processCoupon(List<ActivityInfoDTO> activityInfoDTOList, Map<Long, Map<String, Object>> couponInfo, List<CouponTemplateVO> result) {
        for (ActivityInfoDTO activityInfo : activityInfoDTOList) {
            if (CollectionUtil.isEmpty(activityInfo.getCouponTemplates())) {
                continue;
            }
            for (CouponTemplateDTO couponTemplate : activityInfo.getCouponTemplates()) {
                // 发券失败不返回券信息
                if (Objects.isNull(couponInfo.get(couponTemplate.getBatchId()))) {
                    logger.error("CouponInfoServiceImpl->queryNewUserCouponShow->couponInfo not match batchId, batchId={}", couponTemplate.getBatchId());
                    continue;
                }
                // 未查到主站券状态不返回券信息
                Map<String, Object> couponTimeMap = couponInfo.get(couponTemplate.getBatchId());
                if (Objects.isNull(couponTimeMap.get("couponState"))) {
                    logger.error("CouponInfoServiceImpl->queryNewUserCouponShow->couponInfo not match batchId, batchId={}", couponTemplate.getBatchId());
                    continue;
                }
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd");
                CouponTemplateVO couponTemplateVO = new CouponTemplateVO();
                BeanUtil.copyProperties(couponTemplate, couponTemplateVO);
                // 优惠券有效期描述
                couponTemplateVO.setCouponValidityDesc(sdf.format(couponTimeMap.get("beginTime")) +"-"+ sdf.format(couponTimeMap.get("endTime")));
                couponTemplateVO.setBeginTime((Long) couponTimeMap.get("beginTime"));
                couponTemplateVO.setEndTime((Long) couponTimeMap.get("endTime"));
                // 前端券状态处理（该券状态不是优惠券的原始状态）
                Integer couponOriginalState = Integer.parseInt(couponTimeMap.get("couponState").toString());
                Long beginTime = Long.parseLong(couponTimeMap.get("beginTime").toString());
                Long endTime = Long.parseLong(couponTimeMap.get("endTime").toString());
                Long systemTime = System.currentTimeMillis();
                if(beginTime > systemTime) {
                    couponTemplateVO.setCouponStatus(FrontCouponStateEnum.NOT_TAKE_EFFECT.getState());
                } else if(endTime < systemTime) {
                    couponTemplateVO.setCouponStatus(FrontCouponStateEnum.EXPIRED.getState());
                } else if(couponOriginalState == 2) {
                    couponTemplateVO.setCouponStatus(FrontCouponStateEnum.IMMEDIATE_USE.getState());
                } else if(couponOriginalState == 3) {
                    couponTemplateVO.setCouponStatus(FrontCouponStateEnum.HAVE_BEEN_USE.getState());
                } else {
                    logger.error("CouponInfoServiceImpl->queryNewUserCouponShow->couponStatus not match->couponOriginalState={}, beginTime={}, endTime={}, systemTime={}", couponOriginalState, beginTime, endTime, systemTime);
                    Profiler.businessAlarm(UmpCustomKeyConstant.COUPON_STATUS_ERROR, String.format("通天塔查询新人优惠券券状态异常，traceId=%s, couponOriginalState=%s, beginTime=%s, endTime=%s, systemTime=%s", MDC.get(SystemConstant.RX_LOGID), couponOriginalState, beginTime, endTime, systemTime));
                    continue;
                }
                result.add(couponTemplateVO);
            }
        }
    }

    /**
     * 执行发券逻辑
     *
     * @param userPin 用户pin
     * @return 发送结果
     */
    private Boolean sendCoupon(String userPin) {
        ActivityExecuteParam param = new ActivityExecuteParam();
        param.setUserPin(userPin);
        param.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        param.setClientIp(IpUtil.getInet4AddressNoException());
        ActivityResultDTO activityResult= deductionInfoRpc.executeMarketingActivity(param);
        if (Objects.nonNull(activityResult) && "200".equals(activityResult.getCode())) {
            return true;
        } else {
            logger.error("CouponInfoServiceImpl->sendCoupon->executeMarketingActivity error");
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_NEW_USER_COUPON_EXECUTE_MARKETING_ACTIVITY, String.format("通天塔查询新用户活动优惠券执行发送活动券异常，traceId=%s, 返回结果=%s", MDC.get(SystemConstant.RX_LOGID), activityResult));
            // 发券失败不展示优惠券
            return false;
        }
    }

    /**
     * 查询发券记录，获取发送成功的券
     * 获取券的有效期和券状态信息
     *
     * @param userPin 用户pin
     * @return 券信息
     */
    private Map<Long, Map<String, Object>> getCouponInfo(String userPin) {
        Map<Long, Map<String, Object>> result = Maps.newHashMapWithExpectedSize(8);
        if (StringUtils.isBlank(userPin)) {
            return result;
        }
        try {
            // 查询活动优惠券领取详情
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
            param.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            if (CollectionUtil.isEmpty(activityAttendDetails)){
                return result;
            }
            return filterCouponByStatus(activityAttendDetails,result,userPin);
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl->getActivityAttendDetail->error=", e);
        }
        logger.info("CouponInfoServiceImpl->getActivityAttendDetail->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 查询优惠券的使用状态
     * @param activityAttendDetails
     * @param result
     * @return
     */
    @Override
    public Map<Long, Map<String, Object>> filterCouponByStatus(List<ActivityAttendDetailDTO> activityAttendDetails,Map<Long, Map<String, Object>> result,String userPin) {
        List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
        // 过滤出发送成功的优惠券
        activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                        && ("999".equals(activityAttendDetail.getResultCode())||"200".equals(activityAttendDetail.getResultCode())) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));

        // 抽取券id和起止时间数据返回
        List<String> couponIds = Lists.newArrayListWithCapacity(couponInfos.size());
        couponInfos.forEach(couponInfo -> {
            if (Objects.nonNull(couponInfo.get("batchId")) && Objects.nonNull(couponInfo.get("beginTime"))
                    && Objects.nonNull(couponInfo.get("endTime")) && Objects.nonNull(couponInfo.get("couponId"))) {
                Map<String, Object> couponTimeMap = Maps.newHashMapWithExpectedSize(8);
                couponTimeMap.put("beginTime", couponInfo.get("beginTime"));
                couponTimeMap.put("endTime", couponInfo.get("endTime"));
                result.put(Long.valueOf(couponInfo.get("batchId").toString()), couponTimeMap);
                couponIds.add(couponInfo.get("couponId").toString());
            }
        });

        // 查询主站券信息里的状态
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(couponIds);
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(userPin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            Map<Long, Integer> couponState = couponGenerals.stream().collect(Collectors.toMap(CouponGeneral::getBatchId, CouponGeneral::getState, (v1, v2)->v1));
            // 补充券状态信息
            result.forEach((k, v) -> v.put("couponState", couponState.get(k)));
        }
        return result;
    }

    /**
     * 查询优惠券的使用状态并返回 couponId: 优惠券状态的集合
     * @param activityAttendDetails
     * @param result
     * @return
     */
    @Override
    public Map<String, Map<String, Object>> filterCouponStatusByCouponIds(List<ActivityAttendDetailDTO> activityAttendDetails,Map<String, Map<String, Object>> result,String userPin) {
        List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
        // 过滤出发送成功的优惠券
        activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                        && ("999".equals(activityAttendDetail.getResultCode())||"200".equals(activityAttendDetail.getResultCode())) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));

        // 抽取券id和起止时间数据返回
        List<String> couponIds = Lists.newArrayListWithCapacity(couponInfos.size());
        couponInfos.forEach(couponInfo -> {
            if (Objects.nonNull(couponInfo.get("batchId")) && Objects.nonNull(couponInfo.get("beginTime"))
                    && Objects.nonNull(couponInfo.get("endTime")) && Objects.nonNull(couponInfo.get("couponId"))) {
                Map<String, Object> couponTimeMap = Maps.newHashMapWithExpectedSize(8);
                couponTimeMap.put("beginTime", couponInfo.get("beginTime"));
                couponTimeMap.put("endTime", couponInfo.get("endTime"));
                result.put(couponInfo.get("couponId").toString(), couponTimeMap);
                couponIds.add(couponInfo.get("couponId").toString());
            }
        });

        // 查询主站券信息里的状态
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(couponIds);
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(userPin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            Map<String, Integer> couponState = couponGenerals.stream().collect(Collectors.toMap(CouponGeneral::getCouponId, CouponGeneral::getState, (v1, v2)->v1));
            // 补充券状态信息
            result.forEach((k, v) -> v.put("couponState", couponState.get(k)));
        }
        return result;
    }

    @Override
    public List<CouponTemplateDTO> queryNewUserCouponList(String userPin, String tenantType) {
        List<CouponTemplateDTO> newUserCouponListResult = Lists.newArrayListWithCapacity(8);
        // 查询新人活动券
        List<ActivityInfoDTO> activityInfoDTOList = queryNewUserActivityCoupon(tenantType);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            return newUserCouponListResult;
        }
        // 查询发券记录，获取发送成功的券
        Map<Long, Map<String, Object>> activityAttendDetail = this.getCouponInfo(userPin);
        // 抽取新人活动所有券信息
        List<CouponTemplateDTO> newUserCouponList = Lists.newArrayListWithCapacity(8);
        activityInfoDTOList.stream().map(ActivityInfoDTO::getCouponTemplates).filter(CollectionUtil::isNotEmpty)
                .collect(Collectors.toList()).forEach(newUserCouponList::addAll);
        // 过滤发送成功的券
        newUserCouponListResult = newUserCouponList.stream().filter(newUserCoupon -> Objects.nonNull(activityAttendDetail.get(newUserCoupon.getBatchId()))).collect(Collectors.toList());
        logger.info("CouponInfoServiceImpl->queryNewUserCouponList->newUserCouponListResult={}", JsonUtil.toJSONString(newUserCouponListResult));
        return newUserCouponListResult;
    }

    @Override
    public List<CouponTemplateDTO> queryUsedNewUserCouponList(String userPin, String tenantType) {
        List<CouponTemplateDTO> newUserCouponListResult = Lists.newArrayListWithCapacity(8);
        // 查询新人活动券
        List<ActivityInfoDTO> activityInfoDTOList = queryNewUserActivityCoupon(tenantType);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            return newUserCouponListResult;
        }
        // 查询发券记录，获取发送成功的券
        Map<Long, Map<String, Object>> activityAttendDetail = this.getCouponInfo(userPin);
        if(MapUtils.isEmpty(activityAttendDetail)){
           return newUserCouponListResult;
        }
        // 抽取新人活动所有券信息
        List<CouponTemplateDTO> newUserCouponList = Lists.newArrayListWithCapacity(8);
        activityInfoDTOList.stream().map(ActivityInfoDTO::getCouponTemplates).filter(CollectionUtil::isNotEmpty)
                .collect(Collectors.toList()).forEach(newUserCouponList::addAll);
        // 过滤发送成功的券
        newUserCouponListResult = newUserCouponList.stream().filter(newUserCoupon ->
                Objects.nonNull(activityAttendDetail.get(newUserCoupon.getBatchId())) &&
                        !Objects.equals(activityAttendDetail.get(newUserCoupon.getBatchId()).get("couponState"),3)).collect(Collectors.toList());
        logger.info("CouponInfoServiceImpl->queryNewUserCouponList->newUserCouponListResult={}", JsonUtil.toJSONString(newUserCouponListResult));
        return newUserCouponListResult;
    }

    @Override
    public Boolean judgeNewUserCouponValidity(String userPin, String tenantType) {
        // 试金石灰度
        if (!this.getNewUserCouponAbResult(userPin)) {
            return false;
        }
        List<ActivityInfoDTO> activityInfoDTOList = this.queryNewUserActivityCoupon(tenantType);
        if (CollectionUtil.isEmpty(activityInfoDTOList)) {
            logger.info("CouponInfoServiceImpl->judgeNewUserCouponValidity->activity is null");
            return false;
        }
        Long maxUsableTime = this.getNewUserCouponMaxUsableTime(userPin);
        if (maxUsableTime < System.currentTimeMillis()) {
            return false;
        }
        return true;
    }

    /**
     * 返回首页新人优惠券倒计时
     * 以天-小时为单位
     * 不足24小时的，直接展示小时为单位，截掉分钟
     * 不足1小时，展示 倒计时 不足1小时
     *
     * @param userPin
     * @param tenantType
     * @return
     */
    @Override
    public String queryNewUserCouponCountDown(String userPin, String tenantType) {
        // 试金石灰度
        if (!this.getNewUserCouponAbResult(userPin)) {
            return null;
        }
        // 获取券的最大使用时间
        Long maxUsableTime = this.getNewUserCouponMaxUsableTime(userPin);
        Long currentTime = System.currentTimeMillis();
        if (maxUsableTime < currentTime) {
            return null;
        }
        Long differenceTime = maxUsableTime - currentTime;
        int days = (int) Math.floor(differenceTime / (24 * 3600 * 1000));
        double residue = differenceTime % (24 * 3600 * 1000);
        int hours = (int) Math.floor(residue / (3600 * 1000));
        if (hours == 0) {
            return "不足1小时";
        } else {
            return days+"天"+hours+"小时";
        }
    }

    /**
     * 获取新人优惠券最大的可用时间
     *
     * @param userPin 用户pin
     * @return
     */
    @Override
    public Long getNewUserCouponMaxUsableTime(String userPin) {
        if (StringUtil.isBlank(userPin)) {
            return 0L;
        }
        Map<Long, Map<String, Object>> couponInfoMap = this.getCouponInfo(userPin);
        if (MapUtils.isEmpty(couponInfoMap)) {
            return 0L;
        }

        // 判断有效状态的券是否在展示周期（可用券的最大截止时间），couponState==2表示券可用
        Long maxUsableTime = couponInfoMap.values().stream()
                .filter(e -> e!= null && e.get("couponState")!= null && ((Integer) e.get("couponState")).equals(2) && e.get("endTime")!= null)
                .map(e -> (Long) e.get("endTime"))
                .max(Long::compareTo)
                .orElse(0L);
        logger.info("CouponInfoServiceImpl->getNewUserCouponMaxUsableTime->maxUsableTime={}", maxUsableTime);
        return maxUsableTime;
    }

    /**
     * 新优惠优惠券试金石实验结果
     *
     * @param userPin 用户pin
     * @return 试金石结果
     */
    @Override
    public Boolean getNewUserCouponAbResult(String userPin) {
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(userPin, GrayscaleConstants.NEW_USER_COUPON_LABEL_GRAY, null, true);
        return pageTouchstoneResult.getGrayscaleResultBool();
    }

    /**
     * 查询新用户活动优惠券
     *
     * @param tenantType 租户类型
     * @return 新用户活动优惠券
     */
    public List<ActivityInfoDTO> queryNewUserActivityCoupon(String tenantType) {
        List<ActivityInfoDTO> result = Lists.newArrayListWithCapacity(8);
        try {
            ActivityQueryParam activityQueryParam = new ActivityQueryParam();
            activityQueryParam.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
            activityQueryParam.setTenement(StringUtils.isEmpty(tenantType) ? "JD8888" : tenantType);
            result = deductionInfoRpc.getActivityByType(activityQueryParam);
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl->queryNewUserActivityCoupon->error=", e);
        }
        return result;
    }

    /**
     * 优惠券标签
     *
     * @param userPin
     * @param couponTagConfigInfo
     * @return
     */
    private Map<String,String> getCouponIdTag(String userPin, CouponTagConfigInfo couponTagConfigInfo){
        Map<String, String> map = new HashMap<>();
        // 优惠券标签    https://cf.jd.com/pages/viewpage.action?pageId=603237860
        /*
        * 1、构建活动类型集合
        * 2、获取活动对应的优惠券集合
        * 3、key=优惠券id,value=类型对应的优惠券标签（ducc）
        * */
        if (StringUtil.isEmpty(userPin) || couponTagConfigInfo == null || CollectionUtil.isEmpty(couponTagConfigInfo.getActivityTypeList())){
            return map;
        }
        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setUserPin(userPin);
        param.setActivityTypeList(couponTagConfigInfo.getActivityTypeList());
        List<com.jd.medicine.inventory.export.dto.CouponInfoDTO> couponInfoDTOList = deductionInfoRpc.getReceivedCouponListByActivity(param);
        logger.info("CouponInfoServiceImpl-->setCouponTag,getCouponIdTag activityInfoDTOList:{}",JsonUtil.toJSONString(couponInfoDTOList));
        if (CollectionUtil.isNotEmpty(couponInfoDTOList)){
            map = couponInfoDTOList.stream().filter(couponInfoDTO -> !StringUtil.isAnyEmpty(couponInfoDTO.getCouponId(),couponInfoDTO.getCouponLabel())).collect(Collectors.toMap(com.jd.medicine.inventory.export.dto.CouponInfoDTO::getCouponId, com.jd.medicine.inventory.export.dto.CouponInfoDTO::getCouponLabel, (v1, v2) -> v1));
        }
        logger.info("CouponInfoServiceImpl-->setCouponTag,getCouponIdTag map:{}",JsonUtil.toJSONString(map));
        return map;
    }

    /**
     * 创建交易查询对象
     *
     * @param couponRequestDTO
     * @param cachedCoupons
     * @param selectedCoupon
     * @return
     */
    private TradeQueryParam createTradeQueryParam(CouponRequestDTO couponRequestDTO, Map<String, SimpleCouponInfoDTO> cachedCoupons,
                                                  CouponInfoDTO selectedCoupon,SkuInfoVO skuInfoVO) {
        String userPin = couponRequestDTO.getUserPin();
        TradeQueryParam tradeQueryParam = new TradeQueryParam();
        tradeQueryParam.setPin(userPin);

        //商品信息
        Set<CategoryInfo> categoryInfoSet = new HashSet<>();
        handleCategoryInfo(categoryInfoSet, skuInfoVO);
        //商家信息
        Set<VenderInfo> venderInfoSet = new HashSet<>();
        handleVenderInfo(venderInfoSet, skuInfoVO);

        tradeQueryParam.setCategoryInfoSet(categoryInfoSet);
        tradeQueryParam.setVenderInfoSet(venderInfoSet);

        //查询规则
        CouponQueryRule couponQueryRule = createCouponQueryRule(couponRequestDTO.getChannel());
        tradeQueryParam.setCouponQueryRule(couponQueryRule);

        //运费信息
        OrderFreightParam orderFreightParam = createOrderFreightParam();
        tradeQueryParam.setOrderFreightParam(orderFreightParam);

        //订单金额 ocs计算
        OrderPriceParam orderPriceParam = createOrderPriceParam(skuInfoVO);
        tradeQueryParam.setOrderPriceParam(orderPriceParam);

        OrderOtherParam orderOtherParam = createOrderOtherParam(cachedCoupons, selectedCoupon, orderPriceParam.getSkuRealTotalPrice());
        tradeQueryParam.setOrderOtherParam(orderOtherParam);

        if (CollectionUtil.isEmpty(tradeQueryParam.getCategoryInfoSet())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "checkedCoupons tradeQueryParam categoryInfoSet is null");
        }

        return tradeQueryParam;
    }

    /**
     * 生成优惠券查询条件对象
     *
     * @param cachedCoupons          已选
     * @param selectedCoupon         要选
     * @param skuAfterPromotionPrice 总价促销后的价钱
     * @return
     */
    private OrderOtherParam createOrderOtherParam(Map<String, SimpleCouponInfoDTO> cachedCoupons
            , CouponInfoDTO selectedCoupon, Map<Long, BigDecimal> skuAfterPromotionPrice) {
        OrderOtherParam orderOtherParam = new OrderOtherParam();

        if (selectedCoupon != null && StringUtil.isNotBlank(selectedCoupon.getKey())) {
            //勾选操作时
            Set<String> selectedIds = new HashSet<>();
            //当前勾选的券的pwdkey
            selectedIds.add(selectedCoupon.getKey());
            orderOtherParam.setSelectedCouponKeys(selectedIds);
        }

        if (cachedCoupons == null) {
            cachedCoupons = new LinkedHashMap<>(1);
        }

        Map<String, BigDecimal> newCacheMap = CouponUtil.translateSelectedCoupon(cachedCoupons, selectedCoupon, skuAfterPromotionPrice);

        //用户已经勾选过的券和券的使用金额，
        // 东券的使用金额小于等于东券的面值，东券可以有浪费，
        // 京券的使用金额小于等于京券的面值，京券可以有浪费,
        // 运费券使用金额小于总运费，运费券可以有浪费
        if (newCacheMap != null && !newCacheMap.isEmpty()) {
            orderOtherParam.setCachedCoupons(newCacheMap);
        }

        return orderOtherParam;
    }

    /**
     * 生成订单金额对象
     * @param skuInfoVO
     * @return
     */
    private OrderPriceParam createOrderPriceParam(SkuInfoVO skuInfoVO) {
        logger.info("CouponInfoServiceImpl->createOrderPriceParam->skuInfoVO={}", JsonUtil.toJSONString(skuInfoVO));
        OrderPriceParam orderPriceParam = new OrderPriceParam();
        orderPriceParam.setCheckDongMoney(true);
        orderPriceParam.setCheckJingMoney(true);
        if (skuInfoVO.getSkuNum() == null){
            skuInfoVO.setSkuNum(1);
        }
        //平行优惠券逻辑
        Map<Long, BigDecimal> skuAfterPromotionPrice = new HashMap<>(1);
        skuAfterPromotionPrice.put(Long.valueOf(skuInfoVO.getSkuId()),skuInfoVO.getJdPrice().multiply(BigDecimal.valueOf(skuInfoVO.getSkuNum())));
        orderPriceParam.setSkuAfterPromotionPrice(skuAfterPromotionPrice);

        Map<Long, BigDecimal> skuRealTotalPrice = new HashMap<>(1);
        skuRealTotalPrice.put(Long.valueOf(skuInfoVO.getSkuId()),skuInfoVO.getJdPrice().multiply(BigDecimal.valueOf(skuInfoVO.getSkuNum())));
        orderPriceParam.setSkuRealTotalPrice(skuRealTotalPrice);
        return orderPriceParam;
    }

    /**
     * 生成运费对象
     *
     * @return
     */
    private OrderFreightParam createOrderFreightParam() {
        OrderFreightParam freightParam = new OrderFreightParam();
        //是否校验运费金额，如果需要使用运费券，必须给true
        freightParam.setCheckFreightMoney(false);
        //是否是411订单
        freightParam.setReserve411(false);
        //基础运费
        freightParam.setGeneralFreight( BigDecimal.ZERO);
        //超大超重运费
        freightParam.setExtraFreight(BigDecimal.ZERO);
        //续重运费
        freightParam.setXuZhongFreight( BigDecimal.ZERO);
        //大件京准达运费
        freightParam.setDaJingZhunDaFreight(BigDecimal.ZERO);
        //小件京准达运费
        freightParam.setXiaoJingZhunDaFreight(BigDecimal.ZERO);
        //极速达（411）运费
        freightParam.setJiSuDaFreight(BigDecimal.ZERO);
        //是否可以用多张运费券，目前主流程业务是允许使用多张
        freightParam.setNewFreightCoupon(true);
        return freightParam;
    }

    /**
     * 生成优惠券查询规则对象
     *
     * @return
     */
    private CouponQueryRule createCouponQueryRule(Integer channel) {
        //优惠券的查询规则，包括平台、区域、运费券、多中心等必须的参数
        CouponQueryRule queryRule = new CouponQueryRule();
        queryRule.setPlatform(CouponPlatformRuleDict.JDAPP);
        if (DiagChannelEnum.JD_HEALTH_APP.getChannel().equals(channel)){
            queryRule.setOrgType(31);
        }

        //是否包含运费券，问诊不包含运费券
        queryRule.setHasFreightCoupon(false);

        //流程标识
        queryRule.setFlowId(FlowIdDict.VERTICAL);

        //优惠券限区域的类型
        queryRule.setAreaType(CouponAreaTypeDict.AREA_ALL);

        queryRule.setClientName(FrontConstant.APP_NAME);

        CouponGlobalParam couponGlobalParam = new CouponGlobalParam();
        couponGlobalParam.setSite(SiteDict.CHINA);
        queryRule.setCouponGlobalParam(couponGlobalParam);
        return queryRule;
    }

    private void handleVenderInfo(Set<VenderInfo> venderInfoSet, SkuInfoVO skuInfoVO) {
        VenderInfo venderInfo = new VenderInfo();
        venderInfo.setSkuId(skuInfoVO.getSkuId());
        if (skuInfoVO.getVenderId() !=null) {
            venderInfo.setVenderId(skuInfoVO.getVenderId());
        }else{
            venderInfo.setVenderId(0);
        }
        venderInfoSet.add(venderInfo);
    }

    private void handleCategoryInfo(Set<CategoryInfo> categoryInfoSet, SkuInfoVO skuInfoVO) {
        CategoryInfo categoryInfo = new CategoryInfo();
        //是否可以使用东券  1 or null：可以     0：否
        categoryInfo.setIsCanUseDQ(skuInfoVO.getCanUseDQ());
        //是否可以使用京券  1 or null：可以     0：否
        categoryInfo.setIsCanUseJQ(skuInfoVO.getCanUseJQ());

        categoryInfo.setSkuId(skuInfoVO.getSkuId());
        categoryInfo.setCid(skuInfoVO.getCid());

        categoryInfo.setIncludeGeneralFreight(false);

        //该sku是否含有超限附加费
        categoryInfo.setIncludeExtraFreight(false);
        categoryInfoSet.add(categoryInfo);

    }

    private Map<String, SimpleCouponInfoDTO> getCacheCoupon(CouponRequestDTO couponRequestDTO) {
        Map<String, SimpleCouponInfoDTO> cachedCouponIds = new LinkedHashMap<>();
        String cachedCouponIdsJson;
        try{
            cachedCouponIdsJson = jimRedisService.get(getCouponCacheKey(couponRequestDTO));
            logger.info("cachedCouponIdsJson={} key={}",cachedCouponIdsJson,getCouponCacheKey(couponRequestDTO));
            if (StringUtil.isNotBlank(cachedCouponIdsJson)) {
                cachedCouponIds = JsonUtil.parseObject(cachedCouponIdsJson, SIMPLERX_COUPON_TYPE);
            }
        }catch (Exception e){
            logger.error("CouponInfoServiceImpl-->getCacheCoupon-->error!",e);
        }
        return cachedCouponIds;
    }

    /**
     * 重新缓存优惠券信息
     *
     * @param couponRequestDTO
     * @param selectCouponResult
     * @param cachedCoupons
     */
    private void reCacheCoupons(CouponRequestDTO couponRequestDTO, SelectCouponResult selectCouponResult, Map<String, SimpleCouponInfoDTO> cachedCoupons) {
        logger.info("CouponInfoServiceImpl-->reCacheCoupons | userPin={},  selectCouponResult={}, cachedCoupons={}", couponRequestDTO.getUserPin(),
                JsonUtil.toJSONStringWithDateFormat(selectCouponResult), JsonUtil.toJSONStringWithDateFormat(cachedCoupons));

        //处理选中缓存，如果本次选中不成功，需要删除cachedCoupons中的值
        if (selectCouponResult != null && selectCouponResult.isSuccess() && CollectionUtil.isNotEmpty(selectCouponResult.getCouponInfoDTOList())) {
            //选中的优惠券, 这些需要缓存起来
            List<CouponInfoDTO> selected = selectCouponResult.getCouponInfoDTOList();

            //重新缓存选中的优惠券id与金额
            Iterator<Map.Entry<String, SimpleCouponInfoDTO>> it = cachedCoupons.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, SimpleCouponInfoDTO> entry = it.next();
                boolean found = false;
                for (CouponInfoDTO couponInfoDTO : selected) {
                    if (couponInfoDTO.getId().equals(entry.getKey())) {
                        found = true;
                        break;
                    }
                }

                //在已选中没有找到，说明 本次选中操作没有成功， 则在缓存中删除
                if (!found) {
                    it.remove();
                }
            }

            //重新缓存
            cacheCoupon(couponRequestDTO, cachedCoupons);
        } else {
            logger.info("CouponInfoServiceImpl-->reCacheCoupons selectCouponResult invalid!!");
        }
    }

    /**
     * 缓存已勾选的优惠券信息
     */
    private void cacheCoupon(CouponRequestDTO couponRequestDTO, Map<String, SimpleCouponInfoDTO> cachedCouponIds) {
        String cachedCouponIdsJson = JsonUtil.toJSONString(cachedCouponIds);
        logger.debug("CouponInfoServiceImpl-->cacheCoupon-->userPin={},cachedCouponIdsJson={}", couponRequestDTO.getUserPin(), cachedCouponIdsJson);
        jimRedisService.setEx(getCouponCacheKey(couponRequestDTO), cachedCouponIdsJson, 5, TimeUnit.SECONDS);

    }

    private String getCouponCacheKey(CouponRequestDTO couponRequestDTO){
        if (couponRequestDTO != null && !StringUtil.hasBlank(couponRequestDTO.getUserPin()) && couponRequestDTO.getSkuId() != null){
            return FrontConstant.COUPON_LIST_CACHE + couponRequestDTO.getUserPin()+"_"+couponRequestDTO.getSkuId()+"_"+couponRequestDTO.getChannel()+"_"+couponRequestDTO.getSkuNum();
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
    }

    private void unSelectCouponInCache(CouponRequestDTO couponRequestDTO) {
        if (StringUtil.hasBlank(couponRequestDTO.getUserPin(), couponRequestDTO.getCouponId()) || couponRequestDTO.getSkuId() == null) {
            return;
        }
        try {
            Map<String, SimpleCouponInfoDTO> couponMap = getCacheCoupon(couponRequestDTO);
            if (couponMap == null || couponMap.isEmpty()) {
                return;
            }

            SimpleCouponInfoDTO removed = couponMap.remove(couponRequestDTO.getCouponId());
            if (removed != null) {
                if (couponMap.isEmpty()) {
                    //清空
                    flushCache(couponRequestDTO);
                } else {
                    //重新缓存
                    cacheCoupon(couponRequestDTO, couponMap);
                }
            }
        } catch (Exception e) {
            logger.error("CouponInfoServiceImpl-->unSelectCouponInCache unknown error! | userPin:{},skuId:{}", couponRequestDTO.getUserPin(),couponRequestDTO.getSkuId(), e);
        }
    }

    /**
     * 打plus或新人标签
     * @param userPin
     * @param rxCouponDto
     */
    private void setCouponTag(String userPin, CouponOperationDTO rxCouponDto){
        try {
            String configInfo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, UccConstants.GET_COUPON_TAG_CONFIGINFO,"{\"isSearch\":true,\"activityType\":\"4\",\"tenantType\":\"JD8888\",\"labelTag\":{\"100\":\"plus\",\"100-1\":\"plus\",\"100-2\":\"plus\"}}");
            CouponTagConfigInfo couponTagConfigInfo = JsonUtil.parseObject(configInfo,CouponTagConfigInfo.class);
            if (CollectionUtils.isNotEmpty(rxCouponDto.getAvailableCoupons()) && couponTagConfigInfo!=null && couponTagConfigInfo.getSearch()){
                //优惠券标签
                Map<String,String> CouponIdTag = getCouponIdTag(userPin, couponTagConfigInfo);
//                List<com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO> availableCoupons = new ArrayList<>();
                for (com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO rxDto : rxCouponDto.getAvailableCoupons()){
//                    com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO rxCouponInfoDto = new com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO();
                    if (CouponIdTag.get(rxDto.getId())!=null){
                        rxDto.setCouponTag(CouponIdTag.get(rxDto.getId()));
                    }else {
                        if (couponTagConfigInfo.getLabelTag()!=null){
                            rxDto.setCouponTag(couponTagConfigInfo.getLabelTag().get(rxDto.getUserLable()));
                        }
                    }
//                    availableCoupons.add(rxCouponInfoDto);
                }
//                rxCouponDto.setAvailableCoupons(availableCoupons);
            }
        }catch (Throwable throwable){
            logger.error("NethpCouponExportServiceImpl-->setCouponTag,unknown error", throwable);
        }
    }


    /**
     * 查询sku已有的和可领取的优惠券信息
     * 这个接口入参是doctorId维度的，出参也是doctorId维度的
     * @param couponForSkus
     * @return
     */
    @Override
    public List<CouponDoctorPinDTO> queryCanUseCouponsBySkus(List<CouponForSkuDTO> couponForSkus, List<Integer> activityTypeList,String tenantId) {
        logger.info("CouponInfoServiceImpl-->queryCanUseCouponsBySkus,couponForSkus:{}", JsonUtil.toJSONString(couponForSkus));
        if (couponForSkus != null && !couponForSkus.isEmpty()) {
            for (CouponForSkuDTO forSkus : new ArrayList<>(couponForSkus)) {
                List<Long> skus = forSkus.getSkus();
                if (skus != null && !skus.isEmpty()) {
                    // 使用 Iterator 进行遍历和删除
                    Iterator<Long> iterator = skus.iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next() == null) {
                            iterator.remove();
                        }
                    }
                }
            }
        }
        List<CouponDoctorPinDTO> couponDoctorPinDtos = new ArrayList<>();
        Result<List<CouponDoctorPinVO>> result = nethpCouponExport.queryCouponsBySkus(couponForSkus);
        logger.info("CouponInfoServiceImpl-->queryCanUseCouponsBySkus,result:{}", JsonUtil.toJSONString(result));
        if (result != null && result.getCode() != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())
                && result.getData() != null) {
            List<CouponDoctorPinVO> couponDoctors = result.getData();
            if(CollectionUtil.isNotEmpty(couponDoctors)){
                // 异步根据活动类型查询活动id
                Map<Long, Integer> activityCoupon1 = new HashMap<>();
                List<ActivityQueryParam> paramList = new ArrayList<>();
                for (Integer activityType : activityTypeList){
                    ActivityQueryParam activityQueryParam = new ActivityQueryParam();
                    activityQueryParam.setActivityType(activityType);
                    activityQueryParam.setTenement(tenantId);
                    paramList.add(activityQueryParam);
                }
                ActivityBatchQueryParam activityBatchQueryParam = new ActivityBatchQueryParam();
                activityBatchQueryParam.setParamList(paramList);
                List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByTypes(activityBatchQueryParam);
                if (CollectionUtil.isEmpty(activityInfoDTOList)) {
                    logger.error("CouponInfoServiceImpl->没有查到活动信息！！！");
                    return null;
                }
                Map<Integer, Set<Long>> activityCoupon = new HashMap<>();
                for (ActivityInfoDTO activityInfoDTO : activityInfoDTOList) {
                    if(CollectionUtil.isNotEmpty(activityInfoDTO.getCouponTemplates())){
                        // 获取优惠卷列表
                        List<CouponTemplateDTO> couponTemplateDTOList = activityInfoDTO.getCouponTemplates();
                        if(CollectionUtil.isEmpty(couponTemplateDTOList)){
                           continue;
                        }
                        Set<Long> longSet = couponTemplateDTOList.stream().map(item -> item.getBatchId()).collect(Collectors.toSet());
                        activityCoupon.put(activityInfoDTO.getActivityType(),longSet);
                    }
                }

                for (Integer key : activityCoupon.keySet()) {
                    Set<Long> longSet = activityCoupon.get(key);
                    Long firstElement = null;
                    for (Long element : longSet) {
                        firstElement = element;
                        break;
                    }
                    activityCoupon1.put(firstElement,key);
                }
                logger.info("CouponInfoServiceImpl-->queryCanUseCouponsBySkus,activityCoupon1:{}", JsonUtil.toJSONString(activityCoupon1));
                couponDoctors.forEach(couponDoctorPinVO -> {
                    CouponDoctorPinDTO couponDoctorPinDto = new CouponDoctorPinDTO();
                    couponDoctorPinDto.setDoctorId(couponDoctorPinVO.getDoctorId());
                    List<CouponVO> coupons1 =  couponDoctorPinVO.getCoupons();
                    List<CouponDTO> couponDTOArrayList = new ArrayList<>();
                    if(CollectionUtil.isEmpty(coupons1)){
                        return;
                    }
                    for (CouponVO couponVO : coupons1){
                        CouponDTO couponDTO = new CouponDTO();
                        BeanUtils.copyProperties(couponVO, couponDTO);
                        couponDTOArrayList.add(couponDTO);
                    }
                    couponDoctorPinDto.setCoupons(couponDTOArrayList);
                    List<CouponDTO> couponsList = new ArrayList<>();
                    if(couponDoctorPinDto.getCoupons() != null && !couponDoctorPinDto.getCoupons().isEmpty()){
                        List<CouponDTO> coupons2 = couponDoctorPinDto.getCoupons();
                        for (CouponDTO couponVO : coupons2) {
                            Integer type = activityCoupon1.get(couponVO.getBatchId());
                            if(null!=type){
                                couponVO.setActivityType(type);
                            }else{
                                // 设置排序在后面的权重
                                couponVO.setActivityType(999999);
                            }
                            couponsList.add(couponVO);
                        }
                        // 使用 Comparator 根据 activityType 活动类型字段排序 活动展示优先级：104>105>106
                        Collections.sort(couponsList, new Comparator<CouponDTO>() {
                            @Override
                            public int compare(CouponDTO p1, CouponDTO p2) {
                                return Integer.compare(p1.getActivityType(), p2.getActivityType());
                            }
                        });
                        couponDoctorPinDto.setCoupons(couponsList);
                    }
                    couponDoctorPinDtos.add(couponDoctorPinDto);
                });
                logger.info("CouponInfoServiceImpl-->queryCanUseCouponsBySkus,couponDoctorPinDtos:{}", JsonUtil.toJSONString(couponDoctorPinDtos));
            }
            logger.info("CouponInfoServiceImpl-->queryCanUseCouponsBySkus->result:{}", JsonUtil.toJSONString(couponDoctorPinDtos));
            return couponDoctorPinDtos;
        }
        return null;
    }

}
