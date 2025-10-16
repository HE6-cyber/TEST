package com.jd.newnethp.diag.front.center.service.pagesupport.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PrefixListener;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportHandle;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Setter;
import org.slf4j.Logger;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class PageSupportHandleImpl implements InitializingBean, PageSupportHandle {

    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(PageSupportHandleImpl.class);

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;


    /**
     * 配置信息
     */
    private final ConcurrentMap<String, JSONObject> supplementConfig = Maps.newConcurrentMap();


    private final AtomicReference<BusinessConfig> allConfig = new AtomicReference<>();
    /**
     * 反参配置
     */
    private final ConcurrentMap<String, String> resultTransfer = Maps.newConcurrentMap();

    @Override
    public void afterPropertiesSet() throws Exception {
        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_SUPPORT_SUPPLEMENT_CONFIG){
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
                        supplementConfig.put(key,config);
                    }
                    logger.info("PageSupportHandleImpl-->page_support_supplement_config_,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    logger.warn("PageSupportHandleImpl-->page_support_supplement_config_,error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });
        // 加载全配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_SUPPORT_ALL_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    allConfig.set(new JsonObjectConfig(value.toString()));
                    logger.info("PageSupportHandleImpl-->page_support_supplement_config_,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    logger.warn("PageSupportHandleImpl-->page_support_supplement_config_-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });

        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.PAGE_SUPPORT_RESULT_SCRIPT_JSLT_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    JSLTUtil.invalidate(key);
                    resultTransfer.put(key,value);
                    logger.info("PageSupportHandleImpl-->result,property,key:{},value:{},version:{}",property.getKey(),property.getValue(),property.getVersion());
                } catch (Exception e) {
                    logger.warn("PageSupportHandleImpl-->result,error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });

        this.configuratorManager.addListener(new PrefixListener.CustomPrefixListener(DuccResource.IM_PAGE.resource, DuccConstant.PAGE_SUPPORT_RESULT_SCRIPT_JSLT_PREFIX){
            @Override
            public void onUpdate(Property property) {
                String key = property.getKey();
                String value = property.getString("");
                if (StringUtil.isBlank(value)) {
                    return;
                }
                try {
                    //重置下jslt缓存数据
                    JSLTUtil.invalidate(key);
                } catch (Exception e) {
                    logger.warn("PageSupportHandleImpl-->result,error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(),e);
                }
            }
        });

    }

    @Override
    public JSONObject getDoctorPatientDiagComponent(String key) {
        return supplementConfig.get(DuccConstant.PAGE_SUPPORT_SUPPLEMENT_CONFIG+key);
    }

    @Override
    public BusinessConfig getAllConfig() {
        return allConfig.get();
    }

    @Override
    public String getJsltStr(String pageId) {
        return resultTransfer.get(DuccConstant.PAGE_SUPPORT_RESULT_SCRIPT_JSLT_PREFIX+pageId);
    }

}
