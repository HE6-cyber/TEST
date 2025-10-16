package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl;

import com.google.common.collect.Maps;
import com.jd.couponservice.client.dict.component.SkuRelationDict;
import com.jd.couponservice.client.domain.coupon.PageCondition;
import com.jd.couponservice.client.domain.coupon.component.CouponComponentResult;
import com.jd.couponservice.client.domain.coupon.component.CouponComponentResultWithPage;
import com.jd.couponservice.client.domain.param.TradeQueryParam;
import com.jd.couponservice.client.domain.param.component.ComponentParam;
import com.jd.couponservice.client.domain.param.component.ComponentSku;
import com.jd.couponservice.client.service.CouponComponentService;
import com.jd.couponservice.client.utils.CouponTradeBuilder;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.commoncenter.export.CouponExport;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponClient;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponRequestDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SelectCouponResult;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.EnumTypeExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.utils.CouponUtil;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.TaskUserRewardsQueryParam;
import com.jd.newnethp.survey.plan.client.service.task.query.SurveyTaskQueryClient;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;


/**
 * @author wangmeng247
 * @date 2019/11/13 16:15:09
 */
@Service
public class CouponRpcImpl implements CouponRpc {
    private Logger logger = LogUtil.getLogger(CouponRpcImpl.class);

    @Resource
    CouponComponentService couponComponentService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private CouponExport couponExport;

    @Autowired
    private EnumTypeExportRpc enumTypeExportRpc;

    @Autowired
    private SurveyTaskQueryClient surveyTaskQueryClient;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 查询优惠券列表
     * @param tradeQueryParam
     * @param pageCondition
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.CouponRpcImpl.findAllCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public CouponResultVO findAllCoupons(TradeQueryParam tradeQueryParam, PageCondition pageCondition, SkuInfoVO skuInfoVO) {
        logger.info("CouponRpcImpl-->findAllCoupons-->findAllCoupons4MainTrade before rcp call| pageCondition={}, tradeQueryParam={}", JsonUtil.toJSONString(pageCondition), JsonUtil.toJSONStringWithDateFormat(tradeQueryParam));

        ComponentParam componentParam;
        try {
            componentParam = CouponTradeBuilder.build(tradeQueryParam, pageCondition);
            this.getComponentParamSpu(componentParam,skuInfoVO);
        }catch (Exception e){
            logger.error("CouponRpcImpl-->findAllCoupons-->componentParam Error!",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.COUPONS_PARAM_CONVERT_ERROR);
        }
        logger.info("CouponRpcImpl-->findAllCoupons-->findAllCoupons4MainTrade before rcp call,componentParam={}", JsonUtil.toJSONStringWithDateFormat(componentParam));
        CouponComponentResultWithPage couponSopResultWithPage = couponComponentService.findAllCoupons(componentParam);
        logger.info("CouponRpcImpl-->findAllCoupons-->findAllCoupons4MainTrade after rcp call| couponSopResultWithPage={}", JsonUtil.toJSONStringWithDateFormat(couponSopResultWithPage));

        CouponResultVO couponResultVO = CouponUtil.translateCouponResultDTO(couponSopResultWithPage, duccUtil);
        return couponResultVO;
    }

    /**
     * 智能选券
     *
     * @param tradeQueryParam
     * @param pageCondition
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.CouponRpcImpl.recommendUsableCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public SelectCouponResult recommendUsableCoupons(TradeQueryParam tradeQueryParam, PageCondition pageCondition, SkuInfoVO skuInfoVO) {
        logger.info("CouponRpcImpl-->recommendUsableCoupons before rcp call| pageCondition={}, tradeQueryParam={}", JsonUtil.toJSONString(pageCondition), JsonUtil.toJSONStringWithDateFormat(tradeQueryParam));

        ComponentParam componentParam;
        try {
            componentParam = CouponTradeBuilder.build(tradeQueryParam, pageCondition);
            this.getComponentParamSpu(componentParam,skuInfoVO);
        }catch (Exception e){
            logger.error("CouponRpcImpl-->recommendUsableCoupons-->componentParam Error!",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.COUPONS_PARAM_CONVERT_ERROR);
        }
        logger.info("CouponRpcImpl-->recommendUsableCoupons before rcp call| componentParam:{}",JsonUtil.toJSONString(componentParam));
        CouponComponentResult couponResult = couponComponentService.recommendCoupons(componentParam);
        logger.info("CouponRpcImpl-->recommendUsableCoupons after rcp call| couponResult={}", JsonUtil.toJSONStringWithDateFormat(couponResult));

        SelectCouponResult selectCouponResult = CouponUtil.translateSelectCouponResult(couponResult, duccUtil);
        return selectCouponResult;
    }

    /**
     * 查询优惠券
     *
     * @param id
     * @param tradeQueryParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.CouponRpcImpl.findCouponsByIds4MainTrade", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public CouponInfoDTO findCouponsByIds4MainTrade(String id, TradeQueryParam tradeQueryParam, SkuInfoVO skuInfoVO) {
        Set<String> couponIds = new HashSet<>(1);
        couponIds.add(id);
        ComponentParam componentParam;
        try {
            componentParam = CouponTradeBuilder.build(tradeQueryParam, null);
            this.getComponentParamSpu(componentParam,skuInfoVO);
        }catch (Exception e){
            logger.error("CouponRpcImpl-->findCouponsByIds4MainTrade-->componentParam Error!",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.COUPONS_PARAM_CONVERT_ERROR);
        }
        logger.info("CouponRpcImpl-->findCouponsByIds4MainTrade before rcp call| componentParam={}", JsonUtil.toJSONStringWithDateFormat(componentParam));
        CouponComponentResult couponResult = couponComponentService.findCouponsByIds(componentParam,couponIds);
        logger.info("CouponRpcImpl-->findCouponsByIds4MainTrade after rcp call| couponResult={}", JsonUtil.toJSONStringWithDateFormat(couponResult));

        SelectCouponResult selectCouponResult = CouponUtil.translateSelectCouponResult(couponResult, duccUtil);

        if (selectCouponResult == null || CollectionUtil.isEmpty(selectCouponResult.getCouponInfoDTOList())) {
            return null;
        }

        for (CouponInfoDTO couponInfoDTO : selectCouponResult.getCouponInfoDTOList()) {
            if (id.equals(couponInfoDTO.getId())) {

                if (CollectionUtil.isEmpty(couponInfoDTO.getSupportSkuSet())) {
                    logger.info("CouponRpcImpl-->findCouponsByIds4MainTrade coupon no supportSku| couponInfoDTO={}", JsonUtil.toJSONStringWithDateFormat(couponInfoDTO));
                    return null;
                } else {
                    return couponInfoDTO;
                }
            }
        }

        return null;
    }

    /**
     * 检查是否可以选中
     *
     * @param tradeQueryParam
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.CouponRpcImpl.checkOrderSelectedCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public SelectCouponResult checkOrderSelectedCoupons(TradeQueryParam tradeQueryParam, SkuInfoVO skuInfoVO) {
        ComponentParam componentParam;
        try {
            componentParam = CouponTradeBuilder.build(tradeQueryParam, null);
            this.getComponentParamSpu(componentParam,skuInfoVO);
        }catch (Exception e){
            logger.error("CouponRpcImpl-->checkOrderSelectedCoupons-->componentParam Error!",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.COUPONS_PARAM_CONVERT_ERROR);
        }
        logger.info("CouponRpcImpl-->checkedCoupons before rcp call| tradeQueryParam={}", JsonUtil.toJSONStringWithDateFormat(tradeQueryParam));
        CouponComponentResult couponResult = couponComponentService.checkSelectedCoupons(componentParam);
        logger.info("CouponRpcImpl-->checkedCoupons after rcp call| couponResult={}", JsonUtil.toJSONStringWithDateFormat(couponResult));

        SelectCouponResult selectCouponResult = CouponUtil.translateSelectCouponResult(couponResult, duccUtil);
        return selectCouponResult;
    }

    /**
     * 随访优惠券
     *
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponRpcImpl.queryUserTaskRewards", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskRewardDTO> queryUserTaskRewards(TaskUserRewardsQueryParam param) {
        logger.info("CouponRpcImpl-->queryUserTaskRewards, param={}", JsonUtil.toJSONString(param));
        List<SurveyTaskRewardDTO> surveyTaskRewardDTOs = new ArrayList<>();
        try {
            JsfResult<List<SurveyTaskRewardDTO>> listJsfResult = surveyTaskQueryClient.queryUserTaskRewards(param, new NhpClientInfo());
            if (Objects.nonNull(listJsfResult)) {
                return listJsfResult.getData();
            }
        }catch (Exception e){
            logger.error("CouponRpcImpl --> queryUserTaskRewards Error!",e);
        }
        return surveyTaskRewardDTOs;
    }

    /**
     * 推荐可用优惠券
     * 文档：http://cjg.jd.com/web/#!/methodextend/16830?interId=16824
     * @param couponRequestDto 请求参数
     * @return 优惠券信息
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl.CouponRpcImpl.recommendUsableCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxCouponDto recommendUsableCoupons(CouponRequestDto couponRequestDto, String userPin, Integer channel) {
        logger.info("CouponRpcImpl->recommendUsableCoupons->couponRequestDto={}, userPin={}, channel={}", JsonUtil.toJSONString(couponRequestDto), userPin, channel);
        RxCouponDto rxCouponDto = null;
        try {
            CouponClient couponClient = this.buildCouponClient(userPin, channel);
            logger.info("CouponRpcImpl->recommendUsableCoupons->before->couponRequestDto={}, couponClient={}", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient));
            JsfResult<RxCouponDto> rxCouponDtoJsfResult = couponExport.recommendUsableCoupons(couponRequestDto, couponClient);
            logger.info("CouponRpcImpl->recommendUsableCoupons->after->rxCouponDtoJsfResult={}", JsonUtil.toJSONString(rxCouponDtoJsfResult));
            if (BusinessErrorCode.SUCCESS.getCode().equals(rxCouponDtoJsfResult.getCode())) {
                rxCouponDto = rxCouponDtoJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("CouponRpcImpl->recommendUsableCoupons->error pin={}, couponRequestDto={}", userPin, JsonUtil.toJSONString(couponRequestDto), e);
            Profiler.businessAlarm(UmpCustomKeyConstant.PRE_SUBMIT_RECOMMEND_USABLE_COUPONS_ERROR, String.format("预提单获取优惠券列表接口调用失败,重要！！！CouponRpcImpl recommendUsableCoupons error,用户%s, 失败原因:%s", userPin, e.getMessage()));
        }
        this.updateCouponDiscount(rxCouponDto);
        return rxCouponDto;
    }

    /**
     * 选中 优惠券信息
     *
     * @param couponRequestDto 优惠券参数
     * @param couponClient
     * @return 优惠券列表
     */
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl.CouponRpcImpl.chooseCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public RxCouponDto chooseCoupon(CouponRequestDto couponRequestDto, CouponClient couponClient) {
        logger.info("CouponServiceImpl.selectCoupon->selectCoupon,couponRequestDto={},couponClient={}",
                JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient));
        RxCouponDto rxCouponDto = null;
        try {
            logger.info("CouponServiceImpl selectCoupon before pin={}, couponRequestDto={},couponClient={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient));
            JsfResult<RxCouponDto> rxCouponDtoJsfResult = couponExport.selectCoupon(couponRequestDto, couponClient);
            logger.info("CouponServiceImpl selectCoupon after pin={}, couponRequestDto={},couponClient={},rxCouponDtoJsfResult={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient), JsonUtil.toJSONString(rxCouponDtoJsfResult));
            if (BusinessErrorCode.SUCCESS.getCode().equals(rxCouponDtoJsfResult.getCode())) {
                rxCouponDto = rxCouponDtoJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("CouponServiceImpl selectCoupon error pin={}, couponRequestDto={},couponClient={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient), e);
            Profiler.businessAlarm(UmpKeyConstant.NETHP_DIAG_COUPON_ERROR, String.format("选中优惠券接口调用失败,重要！！！CouponServiceImpl selectCoupon error,用户%s,失败原因:%s", couponClient.getUserPin(), e.getMessage()));
        }
        updateCouponDiscount(rxCouponDto);
        return rxCouponDto;
    }

    /**
     * 取消选中
     *
     * @param couponRequestDto 优惠券参数
     * @param couponClient
     * @return 优惠券列表
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl.CouponRpcImpl.cancelCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxCouponDto cancelCoupon(CouponRequestDto couponRequestDto, CouponClient couponClient) {
        logger.info("CouponRpcImpl->cancelCoupon,couponRequestDto={},couponClient={}",
                JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient));
        RxCouponDto rxCouponDto = null;
        try {
            logger.info("CouponRpcImpl->cancelCoupon before pin={} couponRequestDto={},couponClient={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient));
            JsfResult<RxCouponDto> rxCouponDtoJsfResult = couponExport.unSelectCoupon(couponRequestDto, couponClient);
            logger.info("CouponRpcImpl->cancelCoupon after pin={}, couponRequestDto={},couponClient={},rxCouponDtoJsfResult={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient), JsonUtil.toJSONString(rxCouponDtoJsfResult));
            if (BusinessErrorCode.SUCCESS.getCode().equals(rxCouponDtoJsfResult.getCode())) {
                rxCouponDto = rxCouponDtoJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("CouponRpcImpl->cancelCoupon error pin={}, couponRequestDto={},couponClient={}",
                    couponClient != null ? couponClient.getUserPin() : "", JsonUtil.toJSONString(couponRequestDto), JsonUtil.toJSONString(couponClient), e);
            Profiler.businessAlarm(UmpKeyConstant.NETHP_DIAG_COUPON_ERROR, String.format("取消优惠券接口调用失败,重要！！！CouponServiceImpl unSelectCoupon error,用户%s,失败原因:%s", couponClient.getUserPin(), e.getMessage()));
        }
        updateCouponDiscount(rxCouponDto);
        return rxCouponDto;
    }

    @Override
    public List<SimpleRxCouponDto> getCouponCache(String pin, Integer channel) {
        logger.info("CouponRpcImpl->getCouponCache before pin={}, channel={}", pin, channel);
        try {
            CouponClient couponClient = buildCouponClient(pin, channel);
            JsfResult<List<SimpleRxCouponDto>> couponCache = couponExport.getCouponCache(couponClient);
            logger.info("CouponRpcImpl->getCouponCache after pin={}, couponClient={}, rxCouponDtoJsfResult={}", pin, JsonUtil.toJSONString(couponClient), JsonUtil.toJSONString(couponCache));
            if (BusinessErrorCode.SUCCESS.getCode().equals(couponCache.getCode())) {
                if (CollectionUtil.isNotEmpty(couponCache.getData())) {
                    return couponCache.getData();
                } else {
                    List<SimpleRxCouponDto> simpleRxCouponDtoList = new ArrayList<>();
                    return simpleRxCouponDtoList;
                }
            } else {
                //认为是查询失败,则返回null
                return null;
            }
        } catch (Throwable e) {
            logger.error("CouponServiceImpl->getCouponCache->error-> pin={}", pin, e);
            Profiler.businessAlarm(UmpKeyConstant.NETHP_DIAG_COUPON_ERROR, String.format("调用缓存优惠券失败,CouponRpcImpl->getCouponCache->error,用户%s,失败原因:%s", pin, e.getMessage()));
        }
        return null;
    }

    /**
     * 重新计算折扣金额
     * b2c计算折扣金额时只有东券+运费券，不含京券
     * 互医可以使用东券，需要重新计算折扣金额
     * @param rxCouponDto
     */
    private void updateCouponDiscount(RxCouponDto rxCouponDto) {
        if (Objects.nonNull(rxCouponDto) && CollectionUtil.isNotEmpty(rxCouponDto.getCacheCoupons())) {
            BigDecimal couponDiscount = BigDecimal.ZERO;
            for (SimpleRxCouponDto simpleRxCouponDto : rxCouponDto.getCacheCoupons()) {
                couponDiscount = couponDiscount.add(simpleRxCouponDto.getDiscount());
            }
            rxCouponDto.setCouponDiscount(couponDiscount);
        }
    }

    /**
     * 构建券查询客户端信息
     *
     * @param userPin 用户pin
     * @param channel 渠道
     * @return 券接口的客户端信息
     */
    private CouponClient buildCouponClient(String userPin, Integer channel) {
        String inetAddressNoException = IpUtil.getInetAddressNoException(true);
        if (StringUtil.isBlank(inetAddressNoException)) {
            inetAddressNoException = "127.0.0.1";
        }
        CouponClient couponClient = new CouponClient();
        couponClient.setUserPin(userPin);
        couponClient.setChannel(enumTypeExportRpc.getJdChannel(channel));
        couponClient.setUserIp(inetAddressNoException);
        couponClient.setOrderKey(CouponConstant.NETHPDIAG_COMMONCOUPON_ORDERKEY);
        return couponClient;
    }


    private void getComponentParamSpu(ComponentParam componentParam,SkuInfoVO skuInfoVO){
        if(grayscaleService.simpleGrayscale(GrayscaleConstants.COUPON_SPU_SWITCH, StringUtil.isNotBlank(componentParam.getPin()) ? componentParam.getPin() : "1",true)){
            List<ComponentSku> componentSkus = componentParam.getComponentSkus();
            if(CollectionUtil.isNotEmpty(componentSkus)){
                for(ComponentSku componentSku : componentSkus){
                    Map<String, String> attributeMap = componentSku.getAttributeMap();
                    if(MapUtils.isEmpty(attributeMap)){
                        attributeMap = Maps.newHashMap();
                    }
                    attributeMap.put(SkuRelationDict.SPU_ID.getName(),skuInfoVO.getItemId());
                    componentSku.setAttributeMap(attributeMap);
                }
                componentParam.setComponentSkus(componentSkus);
            }
        }
    }
}
