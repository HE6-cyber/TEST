package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.springframework.stereotype.Service;

/**
 * @author xuhongxia18
 * @date 2022/8/30
 */
@Service("ParseFunction_DateHandle")
public class ParseDateHandleImpl implements ParseFunction {

    @Override
    public String execute(String param, String s1) {
        return DateUtil.parseDateHourAndMinute(param);
    }
}

