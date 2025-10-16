package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.excel.annotation.ExcelProperty;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotExcelUtils;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 量表结果组合-调用
 */
public class RobotPharmacistScaleResultTestVega extends SingletonScript {


    @Autowired
    private VegaService vegaService;











    @Override
    public Object run(Binding binding) {
        String fileUrl = (String) binding.getVariable("fileUrl");
        logger.info("RobotPharmacistScaleResultTestVega -> run | fileUrl:{}", fileUrl);
        if (StringUtil.isBlank(fileUrl)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object>  resultMap =new HashMap<>();
        resultMap.put("success",true);
        String traceId = TraceUtils.getTraceId();
        try {
            InputStream inputStream = ChatbotExcelUtils.getInputStream(fileUrl);
            List<ScaleIdData> scaleIdData = ChatbotExcelUtils.parseFromInputSteam(inputStream, ScaleIdData.class);
            logger.info("RobotPharmacistScaleResultTestVega scaleIdData={}",JsonUtil.toJSONString(scaleIdData));

            for (ScaleIdData data : scaleIdData) {
                Map<String,Object>  paramMap =new HashMap<>();
                paramMap.put("scaleId",data.getScaleId());
                Object  result = vegaService.executeScript("RobotPharmacistScaleResultCombinationVega", paramMap);
                logger.info("RobotPharmacistScaleResultTestVega -> run  result={}", JsonUtil.toJSONString(result));
            }
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotPharmacistScaleResultTestVega -> run result error",ex);
            resultMap.put("success",false);
            return resultMap;
        }
    }

    static class ScaleIdData{
        @ExcelProperty(index = 0)
        private Long scaleId;

        public Long getScaleId() {
            return scaleId;
        }

        public void setScaleId(Long scaleId) {
            this.scaleId = scaleId;
        }
    }





}
