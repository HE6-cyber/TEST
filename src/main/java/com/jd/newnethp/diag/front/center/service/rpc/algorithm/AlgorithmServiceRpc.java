package com.jd.newnethp.diag.front.center.service.rpc.algorithm;

import com.jd.jdh.flow.control.platform.export.soa.vo.FlowFeedResponse;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PredictReceptionTimeParam;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.nethp.algorithm.engineering.search.export.dto.ContentAggregation;

import java.util.List;
import java.util.Map;

/**
 * 算法
 *
 * @author zhangkai317
 * @data 2021年11月08日
 */
public interface AlgorithmServiceRpc {

    /**
     * 获取等待时长
     *
     * @param param
     * @return
     */
    Long predictReceptionTime(PredictReceptionTimeParam param);

    /**
     * 批量等待时长
     *
     * @param param
     * @return
     */
    Map<String, Long> batchPredictReceptionTime(List<PredictReceptionTimeParam> param);

    /**
     * 算法执行接口，jsonString版本
     *
     * @param jsonString json格式请求参数，格式类型
     *                   {"scene":"cpc","chainName":"pgc","body":{"param1":"xxx"}}
     * @return Object
     */
    Object inferByJsonString(String jsonString);

    /**
     * 算法执行接口，jsonString版本
     *
     * @param jsonString json格式请求参数，格式类型
     *                   {"scene":"cpc","chainName":"pgc","body":{"param1":"xxx"}}
     * @return
     */
    <T> T inferByJsonStringT(String jsonString);

    /**
     * 根据关键词查询内容
     *
     * @param keyword
     */
    SearchResultDto<ContentAggregation> searchContentByKeyword(String keyword, String scene, Integer pageSize);

    /**
     * 通用资源位信息查询接口
     *
     * @param params
     * @return
     */
    FlowFeedResponse queryResourceCommon(Map<String, Object> params);
}
