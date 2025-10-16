package com.jd.newnethp.diag.front.center.service.diaglist;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.CommonListQuery;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 问诊单列表-临时试验异步方法接口
 * @author chenweixu3
 * @date 2023/3/24 10:49 AM
 **/
@Deprecated
@Slf4j
@Service
public class TempDiagListServiceImpl implements TempDiagListService {

    @Resource
    private CommonListQuery diagListQueryTemplate;

    @Async("diagListThreadPoolTaskExecutor")
    @Override
    public void showDiagListComparisonCheck(Map map, DiagOrderListParam requestParam, List<DiagOrderListItemResult> diagOrderListOneResults) {
        try {
            Map<String, Object> contextParam = new HashMap<>();
            contextParam.put("requestParam", requestParam);
            if (Objects.equals("doctorMainPage", requestParam.getPageSource())) {
                ListBaseContext context = ListBaseContext.builder()
                        .businessLine(BusinessLineEnum.DOC_MAIN_PAGE_DIAG_LIST.getBusinessLine())
                        .userPin(requestParam.getUserPin())
                        .pageParam(map)
                        .contextParam(contextParam)
                        .build();
                log.info("TempDiagListServiceImpl#showDiagListComparisonCheck, doc -> context={}", JsonUtil.toJSONString(context));
                List list = diagListQueryTemplate.queryList(context, BusinessLineEnum.DOC_MAIN_PAGE_DIAG_LIST);
                log.info("TempDiagListServiceImpl#showDiagListComparisonCheck, doc -> result={}", JsonUtil.toJSONString(list));
            } else {
                ListBaseContext context = ListBaseContext.builder()
                        .businessLine(BusinessLineEnum.DIAG_LIST.getBusinessLine())
                        .userPin(requestParam.getUserPin())
                        .pageParam(map)
                        .contextParam(contextParam)
                        .build();
                log.info("TempDiagListServiceImpl#showDiagListComparisonCheck -> context={}", JsonUtil.toJSONString(context));
                List list = diagListQueryTemplate.queryList(context, BusinessLineEnum.DIAG_LIST);
                log.info("TempDiagListServiceImpl#showDiagListComparisonCheck -> result={}", JsonUtil.toJSONString(list));
                boolean diff = !JsonUtil.toJSONString(diagOrderListOneResults).equals(JsonUtil.toJSONString(list));
                if (diff) {
                    log.error("TempDiagListServiceImpl#showDiagListComparisonCheck -> diff old={}, new={}", JsonUtil.toJSONString(diagOrderListOneResults), JsonUtil.toJSONString(list));
                    Profiler.businessAlarm("showDiagListComparisonCheck_error", "问诊单列表新旧结果不一致");
                }
            }
        } catch (Exception e) {
            log.error("TempDiagListServiceImpl#showDiagListComparisonCheck -> has error", e);
        }
    }

}