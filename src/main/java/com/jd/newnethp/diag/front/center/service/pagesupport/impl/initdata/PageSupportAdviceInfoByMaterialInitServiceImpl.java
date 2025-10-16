package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 广告组查询接口
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageSupportAdviceInfoByMaterialInit")
public class PageSupportAdviceInfoByMaterialInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AdvertInfoServiceRpc advertInfoServiceRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        JSONObject pageSupportComponentConfig = pageSupportContext.getPageSupportComponentConfig();
        JSONObject pageIdConfig = pageSupportContext.getPageSupportCoreConfig();
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        List<String> ids = new ArrayList<>();
        for (Object componentId : componentIdList) {
            JSONObject component = pageSupportComponentConfig.getJSONObject(componentId.toString());
            if(component == null){
                continue;
            }
            JSONArray initBeans = component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS);
            List<String> initBeanList = initBeans.stream().map(item -> JsonUtil.parseObject(item.toString()).getString(PageSupportConstant.COMPONENT_INIT_BEAN)).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(initBeanList) && initBeanList.contains("pageSupportAdviceInfoByMaterialInit")){
                String id = component.getString(PageSupportConstant.ADVERT_GROUP_ID);
                ids.add(id);
            }
        }
        if(CollectionUtil.isEmpty(ids)){
            return;
        }
        List<AdvertGroupResult> advertGroupResults = advertInfoServiceRpc.queryMaterialAdverts(ids);
        for (AdvertGroupResult advertGroupResult : advertGroupResults) {
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ADVERT_GROUP_RESULT + advertGroupResult.getGroupId(), advertGroupResult);
        }
    }

}
