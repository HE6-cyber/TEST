package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.review.center.export.dto.PreDiagConfigDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/4 21:42
 */
public interface PreDiagConfigurationDataExportRpc {

    PreDiagConfigDTO getConfigurationData(PreDiagConfigDTO preDiagConfigDTO);
}
