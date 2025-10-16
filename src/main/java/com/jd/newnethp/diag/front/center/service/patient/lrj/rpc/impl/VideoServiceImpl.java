package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.VideoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.in.diag.export.media.VideoExport;
import com.jd.newnethp.in.diag.export.media.dto.DongDongToken;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class VideoServiceImpl implements VideoService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * videoExport
     */
    @Resource
    private VideoExport videoExport;



    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.VideoServiceImpl.getToken", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getToken(String userPin, String app) {

        try {
            logger.info("VideoServiceImpl->getToken,userPin:{}", userPin);
            Result<DongDongToken> tokenResult = videoExport.genToken(RxClientUtil.getRxClientDTO(""), app, userPin);
            logger.info("VideoServiceImpl->getToken,rpc result:{}", JsonUtil.toJSONString(tokenResult));
            if(tokenResult != null && BusinessErrorCode.SUCCESS.getCode().equals(tokenResult.getCode()) && tokenResult.getData() != null) {
                return tokenResult.getData().getToken();
            }
        } catch (Throwable e) {
            logger.error("VideoServiceImpl->getToken,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }


}
