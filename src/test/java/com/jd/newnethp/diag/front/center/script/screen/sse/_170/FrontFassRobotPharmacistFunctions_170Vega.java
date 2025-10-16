package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.text.ParseException;
import java.util.*;

/**
 * 170智能药师首屏顶部楼层数据脚本
 */
public class FrontFassRobotPharmacistFunctions_170Vega extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPharmacistFunctions_170Vega -> run | binding:{}", JSON.toJSONString(binding));
        String url = (String)binding.getVariable("url");
        String urlBizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        Map<String, Object> map = new HashMap<>();
        map.put("welcomeText", "嗨，我是AI药师小方，您可以随时向我提问！");
        map.put("headImg", "https://img10.360buyimg.com/imagetools/jfs/t1/284362/29/276/102937/67cfa0f8F0cf11420/187b8e0afef406f0.png");
        map.put("welcomeTextImage", "https://img12.360buyimg.com/imagetools/jfs/t1/288645/14/3968/24636/681b2b27F484d2604/77d43aa61047ffcf.png");
        List<String> descriptionList = new ArrayList<>();
        String description1 = "已解答" + getNumber(324) + "万+问题";
        String description2 = "已服务" + getNumber(108) + "万+用户";
        descriptionList.add(description1);
        descriptionList.add(description2);
//        map.put("description", "已服务" + fgetNumber(108) + "万+用户，解答" + getNumber(324) + "万+问题");
        map.put("descriptionList", descriptionList);
        // 对症找药形象优化需求，对症找药场景（biz=SymptomDrug）时，将目前的药师小方形象更换为“医生大为形象”
        symptomDrugFunctions(map, urlBizCode);
        logger.info("FrontFassRobotPharmacistFunctions_170Vega -> result map:{}", JSON.toJSONString(map));
        return map;
    }

    private void symptomDrugFunctions(Map<String, Object> map, String urlBizCode) {
        if (Objects.equals("SymptomDrug", urlBizCode)) {
            // 欢迎语文案：嗨，我是AI医生大为，您可以随时向我提问！
            // 左上角形象：改为“医生大为”、背景图改成大为的形象、语音
            map.put("welcomeText", "嗨，我是AI医生大为，您可以随时向我提问！");
            map.put("headImg","https://img14.360buyimg.com/imagetools/jfs/t1/319097/38/7981/136661/6847c606Fb6d966a9/665fa515e46cf6ad.png");
            map.put("welcomeTextImage", "https://img10.360buyimg.com/imagetools/jfs/t1/278044/8/22748/23827/6800c706F43c04f6e/3ff2e2a1ce37fe2c.png");
        }
    }

    /**
     * 每天增长2.81%
     * @param initNum
     * @return
     */
    private long getNumber(Integer initNum) {
        try {
            Date startDay = DateUtil.parseDate("2024/12/31","yyyy/MM/dd");
            long pastDay = DateUtil.pastDays(startDay)/2+1;
            logger.info("FrontFassRobotPharmacistFunctions_170Vega -> getNumber pastDay:{}", pastDay);
            double ratio = 1.0281;
            double userCount = initNum * Math.pow(ratio, pastDay);
            logger.info("FrontFassRobotPharmacistFunctions_170Vega -> getNumber userCount:{}", userCount);
            return Math.round(userCount);
        } catch (ParseException e) {
            logger.info("FrontFassRobotPharmacistFunctions_170Vega -> error,", e);
            return initNum;
        }
    }
}
