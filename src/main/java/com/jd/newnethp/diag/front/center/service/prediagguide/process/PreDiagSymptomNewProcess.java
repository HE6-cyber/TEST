package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.utils.ArrayHashMap;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagSymptomNewProcess")
public class PreDiagSymptomNewProcess extends AbstractPreDiagGuideCodeProcessComponent{
    private final static String JUMP_URL_PREFIX = "https://item.m.jd.com/product/sku.html?shareappchannel=jdhapp";

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DRUG_QUERY_SYMPTOM;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        ConcurrentMap<String, Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        Object buttonListConfig = extendData.get(PreDiagGuideConstant.BUTTON_LIST);
        if(Objects.isNull(buttonListConfig)){
            return null;
        }
        List<Map<String,String>> buttonList = (List<Map<String,String>>) buttonListConfig;
        Object drugSkuId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID,Object.class);
        if(CollectionUtil.isNotEmpty(buttonList)&&buttonList.size()>1) {
            Map<String,String> queryDoctor = buttonList.get(1);
            UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
            if(Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getResidueCount()) || userBeneficialDTO.getResidueCount() == 0){
                queryDoctor.remove("tagImg");
            }
        }
        if(CollectionUtil.isNotEmpty(buttonList) && buttonList.size()>0){
            Map<String,String> buyButton = buttonList.get(0);
            if(Objects.isNull(drugSkuId) && MapUtils.isNotEmpty(buyButton)){
                buttonList.remove(0);
            }
            if(Objects.nonNull(drugSkuId) && MapUtils.isNotEmpty(buyButton)){
                String jumpUrl = JUMP_URL_PREFIX.replace("sku",drugSkuId.toString());
                buyButton.put("jumpUrl",jumpUrl);
            }
        }
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        build.putAllExtendData(extendData);
        return build;
    }
}
