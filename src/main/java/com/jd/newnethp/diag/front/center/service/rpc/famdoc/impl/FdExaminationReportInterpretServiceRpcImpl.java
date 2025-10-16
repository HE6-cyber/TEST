package com.jd.newnethp.diag.front.center.service.rpc.famdoc.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.famdoc.FdExaminationReportInterpretServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.medical.famdoc.open.api.service.client.JsfClientInfo;
import com.jdh.medical.famdoc.open.api.service.exam.FdExaminationReportInterpretService;
import com.jdh.medical.famdoc.open.api.service.exam.dto.FdExaminationReportInterpretStatusDto;
import com.jdh.medical.famdoc.open.api.service.request.FdExaminationReportInterpretParam;
import com.jdh.medical.famdoc.open.api.service.response.JsfResult;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 线下体检报告
 */
@Service
public class FdExaminationReportInterpretServiceRpcImpl implements FdExaminationReportInterpretServiceRpc {

    /***/
    private Logger logger = LogUtil.getLogger(FdExaminationReportInterpretServiceRpcImpl.class);
    @Autowired
    private FdExaminationReportInterpretService fdExaminationReportInterpretService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-FdExaminationReportInterpretServiceRpcImpl.getExaminationReportUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public FdExaminationReportInterpretStatusDto getExaminationReportUrl(FdExaminationReportInterpretParam fdExaminationReportInterpretParam) {
        logger.info("FdExaminationReportInterpretServiceRpcImpl->getExaminationReportUrl,fdExaminationReportInterpretParam={}", JsonUtil.toJSONString(fdExaminationReportInterpretParam));
        JsfClientInfo jsfClientInfo = new JsfClientInfo();
        jsfClientInfo.setClientIp(FrontConstant.APP_ID);
        jsfClientInfo.setAppId(IpUtil.getInet4AddressNoException());
        JsfResult<FdExaminationReportInterpretStatusDto> result = fdExaminationReportInterpretService.getExaminationReportUrl(fdExaminationReportInterpretParam, jsfClientInfo);
        logger.info("FdExaminationReportInterpretServiceRpcImpl->getExaminationReportUrl,result={}", JsonUtil.toJSONString(result));
        if(result != null && result.isSuccess() && result.getResult() != null){
            return result.getResult();
        }
        return null;
    }
}
