package com.jd.newnethp.diag.front.center.service.grayscale.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.PageABTestBusinessService;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 默认ab--取链接值拼装testId,用来细化场景灰度控制
 */
@Component("proDiagSimpleABTestBusinessImpl")
public class ProDiagSimpleABTestBusinessImpl implements PageABTestBusinessService {


    @Override
    public String abTest(PageABTestDTO pageABTestDTO, JSONObject abConfig, String testId) {
        String paramKey = abConfig.getString("paramKey");
        Map<String,Object> paramMap = pageABTestDTO.getParamMap();
        Object valueObj = paramMap.get(paramKey);
        if(valueObj != null){
            testId = testId + valueObj.toString();
        }
        return testId;
    }
}
