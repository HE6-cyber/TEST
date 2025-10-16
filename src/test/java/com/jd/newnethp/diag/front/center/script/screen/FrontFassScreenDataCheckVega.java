package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname ScreenDataCheckVega
 * @Description 检测工具-检测资料初筛校验脚本
 * 本期支持图片
 * @Date 2023/8/28 6:16 下午
 * @Created by xuheng
 */
public class FrontFassScreenDataCheckVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    private static Map codeMap = new HashMap();
    static {
        codeMap.put("0","初筛通过");
        codeMap.put("1","初筛不通过");

    }
    private static Map errorDescMap = new HashMap();
    static {
        errorDescMap.put("110_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("137_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("129_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("125_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("123_1","您上传的图片未检测到皮肤部位，请重新上传图片");
        errorDescMap.put("128_1","您上传的图片未检测到皮肤部位，请重新上传图片");
        errorDescMap.put("140_1","您上传的图片未检测到皮肤部位，请重新上传图片");
        errorDescMap.put("144_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("147_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("148_1","您上传的图片未识别到药盒，请重新上传图片。");
        errorDescMap.put("159_1","您上传的图片未识别到药盒，请重新上传图片。");

    }
    private static Map isSkinMap = new HashMap();
    static {
        isSkinMap.put("0","皮损");
        isSkinMap.put("1","非皮肤");
        isSkinMap.put("2","正常皮肤");

    }
    private static Map rulesMap = new HashMap();
    static {
        rulesMap.put("0","模糊图像");
        rulesMap.put("1","太远");
        rulesMap.put("2","太近");
        rulesMap.put("3","光照太亮");
        rulesMap.put("4","光照太暗");

    }

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenDataCheckVega-->inter,binding={}",JsonUtil.toJSONString(binding));
        Map<String,Object> map = new HashMap();
        try {
            String pin = null;
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            Long screenRecordId = null;
            if (binding.hasVariable("screenRecordId")){
                screenRecordId = (Long)binding.getVariable("screenRecordId");
            }
            Object imageUrl = null;
            if (binding.hasVariable("imageUrl")){
                imageUrl = binding.getVariable("imageUrl");
            }
            String imgCheck = null;
            if (binding.hasVariable("imgCheck")){
                imgCheck = (String) binding.getVariable("imgCheck");
            }
            if (StringUtil.isBlank(pin) || Objects.isNull(screenRecordId) || Objects.isNull(imageUrl)) {
                logger.error("ScreenDataCheckVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenRecordId);
            screenRecordParam.setUserPin(pin);
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
            if (screenRecord == null){
                return map;
            }

            if (StringUtil.isBlank(imgCheck) || "skin".equals(imgCheck)){
                //图片初筛模式一：皮肤初筛
                checkOne(screenRecord,imageUrl,map);
            }else if ("ocr".equals(imgCheck)){
                //图片初筛模式二：图片类型
                checkTwo(screenRecord,imageUrl,map);
            }
            if ("1".equals(map.get("code"))){
                map.put("errorDesc","您上传的图片未识别到有效信息，请重新上传图片。");
            }
            Object code = errorDescMap.get(screenRecord.getScreenItemId() + "_" + map.get("code"));
            if (Objects.nonNull(code)){
                map.put("errorDesc",code);
            }
        } catch (Exception e) {
            logger.error("FrontFassScreenDataCheckVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSSCREENDATACHECKVEGA_ERROR, String.format("FrontFassScreenDataCheckVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("FrontFassScreenDataCheckVega#run result={}",JsonUtil.toJSONString(map));
        return map;
    }

    private void checkTwo(ScreenRecordDTO screenRecord, Object imageUrl, Map<String, Object> map) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene","info-extract");
        jsonObject.put("chainName","doc.route.v1");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("imgurl", imageUrl);
        jsonObject.put("body",paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        /**
         * {
         *           "chainName": "medical.pillboxclassify",
         *           "body": {
         *             "imgurl": 'https://image.healthjd.com/nethpim/jfs/t1/223485/26/39263/53098/656eee08F4cd31ea0/cd4b45eb862c8d3e.jpg'
         *           },
         *           "scene": "ocr"
         *         }
         */
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        /**
         * {
         *     "code": 0,
         *     "msg": "ok"
         *     "data": {
         *               "class_id": '1'
         *     }
         * }
         */
        logger.info("FrontFassScreenDataCheckVega.checkTwo#run o={}",JsonUtil.toJSONString(o));
        if (Objects.nonNull(o)){
            JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
            Object class_id = jsonObject1.get("class_id");
            if (Objects.nonNull(class_id) && "5".equals(class_id)){
                //只处理药盒 https://joyspace.jd.com/pages/ej4SJFuPuxgC3nDJnvm9
                Map<String,Object> map1 = new HashMap<>();
                map1.put("classId",class_id);
                map.putAll(map1);
                map.put("code","0");
            }
        }
        if (!map.containsKey("code")){
            map.put("code","1");
        }
        map.put("codeDesc",codeMap.get(map.get("code")));
    }

    private void checkOne(ScreenRecordDTO screenRecord, Object imageUrl, Map<String, Object> map) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene","skin");
        jsonObject.put("chainName","disease.check");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("screenRecordId",screenRecord.getScreenRecordId());
        paramsMap.put("imageUrls", Arrays.asList(imageUrl));
        paramsMap.put("version",4);
        paramsMap.put("suitGen", Boolean.FALSE);
        jsonObject.put("body",paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        /**
         * {
         *     "code": 0,  // 0表示初筛通过，1表示不通过
         *     "mainSuits": ["脸上长痘痘"],
         *     "bodyParts": ["脸部"]
         *     "details": [
         *       {
         *         "isSkin": 0,  // 0/1/2分别代表皮损/非皮肤/正常皮肤
         *         "rules": [0, 1, 2, 3, 4],  // 0/1/2/3/4分别代表模糊图像/太远/太近/光照太亮/光照太暗
         *         "bboxes": [[[66, 68], [233, 666]]],  // [[[xmin, ymin], [xmax, ymax]]]
         *         "note": "皮损图像较模糊"  // 初筛结果标题
         *       }
         *     ]
         *   }
         */
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        logger.info("FrontFassScreenDataCheckVega.checkTwo#run o={}",JsonUtil.toJSONString(o));
        if (Objects.nonNull(o)){
            JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
            Object details = jsonObject1.get("details");
            Map<String,Object> map1 = new HashMap<>();
            if (Objects.nonNull(details)){
                List details1 = (List) details;
                for (Object obj : details1) {
                    if (Objects.isNull(obj)){
                        continue;
                    }
                    Map obj1 = (Map) obj;
                    Object isSkin = obj1.get("isSkin");
                    Object o1 = isSkinMap.get(isSkin.toString());
                    //code转描述
                    obj1.put("isSkin",o1);

                    Object rules = obj1.get("rules");
                    List<Object> objects = JsonUtil.parseArray(JsonUtil.toJSONString(rules), Object.class);
                    List rulesDesc = new ArrayList();
                    for (Object object : objects) {
                        Object o3 = rulesMap.get(object.toString());
                        if (Objects.nonNull(o3)){
                            rulesDesc.add(o3);
                        }
                    }
                    //code转描述
                    obj1.put("rules",rulesDesc);
                }

            }
            List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject1.get("mainSuits")), String.class);
            List<String> bodyParts = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject1.get("bodyParts")), String.class);
            List<Map> mapList = JsonUtil.parseArray(JsonUtil.toJSONString(details), Map.class);
            map1.put("mainSuits",stringList);
            map1.put("bodyParts",bodyParts);
            map1.put("details",mapList);
            map.putAll(map1);
            map.put("codeDesc",codeMap.get(jsonObject1.get("code").toString()));
            map.put("code",jsonObject1.get("code"));
        }else {
            map.put("code","1");
            map.put("codeDesc",codeMap.get("1"));
        }
    }

}
