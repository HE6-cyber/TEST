package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorRecommendResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorSearchAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class JdDoctorRecommendServiceImplTest {

    @Mock
    private NethpAICenterRpc mockNethpAICenterRpc;
    @Mock
    private DoctorInfoSearchExportClient mockDoctorInfoSearchExportClient;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private ApplicationContextHelper mockApplicationContextHelper;
    @Mock
    private DoctorSearchAsyncService mockDoctorSearchAsyncService;
    @Mock
    private HospitalInfoSearchExportClient mockHospitalInfoSearchExportClient;
    @Mock
    private JimRedisService mockJimRedisService;
    @Mock
    private GrayscaleService mockGrayscaleService;
    @Mock
    private DoctorListService mockDoctorListService;

    @InjectMocks
    private JdDoctorRecommendServiceImpl jdDoctorRecommendServiceImplUnderTest;

    @Test
    public void testQueryJdDoctorRecommendList() {
        String mapString = "{\n" +
                "    \"referer\": \"https://m.healthjd.com/\",\n" +
                "    \"agent\": \"Mozilla/5.0 (Linux; Android 12; HarmonyOS; ELS-AN00; HMSCore 6.11.0.332) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/99.0.4844.88 HuaweiBrowser/14.0.0.322 Mobile Safari/537.36\",\n" +
                "    \"X-WAAP\": \"level=0;\",\n" +
                "    \"cookie\": \"__jda=98075014.1690851429190524489950.1690851429.1690851429.1690851429.1; __jdb=98075014.1.1690851429190524489950|1.1690851429; __jdv=98075014%7Cm.jd.com%7C-%7Creferral%7C-%7C1690851429192; __jdc=98075014; mba_muid=1690851429190524489950; loginWQBiz=nethp-diag; 3AB9D23F7A4B3CSS=jdd03R2WAOK7WLIDRLHVJ6I7R2SB3OML5QV2NDGWPJ6N6PEJ2QJDL3OZ2EOL7KZREBEYW2WGGHOWM3WHWZZBYJ75NU34ZYQAAAAMJV2MU2HYAAAAADF46C3MLJQIBAUX; 3AB9D23F7A4B3C9B=R2WAOK7WLIDRLHVJ6I7R2SB3OML5QV2NDGWPJ6N6PEJ2QJDL3OZ2EOL7KZREBEYW2WGGHOWM3WHWZZBYJ75NU34ZYQ; _gia_d=1; mba_sid=16908514292008873065704058631.2\",\n" +
                "    \"ip\": \"223.104.132.20\",\n" +
                "    \"gfid\": \"NHPFCore_queryJdDoctorRecommendList\",\n" +
                "    \"clientVersion\": \"\",\n" +
                "    \"body\": \"{\\\"tenantId\\\":\\\"JD8888\\\",\\\"sceneCode\\\":\\\"jdDoctor\\\",\\\"departId\\\":\\\"33\\\",\\\"recommendCount\\\":50}\",\n" +
                "    \"wsm\": \"0\",\n" +
                "    \"functionId\": \"NHPFCore_queryJdDoctorRecommendList\",\n" +
                "    \"port\": \"44285\",\n" +
                "    \"appid\": \"jd_nethp_patient_h5\",\n" +
                "    \"clusterName\": \"api.m.jd.com\",\n" +
                "    \"alias\": \"yanfa03_online\",\n" +
                "    \"client\": \"\",\n" +
                "    \"X-API-Request-Id\": \"10193032304-110649-1690851431907\",\n" +
                "    \"location\": \"中国_湖南_*_移动\"\n" +
                "}";

        final Map map = JsonUtil.parseObject(mapString, Map.class);
        final DoctorRecommendRankDTO doctorRecommendRankDTO = new DoctorRecommendRankDTO();
        doctorRecommendRankDTO.setScheduleOnline(0);
        doctorRecommendRankDTO.setLbsLevel("lbsLevel");
        doctorRecommendRankDTO.setDoctorId("doctorId");
        doctorRecommendRankDTO.setDoctorPin("doctorPin");
        doctorRecommendRankDTO.setOnline("online");
        final List<DoctorRecommendRankDTO> recommendRankDTOS = Arrays.asList(doctorRecommendRankDTO);
        when(mockNethpAICenterRpc.doctorRecommend("sceneCode", new HashMap<>())).thenReturn(recommendRankDTOS);

        when(mockJimRedisService.get("key")).thenReturn("result");

        final JsfResult<List<DoctorInfoClientDTO>> result1 = new JsfResult<>();
        result1.setCode("code");
        final DoctorInfoClientDTO doctorInfoClientDTO = new DoctorInfoClientDTO();
        doctorInfoClientDTO.setDocId(0L);
        doctorInfoClientDTO.setDocHeadPic("docHeadPic");
        doctorInfoClientDTO.setDocName("docName");
        doctorInfoClientDTO.setHospitalId(0L);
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
        doctorInfoClientDTO.setExtAttr("extAttr");
        result1.setData(Arrays.asList(doctorInfoClientDTO));
        final DoctorBatchClientParam doctorBatchClientParam = new DoctorBatchClientParam();
        doctorBatchClientParam.setTenantId("tenantId");
        doctorBatchClientParam.setDoctorPinSet(new HashSet<>(Arrays.asList("value")));
        doctorBatchClientParam.setDoctorIdSet(new HashSet<>(Arrays.asList(0L)));
        doctorBatchClientParam.setBusinessMode("businessMode");
        doctorBatchClientParam.setSearchSkuService(false);
        when(mockDoctorInfoSearchExportClient.queryDoctorInfoByIdList(eq(doctorBatchClientParam), any(NhpClientInfo.class))).thenReturn(result1);

        final JsfResult<Pagination<HospitalDetailInfoClientDTO>> paginationJsfResult = new JsfResult<>();
        paginationJsfResult.setCode("code");
        paginationJsfResult.setMsg("msg");
        paginationJsfResult.setData(new Pagination<>(0, 0));
        final HospitalInfoListQueryClientParam hospitalInfoListQueryClientParam = new HospitalInfoListQueryClientParam();
        hospitalInfoListQueryClientParam.setSearchType(0);
        hospitalInfoListQueryClientParam.setHospitalIdSet(new HashSet<>(Arrays.asList(0L)));
        hospitalInfoListQueryClientParam.setHospitalName("hospitalName");
        hospitalInfoListQueryClientParam.setPageIndex(0);
        hospitalInfoListQueryClientParam.setPageSize(0);
        when(mockHospitalInfoSearchExportClient.queryHospitalInfoListFromEs(eq(hospitalInfoListQueryClientParam), any(NhpClientInfo.class))).thenReturn(paginationJsfResult);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        when(mockGrayscaleService.pageTouchstone("pin", "doctorListFrameAB", new HashMap<>(), false)).thenReturn(pageTouchstoneResult);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_list", "")).thenReturn("result");
        when(mockApplicationContextHelper.getDoctorModules()).thenReturn(Arrays.asList("value"));

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final HospitalInfoDTO hospitalInfo = new HospitalInfoDTO();
        hospitalInfo.setHospitalTurnOutUrl("hospitalTurnOutUrl");
        hospitalInfo.setHospitalId(0L);
        doctorListItemDTO.setHospitalInfo(hospitalInfo);
        final Services services = new Services();
        services.setJdPrice("jdPrice");
        services.setCurrentPrice("currentPrice");
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        doctorListItemDTO.setExtendInfo(new HashMap<>());
        final List<DoctorListItemDTO> doctorListItemDtos = Arrays.asList(doctorListItemDTO);

        final List<DoctorRecommendResultDTO> result = jdDoctorRecommendServiceImplUnderTest.queryJdDoctorRecommendList(map);
        System.out.println("result->"+JsonUtil.toJSONString(result));
    }

}
