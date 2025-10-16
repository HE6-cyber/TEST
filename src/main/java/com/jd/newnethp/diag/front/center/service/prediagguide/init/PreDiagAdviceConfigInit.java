package com.jd.newnethp.diag.front.center.service.prediagguide.init;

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
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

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
 * @Date 2023/2/1 20:47
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: PreDiagAdviceConfigInit
 * @Description: 查询查询配置位信息
 * @Version 1.0
 */
@Component
public class PreDiagAdviceConfigInit extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Resource
    private DuccUtil duccUtil;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        Object configIdObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_ID, Object.class);
        String material = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MATERIAL, String.class);
        Object configTypeObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_TYPE, Object.class);
        String pageFrom = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PAGE_FROM, String.class);
        if(configIdObj == null || material == null || configTypeObj == null){
            logger.info("PreDiagAdviceConfigInit->paramIsNull,configIdObj:{},configTypeObj:{},material:{}",configIdObj,configTypeObj,material);
            return null;
        }
        Long configId = Long.valueOf(configIdObj.toString());
        Integer configType = Integer.valueOf(configTypeObj.toString());
        Integer channel = getChannel(pageFrom,configType);
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        //如果是 渠道是6：搜索金刚页  需要区分问医生还是问非医
        if (channel.equals(ConfigChannelEnum.SEARCH_JINGANG.getCode())){
            //1 问非医
            adviceParamDTO.setRole(1);
        }
        adviceParamDTO.setConfigId(configId);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setPin(preDiagGuideBaseParam.getUserPin());
        AdviceAssociateDTO adviceAssociateDTO = null;
        adviceParamDTO.setChannel(channel);
        adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(adviceParamDTO);
        Date nowTime = new Date();
        if(adviceAssociateDTO == null
                || adviceAssociateDTO.getUseStatus() == null
                || adviceAssociateDTO.getStartTime() == null
                || adviceAssociateDTO.getEndTime() == null
                || adviceAssociateDTO.getUseStatus() != 1
                || adviceAssociateDTO.getStartTime().after(nowTime)
                || adviceAssociateDTO.getEndTime().before(nowTime)
        ){
            logger.info("PreDiagAdviceConfigInit--> find skuInfo is null");
            return null;
        }

        //判断渠道 如果渠道不相同，直接返回
        if (judgeChannel(channel, configType, adviceAssociateDTO)){
            return null;
        }

        //预问诊卡片 背景颜色
        dealDiagCard(adviceAssociateDTO);

        Boolean haveGuessAsk = Boolean.FALSE;
        if(CollectionUtil.isNotEmpty(adviceAssociateDTO.getMaterialList())){
            List<AdviceMaterialDTO> guessAsk = adviceAssociateDTO.getMaterialList().stream().filter(a-> StringUtil.isNotBlank(a.getRelativeMaterial())).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(guessAsk)){
                haveGuessAsk = Boolean.TRUE;
            }
        }
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK,haveGuessAsk);
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, adviceAssociateDTO);

        //猜你想问查询类型('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
        //上面已经判断了adviceAssociateDTO不为null
        String guessAskQueryType = Objects.equals(adviceAssociateDTO.getGuessAskDataSource(),2) ? "1" : (haveGuessAsk ? "2" : "");
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE,guessAskQueryType);
        logger.info("PreDiagAdviceConfigInit->getPreDiagExecuteInitData|adviceAssociateDTO={}, guessAskQueryType={}, haveGuessAsk={}",JsonUtil.toJSONString(adviceAssociateDTO), guessAskQueryType, haveGuessAsk);
        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_ADVICE_CONFIG;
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
                    LocalDateTime now = LocalDateTime.now();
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
//                                if (adviceAssociateDTO.getCardList().size() == 1) {
//                                    adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
//                                    adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
//                                    break;
//                                }
                                //一张图片和背景颜色时，不需要判断时间
                                if (cardInfoDTOS.size() == 1){
                                    adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
                                    adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
                                    break;
                                }

                                //多张图片和背景颜色时，需要判断时间，根据时间范围展示不同的图片
                                List<Integer> time = cardInfoDTO.getTime();
                                Integer startHour = time.get(0);
                                Integer endHour = time.get(1);
                                if(startHour < endHour){
                                    LocalDateTime start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                    LocalDateTime end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    if((now.isEqual(start) || now.isAfter(start))
                                            && now.isBefore(end)){
                                        adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
                                        adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
                                    }
                                }else {
                                    Integer nowHour = now.getHour();
                                    if(nowHour < startHour && nowHour >= endHour){
                                        continue;
                                    }
                                    LocalDateTime start = null;
                                    LocalDateTime end = null;
                                    // 跨明天
                                    if(nowHour >= startHour){
                                        start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                        end = now.plusDays(1).withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    }
                                    // 跨昨天
                                    if(nowHour <= endHour){
                                        start = now.plusDays(-1).withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                        end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    }
                                    if((now.isEqual(start) || now.isAfter(start))
                                            && now.isBefore(end)){
                                        adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
                                        adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
                                    }
                                }
//                                LocalDateTime start = LocalDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0);
//                                LocalDateTime end = LocalDateTime.now().withHour(endHour).withMinute(0).withSecond(0).withNano(0);
//
//
//                                if ((start.isBefore(now) || Objects.equals(start, now)) || (now.isBefore(end) || Objects.equals(end, now))) {
//                                    // start <= now <= end  命中
//                                    adviceAssociateDTO.setPreGuideTitleBarColor(titleColor);
//                                    adviceAssociateDTO.setIntroduceCardUrl(imgUrl);
//                                }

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
