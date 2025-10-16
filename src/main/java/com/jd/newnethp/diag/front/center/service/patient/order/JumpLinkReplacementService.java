package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.common.json.JsonUtil;
import com.jd.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;

public interface JumpLinkReplacementService {

    /**
     * 跳转链接替换规则
     * @param nethpDiagInfo
     * return json字符串
     */

    String replacementRule(NethpDiagInfo nethpDiagInfo);
}
