
package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 查询AI推荐医生服务
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendAIDoctorScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendAIDoctorScript.class);
    @Resource
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        PatientBaseInfoDTO patientBaseInfoDTO = context.findContextVal("patientInfo",PatientBaseInfoDTO.class);
        if(Objects.nonNull(paramVal.getSkuId())){
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        try{
            Map<String,Object> searchMap = Maps.newHashMap();
            searchMap.put("pageSize",1);
            searchMap.put("pageNo",1);
            searchMap.put("tenantIds", Lists.newArrayList("JD8888"));
            searchMap.put("pin",context.getUserPin());
            searchMap.put("professionTypeCdList",Lists.newArrayList("1"));
            searchMap.put("doctorServiceTypeIds",Lists.newArrayList(1,1009));
//            searchMap.put("secondDepartmentId",paramVal.getDepartmentCode());
            searchMap.put("departmentId",paramVal.getFirstDepartmentCode());
            searchMap.put("logId", UUID.randomUUID().toString());
            searchMap.put("pvId",UUID.randomUUID().toString());
            Map<String, Object> extendedParam = paramVal.getExtendedParam();
            if(MapUtils.isNotEmpty(extendedParam) && extendedParam.containsKey("querySentence")){
                searchMap.put("querySentence",extendedParam.get("querySentence"));
            }
            Map<String,Object> ext = Maps.newHashMap();
            if(Objects.nonNull(patientBaseInfoDTO)){
                Map<String,Object> userInfo = Maps.newHashMap();
                userInfo.put("sex",patientBaseInfoDTO.getSex());
                Date birthday = DateUtil.parseDate(patientBaseInfoDTO.getBirthday(), "yyyy-MM-dd");
                userInfo.put("age",AgeUtil.getAge(birthday));
                userInfo.put("birthday",birthday);
                userInfo.put("patientId",patientBaseInfoDTO.getPatientId());
                ext.put("userInfo",userInfo);
            }
            Map<String,Object> triageInfo = Maps.newHashMap();
            triageInfo.put("secondDepartmentId",paramVal.getDepartmentCode());
            triageInfo.put("diseaseDesc",paramVal.getDiseaseDesc());
            ext.put("triageInfo",triageInfo);
            searchMap.put("ext",ext);
            Map<String, Object> prediagOptDoctor = unifiedSearchPortalExportRpc.search("aiGuideDeskDoctorSearch", searchMap);
            if(MapUtils.isEmpty(prediagOptDoctor)){
                return null;
            }
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>)prediagOptDoctor.get("doctorInfoList");
            if(CollectionUtil.isEmpty(doctorInfoList)){
                return null;
            }
            Map<String, Object> recommendDoctor = doctorInfoList.get(0);
            result.put("recommendDoctor",recommendDoctor);
            List<String> reportAbSet = (List<String>)prediagOptDoctor.get("reportABSet");
            if(CollectionUtil.isNotEmpty(reportAbSet)){
                result.put("reportAbSet",reportAbSet);
            }
            String logId = (String) prediagOptDoctor.get("logId");
            if(StringUtil.isNotBlank(logId)){
                result.put("logId",logId);
            }
            return result;
        }catch (Exception e){
            logger.error("SubmitOrderCardQueryRecommendAIDoctorScript-->error",e);
        }
        return result;
    }
}
