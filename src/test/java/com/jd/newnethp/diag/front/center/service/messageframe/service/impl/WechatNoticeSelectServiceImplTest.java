package com.jd.newnethp.diag.front.center.service.messageframe.service.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.WechatForNoticeConfig;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author songyuntong1
 * @date 2022-09-15 21:12
 */
public class WechatNoticeSelectServiceImplTest {
    public static void main(String[] args) {
    }


    @Test
    public void getConfig() {
        HashMap<String, List<WechatForNoticeConfig>> map = new HashMap<>();
        WechatForNoticeConfig config1 = new WechatForNoticeConfig("wx405077c71110dad9","京东健康JDH",1);
        WechatForNoticeConfig config2 = new WechatForNoticeConfig("wx13ea7f0bc6505ca1","京东健康诊后服务",2);
        ArrayList<WechatForNoticeConfig> configs1 = Lists.newArrayList(config1, config2);

        WechatForNoticeConfig config3 = new WechatForNoticeConfig("wx405077c71110dad9","京东健康JDH",2);
        WechatForNoticeConfig config4 = new WechatForNoticeConfig("wx13ea7f0bc6505ca1","京东健康诊后服务",1);
        ArrayList<WechatForNoticeConfig> configs2 = Lists.newArrayList(config3, config4);

        map.put("default",configs1);
        map.put("oldFirst",configs2);
        System.out.println(JsonUtil.toJSONString(map));


    }
}
