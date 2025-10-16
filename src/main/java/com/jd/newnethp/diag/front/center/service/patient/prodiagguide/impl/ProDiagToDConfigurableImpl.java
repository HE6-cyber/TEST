package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingInfo;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagToDConfigurable;
import com.jdh.nethp.studio.sdk.core.service.NethpStudioManager;
import lombok.Data;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 导诊语配置预加载
 */
@Slf4j
@Component
public class ProDiagToDConfigurableImpl implements ProDiagToDConfigurable {

//
//    /**
//     * 内容配置
//     */
//    private final AtomicReference<Map<String,ContentConfig>> contentConfigMap = new AtomicReference<>();
//
//    /**
//     * 动作配置
//     */
//    private final AtomicReference<Map<String,ActionConfig>> actionConfigMap = new AtomicReference<>();
//
//    /**
//     * 动作内容关联
//     */
//    private final AtomicReference<Map<String,ModularConfig>> modularConfigMap = new AtomicReference<>();
//
//    /**
//     * 规则配置
//     */
//    private final AtomicReference<Map<String,RuleEl>> ruleElConfigMap = new AtomicReference<>();
//
//    /**
//     * 辅助能力配置
//     */
//    private final AtomicReference<Map<String,Supplement>> supplementConfigMap = new AtomicReference<>();
//
//    /**
//     * 流程配置
//     */
//    private final AtomicReference<Map<String,Follow>> followConfigMap = new AtomicReference<>();
//
//    /**
//     * 业务线配置
//     */
//    private final AtomicReference<Map<String,BusinessLine>> businessLineConfigMap = new AtomicReference<>();

    @Setter
    @Resource
    @Lazy
    private NethpStudioManager nethpStudioManager;

//    @Override
//    public void afterPropertiesSet() throws Exception {
////        String configStr = nethpStudioManager.getNethpStudioConfigByAbility("JD8888","101");
////        log.info("ProDiagToDConfigurableImpl->afterPropertiesSet,configStr={}", configStr);
////        if(StringUtil.isBlank(configStr)){
////            return;
////        }
////        JSONObject config = JSONObject.parseObject(configStr);
////        setContentConfigMap(config);
////        setActionConfigMap(config);
////        setModularConfigMap(config);
////        setRuleElConfigMap(config);
////        setSupplementConfigMap(config);
////        setFollowConfigMap(config);
////        setBusinessLineConfigMap(config);
//    }

    @Override
    public GreetingConfig getGuideDetail(String toDScene,Map<String,Object> env) {
        String configStr = nethpStudioManager.getNethpStudioConfigByAbility("JD8888","101");
        log.info("ProDiagToDConfigurableImpl->afterPropertiesSet,configStr={}", configStr);
        if(StringUtil.isBlank(configStr)){
            return null;
        }
        JSONObject config = JSONObject.parseObject(configStr);
        // 内容配置
        List<ContentConfig> contentConfigList = config.getObject("contentConfig", new TypeReference<List<ContentConfig>>() {});
        Map<String,ContentConfig> contentConfigMap = contentConfigList.stream().collect(Collectors.toMap(ContentConfig::getContentId, Function.identity(), (key1, key2) -> key2));

        // 动作配置
        List<ActionConfig> actionConfigList = config.getObject("actionConfig", new TypeReference<List<ActionConfig>>() {});
        Map<String,ActionConfig> actionConfigMap = actionConfigList.stream().collect(Collectors.toMap(ActionConfig::getAction, Function.identity(), (key1, key2) -> key2));

        // 动作内容关联
        List<ModularConfig> modularConfigList = config.getObject("modularConfig", new TypeReference<List<ModularConfig>>() {});
        Map<String,ModularConfig> modularConfigMap = modularConfigList.stream().collect(Collectors.toMap(ModularConfig::getId, Function.identity(), (key1, key2) -> key2));

        // 规则配置
        List<RuleEl> ruleElList = config.getObject("ruleEl", new TypeReference<List<RuleEl>>() {});
        Map<String,RuleEl> ruleElConfigMap = ruleElList.stream().collect(Collectors.toMap(RuleEl::getId, Function.identity(), (key1, key2) -> key2));

        // 辅助能力配置
        List<Supplement> supplementList = config.getObject("supplement", new TypeReference<List<Supplement>>() {});
        Map<String,Supplement> supplementConfigMap = supplementList.stream().collect(Collectors.toMap(Supplement::getId, Function.identity(), (key1, key2) -> key2));

        // 流程配置
        List<Follow> followList = config.getObject("follow", new TypeReference<List<Follow>>() {});
        Map<String,Follow> followConfigMap = followList.stream().collect(Collectors.toMap(Follow::getId, Function.identity(), (key1, key2) -> key2));

        // 业务线配置
        List<BusinessLine> businessLineList = config.getObject("businessLine", new TypeReference<List<BusinessLine>>() {});
        Map<String,BusinessLine> businessLineConfigMap = businessLineList.stream().collect(Collectors.toMap(BusinessLine::getId, Function.identity(), (key1, key2) -> key2));

        BusinessLine businessLine = businessLineConfigMap.get(toDScene);
        for(String followId : businessLine.getFollow()){
            Follow follow = followConfigMap.get(followId);
            RuleEl ruleEl = ruleElConfigMap.get(follow.getId());
            if (StringUtils.isNotBlank(ruleEl.getEl())) {
                boolean result = (Boolean) AviatorEvaluator.execute(ruleEl.getEl(),env, true);
                log.info("ProDiagToDConfigurableImpl-->getGuideDetail-->RuleEl:{},result:{}",ruleEl.getEl(),result);
                if (result) {
                    return getGreetingConfig(follow,supplementConfigMap,modularConfigMap,contentConfigMap);
                }
            }else{
                return getGreetingConfig(follow,supplementConfigMap,modularConfigMap,contentConfigMap);
            }
        }
        return null;
    }


    private GreetingConfig getGreetingConfig(Follow follow,Map<String,Supplement> supplementConfigMap,
                                             Map<String,ModularConfig> modularConfigMap, Map<String,ContentConfig> contentConfigMap){
        GreetingConfig greetingConfig = new GreetingConfig();
        Map<String,Object> extendData = Maps.newHashMap();
        greetingConfig.setExtendData(extendData);
        for(String supplementId :follow.getSupplement()){
            Supplement supplement = supplementConfigMap.get(supplementId);
            if(Objects.isNull(supplement)){
                continue;
            }
            String name = supplement.getName();
            if(StringUtil.isBlank(name)){
                continue;
            }
            if(Objects.equals("cardBusinessScene",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setCardBusinessScene(Integer.valueOf(supplement.getRealization()));
            }

            if(Objects.equals("submitOrderBusinessScene",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setSubmitOrderBusinessScene(Integer.valueOf(supplement.getRealization()));
            }

            if(Objects.equals("rightsTotalNum",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setRightsTotalNum(supplement.getRealization());
            }

            if(Objects.equals("rightsResidueNum",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setRightsResidueNum(supplement.getRealization());
            }

            if(Objects.equals("rightProvider",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setRightProvider(supplement.getRealization());
            }

            if(Objects.equals("demotionFlag",name)){
                if(StringUtil.isBlank(supplement.getRealization())){
                    continue;
                }
                greetingConfig.setDemotionFlag(supplement.getRealization());
            }
            extendData.put(name,supplement.getRealization());
        }
        List<GreetingInfo> greetingInfoList = Lists.newArrayList();
        for(String modularId : follow.getModular()){
            GreetingInfo greetingInfo = new GreetingInfo();
            ModularConfig modularConfig = modularConfigMap.get(modularId);
            if(Objects.isNull(modularConfig)){
                continue;
            }
            greetingInfo.setGreeting(contentConfigMap.get(modularConfig.getContentId()).getContent());
            greetingInfo.setAction(modularConfig.getAction());
            List<String> supplement = modularConfig.getSupplement();
            if(CollectionUtil.isNotEmpty(supplement)){
                Map<String,Object> modularExtendData= Maps.newHashMap();
                for(String supplementId : supplement){
                    Supplement moSupplement = supplementConfigMap.get(supplementId);
                    if(Objects.isNull(moSupplement)){
                       continue;
                    }
                    modularExtendData.put(moSupplement.getName(),moSupplement.getRealization());
                }
                if(MapUtils.isNotEmpty(modularExtendData)){
                    greetingInfo.setExtendData(modularExtendData);
                }
            }
            greetingInfoList.add(greetingInfo);
        }
        greetingConfig.setGreetingInfoList(greetingInfoList);
        log.info("toDConfig to realConfig finalResult:{}", JsonUtil.toJSONString(greetingConfig));

        return greetingConfig;
    }

//    private void setContentConfigMap(JSONObject config){
//        List<ContentConfig> contentConfigList = config.getObject("contentConfig", new TypeReference<List<ContentConfig>>() {});
//        contentConfigMap.set(contentConfigList.stream().collect(Collectors.toMap(ContentConfig::getContentId, Function.identity(), (key1, key2) -> key2)));
//    }
//
//    private void setActionConfigMap(JSONObject config){
//        List<ActionConfig> actionConfigList = config.getObject("actionConfig", new TypeReference<List<ActionConfig>>() {});
//        actionConfigMap.set(actionConfigList.stream().collect(Collectors.toMap(ActionConfig::getAction, Function.identity(), (key1, key2) -> key2)));
//    }
//
//    private void setModularConfigMap(JSONObject config){
//        List<ModularConfig> modularConfigList = config.getObject("modularConfig", new TypeReference<List<ModularConfig>>() {});
//        modularConfigMap.set(modularConfigList.stream().collect(Collectors.toMap(ModularConfig::getId, Function.identity(), (key1, key2) -> key2)));
//    }
//
//    private void setRuleElConfigMap(JSONObject config){
//        List<RuleEl> ruleElList = config.getObject("ruleEl", new TypeReference<List<RuleEl>>() {});
//        ruleElConfigMap.set(ruleElList.stream().collect(Collectors.toMap(RuleEl::getId, Function.identity(), (key1, key2) -> key2)));
//    }
//
//    private void setSupplementConfigMap(JSONObject config){
//        List<Supplement> supplementList = config.getObject("supplement", new TypeReference<List<Supplement>>() {});
//        supplementConfigMap.set(supplementList.stream().collect(Collectors.toMap(Supplement::getId, Function.identity(), (key1, key2) -> key2)));
//    }
//
//    private void setFollowConfigMap(JSONObject config){
//        List<Follow> followList = config.getObject("follow", new TypeReference<List<Follow>>() {});
//        followConfigMap.set(followList.stream().collect(Collectors.toMap(Follow::getId, Function.identity(), (key1, key2) -> key2)));
//    }
//
//
//    private void setBusinessLineConfigMap(JSONObject config){
//        List<BusinessLine> businessLineList = config.getObject("businessLine", new TypeReference<List<BusinessLine>>() {});
//        businessLineConfigMap.set(businessLineList.stream().collect(Collectors.toMap(BusinessLine::getId, Function.identity(), (key1, key2) -> key2)));
//    }


    private String mockToDConfig(){
        return "{\n" +
                "    \"contentConfig\":[\n" +
                "        {\n" +
                "            \"contentId\":\"0\",\n" +
                "            \"content\":\"\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"contentId\":\"1\",\n" +
                "            \"content\":\"欢迎来到互联网医院\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"contentId\":\"2\",\n" +
                "            \"content\":\"欢迎第一次来到互联网医院\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"actionConfig\":[\n" +
                "        {\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"问候语\",\n" +
                "            \"action\":\"greeting\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"modularConfig\":[\n" +
                "        {\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"默认问候语\",\n" +
                "            \"contentId\":\"1\",\n" +
                "            \"action\":\"greeting\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"id\":\"2\",\n" +
                "            \"desc\":\"新人问候语\",\n" +
                "            \"contentId\":\"2\",\n" +
                "            \"action\":\"greeting\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"ruleEl\":[\n" +
                "        {\n" +
                "            \"id\":\"0\",\n" +
                "            \"desc\":\"默认规则\",\n" +
                "            \"type\":\"aviator\",\n" +
                "            \"el\":\"\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"互医新人\",\n" +
                "            \"type\":\"aviator\",\n" +
                "            \"el\":\"strEq(newUserCoupon,'true')\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"supplement\":[\n" +
                "        {\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"卡片漏出场景0\",\n" +
                "            \"name\":\"cardBusinessScene\",\n" +
                "            \"realization\":\"0\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"id\":\"3\",\n" +
                "            \"desc\":\"不展示推荐位\",\n" +
                "            \"name\":\"showRecommend\",\n" +
                "            \"realization\":\"1\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"follow\":[\n" +
                "        {\n" +
                "            \"modular\":[\n" +
                "                \"2\"\n" +
                "            ],\n" +
                "            \"supplement\":[\n" +
                "                \"1\"\n" +
                "            ],\n" +
                "            \"rule\":\"1\",\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"新人流程\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"modular\":[\n" +
                "                \"1\"\n" +
                "            ],\n" +
                "            \"supplement\":[\n" +
                "                \"1\"\n" +
                "            ],\n" +
                "            \"id\":\"2\",\n" +
                "            \"desc\":\"默认流程\",\n" +
                "            \"rule\":\"0\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"businessLine\":[\n" +
                "        {\n" +
                "            \"id\":\"1\",\n" +
                "            \"desc\":\"标准预问诊流程\",\n" +
                "            \"follow\":[\n" +
                "                \"1\",\n" +
                "                \"2\"\n" +
                "            ]\n" +
                "        }\n" +
                "    ]\n" +
                "}";
    }

}

@Data
class ContentConfig{
    private String contentId;

    private String content;
}


@Data
class ActionConfig {
    private String id;

    private String desc;

    private String action;
}

@Data
class ModularConfig{
    private String id;

    private String desc;

    private String contentId;

    private String action;

    private List<String> supplement;
}

@Data
class RuleEl{
    private String id;

    private String desc;

    private String type;

    private String el;
}

@Data
class Supplement{
    private String id;

    private String desc;

    private String name;

    private String realization;
}


@Data
class Follow{
    private String id;

    private String desc;

    private String rule;

    private List<String> modular;

    private List<String> supplement;
}

@Data
class BusinessLine{
    private String id;

    private String desc;

    private List<String> follow;
}
