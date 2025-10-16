package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc;

import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DongDongHistoryMessageDTO;
import com.jd.open.user.export.domain.PinResult;

import java.util.List;

/**
 * 老人机 消息rpc
 *
 * @author xuheng21
 * @date 2019-11-20 16:13
 */
public interface LrjMsgRpc {
    /**
     * 根据问诊单ID，用户PIN 查询咚咚全量历史消息
     *
     * @param diagId
     * @param userPin
     * @return
     */
    List<DongDongHistoryMessageDTO> queryWholeDongDongHistoryMessageList(Long diagId, String userPin);
}
