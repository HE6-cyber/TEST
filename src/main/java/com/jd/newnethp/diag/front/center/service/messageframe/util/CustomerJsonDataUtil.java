package com.jd.newnethp.diag.front.center.service.messageframe.util;

import IceInternal.Ex;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.oplog.center.export.dto.OpExtendsInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OpLogInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OpLogStatusEnum;
import com.jd.newnethp.diag.front.center.service.rpc.medical.LogExportServiceRpc;
import com.jd.security.auth.repak.com.gson.JsonObject;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 主数据hbase日志工具类
 *
 * @author chenweixu3
 */
@Component
public class CustomerJsonDataUtil {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DuccUtil duccUtil;

    public void setCardHospitalIconByTenantType(Map<String, Object> customerJsonDataMap,String tenantType,Integer businessScene){
        String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.TENANT_TYPE_CARD_ICON, "");
        if(StringUtil.isBlank(stringConfig)){
            defaultSetCardHospitalIconByTenantType(customerJsonDataMap);
            return;
        }
        JSONObject config = JsonUtil.parseObject(stringConfig);
        if(MapUtils.isEmpty(config)){
            defaultSetCardHospitalIconByTenantType(customerJsonDataMap);
            return;
        }
        JSONObject tenantTypeConfig = config.getJSONObject(tenantType);
        if(MapUtils.isEmpty(tenantTypeConfig)){
            defaultSetCardHospitalIconByTenantType(customerJsonDataMap);
            return;
        }

        try{
            JSONArray showSceneList = tenantTypeConfig.getJSONArray("showSceneList");
            if(CollectionUtil.isNotEmpty(showSceneList)){
                if(showSceneList.contains(businessScene)){
                    tenantTypeConfig.remove("showSceneList");
                    customerJsonDataMap.putAll(tenantTypeConfig);
                }else{
                    defaultSetCardHospitalIconByTenantType(customerJsonDataMap);
                }
            }else{
                tenantTypeConfig.remove("showSceneList");
                customerJsonDataMap.putAll(tenantTypeConfig);
            }
        }catch (Exception e){
            logger.info("CustomerJsonDataUtil-->setCardHospitalIconByTenantType icon获取错误",e);
        }

    }

    private void defaultSetCardHospitalIconByTenantType(Map<String, Object> customerJsonDataMap){
        customerJsonDataMap.put("showNewHospital",0);
        customerJsonDataMap.put("cardHospitalIcon","https://img11.360buyimg.com/imagetools/jfs/t1/221875/28/16462/1429/62676417Ecac06e70/0f20dc12fafb072e.png");
    }
}