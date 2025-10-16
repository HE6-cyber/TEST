package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl;

import com.google.common.collect.Maps;
import com.jd.coupon.business.record.client.domain.ChannelParam;
import com.jd.coupon.business.record.client.domain.CouponGlobalParam;
import com.jd.coupon.business.record.client.domain.InformationParam;
import com.jd.coupon.client.FreeCouponFindSoaService;
import com.jd.coupon.client.FreeCouponSoaService;
import com.jd.coupon.client.domain.*;
import com.jd.coupon.soa.business.client.param.component.ComponentSku;
import com.jd.coupon.soa.business.client.param.component.GuideComponentParam;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.ComponentResult;
import com.jd.coupon.soa.business.client.service.GuideComponentService;
import com.jd.couponservice.client.dict.CouponPlatformRuleDict;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.dict.CouponSortColumnDict;
import com.jd.mycoupon.client.dict.CouponSortTypeDict;
import com.jd.mycoupon.client.param.*;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.CouponGeneralListResult;
import com.jd.mycoupon.client.service.MyCouponGeneralService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.tp.common.masterdata.BU;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 通用券列表服务RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class CouponGeneralServiceRpcImpl implements CouponGeneralServiceRpc {

    @Resource
    private MyCouponGeneralService myCouponGeneralService;
    @Resource
    private FreeCouponFindSoaService freeCouponFindSoaService;
    @Resource
    private FreeCouponSoaService freeCouponSoaService;
    @Resource
    private JimRedisService jimRedisService;
    @Resource
    private GuideComponentService guideComponentService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.getGeneralCouponByCouponId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CouponGeneral> getGeneralCouponByCouponId(CouponGeneralParam param) {
        RequestInfo requestInfo = this.buildRequestInfo();
        log.info("CouponGeneralServiceRpcImpl->getGeneralCouponByCouponId->param={}, requestInfo={}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(requestInfo));
        try {
            CouponGeneralListResult couponGeneralListResult = myCouponGeneralService.getGeneralCouponByCouponId(param, false, requestInfo);
            log.info("CouponGeneralServiceRpcImpl->getGeneralCouponByCouponId->couponGeneralListResult={}", JsonUtil.toJSONString(couponGeneralListResult));
            if (Objects.nonNull(couponGeneralListResult) && couponGeneralListResult.isSuccess() && couponGeneralListResult.getResultCode() == 200) {
                return couponGeneralListResult.getCouponGeneralList();
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->getGeneralCouponByCouponId-> Error!", e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_GENERAL_COUPON_BY_COUPONID_ERROR);
        }
        return null;
    }

    /**
     * 通过userPin查询主站优惠券信息
     *
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.getGeneralUsableCouponListByPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CouponGeneralListResult getGeneralUsableCouponListByPage(String userPin, Integer pageNo, Integer pageSize) {
        log.info("CouponGeneralServiceRpcImpl->getGeneralUsableCouponListByPage->userPin={},pageNo={},pageSize={}", userPin, pageNo, pageSize);
        try {
            RequestInfo requestInfo = this.buildRequestInfo();

            CouponGeneralListParam couponGeneralListParam = new CouponGeneralListParam();
            couponGeneralListParam.setSortColumnDict(CouponSortColumnDict.BY_CREATE_TIME);
            couponGeneralListParam.setSortTypeDict(CouponSortTypeDict.BY_DESC);
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(userPin);
            couponGeneralListParam.setUserInfo(userInfo);

            PageInfo pageInfo = new PageInfo();
            pageInfo.setPageNumber(1);
            pageInfo.setPageSize(100);
            if (Objects.nonNull(pageNo)) {
                pageInfo.setPageNumber(pageNo);
            }
            if (Objects.nonNull(pageSize)) {
                pageInfo.setPageSize(pageSize);
            }

            log.info("CouponGeneralServiceRpcImpl->getGeneralUsableCouponListByPage->requestInfo={},couponGeneralListParam={},pageInfo={}", JsonUtil.toJSONString(requestInfo), JsonUtil.toJSONString(couponGeneralListParam), JsonUtil.toJSONString(pageInfo));
            CouponGeneralListResult couponGeneralListResult = myCouponGeneralService.getGeneralUsableCouponListByPage(couponGeneralListParam, pageInfo, requestInfo);
            log.info("CouponGeneralServiceRpcImpl->getGeneralUsableCouponListByPage->couponGeneralListResult={}", JsonUtil.toJSONString(couponGeneralListResult));
            if (Objects.nonNull(couponGeneralListResult) && couponGeneralListResult.isSuccess() && couponGeneralListResult.getResultCode() == 200) {
                return couponGeneralListResult;
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->getGeneralUsableCouponListByPage-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_USABLE_COUPON_LIST_BY_PAGE,
                    System.currentTimeMillis(),
                    String.format("查通用券列表服务异常。活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID), userPin));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.findCouponRuleBatch", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BatchFindRuleResult findCouponRuleBatch(List<String> putKeyList) {
        log.info("CouponGeneralServiceRpcImpl->findCouponRuleBatch->putKeyList={}", JsonUtil.toJSONString(putKeyList));
        if (CollectionUtil.isEmpty(putKeyList)) {
            return null;
        }
        try {
            String key = "CouponGeneralServiceRpcImpl_findCouponRuleBatch_" + JsonUtil.toJSONString(putKeyList);
            String value = jimRedisService.get(key);
            if (StringUtil.isNotBlank(value)) {
                BatchFindRuleResult cacheCouponRuleBatch = JsonUtil.parseObject(value, BatchFindRuleResult.class);
                log.info("CouponGeneralServiceRpcImpl->findCouponRuleBatch->cacheCouponRuleBatch={}", JsonUtil.toJSONString(cacheCouponRuleBatch));
                return cacheCouponRuleBatch;
            }
            BatchFindRuleParam param = buildBatchFindRuleParam(putKeyList);
            log.info("CouponGeneralServiceRpcImpl->findCouponRuleBatch->param={}", JsonUtil.toJSONString(param));
            BatchFindRuleResult couponRuleBatch = freeCouponFindSoaService.findCouponRuleBatch(param);
            log.info("CouponGeneralServiceRpcImpl->findCouponRuleBatch->couponRuleBatch={}", JsonUtil.toJSONString(couponRuleBatch));
            //code码表 https://joyspace.jd.com/sheets/kwZI4OvYU6VprYMOyQRc
            if (Objects.nonNull(couponRuleBatch) && Objects.nonNull(couponRuleBatch.getBaseResult()) && couponRuleBatch.getBaseResult().getResultCode() == 200) {
                jimRedisService.setEx(key, JsonUtil.toJSONString(couponRuleBatch), 5, TimeUnit.MINUTES);
                return couponRuleBatch;
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->couponRuleBatch-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_FINDCOUPONRULEBATCH,
                    System.currentTimeMillis(),
                    String.format("批量获取优惠券活动所有信息。logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.validateGetCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean validateGetCoupon(String encryptedKey, Long ruleId, String activeType, String userPin) {
        try {
            List<ValidateGetCouponParam> validateGetCouponParams = new ArrayList<>();
            ValidateGetCouponParam validateGetCouponParam = new ValidateGetCouponParam();

            BaseGetCouponParam baseGetCouponParam = new BaseGetCouponParam();
            baseGetCouponParam.setEncryptedKey(encryptedKey);
            baseGetCouponParam.setRuleId(ruleId);
            baseGetCouponParam.setUserPin(userPin);
            validateGetCouponParam.setBaseGetCouponParam(baseGetCouponParam);

            validateGetCouponParam.setChannelParam(this.buildFreeCouponFindSoaServiceChannelParam());
            validateGetCouponParam.setInformationParam(this.buildInformationParam(activeType));

            validateGetCouponParams.add(validateGetCouponParam);
            log.info("CouponGeneralServiceRpcImpl->validateGetCoupon->validateGetCouponParams={}", JsonUtil.toJSONString(validateGetCouponParams));
            List<ValidateGetCouponResult> rpcResult = freeCouponFindSoaService.validateGetCoupon(validateGetCouponParams);
            log.info("CouponGeneralServiceRpcImpl->validateGetCoupon->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            if(rpcResult == null){
                return false;
            }
            ValidateGetCouponResult validateGetCouponResult = rpcResult.get(0);
            if(validateGetCouponResult.getBaseResult() == null || !Objects.equals(validateGetCouponResult.getBaseResult().getResultCode(), 200)){
                return false;
            }
            return true;
        } catch (Throwable e) {
            log.error("CouponGeneralServiceRpcImpl->validateGetCoupon-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_FINDCOUPONRULEBATCH,
                    System.currentTimeMillis(),
                    String.format("校验PIN是否可以领取优惠卷异常。logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.batchGetCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BatchGetCouponResult batchGetCoupon(String pin, BatchFindRuleResult batchFindRuleResult) {
        log.info("CouponGeneralServiceRpcImpl->batchGetCoupon->pin={},batchFindRule={}", pin, JsonUtil.toJSONString(batchFindRuleResult));
        try {
            BatchGetCouponParam batchGetCouponParam = buildBatchGetCouponParam(pin, batchFindRuleResult);
            if (StringUtil.isBlank(pin) || CollectionUtil.isEmpty(batchGetCouponParam.getBatchBaseGetCouponParams())) {
                return null;
            }
            log.info("CouponGeneralServiceRpcImpl->batchGetCoupon->param={}", JsonUtil.toJSONString(batchGetCouponParam));
            BatchGetCouponResult batchGetCouponResult = freeCouponSoaService.batchGetCoupon(batchGetCouponParam);
            log.info("CouponGeneralServiceRpcImpl->batchGetCoupon->batchGetCouponResult={}", JsonUtil.toJSONString(batchGetCouponResult));
            //code码表 https://joyspace.jd.com/sheets/kwZI4OvYU6VprYMOyQRc
            if (Objects.nonNull(batchGetCouponResult) && Objects.nonNull(batchGetCouponResult.getBaseResult()) && batchGetCouponResult.getBaseResult().getResultCode() == 100) {
                return batchGetCouponResult;
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->batchGetCoupon-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_BATCHGETCOUPON,
                    System.currentTimeMillis(),
                    String.format("批量领取优惠券失败。logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.batchGetCoupon2", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BatchGetCouponResult batchGetCoupon2(String pin, List<BatchBaseGetCouponParam> list) {
        log.info("CouponGeneralServiceRpcImpl->batchGetCoupon2->pin={},list={}", pin, JsonUtil.toJSONString(list));
        try {
            BatchGetCouponParam batchGetCouponParam = buildBatchGetCouponParam2(pin, list);
            if (StringUtil.isBlank(pin) || CollectionUtil.isEmpty(batchGetCouponParam.getBatchBaseGetCouponParams())) {
                return null;
            }
            log.info("CouponGeneralServiceRpcImpl->batchGetCoupon2->param={}", JsonUtil.toJSONString(batchGetCouponParam));
            BatchGetCouponResult batchGetCouponResult = freeCouponSoaService.batchGetCoupon(batchGetCouponParam);
            log.info("CouponGeneralServiceRpcImpl->batchGetCoupon2->batchGetCouponResult={}", JsonUtil.toJSONString(batchGetCouponResult));
            //code码表 https://joyspace.jd.com/sheets/kwZI4OvYU6VprYMOyQRc
            if (Objects.nonNull(batchGetCouponResult) && Objects.nonNull(batchGetCouponResult.getBaseResult()) && batchGetCouponResult.getBaseResult().getResultCode() == 100) {
                return batchGetCouponResult;
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->batchGetCoupon2-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_BATCHGETCOUPON,
                    System.currentTimeMillis(),
                    String.format("批量领取优惠券失败。logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }



    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CouponGeneralServiceRpcImpl.findCanUseCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ComponentCanUseCouponResult findCanUseCoupons(String pin, List<ProductInfo> skuInfoVOList) {
        log.info("CouponGeneralServiceRpcImpl->findCanUseCoupons->pin={},skuInfoVOList={}", pin, JsonUtil.toJSONString(skuInfoVOList));
        try {
            GuideComponentParam param = new GuideComponentParam();
            param.setPin(pin);
            param.setComponentSkuList(buildComponentSkuList(skuInfoVOList));
            param.setComponentParamMap(buildComponentParamMap());
            param.setCouponGlobalParam(buildCouponGlobalParam());
            log.info("CouponGeneralServiceRpcImpl->findCanUseCoupons->param={}", JsonUtil.toJSONString(param));
            ComponentResult<ComponentCanUseCouponResult> canUseCoupons = guideComponentService.findCanUseCoupons(param);
            log.info("CouponGeneralServiceRpcImpl->findCanUseCoupons->canUseCoupons={}", JsonUtil.toJSONString(canUseCoupons));
            //错误码表 https://cf.jd.com/pages/viewpage.action?pageId=135899267
            if (Objects.nonNull(canUseCoupons) && Objects.nonNull(canUseCoupons.getResultCode()) && canUseCoupons.getResultCode() == 1) {
                return canUseCoupons.getResultData();
            }
        } catch (Exception e) {
            log.error("CouponGeneralServiceRpcImpl->findCanUseCoupons-> Error!", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_GENERAL_FINDCANUSECOUPONS,
                    System.currentTimeMillis(),
                    String.format("批量查询sku可用优惠券。logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    private List<ComponentSku> buildComponentSkuList(List<ProductInfo> productInfoList) {
        List<ComponentSku> list = new ArrayList<>();
        for (ProductInfo productInfo : productInfoList) {
            ComponentSku componentSku = new ComponentSku();
            componentSku.setUuid(UUID.randomUUID().toString());
            componentSku.setSku(productInfo.getSkuId());
            Map<String, String> map = new HashMap();
            map.put("categoryId", productInfo.getCatid().toString());
            map.put("venderId", productInfo.getVenderId().toString());
            map.put("isCanUseDong", productInfo.getCanUseDQ().toString());
            map.put("isCanUseJing", productInfo.getCanUseJQ().toString());
            map.put("isGlobal", productInfo.getIsGlobalPurchase() != null ? productInfo.getIsGlobalPurchase().toString() : "0");
            map.put("vender_bizid", productInfo.getVenderBizid());
            map.put("spuId", productInfo.getSpuId());
            map.put("isSXQJ", StringUtil.isNotBlank(productInfo.getSxqj()) ? productInfo.getSxqj() : "0");
            map.put("msbybt", StringUtil.isNotBlank(productInfo.getMsbybt()) ? productInfo.getMsbybt() : "0");
            map.put("isGlobal", productInfo.getIsGlobalPurchase().toString());
            componentSku.setComponentSkuMap(map);
            list.add(componentSku);
        }
        return list;
    }

    private Map<String, String> buildComponentParamMap() {
        //todo https://joyspace.jd.com/pages/C07onrKuBLztBDPhqWii
        Map<String, String> map = new HashMap();
        map.put("platform", "2");
        map.put("orgType", "2");
        map.put("app", "1");
        map.put("sysId", "1");
        return map;
    }

    private BatchGetCouponParam buildBatchGetCouponParam(String userPin, BatchFindRuleResult batchFindRuleResult) {
        BatchGetCouponParam param = new BatchGetCouponParam();
        param.setBatchBaseGetCouponParams(bulidBatchBaseGetCouponParam(batchFindRuleResult));
        param.setUserPin(userPin);
        param.setChannelParam(buildFreeCouponSoaServiceChannelParam());
        //不影响优惠券侧的发券业务，仅透传给风控
        String activeType = batchFindRuleResult.getFindResultMap().values().stream().findFirst().get().getCouponRule().getActiveType();
        param.setInformationParam(buildInformationParam(activeType));
        param.setCouponGlobalParam(buildCouponGlobalParam());
        param.setRequestId(UUID.randomUUID().toString());
        param.setRequestRetry(false);
        param.setBatchGetWithTransaction(false);
        return param;
    }

    private BatchGetCouponParam buildBatchGetCouponParam2(String userPin,  List<BatchBaseGetCouponParam> list) {
        BatchGetCouponParam param = new BatchGetCouponParam();
        param.setBatchBaseGetCouponParams(list);
        param.setUserPin(userPin);
        param.setChannelParam(buildFreeCouponSoaServiceChannelParam());
        //不影响优惠券侧的发券业务，仅透传给风控
//        String activeType = batchFindRuleResult.getFindResultMap().values().stream().findFirst().get().getCouponRule().getActiveType();
        param.setInformationParam(buildInformationParam(null));
        param.setCouponGlobalParam(buildCouponGlobalParam());
        param.setRequestId(UUID.randomUUID().toString());
        param.setRequestRetry(false);
        param.setBatchGetWithTransaction(false);
        return param;
    }

    private CouponGlobalParam buildCouponGlobalParam() {
        CouponGlobalParam couponGlobalParam = new CouponGlobalParam();
        couponGlobalParam.setSite("zh");
        couponGlobalParam.setLocaleStr("zh_CN");
        couponGlobalParam.setTimeZoneStr("GMT+8");
        couponGlobalParam.setBuID(BU.JD_COM.getIdString());
        couponGlobalParam.setFlowId("1");
        couponGlobalParam.setAppName("2332");
        couponGlobalParam.setIp(IpUtil.getInet4AddressNoException());
        return couponGlobalParam;
    }

    private InformationParam buildInformationParam(String activeType) {
        //https://joyspace.jd.com/pages/1nmeT8koUCK1GeKFVsm5
        InformationParam param = new InformationParam();
        param.setPlatform("2");
        param.setOrgType("1");
        param.setCountry("cn");
        param.setLanguage("zh_CN");
        param.setChildActivityId("-1");
        param.setChildActiveName("-1");
        param.setChildActivityTime("-1");
        param.setChildActivityUrl("-1");
        param.setOpenId("-1");
        param.setActivityArea("-1");
        param.setApplicantErp("-1");
        param.setClientIp("-1");
        param.setEid("-1");
        param.setFp("-1");
        param.setShshshfp("-1");
        param.setShshshfpa("-1");
        param.setShshshfpb("-1");
        param.setJda("-1");
        param.setClient("-1");
        param.setClientVersion("-1");
        param.setUuid("-1");
        param.setOsVersion("-1");
        param.setBrand("-1");
        param.setModel("-1");
        param.setNetworkType("-1");
        param.setReferUrl("-1");
        param.setUserAgent("-1");
        param.setActivityType(activeType);
        param.setIsRvc("0");
        param.setPageClickKey("-1");

        return param;
    }

    private List<BatchBaseGetCouponParam> bulidBatchBaseGetCouponParam(BatchFindRuleResult batchFindRuleResult) {
        List<BatchBaseGetCouponParam> list = new ArrayList<>();
        Map<String, FindCouponRuleResult> findResultMap = batchFindRuleResult.getFindResultMap();
        for (FindCouponRuleResult value : findResultMap.values()) {
            BatchBaseGetCouponParam param = new BatchBaseGetCouponParam();
            param.setRuleId(Long.valueOf(value.getCouponRule().getId()));
            param.setEncryptedKey(value.getCouponRule().getEncryptedKey());
            param.setDynamicExtensions(Maps.newHashMap());
            list.add(param);
        }
        return list;
    }

    private BatchFindRuleParam buildBatchFindRuleParam(List<String> putKeyList) {
        BatchFindRuleParam param = new BatchFindRuleParam();
        param.setBaseFindCouponRuleParamList(buildBaseFindCouponRuleParamList(putKeyList));
        param.setChannelParam(buildFreeCouponFindSoaServiceChannelParam());
        return param;
    }

    private List<BaseFindCouponRuleParam> buildBaseFindCouponRuleParamList(List<String> putKeyList) {
        List<BaseFindCouponRuleParam> list = new ArrayList<>();
        for (String putKey : putKeyList) {
            //只入参putKey： 可以查出活动所有信息，包括加密key字段（加密key用于发券）。
            //只入参ruleId：可以查出部分活动信息（不包含加密key）。
            //只入参couponKey：目前可以查出活动所有信息，后期要做治理，不返回加密key。不建议大家入参couponKey查加密key。
            //只入参linkKey: 可以查出所有活动信息，前提是需要对调用方加白名单。
            BaseFindCouponRuleParam baseFindCouponRuleParam = new BaseFindCouponRuleParam();
            baseFindCouponRuleParam.setPutKey(putKey);
            list.add(baseFindCouponRuleParam);
        }
        return list;
    }

    private ChannelParam buildFreeCouponFindSoaServiceChannelParam() {
        ChannelParam channelParam = new ChannelParam();
        channelParam.setAppId(FrontConstant.JDOS_APP_NAME);
        channelParam.setAppToken("FCAB496E_7E5F986B");
        channelParam.setPlatformId(FrontConstant.JDOS_APP_NAME);
        channelParam.setPlatformToken("FCAB496E_5D527498");
        return channelParam;
    }

    private ChannelParam buildFreeCouponSoaServiceChannelParam() {
        ChannelParam channelParam = new ChannelParam();
        channelParam.setAppId(FrontConstant.JDOS_APP_NAME);
        channelParam.setAppToken("F13FFC6C_7E5F986B");
        channelParam.setPlatformId(FrontConstant.JDOS_APP_NAME);
        channelParam.setPlatformToken("F13FFC6C_5D527498");
        return channelParam;
    }

    private RequestInfo buildRequestInfo() {
        RequestInfo requestInfo = new RequestInfo();
        // 客户端渠道 1--PC 2--APP 3--微信手Q 100--全渠道
        requestInfo.setChannel(2);
        requestInfo.setSystemName("jdos");
        requestInfo.setSystemCode("NEWNETHPFRONT");
        requestInfo.setIp(IpUtil.getInet4AddressNoException());
        requestInfo.setPlatForm(String.valueOf(CouponPlatformRuleDict.JDAPP.getValue()));
        requestInfo.setAppId(FrontConstant.APP_ID);
        requestInfo.setCouponGlobalParam(buildCouponGlobalParam());
        return requestInfo;
    }

}
