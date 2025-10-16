package com.jd.newnethp.diag.front.center.service.rpc.careplan.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.careplan.CarePlanExportRpc;
import com.jdh.user.front.jsf.export.CarePlanExport;
import com.jdh.user.front.jsf.export.dto.ClientInfo;
import com.jdh.user.front.jsf.export.dto.GenerateCarePlanParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CarePlanExportRpcImpl implements CarePlanExportRpc {

    private static final Logger logger = LogUtil.getLogger(CarePlanExportRpc.class);


    @Autowired
    private CarePlanExport carePlanExport;


    @Override
    public Long generateCarePlan(String userPin, String queryCondition, Integer queryType) {
        try {
            GenerateCarePlanParamDTO generateCarePlanParamDTO = new GenerateCarePlanParamDTO();
            generateCarePlanParamDTO.setUserPin(userPin);
            generateCarePlanParamDTO.setQueryCondition(queryCondition);
            generateCarePlanParamDTO.setQueryType(queryType);
            ClientInfo var2 = ClientUtil.buildUserFrontClientInfo();
            logger.info("CarePlanExportRpcImpl->generateCarePlan generateCarePlanParamDTO={},ClientInfo={}", JsonUtil.toJSONStringWithDateFormat(generateCarePlanParamDTO),JsonUtil.toJSONStringWithDateFormat(var2));
            Result<Long> result = carePlanExport.generateCarePlan(generateCarePlanParamDTO,var2);
            logger.info("CarePlanExportRpcImpl->generateCarePlan,result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIds error, 获取就医规划异常", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }


    }
}
