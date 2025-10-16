package com.jd.newnethp.diag.front.center.service.diaglist.query;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.DiagListButtonAsyncService;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/8/1 16:03
 */
@Service
public class DiagListButtonAsyncServiceImpl implements DiagListButtonAsyncService {
    Logger logger= LoggerFactory.getLogger(getClass());
    @Autowired
    private Map<String, DiagListBuildButtonService> diagListBuildButtonService;
    @Autowired
    private Map<String, DiagListButtonCheckRuleService> diagListButtonCheckRuleService;
    @Override
    @Async("diagListButtonThreadPoolTaskExecutor")
    public Future<Boolean> buildButtonAsync(BuildButtonParam buildButtonParam, QueryDiagListDTO queryDiagListDTO,String logId,String traceId) {
        try {
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            long startTime = System.currentTimeMillis();
            LogSDKUtil.setTraceId(logId, traceId);
            List<String> checkRuleList = buttonBaseConfig.getCheckRule();
            if(checkRuleService(checkRuleList,diagOrderListItemResult,queryDiagListDTO)){
                String beanName = buttonBaseConfig.getBeanName();
                DiagListBuildButtonService diagListBuildButtonService = this.diagListBuildButtonService.get(beanName);
                if(diagListBuildButtonService != null){
                    diagListBuildButtonService.buildButton(buildButtonParam);
                }else {
                    logger.error("DiagListButtonAsyncServiceImpl#buildButtonAsync -> beanName={} is null",beanName);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DIAG_BUTTON_BEAN_NULL_ERROR, String.format("DiagListBuildButtonAndJumpUrlImpl buildButtonAsync beanName:%s ，logId:%s",beanName, MDC.get(SystemConstant.RX_LOGID)));
                }
            }
            long endTime = System.currentTimeMillis();
            logger.info("DiagListButtonAsyncServiceImpl buildButtonAsync userTime={}",endTime-startTime);
            return new AsyncResult<>(true);
        }catch (Exception e){
            return new AsyncResult<>(false);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

    /**
     *
     * @param checkRuleList
     * @param diagOrderListItemResult
     * @param queryDiagListDTO
     * @return
     */
    private Boolean checkRuleService(List<String> checkRuleList, DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO){
        Boolean returnResult = false;
        for(String checkRule : checkRuleList){
            DiagListButtonCheckRuleService diagListButtonCheckRuleService = this.diagListButtonCheckRuleService.get(checkRule);
            if(diagListButtonCheckRuleService != null){
                returnResult = diagListButtonCheckRuleService.checkRule(diagOrderListItemResult, queryDiagListDTO);
                logger.info("DiagListButtonAsyncServiceImpl checkRuleService checkRule={} returnResult={}",checkRule,returnResult);
                if(returnResult){
                    continue;
                }else {
                    break;
                }
            }
            logger.info("DiagListButtonAsyncServiceImpl checkRuleService diagId={},checkRule={}",diagOrderListItemResult.getDiagId(),returnResult);
        }
        return returnResult;
    }
}
