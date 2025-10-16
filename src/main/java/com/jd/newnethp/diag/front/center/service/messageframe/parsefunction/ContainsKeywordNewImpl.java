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
 * 取消原因[#ContainsKeywordNew{doctorId, doctorIdBlackListDuccKey, diseaseDesc, diseaseDescKeyWordsDuccKey}]
 *
 * @author chenweixu3
 * @date 2021-07-02 16:40
 */
@Slf4j
@Service("ParseFunction_ContainsKeywordNew")
public class ContainsKeywordNewImpl implements ParseFunction {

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
            if (paramsList.length != 4) {
                return result;
            }
            String doctorId = paramsList[0];
            String doctorIdBlackListDuccKey = paramsList[1];
            String diseaseDesc = paramsList[2];
            String diseaseDescKeyWordsDuccKey = paramsList[3];
            if (StringUtil.hasBlank(doctorId, doctorIdBlackListDuccKey, diseaseDesc, diseaseDescKeyWordsDuccKey)) {
                return result;
            }
            if (duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, doctorIdBlackListDuccKey, doctorId)) {
                return result;
            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, diseaseDescKeyWordsDuccKey, "");
            String[] keywordList = stringConfig.split(",");
            for (String keyword : keywordList) {
                if (diseaseDesc.contains(keyword)) {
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