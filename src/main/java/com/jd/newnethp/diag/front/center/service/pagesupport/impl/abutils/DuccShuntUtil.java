package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ducc分流工具
 *
 * @author liyong528
 * @date 2020-04-13
 */
@Component
public class DuccShuntUtil {
    /**
     * logger
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * duccConfig
     */
    @Resource
    private DuccUtil duccUtil;

    /**
     * 默认分入流量比 1/1000
     */
    private static final Integer DEFAULT_SHUNT_PROPORTION = 1;

    /**
     * 全流量线
     */
    private static final Integer FULL_FLOW_LINE = 1000;

    /**
     * 0流量线
     */
    private static final Integer ZERO_FLOW_LINE = 0;

    /**
     * 分流规则
     * @return true-分流, false-不分流
     */
    public boolean shuntRule(DuccShuntParam duccShuntParam, String pin, String caseName){
        logger.debug("DuccShuntUtil -> shuntRule, duccShuntParam={}", JsonUtil.toJSONString(duccShuntParam));
        if (duccShuntParam == null){
            return false;
        }

        // 分流开关
        if (!duccShuntParam.isSwitchStatus()){
            return false;
        }

        // pin为空，不分流
        if (StringUtil.isBlank(pin)){
            return false;
        }

        // 在pin黑名单内，不分流
        if (duccUtil.hasUccConfigByValue(duccShuntParam.getPinBlackList(), pin)){
            return false;
        }

        // 不在case白名单内，不分流
        if (!duccUtil.hasUccConfigByValue(duccShuntParam.getCaseWhiteList(), caseName)){
            return false;
        }

        // 在case白明单，且在pin白名单内，分流
        if (duccUtil.hasUccConfigByValue(duccShuntParam.getPinWhiteList(),pin) && duccUtil.hasUccConfigByValue(duccShuntParam.getCaseWhiteList(),caseName)){
            return true;
        }

        // 在分流比例内，分流
        Integer shuntProportionInteger = getInteger(duccShuntParam.getShuntProportion());
        if (shuntProportionInteger == null){
            shuntProportionInteger = DEFAULT_SHUNT_PROPORTION;
        }
        if (shuntProportionInteger <= ZERO_FLOW_LINE){
            return false;
        }
        if (FULL_FLOW_LINE.compareTo(shuntProportionInteger) <= 0){
            return true;
        }
        int remainder = shuntProportionInteger % FULL_FLOW_LINE.intValue();
        if (remainder == ZERO_FLOW_LINE.intValue()){
            return true;
        }
        if (Math.abs(pin.hashCode()) % FULL_FLOW_LINE <= remainder){
            return true;
        } else{
            return false;
        }
    }

    /**
     * 获取数值
     * @return
     */
    public Integer getInteger(String key) {
        try {
            if(StringUtil.isNotBlank(key)) {
                return Integer.valueOf(key);
            }
        } catch (Exception e) {
            logger.error("com.jd.nethp.doctor.side.front.common.utils.DuccShuntUtil.getInteger error,return null. key={}",key,e);
        }
        return null;
    }
}
