package com.jd.newnethp.diag.front.center.service.rpc.userfront.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.user.front.jsf.export.FinalPriceExport;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FinalPriceExportRpcImpl implements FinalPriceExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private FinalPriceExport finalPriceExport;

    @Override
    @JProfiler(jKey = "rpc.userfront.FinalPriceExportRpcImpl.getJdhFinalPrice", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JdhFinalPriceResultDTO getJdhFinalPrice(JdhFinalPriceParam jdhFinalPriceParam) {
//        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
//        String message = "调用方：";
//        for (int i = stackTrace.length - 1; i >= 0; i--) {
//            StackTraceElement caller = stackTrace[i];
//            String logMessage = String.format("[T%d:%s.%s.%d]; ", i, caller.getClassName(), caller.getMethodName(), caller.getLineNumber());
//            message += logMessage;
//        }
//        logger.info("FinalPriceExportRpcImpl-->getJdhFinalPrice, 调用方:{}, param:{}", message, JsonUtil.toJSONString(jdhFinalPriceParam));
//        logger.info("FinalPriceExportRpcImpl-->getJdhFinalPrice, sourceMethod:{}, param:{}", sourceMethod, JsonUtil.toJSONString(jdhFinalPriceParam));
        logger.info("FinalPriceExportRpcImpl-->getJdhFinalPrice param:{}", JsonUtil.toJSONString(jdhFinalPriceParam));
        Result<JdhFinalPriceResultDTO> result = finalPriceExport.getJdhFinalPrice(jdhFinalPriceParam, RxClientUtil.getNhpClientInfo());
        logger.info("FinalPriceExportRpcImpl-->getJdhFinalPrice result:{}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }
}
