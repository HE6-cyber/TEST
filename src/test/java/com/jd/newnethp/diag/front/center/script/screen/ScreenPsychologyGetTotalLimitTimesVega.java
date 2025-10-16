package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * 心理数字人获取总服务次数脚本
 */
public class ScreenPsychologyGetTotalLimitTimesVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyGetTotalLimitTimesVega-->inter={}", JsonUtil.toJSONString(binding));
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        String userPin = (String) binding.getVariable("userPin");
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(config, ScreenItemInfo.class);
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String,Object>   limitTimesMap = screenDetailsExt.getOrDefault("getScreen_strategy2",new HashMap<>());
        // ducc配置的次数
        Integer serviceTotalNum = (Integer) limitTimesMap.getOrDefault("serviceTotalNum", 3);

        String  nowDateStr = DateUtil.formatDate(new Date(),"yyyyMMdd");
        StringJoiner joiner  = new StringJoiner("_");
        String  redisLimitKey = "screen_record_psy_limit_times";
        joiner.add(redisLimitKey).add(userPin).add(String.valueOf(screenItemId)).add(nowDateStr);
        String  redisKey = joiner.toString();
        String s = jimRedisService.get(redisKey);
        logger.info("ScreenPsychologyGetTotalLimitTimesVega.run redisKey={},value={}",redisKey,s);
        if (StringUtil.isBlank(s)){
            return serviceTotalNum;
        }

        Integer  totalNums = Integer.valueOf(s);

        return totalNums;

    }
}
