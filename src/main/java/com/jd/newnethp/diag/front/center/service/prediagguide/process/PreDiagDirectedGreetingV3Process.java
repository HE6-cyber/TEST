package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.*;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.apache.commons.lang3.BooleanUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 定向问诊引导语V3
 * @author liliting1
 * @date 2023年03月05日
 */
@Component
public class PreDiagDirectedGreetingV3Process extends AbstractPreDiagGuideCodeProcessComponent {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    private static  final BigDecimal TIME_30_MINUTE= new BigDecimal(30);


    /**
     *
     * 配置
          {
            "name": "preDiagDirectedGreetingV2Process",
            "action": "greeting",
            "attr": {
             "doctorText": "'根据'+doctorInfoDetailClientDTO.doctorName+doctorInfoDetailClientDTO.professionName+'平时工作习惯推断，每次回复预计等待'+personAverageDuration+'(+tipText+)。'",
             "nonDoctorText": "'根据'+doctorInfoDetailClientDTO.doctorName+'平时工作习惯推断，每次回复预计等待{1}{2}）。'"
            }
          }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        String action = getAction(config);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null;
        }
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        WaitReceptTimeDTO waitReceptTimeDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DOCTOR_WAIT_RECEPT_TIME, WaitReceptTimeDTO.class);
        Boolean isDoctorOnlinePatientFlag = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HAS_DOCTOR_ONLINE_PATIENT, Boolean.class);
        JSONObject extendData = config.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        boolean isDoctorOnlinePatient = BooleanUtils.isTrue(isDoctorOnlinePatientFlag);
        Map<String, Object> textEnvMap = buildMap(waitReceptTimeDTO, doctorInfoDetailClientDTO, professionInfoClient,extendData,preDiagGuideBaseParam);
        String greetingText = buildGreetingText(professionInfoClient,waitReceptTimeDTO,config,isDoctorOnlinePatient,preDiagGuideBaseParam);
        String text = contentReplacementUtil.getContentByScript(textEnvMap,greetingText);
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        if (textEnvMap.containsKey(PreDiagGuideConstant.SHOW_I_GET_IT_BTN) && !isDoctorOnlinePatient){
            extendData.put(PreDiagGuideConstant.SHOW_I_GET_IT_BTN,textEnvMap.get(PreDiagGuideConstant.SHOW_I_GET_IT_BTN));
        }
        build.putAllExtendData(extendData);
        return build;
    }


    /**
     *
     * @param professionInfoClient
     * @param waitReceptTimeDTO
     * @param config
     * @param isDoctorOnlinePatient 是否是医带患 或者诊后关系
     * @return
     */
    private String buildGreetingText(ProfessionInfoClientDTO professionInfoClient,WaitReceptTimeDTO waitReceptTimeDTO, JSONObject config,Boolean isDoctorOnlinePatient,PreDiagGuideBaseParam preDiagGuideBaseParam){
        String doctorText;
        JSONObject attrConfig = getAttrConfig(config);
        // 判断是否存在医患关系：复用当前便捷复诊的方式，按医患是否存在会话判断，存在会话则有医患关系
        //如果不存在：按现有流程，导诊语和流程不做调整
        //如果存在，按勇聪的接口取最新单并进行判断：
        //（勇聪接口的逻辑：同一个医患pin，在哪个会话里说的最后一句话，那个会话就是这个pin最新的会话，最新单是取这个会话里最新的一个订单）
        //最新单是复诊续方(10004)、购药店送(10005)、员工体检(10006)、药诊店(10007)、私人医生(10008)、豫中医健康咨询(10011)、豫中医特需医疗(10012）：按现有流程，导诊语和流程不做调整
        //最新单不是以上类型：
        //导诊语：您正在向{doctor姓名}{doctor职业}复诊，如果有病情变化，请修改补充，方便医生更好地帮助您。
        //复用当前便捷复诊的方式，带参最近一条会话id，并流程auto，
        //若主诉、患者都能取到，则自动填入最后一条会话id最新单的主诉和患者信息（支持患者手动修改），直接展示提单卡
        //若最新单的患者已被删除，则auto到主诉，展示患者选择组件，选择后展示提单卡
        // 查最新单
        Object diagId = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DOCTOR_PATIENT_RECENT_DIAG,Object.class);
        if(null!=diagId){
            Object object = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,Object.class);
            DiagInfoDTO diagInfoDTO = (DiagInfoDTO) object;
            if(diagInfoDTO.getDiagType() == 10004 || diagInfoDTO.getDiagType() == 10005 || diagInfoDTO.getDiagType() == 10006 || diagInfoDTO.getDiagType() == 10007 || diagInfoDTO.getDiagType() == 10008 || diagInfoDTO.getDiagType() == 10011 || diagInfoDTO.getDiagType() == 10012){

            }else{
                doctorText = attrConfig.getString(PreDiagGuideConstant.DOCTOR_NON_DIAG_TYPE_TEXT);
                return doctorText;
            }
        }
        // 按下面老流程不做调整
        doctorText = attrConfig.getString(PreDiagGuideConstant.DOCTOR_BASE_TEXT);
        return doctorText;
    }
    @NotNull
    private static Map<String, Object> buildMap(WaitReceptTimeDTO waitReceptTimeDTO, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, ProfessionInfoClientDTO professionInfoClient,JSONObject extendData,PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Map<String, Object> textEnvMap = Maps.newHashMap();
        textEnvMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, doctorInfoDetailClientDTO);
        textEnvMap.put("professionInfo", professionInfoClient);
        if (waitReceptTimeDTO != null){
            BigDecimal personAverageDuration = waitReceptTimeDTO.getPersonAverageDuration();
            BigDecimal levelAverageDuration = waitReceptTimeDTO.getLevelAverageDuration();
            if (personAverageDuration.compareTo(levelAverageDuration.subtract(TIME_30_MINUTE)) < 0){
                textEnvMap.put("tipText","较同级别医生更快");
            }
            if (personAverageDuration.compareTo(levelAverageDuration.add(TIME_30_MINUTE)) > 0){
                textEnvMap.put("tipText","请您耐心等待");
            }
            if (personAverageDuration.compareTo(levelAverageDuration.subtract(TIME_30_MINUTE)) >=0
            && personAverageDuration.compareTo(levelAverageDuration.add(TIME_30_MINUTE)) <= 0){
                textEnvMap.put("tipText","与同级别医生相似");
            }
            textEnvMap.put("personAverageDuration",waitReceptTimeDTO.getWaitTimeText());
            //是否显示我知道了 和下面的互斥，新流程不展示btn了 展示预期管理的
            textEnvMap.put(PreDiagGuideConstant.SHOW_I_GET_IT_BTN,false);
            // 预期管理的显示
            textEnvMap.put(PreDiagGuideConstant.SHOW_POPUP_INFO_BTN,true);
        }
        return textEnvMap;
    }

    public static void main(String[] args) {
        String json = "{\"timeRange\":[\"00:00:00\",\"12:59:59\"]}";
        JSONObject extendData = JSONObject.parseObject(json);
        List<String> timeRange = (List) extendData.getJSONArray("timeRange");
        System.out.println(timeRange.get(0));
        LocalTime start = LocalTime.parse(timeRange.get(0));
        LocalTime end = LocalTime.parse(timeRange.get(1));

        LocalTime now = LocalTime.now();
        boolean isRange = now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end);
        System.out.println(isRange);
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_PRE_DIAG_DIRECTED_GREETING_V3_PROCESS;
    }
}
