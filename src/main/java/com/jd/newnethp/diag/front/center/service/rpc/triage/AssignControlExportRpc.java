package com.jd.newnethp.diag.front.center.service.rpc.triage;

import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;

import java.util.List;

/**
 * Created with JD.com
 * Description:用户隐私配置RPC
 *
 * @author: zhaohuimiao1
 * @date: 2021/10/12
 * @time: 11:13
 */
public interface AssignControlExportRpc {

    /**
     * 查询分诊职业配置
     * @param assignControlQueryDTO
     * @return
     */
    AssignControlDetailQueryResDTO queryControl(AssignControlQueryDTO assignControlQueryDTO);

}
