package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.identify.export.dto.DiagIngInfo;

import java.util.ArrayList;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/6/9 22:19
 */
public interface DiagIngNewExportRpc {

    ArrayList<DiagIngInfo> queryDiagIngNew(String userPin);
}
