package com.jd.newnethp.diag.front.center.service.rightspackage.impl;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.service.EntityCardExchangeApiService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rightspackage.EntityCardExchangeApiServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2025/8/21
 * @Description: 服务包相关
 * @Version 1.0
 */
@Service("entityCardExchangeApiServiceRpc")
public class EntityCardExchangeApiServiceRpcImpl implements EntityCardExchangeApiServiceRpc {

    /**
     * logger
     */
    private final static Logger logger = LogUtil.getLogger(EntityCardExchangeApiServiceRpcImpl.class);

    @Resource
    private EntityCardExchangeApiService entityCardExchangeApiService;


    /**
     * 查询服务包详情数据
     * @param packageRecordId
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center.method.EntityCardExchangeApiServiceRpcImpl.queryServicePackageDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserServicePackageDTO queryServicePackageDetail(Long packageRecordId,String userPin) {
        logger.info("EntityCardExchangeApiService-->queryServicePackageDetail,packageId={}",  packageRecordId);
        Map<String,String> paramMap  = new HashMap<>();
        paramMap.put("pin",userPin);
        Map map = new HashMap();
        map.put("recordId",packageRecordId);
        paramMap.put("body",JsonUtil.toJSONString(map));
        //{"channel":-1,"recordId":"176014255194114"}
        JsfResult<UserServicePackageDTO> userServicePackageDTOJsfResult = entityCardExchangeApiService.queryServicePackageDetail(paramMap);
        logger.info("EntityCardExchangeApiService-->queryServicePackageDetail,result={}", JsonUtil.toJSONString(userServicePackageDTOJsfResult));
        if(userServicePackageDTOJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(userServicePackageDTOJsfResult.getCode())){
            return userServicePackageDTOJsfResult.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }


}
