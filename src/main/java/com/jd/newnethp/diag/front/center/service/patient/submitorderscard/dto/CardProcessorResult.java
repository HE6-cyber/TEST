package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;


@Data
public class CardProcessorResult {

    /**
     * 场景值
     */
    private String cardScene;

    /**
     * 入参
     */
    private SubmitOrderCardParam submitOrderCardParam;

}
