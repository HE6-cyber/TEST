package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author zhangqi1011
 * @Date 2023/3/1 18:20
 * @PackageName: com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata
 * @ClassName: PageSupportQueryHighValueUserServiceImpl
 * @Description: 高价值用户查询信息
 * @Version 1.0
 */
@Component("pageSupportHighValueUserInit")
public class PageSupportHighValueUserServiceImpl implements PageSupportInitData {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PageSupportHighValueUserServiceImpl.class);

    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    /**
     * RESULT
     */
    public static final String RESULT = "result";

    /**
     * 初始化数据
     *
     * @param pageSupportContext
     */
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramContext = buildParam(pageSupportContext);
        Map<String, Object> stringObjectMap = intentIdentificationExportRpc.intentIdentification(paramContext);
        if (MapUtils.isEmpty(stringObjectMap)) {
            logger.info("PageSupportHighValueUserServiceImpl -> initData, stringObjectMap is null");
            return;
        }
        // 用户价值 value：0（低价值）；1（高价值）
        String userValue = (String) stringObjectMap.get(RESULT);
        logger.info("PageSupportHighValueUserServiceImpl -> initData, userValue={}", userValue);
        pageSupportContext.put(PageSupportConstant.USER_VALUE, userValue);
    }


    /**
     * 构建查询参数
     *
     * @param pageSupportContext
     * @return
     */
    private Map<String, Object> buildParam(PageSupportContext pageSupportContext) {
        Map<String, Object> paramContext = new ConcurrentHashMap<>();
        paramContext.put("traceId", MDC.get("PFTID"));
        paramContext.put("patientPin", pageSupportContext.getUserPin());
        paramContext.put("sceneCode", "valuePre");
        Long skuId = pageSupportContext.find("skuId", Long.class);
        if (Objects.nonNull(skuId)){
            paramContext.put("skuId", skuId);
        }
        return paramContext;
    }

}
