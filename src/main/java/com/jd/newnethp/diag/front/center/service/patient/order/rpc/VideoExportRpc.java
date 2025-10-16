package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jd.newnethp.in.diag.export.media.dto.CallRecordsDTO;

import java.util.List;

/**
 * 视频操作接口
 *
 * @author yinqikuo
 * @date 2021-01-05 15:54
 */
public interface VideoExportRpc {
    /**
     * 患者发起呼叫 假呼 只记录
     *
     * @param userPin
     * @param diagId
     * @return
     */
    Boolean patientPrepareStartVideo(String userPin, Long diagId);

    /**
     * 患者发起呼叫 先呼患者 后呼医生
     *
     * @param userPin
     * @param doctorPin
     * @param diagId
     * @return
     */
    Boolean patientStartVideo(String userPin, String doctorPin, Long diagId);

    /**
     * 查询视频呼叫记录
     * @param userPin
     * @param diagId
     * @return
     */
    List<CallRecordsDTO> queryCallRecords(String userPin, Long diagId);
}
