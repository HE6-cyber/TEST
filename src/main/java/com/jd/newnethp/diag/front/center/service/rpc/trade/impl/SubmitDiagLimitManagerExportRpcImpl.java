package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitExistDiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagLimitParam;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagServiceLimitParam;
import com.jd.newnethp.trade.center.export.core.service.limit.SubmitDiagLimitManagerExport;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author liliting1
 * @Date 2023/9/26
 * @Description:
 * @Version 1.0
 */
@Service
public class SubmitDiagLimitManagerExportRpcImpl  implements SubmitDiagLimitManagerExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private SubmitDiagLimitManagerExport submitDiagLimitManagerExport;
    @Override
    public SubmitDiagLimit querySubmitDiagLimit(SubmitDiagLimitParam param) {
        try {
            logger.info("SubmitDiagLimitManagerExportRpcImpl#querySubmitDiagLimit -> param:{}", JsonUtil.toJSONString(param));
            Result<SubmitDiagLimit> submitDiagLimitResult = submitDiagLimitManagerExport.querySubmitDiagLimit(param, ClientUtil.buildNhpClientInfo());
            logger.info("SubmitDiagLimitManagerExportRpcImpl#querySubmitDiagLimit -> result:{}", JsonUtil.toJSONString(submitDiagLimitResult));
            if (submitDiagLimitResult != null && BusinessErrorCode.SUCCESS.getCode().equals(submitDiagLimitResult.getCode()) && submitDiagLimitResult.getData() != null) {
                return submitDiagLimitResult.getData();
            }
        } catch (Exception e) {
            logger.error("SubmitDiagLimitManagerExportRpcImpl#querySubmitDiagLimit -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GETQUICKSHOWSKUINFO_KEY, System.currentTimeMillis(),
                    String.format("SubmitDiagLimitManagerExportRpc.querySubmitDiagLimit(查询用户提单信息异常),limitScene=%s",param.getBusinessScene()));
        }
        return  null;
    }

    @Override
    public List<SubmitExistDiagInfoDTO> queryServiceDiagLimit(SubmitDiagServiceLimitParam param) {
        try {
            logger.info("SubmitDiagLimitManagerExportRpcImpl#queryServiceDiagLimit -> param:{}", JsonUtil.toJSONString(param));
            Result<List<SubmitExistDiagInfoDTO>> result = submitDiagLimitManagerExport.queryServiceDiagLimit(param, ClientUtil.buildNhpClientInfo());
            logger.info("SubmitDiagLimitManagerExportRpcImpl#queryServiceDiagLimit -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("SubmitDiagLimitManagerExportRpcImpl#queryServiceDiagLimit -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GETQUICKSHOWSKUINFO_KEY, System.currentTimeMillis(),
                    String.format("SubmitDiagLimitManagerExportRpc.queryServiceDiagLimit(查询用户提单信息异常),limitScene=%s",param.getBusinessScene()));
        }
        return  null;
    }
}
