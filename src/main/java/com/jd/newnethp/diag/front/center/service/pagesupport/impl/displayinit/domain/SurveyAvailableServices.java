package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 可购买的随访服务
 */
@Data
public class SurveyAvailableServices {

    /**
     * 模板
     */
    private SurveyTemplateDTO surveyTemplateDTO;

    /**
     * 原价
     */
    private String jdPrice;

    /**
     * 最终价格
     */
    private String currentPrice;

    /**
     *
     */
    private String usedCouponLowestPrice;
}
