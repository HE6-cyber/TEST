package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import lombok.Getter;
import lombok.experimental.SuperBuilder;


@SuperBuilder
@Getter
public class SubmitOrderCardParamProcessorContext extends ComponentBaseContext {


    private final CardProcessorParam cardProcessorParam;

    private final CardProcessorResult cardProcessorResult;

}
