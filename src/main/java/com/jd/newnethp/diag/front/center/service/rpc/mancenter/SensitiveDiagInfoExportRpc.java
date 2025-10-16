package com.jd.newnethp.diag.front.center.service.rpc.mancenter;

import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;

/**
 * 脱敏后问诊单man端提供的jsf接口
 */
public interface SensitiveDiagInfoExportRpc {

    /**
     * 查询问诊单脱敏是否可见详情通过问诊单ID
     * @param diagId
     * @return
     */
    SensitiveEvaLuaDTO queryDiagDetailByDiagId(Long diagId);

}