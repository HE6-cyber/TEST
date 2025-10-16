package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO;
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonQueryPropDTO;

import java.util.List;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2024/3/8
 * @Description:
 * @Version 1.0
 */
public interface BusinessConfigCommonExportRpc {

    Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> queryPropByConfigId(BusinessConfigCommonQueryPropDTO businessConfigCommonQueryPropDTO);
}
