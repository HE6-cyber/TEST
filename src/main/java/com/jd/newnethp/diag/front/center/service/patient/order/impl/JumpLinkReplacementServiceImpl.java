package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.patient.order.JumpLinkReplacementService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 子单查父单
 */

@Component("sondrumpparent")
public class JumpLinkReplacementServiceImpl implements JumpLinkReplacementService {

    private Logger logger  = LoggerFactory.getLogger(JumpLinkReplacementServiceImpl.class);
    @Resource
    private DiagDetailExportRpc diagDetailExportRpc;
    public String replacementRule(NethpDiagInfo nethpDiagInfo) {
        String userPin = nethpDiagInfo.getUserPin();
        Long parentDiagId = nethpDiagInfo.getParentDiagid();//得到父单的问诊单号
        String jsonString;
        if (parentDiagId != null) {
            //根据父单的问诊单号查询父单问诊详细信息
            DiagDetailDTO diagDetailDTO= diagDetailExportRpc.getNethpDiagDetailByDiagId(parentDiagId,userPin);
            jsonString = JsonUtil.toJSONString(diagDetailDTO.getDiagInfoDTO());
        } else {
            //没有父单 跳转该订单的问答记录
            jsonString = JsonUtil.toJSONString(nethpDiagInfo);
        }
        return jsonString;
    }

}
