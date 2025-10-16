package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.CardLevelData;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.showskuinfocard.CardLevelInfoResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl.ApplyPrescribeNewServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.ProDiagGuideServiceImpl;
import junit.framework.TestCase;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ApplyPrescribeNewServiceImpl.class})
@PowerMockIgnore("javax.management.*")
public class SubmitOrderCardServiceImplTest{

    @InjectMocks
    private SubmitOrderCardServiceImpl submitOrderCardServiceImpl;

    @Test
    public void cardLevelProcess() throws InvocationTargetException, IllegalAccessException {
        Method cardLevelProcess = PowerMockito.method(SubmitOrderCardServiceImpl.class, "cardLevelProcess");


        Map<String, Object> cardConfigMap = getConfig();
        CardResultDTO showSkuResultDTO = getCardResultDTO();
        cardLevelProcess.invoke(submitOrderCardServiceImpl, cardConfigMap, showSkuResultDTO,60);
        List<CardLevelData> cardLevelDataList = showSkuResultDTO.getCardLevelDataList();
        // 卡片层级关系
        Assert.assertNotNull(cardLevelDataList);
        // 卡片层级对象数量
        Assert.assertEquals(cardLevelDataList.size(),4);

        // 卡片层级排序,从子节点开始倒序排序
        cardLevelDataList.sort((o1, o2) -> o2.getLevel().compareTo(o1.getLevel()));
        System.out.println(JsonUtil.toJSONString(cardLevelDataList));
        Integer level = cardLevelDataList.get(0).getLevel();
        for(CardLevelData cardLevelData : cardLevelDataList){
            List<String> subLevel = cardLevelData.getSubLevel();
            List<String> cardIdList = cardLevelData.getCardIdList();
            // 子节点层级相同
            if(Objects.equals(cardLevelData.getLevel(),level) && cardLevelData.getLevel() != 1){
                // 叶子节点没有subLevel
                Assert.assertNull(subLevel);
                Assert.assertNotNull(cardIdList);
            }
        }


        CardResultDTO errorShowSkuResultDTO = getErrorCardResultDTO();
        cardLevelProcess.invoke(submitOrderCardServiceImpl, cardConfigMap, errorShowSkuResultDTO,60);
        List<CardLevelData> cardLevelDataList1 = errorShowSkuResultDTO.getCardLevelDataList();
        // 卡片层级关系
        Assert.assertNotNull(cardLevelDataList1);
        // 卡片层级对象数量
        Assert.assertEquals(cardLevelDataList1.size(),3);

        // 卡片层级排序,从子节点开始倒序排序
        cardLevelDataList.sort((o1, o2) -> o2.getLevel().compareTo(o1.getLevel()));
        System.out.println(JsonUtil.toJSONString(cardLevelDataList1));
        Integer level1 = cardLevelDataList1.get(0).getLevel();
        for(CardLevelData cardLevelData : cardLevelDataList1){
            List<String> subLevel = cardLevelData.getSubLevel();
            List<String> cardIdList = cardLevelData.getCardIdList();
            // 子节点层级相同
            if(Objects.equals(cardLevelData.getLevel(),level1) && cardLevelData.getLevel() != 1){
                // 叶子节点没有subLevel
                Assert.assertNull(subLevel);
                Assert.assertNotNull(cardIdList);
            }
        }
    }

    private CardResultDTO getCardResultDTO(){
        String cardList = "[{\"autoSelectCoupon\":true,\"cardId\":\"71\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":61,\"duration\":\"30分钟\",\"initialPrice\":29.0,\"price\":5.000000,\"recommend\":true,\"scene\":115,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9072211,\"skuImage\":\"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\",\"subtitle\":\"30秒接诊，实时回复，30分钟内解决\",\"supportCoupon\":true,\"title\":\"自营医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"73\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"30分钟\",\"price\":0.010000,\"recommend\":false,\"scene\":114,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9031976,\"skuImage\":\"jfs/t1/205869/28/23268/2713/62862af6Eda7a0eb6/48083b37d288d56f.png\",\"subtitle\":\"3分钟内响应，沟通时长30分钟\",\"supportCoupon\":true,\"title\":\"普通医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"74\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"30分钟\",\"initialPrice\":9.9,\"price\":29.900000,\"recommend\":false,\"scene\":239,\"sceneCode\":\"thirdA\",\"showNumber\":false,\"skuId\":9582079,\"skuImage\":\"jfs/t1/75102/25/18056/2713/62862af6E58e98029/d230b4630cf28d5a.png\",\"subtitle\":\"三甲医生实时解答，沟通时长30分钟\",\"supportCoupon\":true,\"title\":\"三甲医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"75\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"15分钟\",\"price\":0.010000,\"promotionText\":\"限时优惠\",\"recommend\":false,\"scene\":37,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9264870,\"skuImage\":\"jfs/t1/169317/19/17340/5717/606ea977E0cef62ca/35efb821033b17d6.jpg\",\"subtitle\":\"15分钟一对一高效沟通\",\"supportCoupon\":true,\"title\":\"二甲及以上医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"65\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":27,\"duration\":\"60分钟\",\"extendsInfo\":{\"initNum\":\"3\"},\"initialPrice\":49.9,\"price\":25.800000,\"promotionText\":\"多个解答\",\"recommend\":true,\"scene\":395,\"sceneCode\":\"multipleQMultipleA\",\"showNumber\":false,\"skuId\":100044967911,\"skuImage\":\"jfs/t1/94176/35/28354/7521/632c7328Ed685e576/81d2acd67c19575f.png\",\"subtitle\":\"一次提问，收获3份专业解答\",\"supportCoupon\":true,\"title\":\"一病多问\"}]";
        CardResultDTO showSkuResultDTO = new CardResultDTO();
        showSkuResultDTO.setUserPin("zhan");
        showSkuResultDTO.setDoctorServiceCardList(JsonUtil.parseArray(cardList, DoctorServiceCard.class));
        showSkuResultDTO.setCardStyle(1);
        return showSkuResultDTO;
    }

    private CardResultDTO getErrorCardResultDTO(){
        String cardList = "[{\"autoSelectCoupon\":true,\"cardId\":\"1\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":61,\"duration\":\"30分钟\",\"initialPrice\":29.0,\"price\":5.000000,\"recommend\":true,\"scene\":115,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9072211,\"skuImage\":\"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\",\"subtitle\":\"30秒接诊，实时回复，30分钟内解决\",\"supportCoupon\":true,\"title\":\"自营医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"2\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"30分钟\",\"price\":0.010000,\"recommend\":false,\"scene\":114,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9031976,\"skuImage\":\"jfs/t1/205869/28/23268/2713/62862af6Eda7a0eb6/48083b37d288d56f.png\",\"subtitle\":\"3分钟内响应，沟通时长30分钟\",\"supportCoupon\":true,\"title\":\"普通医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"3\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"30分钟\",\"initialPrice\":9.9,\"price\":29.900000,\"recommend\":false,\"scene\":239,\"sceneCode\":\"thirdA\",\"showNumber\":false,\"skuId\":9582079,\"skuImage\":\"jfs/t1/75102/25/18056/2713/62862af6E58e98029/d230b4630cf28d5a.png\",\"subtitle\":\"三甲医生实时解答，沟通时长30分钟\",\"supportCoupon\":true,\"title\":\"三甲医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"75\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":11,\"duration\":\"15分钟\",\"price\":0.010000,\"promotionText\":\"限时优惠\",\"recommend\":false,\"scene\":37,\"sceneCode\":\"basic\",\"showNumber\":false,\"skuId\":9264870,\"skuImage\":\"jfs/t1/169317/19/17340/5717/606ea977E0cef62ca/35efb821033b17d6.jpg\",\"subtitle\":\"15分钟一对一高效沟通\",\"supportCoupon\":true,\"title\":\"二甲及以上医生\"},{\"autoSelectCoupon\":true,\"cardId\":\"65\",\"doctorHeadPic\":\"jfs/t24961/348/1234219369/39685/168b57db/5b8f9540N6ddad83a.png\",\"doctorType\":27,\"duration\":\"60分钟\",\"extendsInfo\":{\"initNum\":\"3\"},\"initialPrice\":49.9,\"price\":25.800000,\"promotionText\":\"多个解答\",\"recommend\":true,\"scene\":395,\"sceneCode\":\"multipleQMultipleA\",\"showNumber\":false,\"skuId\":100044967911,\"skuImage\":\"jfs/t1/94176/35/28354/7521/632c7328Ed685e576/81d2acd67c19575f.png\",\"subtitle\":\"一次提问，收获3份专业解答\",\"supportCoupon\":true,\"title\":\"一病多问\"}]";
        CardResultDTO showSkuResultDTO = new CardResultDTO();
        showSkuResultDTO.setUserPin("zhan");
        showSkuResultDTO.setDoctorServiceCardList(JsonUtil.parseArray(cardList, DoctorServiceCard.class));
        showSkuResultDTO.setCardStyle(1);
        return showSkuResultDTO;
    }

    private Map<String, Object> getConfig(){
        return JsonUtil.parseObject("{\n" +
                "  \"filterCardRule\": {\n" +
                "    \"filterCardMultilevelAbRule\": {\n" +
                "      \"skuFilterRule\": [\n" +
                "        {\n" +
                "          \"coexistA\": [\n" +
                "            6\n" +
                "          ],\n" +
                "          \"coexistB\": [\n" +
                "            114\n" +
                "          ]\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  },\n" +
                "  \"cardStyle\": 1,\n" +
                "  \"cardList\": [\n" +
                "    {\n" +
                "      \"cardId\": \"71\",\n" +
                "      \"sort\": 1,\n" +
                "      \"checkRuleEl\": \"\",\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleJdDoctor\",\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"doctorType\": 61,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"initialPrice\": \"29.0\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"07:00:00-19:59:59\"\n" +
                "      },\n" +
                "      \"recommend\": true,\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 115,\n" +
                "      \"sceneCode\": \"basic\",\n" +
                "      \"skuGetService\": [],\n" +
                "      \"subtitle\": \"30秒接诊，实时回复，30分钟内解决\",\n" +
                "      \"title\": \"自营医生\",\n" +
                "      \"skuImage\": \"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"72\",\n" +
                "      \"sort\": 2,\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"doctorType\": 61,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"20:00:00-23:59:59|00:00:00-07:00:00\"\n" +
                "      },\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 360,\n" +
                "      \"sceneCode\": \"nightEmergency\",\n" +
                "      \"serviceType\": 1,\n" +
                "      \"businessType\": 10,\n" +
                "      \"initialPrice\": \"29.9\",\n" +
                "      \"subtitle\": \"专属医生，秒级接诊，30分钟沟通时长\",\n" +
                "      \"promotionText\": \"夜间速诊服务时间，20:00-次日07:00\",\n" +
                "      \"title\": \"夜间急诊\",\n" +
                "      \"skuImage\": \"jfs/t1/202774/32/22766/2786/62862af6Eb63bc5bf/ff52e0e8cc2b9693.png\",\n" +
                "      \"cardUrl\": \"https://m.healthjd.com/s/night-quick-diagnosis\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"73\",\n" +
                "      \"sort\": 3,\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"doctorType\": 11,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"07:00:00-19:59:59\"\n" +
                "      },\n" +
                "      \"promotionText\": \"\",\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 114,\n" +
                "      \"sceneCode\": \"basic\",\n" +
                "      \"subtitle\": \"3分钟内响应，沟通时长30分钟\",\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"title\": \"普通医生\",\n" +
                "      \"skuImage\": \"jfs/t1/205869/28/23268/2713/62862af6Eda7a0eb6/48083b37d288d56f.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"74\",\n" +
                "      \"sort\": 4,\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleTopThreeDoctor\",\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"doctorType\": 11,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"07:00:00-19:59:59\"\n" +
                "      },\n" +
                "      \"promotionText\": \"\",\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 239,\n" +
                "      \"sceneCode\": \"thirdA\",\n" +
                "      \"initialPrice\": \"9.9\",\n" +
                "      \"subtitle\": \"三甲医生实时解答，沟通时长30分钟\",\n" +
                "      \"title\": \"三甲医生\",\n" +
                "      \"skuImage\": \"jfs/t1/75102/25/18056/2713/62862af6E58e98029/d230b4630cf28d5a.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"75\",\n" +
                "      \"sort\": 5,\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"businessType\": 3,\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"doctorType\": 11,\n" +
                "      \"duration\": \"15分钟\",\n" +
                "      \"initialPrice\": \"\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"07:00:00-19:59:59\"\n" +
                "      },\n" +
                "      \"promotionText\": \"限时优惠\",\n" +
                "      \"recommend\": false,\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 37,\n" +
                "      \"sceneCode\": \"basic\",\n" +
                "      \"serviceType\": 3,\n" +
                "      \"skuGetService\": \"defaultSkuGetService\",\n" +
                "      \"subtitle\": \"15分钟一对一高效沟通\",\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"title\": \"二甲及以上医生\",\n" +
                "      \"skuImage\": \"jfs/t1/169317/19/17340/5717/606ea977E0cef62ca/35efb821033b17d6.jpg\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"76\",\n" +
                "      \"sort\": 6,\n" +
                "      \"checkRuleEl\": \"\",\n" +
                "      \"checkRuleElV2\": \"plusUserBeneficial != nil\",\n" +
                "      \"doctorType\": 11,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"initialPrice\": \"9.9\",\n" +
                "      \"param\": {},\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 6,\n" +
                "      \"sceneCode\": \"plus\",\n" +
                "      \"skuGetService\": [\n" +
                "        \"plusBeneficial\"\n" +
                "      ],\n" +
                "      \"subtitle\": \"3分钟内响应，沟通时长30分钟\",\n" +
                "      \"title\": \"普通医生\",\n" +
                "      \"skuImage\": \"jfs/t1/177812/22/24641/5064/62862af6E18df7772/c666de4791b2a2cd.png\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"77\",\n" +
                "      \"sort\": 7,\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"checkRule\": [\n" +
                "        \"checkRuleTimeRange\"\n" +
                "      ],\n" +
                "      \"doctorType\": 11,\n" +
                "      \"duration\": \"30分钟\",\n" +
                "      \"param\": {\n" +
                "        \"timeRangeParam\": \"20:00:00-23:59:59|00:00:00-07:00:00\"\n" +
                "      },\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 278,\n" +
                "      \"sceneCode\": \"basic\",\n" +
                "      \"serviceType\": 3,\n" +
                "      \"businessType\": 3,\n" +
                "      \"initialPrice\": \"49.9\",\n" +
                "      \"skuGetService\": \"defaultSkuGetService\",\n" +
                "      \"subtitle\": \"30秒内接通，15分钟高效沟通\",\n" +
                "      \"promotionText\": \"夜间速诊服务时间，20:00-次日07:00\",\n" +
                "      \"title\": \"夜间专属值班医生\",\n" +
                "      \"skuImage\": \"jfs/t1/169317/19/17340/5717/606ea977E0cef62ca/35efb821033b17d6.jpg\",\n" +
                "      \"cardUrl\": \"https://m.healthjd.com/s/night-quick-diagnosis\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"cardId\": \"65\",\n" +
                "      \"sort\": 8,\n" +
                "      \"autoSelectCoupon\": true,\n" +
                "      \"supportCoupon\": true,\n" +
                "      \"doctorType\": 27,\n" +
                "      \"duration\": \"60分钟\",\n" +
                "      \"initialPrice\": \"49.9\",\n" +
                "      \"recommend\": true,\n" +
                "      \"runEnd\": false,\n" +
                "      \"scene\": 395,\n" +
                "      \"serviceType\": 4,\n" +
                "      \"businessType\": 25,\n" +
                "      \"sceneCode\": \"multipleQMultipleA\",\n" +
                "      \"subtitle\": \"一次提问，收获3份专业解答\",\n" +
                "      \"title\": \"一病多问\",\n" +
                "      \"skuImage\": \"jfs/t1/94176/35/28354/7521/632c7328Ed685e576/81d2acd67c19575f.png\",\n" +
                "      \"promotionText\": \"多个解答\",\n" +
                "      \"extendsInfo\": {\n" +
                "        \"initNum\": 3\n" +
                "      }\n" +
                "    }\n" +
                "  ],\n" +
                "  \"cardLevelList\": [\n" +
                "    {\n" +
                "      \"levelId\": \"main\",\n" +
                "      \"level\": 1,\n" +
                "      \"showType\": 1,\n" +
                "      \"sort\": 1,\n" +
                "      \"title\": \"智能匹配\",\n" +
                "      \"subTitle\": \"真实医生 · 未接诊可退款\",\n" +
                "      \"subLevel\": [\n" +
                "        \"phone\",\n" +
                "        \"text\"\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"levelId\": \"text\",\n" +
                "      \"level\": 2,\n" +
                "      \"showType\": 3,\n" +
                "      \"sort\": 1,\n" +
                "      \"title\": \"极速图文\",\n" +
                "      \"subTitle\": \"30分钟不限次交流\",\n" +
                "      \"icon\": \"jfs/t1/131631/37/28505/1395/637ae8beEc4e0c508/22e5eed8edb2ea96.png\",\n" +
                "      \"cardIdList\": [\n" +
                "        \"76\",\n" +
                "        \"73\",\n" +
                "        \"71\",\n" +
                "        \"72\",\n" +
                "        \"74\"\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"levelId\": \"phone\",\n" +
                "      \"level\": 2,\n" +
                "      \"showType\": 3,\n" +
                "      \"sort\": 2,\n" +
                "      \"title\": \"极速电话\",\n" +
                "      \"icon\": \"jfs/t1/185058/38/30693/1437/637ae8b4E376a0d19/835215a0db55fabb.png\",\n" +
                "      \"cardIdList\": [\n" +
                "        \"75\",\n" +
                "        \"77\"\n" +
                "      ]\n" +
                "    },\n" +
                "    {\n" +
                "      \"levelId\": \"yibing\",\n" +
                "      \"level\": 1,\n" +
                "      \"showType\": 2,\n" +
                "      \"sort\": 2,\n" +
                "      \"title\": \"一病多问\",\n" +
                "      \"icon\": \"jfs/t1/75969/16/22554/1217/637ae8b9Ec7b8b925/6b0af11dd6224a9f.png\",\n" +
                "      \"cardIdList\": [\n" +
                "        \"65\"\n" +
                "      ]\n" +
                "    }\n" +
                "  ]\n" +
                "}",Map.class);
    }
}

