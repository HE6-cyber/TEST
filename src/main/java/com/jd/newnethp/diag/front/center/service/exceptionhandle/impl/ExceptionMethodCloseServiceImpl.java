package com.jd.newnethp.diag.front.center.service.exceptionhandle.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.ExceptionMethodCloseService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;

/**
 * 异常方法关闭
 * author zhangshaodi
 *
 * @date 2022/11/14 15:42
 */
@Service
public class ExceptionMethodCloseServiceImpl implements ExceptionMethodCloseService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Boolean exceptionMethodClose(String method) {
        try {
            if(StringUtil.isBlank(method)){
                return false;
            }
            String exceptionCodeCastConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXCEPTION_METHOD_CLOSE_CONFIG,"");
            if(StringUtil.isBlank(exceptionCodeCastConfig)){
                return false;
            }

            Map<String, Boolean> stringMap = JsonUtil.parseObject(exceptionCodeCastConfig, new TypeReference<Map<String, Boolean>>() {});
            if (stringMap == null){
                return false;
            }
            if(stringMap.get(method) != null && stringMap.get(method)){
                logger.info("ExceptionMethodCloseServiceImpl method={} has closed",method);
                return true;
            }
        }catch (Exception e){
            logger.error("ExceptionMethodCloseServiceImpl exceptionMethodClose error");
        }
        return false;
    }
}
