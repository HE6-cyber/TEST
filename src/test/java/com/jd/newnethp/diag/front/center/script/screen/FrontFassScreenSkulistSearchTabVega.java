package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Classname FrontFassScreenSkulistSearchTabVega
 * @Description 商品导购-选项卡
 * @Date 2023/8/16 8:27 下午
 * @Created by xuheng
 */
public class FrontFassScreenSkulistSearchTabVega extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassScreenSkulistSearchTabVega-->inter");
        Map result = new HashMap();
        try {
            String s = "[\n" +
                    "            {\n" +
                    "                \"tabName\": \"综合推荐\",\n" +
                    "                \"selectType\": 1,\n" +
                    "                \"selectValues\": [\n" +
                    "                    {\n" +
                    "                        \"valueName\": \"综合推荐\",\n" +
                    "                        \"sort\": 1,\n" +
                    "                        \"value\": \"sort_default\",\n" +
                    "                        \"selected\": true\n" +
                    "                    },\n" +
                    "                    {\n" +
                    "                        \"valueName\": \"评论数从高到低\",\n" +
                    "                        \"sort\": 2,\n" +
                    "                        \"value\": \"sort_commentcount_desc\",\n" +
                    "                        \"selected\": false\n" +
                    "                    }\n" +
                    "                ],\n" +
                    "                \"sort\": 1,\n" +
                    "                \"tabCode\": \"sort_type\",\n" +
                    "            },\n" +
                    "            {\n" +
                    "                \"tabName\": \"销量\",\n" +
                    "                \"selectType\": 5,\n" +
                    "                \"sort\": 2,\n" +
                    "                \"value\": \"sort_redissale_desc\",\n" +
                    "                \"tabCode\": \"sort_type\",\n" +
                    "            }\n" +
                    "        ]";
            List<SearchTab> searchTabList = JsonUtil.parseArray(s, SearchTab.class);
            result.put("searchTabList",searchTabList);
        } catch (Exception e) {
            logger.error("FrontFassScreenSkulistSearchTabVega#run error", e);
        }
        return result;
    }
}
