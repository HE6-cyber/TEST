package com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PreSubmitOrderProcessService;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 开药门诊2.0，提单前置数据处理
 *
 * @author pengdeman
 */
@Slf4j
@Service("applyPrescribe")
public class ApplyPrescribeNewServiceImpl implements PreSubmitOrderProcessService {

    /**
     * 确诊时间
     */
    public static final String DIAGNOSIS_TIME = "diagnosisTime";

    /**
     * 确诊医院
     */
    public static final String DIAGNOSIS_HOSPITAL_NAME = "diagnosisHospitalName";

    /**
     * 确诊疾病
     */
    public static final String DIAGNOSIS_DISEASE_NAMES = "diagnosisDiseaseNames";

    /**
     * 购买药品
     */
    public static final String DRUG_SKU_INFOS = "drugSkuInfos";

    /**
     * 疾病描述拼接模版
     */
    public static String DISEASE_DESC_TEMPLATE = "{0}于{1}线下确诊为{2}";

    public static String DISEASE_DESC_TEMPLATE_BACKUP = "线下确诊为{0}";

    /**
     * 问诊卡疾病描述拼接模版
     */
    public static String CARD_DISEASE_DESC_TEMPLATE = "{0}于{1}线下确诊为{2}。申请续方药品：{3}";

    public static String CARD_DISEASE_DESC_TEMPLATE_BACKUP = "线下确诊为{0}。申请续方药品：{1}";

    @Override
    public ProcessResult preSubmitOrderProcess(DiagOrderParam diagOrderParam) {

        log.info("ApplyPrescribeNewServiceImpl->preSubmitOrderProcess->diagOrderParam={}", JsonUtil.toJSONString(diagOrderParam));

        // 入参校验+数据格式转换
        JSONObject paramExtendData = this.checkParam(diagOrderParam);

        // 获取药品信息
        String drugNameStr = this.buildDrugNameStr(paramExtendData);

        // 获取疾病描述信息
        diagOrderParam.setDiseaseDesc(this.buildDiseaseDesc(drugNameStr, paramExtendData));

        // businessExtend扩展字段数据补充
        JSONObject businessExtendData = this.buildBusinessExtend(drugNameStr, paramExtendData);
        diagOrderParam.setBusinessExtendData(JsonUtil.toJSONString(businessExtendData));

        return new ProcessResult(true, null, null);
    }

    /**
     * 构建药品信息
     *
     * @param paramExtendData 入参
     * @return 药品信息拼接
     */
    private String buildDrugNameStr(JSONObject paramExtendData) {
        List<DrugSkuInfo> drugSkuInfos = JsonUtil.parseArray(paramExtendData.getString(DRUG_SKU_INFOS), DrugSkuInfo.class);
        StringBuilder drugNamesStr = new StringBuilder();
        for (DrugSkuInfo drugSkuInfo : drugSkuInfos) {
            drugNamesStr.append(drugSkuInfo.getDrugName()).append("*").append(drugSkuInfo.getNum()).append("、");
        }
        String drugNameStr = drugNamesStr.substring(0,drugNamesStr.length()-1);
        log.info("ApplyPrescribeNewServiceImpl->buildDrugNameStr->drugNameStr={}", drugNameStr);
        return drugNameStr;
    }

    /**
     * 构建疾病描述
     *
     * @param drugNameStr 药品信息
     * @param paramExtendData 入参对象
     * @return 疾病描述
     */
    private String buildDiseaseDesc(String drugNameStr, JSONObject paramExtendData) {
        List<String> diagnosisDiseaseNames = JsonUtil.parseArray(paramExtendData.getString(DIAGNOSIS_DISEASE_NAMES), String.class);
        String joinDiagnosisDiseaseNames = String.join(",", diagnosisDiseaseNames);
        String diagnosisTime = paramExtendData.getString(DIAGNOSIS_TIME);
        String diagnosisHospitalName = paramExtendData.getString(DIAGNOSIS_HOSPITAL_NAME);

        String diseaseDesc = null;
        if(StringUtils.isBlank(diagnosisTime) || StringUtils.isBlank(diagnosisHospitalName)){
            diseaseDesc = MessageFormat.format(CARD_DISEASE_DESC_TEMPLATE_BACKUP, joinDiagnosisDiseaseNames, drugNameStr);
        }else {
            diseaseDesc = MessageFormat.format(CARD_DISEASE_DESC_TEMPLATE, diagnosisTime, diagnosisHospitalName, joinDiagnosisDiseaseNames, drugNameStr);
        }

        // 最大字符限制
        if (diseaseDesc.length() > 500) {
            diseaseDesc = diseaseDesc.substring(0, 500);
        }
        return diseaseDesc;
    }

    /**
     * 构建问诊卡疾病描述
     *
     * @param paramExtendData 入参对象
     * @return 疾病描述
     */
    private String buildCardDiseaseDesc(JSONObject paramExtendData) {
        List<String> diagnosisDiseaseNames = JsonUtil.parseArray(paramExtendData.getString(DIAGNOSIS_DISEASE_NAMES), String.class);
        String joinDiagnosisDiseaseNames = String.join(",", diagnosisDiseaseNames);
        String diagnosisTime = paramExtendData.getString(DIAGNOSIS_TIME);
        String diagnosisHospitalName = paramExtendData.getString(DIAGNOSIS_HOSPITAL_NAME);

        String diseaseDesc = null;
        if(StringUtils.isBlank(diagnosisTime) || StringUtils.isBlank(diagnosisHospitalName)){
            diseaseDesc = MessageFormat.format(DISEASE_DESC_TEMPLATE_BACKUP, joinDiagnosisDiseaseNames);
        }else {
            diseaseDesc = MessageFormat.format(DISEASE_DESC_TEMPLATE, diagnosisTime, diagnosisHospitalName, joinDiagnosisDiseaseNames);
        }

        // 最大字符限制
        if (diseaseDesc.length() > 500) {
            diseaseDesc = diseaseDesc.substring(0, 500);
        }
        return diseaseDesc;
    }

    /**
     * 构建扩展字段
     *
     * @param paramExtendData 入参对象
     */
    private JSONObject buildBusinessExtend(String drugNameStr, JSONObject paramExtendData) {

        JSONObject businessExtendObject = new JSONObject();
        businessExtendObject.put("drugSkuInfos",paramExtendData.get("drugSkuInfos"));
        if (Objects.nonNull(paramExtendData.get("symptomInfo"))) {
            businessExtendObject.put("symptomInfo", paramExtendData.get("symptomInfo"));
        }
        if (Objects.nonNull(paramExtendData.get("patientCheckDiseases"))) {
            businessExtendObject.put("patientCheckDiseases", paramExtendData.get("patientCheckDiseases"));
        }

        // 为了兼容APP发版，新增问诊卡片信息：疾病描述和续方药品拆分处理
        List<Map<String, String>> diagCardInfo = new ArrayList<>();
        Map<String, String> diseaseInfo = Maps.newHashMapWithExpectedSize(8);
        diseaseInfo.put("title", "病情描述");
        diseaseInfo.put("text", this.buildCardDiseaseDesc(paramExtendData));
        diagCardInfo.add(diseaseInfo);
        Map<String, String> drugInfo = Maps.newHashMapWithExpectedSize(8);
        drugInfo.put("title", "续方药品");
        drugInfo.put("text", drugNameStr);
        diagCardInfo.add(drugInfo);
        businessExtendObject.put("diagCardInfo", diagCardInfo);

        return businessExtendObject;

    }

    /**
     * 校验入参
     *
     * @param diagOrderParam 参数
     * @return 入参jsonObject
     */
    private JSONObject checkParam(DiagOrderParam diagOrderParam) {
        String paramExtendData = diagOrderParam.getParamExtendData();
        if (StringUtil.isEmpty(paramExtendData)){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject paramExtendDataJsonObject = JsonUtil.parseObject(paramExtendData);
//        if (Objects.isNull(paramExtendDataJsonObject.get(DIAGNOSIS_TIME))){
//            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
//        }
//        if (Objects.isNull(paramExtendDataJsonObject.get(DIAGNOSIS_HOSPITAL_NAME))){
//            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
//        }
        if (Objects.isNull(paramExtendDataJsonObject.get(DIAGNOSIS_DISEASE_NAMES))){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return paramExtendDataJsonObject;
    }

    public static class DrugSkuInfo{

        private String drugName;

        private Integer num;

        public String getDrugName() {
            return drugName;
        }

        public void setDrugName(String drugName) {
            this.drugName = drugName;
        }

        public Integer getNum() {
            return num;
        }

        public void setNum(Integer num) {
            this.num = num;
        }
    }
}
