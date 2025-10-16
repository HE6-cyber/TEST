package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * @author houkaifan.1
 * @description: 小微HowSelect缓存写入
 * @date 2025/09/18 11:32
 */

public class RobotSetRedisXiaoWeiHowSelect extends SingletonScript {

    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;

    public static Map<String, Map<String, Object>> getSkuMapList() {
        Map<String, Map<String, Object>> skuMapList = new LinkedHashMap<>();

//        // 呼吸机（版本1）
//        Map<String, Object> map1 = new LinkedHashMap<>();
//        map1.put("skuKeyword", "呼吸机");
//        map1.put("people", "老年人,中年人,儿童,呼吸障碍人士");
//        map1.put("options", "[{\"values\":[\"无要求\",\"500元以下\",\"500-1000元\",\"1000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"无要求\",\"骨骼健康\",\"心血管\",\"胃肠调理\",\"提升记忆\",\"安神助眠\",\"焕颜抗衰\"],\"title\":\"核心需求\",\"type\":1}]");
//        skuMapList.put("呼吸机1", map1);


// 呼吸机
        Map<String, Object> map1 = new LinkedHashMap<>();
        map1.put("skuKeyword", "呼吸机");
        map1.put("people", new String[]{"老年人", "中年人", "儿童"});
        map1.put("options", "[{\"values\":[\"轻度OSA\",\"中重度OSA\",\"慢阻肺\",\"肥胖通气综合征\"],\"title\":\"病症\",\"type\":1},{\"values\":[\"2000-3000元\",\"3000-4000元\",\"4000-5000元\",\"5000-6000元\",\"6000元以上\"],\"title\":\"预算区间\",\"type\":1}]");
        skuMapList.put("呼吸机", map1);

// 制氧机
        Map<String, Object> map2 = new LinkedHashMap<>();
        map2.put("skuKeyword", "制氧机");
        map2.put("people", new String[]{"孕妇", "职场人", "旅游人群", "宠物"});
        map2.put("options", "[{\"values\":[\"慢阻肺\",\"肺炎\",\"哮喘\",\"肺结节\"],\"title\":\"病症\",\"type\":1},{\"values\":[\"0-300元\",\"300-1000元\",\"1000-2000元\",\"2000-3000元\",\"3000-4000元\",\"4000-10000元\",\"10000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"医用\",\"便携\",\"进口\",\"车载\",\"轻音\",\"保健\"],\"title\":\"制氧机类型\",\"type\":1}]");
        skuMapList.put("制氧机", map2);

// 轮椅
        Map<String, Object> map4 = new LinkedHashMap<>();
        map4.put("skuKeyword", "轮椅");
        map4.put("people", new String[]{"老年人", "中年人", "儿童"});
        map4.put("options", "[{\"values\":[\"500元以内\",\"500-1000元\",\"1000-3000元\",\"3000-5000元\",\"5000-8000元\",\"8000-10000元\",\"10000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"骨折手动款\",\"手动护理款\",\"基础手动款\",\"加大手动款\",\"手动飞机款\",\"电动护理款\",\"基础款电动款\",\"加大电动款\",\"轻便电动款\",\"越野电动款\",\"全自动爬楼款\",\"半自动爬楼款\"],\"title\":\"轮椅类型\",\"type\":1}]");
        skuMapList.put("轮椅", map4);

// 护理床
        Map<String, Object> map5 = new LinkedHashMap<>();
        map5.put("skuKeyword", "护理床");
        map5.put("people", new String[]{"老年人", "中年人"});
        map5.put("options", "[{\"values\":[\"1000-2000元\",\"2000-3000元\",\"3000-5000元\",\"5000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"手动\",\"电动\",\"手电一体\"],\"title\":\"护理床类型\",\"type\":1}]");
        skuMapList.put("护理床", map5);

// 气垫床
        Map<String, Object> map6 = new LinkedHashMap<>();
        map6.put("skuKeyword", "气垫床");
        map6.put("people", new String[]{"老年人", "中年人"});
        map6.put("options", "[{\"values\":[\"1000-2000元\",\"2000-3000元\",\"3000-5000元\",\"5000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"手动\",\"电动\",\"手电一体\"],\"title\":\"护理床类型\",\"type\":1}]");
        skuMapList.put("气垫床", map6);
// 助听器
        Map<String, Object> map7 = new LinkedHashMap<>();
        map7.put("skuKeyword", "助听器");
        map7.put("people", new String[]{"老年人", "中年人"});
        map7.put("options", "[{\"values\":[\"1000元以内\",\"1000-3000元\",\"3000-6000元\",\"6000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"轻度听损\",\"中度听损\",\"重度听损\"],\"title\":\"听损程度\",\"type\":1},{\"values\":[\"耳背式\",\"耳内式\",\"骨传导\"],\"title\":\"助听器类型\",\"type\":1}]");
        skuMapList.put("助听器", map7);

// 血糖仪
        Map<String, Object> map8 = new LinkedHashMap<>();
        map8.put("skuKeyword", "血糖仪");
        map8.put("people", new String[]{"老年人", "中年人", "青年"});
        map8.put("options", "[{\"values\":[\"100元以内\",\"100-300元\",\"300元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"指尖\",\"动态\",\"多功能\"],\"title\":\"血糖仪类型\",\"type\":1},{\"values\":[\"国产\",\"进口\"],\"title\":\"品牌类型\",\"type\":1}]");
        skuMapList.put("血糖仪", map8);

// 血糖试纸
        Map<String, Object> map9 = new LinkedHashMap<>();
        map9.put("skuKeyword", "血糖试纸");
        map9.put("people", new String[]{"老年人", "中年人", "青年"});
        map9.put("options", "[{\"values\":[\"100元以内\",\"100-300元\",\"300元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"指尖\",\"动态\",\"多功能\"],\"title\":\"血糖仪类型\",\"type\":1},{\"values\":[\"国产\",\"进口\"],\"title\":\"品牌类型\",\"type\":1}]");
        skuMapList.put("血糖试纸", map9);

// 盆底肌治疗仪
        Map<String, Object> map10 = new LinkedHashMap<>();
        map10.put("skuKeyword", "盆底肌治疗仪");
        map10.put("people", new String[]{"产后人群", "其他"});
        map10.put("options", "[{\"values\":[\"1000-2000元\",\"2000-3000元\",\"3000-4000元\",\"4000-5000元\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"盆底肌\",\"私密养护\",\"盆底肌+私密养护\",\"腹直肌\",\"腹直肌+盆底肌\"],\"title\":\"护理类型\",\"type\":1},{\"values\":[\"有线\",\"无线\"],\"title\":\"设备类型\",\"type\":1}]");
        skuMapList.put("盆底肌治疗仪", map10);

// 生发仪
        Map<String, Object> map11 = new LinkedHashMap<>();
        map11.put("skuKeyword", "生发仪");
        map11.put("people", new String[]{"老年人", "中年人", "青年"});
        map11.put("options", "[{\"values\":[\"1000-2000元\",\"2000-3000元\",\"3000-4000元\",\"4000-5000元\",\"5000-6000元\",\"6000-7000元\",\"7000元以上\"],\"title\":\"预算区间内\",\"type\":1},{\"values\":[\"80-100灯珠\",\"100-200灯珠\",\"200-300灯珠\",\"300灯珠以上\"],\"title\":\"灯珠数\",\"type\":1},{\"values\":[\"生发头盔\",\"生发帽\",\"生发梳\"],\"title\":\"设备类型\",\"type\":1}]");
        skuMapList.put("生发仪", map11);

// 皮肤治疗仪
        Map<String, Object> map12 = new LinkedHashMap<>();
        map12.put("skuKeyword", "皮肤治疗仪");
        map12.put("people", new String[]{"老年人", "中年人", "儿童"});
        map12.put("options", "[{\"values\":[\"1000-2000元\",\"2000-3000元\",\"3000-4000元\",\"4000-5000元\",\"4000-5000元\",\"5000-6000元\",\"6000-7000元\",\"7000-8000元\",\"8000元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"四肢面部\",\"肢体躯干\"],\"title\":\"治疗面积\",\"type\":1},{\"values\":[\"10-20强度\",\"20-30强度\",\"30-40强度\",\"40-50强度\",\"50以上强度\"],\"title\":\"光照强度\",\"type\":1}]");
        skuMapList.put("皮肤治疗仪", map12);

// 安全套
        Map<String, Object> map13 = new LinkedHashMap<>();
        map13.put("skuKeyword", "安全套");
        map13.put("people", new String[]{"中年人", "青年"});
        map13.put("options", "[{\"values\":[\"50元以下\",\"50-100元\",\"100-200元\",\"200元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"001\",\"003\",\"超薄\",\"基础款\",\"加厚款\"],\"title\":\"厚度\",\"type\":1},{\"values\":[\"持久\",\"润滑\",\"情趣\",\"热感\",\"凉感\"],\"title\":\"类型\",\"type\":1}]");
        skuMapList.put("安全套", map13);

// 避孕套
        Map<String, Object> map14 = new LinkedHashMap<>();
        map14.put("skuKeyword", "避孕套");
        map14.put("people", new String[]{"中年人", "青年"});
        map14.put("options", "[{\"values\":[\"50元以下\",\"50-100元\",\"100-200元\",\"200元以上\"],\"title\":\"预算区间\",\"type\":1},{\"values\":[\"001\",\"003\",\"超薄\",\"基础款\",\"加厚款\"],\"title\":\"厚度\",\"type\":1},{\"values\":[\"持久\",\"润滑\",\"情趣\",\"热感\",\"凉感\"],\"title\":\"类型\",\"type\":1}]");
        skuMapList.put("避孕套", map14);

// 医用面膜
        Map<String, Object> map15 = new LinkedHashMap<>();
        map15.put("skuKeyword", "医用面膜");
        map15.put("people", new String[]{"中年人", "青年"});
        map15.put("options", "[{\"values\":[\"补水保湿\",\"医美修护\",\"过敏泛红\",\"皮炎痤疮\",\"晒后修复\"],\"title\":\"适用场景\",\"type\":1},{\"values\":[\"面膜\",\"喷雾\",\"水乳\",\"面霜\",\"次抛精华\",\"洁面\"],\"title\":\"产品形态\",\"type\":1}]");
        skuMapList.put("医用面膜", map15);


        return skuMapList;
    }

    @Override
    public Object run(Binding binding) {

        Map<String, Map<String, Object>> skuMapList = getSkuMapList();

        for (Map.Entry<String, Map<String, Object>> entry : skuMapList.entrySet()) {
            String skuKeyword = entry.getKey();
            Map<String, Object> valueMap = entry.getValue();

            // 序列化为字符串
            String valueStr = JSONObject.toJSONString(valueMap);

            // 构造Redis的key（假设你的key生成工具如下）
            String redisKey = RobotRedisKeyUtil.getRobotChatbotXiaoWeiHowSelectSkuKeyword(skuKeyword);

            JSONObject jsonObject = JSON.parseObject(valueStr);
            List<String> people = JSON.parseArray(jsonObject.getString("people"), String.class);
            logger.info("RobotSetRedisXiaoWeiHowSelect -> run | people={}", people);
            JSONArray options = jsonObject.getJSONArray("options");
            logger.info("RobotSetRedisXiaoWeiHowSelect -> run | options={}", options);

//            // 存入Redis
            boolean set = jimRedisAiRobotService.set(redisKey, valueStr);

            logger.info("RobotSetRedisXiaoWeiHowSelect -> run | 是否存入Redis{}: key=:{}，value={}", set, redisKey, valueStr);

        }
        return null;
    }

}
