package com.jd.newnethp.diag.front.center.service.rpc.bositengGame;

import com.jd.healthy.amos.patient.service.export.base.result.JsfResult;
import com.jd.healthy.amos.patient.service.export.diag.domain.dto.ExternalConnectorDTO;
import com.jd.healthy.amos.patient.service.export.diag.service.ExternalConnectorServiceExport;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Classname ExternalConnectorServiceExportRpcImpl
 * @Description 博斯腾训练数据
 * @Date 2024/3/18 6:04 下午
 * @Created by xuheng
 */
@Service
public class ExternalConnectorServiceExportRpcImpl implements ExternalConnectorServiceExportRpc{
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ExternalConnectorServiceExport externalConnectorServiceExport;
    @Override
    @JProfiler(jKey = "FC-rpc-ExternalConnectorServiceExportRpcImpl.externalConnectorApi", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean externalConnectorApi(ExternalConnectorDTO request) {
        logger.info("ExternalConnectorServiceExportRpcImpl->externalConnectorApi,param={}", JsonUtil.toJSONString(request));
        if (!checkParam(request)){
            return false;
        }
        try {
            JsfResult<Object> result = externalConnectorServiceExport.externalConnectorApi(request);
            logger.info("ExternalConnectorServiceExportRpcImpl->externalConnectorApi,result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
                return true;
            }
        } catch (Exception e) {
            logger.error("ExternalConnectorServiceExportRpcImpl->externalConnectorApi,param={},e", JsonUtil.toJSONString(request),e);
        }
        return false;
    }


    /**
     * 参数校验
     *
     * @param request 请求参数
     */
    private boolean checkParam(ExternalConnectorDTO request) {
        if (request == null || StringUtils.isBlank(request.getFunctionId()) || StringUtils.isBlank(request.getBody())) {
            return false;
        }
        return true;
    }
}
