package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.script.OrderDetailButtonFass;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/8/8 21:30
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, DuccUtil.class})
@PowerMockIgnore("javax.management.*")
public class OrderDetailButtonFassTest {
    @Mock
    private DuccUtil duccUtil;

    @InjectMocks
    private OrderDetailButtonFass orderDetailButtonFass;
    @Test
    public void checkLatestSessionFassTest() throws IllegalAccessException {
        /**
         * 此单测是为了修复线上问题，测试代码用的，并不是真正的完整单测
         */

        OrderDetailContextDTO orderDetailContextDTO = createOrderDetailContextDTO();
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();

        //判断按钮类型
        String sceneValue = "JD8888____";//查看聊天记录
        String text = "";
        //租户_businessscene_showtype_servicetype_diagnoseStatus_diagType
        int[] arr = new int[]{390,391,392,393,394,395,396};//一病多问场景值
        if(nethpDiagInfo.getInnerBusinessDataInfo() != null
                && nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene()!= null
                && ArrayUtils.contains(arr,nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene())){
            text ="JD8888__${businessScene}__";
            sceneValue = FrontParseParamterUtil.findParamAndReplace(text, JsonUtil.toJSONString(result));
        }
        System.out.println("OrderDetailButtonFass sceneValue:"+sceneValue);

    }

    private OrderDetailContextDTO createOrderDetailContextDTO() {
        String aa = "{\n" +
                "    \"logId\":\"0b198ba1ll279dn6-196657\",\n" +
                "    \"nethpDiagExtendsInfo\":{\n" +
                "        \"couponDetail\":\"[]\",\n" +
                "        \"couponSum\":0,\n" +
                "        \"created\":1691396694000,\n" +
                "        \"diagId\":222581077348237,\n" +
                "        \"diseasePic\":\"http://image.healthjd.com/nethpim/jfs/t1/113727/10/39235/53366/64d0a9d6Fe8d5f828/143cddd154fce541.jpg,http://image.healthjd.com/nethpim/jfs/t1/111961/21/36442/47758/64d0a9d8Ffdfd324e/d1eb73e52a83b7ca.jpg\",\n" +
                "        \"docFamous\":0,\n" +
                "        \"docJobType\":1,\n" +
                "        \"docPrice\":1,\n" +
                "        \"docSex\":2,\n" +
                "        \"docTitle\":1,\n" +
                "        \"drugAllergy\":\"\",\n" +
                "        \"familyIllHistory\":\"\",\n" +
                "        \"foodAllergy\":\"\",\n" +
                "        \"habit\":\"\",\n" +
                "        \"id\":375118054,\n" +
                "        \"modified\":1691396789000,\n" +
                "        \"orderId\":275296161749,\n" +
                "        \"ownIllHistory\":\"\",\n" +
                "        \"patientData\":\"{}\",\n" +
                "        \"picInfos\":[\n" +
                "            {\n" +
                "                \"originalPicInfoDTO\":{\n" +
                "                    \"originalUrl\":\"https://image-orig.jd.com/jdh-nethp-image/6283849396190904410.jpeg?Expires=3838880213&AccessKey=pLQaNd50wk0o5cAU&Signature=fQsvj4Xbee4fkemQ6ySFecXbuSA%3D\",\n" +
                "                    \"picHigh\":1792,\n" +
                "                    \"picWide\":828\n" +
                "                },\n" +
                "                \"picKey\":\"6283849396190904410.jpeg\",\n" +
                "                \"smallPicInfoDTO\":{\n" +
                "                    \"compressUrl\":\"jfs/t1/113727/10/39235/53366/64d0a9d6Fe8d5f828/143cddd154fce541.jpg\",\n" +
                "                    \"originalUrl\":\"https://image.healthjd.com/nethpim/jfs/t1/113727/10/39235/53366/64d0a9d6Fe8d5f828/143cddd154fce541.jpg\",\n" +
                "                    \"picHigh\":1200,\n" +
                "                    \"picWide\":554\n" +
                "                }\n" +
                "            },\n" +
                "            {\n" +
                "                \"originalPicInfoDTO\":{\n" +
                "                    \"originalUrl\":\"https://image-orig.jd.com/jdh-nethp-image/6283849471574835290.jpeg?Expires=3838880214&AccessKey=pLQaNd50wk0o5cAU&Signature=HhFwxpppbdn5l3TSznphKTayWTs%3D\",\n" +
                "                    \"picHigh\":1792,\n" +
                "                    \"picWide\":828\n" +
                "                },\n" +
                "                \"picKey\":\"6283849471574835290.jpeg\",\n" +
                "                \"smallPicInfoDTO\":{\n" +
                "                    \"compressUrl\":\"jfs/t1/111961/21/36442/47758/64d0a9d8Ffdfd324e/d1eb73e52a83b7ca.jpg\",\n" +
                "                    \"originalUrl\":\"https://image.healthjd.com/nethpim/jfs/t1/111961/21/36442/47758/64d0a9d8Ffdfd324e/d1eb73e52a83b7ca.jpg\",\n" +
                "                    \"picHigh\":1200,\n" +
                "                    \"picWide\":554\n" +
                "                }\n" +
                "            }\n" +
                "        ],\n" +
                "        \"receptionDocFamous\":0,\n" +
                "        \"receptionDocIdcode\":\"110520400000888\",\n" +
                "        \"receptionDocJobType\":1,\n" +
                "        \"receptionDocPrice\":3,\n" +
                "        \"receptionDocSex\":1,\n" +
                "        \"receptionDocTitle\":3,\n" +
                "        \"receptionThirdDoctorId\":\"291012860484\",\n" +
                "        \"status\":1,\n" +
                "        \"thirdDoctorId\":\"348912712803\",\n" +
                "        \"userIp\":\"11.79.25.51\",\n" +
                "        \"venderId\":8888\n" +
                "    },\n" +
                "    \"nethpDiagInfo\":{\n" +
                "        \"businessData\":\"{\\\"departmentName\\\":\\\"皮肤科\\\",\\\"diseaseQuestion\\\":\\\"症状描述：皮肤毛孔粗大 t区出油很快  额头脸颊毛孔大鼻子黑头好多 用了护肤品没有用 \\\",\\\"departmentCode\\\":7300035,\\\"title\\\":\\\"开药\\\",\\\"triageId\\\":\\\"WMRPIPOd3tjiprOwNbhNC\\\",\\\"submitSkuNum\\\":1}\",\n" +
                "        \"businessIdentification\":\"0000000000\",\n" +
                "        \"businessStatus\":0,\n" +
                "        \"businessType\":25,\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"channel\":11,\n" +
                "        \"created\":1691396694000,\n" +
                "        \"diagLimitTimes\":30,\n" +
                "        \"diagType\":40025,\n" +
                "        \"diagnoseEndCode\":21,\n" +
                "        \"diagnoseEndReason\":\"完成诊断\",\n" +
                "        \"diagnoseEndTime\":1691396882000,\n" +
                "        \"diagnoseStartTime\":1691396789000,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"开药。症状描述：皮肤毛孔粗大 t区出油很快  额头脸颊毛孔大鼻子黑头好多 用了护肤品没有用 \",\n" +
                "        \"doctorId\":348912712803,\n" +
                "        \"doctorName\":\"医患问答\",\n" +
                "        \"evaluated\":false,\n" +
                "        \"evaluatedInteger\":0,\n" +
                "        \"firstDepartmentCode\":13,\n" +
                "        \"firstDepartmentName\":\"中医科\",\n" +
                "        \"hasRx\":false,\n" +
                "        \"hasRxInteger\":0,\n" +
                "        \"hospitalCode\":15210153608,\n" +
                "        \"hospitalName\":\"银川京东互联网医院\",\n" +
                "        \"id\":375746136,\n" +
                "        \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":390,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliation\\\":3,\\\"affiliationName\\\":\\\"京东互医\\\",\\\"id\\\":437974},{\\\"affiliation\\\":28,\\\"affiliationName\\\":\\\"名医汇\\\",\\\"id\\\":1024856},{\\\"affiliation\\\":4,\\\"affiliationName\\\":\\\"百度\\\",\\\"id\\\":1026900},{\\\"affiliation\\\":40,\\\"affiliationName\\\":\\\"搜狗项目\\\",\\\"id\\\":1080516},{\\\"affiliation\\\":70,\\\"affiliationName\\\":\\\"360健康\\\",\\\"id\\\":1106362},{\\\"affiliation\\\":64,\\\"affiliationName\\\":\\\"袋鼠健康\\\",\\\"id\\\":1117809},{\\\"affiliation\\\":405,\\\"affiliationName\\\":\\\"播种网\\\",\\\"id\\\":1138999},{\\\"affiliation\\\":434,\\\"affiliationName\\\":\\\"武汉积缕科技有限公司（问大夫）\\\",\\\"id\\\":1334883},{\\\"affiliation\\\":436,\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"id\\\":1372248},{\\\"affiliation\\\":722,\\\"affiliationName\\\":\\\"腾讯医疗健康(深圳)有限公司\\\",\\\"id\\\":1470071}],\\\"doctorPartnerData\\\":{},\\\"initialLimitTimes\\\":30,\\\"isTrade\\\":12,\\\"mediaFlag\\\":{},\\\"payTimeOut\\\":86400,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"triageDepCode\\\":\\\"7300035\\\"},\\\"price\\\":1.00,\\\"realDoctorName\\\":\\\"焦斌\\\",\\\"receptionPin\\\":\\\"jd_7f7af098973e1\\\",\\\"sceneCode\\\":\\\"appDoubleAQA\\\",\\\"sid\\\":\\\"dyf6-de533429c95011dfb712e331f194f21b\\\",\\\"sidStyle\\\":13,\\\"submitOrgId\\\":\\\"0\\\",\\\"waitDiagTime\\\":2880}\",\n" +
                "        \"innerBusinessDataInfo\":{\n" +
                "            \"autoReferral\":1,\n" +
                "            \"businessGraySign\":\"00000000\",\n" +
                "            \"businessScene\":390,\n" +
                "            \"customerTags\":[\n" +
                "\n" +
                "            ],\n" +
                "            \"doctorAffiliationList\":[\n" +
                "                {\n" +
                "                    \"affiliationName\":\"京东互医\",\n" +
                "                    \"affiliation\":3,\n" +
                "                    \"id\":437974\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"名医汇\",\n" +
                "                    \"affiliation\":28,\n" +
                "                    \"id\":1024856\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"百度\",\n" +
                "                    \"affiliation\":4,\n" +
                "                    \"id\":1026900\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"搜狗项目\",\n" +
                "                    \"affiliation\":40,\n" +
                "                    \"id\":1080516\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"360健康\",\n" +
                "                    \"affiliation\":70,\n" +
                "                    \"id\":1106362\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"袋鼠健康\",\n" +
                "                    \"affiliation\":64,\n" +
                "                    \"id\":1117809\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"播种网\",\n" +
                "                    \"affiliation\":405,\n" +
                "                    \"id\":1138999\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\n" +
                "                    \"affiliation\":434,\n" +
                "                    \"id\":1334883\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\n" +
                "                    \"affiliation\":436,\n" +
                "                    \"id\":1372248\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"腾讯医疗健康(深圳)有限公司\",\n" +
                "                    \"affiliation\":722,\n" +
                "                    \"id\":1470071\n" +
                "                }\n" +
                "            ],\n" +
                "            \"doctorPartnerData\":{\n" +
                "\n" +
                "            },\n" +
                "            \"initialLimitTimes\":30,\n" +
                "            \"isTrade\":12,\n" +
                "            \"mediaFlag\":{\n" +
                "\n" +
                "            },\n" +
                "            \"payTimeOut\":86400,\n" +
                "            \"persistenceType\":\"1\",\n" +
                "            \"preTriageBusinessData\":{\n" +
                "                \"triageDepCode\":\"7300035\"\n" +
                "            },\n" +
                "            \"price\":1,\n" +
                "            \"realDoctorName\":\"焦斌\",\n" +
                "            \"receptionPin\":\"jd_7f7af098973e1\",\n" +
                "            \"sceneCode\":\"appDoubleAQA\",\n" +
                "            \"sid\":\"dyf6-de533429c95011dfb712e331f194f21b\",\n" +
                "            \"sidStyle\":13,\n" +
                "            \"submitOrgId\":\"0\",\n" +
                "            \"waitDiagTime\":2880\n" +
                "        },\n" +
                "        \"modified\":1691396882000,\n" +
                "        \"needRx\":false,\n" +
                "        \"needRxInteger\":0,\n" +
                "        \"operator\":false,\n" +
                "        \"orderDueSum\":1,\n" +
                "        \"orderId\":275296161749,\n" +
                "        \"orderSettlePrice\":0,\n" +
                "        \"orderSum\":1,\n" +
                "        \"orderTime\":1691396694000,\n" +
                "        \"orderType\":135,\n" +
                "        \"patientAgeString\":\"\",\n" +
                "        \"patientName\":\"匿名用户\",\n" +
                "        \"payStatus\":82,\n" +
                "        \"payTime\":1691396779000,\n" +
                "        \"payType\":4,\n" +
                "        \"paymentTimeoutCountdown\":0,\n" +
                "        \"platformDiagId\":222581077348237,\n" +
                "        \"receptionDoctorId\":292611780899,\n" +
                "        \"receptionDoctorName\":\"焦斌\",\n" +
                "        \"receptionDoctorPin\":\"jd_7f7af098973e1\",\n" +
                "        \"receptionFirstDepartmentCode\":4,\n" +
                "        \"receptionFirstDepartmentName\":\"皮肤性病科\",\n" +
                "        \"receptionHospitalCode\":15010078550,\n" +
                "        \"receptionHospitalName\":\"安顺市人民医院\",\n" +
                "        \"receptionSecondDepartmentCode\":7300035,\n" +
                "        \"receptionSecondDepartmentName\":\"皮肤科\",\n" +
                "        \"receptionSkuId\":9609848,\n" +
                "        \"rxStatus\":0,\n" +
                "        \"secondDepartmentCode\":7300037,\n" +
                "        \"secondDepartmentName\":\"中医内科\",\n" +
                "        \"serviceType\":4,\n" +
                "        \"sid\":\"dyf6-de533429c95011dfb712e331f194f21b\",\n" +
                "        \"skuId\":100044967347,\n" +
                "        \"status\":1,\n" +
                "        \"subsystemDiagSource\":9,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"topicType\":1,\n" +
                "        \"userPhone\":\"17570833695\",\n" +
                "        \"userPin\":\"jd_XIqjKiHjpmDI\",\n" +
                "        \"venderId\":8888,\n" +
                "        \"version\":6\n" +
                "    },\n" +
                "    \"orderDetailModuleDTO\":{\n" +
                "        \"orderDetailConfig\":{\n" +
                "            \"orderDetailFloor\":[\n" +
                "                \"orderDetailOrderInfo\",\n" +
                "                \"orderDetailDoctorInfo\",\n" +
                "                \"orderDetailButtonFass\",\n" +
                "                \"OrderDetailBeneficialInfoFass\",\n" +
                "                \"OrderDetailContentScript\",\n" +
                "                \"OrderRecommendDoctorFlagScript\",\n" +
                "                \"FrontFassHeadTitleMapBuild\",\n" +
                "                \"FrontFassDiagRecordButton\",\n" +
                "                \"FrontFassDiagInfoInMain\"\n" +
                "            ]\n" +
                "        },\n" +
                "        \"orderDetailModuleList\":[\n" +
                "            \"orderDetailOrderInfo\",\n" +
                "            \"orderDetailDoctorInfo\",\n" +
                "            \"orderDetailButtonFass\",\n" +
                "            \"OrderDetailBeneficialInfoFass\",\n" +
                "            \"OrderDetailContentScript\",\n" +
                "            \"OrderRecommendDoctorFlagScript\",\n" +
                "            \"FrontFassHeadTitleMapBuild\",\n" +
                "            \"FrontFassDiagRecordButton\",\n" +
                "            \"FrontFassDiagInfoInMain\"\n" +
                "        ],\n" +
                "        \"pin\":\"jd_XIqjKiHjpmDI\"\n" +
                "    },\n" +
                "    \"orderDetailParam\":{\n" +
                "        \"orderId\":275296161749,\n" +
                "        \"userPin\":\"jd_XIqjKiHjpmDI\"\n" +
                "    },\n" +
                "    \"result\":{\n" +
                "        \"businessType\":25,\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"diagType\":40025,\n" +
                "        \"diagnoseEndCode\":21,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"开药。症状描述：皮肤毛孔粗大 t区出油很快  额头脸颊毛孔大鼻子黑头好多 用了护肤品没有用 \",\n" +
                "        \"doctorId\":348912712803,\n" +
                "        \"doctorName\":\"医患问答\",\n" +
                "        \"evaluated\":false,\n" +
                "        \"extendMap\":{\n" +
                "\n" +
                "        },\n" +
                "        \"hasDiagRecord\":false,\n" +
                "        \"hospitalName\":\"银川京东互联网医院\",\n" +
                "        \"orderId\":275296161749,\n" +
                "        \"orderSum\":1,\n" +
                "        \"patientName\":\"匿名用户\",\n" +
                "        \"payStatus\":82,\n" +
                "        \"paymentTimeoutCountdown\":0,\n" +
                "        \"receptionDoctorId\":292611780899,\n" +
                "        \"secondDepartmentCode\":7300037,\n" +
                "        \"serviceType\":4,\n" +
                "        \"businessScene\":390,\n" +
                "        \"tenantType\":\"JD8888\"\n" +
                "    }\n" +
                "}";
        OrderDetailContextDTO doctorServiceInfoConfig = JsonUtil.parseObject(aa, new TypeReference<OrderDetailContextDTO>() {});
        return doctorServiceInfoConfig;
    }
    @Test
    public static void main(String[] args) {
        int count = 10000000;
        Map<String,String> map = new HashMap<>();
        List<Integer> list = new CopyOnWriteArrayList<>();
        Thread thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int j = 0; j < count; j++) {
                    map.put("123"+j,"123"+j);
//                        list.add(i);
                }
            }
        }, "thread 001");
        thread1.start();

        Thread thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < count; i++) {
                    String s = JsonUtil.toJSONString(map);
                }
            }
        }, "thread 002");
        thread2.start();



    }

}
