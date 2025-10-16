package com.jd.newnethp.diag.front.center.service;

import com.jd.newnethp.diag.common.exchange.dto.ExchangeableResourcesParam;
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.common.exchange.service.impl.check.impl.PlusExchangeDirectedInquiryCheckRuleImpl;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PlusExchangeDirectedInquiryCheckRuleImplTest {

    @Mock
    private ExecutorService mockCommonThreadPoolTaskExecutor;
    @Mock
    private ActivityInfoService mockActivityInfoService;
    @Mock
    private DoctorInfoSearchRpc mockDoctorInfoSearchRpc;
    @Mock
    private DuccUtil mockDuccUtil;

    @InjectMocks
    private PlusExchangeDirectedInquiryCheckRuleImpl plusExchangeDirectedInquiryCheckRuleImplUnderTest;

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

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "plus_exchange_rule_new_logic_switch",
                false)).thenReturn(false);
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockCommonThreadPoolTaskExecutor).execute(any(Runnable.class));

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

        when(mockActivityInfoService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());

        final Boolean result = plusExchangeDirectedInquiryCheckRuleImplUnderTest.exchangeRule(exchangeCheckRuleParam);

        assertTrue(result);
    }
}
