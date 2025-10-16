package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 特殊字符替换[#ReplaceSpecialCharacter{${doctorInfo.goodAt}}]
 *
 * @author chenweixu3
 * @date 2021-07-02 16:40
 */
@Service("ParseFunction_ReplaceSpecialCharacter")
public class ReplaceSpecialCharacterImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ReplaceSpecialCharacterImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "messageframe.parsefunctionimpl.ReplaceSpecialCharacterImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        logger.debug("ReplaceSpecialCharacterImpl#execute -> param={}, paramMap={}", param, paramMap);
        String result = param;
        try {
            result = result.replaceAll("\n", "");
            result = result.replaceAll("\r", "");
            if (result.contains("\\n")) {
                result = result.replaceAll("\\\\n", "");
            }
            if (result.contains("\"")) {
                result = result.replaceAll("\"", "");
            }
            if (result.contains(">")) {
                result = result.replaceAll(">", "");
            }
            if (result.contains("<")) {
                result = result.replaceAll("<", "");
            }
            if (result.contains("&")) {
                result = result.replaceAll("&", "");
            }
            if (result.contains("‘")) {
                result = result.replaceAll("‘", "");
            }
            if (result.contains("\\")) {
                result = result.replaceAll("\\\\", "");
            }
            if (result.contains("/")) {
                result = result.replaceAll("/", "");
            }
        } catch (Exception e) {
            logger.error("CancelReasonCodeEnumImpl#execute -> has error", e);
        }
        logger.debug("ReplaceSpecialCharacterImpl#execute -> result={}", result);
        return result;
    }

    public static void main(String[] args) {
        String s = "><&‘\"\\/擅长：全科医生执行全科医疗的卫生服务。" +
                "\r" +
                "\n" +
                "全科医生一般是以门诊形式处理常见病、多发病及一般急症的多面手•••••。\n" +
                "\n" +
                "全科医生具有独特的态度、技能和知识，使其具有资格向家庭的每个成员提供连续性和综合性的医疗...";
        System.out.println(s);
        ParseFunction pf = new ReplaceSpecialCharacterImpl();
        String res = pf.execute(s,null);
        System.out.println(JsonUtil.toJSONString(res));
    }

}