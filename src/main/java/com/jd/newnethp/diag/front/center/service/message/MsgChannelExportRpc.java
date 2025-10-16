package com.jd.newnethp.diag.front.center.service.message;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 15:35
 */
public interface MsgChannelExportRpc {

    Boolean sendDongDongMsg(RxClientDTO var1, DongDongMsgChannelDTO var2);
}
