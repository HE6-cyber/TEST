package com.jd.newnethp.diag.front.center.service.docotrlist.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.IpServiceRequest;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.NumberRangeParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorSearchAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorListServiceImplTest {

    @Mock
    private DoctorSearchRpc mockDoctorSearchRpc;
    @Mock
    private DoctorSearchAsyncService mockDoctorSearchAsyncService;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private LbsServiceRpc mockLbsServiceRpc;
    @Mock
    private Map<String, GetDoctorListInfoService> mockGetDoctorListInfoServiceMap;
    @Mock
    private UserAccountForAppExportServiceRpc mockUserAccountForAppExportServiceRpc;
    @Mock
    private GrayscaleService mockGrayscaleService;

    @InjectMocks
    private DoctorListServiceImpl doctorListServiceImplUnderTest;

    @Test
    public void testQueryDoctorList() {
        final QueryDoctorListParam param = new QueryDoctorListParam();
        param.setPageIndex(0);
        param.setChannel(0);
        param.setLng(0.0);
        param.setLat(0.0);
        param.setSceneCode("sceneCode");
        param.setLocal(false);
        param.setTenantId("tenantId");
        param.setTenantIds(Arrays.asList("value"));
        final NumberRangeParamDTO numberRangeParamDTO = new NumberRangeParamDTO();
        numberRangeParamDTO.setMin(new BigDecimal("0.00"));
        numberRangeParamDTO.setMax(new BigDecimal("0.00"));
        param.setNumberRangeParams(new HashSet<>(Arrays.asList(numberRangeParamDTO)));
        param.setPvId("pvId");
        param.setLogId("logId");
        param.setUserPin("pin");

        when(mockDuccUtil.getListConfig(DuccResource.CORE_SYSTEM, "special_tenant_id", String.class))
                .thenReturn(Arrays.asList("value"));
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "private_domain_tenant_id_key", ""))
                .thenReturn("tenantId");

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        final SearchResultDto searchResultDto = new SearchResultDto<>();
        searchResultDto.setAggregation(null);
        searchResultDto.setData(new Pagination<>(0, 0));
        searchResultDto.setLogId("logId");
        searchResultDto.setExperimentStr("experimentStr");
        when(mockDoctorSearchRpc.humanDoctorSearch("sceneCode", new HashMap<>())).thenReturn(searchResultDto);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        when(mockGrayscaleService.pageTouchstone("pin", "doctorListFrameAB", new HashMap<>(), false))
                .thenReturn(pageTouchstoneResult);

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(0);
        professionInfoDTO.setProfessionName("professionName");
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        when(mockDoctorSearchAsyncService.doctorListComponentScheduling(eq("componentName"), eq(new HashMap<>()),
                any(DoctorListSearchSupportDTO.class), eq(doctorItemList)))
                .thenReturn(CompletableFuture.completedFuture(false));

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_list_component_timeout", 0)).thenReturn(0);

        final DoctorListResultDTO result = doctorListServiceImplUnderTest.queryDoctorList(param);

        Assert.assertNotNull(result);
    }

    @Test
    public void testCommonQueryDoctorList() {

        final CommonQueryDoctorListParam param = new CommonQueryDoctorListParam();
        param.setPin("pin");
        param.setChannel(3);
        param.setPageIndex(1);
        param.setPageSize(10);
        param.setUseScene("mentalHealth");
        param.setDoctorIds(Arrays.asList(0L));
        param.setExtendInfo(new HashMap<>());

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(true);
        PowerMockito.when(mockGrayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(pageTouchstoneResult);

        PowerMockito.when(mockDuccUtil.hasUccConfigByValue(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);
        PowerMockito.when(mockDuccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("{\"sortByDoctorId\":0}");
        when(mockGetDoctorListInfoServiceMap.get("mentalHealth")).thenReturn(new GetDoctorListInfoService() {
            @Override
            public DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param) {
                return null;
            }
        });

        final DoctorListResultDTO result = doctorListServiceImplUnderTest.commonQueryDoctorList(param);

        Assert.assertNotNull(result);
    }

    @Test
    public void testQueryDoctorListFrame() {

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocIntro("docIntro");
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setPin("doctorPin");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        professionInfoClientDTO.setProfessionName("professionName");
        doctorInfoClientDTO.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfos = Arrays.asList(doctorInfoClientDTO);
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setLogId("logId");
        doctorListSearchSuppor.setNhpTraceLogid("nhpTraceLogid");
        doctorListSearchSuppor.setParamContext(new HashMap<>());
        final QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setPageIndex(0);
        queryDoctorListParam.setChannel(0);
        queryDoctorListParam.setLng(0.0);
        queryDoctorListParam.setLat(0.0);
        queryDoctorListParam.setSceneCode("sceneCode");
        queryDoctorListParam.setLocal(false);
        queryDoctorListParam.setTenantId("tenantId");
        queryDoctorListParam.setTenantIds(Arrays.asList("value"));
        final NumberRangeParamDTO numberRangeParamDTO = new NumberRangeParamDTO();
        numberRangeParamDTO.setMin(new BigDecimal("0.00"));
        numberRangeParamDTO.setMax(new BigDecimal("0.00"));
        queryDoctorListParam.setNumberRangeParams(new HashSet<>(Arrays.asList(numberRangeParamDTO)));
        queryDoctorListParam.setPvId("pvId");
        queryDoctorListParam.setLogId("logId");
        queryDoctorListParam.setUserPin("pin");
        doctorListSearchSuppor.setQueryDoctorListParam(queryDoctorListParam);

        final SortParam sortParam = new SortParam();
        sortParam.setSortColumName("colum");
        sortParam.setSortEnum(0);
        final List<SortParam> sortParamList = Arrays.asList(sortParam);

        final DoctorInfoClientDTO doctorInfoClientDTO1 = new DoctorInfoClientDTO();
        doctorInfoClientDTO1.setDocId(0L);
        doctorInfoClientDTO1.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO1.setDocName("docName");
        doctorInfoClientDTO1.setHospitalGrade(0);
        doctorInfoClientDTO1.setDocIntro("docIntro");
        doctorInfoClientDTO1.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO1.setIsFamous(0);
        doctorInfoClientDTO1.setDocTitle(0);
        doctorInfoClientDTO1.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO1.setDocTitleName("docTitleName");
        doctorInfoClientDTO1.setPin("doctorPin");
        doctorInfoClientDTO1.setIsFullRecommend(0);
        doctorInfoClientDTO1.setDoctorTagDTOMap(new HashMap<>());
        final ProfessionInfoClientDTO professionInfoClientDTO1 = new ProfessionInfoClientDTO();
        professionInfoClientDTO1.setProfessionType(0);
        professionInfoClientDTO1.setProfessionName("professionName");
        doctorInfoClientDTO1.setProfessionInfoList(Arrays.asList(professionInfoClientDTO1));
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO1 = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO1.setBusinessTypeId(0);
        doctorServiceInfoClientDTO1.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO1.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO1.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO1));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO1);

        final DoctorListClientParam doctorListClientParam = new DoctorListClientParam();
        doctorListClientParam.setDoctorIdSet(new HashSet<>(Arrays.asList(0L)));
        doctorListClientParam.setBaseTestDoctor(0);
        doctorListClientParam.setPageIndex(1);
        doctorListClientParam.setPageSize(10);
        final SortParam sortParam1 = new SortParam();
        sortParam1.setSortColumName("colum");
        sortParam1.setSortEnum(0);
        doctorListClientParam.setSortParamList(Arrays.asList(sortParam1));
        doctorListClientParam.setTenantId("tenantType");
        doctorListClientParam.setStatus(-1);
        when(mockDoctorSearchRpc.queryDoctorInfoByEsParam(doctorListClientParam)).thenReturn(doctorInfoClientDTOS);

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(0);
        professionInfoDTO.setProfessionName("professionName");
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        when(mockDoctorSearchAsyncService.doctorListComponentScheduling(eq("componentName"), eq(new HashMap<>()),
                any(DoctorListSearchSupportDTO.class), eq(doctorItemList))).thenReturn(CompletableFuture.completedFuture(false));

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_list_component_timeout", 0)).thenReturn(0);

        String config = "{\n" +
                "  \"floorShow\": [\n" +
                "    \"floor1\",\n" +
                "    \"floor2\",\n" +
                "    \"feedbackInfo\",\n" +
                "    \"floor4\",\n" +
                "    \"diseaseLabels\",\n" +
                "    \"doctorServiceInfo\",\n" +
                "    \"floor7\",\n" +
                "    \"doctorListTag\",\n" +
                "    \"doctorListOnline\",\n" +
                "    \"doctorLabel\",\n" +
                "    \"DoctorListVegaServiceShowNew\"\n" +
                "  ],\n" +
                "  \"floor1\": {\n" +
                "    \"marketingTags\": {\n" +
                "      \"10069\": {\n" +
                "        \"tagType\": 2,\n" +
                "        \"tagContent\": \"专科中心带头人\",\n" +
                "        \"tagSort\": 0\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"floor4\": {\n" +
                "    \"doctorGoodAtDesc\": \"擅长\"\n" +
                "  },\n" +
                "  \"diseaseLabels\": {\n" +
                "    \"dontShowDoctorId\": [],\n" +
                "    \"diseaseLabelsSize\": 3,\n" +
                "    \"numberUnit\": \"例\"\n" +
                "  },\n" +
                "  \"doctorServiceInfo\": {\n" +
                "    \"doctorServiceInfoConfig\": {\n" +
                "      \"3-0\": {\n" +
                "        \"serviceName\": \"电话\",\n" +
                "        \"sort\": 2\n" +
                "      },\n" +
                "      \"2-0\": {\n" +
                "        \"serviceName\": \"视频\",\n" +
                "        \"sort\": 3\n" +
                "      },\n" +
                "      \"1-0\": {\n" +
                "        \"serviceName\": \"图文\",\n" +
                "        \"sort\": 1\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"doctorListOnline\": {\n" +
                "    \"tagField\": \"doctorOnline\",\n" +
                "    \"tagType\": 1,\n" +
                "    \"tagContent\": \"在线\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"\",\n" +
                "    \"tagSort\": 0\n" +
                "  },\n" +
                "  \"doctorLabel\": {\n" +
                "    \"marketingLabelSize\": 3,\n" +
                "    \"excluedHospitals\": [\n" +
                "      \"15210153608\",\n" +
                "      \"16212022438\",\n" +
                "      \"16412385289\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"doctorListTag\": {\n" +
                "    \"firstTags\": [\n" +
                "      {\n" +
                "        \"tagField\": \"famousDoctor\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"名医\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 1\n" +
                "      },\n" +
                "      {\n" +
                "        \"tagField\": \"fullRecommendDoctor\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"力荐\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 2\n" +
                "      },\n" +
                "      {\n" +
                "        \"tagField\": \"10139\",\n" +
                "        \"tagType\": 4,\n" +
                "        \"tagContent\": \"自营医生\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 3\n" +
                "      },\n" +
                "      {\n" +
                "        \"tagField\": \"openRx\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"可处方\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 4\n" +
                "      },\n" +
                "      {\n" +
                "        \"tagField\": \"notOpenRx\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"不可处方\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 4\n" +
                "      }\n" +
                "    ],\n" +
                "    \"secondTags\": [\n" +
                "      {\n" +
                "        \"tagField\": \"hospitalGradeId\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"三甲\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 1\n" +
                "      },\n" +
                "      {\n" +
                "        \"tagField\": \"localDoctor\",\n" +
                "        \"tagType\": 1,\n" +
                "        \"tagContent\": \"本地\",\n" +
                "        \"tagUrl\": \"\",\n" +
                "        \"tagBackgroundUrl\": \"\",\n" +
                "        \"tagSort\": 2\n" +
                "      }\n" +
                "    ],\n" +
                "    \"exclueHospital\": [\n" +
                "      \"15210153608\",\n" +
                "      \"16212022438\",\n" +
                "      \"16412385289\"\n" +
                "    ]\n" +
                "  }\n" +
                "}";
        final List<DoctorListItemDTO> result = doctorListServiceImplUnderTest.queryDoctorListFrame(config, Arrays.asList(0L), doctorInfos, doctorListSearchSuppor, sortParamList);

        Assert.assertNotNull(result);
    }

    @Test
    public void testMultithreadExecuteComponent() {

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocIntro("docIntro");
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setPin("doctorPin");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        professionInfoClientDTO.setProfessionName("professionName");
        doctorInfoClientDTO.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoList = Arrays.asList(doctorInfoClientDTO);
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setLogId("logId");
        doctorListSearchSuppor.setNhpTraceLogid("nhpTraceLogid");
        doctorListSearchSuppor.setParamContext(new HashMap<>());
        final QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setPageIndex(0);
        queryDoctorListParam.setChannel(0);
        queryDoctorListParam.setLng(0.0);
        queryDoctorListParam.setLat(0.0);
        queryDoctorListParam.setSceneCode("sceneCode");
        queryDoctorListParam.setLocal(false);
        queryDoctorListParam.setTenantId("tenantId");
        queryDoctorListParam.setTenantIds(Arrays.asList("value"));
        final NumberRangeParamDTO numberRangeParamDTO = new NumberRangeParamDTO();
        numberRangeParamDTO.setMin(new BigDecimal("0.00"));
        numberRangeParamDTO.setMax(new BigDecimal("0.00"));
        queryDoctorListParam.setNumberRangeParams(new HashSet<>(Arrays.asList(numberRangeParamDTO)));
        queryDoctorListParam.setPvId("pvId");
        queryDoctorListParam.setLogId("logId");
        queryDoctorListParam.setUserPin("pin");
        doctorListSearchSuppor.setQueryDoctorListParam(queryDoctorListParam);

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(0);
        professionInfoDTO.setProfessionName("professionName");
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final DoctorListItemDTO doctorListItemDTO1 = new DoctorListItemDTO();
        doctorListItemDTO1.setDoctorId(0L);
        final Services services1 = new Services();
        services1.setJdPrice("jdPrice");
        services1.setCurrentPrice("currentPrice");
        doctorListItemDTO1.setServiceList(Arrays.asList(services1));
        final ProfessionInfoDTO professionInfoDTO1 = new ProfessionInfoDTO();
        professionInfoDTO1.setProfessionType(0);
        professionInfoDTO1.setProfessionName("professionName");
        doctorListItemDTO1.setProfessionInfoList(Arrays.asList(professionInfoDTO1));
        doctorListItemDTO1.setOperationalOpenRxStatus(0);
        doctorListItemDTO1.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorItemList1 = Arrays.asList(doctorListItemDTO1);
        when(mockDoctorSearchAsyncService.doctorListComponentScheduling(eq("componentName"), eq(new HashMap<>()),
                any(DoctorListSearchSupportDTO.class), eq(doctorItemList1)))
                .thenReturn(CompletableFuture.completedFuture(false));

        when(mockDuccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_list_component_timeout", 0)).thenReturn(0);

        doctorListServiceImplUnderTest.multithreadExecuteComponent(Arrays.asList("value"), doctorInfoList, doctorListSearchSuppor, doctorItemList);
        System.out.println("doctorItemList=>"+ JsonUtil.toJSONString(doctorInfoList));
        Assert.assertNotNull(doctorItemList);
    }

    @Test
    public void testBuildDoctorDetailInfoForDoctorList() {

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocIntro("docIntro");
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setPin("doctorPin");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final ProfessionInfoClientDTO professionInfoClientDTO = new ProfessionInfoClientDTO();
        professionInfoClientDTO.setProfessionType(0);
        professionInfoClientDTO.setProfessionName("professionName");
        doctorInfoClientDTO.setProfessionInfoList(Arrays.asList(professionInfoClientDTO));
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setBusinessTypeId(0);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoList = Arrays.asList(doctorInfoClientDTO);
        final Map<Long, DoctorDetailInfoDTO> expectedResult = new HashMap<>();

        final Map<Long, DoctorDetailInfoDTO> result = doctorListServiceImplUnderTest.buildDoctorDetailInfoForDoctorList(doctorInfoList);

        Assert.assertNotNull(result);
    }

    @Test
    public void testQueryBaseInfoByPins() {
        final DoctorBaseDTO dto = new DoctorBaseDTO();
        dto.setAffiliationBelongDesc("affiliationBelongDesc");
        dto.setHospitalGradeName("hospitalGradeName");
        dto.setSexId(0);
        dto.setDocId(0L);
        dto.setDocHeadPic("docHeadPic");
        final List<DoctorBaseDTO> doctorBaseDTOS = Arrays.asList(dto);
        when(mockDoctorSearchRpc.queryBaseInfoByPins(Arrays.asList("value"))).thenReturn(doctorBaseDTOS);

        final List<DoctorBaseDTO> result = doctorListServiceImplUnderTest.queryBaseInfoByPins(Arrays.asList("value"));

        Assert.assertNotNull(result);

    }

    @Test
    public void testSortDoctorList() {

        final Map paramMap = new HashMap<>();
        paramMap.put("beneficialId", "1231");
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(0);
        professionInfoDTO.setProfessionName("professionName");
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorListItemDTOS = Arrays.asList(doctorListItemDTO);

        final UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setBeneficialId(0L);
        userBeneficialDTO.setBeneficialName("beneficialName");
        userBeneficialDTO.setAdvantageDescriptions(Arrays.asList("value"));
        userBeneficialDTO.setTotalCount(0);
        userBeneficialDTO.setBeneficialAttribute(0);
        when(mockUserAccountForAppExportServiceRpc.queryBeneficial("pin", 0L)).thenReturn(userBeneficialDTO);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_sort_rule", "")).thenReturn("result");

        final List<DoctorListItemDTO> result = doctorListServiceImplUnderTest.sortDoctorList(paramMap, Arrays.asList(0L), "pin", doctorListItemDTOS);

        Assert.assertNotNull(result);
    }
}
