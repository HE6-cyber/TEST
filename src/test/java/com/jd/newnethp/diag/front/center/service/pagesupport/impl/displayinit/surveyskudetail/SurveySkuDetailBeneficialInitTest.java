package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init.SurveySkuDetailBeneficialInit;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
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

import java.util.Date;
import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SurveySkuDetailBeneficialInitTest{

    @InjectMocks
    private SurveySkuDetailBeneficialInit surveySkuDetailBeneficialInit;

    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Mock
    private DuccUtil duccUtil;

    @Test
    public void initData(){

        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        Map<String,Object> contextParam = Maps.newConcurrentMap();
        pageDisplayContext.setContextParam(contextParam);

        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_MAPPING_DOCTOR_SKUID_KEY,"")).thenReturn("{\n" +
                "  \"129309677191169\": \"doctorId\",\n" +
                "  \"129309677191201\": \"skuId\"\n" +
                "}");
        // case 无对应参数
        UserBeneficialDTO userBeneficialDTO = getUserBeneficialDTO();
        surveySkuDetailBeneficialInit.initData(pageDisplayContext);
        Assert.assertNull(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,Boolean.class));
        contextParam.remove(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL);
        // case 有对应参数但是权益是空
        pageDisplayContext.setUserPin("jd_40d41586fd0fc");
        pageDisplayContext.put(SurveyPlanSkuConstants.KEYWORD_BENEFICIAL_ID,"29322513334449");
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(pageDisplayContext.getUserPin(),Long.valueOf(pageDisplayContext.find("beneficialId",String.class)))).thenReturn(null);
        surveySkuDetailBeneficialInit.initData(pageDisplayContext);
        Assert.assertEquals(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,Boolean.class), Boolean.FALSE);
        contextParam.remove(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL);
        // case 有权益但是已过期
        userBeneficialDTO.setEffectiveDate(new Date(new Date().getTime()+100000L));
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(pageDisplayContext.getUserPin(),Long.valueOf(pageDisplayContext.find("beneficialId",String.class)))).thenReturn(userBeneficialDTO);
        surveySkuDetailBeneficialInit.initData(pageDisplayContext);
        Assert.assertEquals(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,Boolean.class), Boolean.FALSE);
        contextParam.remove(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL);
        // 有权益,在有效期内但是没医生
        userBeneficialDTO.setEffectiveDate(new Date(new Date().getTime()-100000L));
        userBeneficialDTO.setExpiryDate(new Date(new Date().getTime()+100000L));
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(pageDisplayContext.getUserPin(),Long.valueOf(pageDisplayContext.find("beneficialId",String.class)))).thenReturn(userBeneficialDTO);
        surveySkuDetailBeneficialInit.initData(pageDisplayContext);
        Assert.assertNull(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,Boolean.class));
        contextParam.remove(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL);
        contextParam.remove(SurveyPlanSkuConstants.KEYWORD_SURVEY_BENEFICIAL);
        // 医生正常
        userBeneficialDTO.setRightProps(getRightPropsRelationDTOs());
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(pageDisplayContext.getUserPin(),Long.valueOf(pageDisplayContext.find("beneficialId",String.class)))).thenReturn(userBeneficialDTO);
        surveySkuDetailBeneficialInit.initData(pageDisplayContext);
        Assert.assertEquals(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,Boolean.class), Boolean.TRUE);
        Assert.assertNotNull(pageDisplayContext.find(SurveyPlanSkuConstants.KEYWORD_SURVEY_BENEFICIAL,UserBeneficialDTO.class));

    }

    private UserBeneficialDTO getUserBeneficialDTO(){
        String s = "{\n" +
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
                "    }";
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