package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.bds.ms.domain.good_material.Parameter;

import java.util.Map;

public interface GoodMaterialApiServiceRpc {

    /**
     * 商品素材统一查询接口
     * @param parameter
     * @return
     */
    Map<String,Object>  query(Parameter parameter);

}
