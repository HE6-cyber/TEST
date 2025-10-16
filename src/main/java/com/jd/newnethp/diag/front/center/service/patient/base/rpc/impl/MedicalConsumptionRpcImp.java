package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;
import com.jd.health.medical.examination.export.service.CheckExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.MedicalConsumptionRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 消费医疗接口实现
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:51
 */
@Service
public class MedicalConsumptionRpcImp implements MedicalConsumptionRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 查看检验单服务是否有货
     */
    @Resource
    private CheckExportService checkExportService;
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-CheckExportService.queryCheckGroupByNo", mState = {JProEnum.TP})
    public List<CheckGroupDTO> queryCheckGroupByNo(QueryCheckGroupSkuParam queryCheckGroupSkuParam) {
        logger.info("MedicalConsumptionRpcImp-->queryCheckGroupByNo listJsfResult={}", JsonUtil.toJSONString(queryCheckGroupSkuParam));
        JsfResult<List<CheckGroupDTO>> listJsfResult = checkExportService.queryCheckGroupByNo(queryCheckGroupSkuParam);
        logger.info("MedicalConsumptionRpcImp-->queryCheckGroupByNo listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
        if(listJsfResult!=null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && CollectionUtil.isNotEmpty(listJsfResult.getData())){
            return listJsfResult.getData();
        }
        return null;
    }
}
