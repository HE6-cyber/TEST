package com.jd.newnethp.diag.front.center.service.commonlist.modulecheck.impl;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.CheckConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleCheckConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.modulecheck.ParamChecker;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 通用参数校验器
 * @author chenweixu3
 * @date 2023/3/21 9:10 PM
 **/
@Slf4j
@Service("commonParamChecker")
public class CommonParamChecker implements ParamChecker {

    @Override
    @JProfiler(jKey = "ParamChecker.CommonParamChecker", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void checkParam(ModuleCheckConfig moduleCheckConfig, ListBaseContext context) {
        log.debug("CommonParamChecker#checkParam -> moduleCheckConfig={}, context={}", JsonUtil.toJSONString(moduleCheckConfig), JsonUtil.toJSONString(context));
        if (Objects.isNull(context) || Objects.isNull(moduleCheckConfig) || CollectionUtil.isEmpty(moduleCheckConfig.getCheckList())) {
            return;
        }
        List<CheckConfig> checkList = moduleCheckConfig.getCheckList();
        checkList.forEach(checkConfig -> {
            Integer checkType = checkConfig.getCheckType();
            String checkRuleEl = checkConfig.getCheckRuleEl();
            Map<String, Object> tempMap = null;
            if (Objects.equals(checkType, 1)) {
                // 前端入参
                tempMap = context.getPageParam();
            } else if(Objects.equals(checkType, 2)) {
                // 扩展参数
                tempMap = context.getContextParam();
            } else {
                return;
            }
            boolean result = (Boolean) AviatorEvaluator.execute(checkRuleEl, tempMap, true);
            log.info("CommonParamChecker#checkParam -> checkRuleEl={}, value={}, result={}", checkRuleEl, JsonUtil.toJSONString(tempMap), result);
            if (result) {
                if (StringUtil.isBlank(checkConfig.getErrorCode())) {
                    throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
                }
                RpcResultErrorCode rpcResultErrorCode = new RpcResultErrorCode(checkConfig.getErrorCode(), checkConfig.getErrorMsg());
                throw new BusinessException(rpcResultErrorCode);
            }
        });
    }

}