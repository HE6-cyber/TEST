package com.jd.newnethp.diag.front.center.service.rpc.immeeting;

import com.jdh.hopen.im.sdk.vo.ImInMeetingVO;

/**
 * 咚咚多人音视频会议
 * @author chenweixu3
 * @date 2023/1/1 3:20 PM
 **/
public interface ImMeetingServiceRpc {

    /**
     * 查询进行中的会议详情
     * @param meetingId
     * @return
     */
    ImInMeetingVO queryInMeeting(Long meetingId);

    /**
     * 结束会议
     * @param meetingId
     * @return
     */
    Boolean endMeeting(Long meetingId);

}