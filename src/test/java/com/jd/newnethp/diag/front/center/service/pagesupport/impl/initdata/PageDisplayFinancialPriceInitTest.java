package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.jr.vip.coupon.domain.FinancingCouponResult;
import com.jd.jr.vip.coupon.domain.base.Pagination;
import com.jd.jr.vip.coupon.domain.base.Result;
import com.jd.jr.vip.coupon.domain.request.FinancingCouponRequest;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.financial.BabelQueryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.financial.TakePrizeApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.financial.UserFinancingCouponRpcRpc;
import com.jdpay.market.activity.dto.QueryActivityWithRuleDto;
import com.jdpay.market.activity.request.QueryWithRuleRequest;
import com.jdpay.market.activity.request.TakePrizeRequest;
import com.jdpay.market.activity.response.QueryWithRuleResponse;
import com.jdpay.market.activity.response.TakePrizeResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class PageDisplayFinancialPriceInitTest {

    private PageSupportFinancialPriceInitServiceImpl pageDisplayFinancialPriceInitUnderTest;

    @Before
    public void setUp() {
        pageDisplayFinancialPriceInitUnderTest = new PageSupportFinancialPriceInitServiceImpl();
        pageDisplayFinancialPriceInitUnderTest.babelQueryApiRpc = mock(BabelQueryApiRpc.class);
        pageDisplayFinancialPriceInitUnderTest.takePrizeApiRpc = mock(TakePrizeApiRpc.class);
        pageDisplayFinancialPriceInitUnderTest.duccUtil = mock(DuccUtil.class);
        pageDisplayFinancialPriceInitUnderTest.userFinancingCouponRpcRpc = mock(UserFinancingCouponRpcRpc.class);
    }

    @Test
    public void testInitData() {
        // Setup
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setRequest(new HashMap<>());
        pageSupportContext.setAgent("agent");
        pageSupportContext.setNhpTraceLogId("nhpTraceLogId");
        pageSupportContext.setLogId("logId");
        pageSupportContext.setUserPin("userPin");
        pageSupportContext.setParamMap(new HashMap<>());
        pageSupportContext.setContextParam(new HashMap<>());
        pageSupportContext.setBusinessConfig(null);
        pageSupportContext.setPageId("pageId");
        pageSupportContext.setPageSupportCoreConfig(new JSONObject(0, false));
        pageSupportContext.setPageSupportComponentConfig(new JSONObject(0, false));
        pageSupportContext.setGrayscaleSwitch(false);

        String s = "[9221028150524408942,123,5123,123]";

        when(pageDisplayFinancialPriceInitUnderTest.duccUtil.getStringConfig(Mockito.any(),
                Mockito.any(), Mockito.any())).thenReturn(s);
        QueryWithRuleResponse queryWithRuleResponse = new QueryWithRuleResponse("srn");
        String queryActivityWithRuleDtoString = "{\n" +
                "      \"activityUserAlreadyGotMonth\": 1,\n" +
                "      \"activityUserCanGetWeek\": null,\n" +
                "      \"prizeGetTimes\": [\n" +
                "        {\n" +
                "          \"beginTime\": \"00:00:00\",\n" +
                "          \"endTime\": null,\n" +
                "          \"class\": \"com.jdpay.market.activity.dto.PrizeGetTimeDTO\"\n" +
                "        }\n" +
                "      ],\n" +
                "      \"perDayTime\": [],\n" +
                "      \"activitySendLimitMonth\": null,\n" +
                "      \"activityUserCanGetTotal\": null,\n" +
                "      \"activityUserAlreadyGotWeek\": 1,\n" +
                "      \"activityId\": \"9221028150524408942\",\n" +
                "      \"appLink\": null,\n" +
                "      \"activityTakeStatusEnum\": \"CAN_TAKE\",\n" +
                "      \"activityStatus\": \"PRE_ONLINE\",\n" +
                "      \"activitySendLimitTotal\": null,\n" +
                "      \"activityAleradySendDay\": 0,\n" +
                "      \"activityAleradySendMonth\": 0,\n" +
                "      \"startTime\": \"2022-10-28 15:05:09\",\n" +
                "      \"guideRuleData\": null,\n" +
                "      \"guideRuleCode\": null,\n" +
                "      \"class\": \"com.jdpay.market.activity.dto.QueryActivityWithRuleDto\",\n" +
                "      \"perWeekTime\": [],\n" +
                "      \"activityUserAlreadyGotTotal\": 1,\n" +
                "      \"activityCategory\": \"INTERFACE_RETURN_PRIZE\",\n" +
                "      \"activityUserCanGetMonth\": null,\n" +
                "      \"activityName\": \"在线问诊测试有券\",\n" +
                "      \"activityGetStatusEnum\": \"NOT_GET\",\n" +
                "      \"awardsInfoDtos\": [\n" +
                "        {\n" +
                "          \"awardId\": \"8221028150555247811\",\n" +
                "          \"awardUserCanGetDay\": 100,\n" +
                "          \"awardSendLimitDay\": 1000,\n" +
                "          \"awardUserCanGetMonth\": null,\n" +
                "          \"awardSendLimitWeek\": null,\n" +
                "          \"awardUserAlreadyGotTotal\": 1,\n" +
                "          \"awardName\": \"京东支付券\",\n" +
                "          \"awardUserCanGetTotal\": 100,\n" +
                "          \"awardsType\": \"SINGLE_PRIZE\",\n" +
                "          \"awardUserAlreadyGotDay\": 1,\n" +
                "          \"awardUserAlreadyGotMonth\": 1,\n" +
                "          \"awardSendLimitTotal\": 1000,\n" +
                "          \"awardUserAlreadyGotWeek\": 1,\n" +
                "          \"awardSendLimitMonth\": null,\n" +
                "          \"awardAleradySendDay\": 1,\n" +
                "          \"awardAleradySendTotal\": 1,\n" +
                "          \"awardUserCanGetWeek\": null,\n" +
                "          \"ruleNotPassInfoDto\": null,\n" +
                "          \"awardAleradySendWeek\": 0,\n" +
                "          \"class\": \"com.jdpay.market.activity.dto.QueryWithRuleAwardsInfoDto\",\n" +
                "          \"prizeInfoDtos\": [\n" +
                "            {\n" +
                "              \"prizeDesc\": \"满0.02减0.01\",\n" +
                "              \"validityFromTime\": null,\n" +
                "              \"bagAmount\": null,\n" +
                "              \"discount\": 0,\n" +
                "              \"bagName\": null,\n" +
                "              \"extendValue\": {\n" +
                "                \"procMod\": \"NEW\",\n" +
                "                \"0149\": \"Y\",\n" +
                "                \"stackable\": \"false\",\n" +
                "                \"isFreeOfAdvanceRepay\": \"true\",\n" +
                "                \"0307\": \"1048810\",\n" +
                "                \"0308\": \"1665973816000\",\n" +
                "                \"settMod\": \"BS\"\n" +
                "              },\n" +
                "              \"amountCeiling\": 0,\n" +
                "              \"prizeId\": \"1050070\",\n" +
                "              \"bagId\": null,\n" +
                "              \"prizeAmount\": \"0.01\",\n" +
                "              \"couponType\": \"SATISFY\",\n" +
                "              \"validityDelayDays\": 0,\n" +
                "              \"class\": \"com.jdpay.market.activity.dto.QueryWithRulePrizeInfoDto\",\n" +
                "              \"assignedAmount\": \"0.02\",\n" +
                "              \"validityDays\": 1,\n" +
                "              \"subPrizeType\": \"15\",\n" +
                "              \"assignedAmountBD\": 0.02,\n" +
                "              \"pcUrl\": null,\n" +
                "              \"prizeType\": \"JC\",\n" +
                "              \"usingDesc\": \"使用京东支付可享优惠\",\n" +
                "              \"appUrl\": null,\n" +
                "              \"validityToTime\": null,\n" +
                "              \"interCategoryStr\": null,\n" +
                "              \"validityTypeEnum\": \"DYNAMIC\",\n" +
                "              \"h5Url\": null,\n" +
                "              \"prizeAmountBD\": 0.01,\n" +
                "              \"prizeName\": \"京东支付券\",\n" +
                "              \"supportSearch\": \"Y\",\n" +
                "              \"domain\": null,\n" +
                "              \"interCategory\": null,\n" +
                "              \"bizTag\": null\n" +
                "            }\n" +
                "          ],\n" +
                "          \"awardAleradySendMonth\": 0\n" +
                "        }\n" +
                "      ],\n" +
                "      \"perMonthTime\": [],\n" +
                "      \"activitySendLimitWeek\": null,\n" +
                "      \"activityUserAlreadyGotDay\": 1,\n" +
                "      \"activityUserCanGetDay\": null,\n" +
                "      \"ruleNotPassInfoDto\": null,\n" +
                "      \"activityAleradySendTotal\": 0,\n" +
                "      \"pcLink\": null,\n" +
                "      \"endTime\": \"2022-11-30 23:59:59\",\n" +
                "      \"activityAleradySendWeek\": 0,\n" +
                "      \"activitySendLimitDay\": null\n" +
                "    }";
        QueryActivityWithRuleDto queryActivityWithRuleDto = JsonUtil.parseObject("",QueryActivityWithRuleDto.class);
        queryWithRuleResponse.setList(Arrays.asList(queryActivityWithRuleDto));
        when(pageDisplayFinancialPriceInitUnderTest.babelQueryApiRpc.queryWithRule(
                any(QueryWithRuleRequest.class))).thenReturn(queryWithRuleResponse);


        String takePrizeResponseString = "{\n" +
                "  \"respDesc\": \"活动ID不能为空\",\n" +
                "  \"accountName\": null,\n" +
                "  \"activityName\": null,\n" +
                "  \"ruleExceptions\": null,\n" +
                "  \"srn\": \"LiuPaIVBeb\",\n" +
                "  \"prizeInfos\": null,\n" +
                "  \"pin\": null,\n" +
                "  \"subRuleData\": null,\n" +
                "  \"activityEndDate\": null,\n" +
                "  \"responsedTime\": \"2022-10-28 16:30:32\",\n" +
                "  \"subRuleCode\": null,\n" +
                "  \"class\": \"com.jdpay.market.activity.response.TakePrizeResponse\",\n" +
                "  \"respCode\": \"00000\"\n" +
                "}";

        TakePrizeResponse takePrizeResponse = JsonUtil.parseObject(takePrizeResponseString, TakePrizeResponse.class);
        when(pageDisplayFinancialPriceInitUnderTest.takePrizeApiRpc.takePrize(any(TakePrizeRequest.class)))
                .thenReturn(takePrizeResponse);

        // Configure UserFinancingCouponRpcRpc.getPersonCoupons(...).
        Pagination<FinancingCouponResult> financingCouponResultPagination = new Pagination<>();
        financingCouponResultPagination.setPageCount(0L);
        financingCouponResultPagination.setDataCount(0L);
        financingCouponResultPagination.setPageSize(0);
        financingCouponResultPagination.setData(Arrays.asList());
        financingCouponResultPagination.setPageNum(0L);
        Result<Pagination<FinancingCouponResult>> paginationResult = Result.getSuccessResult(
                financingCouponResultPagination);
        when(pageDisplayFinancialPriceInitUnderTest.userFinancingCouponRpcRpc.getPersonCoupons(
                any(FinancingCouponRequest.class))).thenReturn(null);

        // Run the test
        pageDisplayFinancialPriceInitUnderTest.initData(pageSupportContext);

        // Verify the results
    }


}
