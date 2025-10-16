package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jdh.knowledge.base.client.shop.dto.OperationProductDTO;
import com.jdh.knowledge.base.client.shop.param.OperationSkuParam;

import java.util.List;

public interface RobotShopGuideSearchExportRpc {

    List<OperationProductDTO> getOperationSku(OperationSkuParam operationParam);

}
