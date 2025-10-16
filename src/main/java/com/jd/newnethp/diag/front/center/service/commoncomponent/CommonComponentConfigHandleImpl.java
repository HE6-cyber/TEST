package com.jd.newnethp.diag.front.center.service.commoncomponent;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import lombok.Data;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Slf4j
@Component(CommonComponentConfigHandel.INFO_PREFIX+CommonComponentConfigHandleImpl.DEFAULT)
public class CommonComponentConfigHandleImpl implements InitializingBean,CommonComponentConfigHandel {

    public static final String DEFAULT = "Default";

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    /**
     * key->模块名称: value-> (key->组件名称:value->忽略配置)
     */
    private static final ConcurrentMap<String,ConcurrentMap<String,IgnoreConfigInfo>> IGNORE_MAP = Maps.newConcurrentMap();

    private final AtomicReference<ConcurrentMap<String,IgnoreThrowError>> ignoreThrowErrorConfig = new AtomicReference<>();

    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public void afterPropertiesSet() throws Exception {
        // 加载文案配置
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.DEGRADATION_SWITCH_CONFIG.resource,DuccConstant.BUSINESS_COMPONENT_IGNORE_WARNING_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                // 截取模块
                String module = key.replace(DuccConstant.BUSINESS_COMPONENT_IGNORE_WARNING_PREFIX,"");
                Object value = property.getValue();
                try {
                    lock.writeLock().lock();
                    if (Objects.isNull(value)) {
                        IGNORE_MAP.remove(module);
                        return;
                    }
                    String valueStr = value.toString();
                    if(StringUtil.isBlank(valueStr)){
                        IGNORE_MAP.remove(module);
                    }

                    ConcurrentMap<String,IgnoreConfigInfo> componentIgnoreConfig = JsonUtil.parseObject(valueStr,new TypeReference<ConcurrentMap<String,IgnoreConfigInfo>>(){});
                    if(MapUtils.isEmpty(componentIgnoreConfig)){
                        IGNORE_MAP.remove(module);
                    }else{
                        IGNORE_MAP.put(module,componentIgnoreConfig);
                    }
                    log.info("CommonComponentConfigHandleImpl-->common_component_ignore_alarm,ignoreMap:{},key:{},value:{}",JsonUtil.toJSONString(IGNORE_MAP),property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("CommonComponentConfigHandleImpl-->common_component_ignore_alarm-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                } finally {
                    lock.writeLock().unlock();
                }
            }
        });

        // 加载预问诊降级配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.DEGRADATION_SWITCH_CONFIG.resource, DuccConstant.IGNORE_THROW_ERROR_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    ignoreThrowErrorConfig.set(Maps.newConcurrentMap());
                    return;
                }
                try {
                    ConcurrentMap<String, IgnoreThrowError> sceneDemotionConfigMap = JsonUtil.parseObject(value.toString(),new TypeReference<ConcurrentMap<String,IgnoreThrowError>>(){});
                    ignoreThrowErrorConfig.set(sceneDemotionConfigMap);
                    log.info("PreDiagGuideConfigPretreatmentImpl-->ignore_throw_error_config,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    log.warn("PreDiagGuideConfigPretreatmentImpl-->ignore_throw_error_config-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });
    }

    @Override
    public boolean isIgnoreComponentAlarm(String module, String scene, String component) {
        if(StringUtil.isAllBlank(module,component)){
            return false;
        }
        lock.readLock().lock();
        try{
            ConcurrentMap<String, IgnoreConfigInfo> componentConfigMap = IGNORE_MAP.get(module);
            if(MapUtils.isEmpty(componentConfigMap)){
                return false;
            }
            IgnoreConfigInfo ignoreConfigInfo = componentConfigMap.get(component);
            if(Objects.isNull(ignoreConfigInfo)){
                return false;
            }
            if(CollectionUtil.isEmpty(ignoreConfigInfo.getSceneList())){
                return Objects.equals(ignoreConfigInfo.getIsIgnore(),Boolean.TRUE);
            }else{
                return ignoreConfigInfo.getSceneList().contains(scene) && Objects.equals(ignoreConfigInfo.getIsIgnore(),Boolean.TRUE);
            }
        }catch (Exception e){
            log.info("CommonComponentConfigHandleImpl->isIgnore error",e);
        }finally {
            lock.readLock().unlock();
        }
        return false;
    }

    @Override
    public boolean isIgnoreThrowError(String module, String scene, String component) {
        log.info("CommonComponentConfigHandleImpl->isIgnoreThrowError,module:{},scene:{},component:{}",module,scene,component);
        ConcurrentMap<String, IgnoreThrowError> moduleMap = ignoreThrowErrorConfig.get();
        if(MapUtils.isEmpty(moduleMap)){
            return false;
        }
        IgnoreThrowError ignoreThrowError = moduleMap.get(module);
        if(Objects.isNull(ignoreThrowError)){
            return false;
        }
        Map<String, Set<String>> ignoreSceneComponent = ignoreThrowError.getIgnoreSceneComponent();
        if(MapUtils.isNotEmpty(ignoreSceneComponent)){
            Set<String> modules = ignoreSceneComponent.get(scene);
            if(CollectionUtil.isNotEmpty(modules) && modules.contains(component)){
                return true;
            }
        }
        if(CollectionUtil.isNotEmpty(ignoreThrowError.getIgnoreComponent()) && ignoreThrowError.getIgnoreComponent().contains(component)){
            return true;
        }
        return CollectionUtil.isNotEmpty(ignoreThrowError.getIgnoreScene()) && ignoreThrowError.getIgnoreScene().contains(scene);
    }

    @Data
    static class IgnoreConfigInfo{
        /**
         * 场景
         */
        private Set<String> sceneList;
        /**
         * 是否忽略 true 忽略, false 不忽略
         */
        private Boolean isIgnore;
    }
}

