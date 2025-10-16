package com.jd.newnethp.diag.front.center.service.prediagguide.result;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.GreetingList;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.AbstractPreDiagGuideCodeComponent;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component
public class PreDiagOldDataTransformationResult extends AbstractPreDiagGuideCodeComponent {

    private final Logger logger = LogUtil.getLogger(getClass());

    @Override
    protected void preDiagExecute(PreDiagGuideContext preDiagGuideContext, JSONObject config) {
        ProDiagGuideResultDTO proDiagGuideResultDTO = new ProDiagGuideResultDTO();

        List<GreetingList> greetings = new ArrayList<>();
        ConcurrentMap<String, ProcessComponentModel> preDiagGuideProcessMap = preDiagGuideContext.getPreDiagGuideProcessMap();
        Map<String,GreetingList> greetingListMap = Maps.newHashMap();
        for(ProcessComponentModel processComponentModel : preDiagGuideProcessMap.values()){
            GreetingList greetingList  = new GreetingList();
            greetingList.setGreeting(processComponentModel.getText());
            greetingList.setAction(processComponentModel.getAction());
            greetingList.setType(processComponentModel.getType());
            greetingList.setRole(processComponentModel.getRole());
            greetingList.setContinueMode(processComponentModel.getContinueMode());
            greetingList.setPauseMode(processComponentModel.getPauseMode());
            greetingList.setExtendData((Map<String, Object>) getFinalResult(processComponentModel.getExtendData()));
            greetings.add(greetingList);
            greetingListMap.put(processComponentModel.getAction(),greetingList);
        }
        proDiagGuideResultDTO.setGreetings(greetings);
        proDiagGuideResultDTO.setGreetingListMap(greetingListMap);
        String scene = preDiagGuideContext.getScene();
        if(scene.contains(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE)){
            scene = scene.replace(ProDiagGuideConstant.PARAM_ROUTE_INQUIRY_GUIDE_SCENE,"");
        }
        proDiagGuideResultDTO.setInquiryGuideScene(scene);
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST, List.class);
        proDiagGuideResultDTO.setPatientInfoListItemDTOList(patientInfoListItemDTOList);
        ConcurrentMap<String, Object> preDiagGuideAbilityMap = preDiagGuideContext.getPreDiagGuideAbilityMap();
        if(MapUtils.isNotEmpty(preDiagGuideAbilityMap)){
            proDiagGuideResultDTO.setCardBusinessScene(preDiagGuideContext.findVal(preDiagGuideAbilityMap,"cardBusinessScene",Integer.class));
            proDiagGuideResultDTO.setSubmitOrderBusinessScene(preDiagGuideContext.findVal(preDiagGuideAbilityMap,"submitOrderBusinessScene",Integer.class));
            proDiagGuideResultDTO.setRightsTotalNum(preDiagGuideContext.findVal(preDiagGuideAbilityMap,"rightsTotalNum",Integer.class));
            proDiagGuideResultDTO.setRightsResidueNum(preDiagGuideContext.findVal(preDiagGuideAbilityMap,"rightsTotalNum",Integer.class));
            proDiagGuideResultDTO.setRightProvider(preDiagGuideContext.findVal(preDiagGuideAbilityMap,"rightsResidueNum",Integer.class));
            proDiagGuideResultDTO.setExtendData((Map<String, Object>) getFinalResult(preDiagGuideAbilityMap));
        }
        ExpLabel expLabel = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_SPECIAL_AB_LABEL, ExpLabel.class);
        logger.info("PreDiagGuessAskProcess-->getPreDiagExecuteProcessData expLabel:{}",expLabel);
        if (Objects.nonNull(expLabel)){
            String jsonString = JsonUtil.toJSONString(expLabel);
            proDiagGuideResultDTO.setExperimentResult(JsonUtil.parseObject(jsonString,Map.class));
        }
        logger.info("PreDiagOldDataTransformationResult-兼容前预问诊格式的最终转换结果:{}", JsonUtil.toJSONString(proDiagGuideResultDTO));
        preDiagGuideContext.putResult("preDiagResult",proDiagGuideResultDTO);
    }



    /**
     * 获取最终数据格式--递归排重
     * @param result
     * @return
     */
    public Object getFinalResult(Object result){
        if(Objects.isNull(result)){
            return null;
        }
        if(result instanceof List){
            List emptyList = Lists.newArrayList();
            List listResult = (List)result;
            if(CollectionUtil.isEmpty(listResult)){
                return result;
            }
            listResult.forEach(data->{
                Object element = getFinalResult(data);
                if(Objects.nonNull(element)){
                    emptyList.add(element);
                }
            });
            if(CollectionUtil.isNotEmpty(emptyList)){
                return emptyList;
            }else{
                return null;
            }
        }
        if(result instanceof Map){
            Map emptyMap = Maps.newHashMap();
            Map mapResult = (Map) result;
            if(MapUtils.isEmpty(mapResult)){
                return null;
            }
            mapResult.forEach((k,v)->{
                Object element = getFinalResult(v);
                if(Objects.nonNull(element)){
                    emptyMap.put(k,element);
                }
            });
            return emptyMap;
        }
        if(StringUtil.isBlank(result.toString())){
            return null;
        }
        return result;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.RESULT_OLD_DATA_TRANSFORMATION;
    }



}
