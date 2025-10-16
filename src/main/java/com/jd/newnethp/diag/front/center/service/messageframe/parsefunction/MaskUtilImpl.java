package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 给定字符串前后保留位数后进行打码[#MaskUtil{0,1,2}]
 *
 * @author chenweixu3
 * @date 2021-07-01 10:40
 */
@Service("ParseFunction_MaskUtil")
public class MaskUtilImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(MaskUtilImpl.class);

    /**
     * 给定字符串前后保留位数后进行打码
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "messageframe.ParseFunction.MaskUtilImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            if (StringUtil.isNotBlank(param)) {
                List<String> paramsList = Arrays.asList(param.split(","));
                if (paramsList.size() == 3) {
                    String str = paramsList.get(0);
                    int startReserve = Integer.parseInt(paramsList.get(1));
                    int endReserve = Integer.parseInt(paramsList.get(2));
                    result = MaskUtil.mask(startReserve, str.length() - endReserve, str);
                }
            }
        } catch (Exception e) {
            logger.error("MaskUtilImpl->execute,error", e);
        }
        return result;
    }

}