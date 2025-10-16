package com.jd.newnethp.diag.front.center.service.pagesupport.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Setter;
import org.slf4j.Logger;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class PageDisplayHandleImpl implements InitializingBean,PageDisplayHandle {

    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(PageDisplayHandleImpl.class);

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;


    /**
     * 配置信息
     */
    private final ConcurrentMap<String, JSONObject> coreConfig = Maps.newConcurrentMap();

    /**
     * 反参配置
     */
    private final ConcurrentMap<String, String> resultConfig = Maps.newConcurrentMap();


    /**
     * 页面补充配置
     */
    private final ConcurrentMap<String,BusinessConfig> suppelement = Maps.newConcurrentMap();

    /**
     * 页面补充配置json格式
     */
    private final ConcurrentMap<String, JSONObject> suppelementJson = Maps.newConcurrentMap();


    @Override
    public void afterPropertiesSet() throws Exception {
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_DISPLAY_CORE_CONFIG_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    JSONObject config = JsonUtil.parseObject(value);
                    if(Objects.nonNull(config)){
                        coreConfig.put(key,config);
                    }
                    logger.info("PageDisplayHandleImpl-->property,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    logger.warn("PageDisplayHandleImpl-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });

        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_DISPLAY_RESULT_CONFIG_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    JSLTUtil.invalidate(key);
                    resultConfig.put(key,value);
                    logger.info("PageDisplayHandleImpl-->property,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    logger.warn("PageDisplayHandleImpl-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });

        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_DISPLAY_SUPPLEMENT_CONFIG_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    BusinessConfig businessConfig = new JsonObjectConfig(value);
                    suppelement.put(key,businessConfig);
                    suppelementJson.put(key,JsonUtil.parseObject(value));
                    logger.info("PageDisplayHandleImpl-->property,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    logger.warn("PageDisplayHandleImpl-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });
    }

    @Override
    public JSONObject getCoreConfig(String key) {
        return coreConfig.get(DuccConstant.PAGE_DISPLAY_CORE_CONFIG_PREFIX+key);
    }

    @Override
    public String getResultConfig(String key) {
        return resultConfig.get(DuccConstant.PAGE_DISPLAY_RESULT_CONFIG_PREFIX+key);
    }

    @Override
    public BusinessConfig getSupplementConfig(String businessId) {
        return suppelement.get(DuccConstant.PAGE_DISPLAY_SUPPLEMENT_CONFIG_PREFIX+businessId);
    }

    @Override
    public JSONObject getSupplementJsonConfig(String businessId) {
        return suppelementJson.get(DuccConstant.PAGE_DISPLAY_SUPPLEMENT_CONFIG_PREFIX+businessId);
    }
}
