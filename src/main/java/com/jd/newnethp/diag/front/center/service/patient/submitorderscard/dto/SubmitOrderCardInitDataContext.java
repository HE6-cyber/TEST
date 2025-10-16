package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.Objects;

@Getter
@SuperBuilder
public class SubmitOrderCardInitDataContext extends ComponentBaseContext {

    public void putContext(String key,Object value){
        if(StringUtil.isBlank(key) || Objects.isNull(value)){
            return;
        }
        super.getContextParam().put(key,value);
    }
}

