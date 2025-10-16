package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;

import java.util.List;

/**
 * 电话问诊相关接口
 *
 * @author liujiangshan1
 * @date 2022-04-08 17:51
 */
public interface PhoneExportRpc {
    /**
     * 根据问诊单id查询呼叫记录
     * @param diagId
     * @return
     */
    List<MeetingCallRecordSumDTO> getRecordByDiagId(Long diagId);
}
