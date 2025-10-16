package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Maps;
import com.jd.jr.vip.coupon.domain.FinancingCouponResult;
import com.jd.jr.vip.coupon.domain.base.Pagination;
import com.jd.jr.vip.coupon.domain.request.FinancingCouponRequest;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.financial.BabelQueryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.financial.TakePrizeApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.financial.UserFinancingCouponRpcRpc;
import com.jdpay.market.activity.dto.QueryActivityWithRuleDto;
import com.jdpay.market.activity.dto.QueryWithRuleAwardsInfoDto;
import com.jdpay.market.activity.dto.QueryWithRulePrizeInfoDto;
import com.jdpay.market.activity.enums.ActivityGetStatusEnum;
import com.jdpay.market.activity.enums.ActivityTakeStatusEnum;
import com.jdpay.market.activity.request.QueryWithRuleRequest;
import com.jdpay.market.activity.request.TakePrizeRequest;
import com.jdpay.market.activity.response.QueryWithRuleResponse;
import com.jdpay.market.activity.response.TakePrizeResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 预问诊页新人吸顶 计算最大面值奖励
 * @Author:liuliangliang1
 */
@Component("pageSupportFinancialPriceInit")
public class PageSupportFinancialPriceInitServiceImpl implements PageSupportInitData {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    BabelQueryApiRpc babelQueryApiRpc;

    @Autowired
    TakePrizeApiRpc takePrizeApiRpc;

    @Autowired
    DuccUtil duccUtil;

    @Autowired
    UserFinancingCouponRpcRpc userFinancingCouponRpcRpc;

    public static final String SYSTEM_ID = "JD";

    private static final String SUCCESS_CODE = "00000";

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String activityIdList = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FINANCIAL_ACTIVITY_IDS);
        logger.info("pageDisplayFinancialPriceInit -> initData activityIdList:{}",activityIdList);
        List<String> activityIds = JSONArray.parseArray(activityIdList, String.class);
        logger.info("pageDisplayFinancialPriceInit -> initData activityIds:{}",JsonUtil.toJSONString(activityIds));
        //调用验资接口 根据配置的活动idList查询出活动相关奖项奖品，todo 可用活动查询
        QueryWithRuleResponse queryWithRuleResponse = babelQueryApiRpc.queryWithRule(buildQueryWithRuleRequest(pageSupportContext, activityIds));
        logger.info("pageDisplayFinancialPriceInit -> initData queryWithRuleResponse:{}",JsonUtil.toJSONString(queryWithRuleResponse));
        //活动id集合信息
        List<QueryActivityWithRuleDto> list = queryWithRuleResponse.getList();
        if(CollectionUtils.isEmpty(list)){
            //获取到集合不存在，直接返回即可
            return;
        }
        List<QueryActivityWithRuleDto> canTakeNoGet = new ArrayList<>();
        List<QueryActivityWithRuleDto> cantTakeAlreadyGot = new ArrayList<>();
        //将数据进行分堆
        for(QueryActivityWithRuleDto queryActivityWithRuleDto : list){
            if (ActivityTakeStatusEnum.CAN_TAKE.equals(queryActivityWithRuleDto.getActivityTakeStatusEnum()) && ActivityGetStatusEnum.NOT_GET.equals(queryActivityWithRuleDto.getActivityGetStatusEnum())) {
                canTakeNoGet.add(queryActivityWithRuleDto);
            }else if(ActivityTakeStatusEnum.CAN_NOT_TAKE.equals(queryActivityWithRuleDto.getActivityTakeStatusEnum()) && ActivityGetStatusEnum.ALREADY_GOT.equals(queryActivityWithRuleDto.getActivityGetStatusEnum())){
                cantTakeAlreadyGot.add(queryActivityWithRuleDto);
            }
        }

        //筛选出领取状态是（可领，未领）的奖品list 并计算最大优惠卷金额
        BigDecimal canDrawAndNoDrawMaxPrizeAmount = getCanDrawAndNoDrawMaxPrizeAmount(canTakeNoGet, pageSupportContext.getUserPin());
        logger.info("pageDisplayFinancialPriceInit -> initData canDrawAndNoDrawMaxPrizeAmount:{}",canDrawAndNoDrawMaxPrizeAmount);
        //筛选出领取状态是（不可领，已领）的奖品list  并批量查询未使用优惠券接口，获取到最大面值奖励。
        BigDecimal canNotDrawAndIsDrawMaxPrizeAmount = getCanNotDrawAndIsDrawMaxPrizeAmount(list, pageSupportContext);
        logger.info("pageDisplayFinancialPriceInit -> initData canNotDrawAndIsDrawMaxPrizeAmount:{}",canNotDrawAndIsDrawMaxPrizeAmount);
        if (canDrawAndNoDrawMaxPrizeAmount != null && canNotDrawAndIsDrawMaxPrizeAmount != null){
            pageSupportContext.put("MAX_PRIZE_AMOUNT",canDrawAndNoDrawMaxPrizeAmount.compareTo(canNotDrawAndIsDrawMaxPrizeAmount) >= 0 ? canDrawAndNoDrawMaxPrizeAmount : canNotDrawAndIsDrawMaxPrizeAmount);
        }
        if (canDrawAndNoDrawMaxPrizeAmount != null && canNotDrawAndIsDrawMaxPrizeAmount == null){
            pageSupportContext.put("MAX_PRIZE_AMOUNT",canDrawAndNoDrawMaxPrizeAmount);
        }
        if (canDrawAndNoDrawMaxPrizeAmount == null && canNotDrawAndIsDrawMaxPrizeAmount != null){
            pageSupportContext.put("MAX_PRIZE_AMOUNT",canNotDrawAndIsDrawMaxPrizeAmount);
        }
    }

    //验资接口入参
    private QueryWithRuleRequest buildQueryWithRuleRequest(PageSupportContext pageSupportContext, List<String> ids) {
        QueryWithRuleRequest request = new QueryWithRuleRequest();
        request.setAccessSystemNo(SYSTEM_ID);
        request.setJdpin(pageSupportContext.getUserPin());
        request.setActivityIds(ids);
        request.setToken("eUTjMupNlx");
        request.setSource("newnethpfront");
        logger.info("pageDisplayFinancialPriceInit -> buildQueryWithRuleRequest request:{}",JsonUtil.toJSONString(request));
        return request;
    }

    //领奖接口入参
    private TakePrizeRequest buildTakePrizeRequest(String maxAmountActivityId, String userPin) {
        TakePrizeRequest takePrizeRequest = new TakePrizeRequest();
        takePrizeRequest.setToken("WuFgjCRlwk");
        takePrizeRequest.setSource("newnethpfront");
        takePrizeRequest.setAccessSystemNo(SYSTEM_ID);
        takePrizeRequest.setJdpin(userPin);
        takePrizeRequest.setActivityId(maxAmountActivityId);
        logger.info("pageDisplayFinancialPriceInit -> buildTakePrizeRequest takePrizeRequest:{}",JsonUtil.toJSONString(takePrizeRequest));
        return takePrizeRequest;
    }

    //查询优惠卷使用情况接口入参
    private FinancingCouponRequest buildFinancingCouponRequest(PageSupportContext pageSupportContext, List<String> activityIds) {
        FinancingCouponRequest request = new FinancingCouponRequest();
        request.setPin(pageSupportContext.getUserPin());
        request.setActivityIdList(activityIds);
        request.setStatus("NOTUSED");//未使用
        request.setOrderCode(2);
        request.setSource("JDPAY_JK_APP");
        return request;
    }

    //筛选出领取状态是（可领，未领）的奖品list
    private BigDecimal getCanDrawAndNoDrawMaxPrizeAmount(List<QueryActivityWithRuleDto> list, String userPin) {
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        //key优惠卷价格 value活动id
        BigDecimal maxPrice = new BigDecimal(-1);
        String maxPriceActivityId = null;
        //可领未领集合
        for (QueryActivityWithRuleDto queryActivityWithRuleDto : list) {
            List<QueryWithRuleAwardsInfoDto> queryWithRuleAwardsInfoDtos = queryActivityWithRuleDto.getAwardsInfoDtos();
            if(CollectionUtils.isEmpty(queryWithRuleAwardsInfoDtos)){
                logger.warn("getCanDrawAndNoDrawMaxPrizeAmount查询活动下奖项为空");
                continue;
            }
            //活动特殊性 奖项只有一个，取第一个
            QueryWithRuleAwardsInfoDto queryWithRuleAwardsInfoDto = queryWithRuleAwardsInfoDtos.get(0);
            List<QueryWithRulePrizeInfoDto> prizeInfoDtos = queryWithRuleAwardsInfoDto.getPrizeInfoDtos();
            if(CollectionUtils.isEmpty(prizeInfoDtos)){
                logger.warn("getCanDrawAndNoDrawMaxPrizeAmount查询活动奖项下奖品为空");
                continue;
            }
            //活动特殊性 奖品也只有一个（优惠卷），取第一个
            BigDecimal prize = new BigDecimal(prizeInfoDtos.get(0).getPrizeAmount());
            if(prize.compareTo(maxPrice) >= 0){
                maxPrice = prize;
                maxPriceActivityId = queryActivityWithRuleDto.getActivityId();
            }
        }
        //最高价格优惠卷的活动id
        logger.info("pageDisplayFinancialPriceInit -> getCanDrawAndNoDrawMaxPrizeAmount maxAmountActivityId:{}",maxPriceActivityId);
        //当最大金额小于等于0，说明不存在合法的券
        if(maxPrice.compareTo(BigDecimal.ZERO) <= 0 ){
            return null;
        }
        //调领奖接口 系统帮用户领奖
        TakePrizeResponse takePrizeResponse = takePrizeApiRpc.takePrize(buildTakePrizeRequest(maxPriceActivityId, userPin));
        logger.info("pageDisplayFinancialPriceInit -> getCanDrawAndNoDrawMaxPrizeAmount takePrizeResponse:{}",JsonUtil.toJSONString(takePrizeResponse));
        if (takePrizeResponse != null && SUCCESS_CODE.equals(takePrizeResponse.getRespCode())) {
            return maxPrice;
        }
        return null;
    }


    //筛选出领取状态是（不可领，已领）的奖品list
    private BigDecimal getCanNotDrawAndIsDrawMaxPrizeAmount(List<QueryActivityWithRuleDto> list, PageSupportContext pageSupportContext) {
        if(CollectionUtils.isEmpty(list)){
            return null;
        }
        //存在优惠卷已领的活动id
        List<String> activityIds = new ArrayList<>();
        for (QueryActivityWithRuleDto queryActivityWithRuleDto : list) {
            activityIds.add(queryActivityWithRuleDto.getActivityId());
        }
        //已领未使用的活动id集合
        Map<String,FinancingCouponResult> notUsedActivityIdsMap = Maps.newHashMap();
        //调用优惠卷接口,筛选出未使用的优惠卷，找出最大金额
        Pagination<FinancingCouponResult> personCoupons = userFinancingCouponRpcRpc.getPersonCoupons(buildFinancingCouponRequest(pageSupportContext, activityIds));
        if(CollectionUtils.isEmpty(personCoupons.getData())){
            //返回的数据为null
            return null;
        }

        List<FinancingCouponResult> financingCouponResult = personCoupons.getData();
        for (FinancingCouponResult couponResult : financingCouponResult) {
            notUsedActivityIdsMap.put(couponResult.getActivityId(),couponResult);
        }

        BigDecimal amountBig = null;
        for (QueryActivityWithRuleDto queryActivityWithRuleDto : list) {
            if(notUsedActivityIdsMap.containsKey(queryActivityWithRuleDto.getActivityId())){
                List<QueryWithRuleAwardsInfoDto> queryWithRuleAwardsInfoDtos = queryActivityWithRuleDto.getAwardsInfoDtos();
                if(CollectionUtils.isEmpty(queryWithRuleAwardsInfoDtos)){
                    continue;
                }
                //活动特殊性 奖项只有一个，取第一个
                QueryWithRuleAwardsInfoDto queryWithRuleAwardsInfoDto = queryWithRuleAwardsInfoDtos.get(0);
                List<QueryWithRulePrizeInfoDto> prizeInfoDtos = queryWithRuleAwardsInfoDto.getPrizeInfoDtos();
                if(CollectionUtils.isEmpty(prizeInfoDtos)){
                    continue;
                }
                //活动特殊性 奖品也只有一个（优惠卷），取第一个
                String prizeAmountString = prizeInfoDtos.get(0).getPrizeAmount();
                if(StringUtils.isBlank(prizeAmountString)){
                    continue;
                }
                BigDecimal prizeAmount = new BigDecimal(prizeAmountString);
                if(Objects.nonNull(amountBig)){
                    if(prizeAmount.compareTo(amountBig) > 0){
                        amountBig = prizeAmount;
                    }
                }else{
                    amountBig = prizeAmount;
                }
            }
        }
        return amountBig;
    }
}
