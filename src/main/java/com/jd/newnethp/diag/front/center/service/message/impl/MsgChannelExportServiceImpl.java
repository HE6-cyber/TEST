package com.jd.newnethp.diag.front.center.service.message.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.message.MsgChannelExportService;
import com.jd.newnethp.diag.message.center.export.MsgChannelExport;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongKefuMsgDTO;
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
@Slf4j
@Service
public class MsgChannelExportServiceImpl implements MsgChannelExportService {

    @Autowired
    private MsgChannelExport msgChannelExport;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.message.impl.MsgChannelExportServiceImpl.querySendFlag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String querySendFlag(RxClientDTO rxClientDTO, String key) {
        String result = null;
        log.info("MsgChannelExportServiceImpl->querySendFlag rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.querySendFlag,param rxClientDTO:{},key:{}", rxClientDTO, key);
        Result<String> jsfResult = msgChannelExport.querySendFlag(rxClientDTO, key);
        log.info("MsgChannelExportServiceImpl->querySendFlag rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.querySendFlag,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && StringUtil.isNotBlank(jsfResult.getData())) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 发送客服咚咚消息
     *
     * @param rxClientDTO
     * @param dongDongKefuMsgDTO
     * @return
     */
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.message.impl.MsgChannelExportServiceImpl.sendKefuDongDongMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Boolean sendKefuDongDongMsg(RxClientDTO rxClientDTO, DongDongKefuMsgDTO dongDongKefuMsgDTO) {
        Boolean result = null;
        log.info("MsgChannelExportServiceImpl->sendKefuDongDongMsg rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.sendKefuDongDongMsg,param rxClientDTO:{},key:{}", rxClientDTO, JsonUtil.toJSONString(dongDongKefuMsgDTO));
        Result<Boolean> jsfResult = msgChannelExport.sendKefuDongDongMsg(rxClientDTO, dongDongKefuMsgDTO);
        log.info("MsgChannelExportServiceImpl->sendKefuDongDongMsg rpc call com.jd.newnethp.diag.message.center.export.MsgChannelExport.sendKefuDongDongMsg,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData()) {
            result = jsfResult.getData();
        }
        return result;
    }

}
