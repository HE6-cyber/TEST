package com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.jdh.flow.control.platform.export.soa.JdhFlowGwService;
import com.jd.jdh.flow.control.platform.export.soa.vo.FlowFeedResponse;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PredictReceptionTimeParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.service.TimePredictExport;
import com.jd.nethp.algorithm.engineering.search.export.ContentWikiExport;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.nethp.algorithm.engineering.search.export.dto.ContentAggregation;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.algorithm.nanny.export.AlgorithmService;
import com.jdh.algorithm.nanny.export.domain.AlgorithmBaseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AlgorithmServiceRpcImpl implements AlgorithmServiceRpc {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private TimePredictExport timePredictExport;
    @Autowired
    private AlgorithmService algorithmService;

    @Autowired
    private ContentWikiExport contentWikiExport;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JdhFlowGwService jdhFlowGwService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple.AlgorithmServiceImpl.predictReceptionTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long predictReceptionTime(PredictReceptionTimeParam param) {
        try {
            logger.info("AlgorithmServiceImpl->predictReceptionTime->param:{}", JsonUtil.toJSONString(param));
            JsfResult<Long> waitTime = timePredictExport.predictReceptionTime(param);
            logger.info("AlgorithmServiceImpl->predictReceptionTime->result:{} ", JsonUtil.toJSONString(waitTime));
            if (null != waitTime && waitTime.isSuccess()) {
                return waitTime.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->predictReceptionTime,error.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple.AlgorithmServiceImpl.batchPredictReceptionTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Long> batchPredictReceptionTime(List<PredictReceptionTimeParam> param) {
        try {
            logger.info("AlgorithmServiceImpl->batchPredictReceptionTime->param:{}", JsonUtil.toJSONString(param));
            JsfResult<Map<String, Long>> waitTime = timePredictExport.batchPredictReceptionTime(param);
            logger.info("AlgorithmServiceImpl->batchPredictReceptionTime->result:{} ", JsonUtil.toJSONString(waitTime));
            if (null != waitTime && waitTime.isSuccess()) {
                return waitTime.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->batchPredictReceptionTime,error.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple.AlgorithmServiceImpl.inferByJsonString", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object inferByJsonString(String jsonString) {
        try {
            logger.info("AlgorithmServiceImpl->inferByJsonString->param:{}", jsonString);
            Object scene = null;
            Object chainName = null;
            if (StringUtil.isNotBlank(jsonString)) {
                JSONObject jsonObject = JsonUtil.parseObject(jsonString);
                scene = jsonObject.get("scene");
                chainName = jsonObject.get("chainName");
            }
            AlgorithmBaseResult result = algorithmService.inferByJsonString(jsonString);
            logger.info("AlgorithmServiceImpl->inferByJsonString->scene:{},chainName:{},result:{}", scene, chainName, JsonUtil.toJSONString(result));
            if (null != result && result.getCode() == 0 && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->inferByJsonString,error.", e);
        }
        return null;
    }


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple.AlgorithmServiceImpl.inferByJsonStringT", mState = {JProEnum.TP, JProEnum.FunctionError})
    public <T> T inferByJsonStringT(String jsonString) {
        try {
            //ai 调用的降级开关
            boolean aiRpcFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FRONT_AI_RPC_OPEN_CONFIG, true);
            if (!aiRpcFlag) {
                logger.info("[降级提醒-AI]-algorithmService rpc 降级");
                return null;
            }

            logger.info("AlgorithmServiceImpl->inferByJsonStringT->param:{}", JsonUtil.toJSONString(jsonString));
            AlgorithmBaseResult result = algorithmService.inferByJsonString(jsonString);
            logger.info("AlgorithmServiceImpl->inferByJsonStringT->result:{} ", JsonUtil.toJSONString(result));
            if (null != result && 0 == result.getCode()) {
                return (T) result.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->inferByJsonStringT,error.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple.AlgorithmServiceRpcImpl.searchContentByKeyword", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SearchResultDto<ContentAggregation> searchContentByKeyword(String keyword, String scene, Integer pageSize) {
        try {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("useScene", scene);
            paramMap.put("querySentence", keyword);
            paramMap.put("pageNo", 1);
            paramMap.put("pageSize", pageSize);

            logger.info("AlgorithmServiceImpl->searchContentByKeyword->param:{}", JSON.toJSONString(paramMap));
            final JsfResult<SearchResultDto<ContentAggregation>> jsfResult = contentWikiExport.contentSearch(scene, paramMap);
            logger.info("AlgorithmServiceImpl->searchContentByKeyword->result:{} ", JsonUtil.toJSONString(jsfResult));
            if (null != jsfResult && jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->searchContentByKeyword,error.", e);
        }
        return null;
    }

    @Override
    public FlowFeedResponse queryResourceCommon(Map<String, Object> params) {
        try {
            logger.info("AlgorithmServiceImpl->queryResourceCommon->param:{}", JSON.toJSONString(params));
            final JsfResult<FlowFeedResponse> jsfResult = jdhFlowGwService.queryResourceCommon(params);
            logger.info("AlgorithmServiceImpl->queryResourceCommon->result:{} ", JsonUtil.toJSONString(jsfResult));
            if (null != jsfResult && jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("AlgorithmServiceImpl-->queryResourceCommon,error.", e);
        }
        return null;
    }
}
