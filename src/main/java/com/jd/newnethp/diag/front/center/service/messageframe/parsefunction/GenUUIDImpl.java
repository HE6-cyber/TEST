package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 生产UUID[#GenUUID{}]
 *
 * @author chenweixu3
 * @date 2021-09-26 14:16
 */
@Service("ParseFunction_GenUUID")
public class GenUUIDImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(GenUUIDImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.GenUUIDImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        return UUID.randomUUID().toString();
    }

}