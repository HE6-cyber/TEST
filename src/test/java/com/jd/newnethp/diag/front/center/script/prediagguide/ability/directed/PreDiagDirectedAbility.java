package com.jd.newnethp.diag.front.center.script.prediagguide.ability.directed;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 定向预问诊能力处理
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagDirectedAbility extends SingletonScript {

    // 中医科室
    private static final List<Long> TCMSecondDepartId = Lists.newArrayList(7300037L,
            7300038L,
            7300039L,
            7300041L,
            7300042L,
            7300043L,
            7300040L,
            7300044L,
            7300045L,
            7300103L,
            7300105L,
            7300107L,
            7300108L,
            7300112L,
            7300113L,
            7300114L,
            7300123L,
            7300124L,
            7300125L,
            7300126L,
            7300127L,
            7300128L,
            7300129L,
            7300130L,
            7300131L,
            7300132L,
            7300133L,
            7300134L,
            7300135L,
            7300136L,
            7300137L,
            7300224L);

    @Override
    public Object run(Binding binding){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        String diagSourceType = preDiagGuideContext.findContextVal("diagSourceType", String.class);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        DoctorServiceInfoClientDTO doctorService = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO_CLIENT_DTO, DoctorServiceInfoClientDTO.class);
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        PatientInfoListItemDTO diagPatient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT, PatientInfoListItemDTO.class);
        Boolean contextVal = false;
        String pin = preDiagGuideContext.getUserPin();

        try {
             contextVal = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DIRECTED_DIAG_AI_GUESSASK, Boolean.class);
        }catch (Exception e){
            logger.error("PreDiagDirectedAbility->run->contextVal,ignore it!!",e);
        }
        logger.info("PreDiagDirectedAbility->run->contextVal:{}", contextVal);
        if(MapUtils.isNotEmpty(nodeConfig)){
            JSONObject ability = nodeConfig.getJSONObject(PreDiagGuideConstant.ABILITY);
            ability.getJSONObject("topTips").put("label",professionInfoClient.getProfessionName()+"助手服务中");
            abilityMap.putAll(ability);
        }
        if (diagInfoDTO != null ){
            //支付状态 81-待支付 82-已支付 83-已退款
            Integer payStatus = diagInfoDTO.getPayStatus();
            Integer payFlag = PayStatusEnum.PAID.getPayStatus().equals(payStatus) ? 1 : 0;
            abilityMap.put("payFlag",payFlag);
        }

        if(Objects.nonNull(diagInfoDTO) && StringUtil.isNotBlank(diagInfoDTO.getDiseaseDesc())){
            abilityMap.put("skipAITriage",true);
            abilityMap.put("noSaveDraft",true);
        }

        Map<String,String> shareInfo = Maps.newHashMap();
        shareInfo.put("title",doctorInfoDetailClientDTO.getDoctorName()+"-"+doctorInfoDetailClientDTO.getDoctorTitleName()+"-"+doctorInfoDetailClientDTO.getHospitalName()+doctorInfoDetailClientDTO.getSecondDepartName());
        shareInfo.put("content","擅长："+doctorInfoDetailClientDTO.getDoctorGoodAt());
        shareInfo.put("buttonIcon",doctorInfoDetailClientDTO.getDoctorHeadPic());
        shareInfo.put("shareUrl","https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+doctorInfoDetailClientDTO.getDoctorId()+"&hy_entry=Share_FindDoc");
        abilityMap.put("shareInfo",shareInfo);
        abilityMap.put("doctorId",doctorInfoDetailClientDTO.getDoctorId());
        abilityMap.put("doctorName",doctorInfoDetailClientDTO.getDoctorName());
        abilityMap.put("doctorHeadPic",doctorInfoDetailClientDTO.getDoctorHeadPic());
        abilityMap.put("doctorProfessionType",professionInfoClient.getProfessionType());
        abilityMap.put("secondDepartId",doctorInfoDetailClientDTO.getSecondDepartId());
        DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(doctorService.getServiceTypeId(), doctorService.getBusinessTypeId());
        abilityMap.put("diagType",diagTypeEnum.getId());
        abilityMap.put("doctorServiceSkuId",doctorService.getSkuId());
        List<String> process = Lists.newArrayList();
        process.add("protocolZhiqingSysMsg");
        process.add("greeting");
        Integer businessScene = null;
        if(Objects.nonNull(diagInfoDTO)){
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            businessScene = innerBusinessData.getBusinessScene();
        }
        if(Objects.nonNull(diagInfoDTO)){
            if(diagInfoDTO.getDiagType() == 10004 || diagInfoDTO.getDiagType() == 10005 || diagInfoDTO.getDiagType() == 10006 || diagInfoDTO.getDiagType() == 10007 || diagInfoDTO.getDiagType() == 10008 || diagInfoDTO.getDiagType() == 10011 || diagInfoDTO.getDiagType() == 10012){
                diagInfoDTO = null;
            }
        }
        // 带问诊单
        if (Objects.nonNull(diagInfoDTO) && StringUtil.isNotBlank(diagInfoDTO.getDiseaseDesc())) {
            abilityMap.put("skipAITriage", true);
            abilityMap.put("noSaveDraft", true);
            process.add("autosymptom");
            // 走新的
            if(!Objects.equals(businessScene,128) && Objects.equals("newDiag",diagSourceType)){
                abilityMap.remove("skipAITriage");
                abilityMap.remove("noSaveDraft");
                process.remove("autosymptom");
                if (BooleanUtils.isTrue(contextVal)) {
                    process.add("aiGuessAskProcess");
                }else {
                    process.add("symptom");
                }
            }
            //覆盖inquiryGuideScene=68、70中的所有问诊场景值，有历史医患关系，就自动带入主诉和患者
        } else {
            //不带问诊单
            String pageFrom = preDiagGuideContext.findParamVal(PreDiagGuideConstant.PAGE_FROM,String.class);
            String defaultDiseaseDesc = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,String.class);
            if("BOTkangkang".equals(pageFrom) && StringUtil.isNotBlank(defaultDiseaseDesc)){
                process.add("autosymptom");
            }else {
                if(StringUtil.isNotBlank(defaultDiseaseDesc)){
                    process.add("autosymptom");
                }else{
                    if (BooleanUtils.isTrue(contextVal)) {
                        process.add("aiGuessAskProcess");
                    }else {
                        process.add("symptom");
                    }
                }
            }
        }
        if (Objects.nonNull(doctorInfoDetailClientDTO) &&
                TCMSecondDepartId.contains(doctorInfoDetailClientDTO.getSecondDepartId())) {
            process.add("aiUploadImg");
            if(process.contains("autosymptom")){
                process.remove("aiUploadImg");
            }
//            // 走新的
//            if (!"1".equals(ab)) {
//                // 除便捷复诊128外，其他问诊场景值，即便有历史医患关系，也不自动带入主诉和患者
//                if("2".equals(ab)){
//                    if(businessScene==128 && Objects.equals("newDiag",diagSourceType)){
//                        process.remove("aiUploadImg");
//                    }
//                }
//            }
        }
        if(Objects.nonNull(diagPatient) && Objects.nonNull(diagInfoDTO)){
            process.add("autoSelectPatient");
            // 走新的
            if(!Objects.equals(businessScene,128) && Objects.equals("newDiag",diagSourceType)){
                process.remove("autoSelectPatient");
                process.add("selectPatient");
            }
        }else{
            process.add("selectPatient");
        }
        process.add("serviceTips");
        process.add("recommendService");
        if(CollectionUtil.isNotEmpty(process)){
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}