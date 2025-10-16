package com.jd.newnethp.diag.front.center.service.ai.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.ai.SearchAiAgentsService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 搜索ai智能体服务接口实现类
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class SearchAiAgentsServiceImpl implements SearchAiAgentsService {

    @Autowired
    private VegaService vegaService;

    @Override
    public Object getDepartmentListSearchItems(Map<String, Object> param) {

        Object executeResult = vegaService.executeScript("GetDepartmentListSearchItemsScript", param);
        if (Objects.isNull(executeResult)) {
            log.error("SearchAiAgentsServiceImpl->getDepartmentListSearchItems->executeResult={}", JsonUtil.toJSONString(executeResult));
            return null;
        }

        return executeResult;
    }

    @Override
    public Object getAiAgentsSearchResult(Map<String, Object> param) {

        Object executeResult = vegaService.executeScript("GetAiAgentsSearchResultScript", param);
        if (Objects.isNull(executeResult)) {
            log.error("SearchAiAgentsServiceImpl->getAiAgentsSearchResult->executeResult={}", JsonUtil.toJSONString(executeResult));
            return null;
        }

        return executeResult;
    }
}
