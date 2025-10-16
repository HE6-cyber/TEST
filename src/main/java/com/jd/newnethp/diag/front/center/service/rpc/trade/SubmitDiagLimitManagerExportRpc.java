package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitExistDiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagLimitParam;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagServiceLimitParam;

import java.util.List;

/**
 * @Author liliting1
 * @Date 2023/9/26
 * @Description:
 * @Version 1.0
 */
public interface SubmitDiagLimitManagerExportRpc {
    SubmitDiagLimit querySubmitDiagLimit(SubmitDiagLimitParam param );

    /**
     * 提单类型冲突的订单列表
     * @param param
     * @return
     */
    List<SubmitExistDiagInfoDTO> queryServiceDiagLimit(SubmitDiagServiceLimitParam param );
}
