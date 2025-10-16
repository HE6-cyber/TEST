package com.jd.newnethp.diag.front.center.script.screen.fass;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName FrontFassRobotSearchDiseaseDimensionProductVega
 * @Author gaoyanguo3
 * @Description
 * @Date 11:33 2025/8/7
 **/
public class FrontFassRobotSearchDiseaseDimensionProductVega extends SingletonScript {

    @Autowired
    private VegaService  vegaService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotSearchDiseaseDimensionProductVega.binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        try {
            Object pinObj = binding.getVariable("pin");
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            Long  screenItemId = (Long) binding.getVariable("screenItemId");
            if (Objects.isNull(pinObj) || Objects.isNull(screenRecordIdObj) ||Objects.isNull(screenItemId)) {
                logger.error("FrontFassRobotSearchDiseaseDimensionProductVega pin或者screenRecordId后者screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Map<String,Object>  reqParam =new HashMap<>();
            if (!binding.hasVariable("paramReq")){
                return result;
            }
            reqParam = (Map<String, Object>) binding.getVariable("paramReq");
            Object diseaseGoodsData = reqParam.get("diseaseGoodsData");
            String id  = (String) reqParam.get("id");
            String userPin = (String) pinObj;
            String tabCode = "drug";
            if(reqParam.containsKey("tabCode")) {
                tabCode = (String) reqParam.get("tabCode");
            }

            List<Map<String,Object>> filterReq = new ArrayList<>();
            if (binding.hasVariable("filterInfoReq")){
                filterReq = (List<Map<String, Object>>) binding.getVariable("filterInfoReq");
            }

            Map<String,Object>  faasMap =new HashMap<>();
            faasMap.put("userPin",userPin);
            faasMap.put("screenRecordId",screenRecordIdObj);
            faasMap.put("screenItemId",screenItemId);
            faasMap.put("diseaseGoodsData",diseaseGoodsData);
            faasMap.put("tabCode",tabCode);
            faasMap.put("id",id);
            faasMap.put("sortFilterReqList",filterReq);

            Object obj= vegaService.executeScript("RobotBuildDiseaseDimensionProductCardAttachment", faasMap);
            if (Objects.isNull(obj)){
                logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run obj is null");
                return  result;
            }
            JSONObject jsonObject = (JSONObject) obj;
            JSONObject data = jsonObject.getJSONObject("data");
            if (Objects.isNull(data)){
                logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run data is null");
                return  result;
            }
            result.put("attachment",jsonObject);
        }catch (Throwable ex){
            logger.error("FrontFassRobotSearchDiseaseDimensionProductVega.run error",ex);
        }
        return result;
    }
}
