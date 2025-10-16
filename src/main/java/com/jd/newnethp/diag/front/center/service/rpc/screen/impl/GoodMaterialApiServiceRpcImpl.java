package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.bds.ms.api.GoodMaterialApiService;
import com.jd.bds.ms.domain.good_material.Parameter;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.GoodMaterialApiServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *  https://joyspace.jd.com/pages/uIL5bKldPkzcygZfHGRr
 */
@Service
@Slf4j
public class GoodMaterialApiServiceRpcImpl implements GoodMaterialApiServiceRpc {


    @Autowired
    private GoodMaterialApiService goodMaterialApiService;


    @Override
    @JProfiler(jKey = "GoodMaterialApiServiceRpcImpl.query", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Object> query(Parameter parameter) {
        log.info("GoodMaterialApiServiceRpcImpl.query={}", JsonUtil.toJSONString(parameter));
        Map<String,Object>  resultMap =new HashMap<>();
        try {
            String result = goodMaterialApiService.query(parameter);
            log.info("GoodMaterialApiServiceRpcImpl.query result={}",JsonUtil.toJSONString(result));
            if (StringUtil.isBlank(result)){
                return resultMap;
            }
            Map<String,Object>    map = JsonUtil.parseObject(result,Map.class);
            Integer code = (Integer) map.getOrDefault("code",1);
            if (!Objects.equals(0,code)){
                return resultMap;
            }
            return map;
        }catch (Throwable ex){
            log.error("GoodMaterialApiServiceRpcImpl.query result ex",ex);
            return new HashMap<>();
        }
    }
}
