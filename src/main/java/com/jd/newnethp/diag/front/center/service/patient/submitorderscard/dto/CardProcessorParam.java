package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import lombok.Builder;
import lombok.Getter;

/**
 *
 */
@Builder
@Getter
public class CardProcessorParam {

    /**
     * 场景值
     */
    private final String cardScene;

    /**
     * 入参
     */
    private final SubmitOrderCardParam submitOrderCardParam;

}
