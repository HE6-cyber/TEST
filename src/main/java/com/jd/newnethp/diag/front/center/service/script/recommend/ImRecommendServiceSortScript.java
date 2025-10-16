package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.JudgeSurveyPlanServiceSortParam;
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendDoctorServiceDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * IM推荐服务排序FAAS脚本
 * @author pengdeman
 */
public class ImRecommendServiceSortScript extends SingletonScript {

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        String pin = null;
        List<Map.Entry<String, Map<String, Object>>> sortServiceList = Lists.newArrayList();
        try {
            Map<String, Object> paramMap = (Map<String, Object>) binding.getVariable("paramMap");
            pin = paramMap.get("pin").toString();
            Map<String, Object> config = (Map<String, Object>) binding.getVariable("config");
            JudgeSurveyPlanServiceSortParam judgeSurveyPlanServiceSortParam = (JudgeSurveyPlanServiceSortParam) binding.getVariable("judgeSurveyPlanServiceSortParam");
            boolean existDiagAfter = (boolean) binding.getVariable("existDiagAfter");
            ImRecommendDoctorServiceDTO imRecommendDoctorService = (ImRecommendDoctorServiceDTO) binding.getVariable("imRecommendDoctorService");
            if (Objects.isNull(imRecommendDoctorService.getExtendData())) {
                imRecommendDoctorService.setExtendData(new HashMap<>());
            }
            imRecommendDoctorService.getExtendData().put("existDiagAfterOrder", existDiagAfter);
            Map<String, Map<String, Object>> serviceList = (Map<String, Map<String, Object>>) config.get(FrontConstant.SERVICE_LIST);
            sortServiceList = new ArrayList<>(serviceList.entrySet());
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(paramMap.get("pin").toString(), "imRecommendServiceSortAb", null, null);
            imRecommendDoctorService.getExtendData().put("pageTouchstoneResult", pageTouchstoneResult);
            String pageId = Objects.isNull(paramMap.get("pageId")) ? "" : paramMap.get("pageId").toString();
            if (pageTouchstoneResult.getGrayscaleResultBool() && !Objects.equals("privateIm", pageId)) {
                if (existDiagAfter) {
                    sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("diagAftersort").toString())));
                } else {
                    sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("commonSort").toString())));
                    if(judgeSurveyPlanServiceSortParam != null && judgeSurveyPlanServiceSortParam.getSkuId() != null){
                        sortServiceList.sort(Comparator.comparing(o -> o.getValue().get("surveyNewSort") != null ? Long.valueOf(o.getValue().get("surveyNewSort").toString()) : Long.valueOf(o.getValue().get("commonSort").toString())));
                    }
                }
                return sortServiceList;
            } else {
                if (existDiagAfter) {
                    sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("diagAftersort").toString())));
                } else {
                    sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("sort").toString())));
                    if(judgeSurveyPlanServiceSortParam != null && judgeSurveyPlanServiceSortParam.getSkuId() != null){
                        sortServiceList.sort(Comparator.comparing(o -> o.getValue().get("surveySort") != null ? Long.valueOf(o.getValue().get("surveySort").toString()) : Long.valueOf(o.getValue().get("sort").toString())));
                    }
                }
                return sortServiceList;
            }
        } catch (Exception e) {
            logger.error("ImRecommendServiceSortScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ImRecommendServiceSortScript_error, String.format("IM诊后推荐服务排序脚本ImRecommendServiceSortScript异常, pin=%s, logId=%s", pin, MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.error("ImRecommendServiceSortScript->自动降级返回默认顺序={}", JsonUtil.toJSONString(sortServiceList));
        return sortServiceList;
    }
}
