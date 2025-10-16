package com.jd.newnethp.diag.front.center.service.exceptionhandle.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionCodeIgnoreService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 异常码忽略
 * author zhangshaodi
 *
 * @date 2022/8/3 10:29
 */
@Service
public class ExceptionCodeIgnoreServiceImpl implements ExceptionCodeIgnoreService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean exceptionCodeIgnoreByErrorCode(String method, ErrorCode errorCode) {
        if(StringUtil.isBlank(method) || errorCode == null){
            return false;
        }
        String exceptionCodeCastConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXCEPTION_CODE_IGNORE_CONFIG,"");
        if(StringUtil.isBlank(exceptionCodeCastConfig)){
            return false;
        }

        Map<String, List<String>> stringListMap = JsonUtil.parseObject(exceptionCodeCastConfig, new TypeReference<Map<String, List<String>>>() {});
        List<String> exceptionCode = stringListMap.get(method);
        if (CollectionUtil.isEmpty(exceptionCode)){
            return false;
        }
        if(exceptionCode.contains(errorCode.getCode())){
            logger.info("ExceptionCodeIgnoreServiceImpl method={} ignore errorCode={}",method,errorCode.getCode());
            return true;
        }
        return false;
    }
}
