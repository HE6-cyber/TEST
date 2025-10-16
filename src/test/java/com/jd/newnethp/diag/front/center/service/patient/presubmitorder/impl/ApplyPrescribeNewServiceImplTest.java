package com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl.AfterPreDiagorderServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CheckDoctorOpenServiceDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto.ProcessResult;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.impl.RxCenterDoctorExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl.PatientInfoExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.impl.UserPrivacyExportRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.impl.DiagInfoQueryExportRpcImpl;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.context.annotation.Bean;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.stream.Collectors;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ApplyPrescribeNewServiceImpl.class})
@PowerMockIgnore("javax.management.*")
public class ApplyPrescribeNewServiceImplTest {

    @InjectMocks
    private ApplyPrescribeNewServiceImpl applyPrescribeNewService;

    @InjectMocks
    private AfterPreDiagorderServiceImpl afterPreDiagorderService;
    @Mock
    private RxCenterDoctorExportServiceRpcImpl rxCenterDoctorExportServiceRpc;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DiagInfoQueryExportRpcImpl diagInfoQueryExportRpc;
    @Mock
    private PatientInfoExportServiceRpcImpl patientInfoExportServiceRpc;
    @Mock
    private UserPrivacyExportRpcImpl userPrivacyExportRpc;
    @Mock
    private DoctorPatientExportRpc doctorPatientExportRpc;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @Mock
    private DoctorBaseInfoServiceImpl doctorBaseInfoService;


    @Test
    public void testShowApplyPrescribeServiceInfo () {
        DoctorInfoClientDTO doctorInfoDTO = new DoctorInfoClientDTO();
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTOS = new ArrayList<>();
        DoctorServiceInfoClientDTO dto = new DoctorServiceInfoClientDTO();
        dto.setSceneCode("applyPrescribe");
        dto.setOnSellStatus(8);
        doctorServiceInfoClientDTOS.add(dto);
        doctorInfoDTO.setDoctorServiceInfoList(doctorServiceInfoClientDTOS);
        List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDTO.getDoctorServiceInfoList().stream()
                .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode())
                        && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus()))).collect(Collectors.toList());
        Assert.assertNotNull(filterResult);
    }

    @Test
    public void testJudgePrescriptionClinicShow () {
        PowerMockito.when(doctorPatientExportRpc.queryDiagAfterOrder(Mockito.any(), Mockito.any())).thenReturn(this.queryDiagAfterOrderResult());
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByDocId(Mockito.any())).thenReturn(this.queryDoctorInfoByDocId());
        Boolean result = afterPreDiagorderService.judgePrescriptionClinicShow("test_pin", 277711331880L);
        Assert.assertTrue(result);
    }

    private DoctorInfoDetailClientDTO queryDoctorInfoByDocId() {
        String s = "{\n" +
                "    \"affiliationBelong\":3,\n" +
                "    \"affiliationBelongName\":\"京东互医\",\n" +
                "    \"affiliationList\":[\n" +
                "        {\n" +
                "            \"affiliation\":3,\n" +
                "            \"affiliationName\":\"京东互医\",\n" +
                "            \"id\":1419707\n" +
                "        }\n" +
                "    ],\n" +
                "    \"affiliationSource\":3,\n" +
                "    \"canOpenRx\":1,\n" +
                "    \"canOpenTcmRx\":0,\n" +
                "    \"city\":\"通州区\",\n" +
                "    \"cityId\":2809,\n" +
                "    \"createdTime\":1674032711000,\n" +
                "    \"departmentId\":85,\n" +
                "    \"departmentName\":\"全科\",\n" +
                "    \"docIdCode\":\"765434\",\n" +
                "    \"doctorGoodAt\":\"测试\",\n" +
                "    \"doctorHeadPic\":\"jfs/t1/93060/7/32994/33363/63c75de2F4ca6e3c5/9d28d340e0491395.jpg\",\n" +
                "    \"doctorId\":357413253793,\n" +
                "    \"doctorIntro\":\"测试\",\n" +
                "    \"doctorName\":\"测试xuxin8\",\n" +
                "    \"doctorPin\":\"jd_44e6c5694c6e1\",\n" +
                "    \"doctorServiceInfoClientDTO\":[\n" +
                "        {\n" +
                "            \"businessTypeId\":1,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032712000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupId\":1011,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100052261965,\n" +
                "            \"skuImg\":\"jfs/t1/62183/23/23697/49978/63c7b648F7869aec5/cb2c589673d6226b.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":3,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032712000,\n" +
                "            \"currentPrice\":3,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":3,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":3,\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupId\":1012,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100052261967,\n" +
                "            \"skuImg\":\"jfs/t1/64779/30/23844/49978/63c7b648F760066a8/f624da11b23e6eb2.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":0,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032713000,\n" +
                "            \"currentPrice\":9,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":9,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":9,\n" +
                "            \"originProductId\":\"358513600282\",\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupDescClientDTO\":{\n" +
                "                \"descDetailList\":[\n" +
                "                    \"医生接诊后48小时内可不限次交流\",\n" +
                "                    \"医生未回复退款\"\n" +
                "                ],\n" +
                "                \"serviceGroupId\":1,\n" +
                "                \"title\":\"通过文字、图片与医生线上进行沟通\"\n" +
                "            },\n" +
                "            \"serviceGroupId\":1,\n" +
                "            \"serviceLength\":172800,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100042655822,\n" +
                "            \"skuImg\":\"jfs/t1/9281/6/21717/49978/63c7b649F43bb078e/0f8630b129354fb5.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":0,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032713000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"sceneCode\":\"physicalReportBasic\",\n" +
                "            \"sceneCodeName\":\"报告解读\",\n" +
                "            \"serviceGroupId\":1013,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100042655800,\n" +
                "            \"skuImg\":\"jfs/t1/146718/9/33692/49978/63c7b649F5c74728e/e6414b988c607ee2.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":0,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032714000,\n" +
                "            \"currentPrice\":9,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":9,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":9,\n" +
                "            \"sceneCode\":\"examineMinutely\",\n" +
                "            \"sceneCodeName\":\"图文追问\",\n" +
                "            \"serviceGroupId\":1010,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100042655824,\n" +
                "            \"skuImg\":\"jfs/t1/57738/35/17645/49978/63c7b649Fbeaf743e/7e1fc3dbd1d865bf.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":0,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032714000,\n" +
                "            \"currentPrice\":9,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":9,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":9,\n" +
                "            \"sceneCode\":\"diagFurtherConsult\",\n" +
                "            \"sceneCodeName\":\"\",\n" +
                "            \"serviceGroupId\":1043,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100042655818,\n" +
                "            \"skuImg\":\"jfs/t1/121252/25/30068/49978/63c7b64aF923af45f/a2917b9f0b2a0383.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":4,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032898000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupId\":1015,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100052262043,\n" +
                "            \"skuImg\":\"jfs/t1/193485/16/31393/49978/63c7b702Fc02fc9cd/1c2c2c44d65c2698.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":5,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032899000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupId\":1016,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100052262027,\n" +
                "            \"skuImg\":\"jfs/t1/152760/29/29939/49978/63c7b703F1827f0ec/e426af27a8abe7d5.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":7,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674032899000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"serviceGroupId\":1017,\n" +
                "            \"serviceType\":1,\n" +
                "            \"serviceTypeId\":1,\n" +
                "            \"serviceTypeName\":\"图文问诊\",\n" +
                "            \"skuId\":100042655918,\n" +
                "            \"skuImg\":\"jfs/t1/76212/28/24313/49978/63c7b703Fcabf3039/933a9a345d16c2c4.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":23,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1674033033000,\n" +
                "            \"currentPrice\":1,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"extAttr\":\"{}\",\n" +
                "            \"jdPrice\":1,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":1,\n" +
                "            \"sceneCode\":\"surveyPlan01\",\n" +
                "            \"sceneCodeName\":\"\",\n" +
                "            \"serviceGroupId\":4001,\n" +
                "            \"serviceLength\":0,\n" +
                "            \"serviceType\":4,\n" +
                "            \"serviceTypeId\":4,\n" +
                "            \"serviceTypeName\":\"挂号\",\n" +
                "            \"skuId\":100052262031,\n" +
                "            \"skuImg\":\"jfs/t1/169378/1/34311/49978/63c7b789Fc8435ab6/b63ac01310d9e0f8.png\",\n" +
                "            \"skuName\":\"遗传性血管性水肿患者随访计划\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"businessTypeId\":19,\n" +
                "            \"canOpenRx\":true,\n" +
                "            \"created\":1675416689000,\n" +
                "            \"currentPrice\":0,\n" +
                "            \"doctorId\":357413253793,\n" +
                "            \"jdPrice\":0,\n" +
                "            \"onSellStatus\":8,\n" +
                "            \"originDocId\":\"291412862184\",\n" +
                "            \"originPrice\":0,\n" +
                "            \"originProductId\":\"359013613927\",\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sceneCodeName\":\"基本场景\",\n" +
                "            \"schedule\":1,\n" +
                "            \"serviceGroupDescClientDTO\":{\n" +
                "                \"descDetailList\":[\n" +
                "                    \"门诊加号是医生在正常门诊之后加班接诊的号源\",\n" +
                "                    \"仅免预约费，挂号费以医院收费为准\"\n" +
                "                ],\n" +
                "                \"serviceGroupId\":1005,\n" +
                "                \"title\":\"医生线下门诊加号\"\n" +
                "            },\n" +
                "            \"serviceGroupId\":1005,\n" +
                "            \"serviceType\":4,\n" +
                "            \"serviceTypeId\":4,\n" +
                "            \"serviceTypeName\":\"挂号\",\n" +
                "            \"skuId\":100043120704,\n" +
                "            \"skuImg\":\"jfs/t1/79651/13/23465/49978/63dcd471Faaa4921a/caf55f6f4e13314c.png\",\n" +
                "            \"skuName\":\"测试xuxin8 全科 主治医师 京东互联网医院\",\n" +
                "            \"sourceId\":1,\n" +
                "            \"sourceName\":\"京东\",\n" +
                "            \"tenantId\":\"JD8888\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"doctorSexId\":2,\n" +
                "    \"doctorTitleId\":3,\n" +
                "    \"doctorTitleName\":\"主治医师\",\n" +
                "    \"doctorType\":1,\n" +
                "    \"famous\":false,\n" +
                "    \"fastRx\":true,\n" +
                "    \"fullRecommend\":0,\n" +
                "    \"hospitalGradeId\":1,\n" +
                "    \"hospitalGradeName\":\"一级医院\",\n" +
                "    \"hospitalId\":16512475638,\n" +
                "    \"hospitalName\":\"京东互联网医院\",\n" +
                "    \"isFreeClinic\":0,\n" +
                "    \"isFullRecommend\":0,\n" +
                "    \"isOverload\":0,\n" +
                "    \"jobType\":1,\n" +
                "    \"operationalOpenRxStatus\":1,\n" +
                "    \"orgUnit\":\"750\",\n" +
                "    \"patientEvaluationRate\":1,\n" +
                "    \"practiceCode\":\"765434\",\n" +
                "    \"practiceTime\":1673971200000,\n" +
                "    \"practiceUrl\":\"jfs/t1/16750/23/16480/34988/63c75e09F1f51cf83/64c0925efa40ac4e.jpg\",\n" +
                "    \"professionInfoList\":[\n" +
                "        {\n" +
                "            \"professionName\":\"医生\",\n" +
                "            \"professionType\":1\n" +
                "        }\n" +
                "    ],\n" +
                "    \"province\":\"北京\",\n" +
                "    \"provinceId\":1,\n" +
                "    \"qualificationsCode\":\"34*6876\",\n" +
                "    \"qualificationsTime\":1673971200000,\n" +
                "    \"receivePatientNum\":1,\n" +
                "    \"riskDoctor\":0,\n" +
                "    \"secondDepartId\":7300230,\n" +
                "    \"secondDepartName\":\"全科\",\n" +
                "    \"status\":1,\n" +
                "    \"tenantId\":\"JD8888\",\n" +
                "    \"testFlag\":1,\n" +
                "    \"visibleStatus\":1\n" +
                "}";
        return JsonUtil.parseObject(s, DoctorInfoDetailClientDTO.class);
    }

    private List<Map<String, Object>> queryDiagAfterOrderResult() {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Object> mm = new HashMap<>();
        mm.put("businessIdentification", "0000000000");
        mm.put("diagLimitTimes", "43200");
        mm.put("diseaseDesc", "焦虑症");
        result.add(mm);
        return result;
    }

    @Test
    public void testGetAfterDiagPatientInfoNew () {
        PowerMockito.when(rxCenterDoctorExportServiceRpc.findRxInfoByRxId(Mockito.any())).thenReturn(this.getRxInfo());
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(), Mockito.any())).thenReturn(true);
        PowerMockito.when(diagInfoQueryExportRpc.queryNethpDiagInfoList(Mockito.any())).thenReturn(this.getDiagListPagination());
        PowerMockito.when(patientInfoExportServiceRpc.queryPatientInfo(Mockito.any())).thenReturn(this.getPatientInfo());
        PowerMockito.when(userPrivacyExportRpc.getUserPrivacy(Mockito.any())).thenReturn(false);
        PowerMockito.when(doctorBaseInfoService.checkDoctorOpenService(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getCheckDoctorOpenServiceDTO());
        PatientInfoDetailDTO patientInfoDetailNew = afterPreDiagorderService.queryAfterDiagPatientInfo(277711331880L, "jd_bZnyMpvUBYbq", "JD8888", null, 1231231123L);
        PatientInfoDetailDTO patientInfoDetailOld = afterPreDiagorderService.getAfterDiagPatientInfoOld(277711331880L, "jd_bZnyMpvUBYbq", "JD8888", null);
        System.out.println("patientInfoDetailNew+"+JsonUtil.toJSONString(patientInfoDetailNew));
        System.out.println("patientInfoDetailOld+"+JsonUtil.toJSONString(patientInfoDetailOld));
        Assert.assertEquals(patientInfoDetailNew, patientInfoDetailOld);
    }

    @Test
    public void testGetAfterDiagPatientInfo () {
        PowerMockito.when(rxCenterDoctorExportServiceRpc.findRxInfoByRxId(Mockito.any())).thenReturn(this.getRxInfo());
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(), Mockito.any())).thenReturn(true);
        PowerMockito.when(diagInfoQueryExportRpc.queryNethpDiagInfoList(Mockito.any())).thenReturn(this.getDiagListPagination());
        PowerMockito.when(patientInfoExportServiceRpc.queryPatientInfo(Mockito.any())).thenReturn(this.getPatientInfo());
        PowerMockito.when(userPrivacyExportRpc.getUserPrivacy(Mockito.any())).thenReturn(false);
        PowerMockito.when(doctorBaseInfoService.checkDoctorOpenService(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getCheckDoctorOpenServiceDTO());
        PatientInfoDetailDTO patientInfoDetail = afterPreDiagorderService.getAfterDiagPatientInfoOld(277711331880L, "jd_bZnyMpvUBYbq", "JD8888", null);
        Assert.assertNotNull("医生id为空", patientInfoDetail.getDoctorId());
    }

    @Test
    public void testPreSubmitOrderProcess() throws Exception {
        DiagOrderParam diagOrderParam = new DiagOrderParam();
        JSONObject paramExtendData = new JSONObject();
        paramExtendData.put("diagnosisDiseaseNames", "[\"感冒\",\"发热\"]");
        paramExtendData.put("diagnosisTime", "2035年11月11日");
        paramExtendData.put("diagnosisHospitalName", "北京故宫医院");
        paramExtendData.put("drugSkuInfos", "[{\"drugName\":\"感康\",\"num\":2},{\"drugName\":\"伤寒片\",\"num\":5}]");
        paramExtendData.put("symptomInfo", "感冒");
        diagOrderParam.setParamExtendData(paramExtendData.toJSONString());
        ApplyPrescribeNewServiceImpl applyPrescribeNewService1 = PowerMockito.spy(applyPrescribeNewService);
        PowerMockito.when(applyPrescribeNewService1, "checkParam", diagOrderParam).thenReturn(JsonUtil.parseObject(diagOrderParam.getParamExtendData()));
        PowerMockito.when(applyPrescribeNewService1, "buildDiseaseDesc", JsonUtil.parseObject(diagOrderParam.getParamExtendData())).thenReturn("2035年11月11日于北京故宫医院线下确诊为感冒,发热");
        PowerMockito.when(applyPrescribeNewService1, "buildBusinessExtend", "2035年11月11日于北京故宫医院线下确诊为感冒,发热", JsonUtil.parseObject(diagOrderParam.getParamExtendData())).thenReturn(JsonUtil.parseObject("{\"drugSkuInfos\":\"[{\\\"drugName\\\":\\\"感康\\\",\\\"num\\\":2},{\\\"drugName\\\":\\\"伤寒片\\\",\\\"num\\\":5}]\",\"symptomInfo\":\"感冒\",\"diagCardInfo\":[{\"text\":\"2035年11月11日于北京故宫医院线下确诊为感冒,发热\",\"title\":\"疾病描述\"},{\"text\":\"感康*2、伤寒片*5\",\"title\":\"续方药品\"}]}\n"));
        ProcessResult processResult = applyPrescribeNewService1.preSubmitOrderProcess(diagOrderParam);
        Assert.assertTrue(processResult.isResult());
    }


    @Test
    public void testCheckParamError() {
        DiagOrderParam diagOrderParam = new DiagOrderParam();
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "checkParam");
        try {
            Object object = method.invoke(applyPrescribeNewService, diagOrderParam);
        } catch (Exception e) {
            Assert.assertTrue("校验失败！", e.getCause().getMessage().contains("请求参数有误"));
        }
    }

    @Test
    public void testCheckParamSuccess() {
        DiagOrderParam diagOrderParam = new DiagOrderParam();
        String paramExtendData = "{\"diagnosisTime\":\"2022年\",\"diagnosisHospitalName\":\"北京医院\",\"diagnosisDiseaseNames\":\"感冒\"}";
        diagOrderParam.setParamExtendData(paramExtendData);
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "checkParam");
        try {
            JSONObject jsonObject = (JSONObject) method.invoke(applyPrescribeNewService, diagOrderParam);
            System.out.println(jsonObject);
            Assert.assertNotNull(jsonObject);
        } catch (Exception e) {
            Assert.assertFalse("校验失败！", e.getCause().getMessage().contains("请求参数有误"));
        }
    }

    /**
     * 入参强校验应该不会发生空指针情况
     */
    @Test
    public void testBuildDiseaseDescNollPointer() {
        JSONObject paramExtendData = new JSONObject();
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "buildDiseaseDesc");
        try {
            Object object = method.invoke(applyPrescribeNewService, paramExtendData);
            Assert.assertNotNull(object);
        } catch (Exception e) {
            Assert.assertEquals("构建疾病描述失败", "java.lang.NullPointerException", e.getCause().toString());
        }
    }

    /**
     * 构建疾病描述，关注打印文本信息
     */
    @Test
    public void testBuildDiseaseDescSucess() {
        JSONObject paramExtendData = new JSONObject();
        paramExtendData.put("diagnosisDiseaseNames", "[\"感冒\",\"发热\"]");
        paramExtendData.put("diagnosisTime", "2035年11月11日");
        paramExtendData.put("diagnosisHospitalName", "北京故宫医院");
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "buildDiseaseDesc");
        try {
            Object object = method.invoke(applyPrescribeNewService, paramExtendData);
            Assert.assertEquals(JSON.toJSONString(object),"\"2035年11月11日于北京故宫医院线下确诊为感冒,发热\"");
        } catch (Exception e) {
            Assert.assertNotEquals("构建疾病描述失败", "java.lang.NullPointerException", e.getCause().toString());
        }
    }

    /**
     * 构建提单扩展信息
     * 返回结构：
     * {
     *     "drugSkuInfos":"[{\"drugName\":\"感康\",\"num\":2},{\"drugName\":\"伤寒片\",\"num\":5}]",
     *     "symptomInfo":"感冒",
     *     "diagCardInfo":[
     *         {
     *             "text":"2035年11月11日于北京故宫医院线下确诊为感冒,发热",
     *             "title":"疾病描述"
     *         },
     *         {
     *             "text":"感康*2、伤寒片*5",
     *             "title":"续方药品"
     *         }
     *     ]
     * }
     */
    @Test
    public void testBuildBusinessExtendSucess() {
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "buildBusinessExtend");
        String diseaseDesc = "2035年11月11日于北京故宫医院线下确诊为感冒,发热";
        JSONObject paramExtendData = new JSONObject();
        paramExtendData.put("drugSkuInfos", "[{\"drugName\":\"感康\",\"num\":2},{\"drugName\":\"伤寒片\",\"num\":5}]");
        paramExtendData.put("symptomInfo", "感冒");
        try {
            Object object = method.invoke(applyPrescribeNewService, diseaseDesc, paramExtendData);
            System.out.println(JSON.toJSONString(object));
        } catch (Exception e) {
            Assert.assertNotEquals("构建扩展信息失败", "java.lang.NullPointerException", e.getCause().toString());
        }
    }

    @Test
    public void testBuildBusinessExtendMiss() {
        Method method = PowerMockito.method(ApplyPrescribeNewServiceImpl.class, "buildBusinessExtend");
        String diseaseDesc = null;
        JSONObject paramExtendData = null;
        try {
            Object object = method.invoke(applyPrescribeNewService, diseaseDesc, paramExtendData);
            System.out.println(JSON.toJSONString(object));
        } catch (Exception e) {
            Assert.assertEquals("构建扩展信息失败", "java.lang.NullPointerException", e.getCause().toString());
        }
    }

    public static void main(String[] args) throws NoSuchAlgorithmException, NoSuchProviderException, InvalidKeyException, SignatureException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("DSA");
        KeyPair keys = keyPairGenerator.generateKeyPair();
        PublicKey publicKey = keys.getPublic();
        System.out.printf("pub:"+ Base64.getEncoder().encodeToString(publicKey.getEncoded()));
        PrivateKey privateKey = keys.getPrivate();
        System.out.println("\n");
        System.out.println("priv:"+Base64.getEncoder().encodeToString(privateKey.getEncoded()));
        Signature sig = Signature.getInstance("SHA256withDSA", "SUN");
        sig.initSign(privateKey);
        String clearText = "SQT1-AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA\n" +
                "SQT1-AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA\n" +
                "SQT1-AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA\n";
        sig.update(clearText.getBytes(StandardCharsets.UTF_8));
        byte[] signature = sig.sign();
        System.out.println("sign:"+Base64.getEncoder().encodeToString(signature));
        sig.initVerify(publicKey);
        sig.update(clearText.getBytes(StandardCharsets.UTF_8));
        boolean verify = sig.verify(signature);
        System.out.println("verify:"+verify);
    }


    private CheckDoctorOpenServiceDTO getCheckDoctorOpenServiceDTO() {
        CheckDoctorOpenServiceDTO checkDoctorOpenServiceDTO = new CheckDoctorOpenServiceDTO();
        String serviceList = "{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1653576383000,\"doctorId\":277711331880,\"jdPrice\":5.000000,\"onSellStatus\":8,\"originDocId\":\"277712686818\",\"originPrice\":5.000000,\"originProductId\":\"333713312108\",\"sceneCode\":\"applyPrescribe\",\"sceneCodeName\":\"\",\"serviceGroupId\":1034,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9656397,\"skuImg\":\"jfs/t1/41193/28/18426/125265/628f92aeE65a0a13a/6fe573dc842aa0a7.png\",\"skuName\":\"李晓东 男科 主任医师 河南大学淮河医院\",\"sourceId\":1,\"sourceName\":\"京东\"}";
        checkDoctorOpenServiceDTO.setDoctorServiceInfoClientDTO(JsonUtil.parseObject(serviceList, DoctorServiceInfoClientDTO.class));
        checkDoctorOpenServiceDTO.setDoctorId(277711331880L);
        checkDoctorOpenServiceDTO.setSecondDepartId(7300070L);
        return checkDoctorOpenServiceDTO;
    }

    private PatientInfoDTO getPatientInfo() {
        String patientInfo = "{\"age\":\"36岁\",\"birthday\":524502000000,\"channel\":14,\"createTime\":1660616975000,\"createUser\":\"jd_bZnyMpvUBYbq\",\"patientCerts\":[],\"patientContactses\":[],\"patientGuardians\":[],\"patientId\":12419123995335,\"patientName\":\"匿名用户\",\"patientNameMask\":\"匿***\",\"phone\":\"166****7358\",\"phoneEncrypt\":\"AATzsWuBI1TBEGaz8xunzr9TKWfio4zh+udAE7rZuLq3yipgOeA=\",\"phoneMask\":\"166****7358\",\"sex\":1,\"tenantId\":\"8888\",\"updateTime\":1660616975000,\"updateUser\":\"jd_bZnyMpvUBYbq\",\"userPin\":\"jd_bZnyMpvUBYbq\",\"verifyStatus\":1}";
        return JsonUtil.parseObject(patientInfo, PatientInfoDTO.class);
    }

    private Pagination<QueryDiagListDTO> getDiagListPagination() {
        String pagination = "{\"data\":[{\"businessData\":\"{\\\"testrwd\\\":\\\"test\\\",\\\"patientCheckDiseases\\\":[{\\\"diseaseName\\\":\\\"男性不育\\\",\\\"diseaseId\\\":79721,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"前列腺炎\\\",\\\"diseaseId\\\":103121,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"精索静脉曲张\\\",\\\"diseaseId\\\":98397,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"包皮过长\\\",\\\"diseaseId\\\":13079,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"泌尿系炎症\\\",\\\"diseaseId\\\":13032,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"包茎\\\",\\\"diseaseId\\\":13078,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"弱精少精\\\",\\\"diseaseId\\\":79728,\\\"mark\\\":false},{\\\"diseaseName\\\":\\\"性功能障碍\\\",\\\"diseaseId\\\":79753,\\\"mark\\\":true}]}\",\"businessIdentification\":\"0000000000\",\"businessStatus\":0,\"businessType\":1,\"cancelStatus\":0,\"channel\":13,\"created\":1660618993000,\"diagLimitTimes\":43200,\"diagType\":10001,\"diagnoseEndCode\":21,\"diagnoseEndReason\":\"完成诊断\",\"diagnoseEndTime\":1660618994000,\"diagnoseStartTime\":1660618993000,\"diagnoseStatus\":11,\"diseaseDesc\":\"性功能障碍\",\"diseasePic\":\"\",\"docPrice\":0.000000,\"doctorId\":277711331880,\"doctorName\":\"李晓东\",\"doctorPin\":\"lxd2016kf\",\"evaluated\":false,\"firstDepartmentCode\":34,\"firstDepartmentName\":\"男科\",\"hasRx\":false,\"hospitalCode\":15010074630,\"hospitalName\":\"河南大学淮河医院\",\"id\":205092040,\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessScene\\\":86,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":275057},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1097469},{\\\"affiliation\\\":40,\\\"id\\\":1099868},{\\\"affiliation\\\":70,\\\"id\\\":1100286},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1108709},{\\\"affiliation\\\":64,\\\"id\\\":1117741}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"initialLimitTimes\\\":43200,\\\"isTrade\\\":2,\\\"patientInitials\\\":\\\"N\\\",\\\"patientPinyin\\\":\\\"NMYH\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9460250,\\\"realDoctorName\\\":\\\"李晓东\\\",\\\"receptionPin\\\":\\\"lxd2016kf\\\",\\\"sid\\\":\\\"dyf2-52fb9d318382f58acd649d3de1f681dd\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessScene\":86,\"customerTags\":[],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":275057},{\"affiliationName\":\"百度\",\"affiliation\":4,\"id\":1097469},{\"affiliation\":40,\"id\":1099868},{\"affiliation\":70,\"id\":1100286},{\"affiliationName\":\"名医汇\",\"affiliation\":28,\"id\":1108709},{\"affiliation\":64,\"id\":1117741}],\"doctorPartnerData\":{},\"endOrgId\":\"1251\",\"initialLimitTimes\":43200,\"isTrade\":2,\"patientInitials\":\"N\",\"patientPinyin\":\"NMYH\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"productId\":9460250,\"realDoctorName\":\"李晓东\",\"receptionPin\":\"lxd2016kf\",\"sid\":\"dyf2-52fb9d318382f58acd649d3de1f681dd\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1660618994000,\"needRx\":false,\"orderDueSum\":0.000000,\"orderId\":246492037911,\"orderSum\":0.000000,\"orderTime\":\"2022-08-16 11:03:13\",\"orderType\":135,\"patientAgeString\":\"36岁\",\"patientBirthday\":\"1986-08-15\",\"patientId\":12419123995335,\"patientName\":\"匿名用户\",\"patientPhone\":\"16639837358\",\"patientSex\":1,\"payStatus\":82,\"payTime\":\"2022-08-16 11:03:13\",\"payType\":4,\"platformDiagId\":219023169562092,\"receptionDoctorId\":277711331880,\"receptionDoctorName\":\"李晓东\",\"receptionDoctorPin\":\"lxd2016kf\",\"receptionFirstDepartmentCode\":34,\"receptionFirstDepartmentName\":\"男科\",\"receptionHospitalCode\":15010074630,\"receptionHospitalName\":\"河南大学淮河医院\",\"receptionSecondDepartmentCode\":7300070,\"receptionSecondDepartmentName\":\"男科\",\"receptionSkuId\":9460250,\"rxStatus\":0,\"secondDepartmentCode\":7300070,\"secondDepartmentName\":\"男科\",\"serviceType\":1,\"skuId\":9460250,\"status\":1,\"subsystemDiagSource\":10,\"tenantType\":\"JD8888\",\"topicType\":1,\"userPhone\":\"16639837358\",\"userPin\":\"jd_bZnyMpvUBYbq\",\"venderId\":8888}],\"nextPage\":1,\"offset\":0,\"pageNo\":1,\"pageSize\":1,\"previousPage\":1,\"totalCount\":1,\"totalPage\":1}";
        return JsonUtil.parseObject(pagination, Pagination.class);
    }

    private RxInfoDTO getRxInfo() {
        RxInfoDTO rx = new RxInfoDTO();
        rx.setDoctorId("277711331880");
        return rx;
    }
}