package com.jd.newnethp.diag.front.center.service.commoncomponent.domain;


import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections.MapUtils;

import java.util.Map;

/**
 * 组件执行入参-生命周期(单词组件运行)
 * @author zhangkai317
 * @data 2023年03月01日
 */
@Getter
@Builder
public class ComponentExecuteParam {

    /**
     * 虚拟组件使用的functionId
     */
    private final String functionId;

    /**
     * 执行bean
     */
    private final String executeBeanName;


    private final Map<String,Object> executeParam = Maps.newHashMap();

    public void put(String key,Object val){
        executeParam.put(key,val);
    }

    public void putAll(Map<String,Object> executeData){
        if(MapUtils.isEmpty(executeData)){
            return;
        }
        this.executeParam.putAll(executeData);
    }

}
