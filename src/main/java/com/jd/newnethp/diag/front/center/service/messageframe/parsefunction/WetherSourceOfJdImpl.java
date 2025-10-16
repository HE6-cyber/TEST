package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 消息系统有个老逻辑，当作一个函数 com.jd.newnethp.diag.message.center.service.util.DiagSourceCheckUtil#whetherSourceOfJd
 *
 * @author liujiangshan
 * @date 2022-02-23 16:40
 */
@Service("ParseFunction_ifSourceOfJd")
public class WetherSourceOfJdImpl implements ParseFunction {

    /**
     * 原有的默认配置
     */
    public static List<String> DEFAULT_SOURCE_LIST = new ArrayList<String>(Arrays.asList("1", "5", "7", "8", "11", "9", "10", "12", "15", "13", "14", "17"));

    @Autowired
    private DuccUtil duccUtil;
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(WetherSourceOfJdImpl.class);

    /**
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunction.WetherSourceOfJdImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        if (StringUtils.isEmpty(param)) {
            return String.valueOf(false);
        }
        try {
            boolean result = duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.WETHER_SOURCE_OF_JD_KEY, param);
            if (!result) {
                logger.info("WetherSourceOfJdImpl#execute,不是京东来源");
            }
            return String.valueOf(result);
        } catch (Exception e) {
            logger.error("WetherSourceOfJdImpl#execute -> has error", e);
        }
        //抛出异常走原有逻辑
        boolean result = DEFAULT_SOURCE_LIST.contains(param);
        logger.info("WetherSourceOfJdImpl#execute,走降级逻辑,结果:{}", result);
        return String.valueOf(result);
    }


}