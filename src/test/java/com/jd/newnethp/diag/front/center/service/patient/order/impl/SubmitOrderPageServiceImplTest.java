package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.fastjson.JSON;
import com.jd.health.triage.api.domain.IntentResultBo;
import com.jd.medicine.b2c.app.domain.nethp.response.DrugAvailableResponse;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.showskuinfocard.CardLevelInfoResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.showskuinfocard.CardLevelResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SubmitOrderRepCheckResultDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.impl.GrayscaleServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl.IsAppointBusinessSceneImpl;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl.IsCanOpenRxImpl;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl.IsHaveBuyDrugIntentImpl;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.impl.UserAccountForAppExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.SubmitOrderCardServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.NethpPrescriptDrugQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.IntentRecognitionServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.impl.UserInfoSDKServiceImpl;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuResultDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.DrugCommodityInfoInnerData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.PreTriageBusinessData;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/29 13:47
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SubmitOrderPageServiceImplTest extends TestCase {

    @Mock
    private OrderServiceRpcImpl orderServiceRpcImpl;
    @Mock
    private ProductInfoRpc productInfoRpc;

    @Mock
    private AddressInfoExportRpc addressInfoExportRpc;
    @Mock
    private NethpPrescriptDrugQueryExportRpc nethpPrescriptDrugQueryExportRpc;
    @Mock
    private IntentRecognitionServiceRpc intentRecognitionServiceRpc;

    @InjectMocks
    private IsAppointBusinessSceneImpl isAppointBusinessSceneImpl1;
    @InjectMocks
    private IsCanOpenRxImpl isCanOpenRxImpl1;
    @InjectMocks
    private IsHaveBuyDrugIntentImpl isHaveBuyDrugIntentImpl1;

    @InjectMocks
    private SubmitOrderPageServiceImpl submitOrderPageService;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private UserAccountForAppExportServiceRpcImpl userAccountForAppExportServiceRpc;
    /**
     * 通用订单列表服务
     */
    @Mock
    private CommonOrderListServiceImpl commonOrderListService;

    /**
     */
    @Mock
    private GrayscaleServiceImpl grayscaleService;

    /**
     */
    @Mock
    private UserInfoSDKServiceImpl userInfoSDKService;




    private String getStringConfig() {
        return "{\"param\":{\"businessScene\":{\"6\":{\"diagOrderListQueryParam\":[6]},\"54\":{\"diagOrderListQueryParam\":[280,183,54]},\"183\":{\"diagOrderListQueryParam\":[280,183,54]},\"280\":{\"diagOrderListQueryParam\":[280,183,54]},\"348\":{\"diagOrderListQueryParam\":[348]}}},\"result\":{\"resultRule\":\"let diagBusinessScene = innerBusinessDataInfo.businessScene;let relueDiagBusinessSceneList = tuple(280, 183, 54);if (nil == diagBusinessScene) {return false;}if (348 == diagBusinessScene) {return true;} let preTriageBusinessData = innerBusinessDataInfo.preTriageBusinessData; if (6 == diagBusinessScene) { if (nil != preTriageBusinessData) {if (nil != triageDepCode && triageDepCode == preTriageBusinessData.triageDepCode) {return true;}return false;}}elsif(nil != skuId && include(relueDiagBusinessSceneList, diagBusinessScene)) {let drugCommodityInfoInnerData = innerBusinessDataInfo.drugCommodityInfoInnerData;if (nil != drugCommodityInfoInnerData && nil != drugCommodityInfoInnerData.skudId) {if (skuId == drugCommodityInfoInnerData.skudId) { return true;}}}return false;\",\"resultObj\":{\"content\":\"当前有相似订单，请确认是否继续下单？或查看历史订单\",\"tipType\":1,\"buttonDTOList\":[{\"btnContent\":\"历史订单\",\"action\":1,\"openUrl\":\"http://sdfasdfsfs.com\"},{\"btnContent\":\"继续下单\",\"action\":1,\"openUrl\":\"http://sdfasdfsfs.com\"}]}}}";
    }

    private List<NethpDiagInfo> getNethpDiagInfos() {
        List<NethpDiagInfo> nethpDiagInfos = new ArrayList<>();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        nethpDiagInfo.setPlatformDiagId(123445L);
        nethpDiagInfo.setUserPin("王二狗");
        InnerBusinessData innerBusinessDataInfo = new InnerBusinessData();
        innerBusinessDataInfo.setBusinessScene(6);
        PreTriageBusinessData preTriageBusinessData = new PreTriageBusinessData();
        preTriageBusinessData.setTriageDepCode("12");
        innerBusinessDataInfo.setPreTriageBusinessData(preTriageBusinessData);
        DrugCommodityInfoInnerData drugCommodityInfoInnerData = new DrugCommodityInfoInnerData();
        drugCommodityInfoInnerData.setSkudId(12L);
        innerBusinessDataInfo.setDrugCommodityInfoInnerData(drugCommodityInfoInnerData);
        nethpDiagInfo.setInnerBusinessData(JSON.toJSONString(innerBusinessDataInfo));
        nethpDiagInfos.add(nethpDiagInfo);
        return nethpDiagInfos;
    }





    private List<UserBeneficialDTO> getUserBeneficialDTOs() {
        List<UserBeneficialDTO> userBeneficialDTOS = new ArrayList<>();
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setEffectiveDate(new Date(1659684582000L));
        userBeneficialDTO.setResidueCount(11);
        userBeneficialDTO.setExpiryDate(new Date(1664954982000L));
        userBeneficialDTOS.add(userBeneficialDTO);
        return userBeneficialDTOS;
    }


    private SubmitOrderRepCheckParamDTO buildSubmitOrderRepCheckParamDTO6() {
        SubmitOrderRepCheckParamDTO submitOrderRepCheckParamDTO = new SubmitOrderRepCheckParamDTO();
        submitOrderRepCheckParamDTO.setUserPin("王二狗");
        submitOrderRepCheckParamDTO.setPageId("plusSubmitOrder");
        Map<String, Object> params = new HashMap<>();
        params.put("businessScene",6);
        params.put("skuId",12);
        params.put("triageDepCode","12");
        submitOrderRepCheckParamDTO.setParams(params);
        return submitOrderRepCheckParamDTO;
    }

    private SubmitOrderRepCheckParamDTO buildSubmitOrderRepCheckParamDTO280() {
        SubmitOrderRepCheckParamDTO submitOrderRepCheckParamDTO = new SubmitOrderRepCheckParamDTO();
        submitOrderRepCheckParamDTO.setUserPin("王二狗");
        submitOrderRepCheckParamDTO.setPageId("plusSubmitOrder");
        Map<String, Object> params = new HashMap<>();
        params.put("businessScene",280);
        params.put("skuId",12);
        params.put("triageDepCode","12");
        submitOrderRepCheckParamDTO.setParams(params);
        return submitOrderRepCheckParamDTO;
    }

    private SubmitOrderRepCheckParamDTO buildSubmitOrderRepCheckParamDTO348() {
        SubmitOrderRepCheckParamDTO submitOrderRepCheckParamDTO = new SubmitOrderRepCheckParamDTO();
        submitOrderRepCheckParamDTO.setUserPin("王二狗");
        submitOrderRepCheckParamDTO.setPageId("plusSubmitOrder");
        Map<String, Object> params = new HashMap<>();
        params.put("businessScene",348);
        params.put("skuId",12);
        params.put("triageDepCode","12");
        submitOrderRepCheckParamDTO.setParams(params);
        return submitOrderRepCheckParamDTO;
    }


    @Test
    public void testSubmitOrderRepCheck() {
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(),Mockito.any())).thenReturn(this.getStringConfig());
        PowerMockito.when(userInfoSDKService.isPlus(Mockito.any())).thenReturn(true);
        PowerMockito.when(commonOrderListService.queryDiagListToES(Mockito.any())).thenReturn(this.getNethpDiagInfos());
        PowerMockito.when(userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(Mockito.any())).thenReturn(this.getUserBeneficialDTOs());
        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any())).thenReturn(this.getPageTouchstoneResult());
        SubmitOrderRepCheckResultDTO submitOrderRepCheckResultDTO = submitOrderPageService.submitOrderRepCheck(buildSubmitOrderRepCheckParamDTO6());
        System.out.println(JSON.toJSONString(submitOrderRepCheckResultDTO));
        Assert.assertNotNull("content为空", submitOrderRepCheckResultDTO.getContent());

        submitOrderRepCheckResultDTO = submitOrderPageService.submitOrderRepCheck(buildSubmitOrderRepCheckParamDTO280());
        Assert.assertNotNull("content为空", submitOrderRepCheckResultDTO.getContent());

        submitOrderRepCheckResultDTO = submitOrderPageService.submitOrderRepCheck(buildSubmitOrderRepCheckParamDTO348());
        Assert.assertNotNull("content为空", submitOrderRepCheckResultDTO.getContent());


    }

    private PageTouchstoneResult getPageTouchstoneResult() {
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultBool(true);
        return pageTouchstoneResult;
    }

    /**
     * 测试是否指定的提单场景值
     */
    @Test
    public void testIsAppointBusinessSceneImpl(){
        PowerMockito.when(orderServiceRpcImpl.getQuickShowSkuInfo(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.getQuickShowSkuInfo());
        RemindDrugSkuRxParam remindDrugSkuRxParam = new RemindDrugSkuRxParam();
        remindDrugSkuRxParam.setUserPin("ZSDLC");
        remindDrugSkuRxParam.setDrugSkuId(4958300L);
        remindDrugSkuRxParam.setCardBusinessScene(0);
        remindDrugSkuRxParam.setDiseaseDesc("买药");

        DrugSkuStatusDTO drugSkuStatusDTO = isAppointBusinessSceneImpl1.checkRule(remindDrugSkuRxParam, getDuccConfig1());
        Assert.assertTrue(drugSkuStatusDTO.getContinueOrNot());
    }

    /**
     * 是否有购药意图
     */
    @Test
    public void testIsHaveBuyDrugIntentImpl(){
        PowerMockito.when(intentRecognitionServiceRpc.getIntentResult(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.intentResultBo());
        RemindDrugSkuRxParam remindDrugSkuRxParam = new RemindDrugSkuRxParam();
        remindDrugSkuRxParam.setUserPin("ZSDLC");
        remindDrugSkuRxParam.setDrugSkuId(3277153L);
        remindDrugSkuRxParam.setCardBusinessScene(0);
        remindDrugSkuRxParam.setDiseaseDesc("买药");

        DrugSkuStatusDTO drugSkuStatusDTO = isHaveBuyDrugIntentImpl1.checkRule(remindDrugSkuRxParam, getDuccConfig1());
        Assert.assertTrue(drugSkuStatusDTO.getContinueOrNot());
    }

    /**
     * 是否能开方
     */
    @Test
    public void testIsCanOpenRxImpl(){
        PowerMockito.when(productInfoRpc.getSkuInfoVO(Mockito.any())).thenReturn(this.getSkuInfoVO());
        PowerMockito.when(addressInfoExportRpc.queryAddressList(Mockito.any())).thenReturn(this.queryAddressList());
        PowerMockito.when(nethpPrescriptDrugQueryExportRpc.queryDrugsAvailability(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.drugAvailableResponse());
        RemindDrugSkuRxParam remindDrugSkuRxParam = new RemindDrugSkuRxParam();
        remindDrugSkuRxParam.setUserPin("ZSDLC");
        remindDrugSkuRxParam.setDrugSkuId(3277153L);
        remindDrugSkuRxParam.setCardBusinessScene(0);
        remindDrugSkuRxParam.setDiseaseDesc("买药");

        DrugSkuStatusDTO drugSkuStatusDTO = isCanOpenRxImpl1.checkRule(remindDrugSkuRxParam, getDuccConfig1());
        Assert.assertTrue(drugSkuStatusDTO.getContinueOrNot());
    }

    public IntentResultBo intentResultBo(){
      String aa = "{\n" +
              "        \"diseaseDesc\":\"买药\",\n" +
              "        \"intentId\":0,\n" +
              "        \"intentName\":\"buy_medicine\",\n" +
              "        \"intentScore\":999,\n" +
              "        \"matchType\":\"regex\",\n" +
              "        \"orderId\":0\n" +
              "    }";

        IntentResultBo intentResultBo = JsonUtil.parseObject(aa, IntentResultBo.class);

        return intentResultBo;

    }


    public SkuInfoVO getSkuInfoVO(){
        SkuInfoVO skuInfoVO = new SkuInfoVO();
        skuInfoVO.setProductName("希舒美 阿奇霉素干混悬剂");
        skuInfoVO.setSkuName("希舒美 阿奇霉素干混悬剂");
        return skuInfoVO;
    }


    public List<com.jdh.b2c.export.dto.address.AddressInfoDTO> queryAddressList(){
        String aa = "{\n" +
                "            \"addressDefault\":false,\n" +
                "            \"addressDetail\":\"盛世馨园北门底商德佑地产\",\n" +
                "            \"addressType\":0,\n" +
                "            \"areaCode\":\"86\",\n" +
                "            \"cityId\":51046,\n" +
                "            \"cityName\":\"武清区\",\n" +
                "            \"coordType\":2,\n" +
                "            \"countyId\":53669,\n" +
                "            \"countyName\":\"全境\",\n" +
                "            \"dataSign\":1,\n" +
                "            \"encryptAddressDetail\":\"AATfS5aKt+uYfythLxt7efQ3fT97qUMnGaW2A2pUwppUAH5ETBiISxhjtgN1I9akiuCa16s90kV2QGjwf3FNHjkb6zgT+g==\",\n" +
                "            \"encryptEmail\":\"\",\n" +
                "            \"encryptFullAddress\":\"AATfS5aKt+uYfythLxt7efQ3RvsRWxur/4Efql4vP+OJjJ1kgED2QMFsHJuIraw8EksrLFsGdJeFdTuqw5//qj3uy2Bg9qoZGf+XI8eONHVfD0d3Veo=\",\n" +
                "            \"encryptMobile\":\"AATfS5aKt+uYfythLxt7efQ3vq/XDhUkVPt65JjRsgmC3azL9C4=\",\n" +
                "            \"encryptName\":\"AATfS5aKt+uYfythLxt7efQ3+oYGDX6Peoy5y04XgnVWZlZ2/6g=\",\n" +
                "            \"encryptPhone\":\"\",\n" +
                "            \"fullAddress\":\"天津武清区全境盛世馨园北门底商德佑地产\",\n" +
                "            \"gcLat\":39.3862,\n" +
                "            \"gcLng\":117.017,\n" +
                "            \"gcReliability\":7,\n" +
                "            \"gcSource\":3,\n" +
                "            \"id\":6403624526,\n" +
                "            \"idCard\":\"\",\n" +
                "            \"latitude\":1000,\n" +
                "            \"longitude\":1000,\n" +
                "            \"mobile\":\"186****9193\",\n" +
                "            \"name\":\"褚凤影\",\n" +
                "            \"overseas\":false,\n" +
                "            \"paymentId\":0,\n" +
                "            \"pickId\":0,\n" +
                "            \"postCode\":\"\",\n" +
                "            \"provinceId\":3,\n" +
                "            \"provinceName\":\"天津\",\n" +
                "            \"retTag\":0,\n" +
                "            \"selected\":false,\n" +
                "            \"tagSource\":0,\n" +
                "            \"townId\":0\n" +
                "        }";

        com.jdh.b2c.export.dto.address.AddressInfoDTO addressInfoDTO = JsonUtil.parseObject(aa, com.jdh.b2c.export.dto.address.AddressInfoDTO.class);
        List<com.jdh.b2c.export.dto.address.AddressInfoDTO> addressInfoDTOS = new ArrayList<>();
        addressInfoDTOS.add(addressInfoDTO);
        return addressInfoDTOS;
    }


    public Map<Long, DrugAvailableResponse> drugAvailableResponse(){

        String aa = "{\n" +
                "        \"addressNoSale\":false,\n" +
                "        \"hasStock\":true,\n" +
                "        \"netHpChannel\":true,\n" +
                "        \"skuId\":3277153,\n" +
                "        \"skuStatus\":false,\n" +
                "        \"suit\":true\n" +
                "    }";
        DrugAvailableResponse drugAvailableResponse = JsonUtil.parseObject(aa, DrugAvailableResponse.class);
        Map<Long,DrugAvailableResponse> map = new HashMap<>();
        map.put(3277153L,drugAvailableResponse);
        return map;

    }

    public ShowSkuResultDTO getQuickShowSkuInfo(){
        String aa = "{\"showSkuInfoList\":[{\"autoSelectCoupon\":true,\"cardUrl\":\"https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6\",\"doctorType\":61,\"duration\":\"30分钟\",\"initialPrice\":29.0,\"price\":0.010000,\"recommend\":true,\"scene\":115,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9072211,\"skuImage\":\"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\",\"subtitle\":\"30秒接诊，实时回复，30分钟内解决\",\"supportCoupon\":true,\"title\":\"秒问京医\"},{\"autoSelectCoupon\":true,\"doctorType\":11,\"duration\":\"30分钟\",\"price\":0.010000,\"recommend\":false,\"scene\":114,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9031976,\"skuImage\":\"jfs/t1/205869/28/23268/2713/62862af6Eda7a0eb6/48083b37d288d56f.png\",\"subtitle\":\"平均3分钟内响应，沟通时长30分钟\",\"supportCoupon\":true,\"title\":\"普通极速图文\"},{\"autoSelectCoupon\":true,\"doctorType\":11,\"duration\":\"30分钟\",\"initialPrice\":9.9,\"price\":29.900000,\"recommend\":false,\"scene\":239,\"sceneCode\":\"thirdA\",\"showNumber\":false,\"skuId\":9582079,\"skuImage\":\"jfs/t1/75102/25/18056/2713/62862af6E58e98029/d230b4630cf28d5a.png\",\"subtitle\":\"三甲医生实时解答，沟通时间30分钟\",\"supportCoupon\":true,\"title\":\"三甲极速图文\"}]}";

        ShowSkuResultDTO remindDrugSkuConfigDTO = JsonUtil.parseObject(aa, ShowSkuResultDTO.class);
        return remindDrugSkuConfigDTO;
    }
    public RemindDrugSkuConfigDTO getDuccConfig1(){
        String duccConfig = "{\n" +
                "    \"checkAppointBusinessScene\":true,\n" +
                "    \"appointBusinessScene\":[\n" +
                "        114,\n" +
                "        115\n" +
                "    ],\n" +
                "    \"checkCooperateProduct\":true,\n" +
                "    \"checkUserDefaultAddress\":true,\n" +
                "    \"checkRules\":[\n" +
                "        \"isAppointBusinessScene\",\n" +
                "        \"isNotCooperateProduct\",\n" +
                "        \"isHaveBuyDrugIntent\",\n" +
                "        \"isCanOpenRx\"\n" +
                "    ],\n" +
                "    \"unavailableReason\":{\n" +
                "        \"skuStatus\":\"因{productName}不可售，医生无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"noSale\":\"因{productName}已下架，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"hasStock\":\"因{productName}无货，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"addressNoSale\":\"因{productName}在您所在的地区不可售，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"suit\":\"因{productName}为套装商品，暂不支持互联网在线开方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"netHpChannel\":\"因{productName}暂不支持互联网在线开方，如需咨询病情，请继续提交问诊\"\n" +
                "    }\n" +
                "}";

        RemindDrugSkuConfigDTO remindDrugSkuConfigDTO = JsonUtil.parseObject(duccConfig, RemindDrugSkuConfigDTO.class);
        return remindDrugSkuConfigDTO;
    }
    public String getDuccConfig() {
        String duccConfig = "{\n" +
                "    \"checkAppointBusinessScene\":true,\n" +
                "    \"appointBusinessScene\":[\n" +
                "        114,\n" +
                "        115\n" +
                "    ],\n" +
                "    \"checkCooperateProduct\":true,\n" +
                "    \"checkUserDefaultAddress\":true,\n" +
                "    \"checkRules\":[\n" +
                "        \"isAppointBusinessScene\",\n" +
                "        \"isNotCooperateProduct\",\n" +
                "        \"isHaveBuyDrugIntent\",\n" +
                "        \"isCanOpenRx\"\n" +
                "    ],\n" +
                "    \"unavailableReason\":{\n" +
                "        \"skuStatus\":\"因{productName}不可售，医生无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"noSale\":\"因{productName}已下架，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"hasStock\":\"因{productName}无货，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"addressNoSale\":\"因{productName}在您所在的地区不可售，医生暂无法开具处方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"suit\":\"因{productName}为套装商品，暂不支持互联网在线开方，如需咨询病情，请继续提交问诊\",\n" +
                "        \"netHpChannel\":\"因{productName}暂不支持互联网在线开方，如需咨询病情，请继续提交问诊\"\n" +
                "    }\n" +
                "}";
        return duccConfig;
    }

    @Test
    public void getLevelResult() throws InvocationTargetException, IllegalAccessException {
        Method getLevelResult = PowerMockito.method(SubmitOrderPageServiceImpl.class, "getLevelResult");
        CardLevelResultDTO cardLevelResultDTO = (CardLevelResultDTO) getLevelResult.invoke(submitOrderPageService, getCardResultDTO());
        System.out.println(JsonUtil.toJSONString(cardLevelResultDTO));
        Assert.assertNotNull(cardLevelResultDTO);
        List<CardLevelInfoResultDTO> levelData = cardLevelResultDTO.getLevelData();
        Assert.assertNotNull(levelData);
        Assert.assertEquals(levelData.size(),2);
    }

    private CardResultDTO getCardResultDTO(){
        return JsonUtil.parseObject("{\n" +
                        "    \"cardLevelDataList\":[\n" +
                        "        {\n" +
                        "            \"cardIdList\":[\n" +
                        "                \"65\"\n" +
                        "            ],\n" +
                        "            \"icon\":\"jfs/t1/75969/16/22554/1217/637ae8b9Ec7b8b925/6b0af11dd6224a9f.png\",\n" +
                        "            \"level\":1,\n" +
                        "            \"levelId\":\"yibing\",\n" +
                        "            \"showType\":2,\n" +
                        "            \"sort\":2,\n" +
                        "            \"title\":\"一病多问\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"cardIdList\":[\n" +
                        "                \"75\"\n" +
                        "            ],\n" +
                        "            \"icon\":\"jfs/t1/185058/38/30693/1437/637ae8b4E376a0d19/835215a0db55fabb.png\",\n" +
                        "            \"level\":2,\n" +
                        "            \"levelId\":\"phone\",\n" +
                        "            \"showType\":3,\n" +
                        "            \"sort\":2,\n" +
                        "            \"title\":\"极速电话\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"level\":1,\n" +
                        "            \"levelId\":\"main\",\n" +
                        "            \"showType\":1,\n" +
                        "            \"sort\":1,\n" +
                        "            \"subLevel\":[\n" +
                        "                \"phone\",\n" +
                        "                \"text\"\n" +
                        "            ],\n" +
                        "            \"subTitle\":\"真实医生 · 未接诊可退款\",\n" +
                        "            \"title\":\"智能匹配\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"cardIdList\":[\n" +
                        "                \"73\",\n" +
                        "                \"71\",\n" +
                        "                \"74\"\n" +
                        "            ],\n" +
                        "            \"icon\":\"jfs/t1/131631/37/28505/1395/637ae8beEc4e0c508/22e5eed8edb2ea96.png\",\n" +
                        "            \"level\":2,\n" +
                        "            \"levelId\":\"text\",\n" +
                        "            \"showType\":3,\n" +
                        "            \"sort\":1,\n" +
                        "            \"subTitle\":\"30分钟不限次交流\",\n" +
                        "            \"title\":\"极速图文\"\n" +
                        "        }\n" +
                        "    ],\n" +
                        "    \"cardStyle\":1,\n" +
                        "    \"doctorServiceCardList\":[\n" +
                        "        {\n" +
                        "            \"autoSelectCoupon\":true,\n" +
                        "            \"cardId\":\"71\",\n" +
                        "            \"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\n" +
                        "            \"doctorType\":61,\n" +
                        "            \"duration\":\"30分钟\",\n" +
                        "            \"initialPrice\":29,\n" +
                        "            \"price\":5,\n" +
                        "            \"recommend\":true,\n" +
                        "            \"scene\":115,\n" +
                        "            \"sceneCode\":\"basic\",\n" +
                        "            \"showNumber\":false,\n" +
                        "            \"skuId\":9072211,\n" +
                        "            \"skuImage\":\"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\",\n" +
                        "            \"subtitle\":\"30秒接诊，实时回复，30分钟内解决\",\n" +
                        "            \"supportCoupon\":true,\n" +
                        "            \"title\":\"自营医生\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"autoSelectCoupon\":true,\n" +
                        "            \"cardId\":\"73\",\n" +
                        "            \"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\n" +
                        "            \"doctorType\":11,\n" +
                        "            \"duration\":\"30分钟\",\n" +
                        "            \"price\":0.01,\n" +
                        "            \"recommend\":false,\n" +
                        "            \"scene\":114,\n" +
                        "            \"sceneCode\":\"basic\",\n" +
                        "            \"showNumber\":false,\n" +
                        "            \"skuId\":9031976,\n" +
                        "            \"skuImage\":\"jfs/t1/205869/28/23268/2713/62862af6Eda7a0eb6/48083b37d288d56f.png\",\n" +
                        "            \"subtitle\":\"3分钟内响应，沟通时长30分钟\",\n" +
                        "            \"supportCoupon\":true,\n" +
                        "            \"title\":\"普通医生\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"autoSelectCoupon\":true,\n" +
                        "            \"cardId\":\"74\",\n" +
                        "            \"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\n" +
                        "            \"doctorType\":11,\n" +
                        "            \"duration\":\"30分钟\",\n" +
                        "            \"initialPrice\":9.9,\n" +
                        "            \"price\":29.9,\n" +
                        "            \"recommend\":false,\n" +
                        "            \"scene\":239,\n" +
                        "            \"sceneCode\":\"thirdA\",\n" +
                        "            \"showNumber\":false,\n" +
                        "            \"skuId\":9582079,\n" +
                        "            \"skuImage\":\"jfs/t1/75102/25/18056/2713/62862af6E58e98029/d230b4630cf28d5a.png\",\n" +
                        "            \"subtitle\":\"三甲医生实时解答，沟通时长30分钟\",\n" +
                        "            \"supportCoupon\":true,\n" +
                        "            \"title\":\"三甲医生\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"autoSelectCoupon\":true,\n" +
                        "            \"cardId\":\"75\",\n" +
                        "            \"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\n" +
                        "            \"doctorType\":11,\n" +
                        "            \"duration\":\"15分钟\",\n" +
                        "            \"price\":0.01,\n" +
                        "            \"promotionText\":\"限时优惠\",\n" +
                        "            \"recommend\":false,\n" +
                        "            \"scene\":37,\n" +
                        "            \"sceneCode\":\"basic\",\n" +
                        "            \"showNumber\":false,\n" +
                        "            \"skuId\":9264870,\n" +
                        "            \"skuImage\":\"jfs/t1/169317/19/17340/5717/606ea977E0cef62ca/35efb821033b17d6.jpg\",\n" +
                        "            \"subtitle\":\"15分钟一对一高效沟通\",\n" +
                        "            \"supportCoupon\":true,\n" +
                        "            \"title\":\"二甲及以上医生\"\n" +
                        "        },\n" +
                        "        {\n" +
                        "            \"autoSelectCoupon\":true,\n" +
                        "            \"cardId\":\"65\",\n" +
                        "            \"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\n" +
                        "            \"doctorType\":27,\n" +
                        "            \"duration\":\"60分钟\",\n" +
                        "            \"extendsInfo\":{\n" +
                        "                \"initNum\":\"3\"\n" +
                        "            },\n" +
                        "            \"initialPrice\":49.9,\n" +
                        "            \"price\":25.8,\n" +
                        "            \"promotionText\":\"多个解答\",\n" +
                        "            \"recommend\":true,\n" +
                        "            \"scene\":395,\n" +
                        "            \"sceneCode\":\"multipleQMultipleA\",\n" +
                        "            \"showNumber\":false,\n" +
                        "            \"skuId\":100044967911,\n" +
                        "            \"skuImage\":\"jfs/t1/94176/35/28354/7521/632c7328Ed685e576/81d2acd67c19575f.png\",\n" +
                        "            \"subtitle\":\"一次提问，收获3份专业解答\",\n" +
                        "            \"supportCoupon\":true,\n" +
                        "            \"title\":\"一病多问\"\n" +
                        "        }\n" +
                        "    ],\n" +
                        "    \"userPin\":\"jd_75c849d58db2d\"\n" +
                        "}",
                CardResultDTO.class);
    }
}