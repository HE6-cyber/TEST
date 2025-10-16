package com.jd.newnethp.diag.front.center.service.rpc.doctorList;

import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmRecommendDTO;

/**
 * 推荐RPC接口
 * @author pengdeman
 */
public interface ProxyServiceExportRpc {

    /**
     * 预问诊推荐医生推荐
     * 接口文档：https://doc.jd.com/jdh-alg-api_documentation/doctor_rec/%E5%8C%BB%E7%94%9F%E9%A2%84%E9%97%AE%E8%AF%8A%E6%8E%A8%E8%8D%90/
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param sceneCode 推荐场景
     * @param proxyRequestDTO RPC入参
     * @return 推荐医生
     */
    AlgorithmRecommendDTO proxy(String usageScenario, String sceneCode, ProxyRequestDTO proxyRequestDTO);
}
