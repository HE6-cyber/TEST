package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagDrugInfoAndButtonProcess")
public class PreDiagDrugInfoAndButtonProcess extends AbstractPreDiagGuideCodeProcessComponent{
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DRUG_INFO_BUTTON_SYMPTOM;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String wareDetailChannelType = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.WARE_DETAIL_CHANNEL_TYPE,String.class);
        String O2OstoreId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.O2O_STORE_ID,String.class);
        String pageFrom = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PAGE_FROM,String.class);
        Map drugInfoMap = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DRUG_INFO_MAP, Map.class);
        Map skuInfoMap = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_SKU_INFO_MAP, Map.class);
        Object drugSkuId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID,Object.class);

        if(Objects.isNull(drugInfoMap) || drugInfoMap.isEmpty()){
            return null;
        }
        //主治功能
        Object indications = drugInfoMap.get("indications");
        //简版-主治功能
        Object indicationsBrief = drugInfoMap.get("indicationsBrief");
        //用法用量
        Object dosageAdministration = drugInfoMap.get("dosageAdministration");
        Map drugMap = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        //没有主治功能,只显示用法用量，否则显示其他药品信息
        if (Objects.isNull(indications) && Objects.isNull(indicationsBrief)){
            if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))){
                drugMap.put("dosageAdministration",drugInfoMap.get("dosageAdministrationBrief"));
            }else if(Objects.nonNull(dosageAdministration)){
                drugMap.put("dosageAdministration",dosageAdministration);
            }
            return build;
        }
        /**
         * 功能主治 indications
         * 用法用量 dosageAdministration
         * 有效期(月) shelfLife
         * 用药禁忌 contraindications
         * 储藏 storage
         * 注意事项  precautions
         * 不良反应 adverseReactions
         * 生产企业 manufacturer
         * 不良反应简版 adverseReactionsBrief、
         * 禁忌简版contraindicationsBrief、
         * 注意事项简版precautionsBrief、
         * 用法用量dosageAdministrationBrief、
         * 适应症简版indicationsBrief
         *其中 功能主治、 用法用量、用药禁忌、注意事项、不良反应 5字段有简洁版优先取简洁版本，否则取默认字段
         */
        //主治功能
        if (Objects.nonNull(indicationsBrief)){
            //如果简短的主治功能不为null 优先取简短版
            drugMap.put("indications",indicationsBrief);
        }else{
            drugMap.put("indications",indications);
        }
        if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))){
            drugMap.put("dosageAdministration",drugInfoMap.get("dosageAdministrationBrief"));
        }else if(Objects.nonNull(dosageAdministration)){
            drugMap.put("dosageAdministration",dosageAdministration);
        }
        if (Objects.nonNull(drugInfoMap.get("shelfLife"))){
            drugMap.put("shelfLife",drugInfoMap.get("shelfLife")+"月");
        }
        //优先取简短的用药禁忌
        if (Objects.nonNull(drugInfoMap.get("contraindicationsBrief"))){
            drugMap.put("contraindications",drugInfoMap.get("contraindicationsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("contraindications"))){
            drugMap.put("contraindications",drugInfoMap.get("contraindications"));
        }
        if (Objects.nonNull(drugInfoMap.get("storage"))){
            drugMap.put("storage",drugInfoMap.get("storage"));
        }
        // 优先取简短的 注意事项
        if (Objects.nonNull(drugInfoMap.get("precautionsBrief"))){
            drugMap.put("precautions",drugInfoMap.get("precautionsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("precautions"))){
            drugMap.put("precautions",drugInfoMap.get("precautions"));
        }
        // 优先取简短的 不良反应
        if (Objects.nonNull(drugInfoMap.get("adverseReactionsBrief"))){
            drugMap.put("adverseReactions",drugInfoMap.get("adverseReactionsBrief"));
        }else if (Objects.nonNull(drugInfoMap.get("adverseReactions"))){
            drugMap.put("adverseReactions",drugInfoMap.get("adverseReactions"));
        }
        if (Objects.nonNull(drugInfoMap.get("manufacturer"))){
            drugMap.put("manufacturer",drugInfoMap.get("manufacturer"));
        }
        Object buttonListConfig = drugMap.get(PreDiagGuideConstant.BUTTON_LIST);
        if(Objects.nonNull(buttonListConfig)){
            List<Map<String,String>> buttonList = (List<Map<String,String>>) buttonListConfig;
            //问医生按钮
            if(CollectionUtil.isNotEmpty(buttonList) && buttonList.size()>1) {
                Map<String,String> queryDoctor = buttonList.get(1);
                UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
                if(Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getResidueCount()) || userBeneficialDTO.getResidueCount() == 0){
                    queryDoctor.remove("tagImg");
                }
                String doctorJumpUrl = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1";
                if(StringUtil.isBlank(pageFrom)){
                    //pageFrom默认为YsmKpDoc
                    pageFrom = "YsmKpDoc";
                }
                doctorJumpUrl += "&pageFrom=" + pageFrom;
                if(Objects.nonNull(drugSkuId)){
                    doctorJumpUrl += "&drugSkuId=" + drugSkuId;
                }
                if(StringUtil.isNotBlank(O2OstoreId)){
                    doctorJumpUrl += "&storeId=" + O2OstoreId;
                }
                if(StringUtil.isNotBlank(wareDetailChannelType)){
                    doctorJumpUrl += "&wareDetailChannelType=" + wareDetailChannelType;
                }
                queryDoctor.put("jumpUrl",doctorJumpUrl);
            }
            //开方买药按钮
            if(CollectionUtil.isNotEmpty(buttonList) && buttonList.size()>0){
                //小时购屏蔽开方买药按钮
                if("1".equals(wareDetailChannelType)){
                    buttonList.remove(0);
                }else{
                    Map<String,String> buyButton = buttonList.get(0);
                    //没有drugSkuId，移除开方买药按钮
                    if(Objects.isNull(drugSkuId) && MapUtils.isNotEmpty(buyButton)){
                        buttonList.remove(0);
                    }
                    if(Objects.nonNull(drugSkuId) && MapUtils.isNotEmpty(buyButton)){
                        String jumpUrl = "https://item.m.jd.com/product/"+ drugSkuId +".html?shareappchannel=jdhapp";
                        buyButton.put("jumpUrl",jumpUrl);
                    }
                }
            }
        }
        build.putAllExtendData(drugMap);
        //放入sku相关信息
        if(MapUtils.isNotEmpty(skuInfoMap)){
            build.putExtendData("skuInfo",skuInfoMap);
        }
        return build;
    }


}
