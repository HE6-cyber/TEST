
package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 查询推荐医生服务
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryRecommendDoctorScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryRecommendDoctorScript.class);
    @Resource
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        PatientBaseInfoDTO patientBaseInfoDTO = context.findContextVal("patientInfo",PatientBaseInfoDTO.class);
        if(Objects.isNull(patientBaseInfoDTO)){
            return null;
        }
        if(Objects.nonNull(paramVal.getSkuId())){
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        try{
            //试金石
//            PageABTestDTO pageABTestDTO = new PageABTestDTO();
//            pageABTestDTO.setPageName("fastDiagCardOptimizationDoctor");
//            pageABTestDTO.setPin(context.getUserPin());
//            pageABTestDTO.setBoolDefaultValue(true);
//            PageTouchstoneResult abResult = grayscaleService.pageTouchstone(pageABTestDTO);
//            result.put("fastDiagCardOptimizationDoctor_ABResult",abResult);
//            if(!abResult.getGrayscaleResultBool()){
//                return result;
//            }
            Map<String,Object> searchMap = Maps.newHashMap();
            searchMap.put("querySentence",paramVal.getDiseaseDesc());
            searchMap.put("pageSize",1);
            searchMap.put("pageNo",1);
            searchMap.put("pin",context.getUserPin());
            searchMap.put("diseaseDomainAgg",1);
            searchMap.put("professionTypeCdList",Lists.newArrayList("1"));
            searchMap.put("doctorServiceTypeIds",Lists.newArrayList(1));
            Map<String,Object> ext = Maps.newHashMap();
            Map<String,Object> userInfo = Maps.newHashMap();
            userInfo.put("sex",patientBaseInfoDTO.getSex());
            Date birthday = DateUtil.parseDate(patientBaseInfoDTO.getBirthday(), "yyyy-MM-dd");
            userInfo.put("age",AgeUtil.getAge(birthday));
            userInfo.put("birthday",birthday);
            userInfo.put("patientId",patientBaseInfoDTO.getPatientId());
            ext.put("userInfo",userInfo);
            Map<String,Object> triageInfo = Maps.newHashMap();
            triageInfo.put("secondDepartmentId",paramVal.getDepartmentCode());
            triageInfo.put("diseaseDesc",paramVal.getDiseaseDesc());
            ext.put("triageInfo",triageInfo);
            searchMap.put("ext",ext);
            String logId1 = context.getLogId();
            CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                MDC.put(SystemConstant.RX_LOGID,logId1);
                return unifiedSearchPortalExportRpc.search("prediagOptDoctor", searchMap);

            });
            Map<String, Object> prediagOptDoctor = future.get(300, TimeUnit.MILLISECONDS);
            if(MapUtils.isEmpty(prediagOptDoctor)){
                return null;
            }
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>)prediagOptDoctor.get("doctorInfoList");
            if(CollectionUtil.isEmpty(doctorInfoList)){
                return null;
            }
            Map<String, Object> recommendDoctor = doctorInfoList.get(0);
            result.put("recommendDoctor",recommendDoctor);
            Map<String,Object> diseaseDomain = getDiseaseDomain(prediagOptDoctor);
            if(MapUtils.isNotEmpty(diseaseDomain)){
                result.put("recommendDiseaseDomain",diseaseDomain);
            }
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
            logger.error("SubmitOrderCardQueryRecommendDoctorScript-->error",e);
        }
        return result;
    }

    private Map<String,Object> getDiseaseDomain(Map<String, Object> prediagOptDoctor){
        List<Map<String, Object>> diseaseDomainList = (List<Map<String, Object>>)prediagOptDoctor.get("diseaseDomainList");
        if(CollectionUtil.isEmpty(diseaseDomainList)){
            return null;
        }
        return diseaseDomainList.get(0);
    }

}
