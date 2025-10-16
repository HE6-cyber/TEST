package com.jd.newnethp.diag.front.center.service.rpc.media;

import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;

import java.util.List;

/**
 * RecordExportRpc
 * @author chenweixu3
 * @date 2022/4/1 9:54 AM
 **/
public interface RecordExportRpc {

    /**
     * 根据businessId、businessType查询会议集合
     * @param businessId
     * @param businessType
     * @return
     */
    List<MeetingCallRecordSumDTO> queryRecordSumByBusIdAndType(String businessId, String businessType);

}