package com.jd.newnethp.diag.front.center.service.patient.order.impl;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.patient.order.JumpLinkReplacementService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 自身替换
 */
@Component("selfdrumpself")
public class JumpLinkReplacementServicelmpl2 implements JumpLinkReplacementService {
    @Resource
    private DiagDetailExportRpc diagDetailExportRpc;
    public String replacementRule(NethpDiagInfo nethpDiagInfo) {
        String jsonString = JsonUtil.toJSONString(nethpDiagInfo);
        return jsonString;
    }
}
