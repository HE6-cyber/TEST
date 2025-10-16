package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lijinzhao6
 * @description: 看病买药开屏常驻功能脚本
 * @date 2024/11/25 14:55
 */
public class FrontFassRobotKBMYFunctionsVega extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotKBMYFunctionsVega -> run | binding:{}", JSON.toJSONString(binding));

        Map<String, Object> map = new HashMap<>();
//
//        map.put("headImg", "https://img12.360buyimg.com/imagetools/jfs/t1/185935/10/50547/54155/67442b35F3aa58512/bc3cf991b87fbe77.png");
//        map.put("welcomeText", "嗨~您有任何疾病、用药、营养补充相关问题，都可以问我！");
//
//        List<JSONObject> functions = new ArrayList<>();
//        map.put("functions", functions);
//
//        //症状
//        JSONObject symptom = new JSONObject();
//        symptom.put("id", 1);
//        symptom.put("name", "查症状");
//        symptom.put("desc", "难受怎么办");
//        symptom.put("icon", "https://img11.360buyimg.com/imagetools/jfs/t1/176548/30/51352/3432/674420e1F8cb7b62e/c44ec0fe61d80592.png");
//        symptom.put("event", "click");
//        symptom.put("type", "script");
//        symptom.put("scriptName", "SymptomSelfExamination");
//        functions.add(symptom);
//
//        //药品
//        JSONObject medicine = new JSONObject();
//        medicine.put("id", 2);
//        medicine.put("name", "问药品");
//        medicine.put("desc", "药品怎么吃");
//        medicine.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/240209/1/20390/3134/674420e0F5480226a/92ba097b0aefb317.png");
//        medicine.put("event", "click");
//        medicine.put("type", "script");
//        medicine.put("scriptName", "RobotAskMedicineVega");
//        functions.add(medicine);
//
//        //中医
//        JSONObject chineseMedicine = new JSONObject();
//        chineseMedicine.put("id", 3);
//        chineseMedicine.put("name", "中医养生");
//        chineseMedicine.put("desc", "科学调理");
//        chineseMedicine.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/177441/3/48913/3251/674420e1F02a8afa0/09664d29851ef527.png");
//        chineseMedicine.put("event", "click");
//        chineseMedicine.put("type", "script");
//        chineseMedicine.put("scriptName", "RobotChineseMedicineVega");
//        functions.add(chineseMedicine);
//
//        //送礼助手
//        JSONObject recommendGift = new JSONObject();
//        recommendGift.put("id", 4);
//        recommendGift.put("name", "送礼推荐");
//        recommendGift.put("desc", "挑健康好物");
//        recommendGift.put("icon", "https://img12.360buyimg.com/imagetools/jfs/t1/185616/25/53503/3274/674420e0F70154f17/67da8d455067de7f.png");
//        recommendGift.put("event", "click");
//        recommendGift.put("type", "text");
//        functions.add(recommendGift);


        return map;
    }
}
