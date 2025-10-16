package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DongDongHistoryMessageDTO;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjMsgRpc;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 老人机 消息rpc
 *
 * @author xuheng21
 * @date 2019-11-20 16:13
 */
@Service
public class LrjMsgRpcImpl implements LrjMsgRpc {
    /***/
    private Logger logger = LogUtil.getLogger(LrjMsgRpcImpl.class);

    /**
     * dongDongMessageExport
     */
    @Autowired
    private DongDongMessageExport dongDongMessageExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.LrjMsgRpcImpl.queryWholeDongDongHistoryMessageList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DongDongHistoryMessageDTO> queryWholeDongDongHistoryMessageList(Long diagId, String userPin) {
        List<DongDongHistoryMessageDTO> messageDTOList = null;
        if (diagId == null || StringUtil.isEmpty(userPin)){
            return messageDTOList;
        }
        logger.info("LrjMsgRpcImpl-->queryWholeDongDongHistoryMessageList before diagId={} userPin={}", diagId, userPin);
        Result<List<com.jd.newnethp.diag.message.center.export.dto.DongDongHistoryMessageDTO>> result = dongDongMessageExport.queryWholeDongDongHistoryMessageList(RxClientUtil.getRxClientDTO(null), diagId, userPin);
        logger.info("LrjMsgRpcImpl-->queryWholeDongDongHistoryMessageList after={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            String jsonString = JsonUtil.toJSONString(result.getData());
            messageDTOList = JsonUtil.parseArray(jsonString, DongDongHistoryMessageDTO.class);
        }
        return messageDTOList;
    }

}
