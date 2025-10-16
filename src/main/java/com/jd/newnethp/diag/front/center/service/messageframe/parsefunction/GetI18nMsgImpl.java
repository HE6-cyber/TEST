package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.LocaleResource;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * 国际化[#GetI18nMsg{xxx,${diagInfo.Locale}}]
 *
 * @author chenweixu3
 * @date 2021-06-29 17:55
 */
@Service("ParseFunction_GetI18nMsg")
public class GetI18nMsgImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(GetI18nMsgImpl.class);


    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.GetI18nMsgImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = null;
        try {
            String[] params = param.split(",");
            if (params.length == 2) {
                String source = params[0];
                String localeStr = params[1];
                if (!StringUtil.hasBlank(source, localeStr)) {
                    String[] localeStrSplit = localeStr.split("-");
                    if (localeStrSplit.length == 2) {
                        Locale locale = new Locale(localeStrSplit[0], localeStrSplit[1]);
                        result = LocaleResource.getI18nMsg(source, locale);
                    }
                }
            }
            if (StringUtil.isBlank(result)) {
                result = StringUtil.isNotBlank(params[0]) ? params[0] : "";
            }
        } catch (Exception e) {
            logger.error("GetI18nMsgImpl#execute -> has error", e);
        }
        return result;
    }

}