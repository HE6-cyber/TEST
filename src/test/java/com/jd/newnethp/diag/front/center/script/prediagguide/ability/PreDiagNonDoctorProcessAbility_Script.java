package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagNonDoctorProcessAbility_Script extends SingletonScript {

    @Override
    public Object run(Binding binding){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);

        if(Objects.isNull(adviceAssociateDTO)){
            return null;
        }

        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        if (CollectionUtil.isNotEmpty(cardList)){
            AdviceCardDTO adviceCardDTO = cardList.stream().filter(e -> Objects.equals(e.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType())).findFirst().orElse(null);
            if (adviceCardDTO != null){
                logger.info("PreDiagNonDoctorSymptomProcess-->getPreDiagExecuteProcessData adviceCardDTO:{}",JsonUtil.toJSONString(adviceCardDTO));
                String cardDTOExtendData = adviceCardDTO.getExtendData();
                if (cardDTOExtendData != null){
                    JSONObject extMap = JsonUtil.parseObject(cardDTOExtendData);
                    if (MapUtils.isNotEmpty(extMap)){
                        Boolean showCarousel = extMap.getBoolean("showCarousel");
                        if (Objects.equals(Boolean.FALSE,showCarousel)){
                            abilityMap.put("showTextSwiper",1);
                        }
                        String navigationTitle = extMap.getString("navigationTitle");
                        if (StringUtil.isNotBlank(navigationTitle)){
                            abilityMap.put("navigationTitle",navigationTitle);
                        }
                        String customHeadPic = extMap.getString("customHeadPic");
                        if (StringUtil.isNotBlank(customHeadPic)){
                            abilityMap.put("customHeadPic",customHeadPic);
                        }
                    }
                }
            }
        }
        logger.info("PreDiagNonDoctorProcessAbility_Script->binding={}", JsonUtil.toJSONString(preDiagGuideContext));
        List<String> process = null;
        if(Objects.equals("dongDongCustomer",preDiagGuideContext.findParamVal("pageFrom",String.class))){
            // 免费
            if (Objects.equals(adviceAssociateDTO.getPayType(), 0)) {
                process = Lists.newArrayList(
                        "greeting",
                        "protocolZhiqingSysMsg",
                        "feiyiLoadInquiry",
                        "feiyiNoInquiry");
            }else{
                process = Lists.newArrayList(
                        "greeting",
                        "protocolZhiqingSysMsg",
                        "recommendService",
                        "feiyiNoInquiry");
            }
        }else{
            if (Objects.equals(adviceAssociateDTO.getPayType(), 0)) {
                if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),3)){
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "aiAutoGuide",
                            "protocolZhiqingSysMsg",
                            "feiyiLoadInquiry",
                            "feiyiNoInquiry");
                }else if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),4)){
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "aiGuideShowCard",
                            "protocolZhiqingSysMsg",
                            "feiyiLoadInquiry",
                            "feiyiNoInquiry");
                }else{
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "protocolZhiqingSysMsg",
                            "feiyiLoadInquiry",
                            "feiyiNoInquiry");
                }

            }else{
                if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),3)){
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "aiAutoGuide",
                            "protocolZhiqingSysMsg",
                            "recommendService",
                            "feiyiNoInquiry");
                }else if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),4)){
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "aiGuideShowCard",
                            "protocolZhiqingSysMsg",
                            "recommendService",
                            "feiyiNoInquiry");
                }else{
                    process = Lists.newArrayList(
                            "greeting",
                            "aiGuessAskProcess",
                            "protocolZhiqingSysMsg",
                            "recommendService",
                            "feiyiNoInquiry");
                }
            }
        }

        if(CollectionUtil.isNotEmpty(process)){
            // 有头图不展示引导语
//            if(StringUtil.isNotBlank(adviceAssociateDTO.getIntroduceCardUrl())){
//                process.remove("greeting");
//            }
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}