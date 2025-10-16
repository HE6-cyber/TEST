package com.jd.newnethp.diag.front.center.script


import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.elasticsearch.action.search.SearchRequest
import org.elasticsearch.action.search.SearchResponse
import org.elasticsearch.client.RequestOptions
import org.elasticsearch.client.RestHighLevelClient
import org.elasticsearch.index.query.BoolQueryBuilder
import org.elasticsearch.index.query.QueryBuilders
import org.elasticsearch.search.SearchHit
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
/**
 * 描述
 * author zhangshaodi
 * @date 2023/5/9 12:17
 */
class TestDataFass extends SingletonScript{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Value('${ducc-env}')
    private String env;
    @Override
    Object run(Binding binding) {
        if (binding.hasVariable("treeId") && binding.hasVariable("nodeId")) {
            String treeId = (String) binding.getVariable("treeId");
            String nodeId = (String) binding.getVariable("nodeId");
            SearchRequest searchRequest = new SearchRequest("ai_search_guide_index");
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.filter(QueryBuilders.matchQuery("env", env));
            // 构造查询请求，直接根据query词查询
            boolQueryBuilder.filter(QueryBuilders.matchQuery("treeId", treeId));

            searchRequest.source().query(boolQueryBuilder);
            // 执行搜索请求
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            SearchHit[] searchHits = searchResponse.getHits().getHits();
            for (SearchHit searchHit : searchHits) {
                String id = searchHit.getId();
                String query = (String) searchHit.getSourceAsMap().get("query");
                logger.info("TestDataFass->id:{},query:{}",id,query);
            }
        }
        return null
    }
}
