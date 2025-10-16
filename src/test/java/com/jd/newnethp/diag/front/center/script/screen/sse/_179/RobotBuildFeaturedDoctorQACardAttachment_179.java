package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.qa.JdhDiagQaInfoExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.content.common.dto.ContentDiagDTO;
import com.jdh.content.common.dto.DiagQaDTO;
import com.jdh.content.common.dto.DoctorInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 精选医生答疑卡片构建
 */
public class RobotBuildFeaturedDoctorQACardAttachment_179 extends SingletonScript {


    private static final String JUMP_URL = "https://laputa.healthjd.com/qa-detail/qa/%s?diagId=%s&hypageFrom=1";

    @Resource
    private JdhDiagQaInfoExportRpc jdhDiagQaInfoExportRpc;

    @Override
    public Object run(Binding binding) {
        Map<String,Object> resultMap  = new HashMap<>();
        logger.info("RobotBuildFeaturedDoctorQACardAttachment.run ==>binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> chatKeyWords =new HashMap<>();
        if (!binding.hasVariable("chatKeyWords")){
            logger.error("RobotBuildFeaturedDoctorQACardAttachment.run chatKeyWords为空");
            return resultMap;
        }
        chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        JSONObject jsonObject = buildTemplateData(chatKeyWords);
        resultMap.put("data",jsonObject);
        return resultMap;
    }


    private JSONObject   buildTemplateData(Map<String,Object> chatKeyWords){
        // consultation_ids
        if (!chatKeyWords.containsKey("consultation_ids")) {
            return null;
        }
        List<Long> diagIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("consultation_ids")), Long.class);
        List<DiagQaDTO> diagQaDTOList = jdhDiagQaInfoExportRpc.queryQaList(diagIdList);
        if (CollectionUtils.isEmpty(diagQaDTOList)) {
            return null;
        }
        diagQaDTOList = diagQaDTOList.stream().filter(a->Objects.equals(a.getDisplayFlag(),1)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(diagQaDTOList)) {
            return null;
        }
        if (diagQaDTOList.size() >= 4) {
            diagQaDTOList = diagQaDTOList.subList(0, 3);
        }
        List<JSONObject> diagQaDataList = new ArrayList<>();
        for (DiagQaDTO diagQaDTO : diagQaDTOList) {
            JSONObject diagQaData = new JSONObject();
            String introduction = removeHtmlTags(diagQaDTO.getIntroduction());
            String suggestion = removeHtmlTags(diagQaDTO.getSuggestion());
            diagQaData.put("question", introduction);
            diagQaData.put("answer",suggestion);
            diagQaData.put("contentId",diagQaDTO.getContentId());
            diagQaData.put("diagId",diagQaDTO.getDiagId());
            diagQaData.put("jumpUrl",JUMP_URL.replaceAll("%s",String.valueOf(diagQaDTO.getDiagId())));
            JSONObject doctorInfo = new JSONObject();
            List<DoctorInfoDTO> doctorInfos = diagQaDTO.getDoctorInfos();
            if (CollectionUtil.isNotEmpty(doctorInfos)){
                doctorInfo.put("doctorHeadImg", doctorInfos.get(0).getDoctorHeadImg());
                doctorInfo.put("docName", doctorInfos.get(0).getDocName());
                doctorInfo.put("titleName", doctorInfos.get(0).getTitleName());
                doctorInfo.put("hospitalName", doctorInfos.get(0).getHospitalName());
                if( Objects.equals(3,doctorInfos.get(0).getHospitalGrade())) {
                    doctorInfo.put("hospitalGradeName", "三甲");
                }
                diagQaData.put("doctorInfo", doctorInfo);
            }
            JSONObject patient = new JSONObject();
            List<ContentDiagDTO> contentDiagDTOS = diagQaDTO.getContentDiags();
            if (CollectionUtil.isNotEmpty(contentDiagDTOS)){
//                patient.put("doctorHeadImg", contentDiagDTOS.get(0).get);
                patient.put("patientAge", contentDiagDTOS.get(0).getPatientAge());
                patient.put("patientSex", contentDiagDTOS.get(0).getPatientSex());
                patient.put("diagnoseStartTime", contentDiagDTOS.get(0).getDiagnoseStartTime());
                diagQaData.put("patient", patient);
            }
            diagQaDataList.add(diagQaData);
        }
        JSONObject selectDoctorAnswerCard = new JSONObject();

        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "患友问诊案例参考");
        dataObj.put("list", diagQaDataList);
        selectDoctorAnswerCard.put("data",dataObj);
        selectDoctorAnswerCard.put("code", "featuredDoctorQACard");
        selectDoctorAnswerCard.put("position", "list");
        return selectDoctorAnswerCard;

    }


    public static String removeHtmlTags(String htmlContent) {
        if (htmlContent == null) {
            return null;
        }
        // 使用正则表达式匹配 HTML 标签
        Pattern pattern = Pattern.compile("<[^>]+>");
        Matcher matcher = pattern.matcher(htmlContent);
        // 将 HTML 标签替换为空字符串
        return matcher.replaceAll("");
    }

}
