package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONObject;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;


/**
 * 试金石切量
 * @date 2023-04-25 01:34
 */
public class PageSupportGrayScaleInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportGrayScaleInit.class);

    @Autowired
    private ABTestService abTestService;

    @Override
    public Object run(Binding binding) {
        JSONObject map = new JSONObject();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        String userPin = param.getString("userPin");
        //新增试金石直接调用下方方法，全量后注掉或者删掉
        //一键购药处方加购率
        this.getGrayscaleResultBool(map, userPin, "JDHNethpPatient_60771", "base","result2", true);
        return map;
    }

    /**
     *
     * @param map  上下文
     * @param userPin 用户PIN
     * @param expId  试金石ID
     * @param defaultExpLabel  默认label
     * @param key   试金石配置的key
     * @param defaultResult  默认返回值
     */
    private void getGrayscaleResultBool(JSONObject map, String userPin, String expId, String defaultExpLabel, String key, boolean defaultResult){
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(userPin);
        ExpLabel label = abTestService.getExpLabelInfo(userInfo, expId, defaultExpLabel);
        Boolean booleanValue = abTestService.getBooleanValue(expId, label.getLabel(), key, defaultResult);
        map.put(expId, booleanValue);
        map.put(expId + "_buriedStr", label.getBuriedStr());
    }

}
