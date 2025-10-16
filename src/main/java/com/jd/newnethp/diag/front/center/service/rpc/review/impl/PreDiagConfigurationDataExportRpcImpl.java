package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.PreDiagConfigurationDataExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.PreDiagConfigDTO;
import com.jd.newnethp.diag.review.center.export.service.PreDiagConfigurationDataExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/4 21:43
 */
@Service
public class PreDiagConfigurationDataExportRpcImpl implements PreDiagConfigurationDataExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PreDiagConfigurationDataExport preDiagConfigurationDataExport;

    @Override
    @JProfiler(jKey = "rpc.review.preDiagConfigurationDataExport.getConfigurationData", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PreDiagConfigDTO getConfigurationData(PreDiagConfigDTO preDiagConfigDTO) {

        try {
            logger.info("PreDiagConfigurationDataExportRpcImpl-->getConfigurationData userLevelDTO={}", JsonUtil.toJSONString(preDiagConfigDTO));
            Result<PreDiagConfigDTO> result = preDiagConfigurationDataExport.getConfigurationData(RxClientUtil.getRxClientDTO(null), preDiagConfigDTO);
            logger.info("PreDiagConfigurationDataExportRpcImpl-->getConfigurationData result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("PreDiagConfigurationDataExportRpcImpl-->getConfigurationData exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call preDiagConfigurationDataExport.getConfigurationData exception");
        }
        return null;
    }
}
