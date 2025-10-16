package com.jd.newnethp.diag.front.center.script.screen.fass;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName FrontFassRobotGetDetailedQaProcessInfoVega
 * @Author gaoyanguo3
 * @Description 前端主动调用获取当前检测Id的详细问诊的进度，一般是退出后重新进入获取
 * @Date 20:02 2025/4/21
 **/
public class FrontFassRobotGetDetailedQaProcessInfoVega extends SingletonScript {

    @Autowired
    private VegaService vegaService;



    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotGetDetailedQaProcessInfoVega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object>  resultMap =new HashMap<>();
        try {
            Object pinObj = binding.getVariable("pin");
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            Long  screenItemId = (Long) binding.getVariable("screenItemId");
            if (Objects.isNull(pinObj) || Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotGetDetailedQaProcessInfoVega pin或者screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String userPin = (String) pinObj;
            Long  screenRecordId = (Long) screenRecordIdObj;
            Map<String,Object>   faasMap =new HashMap<>();
            faasMap.put("userPin",userPin);
            faasMap.put("screenRecordId",screenRecordId);
            faasMap.put("screenItemId",screenItemId);
            Object customBiz = vegaService.executeScript("BuildDetailedQaProcessInfoCustomBiz", faasMap);
            resultMap.put("detailedProcessInfo",customBiz);
            return resultMap;
        }catch (Throwable e){
            logger.error("FrontFassRobotGetDetailedQaProcessInfoVega.run error",e);
            return resultMap;
        }

    }
}
