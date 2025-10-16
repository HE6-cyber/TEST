package com.jd.newnethp.diag.front.center.script.screen.sse._169;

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
public class FrontFassRobotKBMYFunctions_169Vega extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotKBMYFunctionsVega -> run | binding:{}", JSON.toJSONString(binding));

        Map<String, Object> map = new HashMap<>();

        map.put("welcomeTextImage", "https://img10.360buyimg.com/imagetools/jfs/t1/278044/8/22748/23827/6800c706F43c04f6e/3ff2e2a1ce37fe2c.png");

        List<JSONObject> functions = new ArrayList<>();
        map.put("functions", functions);

        //药品
        JSONObject medicine = new JSONObject();
        medicine.put("id", 1);
        medicine.put("name", "查药品");
        medicine.put("desc", "药品怎么吃");
        medicine.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/240209/1/20390/3134/674420e0F5480226a/92ba097b0aefb317.png");
        medicine.put("event", "click");
        medicine.put("type", "script");
        medicine.put("scriptName", "RobotAskMedicineVega");
        functions.add(medicine);


        //症状
        JSONObject symptom = new JSONObject();
        symptom.put("id", 2);
        symptom.put("name", "问症状");
        symptom.put("desc", "难受怎么办");
        symptom.put("icon", "https://img11.360buyimg.com/imagetools/jfs/t1/176548/30/51352/3432/674420e1F8cb7b62e/c44ec0fe61d80592.png");
        symptom.put("event", "click");
        symptom.put("type", "script");
        symptom.put("scriptName", "SymptomSelfExamination");
        functions.add(symptom);

        //选保健品
        JSONObject healthProducts = new JSONObject();
        healthProducts.put("id", 3);
        healthProducts.put("name", "选保健品");
        healthProducts.put("desc", "挑健康好物");
        healthProducts.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/177441/3/48913/3251/674420e1F02a8afa0/09664d29851ef527.png");
        healthProducts.put("event", "click");
        healthProducts.put("type", "script");
        healthProducts.put("scriptName", "RobotAskHealthProducts_169Vega");
        functions.add(healthProducts);


        //找医生
        JSONObject chineseMedicine = new JSONObject();
        chineseMedicine.put("id", 4);
        chineseMedicine.put("name", "找医生");
        chineseMedicine.put("desc", "");
        chineseMedicine.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/270939/10/23082/7078/6800c66fF97eeb940/be675f0141d799cc.png");
        chineseMedicine.put("event", "click");
        chineseMedicine.put("type", "script");
        chineseMedicine.put("scriptName", "RobotLookingForDoctor_169Vega");
        functions.add(chineseMedicine);


        return map;
    }
}
