package com.jd.newnethp.diag.front.center.service.message.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.message.MsgChannelExportRpc;
import com.jd.newnethp.diag.message.center.export.MsgChannelExport;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 15:36
 */
/*@Slf4j
@Service
public class MsgChannelExportRpcImpl implements MsgChannelExportRpc {

    @Autowired
    private MsgChannelExport msgChannelExport;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.message.impl.MsgChannelExportRpcImpl.sendDongDongMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendDongDongMsg(RxClientDTO rxClientDTO, DongDongMsgChannelDTO dongDongMsgChannelDTO) {
        try {
            log.info("MsgChannelExportRpcImpl->sendDongDongMsg rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.sendDongDongMsg,param rxClientDTO:{},dongDongMsgChannelDTO:{}", rxClientDTO, dongDongMsgChannelDTO);
            Result<Boolean> result = msgChannelExport.sendDongDongMsg(rxClientDTO, dongDongMsgChannelDTO);
            log.info("MsgChannelExportRpcImpl->sendDongDongMsg rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.sendDongDongMsg,result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("MessageServiceImpl-->sendMessage,cause error", e);
        }
        return false;
    }
}*/
