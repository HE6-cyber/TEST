package com.jd.newnethp.diag.front.center.service.rpc.qa;

import com.jdh.content.common.dto.DiagQaDTO;

import java.util.List;

/**
 * @Author liliting1
 * @Date 2024/10/16
 * @Description:
 * @Version 1.0
 */
public interface JdhDiagQaInfoExportRpc {

    List<DiagQaDTO> queryQaList(List<Long> diagId);

}
