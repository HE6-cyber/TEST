package com.jd.newnethp.diag.front.center.service.commoncomponent;

import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.SerializationUtils;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 组件上下文
 * @author zhangkai317
 * @date 2023年01月30日
 */
@Getter
@SuperBuilder
public class ComponentBaseContext implements ComponentDataHandel{
    /**
     * userPin
     */

    private final String userPin;

    /**
     * 场景
     */
    private final String scene;

    /**
     * 页面参数
     */
    private final Map<String,Object> paramMap;

    /**
     * 上下文参数
     */
    @NotNull(message = "组件上下文数据不能为空!!")
    private final ConcurrentMap<String,Object> contextParam;

    /**
     * 业务类型
     * 用来做运行时校验校验
     */
    @NotNull(message = "所属业务类型不能为空!!")
    private final BusinessModuleEnum businessModuleEnum;

    /**
     * 反参集
     */
    @Getter(AccessLevel.NONE)
    private final ConcurrentMap<String,Object> resultMap;

    /**
     * 业务配置
     */
    private final BusinessConfig businessConfig;

    @Setter
    private String logId;

    @Setter
    private String nhpTraceLogId;


    /**
     * 获取上下文val
     * @param key
     * @param className
     * @param <T>
     * @return
     */
    public <T> T findContextVal(String key, Class<T> className) {
        return findVal(contextParam,key,className);
    }

    /**
     * 获取入参map
     * @param key
     * @param className
     * @param <T>
     * @return
     */
    public <T> T findParamVal(String key, Class<T> className) {
        return findVal(paramMap,key,className);
    }

    public void putAllContext(ConcurrentMap<String,Object> contextParam){
        if(MapUtils.isNotEmpty(contextParam)){
            this.contextParam.putAll(contextParam);
        }
    }


    /**
     * put 最终返回结果
     * @param key
     * @param object
     * @return
     */
    public void putResult(String key,Object object){
        resultMap.put(key, object);
    }

    /**
     * 获取copy后的入参-深克隆
     * @return
     */
    public Map<String,Object> getCopyParamMap(){
        return SerializationUtils.clone((HashMap<String, Object>) paramMap);
    }

    /**
     * 获取copy 返回结果-深克隆
     * @return
     */
    public ConcurrentMap<String,Object> getCopyResultMap(){
        return SerializationUtils.clone((ConcurrentHashMap<String, Object>) resultMap);
    }
}
