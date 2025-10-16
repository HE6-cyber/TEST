package com.jd.newnethp.diag.front.center.service.script.prediag;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @className: FrontFassDrugImageOcrAi
 * @description: 药品图片的ocr识别
 * @author: guoyi11
 * @date: 2023/10/12
 **/
public class FrontFassDrugImageOcrAiScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDrugImageOcrAi->run->binding={}", JSONObject.toJSONString(binding));
        //check
        if (null == binding) {
            logger.info("FrontFassDrugImageOcrAi->run param error");
            return null;
        }
        Map<String,Object> retmap = new HashMap<>();
        boolean openFlag = duccUtil.getBooleanConfig(DuccResource.YUN_YING_CONFIG, "pre_diag_image_ocr_flag", false);
        retmap.put("openFlag", openFlag);

        if (null == binding.getVariable("imageUrl")) {
            //前端需要在传图之前获取ocr开关，控制前端图片识别中逻辑
            return retmap;
        }

        String imageUrl = (String) binding.getVariable("imageUrl");

        // 调用AI
        Object jsonObject =  drugImageOcrAiQuery(imageUrl);



        //开关，产品需要前台控制是否返回结果，不返回识别结果，为了对比ai识别的准确率
        if (!openFlag) {
            return retmap;
        }
        //Json
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String, Object> drugInfo = objectMapper.readValue(jsonObject.toString(), Map.class);
            //返参
            if (null != jsonObject) {
                retmap.put("drugInfo", drugInfo);
                retmap.put("mapFlag", true);
            }
        } catch (IOException e) {
            logger.warn("FrontFassDrugImageOcrAi->run->error", e);
        }
        logger.info("FrontFassDrugImageOcrAi->run->result={}", JSONObject.toJSONString(retmap));
        return retmap;
    }

    /**
     * 药品orc 识别结果
     * @param imageUrl
     * @return
     */
    private Object  drugImageOcrAiQuery(String imageUrl) {
        JSONObject param = new JSONObject();
        JSONObject body = new JSONObject();
        body.put("imageUrl",imageUrl);

        param.put("chainName","medimg.structure");
        param.put("scene","medicalInfo");
        param.put("body", body);

        Object object = algorithmServiceRpc.inferByJsonStringT(param.toJSONString());
        if (null == object) {
            return null;
        }
        return JSONObject.toJSON(object);
    }

//    {
//        "code": 0,  // 0/1分别表示算法执行成功/失败
//            "data": {
//        "type": 4,  // 0/1/2/3/4分别代表其他/检验单/病历/处方笺/药盒
//                "parseResults": {
//            "rxSkus": [
//            {
//                "drugCommonName": "甲硝唑片"
//            }
//      ]
//        }
//    }
//    }
}
