package com.jd.newnethp.diag.front.center.script.screen.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author lihongdou3
 * @description: 拍照问问,返回前端的映射配置类
 * @date 2024/11/25 15:52
 */
public class FrontFassPhotoQuestionPageVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        try{
            JSONObject result = new JSONObject();
            logger.info("FrontFassPhotoQuestionPageVega -> run:{}", JSON.toJSONString(binding));
            Object screenItemId = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemId)) {
                logger.error("FrontFassPhotoQuestionPageVega screenItemId is null");
                return  null;
            }

            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screentool_photo_question_page_config", "{}");
            if(StringUtil.isBlank(config)){
                logger.error("FrontFassPhotoQuestionPageVega ducc配置为空");
                return  null;
            }
            JSONObject configJson = JSON.parseObject(config);
            if(configJson.containsKey(screenItemId.toString())){
                result.put("photoConfigList",configJson.getJSONArray(screenItemId.toString()));
                logger.info("FrontFassPhotoQuestionPageVega -> result:{}", JSON.toJSONString(result));
                return result;
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassPhotoQuestionPageVega -> run | throwable", throwable);
        }
        return null;
    }

}
