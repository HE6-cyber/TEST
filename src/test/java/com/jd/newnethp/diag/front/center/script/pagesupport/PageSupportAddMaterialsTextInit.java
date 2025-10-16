package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;


public class PageSupportAddMaterialsTextInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run(Binding binding) {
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
        JSONObject init = new JSONObject();
        String title = "心理健康评估";
        String greeting = "请完善您的咨询信息，以便为您匹配合适的咨询师";
        String diseaseDescTitle = "填写您当前面临的困扰";
        String diseaseDescText = "";
        String submitButtonText = "提交并匹配咨询师";
        JSONObject businessData = JsonUtil.parseObject(diagInfo.getBusinessData());
        Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        if (Objects.equals(businessScene, 201) && Objects.equals(businessData.getInteger("infoPost"), 1)){
            title = "评估报告解读";
            greeting = "请完善您的咨询信息，以便为您匹配合适的医生";
            diseaseDescTitle = "填写您当前面临的困扰";
            diseaseDescText = "医生您好，以下是我的评估报告，请帮我解读一下。";
            submitButtonText = "确认提交";
        }
        JSONObject addMaterialsTextInfo = new JSONObject();
        addMaterialsTextInfo.put("title", title);
        addMaterialsTextInfo.put("greeting", greeting);
        addMaterialsTextInfo.put("diseaseDescTitle", diseaseDescTitle);
        addMaterialsTextInfo.put("diseaseDescText", diseaseDescText);
        addMaterialsTextInfo.put("submitButtonText", submitButtonText);
        init.put("addMaterialsTextInfo", addMaterialsTextInfo);
        return init;
    }
}
