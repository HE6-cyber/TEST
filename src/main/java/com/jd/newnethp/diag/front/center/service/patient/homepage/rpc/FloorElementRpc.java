package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc;

import com.jd.cmp.soa.ugc.common.Page;
import com.jd.cmp.soa.ugc.dto.ContentArticleDTO;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentArticleParam;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.health.disease.dto.DepartmentsDto;
import com.jd.health.disease.dto.DiseaseSymptomKeywordDTO;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.base.manage.export.specialist.dto.NethpSpecialistCenterDto;
import com.jd.nethp.base.manage.export.specialist.param.NethpSpecialistCenterParam;
import com.jd.newnethp.cps.center.export.dto.jingang.banner.MainSearchRecommendBannerDTO;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchQueryParamForC;
import com.jd.newnethp.cps.center.export.dto.jingang.sku.MainSearchRecommendSkuDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.ProductInfoDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.SearchParam;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.DepartStatisticsClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartStatisticsClientParam;

import java.util.List;

/**
 * 楼层元素数据服务RPC
 *
 * @author dupenglun
 * @date 2021-07-01 14:33
 */
public interface FloorElementRpc {

    /**
     * 查询专科中心
     * @param var1 查询入参
     * @return 专科中心集合
     */
    List<NethpSpecialistCenterDto> querySpecialistCenterByDepartId(NethpSpecialistCenterParam var1);

    /**
     * 根据搜索词获取推荐的banner列表
     * @param queryParamForC 查询入参
     * @return banner集合
     */
    List<MainSearchRecommendBannerDTO> getRecommendMaterialsByWord(MainSearchQueryParamForC queryParamForC);


    /**
     * 根据疾病词获取疾病百科
     * @param contentParam 查询入参
     * @return 疾病百科内容
     */
    ContentDTO getKingKongAreaBaike(ContentParam contentParam);

    /**
     * 查询文章
     * @param contentArticleParam 查询入参
     * @return 文章分页列表
     */
    Page<ContentArticleDTO> queryArticles(ContentArticleParam contentArticleParam);

    /**
     * 根据疾病词获取科室列表
     * @param keyword 疾病词
     * @return 科室信息
     */
    DepartmentsDto getDepartmentsByKeyword(String keyword);

    /**
     * 根据疾病词获取疾病词信息
     * @param keyword
     * @return
     */
    DiseaseSymptomKeywordDTO getDiseaseSymptomInfoByKeyword(String keyword);

    /**
     * 金刚位落地页科室信息
     * @param clientParam 查询参数
     * @return 科室信息
     */
    DepartStatisticsClientDTO queryDepartStatistics(DepartStatisticsClientParam clientParam);

    /**
     * 推荐商品
     * @param param 查询参数
     * @return 商品信息
     */
    List<MainSearchRecommendSkuDTO> getRecommendSkusByWord(MainSearchQueryParamForC param);

    /**
     * 推荐商品
     * @param param 查询参数
     * @return 商品信息
     */
    Pagination<ProductInfoDTO> searchProductByMainSite(SearchParam param);

    /**
     * 关键词精确搜索名称、别名、关键词
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=523710190
     * @param contentParam 查询参数
     * @return 疾病百科内容
     */
    ContentDTO getBaikeByPreciseWord(ContentParam contentParam);

    /**
     * 复诊系统 根据关键词 查询对应的关键词配置
     * https://cf.jd.com/pages/viewpage.action?pageId=935638995
     * @param keyword 关键词
     * @return 配置信息
     */
    AdviceAssociateDTO queryByMaterial(AdviceParamDTO adviceParamDTO);
}
