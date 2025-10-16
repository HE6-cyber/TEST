package com.jd.newnethp.diag.front.center.service.patient.surveyplan.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.ContentReplacementEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.SurveyBeneficialMiddlePageParam;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.ProDiagGuideServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupQueryParam;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PatientSurveyPlanServiceImplTest{

    @InjectMocks
    private PatientSurveyPlanServiceImpl patientSurveyPlanServiceImpl;

    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private ContentReplacementUtil contentReplacementUtil;

    @Mock
    private SurveyPlanRpcService surveyPlanRpcService;
    @Test
    public void getContentId() throws InvocationTargetException, IllegalAccessException {
        Method getContentId = PowerMockito.method(PatientSurveyPlanServiceImpl.class, "getContentId");

        // case1 没有查询到权益
        SurveyBeneficialMiddlePageParam surveyBeneficialMiddlePageParam = new SurveyBeneficialMiddlePageParam();
        surveyBeneficialMiddlePageParam.setBeneficialId("129322513334449");
        surveyBeneficialMiddlePageParam.setUserPin("jd_40d41586fd0fc");
        Map<String,Object> contextMap = Maps.newHashMap();
        contextMap.put("beneficialId",surveyBeneficialMiddlePageParam.getBeneficialId());
        String contentId = (String) getContentId.invoke(patientSurveyPlanServiceImpl, surveyBeneficialMiddlePageParam, contextMap);
        Assert.assertEquals(ContentReplacementEnum.CONTENT_REPLACEMENT_1.getId(), contentId);

        // case2 有查询到权益但是权益没有返回数据没有配置医生和sku
        UserBeneficialDTO userBeneficialDTO = getUserBeneficialDTO();
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_MAPPING_DOCTOR_SKUID_KEY,"")).thenReturn("{\n" +
                "  \"129309677191169\": \"doctorId\",\n" +
                "  \"129309677191201\": \"skuId\"\n" +
                "}");
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(surveyBeneficialMiddlePageParam.getUserPin(),Long.valueOf(surveyBeneficialMiddlePageParam.getBeneficialId()))).thenReturn(userBeneficialDTO);
        String contentId1 = (String) getContentId.invoke(patientSurveyPlanServiceImpl, surveyBeneficialMiddlePageParam, contextMap);
        Assert.assertEquals(ContentReplacementEnum.CONTENT_REPLACEMENT_1.getId(), contentId1);
        Assert.assertNull(contextMap.get("skuId"));
        Assert.assertNull(contextMap.get("doctorId"));


        // case3 有查询到权益,权益有属性,但是没有订单
        userBeneficialDTO.setRightProps(getRightPropsRelationDTOs());
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(surveyBeneficialMiddlePageParam.getUserPin(),Long.valueOf(surveyBeneficialMiddlePageParam.getBeneficialId()))).thenReturn(userBeneficialDTO);
        String contentId2 = (String) getContentId.invoke(patientSurveyPlanServiceImpl, surveyBeneficialMiddlePageParam, contextMap);
        Assert.assertEquals(ContentReplacementEnum.CONTENT_REPLACEMENT_1.getId(), contentId2);
        Assert.assertNotNull(contextMap.get("skuId"));
        Assert.assertNotNull(contextMap.get("doctorId"));
        Assert.assertEquals(contextMap.get("skuId"),"9756421");
        Assert.assertEquals(contextMap.get("doctorId"),"249110798863");

        // 权益使用完,没订单
        userBeneficialDTO.setResidueCount(0);
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(surveyBeneficialMiddlePageParam.getUserPin(),Long.valueOf(surveyBeneficialMiddlePageParam.getBeneficialId()))).thenReturn(userBeneficialDTO);
        String contentId3 = (String) getContentId.invoke(patientSurveyPlanServiceImpl, surveyBeneficialMiddlePageParam, contextMap);
        Assert.assertEquals(ContentReplacementEnum.CONTENT_REPLACEMENT_1.getId(), contentId3);

        // 权益使用完,有订单,有随访
        userBeneficialDTO.setResidueCount(0);
        DiagInfoParam diagInfoParam = new DiagInfoParam();
        diagInfoParam.setUserPin(surveyBeneficialMiddlePageParam.getUserPin());
        diagInfoParam.setBusinessUserRightItemId(Long.valueOf(surveyBeneficialMiddlePageParam.getBeneficialId()));
        DiagInfoDTO diagInfoDTO = getDiagInfoDTO();
        PowerMockito.when(userAccountForAppExportServiceRpc.queryLastDiagInfoByBeneficialId(diagInfoParam)).thenReturn(diagInfoDTO);
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(surveyBeneficialMiddlePageParam.getUserPin(),Long.valueOf(surveyBeneficialMiddlePageParam.getBeneficialId()))).thenReturn(userBeneficialDTO);
        SurveyTaskGroupQueryParam surveyTaskGroupQueryParam = new SurveyTaskGroupQueryParam();
        surveyTaskGroupQueryParam.setSourceOrderId(String.valueOf(diagInfoDTO.getDiagOrderId()));
        surveyTaskGroupQueryParam.setBusinessLine(1);
        surveyTaskGroupQueryParam.setUserPin(surveyBeneficialMiddlePageParam.getUserPin());
        surveyTaskGroupQueryParam.setTenantType("JD8888");
        SurveyTaskGroupDTO surveyTaskGroupDTO = getSurveyTaskGroupDTO();
        PowerMockito.when(surveyPlanRpcService.queryTaskGroupBySourceOrderId(surveyTaskGroupQueryParam)).thenReturn(surveyTaskGroupDTO);
        String contentId4 = (String) getContentId.invoke(patientSurveyPlanServiceImpl, surveyBeneficialMiddlePageParam, contextMap);
        Assert.assertEquals(ContentReplacementEnum.CONTENT_REPLACEMENT_2.getId(), contentId4);
    }

    private SurveyTaskGroupDTO getSurveyTaskGroupDTO(){
        SurveyTaskGroupDTO surveyTaskGroupDTO = new SurveyTaskGroupDTO();
        surveyTaskGroupDTO.setTaskGroupId(1242342342342423L);
        return surveyTaskGroupDTO;
    }

    private DiagInfoDTO getDiagInfoDTO(){
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagOrderId(22342342342324L);
        return diagInfoDTO;
    }

    private UserBeneficialDTO getUserBeneficialDTO(){
        String s = "{\n" +
                "    \"code\":\"0000\",\n" +
                "    \"data\":{\n" +
                "        \"advantageDescriptions\":[\n" +
                "            \"测试随访权益优势描述\"\n" +
                "        ],\n" +
                "        \"beneficialAttribute\":1201,\n" +
                "        \"beneficialCategory\":12,\n" +
                "        \"beneficialId\":129322513334449,\n" +
                "        \"beneficialName\":\"测试随访权益名称\",\n" +
                "        \"beneficialProvider\":160,\n" +
                "        \"beneficialType\":-1,\n" +
                "        \"cardSign\":1,\n" +
                "        \"currentStatus\":2,\n" +
                "        \"departments\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"diagTypes\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"distributionChannel\":2,\n" +
                "        \"doctorPins\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"doctorTitles\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"effectiveDate\":1666540800000,\n" +
                "        \"expiryDate\":1668614400000,\n" +
                "        \"hospitalGrades\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"packageId\":129322513334369,\n" +
                "        \"packageName\":\"随访服务包测试名称\",\n" +
                "        \"relationFlag\":0,\n" +
                "        \"residueCount\":1,\n" +
                "        \"serviceIntroduces\":[\n" +
                "            \"测试随访权益名称\"\n" +
                "        ],\n" +
                "        \"servicePackageConfigId\":129318929825793,\n" +
                "        \"servicePackageRecordId\":129322513334369,\n" +
                "        \"settleAddPriceCodes\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"skuId\":100028226844,\n" +
                "        \"totalCount\":1,\n" +
                "        \"useFlag\":0\n" +
                "    },\n" +
                "    \"msg\":\"OK\",\n" +
                "    \"success\":true\n" +
                "}";
        return JsonUtil.parseObject(s,UserBeneficialDTO.class);
    }

    private List<RightPropsRelationDTO> getRightPropsRelationDTOs(){
        return JsonUtil.parseObject(
                "[\n" +
                        "            {\n" +
                        "                \"businessType\":0,\n" +
                        "                \"createTime\":1666704719000,\n" +
                        "                \"creator\":\"jd_40d41586fd0fc\",\n" +
                        "                \"id\":171,\n" +
                        "                \"modifedTime\":1666704719000,\n" +
                        "                \"modifer\":\"jd_40d41586fd0fc\",\n" +
                        "                \"parentPropId\":-1,\n" +
                        "                \"priority\":0,\n" +
                        "                \"promisePropRelationId\":129322513334417,\n" +
                        "                \"propId\":129309677191169,\n" +
                        "                \"propName\":\"随访医生\",\n" +
                        "                \"propvalueName\":\"249110798863\",\n" +
                        "                \"propvalueNameAlias\":\"吕浩 - 249110798863\",\n" +
                        "                \"sourceId\":129322513334401,\n" +
                        "                \"valueType\":2,\n" +
                        "                \"yn\":1\n" +
                        "            },\n" +
                        "            {\n" +
                        "                \"businessType\":0,\n" +
                        "                \"createTime\":1666704719000,\n" +
                        "                \"creator\":\"jd_40d41586fd0fc\",\n" +
                        "                \"id\":172,\n" +
                        "                \"modifedTime\":1666704719000,\n" +
                        "                \"modifer\":\"jd_40d41586fd0fc\",\n" +
                        "                \"parentPropId\":129309677191169,\n" +
                        "                \"priority\":0,\n" +
                        "                \"promisePropRelationId\":129322513334433,\n" +
                        "                \"propId\":129309677191201,\n" +
                        "                \"propName\":\"随访医生SKU\",\n" +
                        "                \"propvalueName\":\"9756421\",\n" +
                        "                \"propvalueNameAlias\":\"随访服务包测试 - 6 - 9756421\",\n" +
                        "                \"sourceId\":129322513334401,\n" +
                        "                \"valueType\":2,\n" +
                        "                \"yn\":1\n" +
                        "            }\n" +
                        "        ]",
                new TypeReference<List<RightPropsRelationDTO>>(){});
    }
}