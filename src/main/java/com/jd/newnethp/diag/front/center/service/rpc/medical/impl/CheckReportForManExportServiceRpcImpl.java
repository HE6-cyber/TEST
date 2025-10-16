package com.jd.newnethp.diag.front.center.service.rpc.medical.impl;

import com.jd.health.medical.examination.export.dto.CheckReportUrlDTO;
import com.jd.health.medical.examination.export.param.QueryCheckReportParam;
import com.jd.health.medical.examination.export.service.CheckReportForManExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.medical.CheckReportForManExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述 获取报告列表
 * author zhangshaodi
 *
 * @date 2021/7/1 21:12
 */
@Service
public class CheckReportForManExportServiceRpcImpl implements CheckReportForManExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private CheckReportForManExportService checkReportForManExportService;
    @Override
    @JProfiler(jKey = "rpc.medical.CheckReportForManExportServiceRpcImpl.getCheckReportByOrderIdReportIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CheckReportUrlDTO> getCheckReportByOrderIdReportIds(String userPin,List<String> reportIds) {

        QueryCheckReportParam queryCheckReportParam = new QueryCheckReportParam();
        queryCheckReportParam.setPin(userPin);
        queryCheckReportParam.setReportIds(reportIds);
        logger.info("CheckReportForManExportServiceRpcImpl-->getCheckReportByOrderIdReportIds param:{}", JsonUtil.toJSONString(queryCheckReportParam));
        JsfResult<List<CheckReportUrlDTO>> result = checkReportForManExportService.getCheckReportByOrderIdReportIds(queryCheckReportParam);
        logger.info("CheckReportForManExportServiceRpcImpl-->getCheckReportByOrderIdReportIds result:{}", JsonUtil.toJSONString(result));

        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }
}
