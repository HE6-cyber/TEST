package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author houkaifan.1
 * @description: 护士上门猜你想问缓存写入
 * @date 2025/09/18 14:20
 */

public class RobotSetRedisNurseServiceGuessAskVega extends SingletonScript {
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;

    public static Map<String, Map<String, Object>> getresultMapList() {
        Map<String, Map<String, Object>> resultMap = new LinkedHashMap<>();
        resultMap.put("12188", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100104064183,10159819068115,10136298718191,10136298718192");
        }});

        resultMap.put("12592", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100104064183,10159819068115,10136298718191,10136298718192");
        }});

        resultMap.put("12593", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100148538820");
        }});

        resultMap.put("13892", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100144271610");
        }});

        resultMap.put("23043", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙吸痰吗？");
            put("guessTraceAsk", "有护士上门帮忙吸痰吗？");
            put("serviceSkuIds", "10057165211248,10062658086524");
        }});
        resultMap.put("12187", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100151370888,100144271632,100144621250");
        }});

        resultMap.put("12189", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100120410798");
        }});

        resultMap.put("12587", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100024739212,100025555350,100029918656");
        }});

        resultMap.put("12590", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100164437414");
        }});

        resultMap.put("28686", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100101318413,100101319189,100101319205");
        }});

        resultMap.put("1510", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士可以上门帮忙做康复吗？");
            put("guessTraceAsk", "有护士可以上门帮忙做康复吗？");
            put("serviceSkuIds", "100171273717,100221248058");
        }});

        resultMap.put("12591", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100190897664");
        }});

        resultMap.put("22237", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100166146075");
        }});

        resultMap.put("22238", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100166146075");
        }});
        resultMap.put("31378", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100192251370,100151947339,100194250569");
        }});

        resultMap.put("12594", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100157211343,100249904440,100217882024");
        }});

        resultMap.put("1508", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "有护士上门帮忙做肩颈康复吗？");
            put("serviceSkuIds", "100221248040");
        }});

        resultMap.put("9241", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "有护士上门帮忙做肩颈康复吗？");
            put("serviceSkuIds", "100221248040");
        }});

        resultMap.put("12595", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做康复吗？");
            put("guessTraceAsk", "有护士上门帮忙做康复吗？");
            put("serviceSkuIds", "100171273717,100221248058");
        }});

        resultMap.put("12596", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做康复吗？");
            put("guessTraceAsk", "有护士上门帮忙做康复吗？");
            put("serviceSkuIds", "100171273717,100221248058");
        }});

        resultMap.put("13044", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做康复吗？");
            put("guessTraceAsk", "有护士上门帮忙做康复吗？");
            put("serviceSkuIds", "100171273717,100221248058");
        }});

        resultMap.put("14223", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做卧床护理吗？");
            put("guessTraceAsk", "有护士上门帮忙做卧床护理吗？");
            put("serviceSkuIds", "10145535221724,10145535221723,10145535221722,10147341178564,10145535221724,10151635006918");
        }});

        resultMap.put("21452", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙处理压疮吗？");
            put("guessTraceAsk", "有护士上门帮忙处理压疮吗？");
            put("serviceSkuIds", "10057173115792,10154352112005");
        }});

        resultMap.put("23125", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做卧床护理吗？");
            put("guessTraceAsk", "有护士上门帮忙做卧床护理吗？");
            put("serviceSkuIds", "10145535221724,10145535221723,10145535221722,10147341178564,10145535221724,10151635006918");
        }});

        resultMap.put("9247", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做卧床护理吗？");
            put("guessTraceAsk", "有护士上门帮忙做卧床护理吗？");
            put("serviceSkuIds", "10145535221724,10145535221723,10145535221722,10147341178564,10145535221724,10151635006918");
        }});

        resultMap.put("12601", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做卧床护理吗？");
            put("guessTraceAsk", "有护士上门帮忙做卧床护理吗？");
            put("serviceSkuIds", "10145535221724,10145535221723,10145535221722,10147341178564,10145535221724,10151635006918");
        }});

        resultMap.put("31362", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙做卧床护理吗？");
            put("guessTraceAsk", "有护士上门帮忙做卧床护理吗？");
            put("serviceSkuIds", "10145535221724,10145535221723,10145535221722,10147341178564,10145535221724,10151635006918");
        }});

        resultMap.put("21482", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100116296166,100120410824,10054818168414");
        }});

        resultMap.put("12603", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100120410792,100200956840,100200956862,100120410834,100200956848,100200956866,100157749911,100200956884,100167311531,100149564620,100123502241,100116297202,100200956868,100116297166,100157749907");
        }});

        resultMap.put("23042", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙操作吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙操作吗？");
            put("serviceSkuIds", "100120410792,100200956840,100200956862,100120410834,100200956848,100200956866,100157749911,100200956884,100167311531,100149564620,100123502241,100116297202,100200956868,100116297166,100157749907");
        }});

        resultMap.put("42345", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙更换吗？");
            put("guessTraceAsk", "不会用，有护士上门帮忙更换吗？");
            put("serviceSkuIds", "100120410794,100116297172,100150558060,100120410838,100101318461,100162216158,100120410842,100101319193,100104064171,100116296046,100123430830");
        }});

        resultMap.put("31842", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙换药吗？");
            put("guessTraceAsk", "有护士上门帮忙换药吗？");
            put("serviceSkuIds", "10136155008132,10136155008133,10136155008134");
        }});

        resultMap.put("39180", new LinkedHashMap<String, Object>() {{
            put("guessAsk", "有护士上门帮忙护理口腔吗？");
            put("guessTraceAsk", "有护士上门帮忙护理口腔吗？");
            put("serviceSkuIds", "100101319191,100120410828");
        }});
        return resultMap;
    }

    @Override
    public Object run(Binding binding) {
        Map<String, Map<String, Object>> resultMapList = getresultMapList();

        for (Map.Entry<String, Map<String, Object>> entry : resultMapList.entrySet()) {
            String cid = entry.getKey();
            Map<String, Object> valueMap = entry.getValue();
            // 构造Redis的key（假设你的key生成工具如下）
            String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(168L, cid, (String) valueMap.get("guessAsk"));
            String redisKey1 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(168L, cid);
            String redisKey2 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(168L, cid, (String) valueMap.get("guessTraceAsk"));
            // 序列化为字符串
            String valueStr = JSONObject.toJSONString(valueMap);

            final JSONObject configContent = JSON.parseObject(valueStr, JSONObject.class);

            final String serviceSkuIds = configContent.getString("serviceSkuIds");

            logger.info("RobotSetRedisNurseServiceGuessAskVega -> run | serviceSkuIds={}", serviceSkuIds);
            final String guessTraceAsk = configContent.getString("guessTraceAsk");
            logger.info("RobotSetRedisNurseServiceGuessAskVega -> run | guessTraceAsk={}", guessTraceAsk);

//            // 存入Redis
            boolean set = jimRedisAiRobotService.set(redisKey, valueStr);
            boolean set1 = jimRedisAiRobotService.set(redisKey1, valueStr);
            boolean set2 = jimRedisAiRobotService.set(redisKey2, valueStr);
            logger.info("RobotSetRedisNurseServiceGuessAskVega -> run | 是否存入Redis{}: key=:{}，value={}", set, redisKey, valueStr);
            logger.info("RobotSetRedisNurseServiceGuessAskVega -> run | 是否存入Redis1{}: key1=:{}，value={}", set1, redisKey1, valueStr);

        }
        return null;
    }
}
