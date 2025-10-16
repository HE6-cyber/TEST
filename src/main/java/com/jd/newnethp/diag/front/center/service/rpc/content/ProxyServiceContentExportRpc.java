package com.jd.newnethp.diag.front.center.service.rpc.content;

import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.newnethp.diag.front.center.service.rpc.content.domain.AlgorithmRecommendContentResultDTO;

public interface ProxyServiceContentExportRpc {

    /**
     * 获取算法推荐内容接口
     * @param sceneCode
     * @param proxyRequestDTO
     * @return
     */
    AlgorithmRecommendContentResultDTO contentProxy(String sceneCode, ProxyRequestDTO proxyRequestDTO);
}
