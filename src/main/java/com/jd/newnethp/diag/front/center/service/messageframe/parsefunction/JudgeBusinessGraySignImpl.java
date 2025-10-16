package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 判断businessGraySign的某个位置上的值是否等于传入[#JudgeBusinessGraySign{businessGraySign，从右向左第几位，预期值}]
 *
 * @author chenweixu3
 * @date 2021-07-01 10:40
 */
@Service("ParseFunction_JudgeBusinessGraySign")
public class JudgeBusinessGraySignImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(JudgeBusinessGraySignImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "parsefunctionimpl.JudgeBusinessGraySignImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        try {
            List<String> paramsList = Arrays.asList(param.split(","));
            if (CollectionUtils.isEmpty(paramsList) || paramsList.size() != 3) {
                logger.info("JudgeBusinessGraySignImpl#execute -> 参数错误");
                return Boolean.FALSE.toString();
            }
            char[] target = paramsList.get(0).toCharArray();
            int index = target.length - Integer.parseInt(paramsList.get(1));
            String expect = paramsList.get(2);
            String value = String.valueOf(target[index]);
            boolean equals = expect.equals(value);
            return equals ? Boolean.TRUE.toString() : Boolean.FALSE.toString();
        } catch (Exception e) {
            logger.error("JudgeBusinessGraySignImpl#execute -> has error", e);
        }
        return Boolean.FALSE.toString();
    }

    public static void main(String[] args) {
        String param = "000001,1,2";
        List<String> paramsList = Arrays.asList(param.split(","));
        if (CollectionUtils.isEmpty(paramsList) || paramsList.size() != 3) {
            System.out.println("参数错误");
        }
        char[] target = paramsList.get(0).toCharArray();
        int index = target.length - Integer.parseInt(paramsList.get(1));
        String expect = paramsList.get(2);
        String value = String.valueOf(target[index]);
        boolean equals = expect.equals(value);
        System.out.println(equals);
    }

}