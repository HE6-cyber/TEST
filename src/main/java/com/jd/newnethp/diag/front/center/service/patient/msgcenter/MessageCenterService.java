package com.jd.newnethp.diag.front.center.service.patient.msgcenter;

import com.jd.newnethp.diag.message.center.export.dto.msgcenter.CenterMsgInfoDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.MsgCategoryResultDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;

import java.util.List;

/**
 * Interface MessageCenterService
 * 消息中心接口
 *
 * @author jinxin25
 * @date 2019-08-08
 */
public interface MessageCenterService {

    /**
     * Method getTotalUnreadNum
     * 获取总未读数
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     * @return Integer
     */
    Integer getTotalUnreadNum(CenterMsgInfoDTO centerMsgInfoDTO);

    /**
     * Method getMsgCategoryResultList
     * 获取分类列表
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     * @return List<MsgCategoryResultDTO>
     */
    List<MsgCategoryResultDTO> getMsgCategoryResultList(CenterMsgInfoDTO centerMsgInfoDTO);

    /**
     * Method getMsgListByCategory
     * 获取分类下的消息列表
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     * @return List<CenterMsgInfoDTO>
     */
    List<CenterMsgInfoDTO> getMsgListByCategory(CenterMsgInfoDTO centerMsgInfoDTO);

    /**
     * Method getCenterMsgInfoByMsgId
     * 获取消息详情
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     * @return CenterMsgInfoDTO
     */
    CenterMsgInfoDTO getCenterMsgInfoByMsgId(CenterMsgInfoDTO centerMsgInfoDTO);

    /**
     * Method sendDongDongMsg
     * 咚咚消息发送
     *
     * 所有参数自行填充
     * @param dongDongMsgChannelDTO
     * @return
     */
    Boolean sendDongDongMsg(DongDongMsgChannelDTO dongDongMsgChannelDTO);

    /**
     * Method sendDongDongMsgExt
     * 咚咚消息发送
     *
     * 所有参数自行填充
     * @param dongDongMsgChannelDTO
     * @return mid
     */
    Long sendDongDongMsgExt(DongDongMsgChannelDTO dongDongMsgChannelDTO);
}
