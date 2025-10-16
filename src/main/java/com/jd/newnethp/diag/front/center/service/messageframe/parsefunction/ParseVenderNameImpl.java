package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 根据venderId获取名称[#VenderName{${diagInfo.venderId}}]
 *
 * @author chenweixu3
 * @date 2021-04-19 20:55
 */
@Service("ParseFunction_VenderName")
public class ParseVenderNameImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseVenderNameImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseVenderNameImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            if (StringUtil.isNotBlank(param)) {
                result = VenderIdEnum.fromCode(Long.parseLong(param)).getDesc();
            }
        } catch (Exception e) {
            logger.error("ParseVenderNameImpl#execute -> has error", e);
        }
        return result;
    }

}