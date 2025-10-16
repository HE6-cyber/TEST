package com.jd.newnethp.diag.front.center.service.rpc.message;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.message.center.export.dto.DongDongMessageQueryDTO;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.MessageQueryParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.in.diag.export.im.query.dto.UserStatusParam;
import com.jd.newnethp.in.diag.export.im.query.dto.UserStatusResult;

import java.util.List;
import java.util.Map;

/**
 * 描述消息中心接口
 * author zhangshaodi
 *
 * @date 2021/9/24 13:55
 */
public interface DongDongMessageExportRpc {
    /**
     * 查咚咚消息
     * @param userPin
     * @param sid
     * @param tenantType
     * @return
     */
    List<ChatMessage> queryHistoryMessageList(String userPin, String sid, String tenantType);

    /**
     * 查询问诊单咚咚消息
     * @param dongDongMessageQueryDTO
     * @return
     */
    List<ChatMessage> queryWholeHistoryMessageList(DongDongMessageQueryDTO dongDongMessageQueryDTO);

    /**
     * 根据diagId 查询起始 mid
     * @param diagId
     * @return
     */
    Long getImStartMidByDiagId (Long diagId);

    /**
     * 查询问诊单咚咚消息
     * @param dongDongMessageQueryDTO
     * @return
     */
    List<ChatMessage> queryMsg(DongDongMessageQueryDTO dongDongMessageQueryDTO);


    /**
     * 根据 群聊规则key查询会话id
     *
     * @param rules
     * @return rule, sid
     */
    Map<String, String> queryByRkeys(List<String> rules);

    /**
     * 根据查询条件获取咚咚消息里面的某一问诊单信息
     * @param param
     * @return
     */
    List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgByParams(MessageQueryParam param);

    /**
     * 根据sid、mid查询消息
     * @param queryChatParam
     * @return
     */
    CommonChatMessage queryMsgBymid(QueryChatParam queryChatParam);

    /**
     * 查询历史会话
     * @param queryMsgParam
     * @return
     */
    List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgDesc(QueryMsgParam queryMsgParam);

    /**
     * 查询历史会话
     * @param queryMsgParam
     * @return
     */
    List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgDescForIm(QueryMsgParam queryMsgParam);

    /**
     * 查询用户状态
     * @param userStatusParam
     * @return
     */
    UserStatusResult queryUserStatus(UserStatusParam userStatusParam);

}
