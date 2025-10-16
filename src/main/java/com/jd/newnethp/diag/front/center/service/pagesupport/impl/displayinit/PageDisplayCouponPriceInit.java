package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.CouponPrice;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 计算券后价
 */
@Component("pageDisplayCouponPriceInit")
public class PageDisplayCouponPriceInit implements PageDisplayInitData {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if(!AdviceConfigUtil.checkConfig(pageDisplayContext)){
            return;
        }
        Integer channel = pageDisplayContext.find("channel", Integer.class);
        JSONObject supplementConfig = pageDisplayHandle.getSupplementJsonConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_NO_DOCTOR);
        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        List<Long> skuIds = supplementConfig.getObject("skuIds",new TypeReference<List<Long>>(){});
        List<CouponPrice> list = Lists.newArrayList();
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for(Long sku : skuIds){
            CouponPrice couponPrice = new CouponPrice();
            couponPrice.setSkuId(sku);
            list.add(couponPrice);
            //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
            Future<Boolean> amountFuture = couponAmountAsyncService.asyncCommonRecommendUsableCoupons(couponPrice,pageDisplayContext.getUserPin(),channel, MDC.get(SystemConstant.RX_LOGID));
            futuresAmount.add(amountFuture);
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                Profiler.businessAlarm(UmpKeyConstant.NO_DOCTOR_CONFIG_LOCATION_COUPON_ALARM,
                        String.format("非医咨询配置位查询优惠券信息超时，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                logger.error("pageDisplayCouponPriceInit -> asyncCommonRecommendUsableCoupons --> future.get", e);
            }
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_COUPON_PRICE_LIST,list);
    }
}
