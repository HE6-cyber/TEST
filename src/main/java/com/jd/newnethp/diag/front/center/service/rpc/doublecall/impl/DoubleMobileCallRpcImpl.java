package com.jd.newnethp.diag.front.center.service.rpc.doublecall.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doublecall.DoubleMobileCallRpc;
import com.jd.newnethp.media.diag.export.media.MobileExport;
import com.jd.newnethp.media.diag.export.media.param.DoubleCallParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DoubleMobileCallRpcImpl implements DoubleMobileCallRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private MobileExport mobileExport;

    @Override
    @JProfiler(jKey = "front.center.DoubleMobileCallRpcImpl.doubleMobileCall", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doubleMobileCall(DoubleCallParam doubleCallParam) {
        try {
            logger.info("DoubleMobileCallRpcImpl-->doubleMobileCall doubleCallParam={}", JsonUtil.toJSONString(doubleCallParam));
            Result<Boolean> result = mobileExport.doubleMobileCall(ClientUtil.getRxClientDTO(null), doubleCallParam);
            logger.info("DoubleMobileCallRpcImpl-->doubleMobileCall result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoubleMobileCallRpcImpl#doubleMobileCall -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return false;
    }

}