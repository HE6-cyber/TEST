package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/14 10:43
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagWhetherUpgradeServiceProcess
 * @Description: ai引导提示-实验4
 * @Version 1.0
 */
@Component
public class PreDiagAIGuideShowCardProcess extends AbstractPreDiagGuideCodeProcessComponent {

    private final String OPERATION_TYPE_UPGRADE = "upgrade";

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAIGuideShowCardProcess.class);

    /**
     * 配置
     *     {
     *       "name": "preDiagAIGuideShowCardProcess",
     *       "action": "aiGuideShowCard",
     *       "attr": {
     *         "icon": "",
     *         "btnList": [
     *           {
     *             "text": "继续咨询药师",
     *             "operationType": "continue"
     *           },
     *           {
     *             "operationType": "upgrade",
     *             "cardBusinessScene": 130,
     *             "process": [
     *               1,
     *               2,
     *               3,
     *               4,
     *               5,
     *               6
     *             ],
     *             "btnTag": "PLUS专享"
     *           }
     *         ]
     *       }
     *     }
     *
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        // 咚咚不执行
        if(Objects.equals("dongDongCustomer",preDiagGuideBaseParam.findParamVal("pageFrom",String.class))){
            return null;
        }
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return null;
        }
        // 实验4才能继续运行
        if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),4)){
            JSONObject attrConfig = getAttrConfig(config);
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            if(CollectionUtil.isEmpty(cardList)){
                return null;
            }
            AdviceCardDTO card = null;
            for(AdviceCardDTO cardDTO : cardList){
                // 找实验4对应的卡片
                if(Objects.equals(cardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.GUIDE_AI_SUBMIT_CARD.getType())){
                    card = cardDTO;
                    break;
                }
            }
            if(Objects.isNull(card)) {
                return null;
            }

            // 处理标题
            JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
            extendData.put("title",card.getTitle());
            // 处理两个二级标题
            Map<String, String> subTitle = Maps.newHashMap();
            subTitle.put("text",card.getSubTitle());
            Map<String, String> subTitle2 = Maps.newHashMap();
            subTitle2.put("text",card.getSubTitle2());
            extendData.put("descList", Lists.newArrayList(subTitle,subTitle2));

            // 处理第二个按钮
            JSONArray btnList = extendData.getJSONArray("btnList");
            for (int i = 0;i<btnList.size();i++){
                JSONObject btn = btnList.getJSONObject(i);
                // 处理升级的卡片按钮
                if(Objects.equals(btn.getString("operationType"),OPERATION_TYPE_UPGRADE)){
                    String price = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.FAST_ORDER_PRICE, String.class);
                    UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
                    if(Objects.equals(attrConfig.getBoolean("addPrice"),true)){
                        btn.put("text",price+card.getButtonText());
                    }else{
                        btn.put("text",card.getButtonText());
                    }
                    if(Objects.isNull(userBeneficialDTO)){
                        // 如果非plus删除tag
                        btn.remove("btnTag");
                    }
                }
            }
            ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                    .action(getAction(config))
                    .text(config.getString(PreDiagGuideConstant.TEXT))
                    .build();
            processComponentModel.putAllExtendData(extendData.toJavaObject(new TypeReference<ConcurrentMap<String,Object>>(){}));
            return processComponentModel;
        }
        return null;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_AI_GUIDE_SHOW_CARD;
    }
}
