package com.jd.newnethp.diag.front.center.script.prediagguide.ability.directed;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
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
 * 飞鸟特快定向预问诊能力处理
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagDirectedFeiNiaoAbility extends SingletonScript {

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
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        DoctorServiceInfoClientDTO doctorService = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO_CLIENT_DTO, DoctorServiceInfoClientDTO.class);
        String pin = preDiagGuideContext.getUserPin();

        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        PatientInfoListItemDTO diagPatient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT, PatientInfoListItemDTO.class);

        Boolean contextVal = false;
        try {
            contextVal = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DIRECTED_DIAG_AI_GUESSASK, Boolean.class);
        }catch (Exception e){
            logger.error("PreDiagDirectedFeiNiaoAbility->run->contextVal,ignore it!!",e);
        }
        logger.info("PreDiagDirectedFeiNiaoAbility->run->contextVal:{}", contextVal);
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
//        process.add("greeting");
       // if (expLabel != null && (expLabel.getLabel().equals("base") || expLabel.getLabel().equals("A") || expLabel.getLabel().equals("B"))) {
            if(Objects.nonNull(diagInfoDTO) && StringUtil.isNotBlank(diagInfoDTO.getDiseaseDesc())){
                abilityMap.put("skipAITriage", true);
                abilityMap.put("noSaveDraft", true);
                process.add("autosymptom");
            }else {
                if (BooleanUtils.isTrue(contextVal)) {
                    process.add("greeting");
                    process.add("aiGuessAskProcess");
                }else {
                    process.add("symptom");
                }
            }
//        }else{
//            if (BooleanUtils.isTrue(contextVal)) {
//                process.add("greeting");
//                process.add("aiGuessAskProcess");
//            }else {
//                process.add("symptom");
//            }
//        }
        if (Objects.nonNull(doctorInfoDetailClientDTO) &&
                TCMSecondDepartId.contains(doctorInfoDetailClientDTO.getSecondDepartId()) && Objects.isNull(diagInfoDTO)) {
            process.add("aiUploadImg");
        }
        if(Objects.nonNull(diagPatient)){
//            if (expLabel.getLabel().equals("C") || expLabel.getLabel().equals("D")){
//                process.add("selectPatient");
//            }else {
                process.add("autoSelectPatient");
           // }
        }else{
            process.add("selectPatient");
        }
//        process.add("serviceTips");
//        process.add("recommendService");
        process.add("supplySuit");
        if(CollectionUtil.isNotEmpty(process)){
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}