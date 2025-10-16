package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.CardInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 查询查询配置位信息
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagAdviceConfigInit")
public class ProDiagAdviceConfigInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Object configIdObj = proDiagGuideContext.getParamMap().get("configId");
        Object materialObj = proDiagGuideContext.getParamMap().get("material");
        Object configTypeObj = proDiagGuideContext.getParamMap().get("configType");
        Object pageFrom = proDiagGuideContext.getParamMap().get("pageFrom");
        if(configIdObj == null || materialObj == null || configTypeObj == null){
            return;
        }
        Long configId = Long.valueOf(configIdObj.toString());
        String material = materialObj.toString();
        Integer configType = Integer.valueOf(configTypeObj.toString());
        Integer channel = getChannel(pageFrom,configType);
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        //如果是 渠道是6：搜索金刚页  需要区分问医生还是问非医
        if (channel == AdviceConfigEnumCollection.ConfigChannelEnum.SEARCH_JINGANG.getCode()){
            //1 问非医
            adviceParamDTO.setRole(1);
        }
        adviceParamDTO.setConfigId(configId);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setPin(proDiagGuideContext.getUserPin());
        AdviceAssociateDTO adviceAssociateDTO = null;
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
            logger.info("ProDiagSkuInfoInitImpl--> find skuInfo is null");
            return;
        }

        //判断渠道 如果渠道不相同，直接返回
        if (judgeChannel(channel, configType, adviceAssociateDTO)) return;

        //预问诊卡片 背景颜色
        JSONObject adviceConfigJsonObject = dealDiagCard(proDiagGuideContext, adviceAssociateDTO);

        Boolean haveGuessAsk = false;
        if(CollectionUtil.isNotEmpty(adviceAssociateDTO.getMaterialList())){
            List<AdviceMaterialDTO> guessAsk = adviceAssociateDTO.getMaterialList().stream().filter(a->StringUtil.isNotBlank(a.getRelativeMaterial())).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(guessAsk)){
                haveGuessAsk = true;
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK,true);
            }
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, adviceConfigJsonObject);

        //猜你想问查询类型('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
        //上面已经判断了adviceAssociateDTO不为null
        String guessAskQueryType = Objects.equals(adviceAssociateDTO.getGuessAskDataSource(),2) ? "1" : (haveGuessAsk ? "2" : "");
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE,guessAskQueryType);
    }


    private JSONObject dealDiagCard(ProDiagGuideContext proDiagGuideContext, AdviceAssociateDTO adviceAssociateDTO) {
        JSONObject adviceConfigJsonObject = JSONObject.parseObject(JsonUtil.toJSONString(adviceAssociateDTO));
        try {
            if (AdviceConfigEnumCollection.ConfigType.isNonDoctorCard(adviceAssociateDTO.getConfigType())){
                adviceConfigJsonObject.put("backGroundImgUrl",adviceAssociateDTO.getIntroduceCardUrl());
                adviceConfigJsonObject.put("titleColor",adviceAssociateDTO.getPreGuideTitleBarColor());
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
                        logger.info("ProDiagJdDoctorAdviceConfigInitImpl->dealAdviceConfig|cardInfoDTOS={}", JsonUtil.toJSONString(cardInfoDTOS));
                        if (CollectionUtil.isNotEmpty(cardInfoDTOS)) {
                            for (CardInfoDTO cardInfoDTO : cardInfoDTOS) {
                                String imgUrl = cardInfoDTO.getImgUrl();
                                String titleColor = cardInfoDTO.getTitleColor();
                                //一张图片和背景颜色时，不需要判断时间
                                if (adviceAssociateDTO.getCardList().size() == 1) {
                                    adviceConfigJsonObject.put("titleColor", titleColor);
                                    adviceConfigJsonObject.put("backGroundImgUrl", imgUrl);
                                    break;
                                }
                                //多张图片和背景颜色时，需要判断时间，根据时间范围展示不同的图片
                                List<Integer> time = cardInfoDTO.getTime();
                                Integer startHour = time.get(0);
                                Integer endHour = time.get(1);
//                                LocalDateTime start = LocalDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0);
//                                LocalDateTime end = LocalDateTime.now().withHour(endHour).withMinute(0).withSecond(0).withNano(0);
//
//                                LocalDateTime now = LocalDateTime.now();
//                                if ((start.isBefore(now) || Objects.equals(start, now)) || (now.isBefore(end) || Objects.equals(end, now))) {
                                    // start <= now <= end  命中
                                if (startHour < endHour) {
                                    LocalDateTime start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                    LocalDateTime end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    if ((now.isEqual(start) || now.isAfter(start))
                                            && now.isBefore(end)) {
                                        adviceConfigJsonObject.put("titleColor", titleColor);
                                        adviceConfigJsonObject.put("backGroundImgUrl", imgUrl);
                                    }
                                } else {
                                    Integer nowHour = now.getHour();
                                    if (nowHour < startHour && nowHour >= endHour) {
                                        continue;
                                    }
                                    LocalDateTime start = null;
                                    LocalDateTime end = null;
                                    // 跨明天
                                    if (nowHour >= startHour) {
                                        start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                        end = now.plusDays(1).withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    }
                                    // 跨昨天
                                    if (nowHour <= endHour) {
                                        start = now.plusDays(-1).withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                        end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                                    }
                                    if ((now.isEqual(start) || now.isAfter(start))
                                            && now.isBefore(end)) {
                                        // start <= now <= end  命中
                                        adviceConfigJsonObject.put("titleColor", titleColor);
                                        adviceConfigJsonObject.put("backGroundImgUrl", imgUrl);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }catch (Exception e){
            logger.error("ProDiagJdDoctorAdviceConfigInitImpl->dealAdviceConfig is error", JsonUtil.toJSONString(adviceConfigJsonObject),e);
        }
       return adviceConfigJsonObject;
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
            if (!Objects.equals(adviceAssociateDTOChannel,channel)){
                return true;
            }
        }
        return false;
    }

    private Integer getChannel(Object pageFrom, Integer configType) {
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
}
