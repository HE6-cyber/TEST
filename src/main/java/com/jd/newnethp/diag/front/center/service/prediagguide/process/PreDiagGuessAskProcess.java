package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/2/3 14:16
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagGuessAskProcess
 * @Description: 猜你想问步骤
 * @Version 1.0
 */
@Component
public class PreDiagGuessAskProcess extends AbstractPreDiagGuideCodeProcessComponent {
    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagGuessAskProcess.class);

    private static final String LEADING = "leading";

    @Resource
    private DuccUtil duccUtil;

    /**
     * 配置
     *     {
     *       "name": "preDiagGuessAskProcess",
     *       "action": "guessAskProcess",
     *       "text": "猜你想问",
     *       "extendData": {
     *         "scriptScene":"GuessAskScript"
     *         "professionId": 0,
     *         "askRole": 1,
     *         "leading": {
     *           "icon": "xxxxx",
     *           "title": "如有症状问题或开方诉求，可咨询医生",
     *           "descList": [
     *             {
     *               "icon": "xxxxx"
     *             }
     *           ],
     *           "btnList": [
     *             {
     *               "btnTag": "PLUS专享"
     *             }
     *           ]
     *         }
     *       }
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        // 咚咚不执行
        if(Objects.equals("dongDongCustomer",preDiagGuideBaseParam.findParamVal("pageFrom",String.class))){
            return null;
        }
        String action = getAction(config);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        String scene = preDiagGuideBaseParam.getScene();
        Boolean havaScene = duccUtil.hasUccConfigByValue(DuccResource.PRE_DIAG_SYSTEM, DuccConstant.DIRECT_DIAG_INQUIRY_SCENE, scene);
        if(havaScene){
            Boolean contextVal = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DIRECTED_DIAG_AI_GUESSASK, Boolean.class);
            extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, contextVal != null ? Boolean.valueOf(contextVal.toString()) :Boolean.FALSE.toString());
            extendData.put(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, 1);
            processComponentModel.putAllExtendData(extendData);
            return processComponentModel;
        }

        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (Objects.nonNull(adviceAssociateDTO)) {
            Boolean guessAsk = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Objects.equals(guessAsk,Boolean.TRUE) ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class));
            if(MapUtils.isNotEmpty(extendData)){
                // 实验2才处理直接导购卡片-leading
                leadingHandle(preDiagGuideBaseParam,adviceAssociateDTO,extendData);
                logger.info("PreDiagGuessAskProcess-->getPreDiagExecuteProcessData extendData:{}",extendData.toJSONString());
            }
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            if (CollectionUtil.isNotEmpty(cardList)){
                AdviceCardDTO adviceCardDTO = cardList.stream().filter(e -> Objects.equals(e.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType())).findFirst().orElse(null);
                if (adviceCardDTO != null){
                    logger.info("PreDiagGuessAskProcess-->getPreDiagExecuteProcessData adviceCardDTO:{}",JsonUtil.toJSONString(adviceCardDTO));
                    String cardDTOExtendData = adviceCardDTO.getExtendData();
                    if (cardDTOExtendData != null){
                        Map<String,Object> map = JsonUtil.parseObject(cardDTOExtendData,new TypeReference<Map<String,Object>>(){});
                        if (!map.isEmpty()){
                            Object guideText = map.get(PreDiagGuideConstant.PRE_GUIDE_TEXT);
                            if (Objects.nonNull(guideText) && StringUtil.isNotBlank(String.valueOf(guideText))){
                                logger.info("PreDiagGuessAskProcess-->getPreDiagExecuteProcessData 11:{}",JsonUtil.toJSONString(guideText));
                                processComponentModel.setText(String.valueOf(guideText));
                            }
                            Object guideExample = map.get(PreDiagGuideConstant.PRE_GUIDE_EXAMPLE_TEXT);
                            if (Objects.nonNull(guideExample) && StringUtil.isNotBlank(String.valueOf(guideExample))){
                                extendData.put(PreDiagGuideConstant.PRE_GUIDE_EXAMPLE_KEY,String.valueOf(guideExample));
                            }
                            Object bottomInputText = map.get(PreDiagGuideConstant.PRE_GUIDE_EXAMPLE_BOTTOM_INPUT_TEXT);
                            if (Objects.nonNull(bottomInputText) && StringUtil.isNotBlank(String.valueOf(bottomInputText))){
                                extendData.put(PreDiagGuideConstant.PRE_GUIDE_EXAMPLE_BOTTOM_INPUT_TEXT,String.valueOf(bottomInputText));
                            }
                        }
                    }
                }
            }
        }
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private void leadingHandle(PreDiagGuideBaseParam preDiagGuideBaseParam,AdviceAssociateDTO adviceAssociateDTO,JSONObject extendData){
        if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),2)){
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            if(CollectionUtil.isEmpty(cardList)){
                extendData.remove(LEADING);
                return;
            }
            AdviceCardDTO card = null;
            for(AdviceCardDTO cardDTO : cardList){
                // 找实验2对应的卡片
                if(Objects.equals(cardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.GUIDE_CARD.getType())){
                    card = cardDTO;
                    break;
                }
            }
            if(Objects.isNull(card)) {
                extendData.remove(LEADING);
                return;
            }
            // 处理leading数据
            if(extendData.containsKey(LEADING)){
                JSONObject leading = extendData.getJSONObject(LEADING);
                JSONArray descList = leading.getJSONArray("descList");
                if(CollectionUtil.isNotEmpty(descList)){
                    JSONObject descObj = descList.getJSONObject(0);
                    descObj.put("text",card.getTitle());
                    leading.put("descList", Lists.newArrayList(descObj));
                }
                JSONArray btnList = leading.getJSONArray("btnList");
                if(CollectionUtil.isNotEmpty(btnList)){
                    String price = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.FAST_ORDER_PRICE, String.class);
                    UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
                    JSONObject btnObj = btnList.getJSONObject(0);
                    btnObj.put("text",price+card.getButtonText());
                    if(Objects.isNull(userBeneficialDTO)){
                        // 如果非plus删除tag
                        btnObj.remove("btnTag");
                    }
                    leading.put("btnList",Lists.newArrayList(btnObj));
                }
                extendData.put(LEADING,leading);
            }
        }else{
            // 非实验2直接干掉leading--不出直接导购卡片
            extendData.remove(LEADING);
        }

    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_GUESSASK_SYMPTOM;
    }
}
