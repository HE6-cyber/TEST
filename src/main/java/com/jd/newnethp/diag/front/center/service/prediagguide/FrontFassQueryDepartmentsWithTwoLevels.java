package com.jd.newnethp.diag.front.center.service.prediagguide;

import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取租户业务线科室列表
 * 用于H5、脚本AITriageDepartTransitionVega
 * @author lijingyi30
 * @date 2023-10-12 18:27
 */
public class FrontFassQueryDepartmentsWithTwoLevels extends SingletonScript {
    @Autowired
    private DepartmentInfoSearchExportClient departmentInfoSearchExportClient;

    private final static Set<Long>  ZHONGYI_FIRST_DEPARTMENT_LIST = Sets.newHashSet(13l,82l);

    private final String  TAG = "regions_tag";
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryDepartmentsWithTwoLevels.run,binding={}",JsonUtil.toJSONString(binding));
        String tenantId = "JD8888";
        if(binding.hasVariable("tenantId")){
            tenantId = (String) binding.getVariable("tenantId");
        }
        String businessType = "referralDepart";
        if (binding.hasVariable("departBusinessType")){
            businessType = binding.getVariable("departBusinessType").toString();
        }
        String tagType = null;
        if (binding.hasVariable("tagType")){
             tagType = binding.getVariable("tagType").toString();
        }
        TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
        tenantLineDepartQuery.setTenantCode(tenantId);
        tenantLineDepartQuery.setBusinessType(businessType);
        tenantLineDepartQuery.setPatientVisible(1);
        try {
            JsfResult<List<TenantLineDepartClientDTO>> result = departmentInfoSearchExportClient.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
            logger.info("FrontFassQueryDepartmentsWithTwoLevels.run,result={}",JsonUtil.toJSONString(result));
            Map map = new HashMap();
            List<TenantLineDepartClientDTO> data = result.getData();
            //如果是中医页面，需要过滤科室，只保留中医的科室
            if (TAG.equals(tagType)){
                data = data.stream().filter(e -> ZHONGYI_FIRST_DEPARTMENT_LIST.contains(e.getId())).collect(Collectors.toList());
                logger.info("FrontFassQueryDepartmentsWithTwoLevels.run,TAG={},data={}",TAG,JsonUtil.toJSONString(data));
            }
            map.put("result",data);
            return map;
        }catch (Exception e){
            logger.error("FrontFassQueryDepartmentsWithTwoLevels.run,rpc调用异常,",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}

