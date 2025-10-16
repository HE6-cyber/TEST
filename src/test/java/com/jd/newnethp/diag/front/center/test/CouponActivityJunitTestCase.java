package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.UserIdentityEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.impl.DiagnosisAtNightServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponMappingConfigVO;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;

import java.text.ParseException;

/**
 * @Description:
 * @Author liliting1
 * @Date 2022/8/25 10:27 下午
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(DiagnosisAtNightServiceImpl.class)
public class CouponActivityJunitTestCase {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CouponActivityJunitTestCase.class);


    @Mock
    private PatientPlusService patientPlusService;

    @InjectMocks
    private DiagnosisAtNightServiceImpl diagnosisAtNightService;

    @Mock
    private OrderRightsExportRpc orderRightsExportRpc;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private DeductionInfoRpc deductionInfoRpc;


    @Test
    public  void testGetCoupon() throws ParseException {
        String userPin = "java部落";
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USERIDENTITY_AND_COUPON_ACTIVITY_MAPPING)).
                thenReturn("{\"plus_jdDoctor_JD8888\":{\"type\":1,\"activityType\":75,\"backGroundImageUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/61411/26/19375/11547/62cb8ec4E0ec6aaad/49d522cb4152102c.png\",\"couponName\":\"京医速诊专享优惠\",\"operatorType\":38},\"newUser_jdDoctor_JD8888\":{\"type\":2,\"activityType\":74,\"backGroundImageUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/9608/33/18540/15349/62cb8ec4Ed830a33d/5911c1b8ca788eed.png\",\"couponName\":\"京医速诊专享优惠\",\"operatorType\":39},\"other_jdDoctor_JD8888\":{\"type\":3,\"activityType\":73,\"backGroundImageUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/53221/19/19966/10450/62cb8ec3E8ffc3d1d/59da55c3976f28f4.png\",\"couponName\":\"京医速诊专享优惠\",\"operatorType\":40}}");

        JSONObject jsonObject = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USERIDENTITY_AND_COUPON_ACTIVITY_MAPPING));

        String key = UserIdentityEnum.OTHER.getType() + FrontConstant.UNDER_LINE +
                "jdDoctor" + FrontConstant.UNDER_LINE + "JD8888";
        System.out.println(key);
        CouponMappingConfigVO couponMappingConfigVO = JsonUtil.parseObject(jsonObject.getString(key),CouponMappingConfigVO.class);
        System.out.println(JsonUtil.toJSONString(couponMappingConfigVO));

        CouponMappingConfigVO couponMappingConfigVO2 = jsonObject.getObject(key,CouponMappingConfigVO.class);
        System.out.println(JsonUtil.toJSONString(couponMappingConfigVO));




    }

    @Test
    public  void  proDiagGuide(){
        String json="{\n" +
                "    \"hello\": {\n" +
                "        \"6,7,8,9,10\": \"早上好\",\n" +
                "        \"11,12,13\": \"中午好\",\n" +
                "        \"14,15,16,17,18\": \"下午好\",\n" +
                "        \"19,20,21,22,23,0,1,2,3,4,5\": \"晚上好\"\n" +
                "    },\n" +
                "    \"paramRoute\": {\n" +
                "        \"matching\": [\n" +
                "            \"beneficialId\",\n" +
                "            \"reportId\",\n" +
                "            \"reportIdList\",\n" +
                "            \"drugorderid\",\n" +
                "            \"businessSceneCode\",\n" +
                "            \"drugskuId\",\n" +
                "            \"shopBeneficialId\"\n" +
                "        ],\n" +
                "        \"matchingMap\": [\n" +
                "            {\n" +
                "                \"mainKey\": \"reportId\",\n" +
                "                \"mainKeyRule\": \"k\",\n" +
                "                \"subKeyList\": [\n" +
                "                    \"reportType\"\n" +
                "                ],\n" +
                "                \"subKeyRuleList\": [\n" +
                "                    \"kv\"\n" +
                "                ]\n" +
                "            },\n" +
                "            {\n" +
                "                \"mainKey\": \"drugskuId\",\n" +
                "                \"mainKeyRule\": \"k\",\n" +
                "                \"subKeyList\": [\n" +
                "                    \"category\"\n" +
                "                ],\n" +
                "                \"subKeyRuleList\": [\n" +
                "                    \"kv\"\n" +
                "                ]\n" +
                "            }\n" +
                "        ],\n" +
                "        \"route\": {\n" +
                "            \"beneficialId\": \"beneficialIdProDiagGuide\",\n" +
                "            \"shopBeneficialId\": \"simpleProDiagGuide\",\n" +
                "            \"reportId\": \"simpleProDiagGuide\",\n" +
                "            \"reportIdreportTypeJingZhiKang\": \"simpleProDiagGuide\",\n" +
                "            \"reportIdList\": \"simpleProDiagGuide\",\n" +
                "            \"drugorderid\": \"simpleProDiagGuide\",\n" +
                "            \"businessSceneCode\": \"simpleProDiagGuide\",\n" +
                "            \"drugskuId\": \"simpleProDiagGuide\",\n" +
                "            \"drugskuIdcategorymotherBaby\": \"simpleProDiagGuide\",\n" +
                "            \"pageIdWaitReplay\": \"waitReplayDiagGuide\",\n" +
                "            \"inquiryGuideScene1\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene2\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene4\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene5\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene6\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene7\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene8\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene9\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene10\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene12\": \"simpleProDiagGuide\",\n" +
                "            \"inquiryGuideScene13\": \"simpleProDiagGuide\",\n" +
                "  \t\t\t\"inquiryGuideScene14\": \"simpleProDiagGuide\"\n" +
                "        },\n" +
                "        \"pageRoute\": {\n" +
                "            \"pageId-waitReplay\": \"pageIdWaitReplay\"\n" +
                "        }\n" +
                "    },\n" +
                "    \"paramRouteConfig\": {\n" +
                "        \"pageIdWaitReplay\": {\n" +
                "            \"businessRoute\": [\n" +
                "                {\n" +
                "                    \"ruleEl\": \"include(string.split('203,204,215,281,282,283,284,339',','),diagOrderInfo.innerBusinessDataInfo.businessScene)\",\n" +
                "                    \"asyncInitBeans\": [\n" +
                "                        [\n" +
                "                            \"proDiagTimePredictInit\",\n" +
                "                            \"proDiagMarkInit\"\n" +
                "                        ]\n" +
                "                    ],\n" +
                "                    \"duccKey\": \"pro_diag_guide_config_wait_replay_drug\"\n" +
                "                }\n" +
                "            ]\n" +
                "        },\n" +
                "        \"beneficialId\": {\n" +
                "            \"defaultProviderList\": [\n" +
                "                16,\n" +
                "                130\n" +
                "            ],\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagCommonBeneficialInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_beneficial\"\n" +
                "        },\n" +
                "        \"shopBeneficialId\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagCommonBeneficialInit\",\n" +
                "                    \"proDiagPatientInfoListInit\"\n" +
                "                ],\n" +
                "                [\n" +
                "                    \"proDiagVenderInfoInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_shopBeneficialId\"\n" +
                "        },\n" +
                "        \"defaultProDiagGuide\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "\"proDiagNewUserCouponNewInit\",\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_default\"\n" +
                "        },\n" +
                "        \"reportId\": {\n" +
                "            \"duccKey\": \"pro_diag_guide_config_report\"\n" +
                "        },\n" +
                "        \"reportIdreportTypeJingZhiKang\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagOrderCheckInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_report_jingzhikang\"\n" +
                "        },\n" +
                "        \"reportIdList\": {\n" +
                "            \"duccKey\": \"pro_diag_guide_config_reportList\"\n" +
                "        },\n" +
                "        \"drugorderid\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagDrugOrderInfoInit\"\n" +
                "            ],\n" +
                "            \"throwError\": false,\n" +
                "            \"duccKey\": \"pro_diag_guide_config_drug\"\n" +
                "        },\n" +
                "        \"businessSceneCode\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagPatientInfoListInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_business_scene_code\"\n" +
                "        },\n" +
                "        \"drugskuId\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagSkuInfoInit\",\"proDiagAdviceConfigInit\"\n" +
                "                ],\n" +
                "                [\n" +
                "                    \"proDiagCategoryProductAdviseInit\"\n" +
                "                ],\n" +
                "                [\n" +
                "                    \"proDiagBeneficialByCid2Init\",\n" +
                "                    \"proDiagBeneficialByCid3Init\",\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagSkuProductAdviseInit\",\n" +
                "                    \"proDiagHaveRightInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\",\n" +
                "                    \"proDiagNewUserBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_drugskuId\"\n" +
                "        },\n" +
                "        \"drugskuIdcategorymotherBaby\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagSkuInfoInit\"\n" +
                "                ],\n" +
                "                [\n" +
                "                    \"proDiagSkuProductAdviseInit\",\n" +
                "                    \"proDiagHaveRightInit\",\n" +
                "                    \"proDiagCategoryProductAdviseInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\",\n" +
                "                    \"proDiagNewUserBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_motherBaby\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene1\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagNewUserCouponNewInit\",\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\",\n" +
                "                    \"proDiagNewUserBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene1\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene2\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagPatientInfoListInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene2\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene4\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagPatientInfoListInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene4\",\n" +
                "            \"throwError\": true\n" +
                "        },\n" +
                "        \"inquiryGuideScene5\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\",\n" +
                "                    \"proDiagNewUserBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene5\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene6\": {\n" +
                "            \"initBeans\": [\n" +
                "                \"proDiagPatientInfoListInit\"\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene6\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene7\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene7\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene8\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagCommonBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene8\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene9\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagProfessionInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene9\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene10\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagCommonBeneficialInit\",\n" +
                "                    \"proDiagSignCheckInit\",\n" +
                "                    \"proDiagOrderCheckInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene10\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene12\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagAdviceConfigInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\",\"proDiagAssignControolInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene12\"\n" +
                "        },\n" +
                "        \"inquiryGuideScene13\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagCommonBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene13\"\n" +
                "        },\"inquiryGuideScene14\": {\n" +
                "            \"asyncInitBeans\": [\n" +
                "                [\n" +
                "                   \"proDiagNewUserCouponNewInit\",\n" +
                "                    \"proDiagPatientInfoListInit\",\n" +
                "                    \"proDiagPlusBeneficialInit\"\n" +
                "                ]\n" +
                "            ],\n" +
                "            \"duccKey\": \"pro_diag_guide_config_inquiryGuideScene14\"  \n" +
                " }\n" +
                "    },\n" +
                "\n" +
                "    \"inquiryGuideScene\": [\n" +
                "        \"1\",\n" +
                "        \"2\",\n" +
                "        \"4\",\n" +
                "        \"5\",\n" +
                "        \"6\",\n" +
                "        \"7\",\n" +
                "        \"8\",\n" +
                "        \"9\",\n" +
                "        \"10\",\n" +
                "        \"12\",\n" +
                "        \"13\",\n" +
                "        \"14\"\n" +
                "    ]\n" +
                "}";

        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ProDiagGuideConstant.GUIDE_CORE_CONFIG)).
                thenReturn(json);
        final String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ProDiagGuideConstant.GUIDE_CORE_CONFIG);
        final BusinessConfig jsonObjectConfig = new JsonObjectConfig(stringConfig);

        System.out.println(JsonUtil.toJSONString(jsonObjectConfig));
        String k = ProDiagGuideConstant.PARAM_ROUTE_CONFIG+"."+"inquiryGuideScene14"+"."+ProDiagGuideConstant.PARAM_ROUTE_CONFIG_DUCC_KEY;
        String duccKey = jsonObjectConfig.getString(k);

        System.out.println(duccKey+"---"+k);

    }
}