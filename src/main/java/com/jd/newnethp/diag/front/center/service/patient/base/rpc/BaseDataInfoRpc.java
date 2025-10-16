package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.cps.center.export.dto.skurecommend.CpsSkuUrlDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.QueryCpsUrlParam;

import java.util.List;

/**
 * 主数据接口
 *
 * @author zhangshaodi
 * @date 2021-03-25 13:44
 */
public interface  BaseDataInfoRpc {
    /**
     * 换取Cps推广链接
     * @param var1
     * @return
     */
    List<CpsSkuUrlDTO> queryCpsUrlList(QueryCpsUrlParam var1);
}
