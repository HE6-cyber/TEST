package com.jd.newnethp.diag.front.center.service.rpc.algorithm;


import java.util.List;
import java.util.Map;

/**
 * 智能算法服务
 */
public interface AlgorithmExportRpc {

    /**
     * 算法搜索执行接口
     * @param sceneCode
     * @param body
     * @return
     */
    Map<String,Object> authSearch(String sceneCode, Map<String,Object> body);

}
