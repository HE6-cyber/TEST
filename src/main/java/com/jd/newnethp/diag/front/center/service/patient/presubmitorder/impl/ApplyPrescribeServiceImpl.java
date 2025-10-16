package com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PreSubmitOrderProcessService;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;


/**
 * 申请开药提单前置预处理逻辑
 *
 * @author pengdeman
 * @date 2022-04-24 18:48
 */
@Deprecated
@Slf4j
@Service("applyPrescribe-deprecated")
public class ApplyPrescribeServiceImpl implements PreSubmitOrderProcessService {

    /**
     *
     */
    public static final String DIAGNOSIS_HOSPITAL_NAME = "diagnosisHospitalName";
    /**
     *
     */
    public static final String DIAGNOSIS_DISEASE_NAMES = "diagnosisDiseaseNames";
    /**
     *
     */
    public static final String DRUG_SKU_INFOS = "drugSkuInfos";
    /**
     *
     */
    public static final String DIAGNOSIS_TIME = "diagnosisTime";
    /**
     *
     */
    public static String DISEASE_DESC_TEMPLATE = "{0}于{1}线下确诊为{2}。申请续方药品：{3}";


    @Override
    public ProcessResult preSubmitOrderProcess(DiagOrderParam diagOrderParam) {

        String paramExtendData = diagOrderParam.getParamExtendData();
        if (StringUtil.isEmpty(paramExtendData)){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject paramExtendDataJsonObject = JsonUtil.parseObject(paramExtendData);

        //businessExtendObject组装
        JSONObject businessExtendObject = this.buildBusinessExtendObject(paramExtendDataJsonObject);
        diagOrderParam.setBusinessExtendData(JsonUtil.toJSONString(businessExtendObject));

        //diseaseDesc组装
        String diseaseDesc = this.buildDiseaseDesc(paramExtendDataJsonObject);
        diagOrderParam.setDiseaseDesc(diseaseDesc);

        return new ProcessResult(true, null, null);
    }

    /**
     * getBusinessExtendObject
     * @param paramExtendDataJsonObject
     * @return
     */
    private JSONObject buildBusinessExtendObject(JSONObject paramExtendDataJsonObject) {

        JSONObject businessExtendObject = new JSONObject();
        businessExtendObject.put("drugSkuInfos",paramExtendDataJsonObject.get("drugSkuInfos"));
        if (Objects.nonNull(paramExtendDataJsonObject.get("symptomInfo"))) {
            businessExtendObject.put("symptomInfo", paramExtendDataJsonObject.get("symptomInfo"));
        }

        return businessExtendObject;
    }

    /**
     * buildDiseaseDesc
     * @param paramExtendDataJsonObject
     * @return
     */
    private String buildDiseaseDesc(JSONObject paramExtendDataJsonObject) {


        if (paramExtendDataJsonObject.get(DIAGNOSIS_TIME) == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if (paramExtendDataJsonObject.get(DIAGNOSIS_HOSPITAL_NAME) == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if (paramExtendDataJsonObject.get(DIAGNOSIS_DISEASE_NAMES) == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        String diagnosisTime = paramExtendDataJsonObject.getString(DIAGNOSIS_TIME);
        String diagnosisHospitalName = paramExtendDataJsonObject.getString(DIAGNOSIS_HOSPITAL_NAME);
        List<String> diagnosisDiseaseNames = JsonUtil.parseArray(paramExtendDataJsonObject.getString(DIAGNOSIS_DISEASE_NAMES), String.class);
        String joinDiagnosisDiseaseNames = String.join(",", diagnosisDiseaseNames);
        List<DrugSkuInfo> drugSkuInfos = JsonUtil.parseArray(paramExtendDataJsonObject.getString(DRUG_SKU_INFOS), DrugSkuInfo.class);
        StringBuilder diagnosisDiseaseNamesStr = new StringBuilder();
        for (DrugSkuInfo drugSkuInfo : drugSkuInfos) {
            diagnosisDiseaseNamesStr.append(drugSkuInfo.getDrugName()).append("*").append(drugSkuInfo.getNum()).append(",");
        }

        String format = MessageFormat.format(DISEASE_DESC_TEMPLATE,
                diagnosisTime,
                diagnosisHospitalName,
                joinDiagnosisDiseaseNames,
                diagnosisDiseaseNamesStr.substring(0,diagnosisDiseaseNamesStr.length()-1));

        if (format.length() > 500) {
            format = format.substring(0, 500);
        }
        log.info("ApplyPrescribeServiceImpl -> buildDiseaseDesc format={}",format);
        return format;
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
