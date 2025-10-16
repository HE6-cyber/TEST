package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.banner.MainSearchRecommendBannerDTO;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchQueryParamForC;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * banner推荐楼层
 *
 * @author dupenglun
 * @date 2021-07-01 15:15
 */
@Service("recommendBanner")
public class RecommendBannerFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorElementRpc floorElementRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RecommendBannerFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("searchWord") == null || map.get("wordType") == null) {
            logger.info("RecommendBannerFloorService-->getElement param is null");
            return null;
        }
        MainSearchQueryParamForC mainSearchQueryParamForC = new MainSearchQueryParamForC();
        mainSearchQueryParamForC.setSearchWord(map.get("searchWord").toString());
        mainSearchQueryParamForC.setWordType(Integer.parseInt(map.get("wordType").toString()));
        List<MainSearchRecommendBannerDTO> mainSearchRecommendBanners = floorElementRpc.getRecommendMaterialsByWord(mainSearchQueryParamForC);
        return mainSearchRecommendBanners;
    }
}
