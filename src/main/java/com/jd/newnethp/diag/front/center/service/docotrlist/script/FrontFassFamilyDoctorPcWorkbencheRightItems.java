package com.jd.newnethp.diag.front.center.service.docotrlist.script;


import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;

import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2024/2/20
 * @Description:家医工作台查询权益关联医生列表
 * @Version 1.0
 */
public class FrontFassFamilyDoctorPcWorkbencheRightItems extends SingletonScript {

    @Resource
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassFamilyDoctorPcWorkbencheRightItems->run,binding={}", JsonUtil.toJSONString(binding));
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        try {
            String pin = (String)binding.getVariable("pin");
            CommonQueryDoctorListParam param = (CommonQueryDoctorListParam) binding.getVariables().get("faasParam");
            Map<String, Object> extendInfo = param.getExtendInfo();
            Map<String, Object> searchParamJson = (Map<String, Object>) extendInfo.get("searchParamJson");
            searchParamJson.put("pageNo",param.getPageIndex());
            searchParamJson.put("pageSize",param.getPageSize());
            logger.info("FrontFassFamilyDoctorPcWorkbencheRightItems->run,searchParamJson={}", JsonUtil.toJSONString(searchParamJson));
            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search((String) extendInfo.get("sceneCode"), searchParamJson);
            logger.info("FrontFassFamilyDoctorPcWorkbencheRightItems->run,searchResult={}", JsonUtil.toJSONString(searchResult));
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");

            if (CollectionUtil.isEmpty(doctorInfoList)) {
               return doctorListInfo;
            }
            List<Long> doctorIdListSettle = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            logger.info("FrontFassFamilyDoctorPcWorkbencheRightItems->run,doctorInfoList={}",JsonUtil.toJSONString(doctorIdListSettle));
            doctorListInfo.setDoctorIds(doctorIdListSettle);
            Integer pageIndex = Objects.isNull(searchResult.get("pageIndex")) ? 1 : (Integer) searchResult.get("pageIndex");
            doctorListInfo.setPageIndex(pageIndex);
            doctorListInfo.setPageSize(Objects.isNull(searchResult.get("pageSize")) ? 10 : (Integer) searchResult.get("pageSize"));
            doctorListInfo.setTotalCount(Objects.isNull(searchResult.get("resultCount")) ? 0L : Long.parseLong(searchResult.get("resultCount").toString()));
            doctorListInfo.setHasNextPage(pageIndex < (Objects.isNull(searchResult.get("pageCount")) ? 0 : (Integer) searchResult.get("pageCount")));
            //底层接口分页支持，不需要本地分页
            doctorListInfo.setNeedLocalPage(false);
            return doctorListInfo;
        }catch (Exception e){
            logger.error("FrontFassFamilyDoctorPcWorkbencheRightItems->run,error",e);
        }
        return doctorListInfo;
    }


}
