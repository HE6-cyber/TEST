package com.jd.newnethp.diag.front.center.test;

import com.google.common.collect.Sets;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationItemDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.impl.DiagnosisAtNightServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.evaluate.client.dto.EvaluationDiagClientParam;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

/**  夜间速诊2期单元测试
 * @Description:
 * @Author liliting1
 * @Date 2022/7/21 10:23 上午
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(DiagnosisAtNightServiceImpl.class)
public class DiagAtNightJunitTestCase {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DiagAtNightJunitTestCase.class);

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

    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Mock
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Mock
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Mock
    private DoctorSearchRpc doctorSearchRpc;

    @Mock
    private JimRedisService jimRedisService;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Test
    public  void testGetDiagnosisAtNightTag() throws ParseException {
        String userPin = "java部落";
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_TAG)).thenReturn("{\"plus\":{\"type\":1,\"desc\":\"PLUS 立减9.9元\"},\"newUser\":{\"type\":2,\"desc\":\"新人首单 立减9.9元\"},\"other\":{\"type\":3,\"desc\":\"最高可享受 8.5折优惠\"}}");
        final DiagnosisAtNightTagDTO diagnosisAtNightTag = diagnosisAtNightService.getDiagnosisAtNightTag(userPin);
        Assert.assertEquals("3", diagnosisAtNightTag.getType().toString());

    }

    @Test
    public  void testGetDiagnosisAtNightPop() throws ParseException {
        String userPin = "java部落";

        Assert.assertFalse(patientPlusService.isPlus(userPin));
        Assert.assertFalse(orderRightsExportRpc.isNewUser(userPin));

        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_COUPON_POP_CONFIG)).thenReturn("{\"plus\":{\"type\":1,\"activityType\":75,\"activityId\":942764808198276,\"tenantType\":\"JD8888\",\"backGroundImageUrl\":\"https://image.healthjd.com/imagetools/jfs/t1/61411/26/19375/11547/62cb8ec4E0ec6aaad/49d522cb4152102c.png\"},\"newUser\":{\"type\":2,\"activityType\":74,\"activityId\":942766827591816,\"tenantType\":\"JD8888\",\"backGroundImageUrl\":\"https://image.healthjd.com/imagetools/jfs/t1/9608/33/18540/15349/62cb8ec4Ed830a33d/5911c1b8ca788eed.png\"},\"other\":{\"type\":3,\"activityType\":73,\"activityId\":941224541948933,\"tenantType\":\"JD8888\",\"backGroundImageUrl\":\"https://image.healthjd.com/imagetools/jfs/t1/53221/19/19966/10450/62cb8ec3E8ffc3d1d/59da55c3976f28f4.png\"}}");
        ActivityQueryParam activityQueryParam  = new ActivityQueryParam();
        activityQueryParam.setActivityType(73);
        activityQueryParam.setTenement("JD8888");
        List<ActivityInfoDTO> list = new ArrayList<>();
        ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(941224541948933l);
        List<CouponTemplateDTO> couponTemplateDTOS = new ArrayList<>();
        CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setActivityKey("FP_zvpeiwg");
        couponTemplateDTO.setBatchId(882538253l);
        couponTemplateDTO.setCouponKind(1);
        couponTemplateDTO.setCouponStyle(0);
        String d = "2022-08-05 23:59:59";
        Date date = DateUtil.parseDate(d,"yyyy-MM-dd HH:mm:ss");
        couponTemplateDTO.setAbsValidityEndTime(date);
        couponTemplateDTO.setQuota(39d);
        couponTemplateDTO.setEffectiveDays(7);
        couponTemplateDTO.setCouponTitle("6.14-7.29夜间速诊满39减2优惠券40张（测试）");
        String s = "2022-06-14 00:00:00";
        Date start = DateUtil.parseDate(s,"yyyy-MM-dd HH:mm:ss");
        couponTemplateDTO.setAbsValidityStartTime(start);
        couponTemplateDTOS.add(couponTemplateDTO);
        activityInfoDTO.setCouponTemplates(couponTemplateDTOS);
        list.add(activityInfoDTO);
        PowerMockito.when(deductionInfoRpc.getActivityByType(activityQueryParam)).thenReturn(list);
        final DiagnosiAtNightCouponDTO diagnosisAtNightPop = diagnosisAtNightService.getDiagnosisAtNightPop(userPin);
        System.out.println(JsonUtil.toJSONString(diagnosisAtNightPop));
        Assert.assertFalse(diagnosisAtNightPop.getIsPop());
    }

    @Test
    public  void testGetServiceFeature() throws ParseException {
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_FEATURE)).thenReturn("{\"title\":\"服务快捷有保障\",\"subTitle\":\"流程简便、响应迅速、未接诊全额退款\"" +
                ",\"diagnosiAtNightServiceStepDTOS\":[{\"stepTitle\":\"01.便捷填写\",\"stepContent\":\"一键选择病情，快速完成病情收集\"},{\"stepTitle\":\"02.快速接诊\",\"stepContent\":\"医生接诊后立即电话呼入\"},{\"stepTitle\":\"03.实时咨询\",\"stepContent\":\"15分钟内给出解决方案\"}]}");
        final DiagnosiAtNightServiceInfoDTO serviceFeature = diagnosisAtNightService.getServiceFeature(1);
        System.out.println(JsonUtil.toJSONString(serviceFeature));
    }

    @Test
    public  void testGetServiceAbility() throws ParseException {
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_ABILITY)).thenReturn("{\"title\":\"专属夜班医生实时在线\",\"subTitle\":\"二甲主治及以上医生、10年+临床诊疗经验\"," +
                "\"doctorPins\":[\"jd_71fc9cc2f9efd\",\"jd_7ede9a6de2885\",\"jd_579f24b7ba641\",\"宋文然123\",\"jd_661e7ed1f6067\",\"928616954-734262\"" +
                ",\"1299962823-447977\",\"whfrose\",\"24495528-21064242\",\"jd_640e1af44a73c\",\"jd_7697179da424d\",\"yyczx\",\"jd_6d7ea6f6ebb08\",\"jd_66d5bb57b4663\",\"sjunsheng\",\"wdqUrnjBsWkVwI\",\"jd_ayBAfsxGmjSl\"" +
                ",\"jd_6438db2b13675\",\"jd_6e5000b2fe4d6\",\"wdwUyeuHVnbdrg\",\"15810437920_p\",\"hefan1112\",\"jd_48be455eb5899\",\"jd_6982750e41f7f\",\"t510301804\",\"jd_7cfdcb6b0e883\",\"铃木俊杰88\",\"lkpji9\",\"jd_67d5c35f14e93\",\"wdDPYzJUqhHCdA\",\"wondermore\",\"jenchia\",\"doctorwxq\",\"fengyelfqjd\",\"jd_jzTAmFMJdRlB\",\"jd_53821c5a3200c\",\"caper520\",\"15841389211_p\",\"jd_6ad3729ba65ac\",\"473909857_m\",\"326860335_m\",\"13476045781_p\",\"hejunyan9\",\"jd_62f94b081a425\",\"jd_5d76d576d505e\",\"jd_495bfdcacac6a\",\"jd_SxJiTadXEaQA\",\"251476019-856716\",\"jd_53cd42d8b6cdc\",\"jd_7e652e9577618\",\"jd_4c695bb32915d\",\"91475088-141101\",\"676271445_m\",\"jd_5c0e01cb4b791\",\"jd_BMSGmUockytP\",\"jd_4c6404501a08c\",\"wdtCDKvNoIFJWl\",\"zch275\",\"1235778053-178611\",\"jd_7c0ae46bdf72c\",\"jd_605a9fb38d1d7\",\"t6226283\",\"jzzxyyws\",\"tjmgq\",\"jd_oYeXVrWNyBxt\",\"jd_41851b6fab816\",\"jd_7c5f8a4510cf7\",\"jd_wDSHRimtfVuV\",\"sjw99\",\"jd_7190b11146dae\",\"chaiqingfa\",\"jd_6827ce942f863\",\"jd_dkltLkfyouRZ\",\"jd_EWgOZvORtutb\",\"wangying_0615\",\"jd_463896fda0d95\",\"猎人联盟568\",\"jdynxz\",\"1268989348-331121\",\"jd_ABDwWiPvrbzW\",\"jd_7a756633af5a8\",\"jd_441c65bb3f85a\",\"jd_570ee1a626a98\",\"cdzylcs\",\"jd_vcGoxwEscMiA\",\"frxz147\",\"6133623203\",\"lceywanglei\",\"jd_5744600723873\",\"想家的我-王海涛\",\"jd_47874f47055a4\",\"jd_57ddba522f511\",\"jd_7ac36a9a7319b\",\"jd_5ac70a9776fb5\",\"zhixuping\",\"pluto2002\",\"jd_qaZNSflUfUdy\",\"jd_7277b3c30bef5\",\"maocodan\",\"295694382-222310\",\"jd_6b99a450b4687\",\"jd_AFczMWTCFVAF\",\"jd_70c4337de225a\",\"jd_73bd243caab9c\",\"jd_DnPjeBbktWQn\",\"jd_72fc908abc7d0\",\"ylpingo\",\"baichaoyang119\",\"jd_ixhSQPhqLsvH\",\"545443487_m\",\"q57456051\",\"jd_65dec26f93627\",\"d18774770824\",\"13181818161_p\",\"jd_touOKniIDEqJ\",\"245794967-335905\",\"jd_7422b2615af50\",\"jd_70d757ede037d\",\"低调哥哥513\",\"jd_ZLfcYfQmdbtr\",\"jd_wlLcAiBGbcNA\",\"jd_7233b9816e077\",\"jd_jPBIHLNyuIgd\",\"jd_66dc88bfd1a24\",\"jd_52af2a2638280\",\"13627343766_p\",\"jd_4eb0ea4add992\",\"jd_72a4199ac1796\",\"jd_JGDdrWQxviEc\",\"15134998063_p\",\"15279692498_p\"]}");
        Map<String,Object>  jsonMap = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_ABILITY));
        List<DiagnosiAtNightServiceDoctorInfoDTO> list = new ArrayList<>(10);
        Random random = new Random();
        List<String> doctors = (List<String>) jsonMap.get("doctorPins");

        for (int i = 0; i < 10; i++) {
            int index = random.nextInt(doctors.size());
            String doctorPin = doctors.get(index);
            DoctorBaseDTO doctorBaseDTO = new DoctorBaseDTO();
            doctorBaseDTO.setDocTitleName("副主任医师");
            doctorBaseDTO.setDocName("丰丹");
            doctorBaseDTO.setDepartName("妇产科");
            doctorBaseDTO.setDocHeadPic("jfs/t1/178901/8/19970/57469/611c50c1E0f08edcd/ca68363acd679bee.jpg");
            doctorBaseDTO.setDocId(289311696856l);
            PowerMockito.when(doctorInfoForSearchExportServiceRpc.queryDoctorInfoByPin(doctorPin)).thenReturn(doctorBaseDTO);

            DiagnosiAtNightServiceDoctorInfoDTO diagnosiAtNightServiceDoctorInfoDTO = new DiagnosiAtNightServiceDoctorInfoDTO();
            diagnosiAtNightServiceDoctorInfoDTO.setDoctorName(doctorBaseDTO.getDocName());
            diagnosiAtNightServiceDoctorInfoDTO.setDoctorTitle(doctorBaseDTO.getDocTitleName());
            diagnosiAtNightServiceDoctorInfoDTO.setDepartmentName(doctorBaseDTO.getDepartName());
            diagnosiAtNightServiceDoctorInfoDTO.setDoctorPicUrl(doctorBaseDTO.getDocHeadPic());
            diagnosiAtNightServiceDoctorInfoDTO.setDoctorBelongHospitalName(doctorBaseDTO.getHospitalName());
            diagnosiAtNightServiceDoctorInfoDTO.setDoctorDetailUrl("https://m.healthjd.com/doctor/"+doctorBaseDTO.getDocId());
            list.add(diagnosiAtNightServiceDoctorInfoDTO);
        }
        DiagnosiAtNightServiceAbilityDTO diagnosiAtNightServiceAbilityDTO = new DiagnosiAtNightServiceAbilityDTO();
        diagnosiAtNightServiceAbilityDTO.setDiagnosiAtNightServiceDoctorInfoDTOS(list);
        diagnosiAtNightServiceAbilityDTO.setTitle((String) jsonMap.get("title"));
        diagnosiAtNightServiceAbilityDTO.setSubTitle((String) jsonMap.get("subTitle"));

        System.out.println(JsonUtil.toJSONString(diagnosiAtNightServiceAbilityDTO));
    }

    @Test
    public  void testGetUserEvaluate() throws ParseException {
        String userPin = "java部落";
        String tenantId = "JD8888";
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_ORDERS_LIST)).thenReturn("[248950276365,249024344166,245174344314,249012730955,249016540838," +
                "249003304098,249003552673,245148078527,249009302761,245157439448,249017561578,249014737513,248947013292,245163187699,249006249987,249018256966," +
                "249016725226,249011391978,245159902013,245167347927,249012648992,245171176666,248954492302,249022161799,245150967025,245162336210,249005791525,248937325773,245153849078,245157653212,245147093339,249014628711,249009725191,249006773509,249010588133,249014597895,249019373511,245124068638,245166915645,245168781918,249000872865,245176053628,245158974418,249000723683,245149991991,244787723739,245161452528,249008180002,245145991255,248992761730,245167825361,245154199736,249010346635,245170208917,245147659957,248999719235,249009567140,245130111316,245166130783,245161874492,245161495156,245142853138,248876164198,248972353569,245165879260,249025078533,245157901168,249018225125,248942467759,245147334037,249005645482,249000419497]");
        EvaluationDiagClientParam param = new EvaluationDiagClientParam();
        param.setOrderIds(Sets.newHashSet(JsonUtil.parseArray(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_ORDERS_LIST),Long.class)));
        param.setTenantId(tenantId);
        param.setUserPin(userPin);
        List<DoctorEvaluationDTO> list = new ArrayList<>();
        DoctorEvaluationDTO doctorEvaluationDTO = new DoctorEvaluationDTO();
        doctorEvaluationDTO.setDoctorId(300211938030l);
        doctorEvaluationDTO.setContent("王医生非常亲切，回复及时～解除了我的顾虑，很感谢～");

        DoctorEvaluationDTO doctorEvaluationDTO2 = new DoctorEvaluationDTO();
        doctorEvaluationDTO2.setDoctorId(323212332114l);
        doctorEvaluationDTO2.setContent("态度好，工作认真负责");

        DoctorEvaluationDTO doctorEvaluationDTO3 = new DoctorEvaluationDTO();
        doctorEvaluationDTO3.setDoctorId(295311827308l);
        list.add(doctorEvaluationDTO);
        list.add(doctorEvaluationDTO2);
        list.add(doctorEvaluationDTO3);
        doctorEvaluationDTO3.setContent("唐大夫回复的非常好，耐心细致的给了建议，又及时，非常满意，感谢您，祝您身体健康，工作顺利，");
        PowerMockito.when(doctorEvaluationRemoteService.getDoctorEvaluationByOrderIds(param)).thenReturn(list);
        List<Long> doctorIds = list.stream().map(DoctorEvaluationDTO::getDoctorId).collect(Collectors.toList());
        List<DoctorInfoClientDTO> list1 = new ArrayList<>();
        DoctorInfoClientDTO dto1 = new DoctorInfoClientDTO();
        dto1.setDocId(323212332114l);
        dto1.setDocName("张强");
        dto1.setDocHeadPic("jfs/t1/210214/33/17042/254373/6204c1a2Eb9c4284c/e2bd3c0d002110ef.png");
        dto1.setSecondDepartId(7300223l);
        dto1.setSecondDepartName("精神心理科");
        dto1.setHospitalId(15810912802l);

        DoctorInfoClientDTO dto2 = new DoctorInfoClientDTO();
        dto2.setDocId(323212332114l);
        dto2.setDocName("王轩");
        dto2.setDocHeadPic("jfs/t1/210214/33/17042/254373/6204c1a2Eb9c4284c/e2bd3c0d002110ef.png");
        dto2.setSecondDepartId(7300084l);
        dto2.setSecondDepartName("妇科");
        dto2.setHospitalId(16512475638l);
        list1.add(dto1);
        list1.add(dto2);
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByIdList(doctorIds,tenantId)).thenReturn(list1);

        final List<DoctorEvaluationItemDTO> userEvaluate = diagnosisAtNightService.getUserEvaluate(userPin, tenantId);

        System.out.println(JsonUtil.toJSONString(userEvaluate));
    }

    @Test
    public  void testIsNight()  {
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DIAG_AT_NIGHT_SERVICE_TIME_RANGE)).thenReturn("{\"startTime\":\"15:00\",\"endTime\":\"08:00\"}");
        Boolean result =   diagnosisAtNightService.isInNight();
        System.out.println(result);

    }

    @Test
    public  void testRecommendServiceAtDayTime(){
       PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_IN_DAYTIME_DOCUMENT)).thenReturn("{\"recommendServiceTitle\":\"为您推荐以下服务\",\"diagAtNightServiceTimeDesc\":\"夜间急诊服务在20:00-07:00间开诊\"" +
               ",\"doctorDiagTitle\":\"秒问京医\",\"doctorDiagTitleTag\":\"自营医生\",\"doctorDiagDesc\":\"秒级响应.已接诊100万+患者.服务好评率98%以上\",\"buttonName\":\"立即问诊\",\"imageUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/1878/8/19373/29541/62d4d130Eb5275bee/5040332a07c47d33.png\",\"jumpUrl\":\"https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&saveSession=true?hy_entry=Night_pic\",\"skuId\":9067092}");
      PowerMockito.when(orderServiceRpc.getSkuJdPrice(9067092l)).thenReturn(BigDecimal.valueOf(19.9))  ;
      final DiagAtNightTrafficDistributionDTO diag = diagnosisAtNightService.recommendServiceAtDayTime();
      System.out.println(JsonUtil.toJSONString(diag));

    }

    @Test
    public  void test(){
        for (int i = 0; i < 10; i++) {
            int num = new Random().nextInt(132);
            System.out.println(i+"---"+num);
            if (num%2 == 0){
                --i;
                continue;
            }
            System.out.println("result:"+i+"---"+num);
        }
    }



}