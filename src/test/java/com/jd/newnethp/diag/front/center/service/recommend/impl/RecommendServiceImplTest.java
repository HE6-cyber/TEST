package com.jd.newnethp.diag.front.center.service.recommend.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.recommend.dto.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorQuickRecommendExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommend;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommendDoctorInfo;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateDoctorInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 推荐相关测试用例
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class RecommendServiceImplTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DoctorBaseInfoService mockDoctorBaseInfoService;
    @Mock
    private PrivateDoctorInfoService mockPrivateDoctorInfoService;
    @Mock
    private AfterPreDiagorderService mockAfterPreDiagorderService;
    @Mock
    private FirstOrderRightsRpc mockFirstOrderRightsRpc;
    @Mock
    private DoctorSearchRpc mockDoctorSearchRpc;
    @Mock
    private CouponInfoService mockCouponInfoService;
    @Mock
    private SurveyPlanRpcService mockSurveyPlanRpcService;
    @Mock
    private CouponAmountAsyncService mockCouponAmountAsyncService;
    @Mock
    private VegaService mockVegaService;
    @Mock
    private DoctorQuickRecommendExportRpc doctorQuickRecommendExportRpc;
    @Mock
    private IntentIdentificationExportRpc mockIntentIdentificationExportRpc;
    @Mock
    private DoctorListService mockDoctorListService;
    @Mock
    private JimRedisService mockJimRedisService;

    @InjectMocks
    private RecommendServiceImpl recommendServiceImplUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(recommendServiceImplUnderTest, "checkRuleServiceMap", new HashMap<>());
    }

    @Test
    public void testImRecommendDoctorService() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(false);

        // Configure DoctorSearchRpc.queryDoctorServiceByDocId(...).
        final DoctorOpenServiceClientDTO doctorOpenServiceClientDTO = new DoctorOpenServiceClientDTO();
        doctorOpenServiceClientDTO.setDoctorId(0L);
        doctorOpenServiceClientDTO.setServiceGroupType(0);
        doctorOpenServiceClientDTO.setPrice(new BigDecimal("0.00"));
        doctorOpenServiceClientDTO.setOnSellStatus(0);
        doctorOpenServiceClientDTO.setDoctorType(0);
        final List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = Arrays.asList(doctorOpenServiceClientDTO);
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceByDocId(clientParam)).thenReturn(doctorOpenServiceClientDTOS);

        // Configure PrivateDoctorInfoService.getDoctorHospitalDoctorByVender(...).
        final DoctorDetailDTO doctorDetailDTO1 = new DoctorDetailDTO();
        doctorDetailDTO1.setProfessionType(0);
        final Services services1 = new Services();
        services1.setServiceTypeName("serviceTypeName");
        services1.setServiceTypeId(0);
        services1.setJdPrice("currentPrice");
        services1.setCurrentPrice("currentPrice");
        services1.setSkuId(0L);
        services1.setBusinessTypeId(0);
        services1.setSceneCode("sceneCode");
        services1.setActivityType(0);
        services1.setActivityRemainingNum(0);
        services1.setMainSceneCode("mainSceneCode");
        doctorDetailDTO1.setServiceList(Arrays.asList(services1));
        doctorDetailDTO1.setDoctorPin("doctorPin");
        when(mockPrivateDoctorInfoService.getDoctorHospitalDoctorByVender(0L, 0L)).thenReturn(doctorDetailDTO1);

        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L))
                .thenReturn(Arrays.asList(new HashMap<>()));

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(false);
        when(mockVegaService.getData("beanName", new HashMap<>())).thenReturn("result");

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam1 = new DoctorServiceQueryClientParam();
        clientParam1.setTenantId("tenantId");
        clientParam1.setDoctorPin("doctorPin");
        clientParam1.setSkuId(0L);
        clientParam1.setDocId(0L);
        clientParam1.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam1)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
        verify(mockVegaService).executeScript("scriptName", new HashMap<>());
    }

    @Test
    public void testImRecommendDoctorService_FirstOrderRightsRpcReturnsTrue() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(true);

        // Configure DoctorSearchRpc.queryDoctorServiceByDocId(...).
        final DoctorOpenServiceClientDTO doctorOpenServiceClientDTO = new DoctorOpenServiceClientDTO();
        doctorOpenServiceClientDTO.setDoctorId(0L);
        doctorOpenServiceClientDTO.setServiceGroupType(0);
        doctorOpenServiceClientDTO.setPrice(new BigDecimal("0.00"));
        doctorOpenServiceClientDTO.setOnSellStatus(0);
        doctorOpenServiceClientDTO.setDoctorType(0);
        final List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = Arrays.asList(doctorOpenServiceClientDTO);
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceByDocId(clientParam)).thenReturn(doctorOpenServiceClientDTOS);

        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L))
                .thenReturn(Arrays.asList(new HashMap<>()));

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(false);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam1 = new DoctorServiceQueryClientParam();
        clientParam1.setTenantId("tenantId");
        clientParam1.setDoctorPin("doctorPin");
        clientParam1.setSkuId(0L);
        clientParam1.setDocId(0L);
        clientParam1.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam1)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testImRecommendDoctorService_DoctorSearchRpcQueryDoctorServiceByDocIdReturnsNoItems() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(true);

        // Configure DoctorSearchRpc.queryDoctorServiceByDocId(...).
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceByDocId(clientParam)).thenReturn(Collections.emptyList());

        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L))
                .thenReturn(Arrays.asList(new HashMap<>()));

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(false);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam1 = new DoctorServiceQueryClientParam();
        clientParam1.setTenantId("tenantId");
        clientParam1.setDoctorPin("doctorPin");
        clientParam1.setSkuId(0L);
        clientParam1.setDocId(0L);
        clientParam1.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam1)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testImRecommendDoctorService_CouponAmountAsyncServiceReturnsFailure() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(false);

        // Configure CouponAmountAsyncService.queryCouponedAmount(...).
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.completeExceptionally(new Exception("message"));
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(future);

        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L))
                .thenReturn(Arrays.asList(new HashMap<>()));

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(false);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testImRecommendDoctorService_AfterPreDiagorderServiceReturnsNoItems() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(false);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L)).thenReturn(Collections.emptyList());

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(false);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testImRecommendDoctorService_DuccUtilGetBooleanConfigReturnsTrue() {
        // Setup
        final Map<String, Object> paramMap = new HashMap<>();
        final ImRecommendDoctorServiceDTO expectedResult = new ImRecommendDoctorServiceDTO();
        final ImRecommendServiceDTO imRecommendServiceDTO = new ImRecommendServiceDTO();
        imRecommendServiceDTO.setServiceTypeName("serviceTypeName");
        imRecommendServiceDTO.setSecondaryTitle("secondaryTitle");
        imRecommendServiceDTO.setSkuIcon("skuIcon");
        imRecommendServiceDTO.setSkuLinkUrl("skuLinkUrl");
        imRecommendServiceDTO.setLabelList(Arrays.asList(new HashMap<>()));
        imRecommendServiceDTO.setDiagTime("48小时");
        imRecommendServiceDTO.setSessionRound(0);
        imRecommendServiceDTO.setSurveyLength(0);
        imRecommendServiceDTO.setFrontServiceCode("frontServiceCode");
        imRecommendServiceDTO.setDelimiter("delimiter");
        expectedResult.setImRecommendServices(Arrays.asList(imRecommendServiceDTO));
        final NotOpenServiceRecommendServiceDTO notOpenServiceRecommendServiceDTO = new NotOpenServiceRecommendServiceDTO();
        expectedResult.setNotOpenServiceRecommendServices(Arrays.asList(notOpenServiceRecommendServiceDTO));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "RECOMMEND_im_recommend_doctor_service",
                "{}")).thenReturn("result");

        // Configure DoctorBaseInfoService.queryDoctorDetail(...).
        final DoctorDetailDTO doctorDetailDTO = new DoctorDetailDTO();
        doctorDetailDTO.setProfessionType(0);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorDetailDTO.setServiceList(Arrays.asList(services));
        doctorDetailDTO.setDoctorPin("doctorPin");
        when(mockDoctorBaseInfoService.queryDoctorDetail(any(DoctorDetailParam.class),
                eq(new JSONObject(0, false)))).thenReturn(doctorDetailDTO);

        when(mockFirstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(
                any(WhetherHaveOrderRightsDTO.class))).thenReturn(false);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("pin"), eq(0), eq("logId"),
                eq(false))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockAfterPreDiagorderService.queryDiagAfterOrder("patientPin", 0L))
                .thenReturn(Arrays.asList(new HashMap<>()));

        // Configure CouponInfoService.recommendUsableCoupons(...).
        final CouponResultVO couponResultVO = new CouponResultVO();
        final CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId("id");
        couponInfoDTO.setKey("key");
        couponResultVO.setAvailableCoupons(Arrays.asList(couponInfoDTO));
        couponResultVO.setOrderSum(new BigDecimal("0.00"));
        couponResultVO.setOrderDueSum(new BigDecimal("0.00"));
        when(mockCouponInfoService.recommendUsableCoupons(any(CouponRequestDTO.class))).thenReturn(couponResultVO);

        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded",
                false)).thenReturn(true);
        when(mockVegaService.getData("beanName", new HashMap<>())).thenReturn("result");

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("serviceTypeName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setTaskDays(0);
        final TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(0L);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam)).thenReturn(surveyTemplateDTO);

        // Configure DoctorSearchRpc.queryDoctorServiceBySkuId(...).
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        final DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("tenantId");
        clientParam.setDoctorPin("doctorPin");
        clientParam.setSkuId(0L);
        clientParam.setDocId(0L);
        clientParam.setServiceGroupList(Arrays.asList(0));
        when(mockDoctorSearchRpc.queryDoctorServiceBySkuId(clientParam)).thenReturn(doctorServiceInfoClientDTO);

        // Run the test
        final ImRecommendDoctorServiceDTO result = recommendServiceImplUnderTest.imRecommendDoctorService(paramMap);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    /**
     * 测试预问诊推荐医生
     */
    @Test
    public void testRapidDiagPreInquiryRecommendDoctor() {
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("preInquiryPage");
        param.setSceneCode("prepareInquiryRecommendDoctor");
        param.setPatientId("12799170365385");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("痤疮长痘");

        final DoctorQuickRecommendDTO doctorQuickRecommendDTO = new DoctorQuickRecommendDTO();
        doctorQuickRecommendDTO.setAbRule(0);
        doctorQuickRecommendDTO.setCode("code");
        doctorQuickRecommendDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setName("name");
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        doctorListItemDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setImRecommendDoctorListItemList(Arrays.asList(doctorListItemDTO));
        final List<DoctorQuickRecommendDTO> expectedResult = Arrays.asList(doctorQuickRecommendDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(false);
        PowerMockito.when(mockJimRedisService.get("key")).thenReturn("result");

        final DoctorQuickRecommend doctorQuickRecommend = new DoctorQuickRecommend();
        doctorQuickRecommend.setAbRule(0);
        doctorQuickRecommend.setCode("code");
        doctorQuickRecommend.setTraceId("traceId");
        doctorQuickRecommend.setName("name");
        final DoctorQuickRecommendDoctorInfo doctorQuickRecommendDoctorInfo = new DoctorQuickRecommendDoctorInfo();
        doctorQuickRecommendDoctorInfo.setDoctorId(0L);
        doctorQuickRecommendDoctorInfo.setTraceId("traceId");
        doctorQuickRecommend.setResult(Arrays.asList(doctorQuickRecommendDoctorInfo));
        final List<DoctorQuickRecommend> doctorQuickRecommends = Arrays.asList(doctorQuickRecommend);
        PowerMockito.when(doctorQuickRecommendExportRpc.doctorQuickRecommend(Mockito.any(), Mockito.any())).thenReturn(doctorQuickRecommends);

        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(param);
        System.out.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void testRapidDiagPreInquiryRecommendDoctor_DuccUtilGetBooleanConfigReturnsTrue() {
        // Setup
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("useScene");
        param.setSceneCode("sceneCode");
        param.setPatientId("patientId");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("diseaseDesc");

        final DoctorQuickRecommendDTO doctorQuickRecommendDTO = new DoctorQuickRecommendDTO();
        doctorQuickRecommendDTO.setAbRule(0);
        doctorQuickRecommendDTO.setCode("code");
        doctorQuickRecommendDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setName("name");
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        doctorListItemDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setImRecommendDoctorListItemList(Arrays.asList(doctorListItemDTO));
        final List<DoctorQuickRecommendDTO> expectedResult = Arrays.asList(doctorQuickRecommendDTO);
        when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG,
                "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(true);
        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_preInquiry_recommend_doctor_dept_config",
                Long.class)).thenReturn(Arrays.asList(0L));
        when(mockIntentIdentificationExportRpc.intentIdentification(new HashMap<>())).thenReturn(new HashMap<>());

        // Configure DoctorQuickRecommendExportRpc.doctorQuickRecommend(...).
        final DoctorQuickRecommend doctorQuickRecommend = new DoctorQuickRecommend();
        doctorQuickRecommend.setAbRule(0);
        doctorQuickRecommend.setCode("code");
        doctorQuickRecommend.setTraceId("traceId");
        doctorQuickRecommend.setName("name");
        final DoctorQuickRecommendDoctorInfo doctorQuickRecommendDoctorInfo = new DoctorQuickRecommendDoctorInfo();
        doctorQuickRecommendDoctorInfo.setDoctorId(0L);
        doctorQuickRecommendDoctorInfo.setTraceId("traceId");
        doctorQuickRecommend.setResult(Arrays.asList(doctorQuickRecommendDoctorInfo));
        final List<DoctorQuickRecommend> doctorQuickRecommends = Arrays.asList(doctorQuickRecommend);
        when(doctorQuickRecommendExportRpc.doctorQuickRecommend("sceneCode", new HashMap<>()))
                .thenReturn(doctorQuickRecommends);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_test_ids")).thenReturn("result");

        // Configure DoctorSearchRpc.queryDoctorInfoByIdList(...).
        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code")).thenReturn(doctorInfoClientDTOS);

        // Run the test
        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(
                param);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm DoctorListService.multithreadExecuteComponent(...).
        final DoctorInfoClientDTO doctorInfoClientDTO1 = new DoctorInfoClientDTO();
        doctorInfoClientDTO1.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO1 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO1.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO1.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO1.setServiceLength(0);
        doctorServiceInfoClientDTO1.setTelephoneServiceLength(0);
        doctorInfoClientDTO1.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO1));
        final List<DoctorInfoClientDTO> doctorInfoList = Arrays.asList(doctorInfoClientDTO1);
        final DoctorListItemDTO doctorListItemDTO1 = new DoctorListItemDTO();
        doctorListItemDTO1.setDoctorId(0L);
        final Services services1 = new Services();
        services1.setServiceTypeName("serviceTypeName");
        services1.setServiceTypeId(0);
        services1.setJdPrice("currentPrice");
        services1.setCurrentPrice("currentPrice");
        services1.setSkuId(0L);
        services1.setBusinessTypeId(0);
        services1.setSceneCode("sceneCode");
        services1.setActivityType(0);
        services1.setActivityRemainingNum(0);
        services1.setMainSceneCode("mainSceneCode");
        doctorListItemDTO1.setServiceList(Arrays.asList(services1));
        doctorListItemDTO1.setExtendInfo(new HashMap<>());
        doctorListItemDTO1.setTraceId("traceId");
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO1);
        verify(mockDoctorListService).multithreadExecuteComponent(eq(Arrays.asList("value")), eq(doctorInfoList),
                any(DoctorListSearchSupportDTO.class), eq(doctorItemList));
        verify(mockJimRedisService).setEx("key", "value", 5L, TimeUnit.MINUTES);
    }

    @Test
    public void testRapidDiagPreInquiryRecommendDoctor_DuccUtilGetListConfigReturnsNoItems() {
        // Setup
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("useScene");
        param.setSceneCode("sceneCode");
        param.setPatientId("patientId");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("diseaseDesc");

        final DoctorQuickRecommendDTO doctorQuickRecommendDTO = new DoctorQuickRecommendDTO();
        doctorQuickRecommendDTO.setAbRule(0);
        doctorQuickRecommendDTO.setCode("code");
        doctorQuickRecommendDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setName("name");
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("currentPrice");
        services.setCurrentPrice("currentPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        services.setMainSceneCode("mainSceneCode");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        doctorListItemDTO.setTraceId("traceId");
        doctorQuickRecommendDTO.setImRecommendDoctorListItemList(Arrays.asList(doctorListItemDTO));
        final List<DoctorQuickRecommendDTO> expectedResult = Arrays.asList(doctorQuickRecommendDTO);
        when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG,
                "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(true);
        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_preInquiry_recommend_doctor_dept_config",
                Long.class)).thenReturn(Collections.emptyList());

        // Configure DoctorQuickRecommendExportRpc.doctorQuickRecommend(...).
        final DoctorQuickRecommend doctorQuickRecommend = new DoctorQuickRecommend();
        doctorQuickRecommend.setAbRule(0);
        doctorQuickRecommend.setCode("code");
        doctorQuickRecommend.setTraceId("traceId");
        doctorQuickRecommend.setName("name");
        final DoctorQuickRecommendDoctorInfo doctorQuickRecommendDoctorInfo = new DoctorQuickRecommendDoctorInfo();
        doctorQuickRecommendDoctorInfo.setDoctorId(0L);
        doctorQuickRecommendDoctorInfo.setTraceId("traceId");
        doctorQuickRecommend.setResult(Arrays.asList(doctorQuickRecommendDoctorInfo));
        final List<DoctorQuickRecommend> doctorQuickRecommends = Arrays.asList(doctorQuickRecommend);
        when(doctorQuickRecommendExportRpc.doctorQuickRecommend("sceneCode", new HashMap<>()))
                .thenReturn(doctorQuickRecommends);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_test_ids")).thenReturn("result");

        // Configure DoctorSearchRpc.queryDoctorInfoByIdList(...).
        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setServiceLength(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code")).thenReturn(doctorInfoClientDTOS);

        // Run the test
        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(
                param);

        // Verify the results
        assertEquals(expectedResult, result);

        // Confirm DoctorListService.multithreadExecuteComponent(...).
        final DoctorInfoClientDTO doctorInfoClientDTO1 = new DoctorInfoClientDTO();
        doctorInfoClientDTO1.setDocId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO1 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO1.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO1.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO1.setServiceLength(0);
        doctorServiceInfoClientDTO1.setTelephoneServiceLength(0);
        doctorInfoClientDTO1.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO1));
        final List<DoctorInfoClientDTO> doctorInfoList = Arrays.asList(doctorInfoClientDTO1);
        final DoctorListItemDTO doctorListItemDTO1 = new DoctorListItemDTO();
        doctorListItemDTO1.setDoctorId(0L);
        final Services services1 = new Services();
        services1.setServiceTypeName("serviceTypeName");
        services1.setServiceTypeId(0);
        services1.setJdPrice("currentPrice");
        services1.setCurrentPrice("currentPrice");
        services1.setSkuId(0L);
        services1.setBusinessTypeId(0);
        services1.setSceneCode("sceneCode");
        services1.setActivityType(0);
        services1.setActivityRemainingNum(0);
        services1.setMainSceneCode("mainSceneCode");
        doctorListItemDTO1.setServiceList(Arrays.asList(services1));
        doctorListItemDTO1.setExtendInfo(new HashMap<>());
        doctorListItemDTO1.setTraceId("traceId");
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO1);
        verify(mockDoctorListService).multithreadExecuteComponent(eq(Arrays.asList("value")), eq(doctorInfoList),
                any(DoctorListSearchSupportDTO.class), eq(doctorItemList));
        verify(mockJimRedisService).setEx("key", "value", 5L, TimeUnit.MINUTES);
    }

    @Test
    public void testRapidDiagPreInquiryRecommendDoctor_DoctorQuickRecommendExportRpcReturnsNull() {
        // Setup
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("useScene");
        param.setSceneCode("sceneCode");
        param.setPatientId("patientId");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("diseaseDesc");

        when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG,
                "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(true);
        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_preInquiry_recommend_doctor_dept_config",
                Long.class)).thenReturn(Arrays.asList(0L));
        when(mockIntentIdentificationExportRpc.intentIdentification(new HashMap<>())).thenReturn(new HashMap<>());
        when(doctorQuickRecommendExportRpc.doctorQuickRecommend("sceneCode", new HashMap<>())).thenReturn(null);

        // Run the test
        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(
                param);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testRapidDiagPreInquiryRecommendDoctor_DoctorQuickRecommendExportRpcReturnsNoItems() {
        // Setup
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("useScene");
        param.setSceneCode("sceneCode");
        param.setPatientId("patientId");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("diseaseDesc");

        when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG,
                "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(true);
        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_preInquiry_recommend_doctor_dept_config",
                Long.class)).thenReturn(Arrays.asList(0L));
        when(mockIntentIdentificationExportRpc.intentIdentification(new HashMap<>())).thenReturn(new HashMap<>());
        when(doctorQuickRecommendExportRpc.doctorQuickRecommend("sceneCode", new HashMap<>()))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(
                param);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testRapidDiagPreInquiryRecommendDoctor_DoctorSearchRpcReturnsNoItems() {
        // Setup
        final PreInquiryRecommendDoctorParam param = new PreInquiryRecommendDoctorParam();
        param.setPin("pin");
        param.setUseScene("useScene");
        param.setSceneCode("sceneCode");
        param.setPatientId("patientId");
        param.setFirstDepartmentId(0);
        param.setSecondDepartmentId(0);
        param.setLat(new BigDecimal("0.00"));
        param.setLon(new BigDecimal("0.00"));
        param.setDiseaseDesc("diseaseDesc");

        when(mockDuccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG,
                "rapidDiagPreInquiryRecommendDoctor_cache_degraded", false)).thenReturn(true);
        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_preInquiry_recommend_doctor_dept_config",
                Long.class)).thenReturn(Arrays.asList(0L));
        when(mockIntentIdentificationExportRpc.intentIdentification(new HashMap<>())).thenReturn(new HashMap<>());

        // Configure DoctorQuickRecommendExportRpc.doctorQuickRecommend(...).
        final DoctorQuickRecommend doctorQuickRecommend = new DoctorQuickRecommend();
        doctorQuickRecommend.setAbRule(0);
        doctorQuickRecommend.setCode("code");
        doctorQuickRecommend.setTraceId("traceId");
        doctorQuickRecommend.setName("name");
        final DoctorQuickRecommendDoctorInfo doctorQuickRecommendDoctorInfo = new DoctorQuickRecommendDoctorInfo();
        doctorQuickRecommendDoctorInfo.setDoctorId(0L);
        doctorQuickRecommendDoctorInfo.setTraceId("traceId");
        doctorQuickRecommend.setResult(Arrays.asList(doctorQuickRecommendDoctorInfo));
        final List<DoctorQuickRecommend> doctorQuickRecommends = Arrays.asList(doctorQuickRecommend);
        when(doctorQuickRecommendExportRpc.doctorQuickRecommend("sceneCode", new HashMap<>()))
                .thenReturn(doctorQuickRecommends);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_test_ids")).thenReturn("result");
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code"))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<DoctorQuickRecommendDTO> result = recommendServiceImplUnderTest.rapidDiagPreInquiryRecommendDoctor(
                param);

        // Verify the results
        assertNull(result);
    }
}
