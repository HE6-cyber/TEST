package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagUserQuickReportProcessAbility_Script extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private JimRedisService jimRedisService;

    private static final List<String> whiteUser = Lists.newArrayList("hyxinren297","jd_UlIOaXXioJAh","jd_48de9e9fbd832","hyxinren175","jd_6d046e43241db");

    private static final List<String> whiteScene = Lists.newArrayList("defaultProDiagGuide","inquiryGuideScene68","inquiryGuideScene68_1","inquiryGuideScene111");

    @Override
    public Object run(Binding binding){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);

        String userQuickReportKey = new StringBuilder("pre_quick_report_").append(preDiagGuideContext.getUserPin()).toString();
        String cacheValue = jimRedisService.getJimClient().get(userQuickReportKey);
        Integer reportNums = preDiagGuideContext.findContextVal(PreDiagGuideConstant.PATIENT_LAST_SEVEN_REPORTS_NUMS, Integer.class);
        String reportType = preDiagGuideContext.findContextVal(PreDiagGuideConstant.PATIENT_LAST_SEVEN_REPORTS_TYPE, String.class);


//        if(Objects.nonNull(reportNums)){
//            if (1 == reportNums) {
//                abilityMap.put("quickReportDesc","识别到您有1份" + reportType + "，可快速点击这里发送给医生解读");
//            } else {
//                abilityMap.put("quickReportDesc","识别到您有" + reportNums + "份病历资料，可快速点击这里发送给医生解读");
//            }
//        }

        if(whiteScene.contains(preDiagGuideContext.getScene())
//                || whiteUser.contains(preDiagGuideContext.getUserPin())
            ){
            abilityMap.put("isShowFilesButton",1);
            if (StringUtil.isBlank(cacheValue)) {
                if(Objects.nonNull(reportNums)){
                    if (1 == reportNums) {
                        abilityMap.put("quickReportDesc","识别到您有1份" + reportType + "，可快速点击这里发送给医生解读");
                    } else {
                        abilityMap.put("quickReportDesc","识别到您有" + reportNums + "份病历资料，可快速点击这里发送给医生解读");
                    }
                    jimRedisService.getJimClient().set(userQuickReportKey, "alreadyToast");
                    //缓存时间为一个工作日
                    String lastTime = DateUtil.formatDate(new Date(), "yyyy-MM-dd 23:59:59");
                    jimRedisService.getJimClient().expireAt(userQuickReportKey,
                            DateUtil.parseDateWithPatterns(lastTime, "yyyy-MM-dd HH:mm:ss"));
                    logger.info("PreDiagUserQuickReportProcessAbility_Script->缓存失效时间={}", JsonUtil.toJSONString(lastTime));
                }
            }
        }else{
            abilityMap.put("isShowFilesButton",0);
        }

        logger.info("PreDiagUserQuickReportProcessAbility_Script->abilityMap={}", JsonUtil.toJSONString(abilityMap));
        return abilityMap;
    }
}