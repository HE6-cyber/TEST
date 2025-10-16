package com.jd.newnethp.diag.front.center.service.utils;

import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ContentReplacementDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 内容替换工具
 * @author zhangkai317
 * @data 2022年10月21日
 */
@Slf4j
@Service
public class ContentReplacementUtil implements InitializingBean {

    /**
     * 默认配置
     */
    private final AtomicReference<Map<String,ContentReplacementDTO>> contentConfig = new AtomicReference<>();

    @Setter
    @Autowired
    private DuccUtil duccUtil;

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    /**
     *默认获取内容
     * @param paramMap
     * @param contentId
     * @return
     */
    public String getContent(Map<String, Object> paramMap, String contentId) {
        return getContentByConfig(paramMap,contentId,contentConfig.get());
    }

    /**
     * 根据传入的ducc配置获取内容
     * @param paramMap
     * @param contentId
     * @param duccKey
     * @return
     */
    public String getContentByDucc(Map<String, Object> paramMap, String contentId,String duccKey) {
        //获取ducc配置链接集合
        String contentConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "");
        return getContentByConfig(paramMap,contentId,contentConfig);
    }

    /**
     * 根据配置获取内容
     * @param paramMap 上下文
     * @param contentId 内容Id
     * @param contentConfig
     * {
     *     "content":"'xxxx'"
     * }
     *
     * @return
     */
    public String getContentByConfig(Map<String, Object> paramMap, String contentId,String contentConfig){
        if(StringUtil.isBlank(contentId)){
            return null;
        }
        if(StringUtil.isBlank(contentConfig)){
            return null;
        }
        Map<String,ContentReplacementDTO> config = JsonUtil.parseObject(contentConfig,new TypeReference<Map<String,ContentReplacementDTO>>(){});
        return getContentByConfig(paramMap,contentId,config);
    }

    /**
     * 根据配置获取内容
     * @param paramMap 上下文
     * @param contentId 内容Id
     * @param contentConfig
     * {
     *     "content":"'xxxx'"
     * }
     *
     * @return
     */
    public boolean replaceContentByConfig(Map<String, Object> paramMap, String contentId, String contentConfig,
                                     Object target,String filedName,Class cla){
        if(StringUtil.isBlank(contentId)){
            return false;
        }
        if(StringUtil.isBlank(contentConfig)){
            return false;
        }
        Map<String,ContentReplacementDTO> config = JsonUtil.parseObject(contentConfig,new TypeReference<Map<String,ContentReplacementDTO>>(){});
        String contentReplace =  getContentByConfig(paramMap,contentId,config);
        return replace(contentReplace,target,filedName,cla);
    }

    /**
     * 替换
     * @param contentReplace
     * @param target
     * @param filedName
     * @return
     */
    public boolean replace(String contentReplace,Object target,String filedName,Class cla) {
        log.info("replace-contentReplace={},target={},filedName={},class={}",contentReplace,JsonUtil.toJSONString(target),
                filedName,cla);
        try {
            if (StringUtil.isBlank(contentReplace)) {
                return false;
            }

            if (cla != null && cla == Map.class) {
                ((Map<String, Object>) target).put(filedName, contentReplace);
            }else {
                Field sourceField = target.getClass().getDeclaredField(filedName);
                if (null == sourceField) {
                    return false;
                }
                sourceField.setAccessible(Boolean.TRUE);
                sourceField.set(target,contentReplace);
            }
            return true;
        } catch (Exception e) {
            log.error("replaceContentByConfig error,");
            return false;
        }
    }

    /**
     *
     * @param paramMap 数据上下文
     * @param contentId
     * @param config
     * @return
     */
    public String getContentByConfig(Map<String, Object> paramMap, String contentId,Map<String,ContentReplacementDTO> config){
        if (MapUtils.isEmpty(config)) {
            return null;
        }
        // 没有查找到内容id
        if(!config.containsKey(contentId)){
            return null;
        }
        return getContentByScript(paramMap,config.get(contentId).getContent());
    }

    /**
     * 直接输入脚本获取内容
     * @param paramMap 上下文
     * @param contentScript aviator脚本 字符串用'' 列 "'内容'"
     * @return
     */
    public String getContentByScript(Map<String, Object> paramMap,String contentScript){
        if(Objects.isNull(contentScript)){
            return null;
        }
        String content = null;
        try{
            content = (String) AviatorEvaluator.execute(contentScript,paramMap, true);
        }catch (Exception e){
            log.info("ContentReplacementUtil-->getContentByScript,获取内容,Aviator脚本不正确!!");
        }
        return content;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        // 主补充配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.CONTENT_REPLACEMENT_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    Map<String,ContentReplacementDTO> config = JsonUtil.parseObject((String) value,new TypeReference<Map<String,ContentReplacementDTO>>(){});
                    contentConfig.set(config);
                    log.info("ConfigurableContentConfig-->property,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_CONTENT_CONFIG_LOAD_ERROR, String.format("内容配置加载错误,请检查配置,duccKey-->%s",DuccConstant.CONTENT_REPLACEMENT_CONFIG));
                    log.warn("ConfigurableContentConfig-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion());
                }
            }
        });
    }
}