package com.jd.newnethp.diag.front.center.service.exceptionhandle.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.ExceptionCodeCastParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionCodeCastService;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 异常码转换
 * author zhangshaodi
 *
 * @date 2022/7/27 09:47
 */
@Service
public class ExceptionCodeCastServiceImpl implements ExceptionCodeCastService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Resource
    DuccUtil duccUtil;
    @Override
    public JsfResult exceptionCodeCastByErrorCode(ExceptionCodeCastParam exceptionCodeCastParam) {
        if(Objects.isNull(exceptionCodeCastParam)){
            return JsfResultUtil.buildJsfResult(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        ErrorCode errorCode = exceptionCodeCastParam.getErrorCode();
        String method = exceptionCodeCastParam.getMethod();
        if(errorCode == null){
            return JsfResultUtil.buildJsfResult(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        String exceptionCodeCastConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXCEPTION_CODE_CAST_CONFIG,"");
        if(StringUtil.isBlank(method) || StringUtil.isBlank(exceptionCodeCastConfig)){
            return JsfResultUtil.buildJsfResult(errorCode);
        }

        JSONObject configJsonObject = JsonUtil.parseObject(exceptionCodeCastConfig);
        if(configJsonObject == null){
            return JsfResultUtil.buildJsfResult(errorCode);
        }
        if(StringUtil.isNotBlank(exceptionCodeCastParam.getExtendScene())){
            JSONObject methodSceneConfig = configJsonObject.getJSONObject(method+"_"+exceptionCodeCastParam.getExtendScene());
            if(Objects.nonNull(methodSceneConfig) && StringUtil.isNotBlank(methodSceneConfig.getString(errorCode.getCode()))){
                return buildJsfResult(errorCode.getCode(),methodSceneConfig.getString(errorCode.getCode()));
            }
        }
        JSONObject jsonObject = configJsonObject.getJSONObject(method);
        if(jsonObject == null){
            return JsfResultUtil.buildJsfResult(errorCode);
        }
        String desc = jsonObject.getString(errorCode.getCode());
        if(StringUtil.isBlank(desc)){
            return JsfResultUtil.buildJsfResult(errorCode);
        }
        return buildJsfResult(errorCode.getCode(),desc);
    }



    public JsfResult buildJsfResult(String code,String desc){
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode(code);
        jsfResult.setMsg(desc);
        logger.info("ExceptionCodeCastServiceImpl jsfResult={}",JsonUtil.toJSONString(jsfResult));
        return jsfResult;
    }
}
