package com.jd.newnethp.diag.front.center.service.patient.im.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.EnterDiagDetailDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.diag.NethpDiagInfoService;
import com.jd.newnethp.diag.front.center.service.diag.impl.NethpDiagInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.doctor.evaluation.EvaluationService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.ocr.AiOcrServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.in.diag.export.im.dto.ImPictureDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author songyuntong1
 * @date 2022-11-15 13:58
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ImServiceImplTest {

    @InjectMocks
    private ImServiceImpl imService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Mock
    private GrayscaleService grayscaleService;

    @Mock
    private ImDiagQueryExportRpc imDiagQueryExportRpc;

    @Mock
    private AiOcrServiceRpc aiOcrServiceRpc;

    @Mock
    private EvaluationService evaluationService;

    @InjectMocks
    private NethpDiagInfoServiceImpl nethpDiagInfoService;

    @Test
    public void setEvaluationInfo() {
        EnterDiagDetailDTO enterDiagDetailDTO = new EnterDiagDetailDTO();
        NethpDiagInfo diagInfo = new NethpDiagInfo();
        diagInfo.setDiagnoseStatus(2);
        diagInfo.setPlatformDiagId(10000000L);
        diagInfo.setOrderId(2000000L);
        diagInfo.setUserPin("test");
        InnerBusinessData innerBusinessData = new InnerBusinessData();
        innerBusinessData.setBusinessScene(2);
        diagInfo.setInnerBusinessData(JsonUtil.toJSONString(innerBusinessData));
        ArrayList<Object> list = new ArrayList<>();
        list.add(204);
        Mockito.when(duccUtil.getListConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(list);
        DoctorEvaluationDTO evaluationByDiagOrderIdAndPin = new DoctorEvaluationDTO();
        evaluationByDiagOrderIdAndPin.setCompositeEvaluation(new BigDecimal(0));
        Mockito.when(evaluationService.getEvaluationByDiagOrderIdAndPin(Mockito.any(),Mockito.any())).thenReturn(evaluationByDiagOrderIdAndPin);

        PageTouchstoneResult result = new PageTouchstoneResult();
        result.setGrayscaleResultBool(true);
        Mockito.when(grayscaleService.pageTouchstone(Mockito.any())).thenReturn(result);
        nethpDiagInfoService.setEvaluationInfo(enterDiagDetailDTO, diagInfo);
        System.out.println(enterDiagDetailDTO.getShowDoctorEvaluation());
    }

    @Test
    public void testImJumpUrl() {
        Mockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn("{\"3\":\"https://hlc.m.jd.com/JDF_DoctorIm/im?jdfSid=\"}");
        Mockito.when(diagDetailInfoRpc.queryDiagInfoByDiagId(Mockito.any(),Mockito.any())).thenReturn(JsonUtil.parseObject("{\"businessData\":\"{\\\"businessScene\\\":120,\\\"rightPackageId\\\":\\\"130037103198225\\\",\\\"graySign\\\":3,\\\"customerPin\\\":\\\"in_right\\\",\\\"rightId\\\":\\\"130037103723233\\\",\\\"servicePackageId\\\":130037103198225}\",\"businessIdentification\":\"0000000000\",\"cancelStatus\":0,\"diagType\":10015,\"diagnoseStatus\":11,\"diseaseDesc\":\"测试转诊语音通话\",\"doctorId\":263511062412,\"doctorName\":\"测试huqingpeng-2\",\"doctorPin\":\"hqpM8010\",\"firstDepartmentCode\":35,\"firstDepartmentName\":\"其他科\",\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":120,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":749061}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"750\\\",\\\"familyServiceCardInnerData\\\":{\\\"beneficialId\\\":130037103723233,\\\"beneficialName\\\":\\\"个人版京东健康专家会诊预发\\\",\\\"beneficialProvider\\\":136,\\\"packageId\\\":130037103198225,\\\"relationDoctorId\\\":263511062412,\\\"relationDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"relationDoctorPin\\\":\\\"hqpM8010\\\"},\\\"gid\\\":\\\"1060001268690\\\",\\\"initialLimitTimes\\\":1440,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CLYH\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9166816,\\\"realDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"receptionPin\\\":\\\"hqpM8010\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":19,\\\"submitOrgId\\\":\\\"0\\\"}\",\"orderId\":256674068288,\"orderTime\":1668069391000,\"patientBirthday\":1664899200000,\"patientId\":12505129928835,\"patientName\":\"畅聊一号\",\"patientSex\":1,\"payStatus\":82,\"platformDiagId\":219885330874841,\"receptionDoctorId\":263511062412,\"receptionDoctorName\":\"测试huqingpeng-2\",\"receptionFirstDepartmentName\":\"其他科\",\"receptionHospitalName\":\"天津市中西医结合医院\",\"receptionSecondDepartmentName\":\"护理咨询\",\"secondDepartmentCode\":7300115,\"secondDepartmentName\":\"护理咨询\",\"serviceType\":1,\"tenantType\":\"JD8888\",\"userPin\":\"jdhapp3045\"}", DiagInfoDTO.class));

        String s = imService.queryDiagIMJumpUrl(1234L, null, null);
        System.out.println(s);

    }
    @Test
    public void generateConfig(){

        HashMap<String, String> map = new HashMap<String, String>();
        HashMap<String, String> map2 = new HashMap<String, String>();
        map.put("3","https://u8s0.m.jd.com/JDF_DoctorIm/im?jdfSid=");
        map2.put("3","https://hlc.m.jd.com/JDF_DoctorIm/im?jdfSid=");
        //yfb
        System.out.println(JsonUtil.toJSONString(map));
        //production
        System.out.println(JsonUtil.toJSONString(map2));

    }

    @Test
    public void getRecordPicByDiagId() {
        Mockito.when(grayscaleService.simpleGrayscale(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        Mockito.when(diagDetailInfoRpc.queryDiagInfoByDiagId(Mockito.any(),Mockito.any())).thenReturn(JsonUtil.parseObject("{\"businessData\":\"{\\\"businessScene\\\":120,\\\"rightPackageId\\\":\\\"130037103198225\\\",\\\"graySign\\\":3,\\\"customerPin\\\":\\\"in_right\\\",\\\"rightId\\\":\\\"130037103723233\\\",\\\"servicePackageId\\\":130037103198225}\",\"businessIdentification\":\"0000000000\",\"cancelStatus\":0,\"diagType\":10015,\"diagnoseStatus\":11,\"diseaseDesc\":\"测试转诊语音通话\",\"doctorId\":263511062412,\"doctorName\":\"测试huqingpeng-2\",\"doctorPin\":\"hqpM8010\",\"firstDepartmentCode\":35,\"firstDepartmentName\":\"其他科\",\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":120,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":749061}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"750\\\",\\\"familyServiceCardInnerData\\\":{\\\"beneficialId\\\":130037103723233,\\\"beneficialName\\\":\\\"个人版京东健康专家会诊预发\\\",\\\"beneficialProvider\\\":136,\\\"packageId\\\":130037103198225,\\\"relationDoctorId\\\":263511062412,\\\"relationDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"relationDoctorPin\\\":\\\"hqpM8010\\\"},\\\"gid\\\":\\\"1060001268690\\\",\\\"initialLimitTimes\\\":1440,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CLYH\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9166816,\\\"realDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"receptionPin\\\":\\\"hqpM8010\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":19,\\\"submitOrgId\\\":\\\"0\\\"}\",\"orderId\":256674068288,\"orderTime\":1668069391000,\"patientBirthday\":1664899200000,\"patientId\":12505129928835,\"patientName\":\"畅聊一号\",\"patientSex\":1,\"payStatus\":82,\"platformDiagId\":219885330874841,\"receptionDoctorId\":263511062412,\"receptionDoctorName\":\"测试huqingpeng-2\",\"receptionFirstDepartmentName\":\"其他科\",\"receptionHospitalName\":\"天津市中西医结合医院\",\"receptionSecondDepartmentName\":\"护理咨询\",\"secondDepartmentCode\":7300115,\"secondDepartmentName\":\"护理咨询\",\"serviceType\":1,\"tenantType\":\"JD8888\",\"userPin\":\"jdhapp3045\"}", DiagInfoDTO.class));
        Mockito.when(imDiagQueryExportRpc.getImPic(Mockito.any())).thenReturn(getPicList());
        Mockito.when(aiOcrServiceRpc.healthMaterialOcr(Mockito.any())).thenReturn(true);
        List<String> picList = imService.getRecordPicByDiagId(219885330874841L, "jdhapp3045");
        System.out.println(picList);

    }

    private List<ImPictureDTO> getPicList(){
        List<ImPictureDTO> imPic = new ArrayList<>();
        ImPictureDTO imPictureDTO = new ImPictureDTO();
        imPictureDTO.setUrl("pic1");
        imPictureDTO.setStatus(1);
        ImPictureDTO imPictureDTO2 = new ImPictureDTO();
        imPictureDTO2.setUrl("pic2");
        imPictureDTO2.setStatus(0);
        imPic.add(imPictureDTO);
        imPic.add(imPictureDTO2);
        return imPic;
    }

}
