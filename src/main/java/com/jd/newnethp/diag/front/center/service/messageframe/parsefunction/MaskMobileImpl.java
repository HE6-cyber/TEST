package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 掩码手机号[#maskMobile{${diagInfo.phone}}]
 *
 * @author chenweixu3
 * @date 2021-07-01 10:40
 */
@Service("ParseFunction_maskMobile")
public class MaskMobileImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(MaskMobileImpl.class);


    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "messageframe.ParseFunction.MaskMobileImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String maskMobile = null;
        try {
            maskMobile = MaskUtil.maskMobile(param);
        } catch (Exception e) {
            logger.error("MaskMobileImpl->execute,error", e);
        }
        return maskMobile;
    }

}