package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

public class PageSupportIsMarkVegaInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());



    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        if(diagInfoDTO == null){
            return null;
        }
        JSONObject info = new JSONObject();
        JSONObject pageSupportComponentConfig = param.getJSONObject("pageSupportComponentConfig");
        JSONObject pageIdConfig = param.getJSONObject("pageSupportCoreConfig");
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        List<UserOperateMarkDTO> userOperateMarkDTOList = new ArrayList<>();
        //自动标记的逻辑
        Map<Long, UserOperateMarkDTO> autoMarkReadMap = new HashMap<>();
        for (Object componentId : componentIdList) {
            //默认是问诊单ID，为了兼容历史逻辑
            Long diagId = diagInfoDTO.getPlatformDiagId();
            String format = diagInfoDTO.getUserPin();
            if(diagId != null){
                format = String.format("%s_%s", diagInfoDTO.getUserPin(), diagId);
            }
            JSONObject component = pageSupportComponentConfig.getJSONObject(componentId.toString());
            if(component == null){
                continue;
            }
            JSONArray initBeans = component.getJSONArray(PageSupportConstant.COMPONENT_INIT_BEANS);
            List<String> initBeanList = initBeans.stream().map(item -> JsonUtil.parseObject(item.toString()).getString(PageSupportConstant.COMPONENT_INIT_BEAN)).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(initBeanList) && initBeanList.contains("PageSupportIsMarkVegaInit")) {
                Long operateType = component.getLong(PageSupportConstant.COMPONENT_OPERATE_TYPE);
                JSONArray operateList = component.getJSONArray("operateList");
                if (operateType == null && CollectionUtils.isEmpty(operateList)) {
                    continue;
                }
                if (operateType != null) {
                    UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
                    userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                    userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                    userOperateMarkDTO.setOperateType(operateType);
                    String operateId = component.getString(PageSupportConstant.COMPONENT_OPERATE_ID);
                    if (StringUtil.isNotBlank(operateId)) {
                        if (operateId.equals("onlyUserPin")) {
                            format = diagInfoDTO.getUserPin();
                        } else if (operateId.equals("sid")) {
                            format = String.format("%s_%s", diagInfoDTO.getUserPin(), StringUtil.isNotBlank(diagInfoDTO.getGid()) ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
                        } else if (operateId.equals("bidSid")) {
                            format = String.format("%s_bid_%s", diagInfoDTO.getUserPin(), StringUtil.isNotBlank(diagInfoDTO.getGid()) ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
                        }
                    }
                    userOperateMarkDTO.setPin(format);
                    userOperateMarkDTO.setUserPin(diagInfoDTO.getUserPin());
                    userOperateMarkDTOList.add(userOperateMarkDTO);
                    //设置默认值未操作过
                    info.put(PageSupportConstant.CONTEXT_PARAM_IS_READ + operateType, false);
                    if (component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK) != null
                            && component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK)) {
                        autoMarkReadMap.put(userOperateMarkDTO.getOperateType(), userOperateMarkDTO);
                    }
                } else if (!CollectionUtils.isEmpty(operateList)) {
                    for (Object o : operateList) {
                        JSONObject operateJson = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(o));
                        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
                        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                        userOperateMarkDTO.setOperateType(operateJson.getLong("operateType"));
                        String operateId = operateJson.getString("operateId");
                        if (operateId != null) {
                            if (operateId.equals("onlyUserPin")) {
                                format = diagInfoDTO.getUserPin();
                            } else if (operateId.equals("sid")) {
                                format = String.format("%s_%s", diagInfoDTO.getUserPin(), StringUtil.isNotBlank(diagInfoDTO.getGid()) ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
                            } else if (operateId.equals("bidSid")) {
                                format = String.format("%s_bid_%s", diagInfoDTO.getUserPin(), StringUtil.isNotBlank(diagInfoDTO.getGid()) ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
                            }
                        }
                        userOperateMarkDTO.setPin(format);
                        userOperateMarkDTO.setUserPin(diagInfoDTO.getUserPin());
                        userOperateMarkDTOList.add(userOperateMarkDTO);
                        //设置默认值未操作过
                        info.put(PageSupportConstant.CONTEXT_PARAM_IS_READ + o, false);
                        if (component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK) != null
                                && component.getBoolean(PageSupportConstant.COMPONENT_AUTO_MARK)) {
                            autoMarkReadMap.put(userOperateMarkDTO.getOperateType(), userOperateMarkDTO);
                        }
                    }
                }
            }
        }
        Map<Long, Boolean> readBatch = userOperateMarkExportRpc.isReadBatch(userOperateMarkDTOList);
        readBatch.forEach((operateType, result)->{
            info.put(PageSupportConstant.CONTEXT_PARAM_IS_READ + operateType , result);
            if(!result){
                UserOperateMarkDTO userOperateMarkDTO = autoMarkReadMap.get(operateType);
                if(userOperateMarkDTO != null) {
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
                }
            }
        });
        return info;
    }
}
