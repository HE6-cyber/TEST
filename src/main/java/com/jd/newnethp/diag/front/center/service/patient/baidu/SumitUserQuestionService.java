package com.jd.newnethp.diag.front.center.service.patient.baidu;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.baidu.param.SubmitUserQuestionParam;

/**
 * 百度提单服务
 *
 * @author zhengkai5
 * @date 2019-12-23 17:04
 */
public interface SumitUserQuestionService {
    /**
     * 百度提单
     * @param submitUserQuestionParam
     * @return
     */
    Result submitUserQuestion(SubmitUserQuestionParam submitUserQuestionParam);
}
