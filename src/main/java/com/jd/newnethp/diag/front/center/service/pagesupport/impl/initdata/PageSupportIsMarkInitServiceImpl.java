package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 按钮是否标记过
 *
 * @author shizhanwei3
 * @date 2021-11-01 9:15 上午
 **/
@Slf4j
@Service("pageSupportIsMarkInit")
public class PageSupportIsMarkInitServiceImpl implements PageSupportInitData {

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        //默认是问诊单ID，为了兼容历史逻辑
        Long diagId = diagInfoDTO != null ? diagInfoDTO.getPlatformDiagId()
                : paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
        String format = pageSupportContext.getUserPin();
        if(diagId != null){
            format = String.format("%s_%s", pageSupportContext.getUserPin(), diagId);
        }
        JSONObject pageSupportComponentConfig = pageSupportContext.getPageSupportComponentConfig();
        JSONObject pageIdConfig = pageSupportContext.getPageSupportCoreConfig();
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        List<UserOperateMarkDTO> userOperateMarkDTOList = new ArrayList<>();
        //自动标记的逻辑
        Map<Long, UserOperateMarkDTO> autoMarkReadMap = new HashMap<>();
        for (Object componentId : componentIdList) {
            JSONObject component = pageSupportComponentConfig.getJSONObject(componentId.toString());
            if(component == null){
                continue;
            }
            JSONArray initBeans = component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS);
            List<String> initBeanList = initBeans.stream().map(item -> JsonUtil.parseObject(item.toString()).getString(PageSupportConstant.COMPONENT_INIT_BEAN)).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(initBeanList) && initBeanList.contains("pageSupportIsMarkInit")){
                UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
                userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                userOperateMarkDTO.setOperateType(component.getLong(PageSupportConstant.COMPONENT_OPERATE_TYPE));
                if(StringUtil.isNotBlank(component.getString(PageSupportConstant.COMPONENT_OPERATE_ID))
                        && paramMap.get(component.getString(PageSupportConstant.COMPONENT_OPERATE_ID)) != null){
                    if(component.getString(PageSupportConstant.COMPONENT_OPERATE_ID).equals("onlyUserPin")){
                        format = pageSupportContext.getUserPin();
                    } else {
                        format = String.format("%s_%s", pageSupportContext.getUserPin(), paramMap.get(component.getString(PageSupportConstant.COMPONENT_OPERATE_ID)));
                    }
                }
                userOperateMarkDTO.setPin(format);
                userOperateMarkDTO.setUserPin(pageSupportContext.getUserPin());
                userOperateMarkDTOList.add(userOperateMarkDTO);
                //设置默认值未操作过
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_READ + component.getLong("operateType") , false);
                if(component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK) != null
                        && component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK)){
                    autoMarkReadMap.put(userOperateMarkDTO.getOperateType(), userOperateMarkDTO);
                }
            }
        }
        Map<Long, Boolean> readBatch = userOperateMarkExportRpc.isReadBatch(userOperateMarkDTOList);
        readBatch.forEach((operateType, result)->{
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_READ + operateType , result);
            if(!result){
                UserOperateMarkDTO userOperateMarkDTO = autoMarkReadMap.get(operateType);
                if(userOperateMarkDTO != null) {
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
                }
            }
        });
    }
}
