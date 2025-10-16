package com.jd.newnethp.diag.front.center.script.screen.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class PageSupportRobotButtonABTestVega extends SingletonScript {
    @Autowired
    private GrayscaleService grayscaleService;
    @Override
    public Object run(Binding binding) {
        logger.info("PageSupportRobotButtonABTestVega->run->开始执行, param:{}", binding.getVariable("param"));
        Map resultMap = new HashMap();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        String userPin = param.getString("userPin");

        //中医舌诊按钮控制
        this.getPageTouchstoneResult(resultMap, userPin, "JDHNethpPatient_85661", "old");
        return resultMap;
    }

    private void getPageTouchstoneResult(Map map, String userPin, String expId, String defaultExpLabel) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(expId);
        pageABTestDTO.setPin(userPin);
        logger.info("PageSupportRobotButtonABTestVega getPageTouchstoneResult, abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult abTestExt = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("PageSupportRobotButtonABTestVega getPageTouchstoneResult result:{}", JsonUtil.toJSONString(abTestExt));
        if(Objects.nonNull(abTestExt) && abTestExt.getRunning()){
            map.put(expId, abTestExt.getLabel());
        }else {
            map.put(expId, defaultExpLabel);
        }
    }
}
