package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 保留两位小数的金额字符串[#DecimalStr{${diagInfo.orderSum}}]
 *
 * @author chenweixu3
 * @date 2021-06-08 20:55
 */
@Service("ParseFunction_DecimalStr")
public class DecimalStrImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(DecimalStrImpl.class);


    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  5.00
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.DecimalStrImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "0.00";
        try {
            BigDecimal bd = new BigDecimal(param);
            result = bd.setScale(2, RoundingMode.HALF_EVEN).toPlainString();
        } catch (Exception e) {
            logger.error("DecimalStrImpl#execute -> has error", e);
        }
        return result;
    }

}