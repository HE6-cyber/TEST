package com.jd.newnethp.diag.front.center.service.rpc.disease;

import com.jd.health.disease.domian.DiseaseAndRelatedInfoBo;
import com.jd.health.disease.domian.DiseaseBaseBo;
import com.jd.health.disease.domian.PageResult;
import com.jd.health.disease.param.AccurateQueryParam;
import com.jd.health.disease.param.PageQueryDiseaseInfoHotParam;

import java.util.List;
import java.util.Set;

/**
 * 疾病rpc
 *
 * @author zhangyafeng1
 * @date 2024-04-19 18:23
 */
public interface DiseaseServiceRpc {

    /**
     * 精准查询疾病
     * 接口文档：http://nethp.document.jd.com/docs/home/1396313514199553/1408350253381377
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param accurateQueryParam 入参
     * @return 疾病信息
     */
    List<DiseaseBaseBo> accurateQueryDiseaseBaseInfo(String usageScenario, AccurateQueryParam accurateQueryParam);

    /**
     * 分页查询疾病
     * 接口文档：http://nethp.document.jd.com/docs/home/1396313514199553/1408350257801986
     * @param usageScenario
     * @param pageQueryDiseaseInfoHotParam
     * @return
     */
    PageResult<DiseaseAndRelatedInfoBo> pageQueryDiseaseInfoByParamHot(String usageScenario, PageQueryDiseaseInfoHotParam pageQueryDiseaseInfoHotParam);

    /**
     * 根据疾病查询疾病
     * @param diseaseIdSet
     * @return
     */
    List<DiseaseAndRelatedInfoBo> queryDiseaseInfoByDiseaseId(Set<Long> diseaseIdSet);
}
