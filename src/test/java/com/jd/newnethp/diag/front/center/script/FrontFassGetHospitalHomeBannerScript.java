package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 获取医院主页banner
 *
 * @author zhangyafeng1
 * @date 2024-04-25 11:30
 */
public class FrontFassGetHospitalHomeBannerScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetHospitalHomeBannerScript.class);

    private static String duccKey = "hospital_home";

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        String hospitalId = binding.hasVariable("hospitalId") ? (String) binding.getVariable("hospitalId") : null;
        String duccConfigStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");
        JSONObject configJson = JsonUtil.parseObject(duccConfigStr);
        // 入参没有医院id，直接返回默认的
        if (Objects.isNull(hospitalId) && configJson.containsKey("defaultBannerList")) {
            JSONArray jsonArray = configJson.getJSONArray("defaultBannerList");
            Object finalResult = CovertResultUtil.getFinalResult(jsonArray);
            Map result = new HashMap<>();
            result.put("bannerList", finalResult);
            return result;
        }

        if (configJson.containsKey("hospitalBannerList")) {
            // 入参有医院id，找找这个医院有没有配置，有就返回，没有就返回默认的
            JSONArray hospitalBannerList = configJson.getJSONArray("hospitalBannerList");
            for (int i = 0; i < hospitalBannerList.size(); i++) {
                JSONObject itemJson = hospitalBannerList.getJSONObject(i);
                if (Objects.equals(itemJson.getString("hospitalId"), hospitalId)) {
                    JSONArray jsonArray = itemJson.getJSONArray("bannerList");
                    Object finalResult = CovertResultUtil.getFinalResult(jsonArray);
                    Map result = new HashMap<>();
                    result.put("bannerList", finalResult);
                    return result;

                }
            }
        }
        if (configJson.containsKey("defaultBannerList")) {
            // 入参有医院id，但没有配置，返回默认的
            JSONArray jsonArray = configJson.getJSONArray("defaultBannerList");
            Object finalResult = CovertResultUtil.getFinalResult(jsonArray);
            Map result = new HashMap<>();
            result.put("bannerList", finalResult);
            return result;
        }
        return new HashMap<>();
    }
}
