package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuImageInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuQaDTO;
import com.jdh.knowledge.base.client.shanheai.dto.SkuKnowledgeAndPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;

import java.util.List;
import java.util.Map;

public interface KnowledgeBaseInfoClientRpc {

    /**
     * 查询商品qa说明书，如果sku无说明书，则返回的是同品的sku对应的说明书
     * @param queryParam
     * @return
     */
    Map<String,Object>  searchFromBaseKnowledge(KnowledgeBaseQueryParam queryParam);

    /**
     * 查询商品qa知识，如果sku无qa，则返回的是同品的sku对应的qa
     */
    List<KnowledgeSkuQaDTO> searchSkuQaKnowledge(KnowledgeBaseQueryParam queryParam);

    //营养品检索运营知识库商品，并返回运营池数据
    List<SkuKnowledgeAndPoolInfoDTO> searchSkuKnowledgeAndOperaPoolInfo(KnowledgeCellSearchParam queryParam);

    List<KnowledgeNourishmentResultClientDTO> searchSkuKnowledges(SearchSkuKnowledgesParam queryParam);
    List<String> searchSameGroupSkuIds(KnowledgeBaseQueryParam queryParam);

    Map<String,Object> searchSkuRawKnowledge(KnowledgeBaseQueryParam queryParam);

    /**
     * 基础查询知识库接口
     * @param param
     * @return
     */
    List<KnowledgeCellVectorSearchDto> searchKnowledgeInfo(KnowledgeCellSearchParam param);

    /**
     * 查询商品图片信息
     * @param
     * @return
     */
    List<KnowledgeSkuImageInfoDTO> querySkuImageInfoBySkuId(KnowledgeBaseQueryParam param);

    /**
     * 根据查询参数在知识库中搜索与 SKU 相关的知识。
     * @param queryParam 查询参数对象，包含搜索的 SKU、分类、标签等信息。
     * @return 与 SKU 相关的知识的 Map 集合，Map 的键为知识的 ID，值为知识的详细信息。
     */
    Map<String, Object> searchSkuRelevantKnowledge(KnowledgeBaseQueryParam queryParam);


}
