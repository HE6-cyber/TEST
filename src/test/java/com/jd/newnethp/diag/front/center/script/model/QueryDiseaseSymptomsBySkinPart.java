package com.jd.newnethp.diag.front.center.script.model;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 根据人体部位获取症状
 */
public class QueryDiseaseSymptomsBySkinPart extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 身体部位对应的症状
     */
    private static Map<String,List<String>> skinPartSymptomsMap = new HashMap<>();



    @Override
    public Object run(Binding binding) {

        logger.info("QueryDiseaseSymptomsBySkinPart script binging={}", JsonUtil.toJSONString(binding));
        String skinPart = (String) binding.getVariable("skinPart");


        List<String> diseases;
        if (StringUtil.isBlank(skinPart)){
            diseases = skinPartSymptomsMap.get("全身");
        } else {
            diseases = skinPartSymptomsMap.get(skinPart);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("diseases",diseases);
        logger.info("QueryDiseaseSymptomsBySkinPart script result:{}", JsonUtil.toJSONString(result));

        return result;


    }

    static {
        //头部
        List<String> head = Arrays.asList("头皮屑", "脸色发黄头发油腻", "头皮瘙痒", "面部色斑", "面部皮肤过敏", "脱发", "头痛", "头晕", "白头发");
        //眼耳口鼻
        List<String> ent = Arrays.asList("牙痛", "口臭", "耳鸣", "鼻出血", "口腔溃疡", "龋齿", "鼻塞", "口干", "眼皮跳动", "口苦", "流鼻涕", "打鼾");
        //肩部
        List<String> shoulder = Arrays.asList("肩痛","颈肩部酸痛","左肩酸痛","右肩疼痛","肩背部酸痛","右肩痛","颈肩痛","肩背部麻木");
        //颈部
        List<String> neck = Arrays.asList("咽痛","甲状腺结节","咽痒","颈部疼痛","喉异物","声音嘶哑","颈部肿块","颈动脉斑块","咽部异物感");
        //胸部
        List<String> chest = Arrays.asList("咳嗽","胸痛","肺结节","胸闷","小儿咳嗽","咳痰","心痛","心跳过速","呼吸困难");
        //腹部
        List<String> abdomen = Arrays.asList("腹痛","恶心","呕吐","胃痛","腹胀","幽门螺旋杆菌感染","胃部不适","腹部隐痛","胃胀","肠鸣","消化不良");
        //背部
        List<String> back = Arrays.asList("背痛","脊柱侧弯","驼背","腰酸背痛","背部瘙痒","肩胛部疼痛","脊柱痛","肩背部酸痛","腰背痛","左背痛");
        //双上肢
        List<String> limbs = Arrays.asList("手部脱皮","手抖","指甲异常","手部疼痛","手汗","手脚发冷","胳膊疼痛","手指麻木","手掌麻木");
        //腰部
        List<String> waist = Arrays.asList("腰痛","腰部活动受限","腰酸","腰部酸痛","腰扭伤","腰酸背痛","腰椎疼痛","腰腿痛","腰部隐痛");
        //臀部
        List<String> buttock = Arrays.asList("臀部疼痛","骶尾部痛","臀红","臀部瘙痒","臀部肿块","腰骶部疼痛","臀部下垂","关节痛","腰骶酸痛");
        //排泄部
        List<String> excretory = Arrays.asList("腹泻","便秘","便血","放屁增多","尿频","泡沫尿","尿黄","黑便","多尿","血尿");
        //男生殖器
        List<String> genitals_man = Arrays.asList("早泄","阳痿","勃起硬度不够","遗精","精液发黄","阴囊潮湿","包皮过长","射精过快","阴茎疼痛","阴囊瘙痒");
        //女生殖器
        List<String> genitals_woman = Arrays.asList("月经错后","白带呈褐色","月经量少","月经不调","阴道出血","白带粘稠","白带色黄","白带异常","外阴瘙痒");

        //皮肤
        List<String> skin = Arrays.asList("皮肤痘痘","皮肤病变","皮肤痘痘印","皮肤粉刺","皮肤瘢痕","皮肤脱皮","皮肤小丘疹","皮肤黄疸","皮肤红斑");
        //全身
        List<String> body = Arrays.asList("皮肤性瘙痒","发热","全身疼痛","全身肥胖","失眠","全身出汗","高血糖","全身偏瘦","高尿酸");
        skinPartSymptomsMap.put("头部",head);
        skinPartSymptomsMap.put("眼耳口鼻",ent);
        skinPartSymptomsMap.put("肩部",shoulder);
        skinPartSymptomsMap.put("颈部",neck);
        skinPartSymptomsMap.put("胸部",chest);
        skinPartSymptomsMap.put("腹部",abdomen);
        skinPartSymptomsMap.put("背部",back);
        skinPartSymptomsMap.put("双上肢",limbs);
        skinPartSymptomsMap.put("腰部",waist);
        skinPartSymptomsMap.put("臀部",buttock);
        skinPartSymptomsMap.put("排泄部",excretory);
        skinPartSymptomsMap.put("男生殖器",genitals_man);
        skinPartSymptomsMap.put("女生殖器",genitals_woman);

        skinPartSymptomsMap.put("皮肤",skin);
        skinPartSymptomsMap.put("全身",body);
        skinPartSymptomsMap.put("BodyMesh",body);


    }


}
