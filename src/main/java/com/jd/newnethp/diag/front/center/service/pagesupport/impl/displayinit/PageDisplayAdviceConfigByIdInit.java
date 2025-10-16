package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 非医配置查询
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageDisplayAdviceConfigByIdInit")
@Deprecated
public class PageDisplayAdviceConfigByIdInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Long configId = pageDisplayContext.find("configId", Long.class);
        Integer configType = pageDisplayContext.find("configType", Integer.class);
        String material = pageDisplayContext.find("material", String.class);
        String tenantId = pageDisplayContext.find("tenantId", String.class);
        logger.info("PageDisplayAdviceConfigByIdInit->initData|configId={},configType={},material={}",configId,configType,material);
        if(configId == null || configId == null  || StringUtil.isBlank(material)){
            return;
        }
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setConfigId(configId);
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setTenantId(StringUtil.isBlank(tenantId) ? "JD8888" : tenantId);
        adviceParamDTO.setPin(pageDisplayContext.getUserPin());
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(adviceParamDTO);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DTO,adviceAssociateDTO);

    }

}
