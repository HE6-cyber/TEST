package com.jd.newnethp.diag.front.center.service.prediagguide.check;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component
public class PreDiagCurrencyCheck extends AbstractPreDiagGuideCodeCheckComponent {

    private static final Logger logger = LoggerFactory.getLogger(PreDiagCurrencyCheck.class);

    @Override
    protected void getPreDiagExecuteCheck(Map<String, Object> paramMap, ConcurrentMap<String, Object> contextMap, JSONObject config) {
        if(MapUtils.isEmpty(config)){
            return;
        }
        List<CheckConfig> checkList = config.getObject("checkList",new TypeReference<List<CheckConfig>>(){});
        if(CollectionUtil.isEmpty(checkList)){
            return;
        }
        checkList.forEach(checkConfig -> {
            Integer checkType = checkConfig.getCheckType();
            String checkRule = checkConfig.getCheckRule();
            Map<String,Object> map = null;
            // 入参校验
            if(Objects.equals(checkType,1)){
                map = paramMap;

            }else if(Objects.equals(checkType,2)){
                // 上下文数据校验
                map = contextMap;
            }
            if(MapUtils.isEmpty(map)){
                return;
            }
            boolean check = (Boolean) AviatorEvaluator.execute(checkRule,map, true);
            logger.info("PreDiagCurrencyCheck-->preDiagExecute,checkRule:{},value:{},result:{}",checkRule, JsonUtil.toJSONString(map),check);
            if(!check){
                if(StringUtil.isBlank(checkConfig.getErrorCode())){
                    throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
                }
                RpcResultErrorCode rpcResultErrorCode = new RpcResultErrorCode(checkConfig.getErrorCode(),checkConfig.getErrorMsg());
                throw new BusinessException(rpcResultErrorCode);
            }
        });
    }


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.CHECK_CURRENCY;
    }
}

@Data
class CheckConfig{
    // 校验类型
    private Integer checkType;

    private String checkRule;

    private String errorCode;

    private String errorMsg;
}
