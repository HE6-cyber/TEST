package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

public class PageSupportUserOperateMarkInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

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
        JSONObject init = new JSONObject();
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(contextParam.getString("userPin"));
        //28:用户答问卷了
        userOperateMarkDTO.setOperateType(28L);
        UserOperateMarkDTO questionnaire = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        Long questionnaireModified = 0L;
        if(questionnaire != null && questionnaire.getModified() != null){
            questionnaireModified = questionnaire.getModified().getTime();
        }
        init.put("questionnaireModified", questionnaireModified);
        return init;
    }
}
