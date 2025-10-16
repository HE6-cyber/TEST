package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * IM顶部横幅信息
 */
public class PageSupportImHintInfoInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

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
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = contextParam.getObject("doctorBaseInfoClientDTO", DoctorBaseInfoClientDTO.class);
        if(Objects.isNull(doctorBaseInfoClientDTO)){
            return null;
        }
        Boolean notDisturb = contextParam.getBoolean("vega_relationInfoNotDisturb");
        String text = doctorBaseInfoClientDTO.getProfessionTypeName() + "当前忙碌，回复后会立即短信通知您";

        if(Objects.equals(notDisturb, true)){
            text = doctorBaseInfoClientDTO.getProfessionTypeName() + "当前忙碌，请您耐心等待对方回复";
        }
        JSONObject info = new JSONObject();
        info.put("text", text);
        init.put("imHintInfo", info);
        return init;
    }
}
