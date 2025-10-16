package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;

import java.util.List;

/**
 * 主站检验单套餐接口
 *
 * @author dupenglun
 * @date 2020-09-27 14:10
 */
public interface CheckReportRpc {

    List<CheckGroupDTO> queryCheckGroupByNo(QueryCheckGroupSkuParam param);
}
