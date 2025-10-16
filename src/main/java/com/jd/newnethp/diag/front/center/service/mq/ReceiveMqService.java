package com.jd.newnethp.diag.front.center.service.mq;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;
import com.jd.newnethp.diag.front.center.export.message.dto.*;
import com.jd.newnethp.diag.front.center.export.mq.dto.ReplyDiagSessionDTO;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.review.center.export.dto.NethpDiagEvent;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalEvent;

/**
 * MQ项目所需接口服务
 *
 * @author yinqikuo
 * @date 2021-01-18 11:24
 */
public interface ReceiveMqService {

    /**
     * 问诊单状态变更事件处理
     *
     * @return
     */
    Boolean nethpDiagStatusChangeEvent(NethpDiagEventParam nethpDiagEventParam);

    /**
     * 问诊单状态变更事件处理（配置化消息发送）
     *
     * @return
     */
    Boolean nethpDiagStatusChangeEventForMsg(NethpDiagEventParam nethpDiagEventParam);

    /**
     * 问诊单状态变更事件处理
     *
     * @param diagEndParam
     * @return
     */
    Boolean diagnoseEnd(DiagEndParam diagEndParam);

    /**
     * 微信小程序用户消息处理
     *
     * @param jsonObject
     * @return
     */
    Boolean miniProgramMsgProcessor(JSONObject jsonObject);

    /**
     * 健管服务包履约成功消息处理
     *
     * @param jsonObject
     * @return
     */
    Boolean fulfilFinishEventProcessor(JSONObject jsonObject);

    /**
     * 健管权益项变更事件
     *
     * @param text
     * @return
     */
    Boolean rightStatusChangeEvent(String text);

    /**
     * 健管服务包变更事件
     *
     * @param text
     * @return
     */
    Boolean userServiceStatusChangeEvent(String text);

    /**
     * 监听复诊延迟消息
     * @param reviewCallParam
     * @return
     */
    Boolean nethpReviewTopicForMsg(ReviewCallParam reviewCallParam);

    /**
     * 删除token
     * @param nethpDiagEventParam
     */
    void removeToken(NethpDiagEventParam nethpDiagEventParam);

    /**
     * 按钮处理
     * @return
     */
    Boolean buttonSynOperate(JSONObject param);

    /**
     * 就诊记录状态变更
     * @return
     */
    Boolean offlineMedicalStatus(OfflineMedicalEvent offlineMedicalEvent);

    /**
     * 微信订阅消息发送
     * @return
     */
    Boolean officialAccountChangeToSubscription(ChatMessage chatMessage);

    /**
     * 复诊资料变更
     *
     * @param subsequentVisitDataStatusEvent 复诊资料状态变更消息体
     * @return 处理结果
     */
    boolean subsequentVisitDataStatus(SubsequentVisitDataStatusEvent subsequentVisitDataStatusEvent);

    /**
     * 发送IM内复诊资料卡片消息
     *
     * @param param 入参
     * @return 发送结果
     */
    Boolean selectSubsequentVisitData(SelectSubsequentVisitDataParam param);


    /**
     *  * 当用户下诊后的单时，回填就诊记录信息
     *  * 流程：用户先提交就诊记录-->提单-->收事件把订单号类的信息回填就诊记录中
     * @return
     */
    Boolean diagSynRecords(NethpDiagEvent nethpDiagEvent);

    /**
     * 问诊单超时回复事件
     * @param param
     * @return
     */
    Boolean diagOutTimeRelyEvent(ContentChangeMsgParam param);

    /**
     * 问诊单医生首次回复事件消息发送
     */
    Boolean replyDiagSessionSendMsg(ReplyDiagSessionDTO replyDiagSessionDTO);

    /**
     * 处方复诊日历提醒事件处理
     */
    Boolean rxReviewSubLayerEventSendMsg(String text);

    /**
     * 处方老年人多人视频事件
     */
    Boolean dealHopenMeetingMsg(String text);

    /**
     * 医生给来访者发送评估报告、咨询总结的事件处理
     */
    Boolean dealSendPsyCaseRecordSendMsg(PsyCaseRecord psyCaseRecord);

    /**
     * 权益临期操作
     * @param param
     * @return
     */
    Boolean rightExpireEvent(RightInfoParam param);

    /**
     * 根据订单流转事件mq缓存userpin-问诊单数据
     * @param nethpDiagEvent 问诊单事件
     * @return 处理结果
     */
    Result<Boolean> userDiagCacheForMq(NethpDiagEvent nethpDiagEvent);
}