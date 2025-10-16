package com.jd.newnethp.diag.front.center.prediagguide.init;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.CardInfoDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection.ConfigChannelEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * @Author zhangqi1011
 * @Date 2023/2/28 11:14
 * @PackageName:com.jd.newnethp.diag.front.center.prediagguide.init
 * @ClassName: PreDiagAdviceConfigInitTest
 * @Description: 查询查询配置位信息 测试类
 * @Version 1.0
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagAdviceConfigInitTest {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInitTest.class);


    @Mock
    private DuccUtil duccUtil;

    @Mock
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Test
    public void preDiagPatientInfoList() {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        Long configId = 1111313753984646L;
        Integer configType = 1;
        String material = "6377949";
        Integer channel = getChannel(null, configType);
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        //如果是 渠道是6：搜索金刚页  需要区分问医生还是问非医
        if (channel.equals(ConfigChannelEnum.SEARCH_JINGANG.getCode())) {
            //1 问非医
            adviceParamDTO.setRole(1);
        }
        adviceParamDTO.setConfigId(configId);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setPin("java部落");
        adviceParamDTO.setChannel(channel);

        AdviceAssociateDTO adviceAssociateDTO = this.ConfigAndMaterial();
        System.out.println("JSON.toJSONString(adviceAssociateDTO) = " + JSON.toJSONString(adviceAssociateDTO));
        Date nowTime = new Date();
        if (adviceAssociateDTO == null
                || adviceAssociateDTO.getUseStatus() == null
                || adviceAssociateDTO.getStartTime() == null
                || adviceAssociateDTO.getEndTime() == null
                || adviceAssociateDTO.getUseStatus() != 1
                || adviceAssociateDTO.getStartTime().after(nowTime)
                || adviceAssociateDTO.getEndTime().before(nowTime)
        ) {
            logger.info("PreDiagAdviceConfigInit--> find skuInfo is null");
            return;
        }

        //判断渠道 如果渠道不相同，直接返回
        if (judgeChannel(channel, configType, adviceAssociateDTO)) {
            logger.info("PreDiagAdviceConfigInit--> judgeChannel skuInfo is null");
            return;
        }

        //预问诊卡片 背景颜色
        dealDiagCard(adviceAssociateDTO);

        Boolean haveGuessAsk = false;
        if (CollectionUtil.isNotEmpty(adviceAssociateDTO.getMaterialList())) {
            List<AdviceMaterialDTO> guessAsk = adviceAssociateDTO.getMaterialList().stream().filter(a -> StringUtil.isNotBlank(a.getRelativeMaterial())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(guessAsk)) {
                haveGuessAsk = true;
            }
        }
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, haveGuessAsk);
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, adviceAssociateDTO);

        //猜你想问查询类型('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
        //上面已经判断了adviceAssociateDTO不为null
        String guessAskQueryType = Objects.equals(adviceAssociateDTO.getGuessAskDataSource(), 2) ? "1" : (haveGuessAsk ? "2" : "");
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, guessAskQueryType);

        System.out.println("JSON.toJSONString(context) = " + JSON.toJSONString(context));


    }

    private AdviceAssociateDTO ConfigAndMaterial() {
        String s = "{\"code\":\"0000\",\"data\":{\"cardList\":[{\"cardType\":1,\"sort\":1,\"subTitle\":\"222医生\",\"subTitle2\":\"333医生\",\"title\":\"111医生\"},{\"cardType\":2,\"sort\":2,\"subTitle\":\"555非医卡\",\"subTitle2\":\"666非医卡\",\"title\":\"444非医卡\"},{\"buttonText\":\"按钮文案\",\"cardType\":8,\"sort\":5,\"subTitle\":\"直接引导sub\",\"subTitle2\":\"直接引导卡sub2\",\"title\":\"直接引卡title\"},{\"buttonText\":\"按钮文案\",\"cardType\":9,\"sort\":9,\"subTitle\":\"ai识别后收集患者信息卡\",\"subTitle2\":\"ai识别后收集患者信息卡\",\"title\":\"ai识别后收集患者信息卡\"},{\"buttonText\":\"按钮文案\",\"cardType\":10,\"sort\":10,\"subTitle\":\"ai识别后提示升级\",\"subTitle2\":\"ai识别后提示升级\",\"title\":\"ai识别后提示升级\"}],\"channel\":1,\"configId\":1111313753984646,\"configLocation\":2,\"configName\":\"测试导购赋能2期--2\",\"configType\":1,\"endTime\":1681920000000,\"experimentalScheme\":3,\"guessAskDataSource\":1,\"material\":\"6377949\",\"materialList\":[],\"payType\":1,\"serviceSku\":9708677,\"startTime\":1677142140000,\"useStatus\":1},\"msg\":\"OK\",\"success\":true}";
        JSONObject jsonObject = JSONObject.parseObject(s);
        return JsonUtil.parseObject(jsonObject.getString("data"), AdviceAssociateDTO.class);
    }


    private Integer getChannel(String pageFrom, Integer configType) {
        //渠道处理
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_AND_CHANNEL_MAPPING,"{\"SkuDetailQA\":2,\"DrugDetail\":3}");
        Map<String,Integer> map = JsonUtil.parseObject(json,new TypeReference<Map<String,Integer>>(){});
        //获取非医配置位，可能没有pageFrom，默认是：商详问医生  渠道就是1
        Integer channel = 1;
        if (Objects.nonNull(pageFrom)) {
            channel = map.get(pageFrom);
            //如果有pageFrom，但是pageFrom映射不到任何渠道，说明是没有渠道，兜底到-1
            channel =  channel == null ? -1 : channel;
        }else{
            //
            if (AdviceConfigEnumCollection.ConfigType.QUERY.getType().equals(configType)){
                channel = 5;
            }
        }
        return channel;
    }

    /**
     * 处理渠道
     * 如果返回true:渠道不相同  返回false:代表渠道相同，或者不需要处理渠道
     * @param channel
     * @param configType
     * @param adviceAssociateDTO
     * @return
     */
    private boolean judgeChannel(Integer channel, Integer configType, AdviceAssociateDTO adviceAssociateDTO) {
        if (AdviceConfigEnumCollection.ConfigType.isDealChannel(configType)){
            Integer adviceAssociateDTOChannel = adviceAssociateDTO.getChannel() != null ? adviceAssociateDTO.getChannel() : 1;
            return !Objects.equals(adviceAssociateDTOChannel, channel);
        }
        return false;
    }

    private void dealDiagCard(AdviceAssociateDTO adviceAssociateDTO) {
        try {
            if (AdviceConfigEnumCollection.ConfigType.isNonDoctorCard(adviceAssociateDTO.getConfigType())){
                adviceAssociateDTO.setIntroduceCardUrl(adviceAssociateDTO.getIntroduceCardUrl());
                adviceAssociateDTO.setPreGuideTitleBarColor(adviceAssociateDTO.getPreGuideTitleBarColor());
            }else {
                //搜索直达
                List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
                if (CollectionUtil.isNotEmpty(adviceAssociateDTO.getCardList())) {
                    //卡片处理
                    for (AdviceCardDTO adviceCardDTO : cardList) {
                        String json = adviceCardDTO.getExtendData();
                        if (StringUtil.isEmpty(json)) {
                            continue;
                        }
                        //此组件只处理非医卡片
                        if (!Objects.equals(adviceCardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType())
                                && !Objects.equals(adviceCardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.JD_DOCTOR_AND_SEARCH.getType())){
                            logger.info("ProDiagAdviceConfigInitImpl->dealDiagCard|不是非医卡片和预问诊卡片直接跳过");
                            continue;
                        }
                        JSONObject jsonObject = JsonUtil.parseObject(json);
                        List<CardInfoDTO> cardInfoDTOS = JsonUtil.parseArray(jsonObject.getString("introduceCardList"), CardInfoDTO.class);
                        logger.info("PreDiagAdviceConfigInit->dealAdviceConfig|cardInfoDTOS={}", JsonUtil.toJSONString(cardInfoDTOS));
                        if (CollectionUtil.isNotEmpty(cardInfoDTOS)) {
                            for (CardInfoDTO cardInfoDTO : cardInfoDTOS) {
                                String imgUrl = cardInfoDTO.getImgUrl();
                                String titleColor = cardInfoDTO.getTitleColor();
                                //一张图片和背景颜色时，不需要判断时间
                                if (adviceAssociateDTO.getCardList().size() == 1) {
                                    adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
                                    adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
                                    break;
                                }
                                //多张图片和背景颜色时，需要判断时间，根据时间范围展示不同的图片
                                List<Integer> time = cardInfoDTO.getTime();
                                Integer startHour = time.get(0);
                                Integer endHour = time.get(1);
                                LocalDateTime start = LocalDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                LocalDateTime end = LocalDateTime.now().withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                LocalDateTime now = LocalDateTime.now();
                                if ((start.isBefore(now) || Objects.equals(start, now)) || (now.isBefore(end) || Objects.equals(end, now))) {
                                    // start <= now <= end  命中
                                    adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
                                    adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
                                }
                            }
                        }
                    }
                }
            }
        }catch (Exception e){
            logger.error("PreDiagAdviceConfigInit->dealAdviceConfig is error adviceAssociateDTO={}", JsonUtil.toJSONString(adviceAssociateDTO),e);
        }
    }
}
