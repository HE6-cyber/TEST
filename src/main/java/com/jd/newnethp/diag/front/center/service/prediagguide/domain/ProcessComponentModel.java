package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.StringUtil;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Getter
@Setter
@Builder
public class ProcessComponentModel {
    /**
     * 组件动作
     */
    private final String action;

    /**
     * 组件配合文案
     */
    private  String text;

    /**
     * 角色
     */
    private final String role;

    /**
     * 类型
     */
    private final String type;

    /**
     * 执行模式 1:自动执行,2:不自动
     */
    private final Integer continueMode;

    /**
     * 停顿模式
     */
    private final String pauseMode;

    /**
     * 能力数据
     */
    private final ConcurrentMap<String,Object> extendData = Maps.newConcurrentMap();

    /**
     *
     * @param key
     * @param object
     * @throws BusinessException
     */
    public void putExtendData(String key, Object object){
        if(StringUtil.isNotBlank(key) && Objects.nonNull(object)){
            extendData.put(key, object);
        }
    }

    public void putAllExtendData(Map<String,Object> map){
        if (MapUtils.isEmpty(map)){
            return;
        }
        extendData.putAll(map);
    }



}
