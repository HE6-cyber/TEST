package com.jd.newnethp.diag.front.center.service.rpc.order.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagOrderSkuExportRpc;
import com.jd.newnethp.order.center.query.export.DiagOrderSkuExport;
import com.jd.newnethp.order.center.query.export.model.DiagOrderSkuDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagOrderSkuListParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 查询订单sku服务
 *
 * @author dupenglun
 * @date 2022-01-19 21:52
 */
@Slf4j
@Service
public class DiagOrderSkuExportRpcImpl implements DiagOrderSkuExportRpc {


    /**
     * 查询订单sku
     */
    @Resource
    private DiagOrderSkuExport diagOrderSkuExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center.method.DiagOrderSkuExportRpcImpl.queryDiagOrderSkuList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOrderSkuDTO> queryDiagOrderSkuList(QueryDiagOrderSkuListParam queryDiagOrderSkuListParam) {
        try {
            log.info("DiagOrderSkuExportRpcImpl-->queryDiagOrderSkuList before|queryDiagOrderSkuListParam={}", JsonUtil.toJSONString(queryDiagOrderSkuListParam));
            JsfResult<List<DiagOrderSkuDTO>> result = diagOrderSkuExport.queryDiagOrderSkuList(queryDiagOrderSkuListParam, RxClientUtil.getNhpClientInfo());
            log.info("DiagOrderSkuExportRpcImpl-->queryDiagOrderSkuList after|result={}", JsonUtil.toJSONString(result));
            if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            } else {
                log.error("DiagOrderSkuExportRpcImpl-->queryDiagOrderSkuList，调用异常！");
            }
        } catch (Throwable t) {
            log.error("DiagOrderSkuExportRpcImpl-->queryDiagOrderSkuList error ", t);
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        return null;
    }
}
