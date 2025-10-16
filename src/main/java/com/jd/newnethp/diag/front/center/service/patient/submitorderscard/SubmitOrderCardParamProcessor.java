package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.CardProcessorResult;

/**
 * @author zhangkai317
 * @data 2023年03月21日
 * 卡片入参处理器
 */
public interface SubmitOrderCardParamProcessor {

    /**
     * 参数处理处理
     * @param param
     * @return
     */
    CardProcessorResult parameterProcessing(CardProcessorParam param);
}
