package com.jd.newnethp.diag.front.center.service.commonlist;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleQueryConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.handler.DataProcessorTemplate;
import com.jd.newnethp.diag.front.center.service.commonlist.handler.DataQueryTemplate;
import com.jd.newnethp.diag.front.center.service.commonlist.handler.ParamCheckTemplate;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;


/**
 * 抽象列表查询模板
 * @author chenweixu3
 * @date 2023/3/21 5:38 PM
 **/
@Slf4j
public abstract class AbstractListQueryTemplate implements CommonListQuery {

    @Autowired
    private ParamCheckTemplate paramCheckTemplate;
    @Autowired
    private DataQueryTemplate dataQueryTemplate;
    @Autowired
    private DataProcessorTemplate dataProcessorTemplate;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;

    @Override
    public List queryList(ListBaseContext context, BusinessLineEnum businessLineEnum) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.COMMON_LIST_QUERY);
        CallerInfo callerInfo_item = UmpUtil.getInstance().start(UmpKeyConstant.COMMON_LIST_QUERY_SUFFIX + businessLineEnum.getBusinessLine());
        try {
            // 校验上下文
            if (!checkContext(context, businessLineEnum)) {
                log.info("AbstractListQueryTemplate#queryList -> 参数错误");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 获取核心配置
            ModuleConfig moduleConfig = listDuccConfigManager.getCommonListCoreConfigByBusinessLine(businessLineEnum.getBusinessLine());
            log.info("AbstractListQueryTemplate#queryList -> moduleConfig={}", JsonUtil.toJSONString(moduleConfig));
            // 执行参数校验模块
            paramCheckTemplate.paramCheck(context, moduleConfig.getModuleCheckConfigList());
            // 执行列表数据查询模块
            dataQueryTemplate.ListDataQuery(context, moduleConfig.getModuleQueryConfigList(), Objects.isNull(moduleConfig.getExecuteTimeOut()) ? 500 : moduleConfig.getExecuteTimeOut(), getExecutorService());
            // 执行列表数据加工模块
            dataProcessorTemplate.ListDataProcess(context, moduleConfig.getModuleQueryConfigList(), Objects.isNull(moduleConfig.getExecuteTimeOut()) ? 500 : moduleConfig.getExecuteTimeOut(), getExecutorService());
            // 返参组装
            mergedResult(context, context.getProcessResultData(), moduleConfig.getModuleQueryConfigList());
            return context.getMergedResult();
        } catch (BusinessException e) {
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(callerInfo_item);
            log.info("AbstractListQueryTemplate#queryList -> has business error", e);
            throw e;
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(callerInfo_item);
            log.info("AbstractListQueryTemplate#queryList -> has error", t);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            UmpUtil.getInstance().end(callerInfo_item);
        }
    }

    private boolean checkContext(ListBaseContext context, BusinessLineEnum businessLineEnum) {
        if (Objects.isNull(context)) {
            log.info("AbstractListQueryTemplate#checkContext -> false context is null");
            return false;
        }
        if (Objects.isNull(businessLineEnum)) {
            log.info("AbstractListQueryTemplate#checkContext -> false businessLineEnum is null");
            return false;
        }
        if (StringUtil.isBlank(context.getBusinessLine())) {
            log.info("AbstractListQueryTemplate#checkContext -> false businessLine is null");
            return false;
        }
        if (MapUtils.isEmpty(context.getPageParam())) {
            log.info("AbstractListQueryTemplate#checkContext -> false pageParam is null");
            return false;
        }
        if (MapUtils.isEmpty(listDuccConfigManager.getCommonListCoreConfig())) {
            log.info("AbstractListQueryTemplate#checkContext -> false coreConfig is null");
            return false;
        }
        if (Objects.isNull(listDuccConfigManager.getCommonListCoreConfigByBusinessLine(businessLineEnum.getBusinessLine()))) {
            log.info("AbstractListQueryTemplate#checkContext -> false coreConfig.businessLine is null");
            return false;
        }
        return true;
    }

    private void mergedResult(ListBaseContext context, ConcurrentHashMap<String, List<?>> processResultData, List<ModuleQueryConfig> moduleQueryConfigList) {
        if (MapUtils.isEmpty(processResultData) || CollectionUtil.isEmpty(moduleQueryConfigList)) {
            return;
        }
        moduleQueryConfigList.sort(new MyComparator());
        for (ModuleQueryConfig moduleQueryConfig : moduleQueryConfigList) {
            context.addMergedResult(processResultData.get(moduleQueryConfig.getBean().getBeanName()));
        }
    }

    static class MyComparator implements Comparator<ModuleQueryConfig> {
        @Override
        public int compare(ModuleQueryConfig m1, ModuleQueryConfig m2) {
            return m1.getMergeOrder() - m2.getMergeOrder();
        }
    }

    /**
     * 获取组件执行线程池
     */
    abstract protected ExecutorService getExecutorService();

}