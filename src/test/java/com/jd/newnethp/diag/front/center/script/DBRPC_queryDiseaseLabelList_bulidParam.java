package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * 查询疾病列表参数拼接
 *
 * @author zhangyafeng1
 * @date 2023-03-23 10:49
 */
public class DBRPC_queryDiseaseLabelList_bulidParam extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 互医查询疾病标签列表的业务线ID
     * 医带患标签专用业务线ID
     */
    public static final Long DISEASE_TENANT_LINE_ID = 702188025370119L;

    /**
     * 互医查询疾病标签列表的业务线ID
     * 处方等都在用的通用业务线ID
     */
    public static final Long COMMON_DISEASE_TENANT_LINE_ID = 702188025370118L;

    /**
     * 精神科复诊资料
     */
    public static final Long RECORD_TENANT_LINE_ID = 702188025370122L;

    /**
     * 卫材查询疾病标签列表的业务线ID
     */
    public static final Long WEICAI_DISEASE_TENANT_LINE_ID = 710028375815681L;

    @Override
    public Object run() {
        Binding binding = this.getBinding();
        Object param = binding.getVariable("param");
        logger.info("DBRPC_queryDiseaseLabelList->run|body:{}", JsonUtil.toJSONString(param));
        JSONObject paramJson = JsonUtil.parseObject(JsonUtil.toJSONString(param));
        String departmentId = paramJson.getString("departmentId");
        String diseaseTenantLine = paramJson.getString("diseaseTenantLine");
        String tenantType = paramJson.getString("tenantType");

        Map map = new HashMap();
        if("JD1000".equals(tenantType)){
            map.put("tenantCode", "JD1000");
            map.put("tenantLineId", WEICAI_DISEASE_TENANT_LINE_ID);
        }else{
            map.put("tenantCode", "JD8888");
            Long tenantLineId = DISEASE_TENANT_LINE_ID;
            if("common".equals(diseaseTenantLine)) {
                tenantLineId = COMMON_DISEASE_TENANT_LINE_ID;
            } else if("record".equals(diseaseTenantLine)){
                tenantLineId = COMMON_DISEASE_TENANT_LINE_ID;
                //tenantLineId = RECORD_TENANT_LINE_ID;
            }
            map.put("tenantLineId", tenantLineId);
        }
        if (StringUtil.isNotBlank(departmentId)) {
            map.put("secondDepartId", Long.valueOf(departmentId));
        }
        return map;
    }

}