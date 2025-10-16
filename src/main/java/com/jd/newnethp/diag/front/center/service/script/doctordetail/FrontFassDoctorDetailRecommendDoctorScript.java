package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 医生主页推荐定向医生
 * @author xuheng
 */
public class FrontFassDoctorDetailRecommendDoctorScript extends SingletonScript {
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDoctorDetailRecommendDoctorScript.run");
        Map doctorListResult = null;
        try {
            if (!binding.hasVariable("doctorId")){
                return doctorListResult;
            }
            Map variables = binding.getVariables();
            JSONObject jsonObject = new JSONObject(variables.size());
            jsonObject.putAll(variables);

            QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
            if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("keyWords"))) {
                queryDoctorListParam = jsonObject.getObject("keyWords", QueryDoctorListParam.class);
            }
            queryDoctorListParam.setPageIndex(Objects.isNull(jsonObject.getInteger("pageIndex")) ? 0 : jsonObject.getInteger("pageIndex"));
            queryDoctorListParam.setPageSize(Objects.isNull(jsonObject.getInteger("pageSize")) ? 10 : jsonObject.getInteger("pageSize"));
            queryDoctorListParam.setChannel(jsonObject.getInteger("channel"));
            queryDoctorListParam.setLng(jsonObject.getDouble("lon"));
            queryDoctorListParam.setLat(jsonObject.getDouble("lat"));
            queryDoctorListParam.setLocal(jsonObject.getBoolean("local"));
            queryDoctorListParam.setStrongRec(jsonObject.getBoolean("strongRec"));
            queryDoctorListParam.setSelfEmployedDoc(jsonObject.getBoolean("selfEmployedDoc"));
            queryDoctorListParam.setTenantId(jsonObject.getString("tenantId"));
            // 首次请求pvId为空，后端生成pvId与logId（值相同），翻页时前端携带后端返回的pvId，后端重新生成logId
            String pvId = StringUtil.isBlank(jsonObject.getString("pvId")) ? UUID.randomUUID().toString() : jsonObject.getString("pvId");
            String logId = StringUtil.isBlank(jsonObject.getString("pvId")) ? pvId : UUID.randomUUID().toString();
            queryDoctorListParam.setPvId(pvId);
            queryDoctorListParam.setLogId(logId);
            Long doctorId = (Long) binding.getVariable("doctorId");
            String querySentence = null;
            if (binding.hasVariable("querySentence")){
                querySentence = (String) binding.getVariable("querySentence");
            }
            queryDoctorListParam.setSceneCode("doctorHomePageList");
            queryDoctorListParam.setQuerySentence(querySentence);
            queryDoctorListParam.setExcludeDocIds(Collections.singletonList(doctorId));

            logger.info("FrontFassDoctorDetailRecommendDoctorScript->pin={},param={}", queryDoctorListParam.getUserPin(), JsonUtil.toJSONString(queryDoctorListParam));
            DoctorListResultDTO doctorListResultDTO = doctorListService.queryDoctorList(queryDoctorListParam);
            if (doctorListResultDTO != null){
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
                // 将对象转换为 Map
                doctorListResult = objectMapper.convertValue(doctorListResultDTO, Map.class);
            }
        } catch (Exception e) {
            logger.error("FrontFassDoctorDetailRecommendDoctorScript run error", e);
        }
        return doctorListResult;
    }
}
