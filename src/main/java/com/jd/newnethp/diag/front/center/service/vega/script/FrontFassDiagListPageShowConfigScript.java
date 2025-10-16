package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 问诊单列表页面显示控制
 *
 * @author zhangyafeng1
 * @date 2024-03-26 22:10
 */
public class FrontFassDiagListPageShowConfigScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassDiagListPageShowConfigScript.class);

    @Autowired
    private BusinessSourceService businessSourceService;

    @Override
    public Object run(Binding binding) {
        Map res = new HashMap<>();
        // 问诊单列表页默认显示顶部的互联网医院banner
        res.put("showJdhHomeBanner", true);
        // 问诊单列表页为空时默认显示找医生按钮
        res.put("findDoctorButton", true);
        String businessSource = (String) binding.getVariable("businessSource");

        if (Objects.nonNull(businessSource)) {
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(businessSource);
            Map<String, Object> stringObjectMap = businessSourceService.queryBusinessSourceMappingInfo(param);
            if (Objects.nonNull(stringObjectMap)) {
                Boolean diagListPageShowJdhHome = (Boolean) stringObjectMap.get("diagListPageShowJdhHome");
                if (Objects.nonNull(diagListPageShowJdhHome)) {
                    // 根据ducc配置更换banner显示隐藏控制
                    res.put("showJdhHomeBanner", diagListPageShowJdhHome);
                }
                if(stringObjectMap.containsKey("diagListPageShowXinLi")){
                    Boolean diagListPageShowheartEvaluateHome = (Boolean) stringObjectMap.get("diagListPageShowXinLi");
                    if (Objects.nonNull(diagListPageShowheartEvaluateHome)) {
                        // 根据ducc配置心里评估banner显示隐藏控制
                        res.put("showXinLiHomeBanner", diagListPageShowheartEvaluateHome);
                    }
                }
                if(stringObjectMap.containsKey("findDoctorButton")){
                    Boolean findDoctorButton = (Boolean) stringObjectMap.get("findDoctorButton");
                    if (Objects.nonNull(findDoctorButton)) {
                        // 根据ducc配置找医生按钮显示隐藏控制
                        res.put("findDoctorButton", findDoctorButton);
                    }
                }
            }
        }
        return res;
    }
}
