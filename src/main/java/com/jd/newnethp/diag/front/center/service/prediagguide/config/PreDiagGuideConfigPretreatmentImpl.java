package com.jd.newnethp.diag.front.center.service.prediagguide.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyReloadService;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.DependencyResolutionServiceImpl;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Tuple3;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 预问诊配置预处理
 */
@Slf4j
@Component
public class PreDiagGuideConfigPretreatmentImpl implements PreDiagGuideConfigPretreatment, InitializingBean {

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    @Setter
    @Resource(name = DependencyResolutionServiceImpl.RESOLUTION_ID)
    private DependencyReloadService dependencyReloadService;


    private static final ConcurrentMap<String, Tuple3<BusinessConfig,List<BeanDependencyNode>,List<JSONObject>>> SCENE_CONFIG_MAP = Maps.newConcurrentMap();

    private static final AtomicReference<Long> TIMEOUT = new AtomicReference<>();

    private final AtomicReference<ConcurrentMap<String,PreDiagSceneDemotionConfig>> sceneDemotionConfig = new AtomicReference<>();

    private final AtomicReference<ConcurrentMap<String,BusinessModelTimeoutConfig>> businessModelTimeoutConfig = new AtomicReference<>();

    private static final Long DEFAULT_TIMEOUT = 500L;

    @Override
    public void afterPropertiesSet() throws Exception {
        // load依赖解析配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, PreDiagGuideConstant.PRE_DIAG_GUIDE_DEPENDENCIES_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    dependencyReloadService.reload(String.valueOf(value), BusinessModuleEnum.PRE_DIAG);
                } catch (Exception e) {
                    // 打印异常日志
                    // 加自定义报警
                    // 抛异常
                    log.warn("PreDiagGuideConfigPretreatmentImpl-->guideTextConfig-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                    Profiler.businessAlarm(UmpCustomKeyConstant.PRE_DIAG_COMPONENT_DEPENDENCY_RELOAD_ERROR, String.format("预问诊加载依赖配置错误, 请检查配置[%s], error=%s",
                            PreDiagGuideConstant.PRE_DIAG_GUIDE_DEPENDENCIES_CONFIG,e.getMessage()));
                    throw e;
//
                }
            }
        });

        // 超时时间
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.DEGRADATION_SWITCH_CONFIG.resource, PreDiagGuideConstant.PRE_DIAG_GUIDE_TIMEOUT_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                TIMEOUT.set(Long.valueOf(value.toString()));
            }
        });

        // 通用超时时间配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.DEGRADATION_SWITCH_CONFIG.resource, PreDiagGuideConstant.COMMON_TIMEOUT_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try{
                    ConcurrentMap<String,BusinessModelTimeoutConfig> config = JsonUtil.parseObject(value.toString(),new TypeReference<ConcurrentMap<String,BusinessModelTimeoutConfig>>(){});
                    businessModelTimeoutConfig.set(config);
                    log.info("PreDiagGuideConfigPretreatmentImpl-->common_timeout_config,key:{},value:{}",property.getKey(),property.getValue());
                }catch (Exception e){
                    log.warn("PreDiagGuideConfigPretreatmentImpl-->common_timeout_config-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });

        // 加载预问诊降级配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.DEGRADATION_SWITCH_CONFIG.resource, PreDiagGuideConstant.PRE_DIAG_GUIDE_SCENE_DEMOTION_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    sceneDemotionConfig.set(Maps.newConcurrentMap());
                    return;
                }
                try {
                    ConcurrentMap<String,PreDiagSceneDemotionConfig> sceneDemotionConfigMap = JsonUtil.parseObject(value.toString(),new TypeReference<ConcurrentMap<String,PreDiagSceneDemotionConfig>>(){});
                    ConcurrentMap<String,PreDiagSceneDemotionConfig> configMap = Maps.newConcurrentMap();
                    if(MapUtils.isNotEmpty(sceneDemotionConfigMap)){
                        for(String scene : sceneDemotionConfigMap.keySet()){
                            PreDiagSceneDemotionConfig config = sceneDemotionConfigMap.get(scene);
                            String demotionScene = config.getFinalDemotionScene();
                            if(StringUtil.isBlank(config.getFinalDemotionScene()) && Objects.equals(ProDiagGuideConstant.DEFAULT_ROUTE_BEAN,scene)){
                                demotionScene = FINAL_DEMOTION_SCENE;
                            }else if(StringUtil.isBlank(config.getFinalDemotionScene())){
                                demotionScene = ProDiagGuideConstant.DEFAULT_ROUTE_BEAN;
                            }
                            configMap.put(scene,new PreDiagSceneDemotionConfig(
                                    Objects.isNull(config.getIsAlarmWarning()) ? Boolean.TRUE : config.getIsAlarmWarning(),
                                    Objects.isNull(config.getIsThrowError()) ? Boolean.FALSE : config.getIsAlarmWarning(),
                                    demotionScene
                            ));
                        }
                    }
                    sceneDemotionConfig.set(configMap);
                    log.info("PreDiagGuideConfigPretreatmentImpl-->pre_diag_guide_scene_demotion_config,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("PreDiagGuideConfigPretreatmentImpl-->pre_diag_guide_scene_demotion_config-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });

        // 加载明细配置
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, PreDiagGuideConstant.PRE_DIAG_GUIDE_SCENE_CONFIG_PROFIX){
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    BusinessConfig businessConfig = new JsonObjectConfig(String.valueOf(value));
                    // 根据场景获取配置
                    JSONObject config = JSON.parseObject(String.valueOf(value), Feature.OrderedField);
                    // 根据executeConfig 获取到执行bean key模块名称 value-模块下运行bean
                    // 获取模块keys
                    Set<String> moduleKeys = config.keySet();
                    List<BeanDependencyNode> dependencyNodes = Lists.newArrayList();
                    List<JSONObject> jsonObjectConfig = Lists.newArrayList();
                    for(String moduleKey : moduleKeys){
                        JSONArray moduleConfigList = config.getJSONArray(moduleKey);
                        if(CollectionUtil.isEmpty(moduleConfigList)){
                            continue;
                        }
                        for(int i = 0;i < moduleConfigList.size();i++){
                            JSONObject moduleConfig = moduleConfigList.getJSONObject(i);
                            if(MapUtils.isNotEmpty(moduleConfig)){
                                String name = moduleConfig.getString("name");
                                String functionId = moduleConfig.getString("functionId");
                                log.info("PreDiagGuideConfigPretreatmentImpl-->preDiagGuideSceneConfig,key:{},module:{},name:{},functionId:{},moduleConfig:{}",property.getKey(),moduleKey,name,functionId,moduleConfig.toJSONString());
                                BeanDependencyNode beanDependencyNode = BeanDependencyNode.builder()
                                        .node(name).functionId(functionId).build();
                                dependencyNodes.add(beanDependencyNode);
                                jsonObjectConfig.add(moduleConfig);
                            }
                        }
                    }

                    Tuple3<BusinessConfig,List<BeanDependencyNode>,List<JSONObject>> configs = Tuple3.tuple(businessConfig,dependencyNodes,jsonObjectConfig);
                    SCENE_CONFIG_MAP.put(property.getKey(),configs);
                    log.info("PreDiagGuideConfigPretreatmentImpl-->preDiagGuideSceneConfig,key:{},value:{}",property.getKey(),property.getValue());
                    log.info("PreDiagGuideConfigPretreatmentImpl-->preDiagGuideSceneConfig,key:{},configs:{}",property.getKey(),JsonUtil.toJSONString(configs));
                    log.info("PreDiagGuideConfigPretreatmentImpl-->SCENE_CONFIG_MAP,configs:{}",JsonUtil.toJSONString(SCENE_CONFIG_MAP));
                } catch (Exception e) {
                    log.warn("PreDiagGuideConfigPretreatmentImpl-->preDiagGuideSceneConfig-->error.key:{},value:{},version:{}", property.getKey(),property.getValue(), property.getVersion(),e);
                }
            }
        });

    }

    @Override
    public BusinessConfig getConfigByScene(String scene) {
        return SCENE_CONFIG_MAP.get(getSceneKey(scene)).getV1();
    }

    @Override
    public List<BeanDependencyNode> getNodeByScene(String scene) {
        return SCENE_CONFIG_MAP.get(getSceneKey(scene)).getV2();
    }

    @Override
    public List<JSONObject> getJsonConfigByScene(String scene) {
        List<JSONObject> configList = SCENE_CONFIG_MAP.get(getSceneKey(scene)).getV3();
        return JsonUtil.parseObject(JsonUtil.toJSONString(configList),new TypeReference<List<JSONObject>>(){});
    }

    @Override
    public long getTimeout(BusinessModuleEnum businessModuleEnum, String componentName) {
        if(Objects.isNull(businessModuleEnum) || StringUtil.isBlank(componentName)){
            return DEFAULT_TIMEOUT;
        }
        ConcurrentMap<String, BusinessModelTimeoutConfig> config = businessModelTimeoutConfig.get();
        if(MapUtils.isNotEmpty(config)){
            return DEFAULT_TIMEOUT;
        }
        BusinessModelTimeoutConfig businessTimeoutConfig = config.get(businessModuleEnum.getBusinessModule());
        if(Objects.isNull(businessTimeoutConfig)){
            return DEFAULT_TIMEOUT;
        }
        Map<String, Long> componentTimeout = businessTimeoutConfig.getComponentTimeout();
        Long defaultTimeout = businessTimeoutConfig.getDefaultTimeout();
        Long finalTimeout = null;
        if(MapUtils.isEmpty(componentTimeout)){
            finalTimeout = defaultTimeout;
        }else{
            finalTimeout = componentTimeout.get(componentName);
        }
        if(Objects.isNull(finalTimeout)){
            return DEFAULT_TIMEOUT;
        }
        return finalTimeout;
    }

    @Override
    public PreDiagSceneDemotionConfig getDemotionConfig(String scene) {
        Map<String, PreDiagSceneDemotionConfig> demotionConfig = sceneDemotionConfig.get();
        if(MapUtils.isNotEmpty(demotionConfig)){
            PreDiagSceneDemotionConfig config = demotionConfig.get(scene);
            if(Objects.isNull(config)){
                config = new PreDiagSceneDemotionConfig(true,false,ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
                demotionConfig.put(scene,config);
            }
            return config;
        }
        return new PreDiagSceneDemotionConfig(true,false,ProDiagGuideConstant.DEFAULT_ROUTE_BEAN);
    }

    private String getSceneKey(String scene){
        return PreDiagGuideConstant.PRE_DIAG_GUIDE_SCENE_CONFIG_PROFIX+scene;
    }
}
