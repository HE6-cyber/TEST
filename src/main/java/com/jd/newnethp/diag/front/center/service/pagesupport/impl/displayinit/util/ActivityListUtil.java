package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 义诊工具集
 * @author zhangkai317
 * 2022年07月26日14:05:00
 */
@Component
public class ActivityListUtil {


    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private JimRedisService jimRedisService;


    /**
     *
     * @param userPin
     * @param doctorId
     * @return 0:没有次数 1:都有次数,2:与医生当月有次数,3:当天有次数
     */
    public LimitExplain checkLimit(String userPin,Long doctorId){
        //先查看缓存是否有
        String monthLimitKey = userPin+"-"+doctorId+ FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
        String dayLimitKey = userPin+FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
        String monthLimit = jimRedisService.get(monthLimitKey);
        String dayLimit = jimRedisService.get(dayLimitKey);
        logger.info("ActivityListUtil-->checkMonthLimit,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}",
                monthLimitKey, dayLimitKey,monthLimit, dayLimit);
        // 为空数据未初始化,都有
        if(StringUtils.isEmpty(monthLimit) && StringUtils.isEmpty(dayLimit)){
            return LimitExplain.ALL_HAVE;
        }
        // 当天有无次数 true 有 false 无
        boolean day = StringUtils.isEmpty(dayLimit) || (!StringUtils.isEmpty(dayLimit) && Integer.parseInt(dayLimit) > 0);
        // 当月与该医生有无次数 true 有 false 无
        boolean month = StringUtils.isEmpty(monthLimit) || (!StringUtils.isEmpty(monthLimit) && Integer.parseInt(monthLimit) > 0);
        if(day && month){
            return LimitExplain.ALL_HAVE;
        }
        // 当天有,当月没有
        if(day){
            return LimitExplain.DAY_HAVE_MONTH_NO;
        }
        // 当月有,当天没有
        if(month){
           return LimitExplain.MONTH_HAVE_DAY_NO;
        }
        return LimitExplain.ALL_NO;
    }

    public enum LimitExplain{
        ALL_NO(0,"没有义诊次数"),
        ALL_HAVE(1,"有义诊次数"),
        MONTH_HAVE_DAY_NO(2,"医生维度当月有次数,患者维度当日没有次数"),
        DAY_HAVE_MONTH_NO(3,"医生维度当月没有次数,患者维度当日有次数"),
        ;
        private Integer key;

        private String desc;

        LimitExplain(Integer key, String desc) {
            this.key = key;
            this.desc = desc;
        }

        public Integer getKey() {
            return key;
        }
    }
}
