package com.jd.newnethp.diag.front.center.service.message;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongKefuMsgDTO;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 15:35
 */
public interface MsgChannelExportService {

    String querySendFlag(RxClientDTO rxClientDTO, String key);

    /**
     * 发送客服咚咚消息
     * @param rxClientDTO
     * @param dongDongKefuMsgDTO
     * @return
     */
    Boolean sendKefuDongDongMsg(RxClientDTO rxClientDTO, DongDongKefuMsgDTO dongDongKefuMsgDTO);

}