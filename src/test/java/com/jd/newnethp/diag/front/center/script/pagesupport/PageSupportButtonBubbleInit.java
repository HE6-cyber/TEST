package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;


/**
 * 按钮气泡
 * @date 2023-04-25 01:34
 */
public class PageSupportButtonBubbleInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportButtonBubbleInit.class);

    private final String IN_DIAG_PHONE_BUBBLE = "这里可以申请电话沟通，交流更高效哦";


    private final String DOCTOR_PENNANT_BUBBLE = "给医生送锦旗，感谢医生的辛勤付出~";


    @Autowired
    private PennantService pennantService;

    @Override
    public Object run(Binding binding) {
        JSONObject init = new JSONObject();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        JSONObject pageSupportComponentConfig = param.getJSONObject("pageSupportComponentConfig");
        JSONObject inDiagPhone = pageSupportComponentConfig.getJSONObject("button-10025");
        JSONObject doctorPennant = pageSupportComponentConfig.getJSONObject("button-10022");

        boolean elResultInDiagPhone = checkButtonStatus(inDiagPhone, contextParam);
        boolean elResultDoctorPennant = checkButtonStatus(doctorPennant, contextParam);
        String doctorPennantBubble = null;
        String imPageBubbleTextShort = null;
        String inDiagPhoneBubble = null;
        if (elResultDoctorPennant) {
            JSONObject imPagePennantInfo = contextParam.getJSONObject("vega_imPage");;
            logger.info("PageSupportButtonBubbleInit->run,imPagePennantInfo={}", JsonUtil.toJSONString(imPagePennantInfo));
            if(imPagePennantInfo != null){
                doctorPennantBubble = imPagePennantInfo.getString("bubbleText");
                imPageBubbleTextShort = imPagePennantInfo.getString("bubbleTextShort");
            }
        }
        if(elResultInDiagPhone){
            inDiagPhoneBubble = IN_DIAG_PHONE_BUBBLE;
        }
        if(StringUtil.isNotBlank(imPageBubbleTextShort)){
            init.put("imPageBubbleTextShort", imPageBubbleTextShort);
        }
        //经产品沟通，送锦旗气泡优先级高于诊中电话
        if(StringUtil.isNotBlank(doctorPennantBubble)){
            init.put("doctorPennantBubble", doctorPennantBubble);
        } else if (StringUtil.isNotBlank(inDiagPhoneBubble)) {
            init.put("inDiagPhoneBubble", inDiagPhoneBubble);
        }
        return init;
    }

    /**
     * 校验按钮是否展示
     * @param buttonJson
     * @param contextParam
     * @return
     */
    private boolean checkButtonStatus(JSONObject buttonJson, JSONObject contextParam){
        if(buttonJson == null || buttonJson.isEmpty()){
            return false;
        }
        JSONArray initBeans = buttonJson.getJSONArray("initBeans");
        if(initBeans == null || initBeans.isEmpty()){
            return true;
        }
        Boolean elResult = true;
        for (Object initBeanObj : initBeans) {
            JSONObject initBean = JsonUtil.parseObject(JsonUtil.toJSONString(initBeanObj));
            String ruleEl = initBean.getString("ruleEl");
            elResult = (Boolean) AviatorEvaluator.execute(ruleEl, contextParam, true);
            if(elResult == null){
                elResult = false;
            }
            if(!elResult){
                break;
            }
        }
        return elResult;
    }
}
