package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.impl;

import com.jd.cmp.soa.ugc.common.Page;
import com.jd.cmp.soa.ugc.dto.ContentArticleDTO;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentArticleParam;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.cmp.soa.ugc.service.content.customer.ArticleCustomerExportService;
import com.jd.cmp.soa.ugc.service.content.customer.ContentCustomerExportService;
import com.jd.health.disease.api.DiseaseSymptomKeywordExportService;
import com.jd.health.disease.dto.DepartmentsDto;
import com.jd.health.disease.dto.DiseaseSymptomKeywordDTO;
import com.jd.health.disease.enums.ResponseCodeEnums;
import com.jd.health.disease.response.ServiceResponse;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.nethp.base.manage.export.common.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.base.manage.export.specialist.dto.NethpSpecialistCenterDto;
import com.jd.nethp.base.manage.export.specialist.param.NethpSpecialistCenterParam;
import com.jd.nethp.base.manage.export.specialist.query.NethpSpecialistCenterExportQueryService;
import com.jd.newnethp.cps.center.export.dto.jingang.banner.MainSearchRecommendBannerDTO;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchQueryParamForC;
import com.jd.newnethp.cps.center.export.dto.jingang.sku.MainSearchRecommendSkuDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.ProductInfoDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.SearchParam;
import com.jd.newnethp.cps.center.export.service.jingang.recommend.BannerRecommendExportServiceForC;
import com.jd.newnethp.cps.center.export.service.jingang.recommend.SkuRecommendExportServiceForC;
import com.jd.newnethp.cps.center.export.service.skurecommend.ProductSearchExportService;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.diag.review.center.export.service.advice.AdviceConfigQueryExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.depart.DepartStatisticsClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartStatisticsClientParam;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 楼层元素数据服务RPC
 *
 * @author dupenglun
 * @date 2021-07-01 14:38
 */
@Service
public class FloorElementRpcImpl implements FloorElementRpc {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 专科中心服务
     */
    @Resource
    private NethpSpecialistCenterExportQueryService nethpSpecialistCenterExportQueryService;

    /**
     * banner推荐服务
     */
    @Resource
    private BannerRecommendExportServiceForC bannerRecommendExportServiceForC;

    /**
     * 疾病百科服务
     */
    @Resource
    private ContentCustomerExportService contentCustomerExportService;

    /**
     * 图文视频（文章）服务
     */
    @Resource
    private ArticleCustomerExportService articleCustomerExportService;

    @Resource
    private DiseaseSymptomKeywordExportService diseaseSymptomKeywordExportService;

    /**
     * 科室信息
     */
    @Resource
    private DepartmentInfoSearchExportClient departmentInfoSearchExportClient;

    /**
     * 推荐商品
     */
    @Resource
    private ProductSearchExportService productSearchExportService;

    /**
     * 推荐商品
     */
    @Resource
    private SkuRecommendExportServiceForC skuRecommendExportServiceForC;

    /**
     * 查询关键词配置
     */
    @Resource
    private AdviceConfigQueryExport adviceConfigQueryExport;


    /**
     * 查询专科中心
     * @param param 查询入参
     * @return 专科中心集合
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.queryListByDepartId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpSpecialistCenterDto> querySpecialistCenterByDepartId(NethpSpecialistCenterParam param) {
        logger.info("FloorElementRpcImpl-->querySpecialistCenterByDepartId, param:{}", JsonUtil.toJSONString(param));
        List<NethpSpecialistCenterDto> nethpSpecialistCenters = null;
        try {
            JsfResult<List<NethpSpecialistCenterDto>> result = nethpSpecialistCenterExportQueryService.querySpecialistCenterByDepartIds(param, new NhpClientInfo());
            logger.info("FloorElementRpcImpl-->querySpecialistCenterByDepartId, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                nethpSpecialistCenters = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->querySpecialistCenterByDepartId, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return nethpSpecialistCenters;
    }

    /**
     * 根据搜索词获取推荐的banner列表
     * @param queryParamForC 查询入参
     * @return banner集合
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getRecommendMaterialsByWord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MainSearchRecommendBannerDTO> getRecommendMaterialsByWord(MainSearchQueryParamForC queryParamForC) {
        logger.info("FloorElementRpcImpl-->getRecommendMaterialsByWord, param:{}", JsonUtil.toJSONString(queryParamForC));
        List<MainSearchRecommendBannerDTO> mainSearchRecommendBanners = null;
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<MainSearchRecommendBannerDTO>> result = bannerRecommendExportServiceForC.getRecommendMaterialsByWord(queryParamForC);
            logger.info("FloorElementRpcImpl-->getRecommendMaterialsByWord, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                mainSearchRecommendBanners = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getRecommendMaterialsByWord, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return mainSearchRecommendBanners;
    }

    /**
     * 根据疾病词获取疾病百科
     * @param contentParam 查询入参
     * @return 疾病百科内容
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getKingKongAreaBaike", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ContentDTO getKingKongAreaBaike(ContentParam contentParam) {
        logger.info("FloorElementRpcImpl-->getKingKongAreaBaike, param:{}", JsonUtil.toJSONString(contentParam));
        ContentDTO contentDTO = null;
        try {
            com.jd.cmp.soa.ugc.common.JsfResult<ContentDTO> result = contentCustomerExportService.getKingKongAreaBaike(contentParam);
            logger.info("FloorElementRpcImpl-->getKingKongAreaBaike, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                contentDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getKingKongAreaBaike, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return contentDTO;
    }

    /**
     * 查询文章
     * @param contentArticleParam 查询入参
     * @return 文章分页列表
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.queryArticles", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Page<ContentArticleDTO> queryArticles(ContentArticleParam contentArticleParam) {
        logger.info("FloorElementRpcImpl-->queryArticles, param:{}", JsonUtil.toJSONString(contentArticleParam));
        Page<ContentArticleDTO> contentArticleDTOPage = null;
        try {
            com.jd.cmp.soa.ugc.common.JsfResult<Page<ContentArticleDTO>> result = articleCustomerExportService.queryArticles(contentArticleParam);
            logger.info("FloorElementRpcImpl-->queryArticles, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                contentArticleDTOPage = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->queryArticles, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return contentArticleDTOPage;
    }

    /**
     * 根据疾病词获取科室列表
     * @param keyword 疾病词
     * @return 科室信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getDepartmentsByKeyword", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DepartmentsDto getDepartmentsByKeyword(String keyword) {
        logger.info("FloorElementRpcImpl-->getDepartmentsByKeyword, keyword:{}", keyword);
        DepartmentsDto departmentsDto = new DepartmentsDto();
        try {
            ServiceResponse<DepartmentsDto> result = diseaseSymptomKeywordExportService.getDepartmentsByKeyword(keyword);
            logger.info("FloorElementRpcImpl-->getDepartmentsByKeyword, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && ResponseCodeEnums.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                departmentsDto = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getDepartmentsByKeyword, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return departmentsDto;
    }

    /**
     * 根据疾病词获取科室列表
     * @param keyword 疾病词
     * @return 科室信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getDiseaseSymptomInfoByKeyword", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiseaseSymptomKeywordDTO getDiseaseSymptomInfoByKeyword(String keyword) {
        logger.info("FloorElementRpcImpl-->getDiseaseSymptomInfoByKeyword, keyword:{}", keyword);
        DiseaseSymptomKeywordDTO diseaseSymptomKeywordDTO = new DiseaseSymptomKeywordDTO();
        try {
            ServiceResponse<DiseaseSymptomKeywordDTO> result = diseaseSymptomKeywordExportService.getDiseaseSymptomInfoByKeyword(keyword);
            logger.info("FloorElementRpcImpl-->getDiseaseSymptomInfoByKeyword, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && ResponseCodeEnums.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                diseaseSymptomKeywordDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getDiseaseSymptomInfoByKeyword, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return diseaseSymptomKeywordDTO;
    }


    /**
     * 金刚位落地页科室信息
     * @param clientParam 查询参数
     * @return 科室信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.queryDepartStatistics", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DepartStatisticsClientDTO queryDepartStatistics(DepartStatisticsClientParam clientParam) {
        logger.info("FloorElementRpcImpl-->queryDepartStatistics, clientParam:{}", JsonUtil.toJSONString(clientParam));
        DepartStatisticsClientDTO departStatisticsClientDTO = new DepartStatisticsClientDTO();
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<DepartStatisticsClientDTO> result = departmentInfoSearchExportClient.queryDepartStatistics(clientParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("FloorElementRpcImpl-->queryDepartStatistics, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                departStatisticsClientDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->queryDepartStatistics, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return departStatisticsClientDTO;
    }

    /**
     * 推荐商品
     * @param param 查询参数
     * @return 商品信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getRecommendSkusByWord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MainSearchRecommendSkuDTO> getRecommendSkusByWord(MainSearchQueryParamForC param) {
        logger.info("FloorElementRpcImpl-->getRecommendSkusByWord, clientParam:{}", JsonUtil.toJSONString(param));
        List<MainSearchRecommendSkuDTO> recommendSkuDTOList = new ArrayList<>();
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<MainSearchRecommendSkuDTO>> result = skuRecommendExportServiceForC.getRecommendSkusByWord(param);
            logger.info("FloorElementRpcImpl-->getRecommendSkusByWord, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                recommendSkuDTOList = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getRecommendSkusByWord, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return recommendSkuDTOList;
    }

    /**
     * 推荐商品
     * @param param 查询参数
     * @return 商品信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.searchProductByMainSite", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<ProductInfoDTO> searchProductByMainSite(SearchParam param) {
        logger.info("FloorElementRpcImpl-->searchProductByMainSite, clientParam:{}", JsonUtil.toJSONString(param));
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<Pagination<ProductInfoDTO>> result = productSearchExportService.searchProductByMainSite(param);
            logger.info("FloorElementRpcImpl-->searchProductByMainSite, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->searchProductByMainSite, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.getBaikeByPreciseWord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ContentDTO getBaikeByPreciseWord(ContentParam contentParam) {
        logger.info("FloorElementRpcImpl-->getBaikeByPreciseWord, param:{}", JsonUtil.toJSONString(contentParam));
        ContentDTO contentDTO = null;
        try {
            com.jd.cmp.soa.ugc.common.JsfResult<ContentDTO> result = contentCustomerExportService.getBaikeByPreciseWord(contentParam);
            logger.info("FloorElementRpcImpl-->getBaikeByPreciseWord, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                contentDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->getBaikeByPreciseWord, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return contentDTO;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorElementRpcImpl.queryByMaterial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdviceAssociateDTO queryByMaterial(AdviceParamDTO adviceParamDTO) {
        logger.info("FloorElementRpcImpl-->queryByMaterial, param:{}", JsonUtil.toJSONString(adviceParamDTO));
        AdviceAssociateDTO adviceAssociateDTO = null;
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<AdviceAssociateDTO> result = adviceConfigQueryExport.queryByMaterial(ClientUtil.getRxClientDTO(null), adviceParamDTO);
            logger.info("FloorElementRpcImpl-->queryByMaterial, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                adviceAssociateDTO = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorElementRpcImpl-->queryByMaterial, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return adviceAssociateDTO;
    }

}
