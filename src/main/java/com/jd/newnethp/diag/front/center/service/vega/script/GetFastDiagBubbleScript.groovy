package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取极速问诊气泡，可返回的气泡及优先级：plus免费 > 新人5折 > 夜间急诊
 * @author zhangyafeng1
 * @date 2023-09-20 13:20
 */
class GetFastDiagBubbleScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetFastDiagBubbleScript.class);

    @Autowired
    private UserTagInitData newUserCouponInitData;
    @Autowired
    private UserTagInitData plusInitData;
    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        logger.info("GetFastDiagBubbleScript->run,start");
        Map<String, Object> resultMap = new HashMap<>();
//        String pageKey = binding.getVariable("pageKey") as String;
        String tenantId = binding.getVariable("tenantId") as String;
//        String flowField = binding.getVariable("flowField") as String;
        String userPin = binding.getVariable("pin") as String;
        logger.info("GetFastDiagBubbleScript->run,pin:{}", userPin);
        UserTagContext context = getUserTagContext(userPin, "home_page_pit_index_h5");
        // 先判断是不是新人
        UserTagVO vo1 = newUserCouponInitData.initData(context);
        if (vo1 != null) {
            // 是新人，返回新人的结果
            // 有直播，返回气泡
            resultMap.put("styleType", "1");
            resultMap.put("bubble", "新人5折");
            resultMap.put("iconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/105352/19/22682/7553/62ea191eE38825645/fc49dda54b457f5e.png");
            return resultMap
        }
        // plus免费气泡
        UserTagVO vo2 = plusInitData.initData(context);
        if (vo2 != null) {
            // 是plus，返回plus的结果
            // 有直播，返回气泡，styleType为2时，plus会显示剩余次数
            resultMap.put("styleType", "2");
            resultMap.put("bubble", "PLUS免费");
            resultMap.put("iconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/151427/11/24661/2601/62a8c111Eacb73706/ccbd242fcca05979.png");
            return resultMap
        }

        // 夜间出夜间急诊气泡
        Map<String, Object> param = new HashMap<>();
        param.put("tenantId", tenantId);
        // 检查当前时间是否处于夜间时段内
        param.put("type", "chechCurrentTimeAtNight");
        Map map = vegaService.executeScript("GetNightTimePeriod", param) as Map;
        Boolean checked = map.get("result") as Boolean;
        if (checked) {
            resultMap.put("styleType", "1");
            resultMap.put("bubble", "夜间急诊");
            resultMap.put("iconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/127775/1/39503/27532/6527e89bF60536516/6a04fb68c4a202f8.gif");
        }

        return resultMap
    }

    private UserTagContext getUserTagContext(String userPin, String pageId){
        UserTagContext userTagContext = new UserTagContext();
        userTagContext.setPageId(pageId);
        userTagContext.setUserPin(userPin);
        return userTagContext;
    }
}
