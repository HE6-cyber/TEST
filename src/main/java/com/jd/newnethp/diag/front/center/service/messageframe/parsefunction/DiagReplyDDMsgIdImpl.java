package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 生成问诊单接诊咚咚消息id[#DiagReplyDDMsgId{xxx}]
 *
 * @author chenweixu3
 * @date 2021-07-02 16:40
 */
@Service("ParseFunction_DiagReplyDDMsgId")
public class DiagReplyDDMsgIdImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(DiagReplyDDMsgIdImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.DiagReplyDDMsgIdImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = UUID.randomUUID() + param;
        try {
            JSONObject jsonObject = JSONObject.parseObject(paramMap);
            DiagInfoTransferDTO diagInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject.get("diagInfo")), DiagInfoTransferDTO.class);
            TransferApplyDTO transferApply = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject.get("transferApply")), TransferApplyDTO.class);
            if (diagInfo != null) {
                if (transferApply != null && StringUtil.isNotBlank(transferApply.getApplicantPin())) {
                    result = diagInfo.getPlatformDiagId() + "-" + diagInfo.getDoctorPin() + param;
                } else {
                    result = diagInfo.getPlatformDiagId() + "-" + param;
                }
            }
        } catch (Exception e) {
            logger.error("DiagReplyDDMsgIdImpl#execute -> has error", e);
        }
        return result;
    }

}