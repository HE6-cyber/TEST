package com.jd.newnethp.diag.front.center.service.rpc.ai;

import com.jd.health.triage.api.domain.AITriageRequestBo;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneParam;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneResult;

import java.util.Map;

/**
 * @Author zhangqi1011
 * @Date 2022/10/11 23:31
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.ai
 * @ClassName: IntentIdentificationExportRpc
 * @Description: 问客服意图&无效主诉识别技术方案
 * @Version 1.0
 */
public interface IntentIdentificationExportRpc {

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=1132731518
     *
     * 新冠AI
     * https://cf.jd.com/pages/viewpage.action?pageId=1160620263
     * @param param
     * @return
     */
    Map<String, Object> intentIdentification(Map<String, Object> param);


    /**
     * 有缓存的接口
     *
     * @param illnessDescription
     * @return
     */
    String isCovid19(String illnessDescription);


    /**
     * 智能分诊2.0
     * 新增分诊号，支持生日、预分诊
     * https://cf.jd.com/pages/viewpage.action?pageId=191064819
     * @param aiTriageRequestBo
     * @return
     */
    AITriageResultBo getTriageResult(AITriageRequestBo aiTriageRequestBo);


    /**
     * ai预问诊量表问题裁剪
     * http://dev.dtx-nlp.jd.local/api/docs/skin/#/
     * /inquiry/questions/prune
     * 负责人 zhaojun76
     * @param aiInquiryQuestionsPruneParam
     * @return
     */
    AIInquiryQuestionsPruneResult inquiryQuestionsPrune(AIInquiryQuestionsPruneParam aiInquiryQuestionsPruneParam);


}
