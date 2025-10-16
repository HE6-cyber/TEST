package com.jd.newnethp.diag.front.center.service;

import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.StandardDeductionParam;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.dto.SkuInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.common.exchange.dto.CommonExchangeParam;
import com.jd.newnethp.diag.common.exchange.dto.plusexchange.PlusExchangeResult;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc;
import com.jd.newnethp.diag.common.exchange.rpc.RightItemRecordRpc;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.common.exchange.service.impl.exchange.impl.PlusExchangeServiceImpl;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PlusExchangeServiceImplTest {

    @Mock
    private UserAccountForAppRpc mockUserAccountForAppRpc;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private RightItemRecordRpc mockRightItemRecordRpc;
    @Mock
    private DeductionInfoExportServiceRpc mockDeductionInfoExportServiceRpc;
    @Mock
    private ActivityInfoService mockActivityInfoService;
    @Mock
    private BeneficialJdPlus mockBeneficialJdPlus;
    @Mock
    private DoctorInfoSearchRpc mockDoctorInfoSearchRpc;
    @Mock
    private ExecutorService mockCommonThreadPoolTaskExecutor;

    @InjectMocks
    private PlusExchangeServiceImpl plusExchangeServiceImplUnderTest;

    @Test
    public void testExchange() {
        final CommonExchangeParam commonExchangeParam = new CommonExchangeParam();
        commonExchangeParam.setExchangeScene("exchangeScene");
        commonExchangeParam.setUserPin("userPin");
        commonExchangeParam.setSkuId(0L);
        commonExchangeParam.setBeneficialId(0L);
        commonExchangeParam.setActivityType(0);
        commonExchangeParam.setActivityId(0L);
        commonExchangeParam.setPreCheckFlag(false);
        commonExchangeParam.setTenantId("tenantId");
        commonExchangeParam.setDoctorId(0L);

        final PlusExchangeResult expectedResult = new PlusExchangeResult();
        expectedResult.setCode("code");
        expectedResult.setMsg("description");
        expectedResult.setBatchId("batchId");
        expectedResult.setCouponId("couponId");
        expectedResult.setCouponStyle(0);
        expectedResult.setDiscount(new BigDecimal("0.00"));
        expectedResult.setDiscountFactor(new BigDecimal("0.00"));

        when(mockBeneficialJdPlus.getJdPlusBeneficialSurplusCount("userPin")).thenReturn(0);

        final UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = new UserServicePackageAllFieldDTO();
        userServicePackageAllFieldDTO.setRecordId(0L);
        userServicePackageAllFieldDTO.setServicePackageConfigId(0L);
        userServicePackageAllFieldDTO.setServicePackageName("servicePackageName");
        userServicePackageAllFieldDTO.setSlogan("slogan");
        userServicePackageAllFieldDTO.setUserPin("userPin");
        userServicePackageAllFieldDTO.setJkCardNum("jkCardNum");
        userServicePackageAllFieldDTO.setCoupon("coupon");
        userServicePackageAllFieldDTO.setChannel(0);
        userServicePackageAllFieldDTO.setChannelSet("channelSet");
        userServicePackageAllFieldDTO.setStatus(0);
        final UserRightItemAllFieldDTO userRightItemAllFieldDTO = new UserRightItemAllFieldDTO();
        userRightItemAllFieldDTO.setBusinessUserRightItemId(0L);
        userRightItemAllFieldDTO.setBusinessType(0);
        userRightItemAllFieldDTO.setCategory(0);
        userRightItemAllFieldDTO.setCategoryType(0);
        userServicePackageAllFieldDTO.setRightItems(Arrays.asList(userRightItemAllFieldDTO));
        final List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS = Arrays.asList(
                userServicePackageAllFieldDTO);
        when(mockUserAccountForAppRpc.queryBeneficialListWithPackage(new UserServicePackageCommonParam()))
                .thenReturn(userServicePackageAllFieldDTOS);

        when(mockActivityInfoService.queryActivityTypeBySku(0L, "")).thenReturn(0);

        final ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(0L);
        activityInfoDTO.setActivityType(0);
        activityInfoDTO.setEffectiveTime(0L);
        activityInfoDTO.setDeadTime(0L);
        final SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
        skuInfoDTO.setSkuId(0L);
        skuInfoDTO.setOriginalPrice(new BigDecimal("0.00"));
        skuInfoDTO.setActivityPrice(new BigDecimal("0.00"));
        activityInfoDTO.setSkuInfos(Arrays.asList(skuInfoDTO));
        final CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setPutKey("couponId");
        couponTemplateDTO.setBatchId(0L);
        couponTemplateDTO.setDiscount(0.0);
        couponTemplateDTO.setQuota(0.0);
        couponTemplateDTO.setCouponStyle(0);
        couponTemplateDTO.setDiscountFactor(0.0);
        activityInfoDTO.setCouponTemplates(Arrays.asList(couponTemplateDTO));
        final List<ActivityInfoDTO> activityInfoDTOList = Arrays.asList(activityInfoDTO);
        when(mockDeductionInfoExportServiceRpc.getActivityByType(new ActivityQueryParam()))
                .thenReturn(activityInfoDTOList);

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "plus_beneficial_card_timeout", 0)).thenReturn(0);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "plus_exchange_new_logic_switch",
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
        when(mockRightItemRecordRpc.standardDeduction(new StandardDeductionParam())).thenReturn(false);

        final ActivityResultDTO activityResultDTO = new ActivityResultDTO();
        activityResultDTO.setCode("code");
        activityResultDTO.setMsg("msg");
        activityResultDTO.setActivityId(0L);
        activityResultDTO.setActivityAttendId(0L);
        when(mockDeductionInfoExportServiceRpc.executeMarketingActivity(new ActivityExecuteParam()))
                .thenReturn(activityResultDTO);

        final PlusExchangeResult result = plusExchangeServiceImplUnderTest.exchange(commonExchangeParam);

        Assert.assertNotNull(result);
    }

    @Test
    public void testExchange_UserAccountForAppRpcReturnsNoItems() {
        final CommonExchangeParam commonExchangeParam = new CommonExchangeParam();
        commonExchangeParam.setExchangeScene("exchangeScene");
        commonExchangeParam.setUserPin("userPin");
        commonExchangeParam.setSkuId(0L);
        commonExchangeParam.setBeneficialId(0L);
        commonExchangeParam.setActivityType(0);
        commonExchangeParam.setActivityId(0L);
        commonExchangeParam.setPreCheckFlag(false);
        commonExchangeParam.setTenantId("tenantId");
        commonExchangeParam.setDoctorId(0L);

        final PlusExchangeResult expectedResult = new PlusExchangeResult();
        expectedResult.setCode("code");
        expectedResult.setMsg("description");
        expectedResult.setBatchId("batchId");
        expectedResult.setCouponId("couponId");
        expectedResult.setCouponStyle(0);
        expectedResult.setDiscount(new BigDecimal("0.00"));
        expectedResult.setDiscountFactor(new BigDecimal("0.00"));

        when(mockBeneficialJdPlus.getJdPlusBeneficialSurplusCount("userPin")).thenReturn(0);
        when(mockUserAccountForAppRpc.queryBeneficialListWithPackage(new UserServicePackageCommonParam()))
                .thenReturn(Collections.emptyList());
        when(mockActivityInfoService.queryActivityTypeBySku(0L, "")).thenReturn(0);

        final ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(0L);
        activityInfoDTO.setActivityType(0);
        activityInfoDTO.setEffectiveTime(0L);
        activityInfoDTO.setDeadTime(0L);
        final SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
        skuInfoDTO.setSkuId(0L);
        skuInfoDTO.setOriginalPrice(new BigDecimal("0.00"));
        skuInfoDTO.setActivityPrice(new BigDecimal("0.00"));
        activityInfoDTO.setSkuInfos(Arrays.asList(skuInfoDTO));
        final CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setPutKey("couponId");
        couponTemplateDTO.setBatchId(0L);
        couponTemplateDTO.setDiscount(0.0);
        couponTemplateDTO.setQuota(0.0);
        couponTemplateDTO.setCouponStyle(0);
        couponTemplateDTO.setDiscountFactor(0.0);
        activityInfoDTO.setCouponTemplates(Arrays.asList(couponTemplateDTO));
        final List<ActivityInfoDTO> activityInfoDTOList = Arrays.asList(activityInfoDTO);
        when(mockDeductionInfoExportServiceRpc.getActivityByType(new ActivityQueryParam()))
                .thenReturn(activityInfoDTOList);

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "plus_beneficial_card_timeout", 0)).thenReturn(0);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "plus_exchange_new_logic_switch",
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
        when(mockRightItemRecordRpc.standardDeduction(new StandardDeductionParam())).thenReturn(false);

        final ActivityResultDTO activityResultDTO = new ActivityResultDTO();
        activityResultDTO.setCode("code");
        activityResultDTO.setMsg("msg");
        activityResultDTO.setActivityId(0L);
        activityResultDTO.setActivityAttendId(0L);
        when(mockDeductionInfoExportServiceRpc.executeMarketingActivity(new ActivityExecuteParam()))
                .thenReturn(activityResultDTO);

        final PlusExchangeResult result = plusExchangeServiceImplUnderTest.exchange(commonExchangeParam);

        Assert.assertNotNull(result);
    }
}
