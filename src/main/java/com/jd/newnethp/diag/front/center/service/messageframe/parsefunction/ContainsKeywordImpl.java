package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 取消原因[#ContainsKeyword{目标字符串,ducc关键字配置key}]
 *
 * @author chenweixu3
 * @date 2021-07-02 16:40
 */
@Slf4j
@Service("ParseFunction_ContainsKeyword")
public class ContainsKeywordImpl implements ParseFunction {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "front.center.service.messageframe.parsefunctionimpl.ContainsKeywordImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = Boolean.FALSE.toString();
        try {
            if (StringUtil.isBlank(param)) {
                return result;
            }
            String[] paramsList = param.split(",");
            if (paramsList.length != 2) {
                return result;
            }
            String param1 = paramsList[0];
            String param2 = paramsList[1];
            if (StringUtil.hasBlank(param1, param2)) {
                return result;
            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, param2, "");
            String[] keywordList = stringConfig.split(",");
            for (String keyword : keywordList) {
                if (param1.contains(keyword)) {
                    result = Boolean.TRUE.toString();
                    break;
                }
            }
        } catch (Exception e) {
            log.error("ContainsKeywordImpl#execute -> has error", e);
        }
        return result;
    }

}