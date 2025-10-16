package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportCycleInit")
public class PageSupportCycleInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportCycleInitServiceImpl.class);


    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String userPin = pageSupportContext.getUserPin();
        if(StringUtil.isBlank(userPin)){
            return;
        }
        BusinessConfig businessConfig = new JsonObjectConfig(JsonUtil.toJSONString(pageSupportContext.getContextParam()));
        JSONObject pageSupportComponentConfig = pageSupportContext.getPageSupportComponentConfig();
        JSONObject pageIdConfig = pageSupportContext.getPageSupportCoreConfig();
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        for (Object componentId : componentIdList) {
            JSONObject component = pageSupportComponentConfig.getJSONObject(componentId.toString());
            if(component == null){
                continue;
            }
            JSONArray initBeans = component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS);
            if(CollectionUtil.isEmpty(initBeans)){
                continue;
            }
            List<String> initBeanList = initBeans.stream().map(item -> JsonUtil.parseObject(item.toString()).getString(PageSupportConstant.COMPONENT_INIT_BEAN)).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(initBeanList) && initBeanList.contains("pageSupportCycleInit")){
                String formatDatePattern = component.getString(PageSupportConstant.COMPONENT_FORMAT_DATE_PATTERN);
                Integer jimdbTimeOut = component.getInteger(PageSupportConstant.COMPONENT_JIMDB_TIME_OUT);
                Integer timeUnitInteger = component.getInteger(PageSupportConstant.COMPONENT_JIMDB_TIME_UNIT);
                Boolean jimdbKeyNoTimeDimension = component.getBoolean(PageSupportConstant.COMPONENT_JIMDB_KEY_NO_TIME_DIMENSION);
                List<String> cacheDimensionList = component.getObject(PageSupportConstant.COMPONENT_CACHE_DIMENSION_LIST,new TypeReference<List<String>>(){});
                TimeUnit timeUnit = null;
                if(Objects.isNull(timeUnitInteger)){
                    timeUnit = TimeUnit.DAYS;
                }else if(timeUnitInteger == 1){
                    timeUnit = TimeUnit.SECONDS;
                } else if(timeUnitInteger == 2){
                    timeUnit = TimeUnit.MINUTES;
                } else if(timeUnitInteger == 3){
                    timeUnit = TimeUnit.HOURS;
                }
                String format = StringUtil.isNotBlank(formatDatePattern)? formatDatePattern : "yyyy-MM-dd";
                String time = DateUtil.formatDate(new Date(), format);
                StringBuilder key = new StringBuilder(pageSupportContext.getPageId() + componentId + userPin);
                if(!Objects.equals(jimdbKeyNoTimeDimension,Boolean.FALSE)){
                    key.append(time);
                }
                // 循环缓存key维度
                if(CollectionUtil.isNotEmpty(cacheDimensionList)){
                    StringBuilder ruleKey = new StringBuilder(pageSupportContext.getPageId() + componentId);
                    for(String cacheDimension : cacheDimensionList){
                        String cacheDimensionValue = businessConfig.getString(cacheDimension);
                        if(StringUtil.isBlank(cacheDimensionValue)){
                            continue;
                        }
                        ruleKey.append(cacheDimensionValue);
                    }
                    if(!Objects.equals(jimdbKeyNoTimeDimension,Boolean.FALSE)){
                        ruleKey.append(time);
                    }
                    if(ruleKey.length() < 500){
                        key = ruleKey;
                    }
                }
                String value = jimRedisService.get(key.toString());
                String contextKey = PageSupportConstant.CONTEXT_PARAM_CYCLE + componentId.toString().replaceAll("-", "_");
                pageSupportContext.put(contextKey, false);
                if(StringUtil.isBlank(value)){
                    jimRedisService.setEx(key.toString(), "1", jimdbTimeOut != null ? jimdbTimeOut : 1, timeUnit);
                    //当用户第一次访问时，缓存中没数据时表明需要展示
                    pageSupportContext.put(contextKey, true);
                }
            }
        }
    }
}
