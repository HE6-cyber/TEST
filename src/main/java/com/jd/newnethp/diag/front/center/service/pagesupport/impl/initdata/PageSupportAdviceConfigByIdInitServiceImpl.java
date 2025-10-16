package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 非医配置查询
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageSupportAdviceConfigByIdInit")
public class PageSupportAdviceConfigByIdInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK,false);
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfo == null){
            return;
        }
        String businessData = diagInfo.getBusinessData();
        if(businessData == null){
            return;
        }
        JSONObject businessObject = JsonUtil.parseObject(businessData);
        Long configId = businessObject.getLong("configId");
        Integer configType = businessObject.getInteger("configType");
        String material = businessObject.getString("material");
        String tenantId = pageSupportContext.find("tenantId", String.class);
        if(configId == null || configId == null  || StringUtil.isBlank(material)){
            return;
        }
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setConfigId(configId);
        adviceParamDTO.setConfigType(configType);
        adviceParamDTO.setMaterial(material);
        adviceParamDTO.setTenantId(StringUtil.isBlank(tenantId) ? "JD8888" : tenantId);
        adviceParamDTO.setPin(pageSupportContext.getUserPin());
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(adviceParamDTO);
        if (Objects.isNull(adviceAssociateDTO)) return;
        Boolean haveGuessAsk = false;
        if(CollectionUtil.isNotEmpty(adviceAssociateDTO.getMaterialList())){
            List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
            List<AdviceMaterialDTO> result = materialList.stream().filter(item -> StringUtil.isNotBlank(item.getRelativeMaterial())).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(result)) {
                haveGuessAsk = true;
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, true);
            }
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DTO,adviceAssociateDTO);
        String guessAskQueryType = Objects.equals(adviceAssociateDTO.getGuessAskDataSource(),2) ? "1" : (haveGuessAsk ? "2" : "");
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE,guessAskQueryType);



    }

}
