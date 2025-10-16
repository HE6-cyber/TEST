package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorSearchAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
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

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RecommendDoctorServiceImplTest {

    @Mock
    private DoctorSearchRpc mockDoctorSearchRpc;
    @Mock
    private ApplicationContextHelper mockApplicationContextHelper;
    @Mock
    private DoctorSearchAsyncService mockDoctorSearchAsyncService;
    @Mock
    private GrayscaleService mockGrayscaleService;
    @Mock
    private DoctorListService mockDoctorListService;

    @InjectMocks
    private RecommendDoctorServiceImpl recommendDoctorServiceImplUnderTest;

    @Test
    public void testBuildRecommendDoctorInfoList() {

        final Map param = new HashMap<>();
        param.put("pin", "zzz");
        param.put("lat", 233.2131);
        param.put("lon", 2312.3423);

        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        PowerMockito.when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Mockito.any(), Mockito.any())).thenReturn(doctorInfoClientDTOS);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        PowerMockito.when(mockGrayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(pageTouchstoneResult);

        PowerMockito.when(mockApplicationContextHelper.getDoctorModules()).thenReturn(Arrays.asList("value"));

        PowerMockito.when(mockDoctorSearchAsyncService.doctorListComponentScheduling(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(CompletableFuture.completedFuture(false));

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
        final List<DoctorListItemDTO> result = recommendDoctorServiceImplUnderTest.buildRecommendDoctorInfoList(config, Arrays.asList(314612183987L), param);
        System.out.println("result=>"+ JsonUtil.toJSONString(result));

    }

    @Test
    public void testBuildRecommendDoctorInfoList_DoctorSearchRpcReturnsNoItems() {
        // Setup
        final Map param = new HashMap<>();
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code"))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<DoctorListItemDTO> result = recommendDoctorServiceImplUnderTest.buildRecommendDoctorInfoList(
                "config", Arrays.asList(0L), param);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testBuildRecommendDoctorInfoList_ApplicationContextHelperReturnsNoItems() {
        // Setup
        final Map param = new HashMap<>();

        // Configure DoctorSearchRpc.queryDoctorInfoByIdList(...).
        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code")).thenReturn(doctorInfoClientDTOS);

        // Configure GrayscaleService.pageTouchstone(...).
        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        when(mockGrayscaleService.pageTouchstone("pin", "doctorListFrameAB", new HashMap<>(), false))
                .thenReturn(pageTouchstoneResult);

        when(mockApplicationContextHelper.getDoctorModules()).thenReturn(Collections.emptyList());

        // Configure DoctorSearchAsyncService.doctorListSearchScheduling(...).
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorListItemDtos = Arrays.asList(doctorListItemDTO);

        // Run the test
        final List<DoctorListItemDTO> result = recommendDoctorServiceImplUnderTest.buildRecommendDoctorInfoList(
                "config", Arrays.asList(0L), param);

        // Verify the results
    }

    @Test
    public void testBuildRecommendDoctorInfoList_DoctorSearchAsyncServiceReturnsFailure() {
        // Setup
        final Map param = new HashMap<>();

        // Configure DoctorSearchRpc.queryDoctorInfoByIdList(...).
        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalGrade(0);
        doctorInfoClientDTO.setDocGoodAt("docGoodAt");
        doctorInfoClientDTO.setIsFamous(0);
        doctorInfoClientDTO.setDocTitle(0);
        doctorInfoClientDTO.setOperationalOpenRxStatus(0);
        doctorInfoClientDTO.setDocTitleName("docTitleName");
        doctorInfoClientDTO.setIsFullRecommend(0);
        doctorInfoClientDTO.setDoctorTagDTOMap(new HashMap<>());
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setCurrentPrice(new BigDecimal("0.00"));
        doctorInfoClientDTO.setDoctorServiceInfoList(Arrays.asList(doctorServiceInfoClientDTO));
        final List<DoctorInfoClientDTO> doctorInfoClientDTOS = Arrays.asList(doctorInfoClientDTO);
        when(mockDoctorSearchRpc.queryDoctorInfoByIdList(Arrays.asList(0L), "code")).thenReturn(doctorInfoClientDTOS);

        // Configure GrayscaleService.pageTouchstone(...).
        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        when(mockGrayscaleService.pageTouchstone("pin", "doctorListFrameAB", new HashMap<>(), false))
                .thenReturn(pageTouchstoneResult);

        when(mockApplicationContextHelper.getDoctorModules()).thenReturn(Arrays.asList("value"));

        // Configure DoctorSearchAsyncService.doctorListSearchScheduling(...).
        final CompletableFuture<Boolean> future = new CompletableFuture<>();
        future.completeExceptionally(new Exception("message"));
        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorListItemDtos = Arrays.asList(doctorListItemDTO);

        // Run the test
        final List<DoctorListItemDTO> result = recommendDoctorServiceImplUnderTest.buildRecommendDoctorInfoList(
                "config", Arrays.asList(0L), param);

        // Verify the results
    }
}
