package com.jd.newnethp.diag.front.center.script.submitordercard;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public class SubmitOrderCardSceneProcessingScript extends Script {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run() {
        Binding binding = this.getBinding();
        SubmitOrderCardParamProcessorContext context = (SubmitOrderCardParamProcessorContext) binding.getVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY);
        if(Objects.isNull(context)){
            return null;
        }
        try{
//            if(!Lists.newArrayList("shanw118","hyxinren038").contains(context.getCardProcessorParam().getSubmitOrderCardParam().getUserPin())){
//                return null;
//            }
            JSONObject config = (JSONObject) binding.getVariable(SubmitOrderCardParamProcessorConstant.VEGA_CONFIG_PARAM_KEY);
            if(Objects.isNull(config)){
                return null;
            }
            JSONObject attr = config.getJSONObject(SubmitOrderCardParamProcessorConstant.CONFIG_ATTR);
            if(MapUtils.isEmpty(attr)){
                return null;
            }
            List<JSONObject> deptMappingScene = attr.getObject("deptMappingScene",new TypeReference<List<JSONObject>>(){});
            if(CollectionUtil.isEmpty(deptMappingScene)){
                return null;
            }
            String scene = context.getCardProcessorResult().getCardScene();
            Long secondDept = context.getCardProcessorParam().getSubmitOrderCardParam().getDepartmentCode();
            deptMappingScene.forEach(sceneConfig->{
                Set<Long> secondDeptList = sceneConfig.getObject("secondDeptList", new TypeReference<Set<Long>>(){});
                if(CollectionUtil.isEmpty(secondDeptList)){
                    return;
                }
                String sceneSuffix = sceneConfig.getString("sceneSuffix");
                if(secondDeptList.contains(secondDept) && StringUtil.isNotBlank(sceneSuffix)){
                    context.getCardProcessorResult().setCardScene(scene+sceneSuffix);
                }
            });
        }catch (Exception e){
            logger.info("SubmitOrderCardSceneProcessingScript-->error,pin:{}" ,context.getUserPin(),e);
        }
        return null;

    }
}
