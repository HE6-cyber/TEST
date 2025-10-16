package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RobotShopGuideSearchExportRpc;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.knowledge.base.client.shop.RobotShopGuideSearchExport;
import com.jdh.knowledge.base.client.shop.dto.OperationProductDTO;
import com.jdh.knowledge.base.client.shop.param.OperationSkuParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author houkaifan.1
 * @description: sku导购检索
 * @date 2025/09/19 13:02
 */
@Slf4j
@Service
public class RobotShopGuideSearchExportRpcImpl implements RobotShopGuideSearchExportRpc {


    @Autowired
    private RobotShopGuideSearchExport robotShopGuideSearchExport;

    @Override
    public List<OperationProductDTO> getOperationSku(OperationSkuParam operationParam) {
        log.info("RobotShopGuideSearchExportRpcImpl.getOperationSku param={}", JsonUtil.toJSONString(operationParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.screen.impl.RobotShopGuideSearchExportRpcImpl.getOperationSku");
        try {
            JsfResult<List<OperationProductDTO>> jsfResult = robotShopGuideSearchExport.getOperationSku(operationParam);
            log.info("RobotShopGuideSearchExportRpcImpl.getOperationSku result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() ||Objects.isNull(jsfResult.getData())){
                return new ArrayList<>();
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("RobotShopGuideSearchExportRpcImpl.getOperationSku ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
