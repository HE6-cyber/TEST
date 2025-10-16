package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 智能药师-整单评价按钮限制逻辑
 */
public class FrontFassRobotPharmacistEvaluateLimitVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {

        logger.info("FrontFassRobotPharmacistEvaluateLimitVega.run=>binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object>  resultMap = new HashMap<>();
        resultMap.put("evaluate",false);
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        Long screenRecordId = (Long) binding.getVariable("screenRecordId");
        String userPin = (String) binding.getVariable("pin");
        if (Objects.isNull(screenRecordId)){
            logger.error("FrontFassRobotPharmacistEvaluateLimitVega.run  检测id为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        final String screenItemInfoCacheStr = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(screenItemInfoCacheStr)){
            logger.error("FrontFassRobotPharmacistEvaluateLimitVega.run  检测id不存在 screenRecordId={}",screenRecordId);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(String.valueOf(screenRecordId), userPin);
        String turnNum = jimRedisService.get(turnNumKey);
        logger.info("FrontFassRobotPharmacistEvaluateLimitVega.run=>turnNumKey={},turnNum={}", turnNumKey,turnNum);
        if (StringUtil.isBlank(turnNum)){
           turnNum = "0";
        }
        Long turnNumValue = Long.valueOf(turnNum);
        if (turnNumValue<2){
            resultMap.put("toastMsg","您对话未超过2轮次，请咨询后再进行评价");
            return resultMap;
        }
        resultMap.put("evaluate",true);
        return resultMap;
    }
}
