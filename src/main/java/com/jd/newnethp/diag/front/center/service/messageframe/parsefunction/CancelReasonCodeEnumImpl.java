package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 取消原因[#CancelReasonCodeEnum{${diagInfo.cancelReasonCode}}]
 *
 * @author chenweixu3
 * @date 2021-07-02 16:40
 */
@Service("ParseFunction_CancelReasonCodeEnum")
public class CancelReasonCodeEnumImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(CancelReasonCodeEnumImpl.class);


    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.CancelReasonCodeEnumImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = StringUtil.EMPTY;
        try {
            if (StringUtil.isEmpty(param)) {
                return result;
            }
            Integer paramInt = Integer.parseInt(param);
            CancelReasonCodeEnum cancelReasonCodeEnum = CancelReasonCodeEnum.fromCode(paramInt);
            if (Objects.isNull(cancelReasonCodeEnum)) {
                return result;
            }
            return cancelReasonCodeEnum.getDec();
        } catch (Exception e) {
            logger.error("CancelReasonCodeEnumImpl#execute -> has error", e);
        }
        return result;
    }

}