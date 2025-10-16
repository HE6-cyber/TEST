package com.jd.newnethp.diag.front.center.service.rpc.benefical;

import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;

/**
 * 根据权益项ID和用户pin查询问诊单信息
 * @author lijingyi30
 * @date 2022-10-24 20:47
 */
public interface RightItemDiagInfoExportServiceRpc {

    DiagInfoDTO queryLastDiagInfoByBeneficialId(String userPin, Long benefitId);
}
