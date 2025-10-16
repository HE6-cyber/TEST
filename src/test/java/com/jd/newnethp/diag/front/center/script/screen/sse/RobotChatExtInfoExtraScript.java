package com.jd.newnethp.diag.front.center.script.screen.sse;


import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * AI扩展信息处理逻辑
 *
 * @author zhangyafeng1
 * @date 2025-08-10 15:53
 */
public class RobotChatExtInfoExtraScript extends SingletonScript {
    private static final Logger logger = LoggerFactory.getLogger(RobotChatExtInfoExtraScript.class);

    @Autowired
    private EnvUtil envUtil;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {

        String userPin = (String) binding.getVariable("userPin");
        Map<String, Object> extInfoMap = (Map<String, Object>) binding.getVariable("extInfoMap");

        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("aiHospitalTab");
        pageABTestDTO.setPin(userPin);

        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotChatExtInfoExtraScript.run, pageTouchstoneResult:{}", JsonUtil.toJSONString(pageTouchstoneResult));
        if (Objects.equals("New", pageTouchstoneResult.getLabel())) {
            extInfoMap.put("showAIHospitalTab", true);
        }
        PageTouchstoneResult abResult = (PageTouchstoneResult) extInfoMap.get("abTestInfo");
        if (Objects.nonNull(abResult)) {
            abResult.setBuriedStr(abResult.getBuriedStr() + "," + pageTouchstoneResult.getBuriedStr());
        } else {
            extInfoMap.put("abTestInfo", pageTouchstoneResult);
        }

        Map<String, Object> showHealthRecord = new HashMap<>();
        showHealthRecord.put("name", "健康档案");
        if (envUtil.isYfb()) {
            showHealthRecord.put("jumpUrl", "https://laputa-yf.jd.com/healthRecords/recordsInfo/healthAnalysis?tenantUnid=8888_3_hy-patient_2_MeeiYm");
        } else {
            showHealthRecord.put("jumpUrl", "https://laputa.jd.com/healthRecords/recordsInfo/healthAnalysis?tenantUnid=8888_3_hy-patient_2_MeeiYm");
        }
        extInfoMap.put("showHealthRecord", showHealthRecord);

        Map<String, Object> showSwitchRole = new HashMap<>();
        String screenItemId = (String) binding.getVariable("screenItemId");
        if (Objects.equals(screenItemId, "181")) {
            showSwitchRole.put("name", "患者版");
            if (envUtil.isYfb()) {
                showSwitchRole.put("jumpUrl", "https://laputa-yf.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=177&activeTab=hospital");
            } else {
                showSwitchRole.put("jumpUrl", "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=177&activeTab=hospital");
            }
        } else {
            showSwitchRole.put("name", "医生版");
            if (envUtil.isYfb()) {
                showSwitchRole.put("jumpUrl", "https://laputa-yf.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=181&role=doctor&activeTab=hospital");
            } else {
                showSwitchRole.put("jumpUrl", "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=181&role=doctor&activeTab=hospital");
            }
        }
        extInfoMap.put("showSwitchRole", showSwitchRole);


        Map<String, Object> showFeedback = new HashMap<>();
        showFeedback.put("name", "反馈");
        showFeedback.put("jumpUrl", "https://wj-dongjian.jd.com/q/689ac7160ff374003927d6c8?hideyl=1&ad_od=0");
        extInfoMap.put("showFeedback", showFeedback);
        //大为切量
        if(Objects.equals(screenItemId, "174")) {
            //是否展示ai语音通话按钮,增加试金石配置
            boolean aiVoice = grayscaleService.simpleGrayscale("aiVoice", userPin, false);
            extInfoMap.put("aiVoice", aiVoice);
        }
        return extInfoMap;
    }
}
