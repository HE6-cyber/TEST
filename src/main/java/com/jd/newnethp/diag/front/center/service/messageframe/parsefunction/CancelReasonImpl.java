package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 取消原因[#CancelReason{${diagInfo.cancelCode}}]
 *
 * @author chenweixu3
 * @date 2021-07-01 10:40
 */
@Service("ParseFunction_CancelReason")
public class CancelReasonImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(CancelReasonImpl.class);


    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.CancelReasonImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = StringUtil.EMPTY;
        try {
            CancelCodeEnum cancelCodeEnum = CancelCodeEnum.fromId(Integer.parseInt(param));
            if (cancelCodeEnum != null) {
                switch (cancelCodeEnum) {
                    case BACK_DIAG:
                        result = "医生退诊";
                        break;
                    case REJECT_DIAG:
                        result = "医生拒诊";
                        break;
                    case USER_DIAG:
                        result = "您个人原因";
                        break;
                    case AFTER_SALE:
                        result = "您申请售后";
                        break;
                    case OPERATE_DIAG:
                        result = "您联系客服";
                        break;
                    default:
                        // do nothing
                }
            }
        } catch (Exception e) {
            logger.error("CancelReasonImpl#execute -> has error", e);
        }
        return result;
    }

}