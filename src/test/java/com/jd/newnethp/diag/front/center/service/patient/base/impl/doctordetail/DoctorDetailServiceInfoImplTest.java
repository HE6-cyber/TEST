package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSONArray;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceMarkDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.ActivitySkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorSkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.survey.plan.client.service.task.param.InProgressSkuTaskCountQueryParam;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorDetailServiceInfoImplTest {

    @Mock
    private ActivityService mockActivityService;
    @Mock
    private SchedulePlanExportService mockSchedulePlanExportService;
    @Mock
    private DoctorServicePackageRpc mockDoctorServicePackageRpc;
    @Mock
    private AfterPreDiagorderService mockAfterPreDiagorderService;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private SurveyPlanRpcService mockSurveyPlanRpcService;
    @Mock
    private CouponAmountAsyncService mockCouponAmountAsyncService;
    @Mock
    private DoctorBaseInfoService mockDoctorBaseInfoService;
    @Mock
    private DiagInfoQueryExportRpc mockDiagInfoQueryExportRpc;

    @InjectMocks
    private DoctorDetailServiceInfoImpl doctorDetailServiceInfoImplUnderTest;

    @Test
    public void testTeamServiceSort() {
        List<DoctorServiceInfoClientDTO> serviceInfoList = new ArrayList<>();
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO4 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO4.setSourceId(0);
        doctorServiceInfoClientDTO4.setSourceName("sourceName");
        doctorServiceInfoClientDTO4.setServiceTypeId(3);
        doctorServiceInfoClientDTO4.setServiceTypeName("name");
        doctorServiceInfoClientDTO4.setBusinessTypeId(0);
        doctorServiceInfoClientDTO4.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO4.setServiceGroupId(0);
        doctorServiceInfoClientDTO4.setSkuId(0L);
        doctorServiceInfoClientDTO4.setSkuName("skuName");
        doctorServiceInfoClientDTO4.setSkuImg("icon");
        doctorServiceInfoClientDTO4.setJdPrice(new BigDecimal("12.00"));
        doctorServiceInfoClientDTO4.setCurrentPrice(new BigDecimal("12.00"));
        doctorServiceInfoClientDTO4.setOnSellStatus(8);
        doctorServiceInfoClientDTO4.setServiceUserNum(0L);
        doctorServiceInfoClientDTO4.setTeamId(0L);
        doctorServiceInfoClientDTO4.setTeamName("teamName");
        doctorServiceInfoClientDTO4.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO4.setTelephoneServiceLength(0);
        serviceInfoList.add(doctorServiceInfoClientDTO4);
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO3 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO3.setSourceId(0);
        doctorServiceInfoClientDTO3.setSourceName("sourceName");
        doctorServiceInfoClientDTO3.setServiceTypeId(1);
        doctorServiceInfoClientDTO3.setServiceTypeName("name");
        doctorServiceInfoClientDTO3.setBusinessTypeId(13);
        doctorServiceInfoClientDTO3.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO3.setServiceGroupId(0);
        doctorServiceInfoClientDTO3.setSkuId(0L);
        doctorServiceInfoClientDTO3.setSkuName("skuName");
        doctorServiceInfoClientDTO3.setSkuImg("icon");
        doctorServiceInfoClientDTO3.setJdPrice(new BigDecimal("1.00"));
        doctorServiceInfoClientDTO3.setCurrentPrice(new BigDecimal("1.00"));
        doctorServiceInfoClientDTO3.setOnSellStatus(8);
        doctorServiceInfoClientDTO3.setServiceUserNum(0L);
        doctorServiceInfoClientDTO3.setTeamId(0L);
        doctorServiceInfoClientDTO3.setTeamName("teamName");
        doctorServiceInfoClientDTO3.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO3.setTelephoneServiceLength(0);
        serviceInfoList.add(doctorServiceInfoClientDTO3);
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO2 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO2.setSourceId(0);
        doctorServiceInfoClientDTO2.setSourceName("sourceName");
        doctorServiceInfoClientDTO2.setServiceTypeId(1);
        doctorServiceInfoClientDTO2.setServiceTypeName("name");
        doctorServiceInfoClientDTO2.setBusinessTypeId(13);
        doctorServiceInfoClientDTO2.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO2.setServiceGroupId(0);
        doctorServiceInfoClientDTO2.setSkuId(0L);
        doctorServiceInfoClientDTO2.setSkuName("skuName");
        doctorServiceInfoClientDTO2.setSkuImg("icon");
        doctorServiceInfoClientDTO2.setJdPrice(new BigDecimal("3.00"));
        doctorServiceInfoClientDTO2.setCurrentPrice(new BigDecimal("3.00"));
        doctorServiceInfoClientDTO2.setOnSellStatus(8);
        doctorServiceInfoClientDTO2.setServiceUserNum(0L);
        doctorServiceInfoClientDTO2.setTeamId(0L);
        doctorServiceInfoClientDTO2.setTeamName("teamName");
        doctorServiceInfoClientDTO2.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO2.setTelephoneServiceLength(0);
        serviceInfoList.add(doctorServiceInfoClientDTO2);
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO1 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO1.setSourceId(0);
        doctorServiceInfoClientDTO1.setSourceName("sourceName");
        doctorServiceInfoClientDTO1.setServiceTypeId(1);
        doctorServiceInfoClientDTO1.setServiceTypeName("name");
        doctorServiceInfoClientDTO1.setBusinessTypeId(13);
        doctorServiceInfoClientDTO1.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO1.setServiceGroupId(0);
        doctorServiceInfoClientDTO1.setSkuId(0L);
        doctorServiceInfoClientDTO1.setSkuName("skuName");
        doctorServiceInfoClientDTO1.setSkuImg("icon");
        doctorServiceInfoClientDTO1.setJdPrice(new BigDecimal("2.00"));
        doctorServiceInfoClientDTO1.setCurrentPrice(new BigDecimal("2.00"));
        doctorServiceInfoClientDTO1.setOnSellStatus(8);
        doctorServiceInfoClientDTO1.setServiceUserNum(0L);
        doctorServiceInfoClientDTO1.setTeamId(0L);
        doctorServiceInfoClientDTO1.setTeamName("teamName");
        doctorServiceInfoClientDTO1.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO1.setTelephoneServiceLength(0);
        serviceInfoList.add(doctorServiceInfoClientDTO1);

        System.out.println("1="+serviceInfoList.size());

        List<DoctorServiceInfoClientDTO> teamServiceList = serviceInfoList.stream().filter(service -> (service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 13 && Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,service.getOnSellStatus()))).collect(Collectors.toList());

        System.out.println("2="+teamServiceList.size());
        System.out.println("2+="+ JsonUtil.toJSONString(teamServiceList));

        teamServiceList.sort(Comparator.comparing(DoctorServiceInfoClientDTO::getCurrentPrice));

        System.out.println("3="+ JsonUtil.toJSONString(teamServiceList));

        // 取最低价专家团队服务
        DoctorServiceInfoClientDTO lowPriceTeamService = teamServiceList.get(0);

        System.out.println("4="+ JsonUtil.toJSONString(lowPriceTeamService));

        serviceInfoList.removeAll(teamServiceList);
        System.out.println("5="+ JsonUtil.toJSONString(serviceInfoList.size()));

        serviceInfoList.add(lowPriceTeamService);
        System.out.println("6="+ JsonUtil.toJSONString(serviceInfoList.size()));
    }


    @Test
    public void testBuildDoctorDetailInfo() {
        // Setup
        final DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        doctorDetail.setDoctorId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("name");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("icon");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceUserNum(0L);
        doctorServiceInfoClientDTO.setTeamId(0L);
        doctorServiceInfoClientDTO.setTeamName("teamName");
        doctorServiceInfoClientDTO.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorDetail.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        doctorDetail.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        doctorDetail.setTenantId("tenantId");

        final DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("name");
        services.setServiceTypeId(0);
        services.setJdPrice("activityPrice");
        services.setCurrentPrice("activityPrice");
        services.setSkuId(0L);
        services.setSourceId(0);
        services.setSourceName("sourceName");
        services.setSkuImg("icon");
        services.setSkuName("skuName");
        services.setServiceUserNum(0L);
        services.setOnSellStatus(0);
        services.setBusinessTypeId(0);
        services.setServiceName("serviceName");
        services.setTeamId(0L);
        services.setTeamName("teamName");
        services.setTeamMemberAmount(0);
        services.setSceneCode("mainSceneCode");
        services.setServiceGroupId(0);
        services.setActivityId(0L);
        services.setActivityType(0);
        services.setActivityStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityRemainingNum(0);
        services.setActivityScope("doctorActivityScope");
        services.setMainSceneCode("mainSceneCode");
        services.setSessionRound(0);
        services.setDoctorServiceType(0);
        services.setServiceSceneTime("serviceSceneTime");
        services.setSplitChar("splitChar");
        services.setDesc("desc");
        services.setPriceDesc("priceDesc");
        services.setComerMarkType(0);
        services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("markContent"));
        services.setSurveyDoingCount(0);
        services.setSurveyCount(0);
        doctorDetailResponse.setServiceList(Arrays.asList(services));
        doctorDetailResponse.setLowestSku(0L);

        final DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        doctorDetailConfigModule.setChannel(0);
        doctorDetailConfigModule.setPin("pin");
        doctorDetailConfigModule.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        doctorDetailConfigModule.setDoctorModuleList(Arrays.asList("value"));
        doctorDetailConfigModule.setDoctorDetailConfig(new HashMap<>());
        doctorDetailConfigModule.setLogId("logId");

        final QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin("userPin");
        queryDoctorDetailParam.setChannel(0);
        queryDoctorDetailParam.setDoctorId(0L);
        queryDoctorDetailParam.setSourceId(0);
        queryDoctorDetailParam.setSerialNumber(0L);
        queryDoctorDetailParam.setCaller(0);
        queryDoctorDetailParam.setAffiliationList(new Integer[]{0});
        queryDoctorDetailParam.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        queryDoctorDetailParam.setTenantId("tenantId");
        queryDoctorDetailParam.setOnLineChannelName("onLineChannelName");
        queryDoctorDetailParam.setInquiryGuideScene(0);
        queryDoctorDetailParam.setStatus(0);
        final ActivitySkuInfo activitySkuInfo = new ActivitySkuInfo();
        activitySkuInfo.setDoctorId(0L);
        final DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
        activitySkuInfo.setDoctorSkuLists(Arrays.asList(doctorSkuInfo));
        queryDoctorDetailParam.setDoctorActivity(Arrays.asList(activitySkuInfo));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_deatil_service_whiteList", ""))
                .thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "fast_service_examineMinutely_switch",
                false)).thenReturn(false);
        when(mockDoctorBaseInfoService.checkDoctorShowFastService(0L, "userPin")).thenReturn(false);
        when(mockAfterPreDiagorderService.judgePrescriptionClinicServiceAndRelation("userPin", 0L)).thenReturn(false);
        when(mockSchedulePlanExportService.getSchedulePlanListByOrgId("doctorId", "skuId",
                new ClientInfo())).thenReturn(null);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("userPin"), eq(0), eq("logId"),
                eq(true))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockSurveyPlanRpcService.queryInProgressSkuTaskCount(new InProgressSkuTaskCountQueryParam()))
                .thenReturn(0);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("templateName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setItemPhaseTotalCount(0);
        surveyTemplateDTO.setSkuId(0L);
        surveyTemplateDTO.setSkuPrice(new BigDecimal("0.00"));
        surveyTemplateDTO.setPlanStandard(0);
        surveyTemplateDTO.setContainDoctorTask(0L);
        surveyTemplateDTO.setDoctorLeaveMsg("doctorLeaveMsg");
        surveyTemplateDTO.setSurveySummaryStatus(0);
        surveyTemplateDTO.setEndDelayDays(0);
        surveyTemplateDTO.setRewardSendType(0);
        surveyTemplateDTO.setRewardExpireType(0);
        surveyTemplateDTO.setTaskDays(0);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(new TemplateQueryBySkuIdParam()))
                .thenReturn(surveyTemplateDTO);

        // Configure DoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(...).
        final ServicePackageClientDTO servicePackageClientDTO = new ServicePackageClientDTO();
        servicePackageClientDTO.setDocId(0L);
        servicePackageClientDTO.setDocName("docName");
        servicePackageClientDTO.setSecondDepartName("secondDepartName");
        servicePackageClientDTO.setHospitalName("hospitalName");
        servicePackageClientDTO.setTitleName("titleName");
        servicePackageClientDTO.setServicePackageName("serviceName");
        servicePackageClientDTO.setServicePackageSubtitle("servicePackageSubtitle");
        servicePackageClientDTO.setServicePackageSku(0L);
        servicePackageClientDTO.setServicePackagePrice(new BigDecimal("0.00"));
        servicePackageClientDTO.setOnlineChannelId("onlineChannelId");
        servicePackageClientDTO.setOnlineChannelName("onlineChannelName");
        servicePackageClientDTO.setIntroduceImg("introduceImg");
        servicePackageClientDTO.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setCreateErp("createErp");
        final List<ServicePackageClientDTO> servicePackageClientDTOS = Arrays.asList(servicePackageClientDTO);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(servicePackageClientDTOS);

        // Configure DiagInfoQueryExportRpc.queryDoctorUserRelations(...).
        final DiagDoctorUserRelationInfo diagDoctorUserRelationInfo = new DiagDoctorUserRelationInfo();
        diagDoctorUserRelationInfo.setDiagId(0L);
        diagDoctorUserRelationInfo.setPatientId(0L);
        diagDoctorUserRelationInfo.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = Arrays.asList(diagDoctorUserRelationInfo);
        when(mockDiagInfoQueryExportRpc.queryDoctorUserRelations(any(QueryDoctorUserRelationParam.class)))
                .thenReturn(diagDoctorUserRelationInfos);

        // Run the test
        doctorDetailServiceInfoImplUnderTest.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse,
                doctorDetailConfigModule, queryDoctorDetailParam);

        // Verify the results
    }

    @Test
    public void testBuildDoctorDetailInfo_SchedulePlanExportServiceReturnsNull() {
        // Setup
        final DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        doctorDetail.setDoctorId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("name");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("icon");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceUserNum(0L);
        doctorServiceInfoClientDTO.setTeamId(0L);
        doctorServiceInfoClientDTO.setTeamName("teamName");
        doctorServiceInfoClientDTO.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorDetail.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        doctorDetail.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        doctorDetail.setTenantId("tenantId");

        final DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("name");
        services.setServiceTypeId(0);
        services.setJdPrice("activityPrice");
        services.setCurrentPrice("activityPrice");
        services.setSkuId(0L);
        services.setSourceId(0);
        services.setSourceName("sourceName");
        services.setSkuImg("icon");
        services.setSkuName("skuName");
        services.setServiceUserNum(0L);
        services.setOnSellStatus(0);
        services.setBusinessTypeId(0);
        services.setServiceName("serviceName");
        services.setTeamId(0L);
        services.setTeamName("teamName");
        services.setTeamMemberAmount(0);
        services.setSceneCode("mainSceneCode");
        services.setServiceGroupId(0);
        services.setActivityId(0L);
        services.setActivityType(0);
        services.setActivityStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityRemainingNum(0);
        services.setActivityScope("doctorActivityScope");
        services.setMainSceneCode("mainSceneCode");
        services.setSessionRound(0);
        services.setDoctorServiceType(0);
        services.setServiceSceneTime("serviceSceneTime");
        services.setSplitChar("splitChar");
        services.setDesc("desc");
        services.setPriceDesc("priceDesc");
        services.setComerMarkType(0);
        services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("markContent"));
        services.setSurveyDoingCount(0);
        services.setSurveyCount(0);
        doctorDetailResponse.setServiceList(Arrays.asList(services));
        doctorDetailResponse.setLowestSku(0L);

        final DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        doctorDetailConfigModule.setChannel(0);
        doctorDetailConfigModule.setPin("pin");
        doctorDetailConfigModule.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        doctorDetailConfigModule.setDoctorModuleList(Arrays.asList("value"));
        doctorDetailConfigModule.setDoctorDetailConfig(new HashMap<>());
        doctorDetailConfigModule.setLogId("logId");

        final QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin("userPin");
        queryDoctorDetailParam.setChannel(0);
        queryDoctorDetailParam.setDoctorId(0L);
        queryDoctorDetailParam.setSourceId(0);
        queryDoctorDetailParam.setSerialNumber(0L);
        queryDoctorDetailParam.setCaller(0);
        queryDoctorDetailParam.setAffiliationList(new Integer[]{0});
        queryDoctorDetailParam.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        queryDoctorDetailParam.setTenantId("tenantId");
        queryDoctorDetailParam.setOnLineChannelName("onLineChannelName");
        queryDoctorDetailParam.setInquiryGuideScene(0);
        queryDoctorDetailParam.setStatus(0);
        final ActivitySkuInfo activitySkuInfo = new ActivitySkuInfo();
        activitySkuInfo.setDoctorId(0L);
        final DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
        activitySkuInfo.setDoctorSkuLists(Arrays.asList(doctorSkuInfo));
        queryDoctorDetailParam.setDoctorActivity(Arrays.asList(activitySkuInfo));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_deatil_service_whiteList", ""))
                .thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "fast_service_examineMinutely_switch",
                false)).thenReturn(false);
        when(mockDoctorBaseInfoService.checkDoctorShowFastService(0L, "userPin")).thenReturn(false);
        when(mockAfterPreDiagorderService.judgePrescriptionClinicServiceAndRelation("userPin", 0L)).thenReturn(false);
        when(mockSchedulePlanExportService.getSchedulePlanListByOrgId("doctorId", "skuId",
                new ClientInfo())).thenReturn(null);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("userPin"), eq(0), eq("logId"),
                eq(true))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockSurveyPlanRpcService.queryInProgressSkuTaskCount(new InProgressSkuTaskCountQueryParam()))
                .thenReturn(0);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("templateName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setItemPhaseTotalCount(0);
        surveyTemplateDTO.setSkuId(0L);
        surveyTemplateDTO.setSkuPrice(new BigDecimal("0.00"));
        surveyTemplateDTO.setPlanStandard(0);
        surveyTemplateDTO.setContainDoctorTask(0L);
        surveyTemplateDTO.setDoctorLeaveMsg("doctorLeaveMsg");
        surveyTemplateDTO.setSurveySummaryStatus(0);
        surveyTemplateDTO.setEndDelayDays(0);
        surveyTemplateDTO.setRewardSendType(0);
        surveyTemplateDTO.setRewardExpireType(0);
        surveyTemplateDTO.setTaskDays(0);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(new TemplateQueryBySkuIdParam()))
                .thenReturn(surveyTemplateDTO);

        // Configure DoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(...).
        final ServicePackageClientDTO servicePackageClientDTO = new ServicePackageClientDTO();
        servicePackageClientDTO.setDocId(0L);
        servicePackageClientDTO.setDocName("docName");
        servicePackageClientDTO.setSecondDepartName("secondDepartName");
        servicePackageClientDTO.setHospitalName("hospitalName");
        servicePackageClientDTO.setTitleName("titleName");
        servicePackageClientDTO.setServicePackageName("serviceName");
        servicePackageClientDTO.setServicePackageSubtitle("servicePackageSubtitle");
        servicePackageClientDTO.setServicePackageSku(0L);
        servicePackageClientDTO.setServicePackagePrice(new BigDecimal("0.00"));
        servicePackageClientDTO.setOnlineChannelId("onlineChannelId");
        servicePackageClientDTO.setOnlineChannelName("onlineChannelName");
        servicePackageClientDTO.setIntroduceImg("introduceImg");
        servicePackageClientDTO.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setCreateErp("createErp");
        final List<ServicePackageClientDTO> servicePackageClientDTOS = Arrays.asList(servicePackageClientDTO);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(servicePackageClientDTOS);

        // Configure DiagInfoQueryExportRpc.queryDoctorUserRelations(...).
        final DiagDoctorUserRelationInfo diagDoctorUserRelationInfo = new DiagDoctorUserRelationInfo();
        diagDoctorUserRelationInfo.setDiagId(0L);
        diagDoctorUserRelationInfo.setPatientId(0L);
        diagDoctorUserRelationInfo.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = Arrays.asList(diagDoctorUserRelationInfo);
        when(mockDiagInfoQueryExportRpc.queryDoctorUserRelations(any(QueryDoctorUserRelationParam.class)))
                .thenReturn(diagDoctorUserRelationInfos);

        // Run the test
        doctorDetailServiceInfoImplUnderTest.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse,
                doctorDetailConfigModule, queryDoctorDetailParam);

        // Verify the results
    }

    @Test
    public void testBuildDoctorDetailInfo_CouponAmountAsyncServiceReturnsFailure() {
        // Setup
        final DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        doctorDetail.setDoctorId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("name");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("icon");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceUserNum(0L);
        doctorServiceInfoClientDTO.setTeamId(0L);
        doctorServiceInfoClientDTO.setTeamName("teamName");
        doctorServiceInfoClientDTO.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorDetail.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        doctorDetail.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        doctorDetail.setTenantId("tenantId");

        final DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("name");
        services.setServiceTypeId(0);
        services.setJdPrice("activityPrice");
        services.setCurrentPrice("activityPrice");
        services.setSkuId(0L);
        services.setSourceId(0);
        services.setSourceName("sourceName");
        services.setSkuImg("icon");
        services.setSkuName("skuName");
        services.setServiceUserNum(0L);
        services.setOnSellStatus(0);
        services.setBusinessTypeId(0);
        services.setServiceName("serviceName");
        services.setTeamId(0L);
        services.setTeamName("teamName");
        services.setTeamMemberAmount(0);
        services.setSceneCode("mainSceneCode");
        services.setServiceGroupId(0);
        services.setActivityId(0L);
        services.setActivityType(0);
        services.setActivityStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityRemainingNum(0);
        services.setActivityScope("doctorActivityScope");
        services.setMainSceneCode("mainSceneCode");
        services.setSessionRound(0);
        services.setDoctorServiceType(0);
        services.setServiceSceneTime("serviceSceneTime");
        services.setSplitChar("splitChar");
        services.setDesc("desc");
        services.setPriceDesc("priceDesc");
        services.setComerMarkType(0);
        services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("markContent"));
        services.setSurveyDoingCount(0);
        services.setSurveyCount(0);
        doctorDetailResponse.setServiceList(Arrays.asList(services));
        doctorDetailResponse.setLowestSku(0L);

        final DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        doctorDetailConfigModule.setChannel(0);
        doctorDetailConfigModule.setPin("pin");
        doctorDetailConfigModule.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        doctorDetailConfigModule.setDoctorModuleList(Arrays.asList("value"));
        doctorDetailConfigModule.setDoctorDetailConfig(new HashMap<>());
        doctorDetailConfigModule.setLogId("logId");

        final QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin("userPin");
        queryDoctorDetailParam.setChannel(0);
        queryDoctorDetailParam.setDoctorId(0L);
        queryDoctorDetailParam.setSourceId(0);
        queryDoctorDetailParam.setSerialNumber(0L);
        queryDoctorDetailParam.setCaller(0);
        queryDoctorDetailParam.setAffiliationList(new Integer[]{0});
        queryDoctorDetailParam.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        queryDoctorDetailParam.setTenantId("tenantId");
        queryDoctorDetailParam.setOnLineChannelName("onLineChannelName");
        queryDoctorDetailParam.setInquiryGuideScene(0);
        queryDoctorDetailParam.setStatus(0);
        final ActivitySkuInfo activitySkuInfo = new ActivitySkuInfo();
        activitySkuInfo.setDoctorId(0L);
        final DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
        activitySkuInfo.setDoctorSkuLists(Arrays.asList(doctorSkuInfo));
        queryDoctorDetailParam.setDoctorActivity(Arrays.asList(activitySkuInfo));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_deatil_service_whiteList", ""))
                .thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "fast_service_examineMinutely_switch",
                false)).thenReturn(false);
        when(mockDoctorBaseInfoService.checkDoctorShowFastService(0L, "userPin")).thenReturn(false);
        when(mockAfterPreDiagorderService.judgePrescriptionClinicServiceAndRelation("userPin", 0L)).thenReturn(false);
        when(mockSchedulePlanExportService.getSchedulePlanListByOrgId("doctorId", "skuId",
                new ClientInfo())).thenReturn(null);

        // Configure CouponAmountAsyncService.queryCouponedAmount(...).
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.completeExceptionally(new Exception("message"));
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("userPin"), eq(0), eq("logId"),
                eq(true))).thenReturn(future);

        when(mockSurveyPlanRpcService.queryInProgressSkuTaskCount(new InProgressSkuTaskCountQueryParam()))
                .thenReturn(0);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("templateName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setItemPhaseTotalCount(0);
        surveyTemplateDTO.setSkuId(0L);
        surveyTemplateDTO.setSkuPrice(new BigDecimal("0.00"));
        surveyTemplateDTO.setPlanStandard(0);
        surveyTemplateDTO.setContainDoctorTask(0L);
        surveyTemplateDTO.setDoctorLeaveMsg("doctorLeaveMsg");
        surveyTemplateDTO.setSurveySummaryStatus(0);
        surveyTemplateDTO.setEndDelayDays(0);
        surveyTemplateDTO.setRewardSendType(0);
        surveyTemplateDTO.setRewardExpireType(0);
        surveyTemplateDTO.setTaskDays(0);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(new TemplateQueryBySkuIdParam()))
                .thenReturn(surveyTemplateDTO);

        // Configure DoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(...).
        final ServicePackageClientDTO servicePackageClientDTO = new ServicePackageClientDTO();
        servicePackageClientDTO.setDocId(0L);
        servicePackageClientDTO.setDocName("docName");
        servicePackageClientDTO.setSecondDepartName("secondDepartName");
        servicePackageClientDTO.setHospitalName("hospitalName");
        servicePackageClientDTO.setTitleName("titleName");
        servicePackageClientDTO.setServicePackageName("serviceName");
        servicePackageClientDTO.setServicePackageSubtitle("servicePackageSubtitle");
        servicePackageClientDTO.setServicePackageSku(0L);
        servicePackageClientDTO.setServicePackagePrice(new BigDecimal("0.00"));
        servicePackageClientDTO.setOnlineChannelId("onlineChannelId");
        servicePackageClientDTO.setOnlineChannelName("onlineChannelName");
        servicePackageClientDTO.setIntroduceImg("introduceImg");
        servicePackageClientDTO.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setCreateErp("createErp");
        final List<ServicePackageClientDTO> servicePackageClientDTOS = Arrays.asList(servicePackageClientDTO);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(servicePackageClientDTOS);

        // Configure DiagInfoQueryExportRpc.queryDoctorUserRelations(...).
        final DiagDoctorUserRelationInfo diagDoctorUserRelationInfo = new DiagDoctorUserRelationInfo();
        diagDoctorUserRelationInfo.setDiagId(0L);
        diagDoctorUserRelationInfo.setPatientId(0L);
        diagDoctorUserRelationInfo.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = Arrays.asList(diagDoctorUserRelationInfo);
        when(mockDiagInfoQueryExportRpc.queryDoctorUserRelations(any(QueryDoctorUserRelationParam.class)))
                .thenReturn(diagDoctorUserRelationInfos);

        // Run the test
        doctorDetailServiceInfoImplUnderTest.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse,
                doctorDetailConfigModule, queryDoctorDetailParam);

        // Verify the results
    }

    @Test
    public void testBuildDoctorDetailInfo_DoctorServicePackageRpcReturnsNoItems() {
        // Setup
        final DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        doctorDetail.setDoctorId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("name");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("icon");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceUserNum(0L);
        doctorServiceInfoClientDTO.setTeamId(0L);
        doctorServiceInfoClientDTO.setTeamName("teamName");
        doctorServiceInfoClientDTO.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorDetail.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        doctorDetail.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        doctorDetail.setTenantId("tenantId");

        final DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("name");
        services.setServiceTypeId(0);
        services.setJdPrice("activityPrice");
        services.setCurrentPrice("activityPrice");
        services.setSkuId(0L);
        services.setSourceId(0);
        services.setSourceName("sourceName");
        services.setSkuImg("icon");
        services.setSkuName("skuName");
        services.setServiceUserNum(0L);
        services.setOnSellStatus(0);
        services.setBusinessTypeId(0);
        services.setServiceName("serviceName");
        services.setTeamId(0L);
        services.setTeamName("teamName");
        services.setTeamMemberAmount(0);
        services.setSceneCode("mainSceneCode");
        services.setServiceGroupId(0);
        services.setActivityId(0L);
        services.setActivityType(0);
        services.setActivityStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityRemainingNum(0);
        services.setActivityScope("doctorActivityScope");
        services.setMainSceneCode("mainSceneCode");
        services.setSessionRound(0);
        services.setDoctorServiceType(0);
        services.setServiceSceneTime("serviceSceneTime");
        services.setSplitChar("splitChar");
        services.setDesc("desc");
        services.setPriceDesc("priceDesc");
        services.setComerMarkType(0);
        services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("markContent"));
        services.setSurveyDoingCount(0);
        services.setSurveyCount(0);
        doctorDetailResponse.setServiceList(Arrays.asList(services));
        doctorDetailResponse.setLowestSku(0L);

        final DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        doctorDetailConfigModule.setChannel(0);
        doctorDetailConfigModule.setPin("pin");
        doctorDetailConfigModule.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        doctorDetailConfigModule.setDoctorModuleList(Arrays.asList("value"));
        doctorDetailConfigModule.setDoctorDetailConfig(new HashMap<>());
        doctorDetailConfigModule.setLogId("logId");

        final QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin("userPin");
        queryDoctorDetailParam.setChannel(0);
        queryDoctorDetailParam.setDoctorId(0L);
        queryDoctorDetailParam.setSourceId(0);
        queryDoctorDetailParam.setSerialNumber(0L);
        queryDoctorDetailParam.setCaller(0);
        queryDoctorDetailParam.setAffiliationList(new Integer[]{0});
        queryDoctorDetailParam.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        queryDoctorDetailParam.setTenantId("tenantId");
        queryDoctorDetailParam.setOnLineChannelName("onLineChannelName");
        queryDoctorDetailParam.setInquiryGuideScene(0);
        queryDoctorDetailParam.setStatus(0);
        final ActivitySkuInfo activitySkuInfo = new ActivitySkuInfo();
        activitySkuInfo.setDoctorId(0L);
        final DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
        activitySkuInfo.setDoctorSkuLists(Arrays.asList(doctorSkuInfo));
        queryDoctorDetailParam.setDoctorActivity(Arrays.asList(activitySkuInfo));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_deatil_service_whiteList", ""))
                .thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "fast_service_examineMinutely_switch",
                false)).thenReturn(false);
        when(mockDoctorBaseInfoService.checkDoctorShowFastService(0L, "userPin")).thenReturn(false);
        when(mockAfterPreDiagorderService.judgePrescriptionClinicServiceAndRelation("userPin", 0L)).thenReturn(false);
        when(mockSchedulePlanExportService.getSchedulePlanListByOrgId("doctorId", "skuId",
                new ClientInfo())).thenReturn(null);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("userPin"), eq(0), eq("logId"),
                eq(true))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockSurveyPlanRpcService.queryInProgressSkuTaskCount(new InProgressSkuTaskCountQueryParam()))
                .thenReturn(0);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("templateName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setItemPhaseTotalCount(0);
        surveyTemplateDTO.setSkuId(0L);
        surveyTemplateDTO.setSkuPrice(new BigDecimal("0.00"));
        surveyTemplateDTO.setPlanStandard(0);
        surveyTemplateDTO.setContainDoctorTask(0L);
        surveyTemplateDTO.setDoctorLeaveMsg("doctorLeaveMsg");
        surveyTemplateDTO.setSurveySummaryStatus(0);
        surveyTemplateDTO.setEndDelayDays(0);
        surveyTemplateDTO.setRewardSendType(0);
        surveyTemplateDTO.setRewardExpireType(0);
        surveyTemplateDTO.setTaskDays(0);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(new TemplateQueryBySkuIdParam()))
                .thenReturn(surveyTemplateDTO);

        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(Collections.emptyList());

        // Configure DiagInfoQueryExportRpc.queryDoctorUserRelations(...).
        final DiagDoctorUserRelationInfo diagDoctorUserRelationInfo = new DiagDoctorUserRelationInfo();
        diagDoctorUserRelationInfo.setDiagId(0L);
        diagDoctorUserRelationInfo.setPatientId(0L);
        diagDoctorUserRelationInfo.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = Arrays.asList(diagDoctorUserRelationInfo);
        when(mockDiagInfoQueryExportRpc.queryDoctorUserRelations(any(QueryDoctorUserRelationParam.class)))
                .thenReturn(diagDoctorUserRelationInfos);

        // Run the test
        doctorDetailServiceInfoImplUnderTest.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse,
                doctorDetailConfigModule, queryDoctorDetailParam);

        // Verify the results
    }

    @Test
    public void testBuildDoctorDetailInfo_DiagInfoQueryExportRpcReturnsNoItems() {
        // Setup
        final DoctorInfoDetailClientDTO doctorDetail = new DoctorInfoDetailClientDTO();
        doctorDetail.setDoctorId(0L);
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSourceId(0);
        doctorServiceInfoClientDTO.setSourceName("sourceName");
        doctorServiceInfoClientDTO.setServiceTypeId(0);
        doctorServiceInfoClientDTO.setServiceTypeName("name");
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setSceneCode("mainSceneCode");
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setSkuName("skuName");
        doctorServiceInfoClientDTO.setSkuImg("icon");
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorServiceInfoClientDTO.setServiceUserNum(0L);
        doctorServiceInfoClientDTO.setTeamId(0L);
        doctorServiceInfoClientDTO.setTeamName("teamName");
        doctorServiceInfoClientDTO.setTeamMemberAmount(0);
        doctorServiceInfoClientDTO.setTelephoneServiceLength(0);
        doctorDetail.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        doctorDetail.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        doctorDetail.setTenantId("tenantId");

        final DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("name");
        services.setServiceTypeId(0);
        services.setJdPrice("activityPrice");
        services.setCurrentPrice("activityPrice");
        services.setSkuId(0L);
        services.setSourceId(0);
        services.setSourceName("sourceName");
        services.setSkuImg("icon");
        services.setSkuName("skuName");
        services.setServiceUserNum(0L);
        services.setOnSellStatus(0);
        services.setBusinessTypeId(0);
        services.setServiceName("serviceName");
        services.setTeamId(0L);
        services.setTeamName("teamName");
        services.setTeamMemberAmount(0);
        services.setSceneCode("mainSceneCode");
        services.setServiceGroupId(0);
        services.setActivityId(0L);
        services.setActivityType(0);
        services.setActivityStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        services.setActivityRemainingNum(0);
        services.setActivityScope("doctorActivityScope");
        services.setMainSceneCode("mainSceneCode");
        services.setSessionRound(0);
        services.setDoctorServiceType(0);
        services.setServiceSceneTime("serviceSceneTime");
        services.setSplitChar("splitChar");
        services.setDesc("desc");
        services.setPriceDesc("priceDesc");
        services.setComerMarkType(0);
        services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("markContent"));
        services.setSurveyDoingCount(0);
        services.setSurveyCount(0);
        doctorDetailResponse.setServiceList(Arrays.asList(services));
        doctorDetailResponse.setLowestSku(0L);

        final DoctorDetailModuleDTO doctorDetailConfigModule = new DoctorDetailModuleDTO();
        doctorDetailConfigModule.setChannel(0);
        doctorDetailConfigModule.setPin("pin");
        doctorDetailConfigModule.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        doctorDetailConfigModule.setDoctorModuleList(Arrays.asList("value"));
        doctorDetailConfigModule.setDoctorDetailConfig(new HashMap<>());
        doctorDetailConfigModule.setLogId("logId");

        final QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
        queryDoctorDetailParam.setPin("userPin");
        queryDoctorDetailParam.setChannel(0);
        queryDoctorDetailParam.setDoctorId(0L);
        queryDoctorDetailParam.setSourceId(0);
        queryDoctorDetailParam.setSerialNumber(0L);
        queryDoctorDetailParam.setCaller(0);
        queryDoctorDetailParam.setAffiliationList(new Integer[]{0});
        queryDoctorDetailParam.setComponentSkuList(new JSONArray(Arrays.asList("value")));
        queryDoctorDetailParam.setTenantId("tenantId");
        queryDoctorDetailParam.setOnLineChannelName("onLineChannelName");
        queryDoctorDetailParam.setInquiryGuideScene(0);
        queryDoctorDetailParam.setStatus(0);
        final ActivitySkuInfo activitySkuInfo = new ActivitySkuInfo();
        activitySkuInfo.setDoctorId(0L);
        final DoctorSkuInfo doctorSkuInfo = new DoctorSkuInfo();
        activitySkuInfo.setDoctorSkuLists(Arrays.asList(doctorSkuInfo));
        queryDoctorDetailParam.setDoctorActivity(Arrays.asList(activitySkuInfo));

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_deatil_service_whiteList", ""))
                .thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "fast_service_examineMinutely_switch",
                false)).thenReturn(false);
        when(mockDoctorBaseInfoService.checkDoctorShowFastService(0L, "userPin")).thenReturn(false);
        when(mockAfterPreDiagorderService.judgePrescriptionClinicServiceAndRelation("userPin", 0L)).thenReturn(false);
        when(mockSchedulePlanExportService.getSchedulePlanListByOrgId("doctorId", "skuId",
                new ClientInfo())).thenReturn(null);
        when(mockCouponAmountAsyncService.queryCouponedAmount(any(Services.class), eq("userPin"), eq(0), eq("logId"),
                eq(true))).thenReturn(CompletableFuture.completedFuture(false));
        when(mockSurveyPlanRpcService.queryInProgressSkuTaskCount(new InProgressSkuTaskCountQueryParam()))
                .thenReturn(0);

        // Configure SurveyPlanRpcService.queryTemplateBySkuId(...).
        final SurveyTemplateDTO surveyTemplateDTO = new SurveyTemplateDTO();
        surveyTemplateDTO.setId(0L);
        surveyTemplateDTO.setTemplateId(0L);
        surveyTemplateDTO.setTemplateName("templateName");
        surveyTemplateDTO.setParentTemplateId(0L);
        surveyTemplateDTO.setItemPhaseTotalCount(0);
        surveyTemplateDTO.setSkuId(0L);
        surveyTemplateDTO.setSkuPrice(new BigDecimal("0.00"));
        surveyTemplateDTO.setPlanStandard(0);
        surveyTemplateDTO.setContainDoctorTask(0L);
        surveyTemplateDTO.setDoctorLeaveMsg("doctorLeaveMsg");
        surveyTemplateDTO.setSurveySummaryStatus(0);
        surveyTemplateDTO.setEndDelayDays(0);
        surveyTemplateDTO.setRewardSendType(0);
        surveyTemplateDTO.setRewardExpireType(0);
        surveyTemplateDTO.setTaskDays(0);
        when(mockSurveyPlanRpcService.queryTemplateBySkuId(new TemplateQueryBySkuIdParam()))
                .thenReturn(surveyTemplateDTO);

        // Configure DoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(...).
        final ServicePackageClientDTO servicePackageClientDTO = new ServicePackageClientDTO();
        servicePackageClientDTO.setDocId(0L);
        servicePackageClientDTO.setDocName("docName");
        servicePackageClientDTO.setSecondDepartName("secondDepartName");
        servicePackageClientDTO.setHospitalName("hospitalName");
        servicePackageClientDTO.setTitleName("titleName");
        servicePackageClientDTO.setServicePackageName("serviceName");
        servicePackageClientDTO.setServicePackageSubtitle("servicePackageSubtitle");
        servicePackageClientDTO.setServicePackageSku(0L);
        servicePackageClientDTO.setServicePackagePrice(new BigDecimal("0.00"));
        servicePackageClientDTO.setOnlineChannelId("onlineChannelId");
        servicePackageClientDTO.setOnlineChannelName("onlineChannelName");
        servicePackageClientDTO.setIntroduceImg("introduceImg");
        servicePackageClientDTO.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setCreateErp("createErp");
        final List<ServicePackageClientDTO> servicePackageClientDTOS = Arrays.asList(servicePackageClientDTO);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(servicePackageClientDTOS);

        when(mockDiagInfoQueryExportRpc.queryDoctorUserRelations(any(QueryDoctorUserRelationParam.class)))
                .thenReturn(Collections.emptyList());

        // Run the test
        doctorDetailServiceInfoImplUnderTest.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse,
                doctorDetailConfigModule, queryDoctorDetailParam);

        // Verify the results
    }

    @Test
    public void testSetServicePackage() {
        // Setup
        final Map<String, Services> serviceMap = new HashMap<>();
        final Map<String, DoctorServiceInfoConfig> duccDoctorService = new HashMap<>();
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "query_service_package_switch", false))
                .thenReturn(false);

        // Configure DoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(...).
        final ServicePackageClientDTO servicePackageClientDTO = new ServicePackageClientDTO();
        servicePackageClientDTO.setDocId(0L);
        servicePackageClientDTO.setDocName("docName");
        servicePackageClientDTO.setSecondDepartName("secondDepartName");
        servicePackageClientDTO.setHospitalName("hospitalName");
        servicePackageClientDTO.setTitleName("titleName");
        servicePackageClientDTO.setServicePackageName("serviceName");
        servicePackageClientDTO.setServicePackageSubtitle("servicePackageSubtitle");
        servicePackageClientDTO.setServicePackageSku(0L);
        servicePackageClientDTO.setServicePackagePrice(new BigDecimal("0.00"));
        servicePackageClientDTO.setOnlineChannelId("onlineChannelId");
        servicePackageClientDTO.setOnlineChannelName("onlineChannelName");
        servicePackageClientDTO.setIntroduceImg("introduceImg");
        servicePackageClientDTO.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        servicePackageClientDTO.setCreateErp("createErp");
        final List<ServicePackageClientDTO> servicePackageClientDTOS = Arrays.asList(servicePackageClientDTO);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(servicePackageClientDTOS);

        // Run the test
        //doctorDetailServiceInfoImplUnderTest.setServicePackage(null,0L, "onLineChannelName", serviceMap, duccDoctorService);

        // Verify the results
    }

    @Test
    public void testSetServicePackage_DoctorServicePackageRpcReturnsNoItems() {
        // Setup
        final Map<String, Services> serviceMap = new HashMap<>();
        final Map<String, DoctorServiceInfoConfig> duccDoctorService = new HashMap<>();
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "query_service_package_switch", false))
                .thenReturn(false);
        when(mockDoctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(0L, "onLineChannelName"))
                .thenReturn(Collections.emptyList());

        // Run the test
        //doctorDetailServiceInfoImplUnderTest.setServicePackage(null,0L, "onLineChannelName", serviceMap, duccDoctorService);

        // Verify the results
    }
}
