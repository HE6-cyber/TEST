package com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.impl;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceFunction;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 三目表达式
 * 使用示例：#TernaryExpression{1>2?1:2}
 * @author chenweixu3
 * @date 2023/3/14 9:09 PM
 **/
@Slf4j
@Service("FormatFunction_TernaryExpression")
public class TernaryExpressionImpl implements ContentReplaceFunction {

    @Override
    @JProfiler(jKey = "FormatFunction.TernaryExpressionImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param) {
        Object obj = null;
        try {
            obj = AviatorEvaluator.execute(param);
        } catch (Exception e){
            log.error("TernaryExpressionImpl#execute -> has error", e);
        }
        return obj == null ? "" : obj.toString();
    }

}
