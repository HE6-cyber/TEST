package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.cmp.soa.ugc.common.Page;
import com.jd.cmp.soa.ugc.dto.ContentArticleDTO;
import com.jd.cmp.soa.ugc.param.ContentArticleParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 文章楼层
 *
 * @author dupenglun
 * @date 2021-07-01 20:20
 */
@Service("articles")
public class ArticlesFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorElementRpc floorElementRpc;

    private  static final Integer PAGE_NO =  1;

    private  static final Integer PAGE_SIZE =  10;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.ArticlesFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("diseaseName") == null) {
            logger.info("ArticlesFloorElementService-->getElement param is null");
            return null;
        }
        Integer pageNo = map.get("pageNo") == null ? PAGE_NO : (Integer) map.get("pageNo");
        Integer pageSize = map.get("pageSize") == null ? PAGE_SIZE : (Integer) map.get("pageSize");
        ContentArticleParam contentArticleParam = new ContentArticleParam();
        Set<Long> contentBusinessIds = new HashSet<>();
        contentBusinessIds.add(359L);
        contentBusinessIds.add(375L);
        //TODO:租户ID、业务ID
        contentArticleParam.setTenantId(287L);
        contentArticleParam.setContentBusinessIds(contentBusinessIds);
        contentArticleParam.setPageNo(pageNo);
        contentArticleParam.setPageSize(pageSize);
        contentArticleParam.setDiseaseName(map.get("diseaseName").toString());
        Page<ContentArticleDTO> contentArticleDTOPage = floorElementRpc.queryArticles(contentArticleParam);
        logger.info("ArticlesFloorElementService-->getElement , contentArticleDTOPage:{}", JsonUtil.toJSONString(contentArticleDTOPage));
        return contentArticleDTOPage;
    }
}
