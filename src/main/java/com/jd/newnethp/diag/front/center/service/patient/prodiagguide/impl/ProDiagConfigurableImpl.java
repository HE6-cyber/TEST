package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingInfo;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 导诊语配置预加载
 */
@Slf4j
@Component
public class ProDiagConfigurableImpl implements InitializingBean, ProDiagConfigurable {

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    private final AtomicReference<BusinessConfig> guideCoreConfig = new AtomicReference<>();

    private final ConcurrentMap<String,List<GreetingConfig>> guideDetailConfig = Maps.newConcurrentMap();

    private final AtomicReference<Map<String,String>> guideTextConfig = new AtomicReference<>();

    private final ConcurrentMap<String,String> signConfig = Maps.newConcurrentMap();

    private final AtomicReference<Map<String,Boolean>> guideIgnoreUmpConfig = new AtomicReference<>();

    private final AtomicReference<AITriageConfig>  triageConfig = new AtomicReference<>();

    @Override
    public void afterPropertiesSet() throws Exception {
        // 加载核心配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.GUIDE_CORE_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    guideCoreConfig.set(new JsonObjectConfig(value.toString()));
                    log.info("ProDiagConfigurableImpl-->guideCoreConfig,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("ProDiagConfigurableImpl-->guideCoreConfig-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });
        // 加载明细配置
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.GUIDE_DETAIL_CONFIG_PROFIX){
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    List<GreetingConfig> greetingConfigList = JsonUtil.parseObject(value.toString(),new TypeReference<List<GreetingConfig>>(){});
                    guideDetailConfig.put(property.getKey(),greetingConfigList);
                    log.info("ProDiagConfigurableImpl-->guideDetailConfig,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("ProDiagConfigurableImpl-->guideDetailConfig-->error.key:{},version:{},error:{}", property.getKey(), property.getVersion(),e);
                }
            }
        });
        // 加载文案配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.GUIDE_TEXT_DETAIL_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    guideTextConfig.set(JsonUtil.parseObject(value.toString(),new TypeReference<Map<String,String>>(){}));
                    log.info("ProDiagConfigurableImpl-->guideTextConfig,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("ProDiagConfigurableImpl-->guideTextConfig-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });
        // 加载签名配置
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.SIGN_PREFIX) {
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    JSLTUtil.invalidate(key);
                    signConfig.put(key,value);
                    log.info("PageDisplayHandleImpl-->getSignConfig,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    log.warn("PageDisplayHandleImpl-->getSignConfig-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });
        // 加载忽略报警
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.GUIDE_IGNORE_UMP_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    Map<String,Boolean> ignoreUmp = JsonUtil.parseObject(value.toString(),new TypeReference<Map<String,Boolean>>(){});
                    guideIgnoreUmpConfig.set(ignoreUmp);
                    log.info("ProDiagConfigurableImpl-->pro_diag_guide_ignore_ump_config,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("ProDiagConfigurableImpl-->pro_diag_guide_ignore_ump_config-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });
        // ai分诊配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, ProDiagGuideConstant.GUIDE_AI_TRIAGE_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    triageConfig.set(JsonUtil.parseObject(value.toString(),AITriageConfig.class));
                    log.info("ProDiagConfigurableImpl-->aiTriage,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("ProDiagConfigurableImpl-->aiTriage-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });


    }

    @Override
    public GreetingConfig getGuideDetail(String duccKey,Map<String,Object> env) {
        List<GreetingConfig> list = this.guideDetailConfig.get(duccKey);
        GreetingConfig relConfig = null;
        // 获取排序最靠前的配置
        for(GreetingConfig greetingConfig : list){
            if (StringUtils.isNotBlank(greetingConfig.getGreetingRuleEl())) {
                boolean result = (Boolean) AviatorEvaluator.execute(greetingConfig.getGreetingRuleEl(),env, true);
                log.info("ProDiagConfigurableImpl-->getGuideDetail-->RuleEl:{},result:{}",greetingConfig.getGreetingRuleEl(),result);
                if (result) {
                    relConfig = greetingConfig;
                    break;
                }
            }else{
                relConfig = greetingConfig;
                break;
            }
        }
        if(Objects.isNull(relConfig)){
            return null;
        }
        return this.getGreetingConfig(relConfig);
    }

    @Override
    public BusinessConfig getGuideCore() {
        return this.guideCoreConfig.get();
    }

    @Override
    public String getSignConfig(String duccKey) {
        return this.signConfig.get(duccKey);
    }

    @Override
    public boolean isAlarmWarning(String specialParam) {
        if(StringUtil.isBlank(specialParam)){
            specialParam = ProDiagGuideConstant.DEFAULT_ROUTE_BEAN;
        }
        Map<String, Boolean> ignoreUmp = guideIgnoreUmpConfig.get();
        if(MapUtils.isEmpty(ignoreUmp)){
            return true;
        }
        Boolean isIgnoreUmp = ignoreUmp.get(specialParam);
        if(Objects.isNull(isIgnoreUmp)){
            return true;
        }
        return isIgnoreUmp;
    }

    @Override
    public AITriageConfig getAiTriageConfig() {
        return triageConfig.get();
    }

    private GreetingConfig getGreetingConfig(GreetingConfig relConfig){
        GreetingConfig greetingConfig = new GreetingConfig();
        greetingConfig.setCardBusinessScene(relConfig.getCardBusinessScene());
        greetingConfig.setCardBusinessService(relConfig.getCardBusinessService());
        greetingConfig.setSubmitOrderBusinessScene(relConfig.getSubmitOrderBusinessScene());
        greetingConfig.setRightsTotalNum(relConfig.getRightsTotalNum());
        greetingConfig.setRightsResidueNum(relConfig.getRightsResidueNum());
        greetingConfig.setRightProvider(relConfig.getRightProvider());
        greetingConfig.setExtendData(relConfig.getExtendData());
        greetingConfig.setDemotionFlag(relConfig.getDemotionFlag());
        List<GreetingInfo> greetingInfoList = Lists.newArrayList();
        for(GreetingInfo greetingInfoConfig : relConfig.getGreetingInfoList()){
            String greetingStr = getGuideTextDetail().get(greetingInfoConfig.getGreetingId());
            GreetingInfo greetingInfo = new GreetingInfo();
            greetingInfo.setGreeting(greetingStr);
            greetingInfo.setAction(greetingInfoConfig.getAction());
            greetingInfo.setRole(greetingInfoConfig.getRole());
            greetingInfo.setType(greetingInfoConfig.getType());
            greetingInfo.setContinueMode(greetingInfoConfig.getContinueMode());
            greetingInfo.setExtendData(greetingInfoConfig.getExtendData());
            greetingInfo.setPauseMode(greetingInfoConfig.getPauseMode());
            greetingInfoList.add(greetingInfo);
        }
        greetingConfig.setGreetingInfoList(greetingInfoList);
        return greetingConfig;
    }


    private Map<String, String> getGuideTextDetail() {
        return this.guideTextConfig.get();
    }


}
