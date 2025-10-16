package com.jd.newnethp.diag.front.center.service.rpc.rxcenter.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.service.review.ReviewDiagExportService;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.ReviewDiagExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处方系统复诊提醒相关接口
 * @author chenweixu3
 * @date 2022/12/1 1:13 PM
 **/
@Slf4j
@Service
public class ReviewDiagExportServiceRpcImpl implements ReviewDiagExportServiceRpc {

    @Autowired
    private ReviewDiagExportService reviewDiagExportService;

    @Override
    @JProfiler(jKey = "front.center.ReviewDiagExportServiceRpcImpl.queryReviewDiaglayer", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String queryReviewDiaglayer(Long diagId, String sid) {
        log.info("ReviewDiagExportServiceRpcImpl#queryReviewDiaglayer -> diagId={} sid={}", diagId, sid);
        if (diagId == null || StringUtil.isBlank(sid)) {
            log.info("ReviewDiagExportServiceRpcImpl#queryReviewDiaglayer -> 参数错误");
            return null;
        }
        try {
            JsfResult<String> result = reviewDiagExportService.queryReviewDiaglayer(diagId, sid);
            log.info("ReviewDiagExportServiceRpcImpl#queryReviewDiaglayer -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("ReviewDiagExportServiceRpcImpl#queryReviewDiaglayer -> has error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front.center.ReviewDiagExportServiceRpcImpl.markReviewDiag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean markReviewDiag(Long diagId, String sid) {
        log.info("ReviewDiagExportServiceRpcImpl#markReviewDiag -> diagId={} sid={}", diagId, sid);
        if (diagId == null || StringUtil.isBlank(sid)) {
            log.info("ReviewDiagExportServiceRpcImpl#markReviewDiag -> 参数错误");
            return null;
        }
        try {
            JsfResult<Boolean> result = reviewDiagExportService.markReviewDiag(diagId, sid);
            log.info("ReviewDiagExportServiceRpcImpl#markReviewDiag -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("ReviewDiagExportServiceRpcImpl#markReviewDiag -> has error", e);
        }
        return null;
    }

}