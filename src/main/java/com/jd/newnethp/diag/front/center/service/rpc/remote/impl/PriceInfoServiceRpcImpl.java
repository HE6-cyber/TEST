package com.jd.newnethp.diag.front.center.service.rpc.remote.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.pap.priceinfo.sdk.domain.request.PriceInfoRequest;
import com.jd.pap.priceinfo.sdk.domain.response.PriceInfoResponse;
import com.jd.pap.priceinfo.sdk.domain.response.PriceResult;
import com.jd.pap.priceinfo.sdk.service.PriceInfoService;
import com.jd.trade.guide.sdk.domain.param.PurchasePriceEnum;
import com.jd.trade.guide.sdk.domain.param.SimpleGuideRequest;
import com.jd.trade.guide.sdk.domain.result.BatchResult;
import com.jd.trade.guide.sdk.domain.result.GuideMultiResultModule;
import com.jd.trade.guide.sdk.service.GuideService;
import com.jd.trade.guide.sdk.utils.GuideModuleUtils;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/7/27 15:57
 */
@Service
public class PriceInfoServiceRpcImpl implements PriceInfoServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PriceInfoService priceInfoService;
    @Autowired
    private GuideService guideService;
    @AngelEyeInvoker(description = "根据skudId查真实价格")
    @Override
    public Map<String, String> getRealPriceInfo(Set<String> requestSkudIds) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("rpc.jd.pap.priceInfoService.getRealPriceInfo");
        Map<String, String> priceMapResult =new HashMap<>();
        try {
            if(CollectionUtil.isEmpty(requestSkudIds)){
                logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfo requestSkudIds is null");
                return priceMapResult;
            }
            PriceInfoRequest request = new PriceInfoRequest();
            // 请求数据的类型（1:价格 2:信息 3:标签）
            request.setPriceInfos(new HashSet<Integer>(Arrays.asList(1,2)));
            // 流量渠道（1:主站 2:移动端 4:QQ 5:微信 8:一号店）
            request.setChannel(1);
            request.setSkuIds(requestSkudIds);
            request.setSource("newnethpfront");
            // 站点
            request.setSite(301);
            // 语言类型（中文:zh 英文:en 泰文:th)
            request.setLanguage("zh");
            logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfo request={}", JsonUtil.toJSONString(request));
            PriceInfoResponse realPriceInfo = priceInfoService.getRealPriceInfo(request);
            logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfo realPriceInfo={}", JsonUtil.toJSONString(realPriceInfo));

            if (realPriceInfo != null && realPriceInfo.isSuccess()) {
                Map<String, PriceResult> priceMap = realPriceInfo.getPriceMap();

                Set<String> skuIds = request.getSkuIds();
                for(String skuId:skuIds){
                    PriceResult priceResult=(PriceResult)priceMap.get(skuId);
                    String jdPrice = priceResult.getJdPrice();
                    priceMapResult.put(skuId,jdPrice);
                }
            }
        } catch (Exception e) {
            logger.error("PriceInfoServiceRpcImpl-->getRealPriceInfo exception", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfo priceMapResult={}", JsonUtil.toJSONString(priceMapResult));
        return priceMapResult;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-patient-PriceInfoExportService.getRealPriceInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    @AngelEyeInvoker(description = "获取sku价格", paraDesc = "SKUIDS")
    public Map<String, BigDecimal> getRealPriceInfoList(List<String> skuIds) {

        if (CollectionUtils.isEmpty(skuIds)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_SKU_PRICE_ERROR);
        }
        PriceInfoRequest priceInfoRequest = new PriceInfoRequest();
        Map<String, BigDecimal> map = new HashMap<>(skuIds.size());
        Set<Integer> prices = new HashSet<>();
        prices.add(1);
        priceInfoRequest.setPriceInfos(prices);
        priceInfoRequest.setSkuIds(new HashSet<>(skuIds));
        priceInfoRequest.setChannel(2);
        priceInfoRequest.setSource("jdos_newnethppatientcenter");
        priceInfoRequest.setSite(301);

        logger.info("PriceInfoServicePapRpcImpl-->getRealPriceInfoList rpc param={}", JsonUtil.toJSONStringWithDateFormat(priceInfoRequest));
        PriceInfoResponse priceInfo = priceInfoService.getRealPriceInfo(priceInfoRequest);
        logger.info("PriceInfoServicePapRpcImpl-->getRealPriceInfoList rpc result={}", JsonUtil.toJSONStringWithDateFormat(priceInfo));
        Map<String, PriceResult> priceMap = priceInfo.getPriceMap();
        if (priceMap != null) {
            for (String sku : skuIds) {
                PriceResult priceResult = priceMap.get(sku);
                if (priceResult != null) {
                    String jdPrice = priceResult.getJdPrice();
                    BigDecimal bigDecimal = new BigDecimal(jdPrice);
                    if (bigDecimal.compareTo(BigDecimal.ZERO) >= 0) {
                        map.put(sku, bigDecimal);
                    }
                }
            }
            return map;

        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.GET_SKU_PRICE_ERROR);
    }

    @Override
    public Map<Long, BigDecimal> getFinalPriceInfoList(SimpleGuideRequest request) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethp-diag-patient-PriceInfoExportService.getFinalPriceInfoList");
        logger.info("PriceInfoServiceRpcImpl-->getFinalPriceInfoList request={}",JsonUtil.toJSONString(request));
        if (!checkSimpleGuideRequest(request)){
            return null;
        }
        Map<Long, BigDecimal> result = new HashMap<>();;
        request.setClientInfo(ClientUtil.buildGuideClientInfo());
        Map<String, String> extMap = new HashMap<>();
        Set<Long> conditionList = Sets.newHashSet(305L,325L,508L, 515L,521L,522L,523L);
        extMap.put("conditionList", JSON.toJSONString(conditionList));
        request.setExtendMap(extMap);
        try {
            //接口会在大促开门红、大促前一天、大促当天 20点，0点峰值前后15分钟降级，降级期间不返回到手价，并返回系统降级信息
            logger.info("PriceInfoServiceRpcImpl-->getFinalPriceInfoList before, request={}",JsonUtil.toJSONString(request));
            BatchResult batchResult = guideService.calcSkuFinalPrice(request);
            logger.info("PriceInfoServiceRpcImpl-->getFinalPriceInfoList end,batchResult={}",JsonUtil.toJSONString(batchResult));
            if (batchResult.getCode()==0 && MapUtils.isNotEmpty(batchResult.getGuideMultiResultMap())){
                Map<Long, GuideMultiResultModule> guideMultiResultMap = batchResult.getGuideMultiResultMap();
                for (Long skuId : request.getSkuIdSet()) {
                    GuideMultiResultModule guideMultiResultModule = guideMultiResultMap.get(skuId);
                    if (guideMultiResultModule != null){
                        GuideMultiResultModule guideResult = GuideModuleUtils.getGuideResult(guideMultiResultModule, PurchasePriceEnum.ONE_PRICE, FrontConstant.JDOS_APP_NAME_UMP);
                        if (guideResult != null && guideResult.getPurchasePrice() != null){
                            result.put(skuId,guideResult.getPurchasePrice());
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("PriceInfoServiceRpcImpl.getFinalPriceInfoList is error",e);
            //异常，不进行重试，返回托底
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }

    @Override
    public Map<String, String> getRealPriceInfoByPin(Set<String> requestSkudIds, String pin, String area) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("rpc.jd.pap.priceInfoService.getRealPriceInfoByPin");
        Map<String, String> priceMapResult =new HashMap<>();
        try {
            if(CollectionUtil.isEmpty(requestSkudIds) || StringUtil.isEmpty(pin)){
                logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfoByPin requestSkudIds is null");
                return priceMapResult;
            }
            PriceInfoRequest request = new PriceInfoRequest();
            // 请求数据的类型（1:价格 2:信息 3:标签）
            request.setPriceInfos(new HashSet<Integer>(Arrays.asList(1,2)));
            // 流量渠道（1:主站 2:移动端 4:QQ 5:微信 8:一号店）
            request.setChannel(2);
            request.setSkuIds(requestSkudIds);
            request.setSource("newnethpfront");
            // 站点
            request.setSite(301);
            // 语言类型（中文:zh 英文:en 泰文:th)
            request.setLanguage("zh");
            request.setPin(pin);
            request.setArea(area);
            request.setPriceFields(Sets.newHashSet(1,100,101,102));
            Map<String, String> extMap = new HashMap<>();
            Set<Long> conditionList = Sets.newHashSet(311L,305L,307L,351L,521L,522L,523L,529L,503L,509L,508L,515L,518L,524L);
            extMap.put("conditionList", JSON.toJSONString(conditionList));
            request.setExtMap(extMap);
            logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfoByPin request={}", JsonUtil.toJSONString(request));
            PriceInfoResponse realPriceInfo = priceInfoService.getRealPriceInfo(request);
            logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfoByPin realPriceInfo={}", JsonUtil.toJSONString(realPriceInfo));

            if (realPriceInfo != null && realPriceInfo.isSuccess()) {
                Map<String, PriceResult> priceMap = realPriceInfo.getPriceMap();

                Set<String> skuIds = request.getSkuIds();
                for(String skuId:skuIds){
                    PriceResult priceResult=(PriceResult)priceMap.get(skuId);
                    String jdPrice = priceResult.getJdPrice();
                    priceMapResult.put(skuId,jdPrice);
                }
            }
        } catch (Exception e) {
            logger.error("PriceInfoServiceRpcImpl-->getRealPriceInfoByPin exception", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("PriceInfoServiceRpcImpl-->getRealPriceInfoByPin priceMapResult={}", JsonUtil.toJSONString(priceMapResult));
        return priceMapResult;
    }

    private boolean checkSimpleGuideRequest(SimpleGuideRequest request) {
        if (request == null || StringUtil.isBlank(request.getPin())
                || request.getProvinceId() == null
                || request.getCityId() == null
                || request.getCountryId() == null
                || request.getType() == null
                || CollectionUtil.isEmpty(request.getSkuIdSet())){
            return false;
        }
        return true;
    }
}
