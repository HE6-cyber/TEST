package com.jd.newnethp.diag.front.center.service.rpc.immeeting.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.immeeting.ImMeetingServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.hopen.im.sdk.ImMeetingService;
import com.jdh.hopen.im.sdk.vo.ImInMeetingVO;
import com.jdh.trade.basis.base.ResultBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 咚咚多人音视频会议
 * @author chenweixu3
 * @date 2023/1/1 3:20 PM
 **/
@Slf4j
@Service
public class ImMeetingServiceRpcImpl implements ImMeetingServiceRpc {

    @Autowired
    private ImMeetingService imMeetingService;

    @Override
    @JProfiler(jKey = "FC-rpc-ImMeetingServiceRpcImpl.queryInMeeting", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ImInMeetingVO queryInMeeting(Long meetingId) {
        log.info("ImMeetingServiceRpcImpl#queryInMeeting -> meetingId:{}", meetingId);
        if (Objects.isNull(meetingId)) {
            log.info("ImMeetingServiceRpcImpl#queryInMeeting -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            ResultBuilder<ImInMeetingVO> result = imMeetingService.queryInMeeting(meetingId);
            log.info("ImMeetingServiceRpcImpl#queryInMeeting -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && 0 == result.getCode()) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("ImMeetingServiceRpcImpl#queryInMeeting -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-ImMeetingServiceRpcImpl.endMeeting", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean endMeeting(Long meetingId) {
        log.info("ImMeetingServiceRpcImpl#endMeeting -> meetingId:{}", meetingId);
        if (Objects.isNull(meetingId)) {
            log.info("ImMeetingServiceRpcImpl#endMeeting -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            ResultBuilder<Boolean> result = imMeetingService.endMeeting(meetingId);
            log.info("ImMeetingServiceRpcImpl#endMeeting -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && 0 == result.getCode()) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("ImMeetingServiceRpcImpl#endMeeting -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}