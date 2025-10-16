package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.impl;

import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;
import com.jd.health.medical.examination.export.service.CheckExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.CheckReportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 主站检验单套餐接口
 *
 * @author dupenglun
 * @date 2020-09-27 14:11
 */
@Service
public class CheckReportRPCImpl implements CheckReportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 主站-检验单相关接口
     */
    @Autowired
    private CheckExportService checkExportService;

    @Override
    public List<CheckGroupDTO> queryCheckGroupByNo(QueryCheckGroupSkuParam param) {
        logger.info("CheckReportRPCImpl-->queryCheckGroupByNo rpc queryCheckGroupSkuParam={}", JsonUtil.toJSONString(param));
        List<CheckGroupDTO> checkGroupDTOS = new ArrayList<>();
        try {
            JsfResult<List<CheckGroupDTO>> result =  checkExportService.queryCheckGroupByNo(param);
            logger.info("CheckReportRPCImpl-->queryCheckGroupByNo rpc result={}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                checkGroupDTOS =  result.getData();
            }
        } catch (Throwable e) {
            logger.error("CheckReportRPCImpl-->queryCheckGroupByNo,error", e);
        }
        logger.info("CheckReportRPCImpl-->queryCheckGroupByNo rpc checkGroupDTOS={}", JsonUtil.toJSONString(checkGroupDTOS));
        return checkGroupDTOS;
    }
}
