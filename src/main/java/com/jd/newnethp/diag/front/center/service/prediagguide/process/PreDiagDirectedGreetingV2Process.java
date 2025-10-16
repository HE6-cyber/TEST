package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.*;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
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
 * 定向问诊引导语V2
 * @author liliting1
 * @date 2023年03月05日
 */
@Component
public class PreDiagDirectedGreetingV2Process extends AbstractPreDiagGuideCodeProcessComponent {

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
        Map<String, Object> textEnvMap = buildMap(waitReceptTimeDTO, doctorInfoDetailClientDTO, professionInfoClient,extendData);
        String greetingText = buildGreetingText(professionInfoClient,waitReceptTimeDTO,config,isDoctorOnlinePatient);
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
    private String buildGreetingText(ProfessionInfoClientDTO professionInfoClient,WaitReceptTimeDTO waitReceptTimeDTO, JSONObject config,Boolean isDoctorOnlinePatient){
        String doctorText;
        JSONObject attrConfig = getAttrConfig(config);
        if(Objects.equals(professionInfoClient.getProfessionType(),1)){
            // 医生
            if (waitReceptTimeDTO != null && !isDoctorOnlinePatient){
                doctorText = attrConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT);
            }else {
                doctorText = attrConfig.getString(PreDiagGuideConstant.DOCTOR_TEXT_DEFAULT);
            }
        }else{
            // 非医
            if (waitReceptTimeDTO != null && !isDoctorOnlinePatient) {
                doctorText = attrConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT);
            }else {
                doctorText = attrConfig.getString(PreDiagGuideConstant.NON_DOCTOR_TEXT_DEFAULT);
            }
        }
        return doctorText;
    }
    @NotNull
    private static Map<String, Object> buildMap(WaitReceptTimeDTO waitReceptTimeDTO, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, ProfessionInfoClientDTO professionInfoClient,JSONObject extendData) {
        Map<String, Object> textEnvMap = Maps.newHashMap();
        textEnvMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, doctorInfoDetailClientDTO);
        textEnvMap.put("professionInfo", professionInfoClient);
        if (waitReceptTimeDTO != null){
            BigDecimal personAverageDuration = waitReceptTimeDTO.getPersonAverageDuration();
            BigDecimal levelAverageDuration = waitReceptTimeDTO.getLevelAverageDuration();
//            医生当前时间<大盘平均值-30分钟：“（较同级别医生更快）”
//            大盘平均值-30分钟≤医生当前时间≤大盘平均值+30分钟： “（与同级别医生相似）”
//            医生当前时间>大盘平均值+30分钟“（较同级别医生更慢）”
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
            //waitReceptTimeDTO.getTimeFlag()==3 ,代表凌晨
            //用户下单时属于凌晨时段（00:00:00-04:59:59点）或者 医生当前时段的平均接诊时长 ≥ 60分钟，露出【我知道了按钮】
            //这个时间支持配置
            LocalTime now = LocalTime.now();
            Integer overTime = extendData.getInteger("overTime");
            List<String> timeRange = (List) extendData.getJSONArray("timeRange");
            LocalTime start = LocalTime.parse(timeRange.get(0));
            LocalTime end = LocalTime.parse(timeRange.get(1));
            boolean isBig = waitReceptTimeDTO.getPersonAverageDuration().compareTo(new BigDecimal(overTime)) >= 0;
            boolean isRange = now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end);
            if (isRange || isBig){
                //是否显示我知道了
                textEnvMap.put(PreDiagGuideConstant.SHOW_I_GET_IT_BTN,true);
            }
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
        return PreDiagComponentEnum.PROCESS_DIRECTED_GREETING_V2;
    }
}
