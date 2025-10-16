package com.jd.newnethp.diag.front.center.service.patient.scale;

import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.Authentication;

import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2020-11-23 13:14
 */
public interface ScaleFrontService {
    /**
     * 答卷信息授权
     * @param diagId
     * @param userPin
     * @return
     */
    Authentication authorityAnswerSheet(Long diagId, String userPin);

    /**
     * 获取小贴士
     * @param diagId
     * @param userPin
     * @return
     */
    Object tipsCard(Long diagId, String userPin);

    /**
     * 获取用户问卷
     * @param userPin
     * @return
     */
    String questionnaire(String userPin,Long diagId,Long operateType);

    /**
     * 获取用户问卷V2
     * @param userPin
     * @return
     */
    Map<String,Object> questionnaireV3(String userPin,String pageFrom);

    /**
     * 问卷入口新老入口合到一块了  老的入口换了新链接
     * @param npsQuestionnaireParam
     * @return
     */
    Map<String,Object> questionnaireV4(NpsQuestionnaireParam npsQuestionnaireParam);
}
