package com.jd.newnethp.diag.front.center.service;

import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.dto.SkuInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.common.exchange.service.impl.check.impl.PlusExchangeCheckRuleImpl;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PlusExchangeCheckRuleImplTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DeductionInfoExportServiceRpc mockDeductionInfoExportServiceRpc;
    @Mock
    private ActivityInfoService mockActivityInfoService;
    @Mock
    private ExecutorService mockCommonThreadPoolTaskExecutor;
    @Mock
    private BeneficialJdPlus mockBeneficialJdPlus;
    @Mock
    private DoctorInfoSearchRpc mockDoctorInfoSearchRpc;

    @InjectMocks
    private PlusExchangeCheckRuleImpl plusExchangeCheckRuleImplUnderTest;

    @Test
    public void testExchangeRule() {

        final ExchangeableResourcesParam exchangeCheckRuleParam = new ExchangeableResourcesParam();
        exchangeCheckRuleParam.setExchangeScene("exchangeScene");
        exchangeCheckRuleParam.setUserPin("userPin");
        exchangeCheckRuleParam.setSkuId(0L);
        exchangeCheckRuleParam.setTenantId("tenantId");
        exchangeCheckRuleParam.setLogId("logId");
        exchangeCheckRuleParam.setTraceId("traceId");
        exchangeCheckRuleParam.setDoctorId(0L);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockCommonThreadPoolTaskExecutor).execute(any(Runnable.class));
        when(mockBeneficialJdPlus.getJdPlusBeneficialSurplusCount("userPin")).thenReturn(10);
        when(mockActivityInfoService.queryActivityTypeBySku(0L, "tenantId")).thenReturn(83);

        ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(0L);
        activityInfoDTO.setActivityType(83);
        activityInfoDTO.setEffectiveTime(0L);
        activityInfoDTO.setDeadTime(1691286288000L);
        SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
        skuInfoDTO.setSkuId(0L);
        skuInfoDTO.setOriginalPrice(new BigDecimal("0.00"));
        skuInfoDTO.setActivityPrice(new BigDecimal("0.00"));
        skuInfoDTO.setRemainingNum(0);
        skuInfoDTO.setDoctorActivityScope("doctorActivityScope");
        activityInfoDTO.setSkuInfos(Arrays.asList(skuInfoDTO));
        activityInfoDTO.setImageUrl("imageUrl");
        activityInfoDTO.setLinkUrl("linkUrl");
        activityInfoDTO.setShowContent("showContent");
        CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setQuota(10.0);
        activityInfoDTO.setCouponTemplates(Arrays.asList(couponTemplateDTO));
        List<ActivityInfoDTO> activityInfoDTOList = Arrays.asList(activityInfoDTO);
        PowerMockito.when(mockDeductionInfoExportServiceRpc.getActivityByType(Mockito.any())).thenReturn(activityInfoDTOList);

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "plus_beneficial_card_timeout", 500)).thenReturn(500);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "plus_exchange_rule_new_logic_switch",false)).thenReturn(false);

        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("serviceTypeName");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("sceneCode");
        doctorServiceInfoClientDTO.setSceneCodeName("sceneCodeName");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("skuImg");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("12.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(8);
        doctorServiceInfoClientDTO.setServiceLength(0);
        PowerMockito.when(mockDoctorInfoSearchRpc.queryDoctorServiceBySkuId(Mockito.any())).thenReturn(doctorServiceInfoClientDTO);

        final Boolean result = plusExchangeCheckRuleImplUnderTest.exchangeRule(exchangeCheckRuleParam);

        assertTrue(result);
    }

    @Test
    public void testExchangeRule_DeductionInfoExportServiceRpcReturnsNoItems() {

        final ExchangeableResourcesParam exchangeCheckRuleParam = new ExchangeableResourcesParam();
        exchangeCheckRuleParam.setExchangeScene("exchangeScene");
        exchangeCheckRuleParam.setUserPin("userPin");
        exchangeCheckRuleParam.setSkuId(0L);
        exchangeCheckRuleParam.setTenantId("tenantId");
        exchangeCheckRuleParam.setLogId("logId");
        exchangeCheckRuleParam.setTraceId("traceId");
        exchangeCheckRuleParam.setDoctorId(0L);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockCommonThreadPoolTaskExecutor).execute(any(Runnable.class));
        when(mockBeneficialJdPlus.getJdPlusBeneficialSurplusCount("userPin")).thenReturn(0);
        when(mockActivityInfoService.queryActivityTypeBySku(0L, "tenantId")).thenReturn(0);
        when(mockDeductionInfoExportServiceRpc.getActivityByType(new ActivityQueryParam()))
                .thenReturn(Collections.emptyList());
        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "plus_beneficial_card_timeout", 0)).thenReturn(500);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "plus_exchange_rule_new_logic_switch",
                false)).thenReturn(false);

        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("serviceTypeName");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("sceneCode");
        doctorServiceInfoClientDTO.setSceneCodeName("sceneCodeName");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("skuImg");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceLength(0);
        when(mockDoctorInfoSearchRpc.queryDoctorServiceBySkuId(new DoctorServiceQueryClientParam()))
                .thenReturn(doctorServiceInfoClientDTO);

        final Boolean result = plusExchangeCheckRuleImplUnderTest.exchangeRule(exchangeCheckRuleParam);

        assertFalse(result);
    }
}
