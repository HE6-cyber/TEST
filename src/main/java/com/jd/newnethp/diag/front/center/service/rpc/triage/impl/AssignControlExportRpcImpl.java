package com.jd.newnethp.diag.front.center.service.rpc.triage.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.export.triage.service.AssignControlExport;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignControlExportRpcImpl implements AssignControlExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());


    @Autowired
    private AssignControlExport assignControlExport;

    @Override
    @JProfiler(jKey = "rpc.triage.AssignControlExport.queryControl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AssignControlDetailQueryResDTO queryControl(AssignControlQueryDTO assignControlQueryDTO) {
        logger.info("AssignControlExportRpcImpl-->queryControl param:{}", JsonUtil.toJSONString(assignControlQueryDTO));
        try {
            Result<AssignControlDetailQueryResDTO> result = assignControlExport.queryControl(RxClientUtil.getNhpClientInfo("queryControl",null),assignControlQueryDTO);
            logger.info("AssignControlExportRpcImpl->queryControl,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AssignControlExportRpcImpl->queryControl,error,msg:{},cause:{}", e.getMessage(),e.getCause());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}
