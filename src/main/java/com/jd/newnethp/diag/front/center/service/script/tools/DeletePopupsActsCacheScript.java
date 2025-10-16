package com.jd.newnethp.diag.front.center.service.script.tools;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 清除预问诊进行中问诊单条幅缓存工具
 * <p>
 * 用来解决用户在预发下单导致生产环境缓存未更新问题
 * 在vega脚本平台直接使用调试脚本功能，输入参数格式：{"userPin":"hyxinren050"}
 * @author pengdeman
 */
public class DeletePopupsActsCacheScript extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {

        String userPin = (String) binding.getVariable("userPin");
        if (StringUtil.isBlank(userPin)) {
            logger.error("DeletePopupsActsCacheScript userPin is null");
            return "userPin is null";
        }
        String cacheKey = RedisConstant.USER_DIAG_CACHE + userPin;
        boolean deleteResult = jimRedisService.del(cacheKey);
        logger.info("DeletePopupsActsCacheScript deleteResult:{}, cacheKey:{}", deleteResult, cacheKey);

        return "deleteResult ：" + deleteResult;
    }
}
