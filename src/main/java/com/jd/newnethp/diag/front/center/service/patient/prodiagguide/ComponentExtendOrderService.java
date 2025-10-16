package com.jd.newnethp.diag.front.center.service.patient.prodiagguide;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;

/**
 * 订单组件扩展接口
 */
public interface ComponentExtendOrderService {

    void execute(ProDiagGuideContext proDiagGuideContext,QueryEsListParam queryEsListParam,JSONObject config);
}
