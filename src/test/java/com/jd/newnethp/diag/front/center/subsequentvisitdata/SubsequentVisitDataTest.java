package com.jd.newnethp.diag.front.center.subsequentvisitdata;

import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.SubsequentVisitDataDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.buttonlist.impl.ButtonListServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.subsequentvisitdata.impl.PatientDiagRecordInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.impl.PatientAuthorizeInfoQueryExportServiceRpcImpl;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jd.pop.patient.client.service.authorize.PatientAuthorizeInfoCommandExportService;
import com.jd.tp.common.utils.Objects;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, MessageFrameUtil.class})
@PowerMockIgnore("javax.management.*")
public class SubsequentVisitDataTest {

    @InjectMocks
    private PatientDiagRecordInfoServiceImpl patientDiagRecordInfoServiceImpl;

    @Mock
    private PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;

    @Mock
    private ButtonListServiceImpl buttonListServiceImpl;

    @Mock
    private PatientAuthorizeInfoQueryExportServiceRpcImpl patientAuthorizeInfoQueryExportServiceRpc;

    @Mock
    private ReceiveMqServiceImpl receiveMqService;

    @InjectMocks
    private PatientAuthorizeInfoQueryExportServiceRpcImpl patientAuthorizeInfoQueryExportServiceRpcImpl;
    @Mock
    private PatientAuthorizeInfoCommandExportService patientAuthorizeInfoCommandExportService;
    
    @Mock
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * 验证入参为空情况
     */
    @Test(expected = Exception.class)
    public void testAddOrUpdatePatientDiagRecordParamNull() {
        PowerMockito.when(patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(Mockito.any(List.class))).thenReturn(this.getAddOrUpdatePatientDiagRecordResult());
        List<PatientDiagRecordInfoDTO> param = new ArrayList<>();
        List<SubsequentVisitDataDTO> subsequentVisitDataDTOS1 = patientDiagRecordInfoServiceImpl.addOrUpdatePatientDiagRecord(param);
        thrown.expect(BusinessException.class);
        thrown.expectMessage("param 入参异常！");
    }

    /**
     * 验证入参为空情况
     */
    @Test
    public void testAddOrUpdatePatientDiagRecordParamNull2() {
        try {
            PowerMockito.when(patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(Mockito.any(List.class))).thenReturn(this.getAddOrUpdatePatientDiagRecordResult());
            List<PatientDiagRecordInfoDTO> param = new ArrayList<>();
            List<SubsequentVisitDataDTO> subsequentVisitDataDTOS1 = patientDiagRecordInfoServiceImpl.addOrUpdatePatientDiagRecord(param);
        } catch (Exception e) {
            Assert.assertTrue("新增或者更新失败", e.getMessage().contains("请求参数有误"));
        }
    }

    /**
     * 验证正常查询数据
     */
    @Test
    public void testAddOrUpdatePatientDiagRecord() {
        PowerMockito.when(patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(Mockito.any(List.class))).thenReturn(this.getAddOrUpdatePatientDiagRecordResult());
        List<PatientDiagRecordInfoDTO> param1 = new ArrayList<>();
        PatientDiagRecordInfoDTO patientDiagRecordInfoDTO = new PatientDiagRecordInfoDTO();
        patientDiagRecordInfoDTO.setPatientPin("ppp");
        param1.add(patientDiagRecordInfoDTO);
        List<SubsequentVisitDataDTO> subsequentVisitDataDTOS1 = patientDiagRecordInfoServiceImpl.addOrUpdatePatientDiagRecord(param1);
        Assert.assertEquals(subsequentVisitDataDTOS1.size(),1);
    }

    @Test
    public void testAddAuthorizeRelationInfo() {
        PowerMockito.when(patientAuthorizeInfoCommandExportService.addAuthorizeRelationInfo(Mockito.any(), Mockito.any())).thenReturn(JsfResultUtil.buildSuccessJsfResult(true));
        PatientAuthorizeInfoClientDTO param = new PatientAuthorizeInfoClientDTO();
        Boolean result = patientAuthorizeInfoQueryExportServiceRpcImpl.addAuthorizeRelationInfo(param);
        Assert.assertTrue("授权失败", result);
        Assert.assertNotNull(result);
    }

    /**
     * 添加医患授权关系异常
     */
    @Test
    public void testAddAuthorizeRelationInfo_error() {
        try {
            PowerMockito.when(patientAuthorizeInfoCommandExportService.addAuthorizeRelationInfo(Mockito.any(), Mockito.any())).thenReturn(null);
            PatientAuthorizeInfoClientDTO param = new PatientAuthorizeInfoClientDTO();
            Boolean result = patientAuthorizeInfoQueryExportServiceRpcImpl.addAuthorizeRelationInfo(param);
            Assert.assertNotNull(result);
        } catch (Exception e) {
            Assert.assertTrue("新增或者更新失败", e.getMessage().contains("请求参数有误"));
        }
    }

    @Test
    public void testSelectSubsequentVisitData() {
        PowerMockito.when(patientAuthorizeInfoQueryExportServiceRpc.addAuthorizeRelationInfo(this.getAddAuthorizeRelationInfoParam())).thenReturn(true);
        PowerMockito.when(receiveMqService.selectSubsequentVisitData(this.getSelectSubsequentVisitDataParam())).thenReturn(true);
        SelectSubsequentVisitDataParam param = new SelectSubsequentVisitDataParam();
        Boolean result = buttonListServiceImpl.selectSubsequentVisitData(param);
        Assert.assertNotNull(result);
    }

    @Test
    public void testSubsequentVisitDataInit() {
        PowerMockito.when(patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(Mockito.any())).thenReturn(this.getRecordList());
        Map<String, Object> sendMessageDataParam = getSendMessageDataParam();
        Assert.assertTrue("不是合并发送卡片场景", Objects.nonNull(sendMessageDataParam.get("dataSource")) && Integer.parseInt(sendMessageDataParam.get("dataSource").toString()) == 2
                && Objects.nonNull(sendMessageDataParam.get("eventType")) && (Integer.parseInt(sendMessageDataParam.get("eventType").toString()) == 1
                || Integer.parseInt(sendMessageDataParam.get("eventType").toString()) == 6) && Objects.nonNull(sendMessageDataParam.get("diagRecordBatch")));

        PatientDiagRecordInfoParam param = new PatientDiagRecordInfoParam();
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfos = patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(param);
        Assert.assertNotNull("复诊资料卡片初始化组件-查询复诊资料异常", patientDiagRecordInfos);

        List<PatientDiagRecordInfoDTO> filterResult = patientDiagRecordInfos.stream().filter(record -> record.getDiagRecordBatch().equals(Long.parseLong(sendMessageDataParam.get("diagRecordBatch").toString()))).collect(Collectors.toList());
        Assert.assertNotNull("复诊资料卡片初始化组件-过滤批次异常", filterResult);

        StringBuilder diseaseNameStr = new StringBuilder();
        List<String> distinctResult = filterResult.stream().map(PatientDiagRecordInfoDTO::getDiseaseName).distinct().collect(Collectors.toList());
        distinctResult.forEach(diseaseName -> diseaseNameStr.append(diseaseName).append(","));
        PatientDiagRecordInfoDTO patientDiagRecordInfo = filterResult.get(0);
        patientDiagRecordInfo.setDiseaseName(StringUtil.isNotBlank(diseaseNameStr) ? diseaseNameStr.substring(0, diseaseNameStr.length() - 1) : "");
        Assert.assertNotNull(patientDiagRecordInfo);
    }

    private PatientAuthorizeInfoClientDTO getAddAuthorizeRelationInfoParam() {
        PatientAuthorizeInfoClientDTO param = new PatientAuthorizeInfoClientDTO();
        param.setDoctorId(302111980023L);
        param.setAuthorizeType(1);
        param.setPatientPin("质量效能025");
        param.setPatientId(1212588452920L);
        return param;
    }

    private SelectSubsequentVisitDataParam getSelectSubsequentVisitDataParam() {
        SelectSubsequentVisitDataParam param = new SelectSubsequentVisitDataParam();
        param.setUserPin("质量效能025");
        param.setDiseaseId(95640L);
        param.setDoctorId(302111980023L);
        param.setDiagId(218802702868371L);
        param.setPatientId(1212588452920L);
        return param;
    }

    private List<PatientDiagRecordInfoDTO> getRecordList() {
        String result = "[{" +
                "            \"auditStatus\":20,\n" +
                "            \"createTime\":1658760997000,\n" +
                "            \"createUser\":\"质量效能025\",\n" +
                "            \"dataSource\":2,\n" +
                "            \"diagRecordBatch\":1239718117246,\n" +
                "            \"diagRecordId\":1239718097546,\n" +
                "            \"diagTime\":631123200000,\n" +
                "            \"diseaseId\":95640,\n" +
                "            \"diseaseName\":\"心理障碍\",\n" +
                "            \"hospitalId\":15110079629,\n" +
                "            \"hospitalName\":\"首都医科大学附属北京同仁医院\",\n" +
                "            \"img\":\"jfs/t1/97048/22/30413/48162/62deaf21E059ac3cd/27f6f85998aa739a.png,jfs/t1/221419/26/19260/21740/62deaf21Ef17c691b/14498416cb23bc28.png,jfs/t1/89632/29/30215/34336/62deaf21E5058548b/326a7ea051c491d9.png,jfs/t1/125490/36/26068/26292/62deaf21E8a0b0ae0/08a9e84b4c498e51.png,jfs/t1/39365/4/17492/25958/62deaf20Ed711694c/2fa0f8557d320861.png,jfs/t1/44597/16/18914/26771/62deaf21E2328dc26/32982f90d4a42f8f.png,jfs/t1/121793/29/23348/31758/62deaf21E2bd9de5d/462afe48e562a19a.png,jfs/t1/68627/21/18134/24740/62deaf21E63faf5cd/b7f598da75b0753c.png,jfs/t1/223903/24/14024/36076/62deaf25Ef51d0268/733d2252f0d4b556.png\",\n" +
                "            \"patientId\":1212588452920,\n" +
                "            \"patientPin\":\"质量效能025\",\n" +
                "            \"relationId\":218802702868371,\n" +
                "            \"relationType\":1,\n" +
                "            \"submitTime\":1658760997000\n" +
                "        }]";
        return JsonUtil.parseArray(result, PatientDiagRecordInfoDTO.class);
    }

    private Map<String, Object> getSendMessageDataParam() {
        String result = "{\n" +
                "    \"auditStatus\":20,\n" +
                "    \"dataSource\":2,\n" +
                "    \"diagRecordBatch\":1239718117246,\n" +
                "    \"diagRecordId\":1239718097546,\n" +
                "    \"diseaseId\":95640,\n" +
                "    \"eventType\":1,\n" +
                "    \"operator\":\"质量效能025\",\n" +
                "    \"operatorType\":1,\n" +
                "    \"patientId\":1212588452920,\n" +
                "    \"relationId\":218802702868371,\n" +
                "    \"relationType\":1,\n" +
                "    \"userPin\":\"质量效能025\"\n" +
                "}";
        return JsonUtil.parseObject(result);
    }

    private List getAddOrUpdatePatientDiagRecordResult() {
        String result = "[\n" +
                "    {\n" +
                "        \"relationType\":1,\n" +
                "        \"img\":\"jfs/t1/4146/32/19945/74338/62bd0f15Ecb916404/217e61726697a703.jpg\",\n" +
                "        \"patientId\":1208583277432,\n" +
                "        \"diagTime\":1656557334000,\n" +
                "        \"secondDepartId\":null,\n" +
                "        \"updateUser\":null,\n" +
                "        \"relationId\":218592273579494,\n" +
                "        \"updateTime\":null,\n" +
                "        \"hospitalName\":\"测试医院\",\n" +
                "        \"diseaseName\":\"进食障碍\",\n" +
                "        \"diagRecordId\":null,\n" +
                "        \"submitTime\":1656557334000,\n" +
                "        \"auditReason\":null,\n" +
                "        \"patientPin\":\"彭德满\",\n" +
                "        \"hospitalId\":16211954401,\n" +
                "        \"createTime\":null,\n" +
                "        \"auditStatus\":null,\n" +
                "        \"createUser\":null,\n" +
                "        \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.SubsequentVisitDataDTO\",\n" +
                "        \"dataSource\":2,\n" +
                "        \"diseaseId\":95474\n" +
                "    }\n" +
                "]";
        return JsonUtil.parseArray(result, PatientDiagRecordInfoDTO.class);
    }

    public static void main(String[] args) {
        //通过处方id查出的疾病字符串
        String s = "[{\\\"diseaseId\\\":16352,\\\"icd\\\":\\\"R55.X03\\\",\\\"name\\\":\\\"虚脱\\\"}]";
        //疾病列表
        List<String> diseaseList = new ArrayList<>();
        diseaseList.add("感冒");
        diseaseList.add("新冠");
        diseaseList.add("心脏病");
        diseaseList.add("虚脱");
        //循环疾病列表判断是否存在处方疾病
        for (String disease : diseaseList) {
            if (s.contains(disease)) {
                System.out.println("放到第一位");
            } else {
                System.out.println("不放到第一位");
            }
        }
    }
}
