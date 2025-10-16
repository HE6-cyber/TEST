package com.jd.newnethp.diag.front.center.service.diaglist;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;

import java.util.concurrent.Future;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/8/1 16:00
 */
public interface DiagListButtonAsyncService {

    Future<Boolean> buildButtonAsync(BuildButtonParam buildButtonParam, QueryDiagListDTO queryDiagListDTO,String logId,String traceId);
}
