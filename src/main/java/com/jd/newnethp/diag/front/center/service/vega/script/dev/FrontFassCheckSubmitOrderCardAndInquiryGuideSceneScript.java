package com.jd.newnethp.diag.front.center.service.vega.script.dev;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 检查提单卡和inquiryGuideScene
 *
 * @author zhangyafeng1
 * @date 2024-12-09 14:00
 */
public class FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript->run->binding:{}", JsonUtil.toJSONString(binding.getVariables()));
        String type  = (String) binding.getVariable("type");
        logger.info("FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript->run->type:{}", type);
        // 提单卡片每张卡拓展字段为空的卡片
        if("everyCardExtendsEmpty".equals(type)){
            return cardExtendsEmpty();
        }
        // 提单卡片拓展字段为空的卡片
        if("cardExtendsEmpty".equals(type)){
            List cardList = new ArrayList<>();
            String duccKey = "submit_order_card_info_";
            for (Integer i = 1; i <= 217; i++) {
                String key = duccKey + i;
                String value = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, key);

                if (StringUtil.isNotBlank(value)) {
                    JSONObject jsonObject = JSONObject.parseObject(value);
                    Map cardExtend = jsonObject.getJSONObject("cardExtendInfo");
                    if(MapUtils.isEmpty(cardExtend)){
                        cardList.add(i.toString());
                    }
                }
            }
            Map map = new HashMap();
            map.put("cardList",cardList);
            return map;
        }

        if ("findGongLiInCard".equals(type)){
            Set<String> cardList = new HashSet<>();
            Map<String, String> cardConfigMap = duccUtil.getFixConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, "submit_order_card_info_");
            if (MapUtils.isNotEmpty(cardConfigMap)) {
                Iterator<Map.Entry<String, String>> iterator = cardConfigMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, String> next = iterator.next();
                    String key = next.getKey();
                    String value = next.getValue();

                    logger.info("FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript->run->value:{}", value);
                    JSONObject cardJson = JsonUtil.parseObject(value);
                    JSONArray array = cardJson.getJSONArray("cardList");
                    for (int i = 0; i < array.size(); i++) {
                        JSONObject cardItemJson = array.getJSONObject(i);
                        if (cardItemJson.toJSONString().contains("公立")) {
                            String[] split = key.replaceAll("submit_order_card_info_", "").split("_");
                            if (Objects.nonNull(split) && split.length > 0 && StringUtil.isNotBlank(split[0])) {
                                cardList.add(split[0]);
                            }
                        }
                    }
                }
                return getInquiryGuideSceneByCardScene(cardList);
            }
        }

        try {
            Set<String> cardList = (Set<String>) binding.getVariable("cardList");
            if (CollectionUtil.isEmpty(cardList)) {
                Map<String, String> cardConfigMap = duccUtil.getFixConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, "submit_order_card_info_");
                if (MapUtils.isNotEmpty(cardConfigMap)) {
                    Iterator<Map.Entry<String, String>> iterator = cardConfigMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, String> next = iterator.next();
                        String key = next.getKey();
                        String[] split = key.replaceAll("submit_order_card_info_", "").split("_");
                        if (Objects.nonNull(split) && split.length > 0 && StringUtil.isNotBlank(split[0])) {
                            cardList.add(split[0]);
                        }
                    }
                }
            }
            // 查和plus有关的提单卡的预问诊场景值
            Boolean getPlusInquiryGuideScene = (Boolean) binding.getVariable("getPlusInquiryGuideScene");
            if (Objects.nonNull(getPlusInquiryGuideScene) && getPlusInquiryGuideScene) {
                // 重置，保持cardLise没东西
                cardList = new HashSet<>();
                Map<String, String> cardConfigMap = duccUtil.getFixConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, "submit_order_card_info_");
                if (MapUtils.isNotEmpty(cardConfigMap)) {
                    Iterator<Map.Entry<String, String>> iterator = cardConfigMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, String> next = iterator.next();
                        String key = next.getKey();
                        String[] split = key.replaceAll("submit_order_card_info_", "").split("_");
                        String value = next.getValue();
                        if (StringUtil.isNotBlank(value) && value.toLowerCase().contains("plus")) {
                            if (Objects.nonNull(split) && split.length > 0 && StringUtil.isNotBlank(split[0])) {
                                cardList.add(split[0]);
                            }
                        }
                    }
                }
            }

            // suportPlusUpgradeService
            // 查和plus有关的提单卡的预问诊场景值
            Boolean getSuportPlusUpgradeServiceInquiryGuideScene = (Boolean) binding.getVariable("getSuportPlusUpgradeServiceInquiryGuideScene");
            if (Objects.nonNull(getSuportPlusUpgradeServiceInquiryGuideScene) && getSuportPlusUpgradeServiceInquiryGuideScene) {
                // 重置，保持cardLise没东西
                cardList = new HashSet<>();
                Map<String, String> cardConfigMap = duccUtil.getFixConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, "submit_order_card_info_");
                if (MapUtils.isNotEmpty(cardConfigMap)) {
                    Iterator<Map.Entry<String, String>> iterator = cardConfigMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, String> next = iterator.next();
                        String key = next.getKey();
                        String[] split = key.replaceAll("submit_order_card_info_", "").split("_");
                        String value = next.getValue();
                        if (StringUtil.isNotBlank(value) && value.toLowerCase().contains("suportplusupgradeservice")) {
                            if (Objects.nonNull(split) && split.length > 0 && StringUtil.isNotBlank(split[0])) {
                                cardList.add(split[0]);
                            }
                        }
                    }
                }
            }



            return getInquiryGuideSceneByCardScene(cardList);
        } catch (Exception e) {
            logger.error("FrontFassCheckSubmitOrderCardAndInquiryGuideSceneScript->run->业务异常");
            Map map = new HashMap();
            map.put("key", "发生错误");
            try {
                map.put("ip", IpUtil.getInet4Address());
            } catch (Exception e1) {

            }
            map.put("traceId", MDC.get(SystemConstant.NHP_TRACE_LOGID));
            return map;
        }
    }
    private Map cardExtendsEmpty(){
        String duccKey = "submit_order_card_info_";
        List<Map> mapArrayList = new ArrayList<>();
        for (Integer i = 1; i <= 217; i++) {
            String key = duccKey + i;
            String value = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, key);
            if (StringUtil.isNotBlank(value)) {
                JSONObject jsonObject = JSONObject.parseObject(value);
                JSONArray cardExtend = jsonObject.getJSONArray("cardList");
                Map map = new HashMap();
                List list = new ArrayList();
                for (Object object : cardExtend) {
                    Map objMap = (Map) object;
                    String obj = object.toString();
                    String cardId = (String) objMap.get("cardId");
                    if(!obj.contains("extendsInfo")){
                        list.add(cardId);
                    }
                }
                if(CollectionUtil.isNotEmpty(list)){
                    map.put("scene",i);
                    map.put("cardList",list);
                    mapArrayList.add(map);
                }
            }
        }
        Map resultMap = new HashMap();
        resultMap.put("result",mapArrayList);
        resultMap.put("count",mapArrayList.size());
        return resultMap;
    }

    /**
     * 根据入参的提单卡片scene，找到引用这些卡片的预问诊场景值
     *
     * @param cardList
     * @return
     */
    private Map getInquiryGuideSceneByCardScene(Set<String> cardList) {
        Map<String, List<String>> map = new HashMap<>();
        // 大盘预问诊配置
        Map<String, String> defaultConfigMap = duccUtil.getFixConfig(DuccResource.CORE_SYSTEM, "pre_diag_guide_scene_config_defaultProDiagGuide");
        // 其他预问诊配置
        Map<String, String> otherConfigMap = duccUtil.getFixConfig(DuccResource.CORE_SYSTEM, "pre_diag_guide_scene_config_inquiryGuideScene");

        Map<String, Set<String>> cardMappingMap = new HashMap<>();
        // 提单卡灰度配置，从灰度配置中，解析出灰度关系
        String grayConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "business_grayscale_config", "");
        if (StringUtil.isNotBlank(grayConfig)) {
            JSONObject jsonObject = JsonUtil.parseObject(grayConfig);
            if (jsonObject.containsKey("submitCard")) {
                JSONObject submitCardJson = jsonObject.getJSONObject("submitCard");
                Iterator<Map.Entry<String, Object>> iterator = submitCardJson.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, Object> next = iterator.next();
                    String key = next.getKey();
                    Object value = next.getValue();
                    JSONObject valueJson = JsonUtil.parseObject(String.valueOf(value));
                    if (valueJson.containsKey("mapping")) {
                        JSONObject mappingJson = valueJson.getJSONObject("mapping");
                        Iterator<Map.Entry<String, Object>> iterator1 = mappingJson.entrySet().iterator();
                        while (iterator1.hasNext()) {
                            String value1 = (String) iterator1.next().getValue();
                            Set<String> strings = cardMappingMap.get(key);
                            if (strings == null) {
                                strings = new HashSet<>();
                                cardMappingMap.put(key, strings);
                            }
                            strings.add(value1);
                        }
                    }
                }
            }
        }
        // 处理大盘预问诊，看看目标卡片scene是否被大盘预问诊引用
        if (MapUtils.isNotEmpty(defaultConfigMap)) {
            Iterator<Map.Entry<String, String>> iterator = defaultConfigMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, String> next = iterator.next();
                String value = next.getValue();
                if (StringUtil.isBlank(value)) {
                    continue;
                }
                String key = next.getKey();
                String inquiryGuideScene = key.replaceAll("pre_diag_guide_scene_config_", "");
                checkNew(value, map, cardList, inquiryGuideScene, cardMappingMap);
            }
        }
        // 处理非大盘预问诊，看看目标卡片scene被哪些预问诊场景引用
        if (MapUtils.isNotEmpty(otherConfigMap)) {
            Iterator<Map.Entry<String, String>> iterator = otherConfigMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, String> next = iterator.next();
                String value = next.getValue();
                if (StringUtil.isBlank(value)) {
                    continue;
                }
                String key = next.getKey();
                String inquiryGuideScene = key.replaceAll("pre_diag_guide_scene_config_", "");
                checkNew(value, map, cardList, inquiryGuideScene, cardMappingMap);
            }
        }

        return map;
    }

    private void checkNew(String inquiryConfigStr, Map<String, List<String>> map, Set<String> cardList, String inquiryGuideScene, Map<String, Set<String>> cardMappingMap) {
        JSONObject jsonObject = JsonUtil.parseObject(inquiryConfigStr);
        if (Objects.nonNull(jsonObject) && jsonObject.containsKey("abilityCompoments")) {
            JSONArray abilityComponentArray = jsonObject.getJSONArray("abilityCompoments");
            if (Objects.nonNull(abilityComponentArray) && abilityComponentArray.size() > 0) {
                for (int i1 = 0; i1 < abilityComponentArray.size(); i1++) {
                    JSONObject abilityComponentJson = abilityComponentArray.getJSONObject(i1);
                    if (Objects.nonNull(abilityComponentJson) && abilityComponentJson.containsKey("ability")) {
                        JSONObject abilityJson = abilityComponentJson.getJSONObject("ability");
                        if (Objects.nonNull(abilityJson) && abilityJson.containsKey("cardBusinessScene")) {
                            Integer cardBusinessScene = abilityJson.getInteger("cardBusinessScene");
                            String cardBusinessSceneStr = String.valueOf(cardBusinessScene);
                            if (cardList.contains(cardBusinessSceneStr)) {
                                Set<String> mappedCardBusinessSceneSet = cardMappingMap.get(cardBusinessSceneStr);
                                Set<String> cardSet = new HashSet<>();
                                cardSet.add(String.valueOf(cardBusinessSceneStr));

                                if (CollectionUtil.isNotEmpty(mappedCardBusinessSceneSet)) {
                                    cardSet.addAll(mappedCardBusinessSceneSet);
                                }

                                for (String scene : cardSet) {
                                    List<String> inquiryGuideSceneList = map.get(scene);
                                    if (inquiryGuideSceneList == null) {
                                        inquiryGuideSceneList = new ArrayList<>();
                                        map.put(scene, inquiryGuideSceneList);
                                    }
                                    inquiryGuideSceneList.add(inquiryGuideScene);

                                }
                            }
                        }
                    }
                }
            }
        }

    }
}
