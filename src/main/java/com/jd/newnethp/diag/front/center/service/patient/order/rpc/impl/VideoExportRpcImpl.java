package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.VideoExportRpc;
import com.jd.newnethp.in.diag.export.media.VideoExport;
import com.jd.newnethp.in.diag.export.media.dto.CallRecordsDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 视频操作接口
 *
 * @author yinqikuo
 * @date 2021-01-05 16:00
 */
@Service
public class VideoExportRpcImpl implements VideoExportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private VideoExport videoExport;

    /**
     * 患者发起呼叫 假呼 只记录
     *
     * @param userPin
     * @param diagId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.VideoExportRpcImpl.patientPrepareStartVideo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean patientPrepareStartVideo(String userPin, Long diagId) {
        logger.info("VideoExportRpcImpl->patientPrepareStartVideo,userPin={}, diagId={}", userPin, diagId);
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        Result<Boolean> result = videoExport.patientPrepareStartVideo(rxClientDTO, userPin, diagId);
        logger.info("VideoExportRpcImpl->patientPrepareStartVideo, result={}", JsonUtil.toJSONStringWithDateFormat(result));

        if (result != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    /**
     * 患者发起呼叫 先呼患者 后呼医生
     *
     * @param userPin
     * @param doctorPin
     * @param diagId
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.VideoExportRpcImpl.patientStartVideo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean patientStartVideo(String userPin, String doctorPin, Long diagId) {
        logger.info("VideoExportRpcImpl->patientStartVideo,userPin={}, doctorPin={}, diagId={}", userPin, doctorPin, diagId);
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        Result<Boolean> result = videoExport.patientStartVideo(rxClientDTO, userPin, doctorPin, diagId);
        logger.info("VideoExportRpcImpl->patientStartVideo, result={}", JsonUtil.toJSONStringWithDateFormat(result));

        if (result != null && DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.VideoExportRpcImpl.patientStartVideo", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<CallRecordsDTO> queryCallRecords(String userPin, Long diagId){
        logger.info("VideoExportRpcImpl->queryCallRecords,userPin={},  diagId={}", userPin, diagId);
        Result<List<CallRecordsDTO>> records=videoExport.queryCallRecords(RxClientUtil.getRxClientDTO(""),userPin,diagId);
        logger.info("VideoExportRpcImpl->queryCallRecords, result={}", JsonUtil.toJSONStringWithDateFormat(records));
        if (records != null && DefaultErrorCode.SUCCESS.getCode().equals(records.getCode())) {
            return records.getData()==null? Collections.emptyList():records.getData();
        }
        return null;
    }
}
