package com.jd.newnethp.diag.front.center.service.rpc.disease.impl;

import com.google.common.collect.Sets;
import com.jd.health.disease.api.DiseaseService;
import com.jd.health.disease.domian.DiseaseAndRelatedInfoBo;
import com.jd.health.disease.domian.DiseaseBaseBo;
import com.jd.health.disease.domian.PageResult;
import com.jd.health.disease.enums.DiseaseAndRelatedInfoFieldEnum;
import com.jd.health.disease.param.AccurateQueryParam;
import com.jd.health.disease.param.PageQueryDiseaseInfoHotParam;
import com.jd.health.disease.response.ServiceResponse;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.SetUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.disease.DiseaseServiceRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 疾病rpc实现
 *
 * @author zhangyafeng1
 * @date 2024-04-19 18:31
 */
@Slf4j
@Service
public class DiseaseServiceRpcImpl implements DiseaseServiceRpc {

    @Resource
    private DiseaseService diseaseService;

    @Override
    public List<DiseaseBaseBo> accurateQueryDiseaseBaseInfo(String usageScenario, AccurateQueryParam accurateQueryParam) {
        if (log.isInfoEnabled()) {
            log.info("DiseaseServiceRpcImpl->accurateQueryDiseaseBaseInfo->param={}", JsonUtil.toJSONString(accurateQueryParam));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("ElectricMedicalRecordServiceRpcImpl->queryEntityTagInfoList->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.ACCURATE_QUERY_DISEASE_BASE_INFO+"_"+usageScenario);
            ServiceResponse<List<DiseaseBaseBo>> rpcResult = diseaseService.accurateQueryDiseaseBaseInfo(accurateQueryParam);
            if (log.isInfoEnabled()) {
                log.info("DiseaseServiceRpcImpl->accurateQueryDiseaseBaseInfo->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            }
            if (Objects.nonNull(rpcResult) && rpcResult.getCode() == 0 && Objects.nonNull(rpcResult.getData())) {
                return rpcResult.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ACCURATE_QUERY_DISEASE_BASE_INFO_ERROR, String.format("精准查询疾病rpc接口异常，diseaseService.accurateQueryDiseaseBaseInfo，rpcResult=%s，logId=%s", JsonUtil.toJSONString(rpcResult), MDC.get(SystemConstant.RX_LOGID)));
            }
        } catch (Exception e) {
            log.error("DiseaseServiceRpcImpl->accurateQueryDiseaseBaseInfo->error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ACCURATE_QUERY_DISEASE_BASE_INFO_ERROR, String.format("精准查询疾病rpc接口异常，diseaseService.accurateQueryDiseaseBaseInfo，logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }

    @Override
    public PageResult<DiseaseAndRelatedInfoBo> pageQueryDiseaseInfoByParamHot(String usageScenario, PageQueryDiseaseInfoHotParam pageQueryDiseaseInfoHotParam) {
        if (log.isInfoEnabled()) {
            log.info("DiseaseServiceRpcImpl->pageQueryDiseaseInfoByParamHot->param={}", JsonUtil.toJSONString(pageQueryDiseaseInfoHotParam));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("ElectricMedicalRecordServiceRpcImpl->pageQueryDiseaseInfoByParamHot->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.PAGE_QUERY_DISEASE_INFO_BY_PARAM_HOT+"_"+usageScenario);
            ServiceResponse<PageResult<DiseaseAndRelatedInfoBo>> rpcResult = diseaseService.pageQueryDiseaseInfoByParamHot(pageQueryDiseaseInfoHotParam);
            if (log.isInfoEnabled()) {
                log.info("DiseaseServiceRpcImpl->pageQueryDiseaseInfoByParamHot->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            }
            if (Objects.nonNull(rpcResult) && rpcResult.getCode() == 0 && Objects.nonNull(rpcResult.getData())) {
                return rpcResult.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PAGE_QUERY_DISEASE_INFO_BY_PARAM_HOT_ERROR, String.format("分页查询疾病信息rpc接口异常，diseaseService.pageQueryDiseaseInfoByParamHot，rpcResult=%s，logId=%s", JsonUtil.toJSONString(rpcResult), MDC.get(SystemConstant.RX_LOGID)));
            }
        } catch (Exception e) {
            log.error("DiseaseServiceRpcImpl->pageQueryDiseaseInfoByParamHot->error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PAGE_QUERY_DISEASE_INFO_BY_PARAM_HOT_ERROR, String.format("分页查询疾病信息rpc接口异常，diseaseService.pageQueryDiseaseInfoByParamHot，logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }

    @Override
    public List<DiseaseAndRelatedInfoBo> queryDiseaseInfoByDiseaseId(Set<Long> diseaseIdSet) {
        List<DiseaseAndRelatedInfoBo> resultList = new ArrayList<>();
        List<Set<Long>> partition = SetUtil.partition(diseaseIdSet, 50);
        PageQueryDiseaseInfoHotParam param = new PageQueryDiseaseInfoHotParam();
        for (Set<Long> set : partition) {
            param.setDiseaseIdSet(set);
            param.setPageNo(1);
            param.setPageSize(diseaseIdSet.size());
            param.setDiseaseAndRelatedInfoFields(Sets.newHashSet(DiseaseAndRelatedInfoFieldEnum.DISEASE_ID,DiseaseAndRelatedInfoFieldEnum.DISEASE_NAME));
            log.info("DiseaseServiceRpcImpl->queryDiseaseInfoByDiseaseId->param:{}", JsonUtil.toJSONString(param));
            ServiceResponse<PageResult<DiseaseAndRelatedInfoBo>> response = diseaseService.pageQueryDiseaseInfoByParamHot(param);
            log.info("DiseaseServiceRpcImpl->queryDiseaseInfoByDiseaseId->param:{}, diseaseIdSet:{}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(response));
            if (Objects.nonNull(response) && Objects.nonNull(response.getData()) && CollectionUtil.isNotEmpty(response.getData().getData())) {
                resultList.addAll(response.getData().getData());
            }
        }
        return resultList;
    }
}
