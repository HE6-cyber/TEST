package com.jd.newnethp.diag.front.center.surveyplan;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @className: FrontFassQueryInstitutionDetail
 * @description: 查询非医机构信息
 * https://joyspace.jd.com/pages/6Iy3l91Ohcnm0s5MhsRI
 * @author: guoyi11
 * @date: 2023/6/12
 **/
public class FrontFassQueryInstitutionDetail  extends SingletonScript {
    /**
     * 生产上线需要换
     */
//    @JsfActuator(export = "com.jdh.nethp.doctor.base.client.service.standard.NonMedicalInstitutionExportClient", alias = "yanfa03_online", token = "1qaz2wsx", timeout = 1000)
    @JsfActuator(export = "com.jdh.nethp.doctor.base.client.service.standard.NonMedicalInstitutionExportClient", alias = "jdhyf", token = "123456", timeout = 1000)
    private JsfActuatorProxy jsfActuatorProxy;

    public static String  queryMethodName= "queryNonMedicalInstitution";

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryInstitutionDetail-binding={}", JSON.toJSON(binding));
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = new JSONObject(variables);
        Long institutionId = param.getLong("institutionId");
        String tenantId = param.getString("tenantId");
        if (null == institutionId || StringUtils.isBlank(tenantId)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map result = new HashMap();

        String redisKey = "FrontFassQueryInstitutionDetail_" + tenantId+institutionId;
        //读缓存，走泰山故障降级
        boolean redisSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,"FrontFassQueryInstitutionDetail_get_info_by_redis_switch",false);
        try {
            if (redisSwitch) {
                 logger.info("FrontFassQueryInstitutionDetail-get data by redisKey={}",redisKey);
                 String redisData = jimRedisService.get(redisKey);
                 if (StringUtils.isNotBlank(redisData)){
                     result.put("institutionDTOList",JSONObject.parseObject(redisData));
                     logger.info("FrontFassQueryInstitutionDetail-by redis result={}", JSON.toJSON(result));
                     return result;
                 }
            }
        } catch (Exception e) {
            logger.warn("FrontFassQueryInstitutionDetail get data by redis error,redisKey={}",redisKey,e);
        }

        String[] itemParameterTypes = new String[]{"com.jdh.nethp.doctor.base.client.param.nonMedicalInstitution.NonMedicalInstitutionParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};

        Map paramMap = new HashMap();
        paramMap.put("institutionId",institutionId);
        paramMap.put("tenantId",tenantId);

        Map buildClientInfo = buildClientInfo();
        Object[] itemArgs = new Object[2];
        itemArgs[0] = paramMap;
        itemArgs[1] = buildClientInfo;

        logger.info("FrontFassQueryInstitutionDetail->run,itemArgs={}", JsonUtil.toJSONString(itemArgs));
        Object jsfResultObj = jsfActuatorProxy.generalizationInvoke(queryMethodName, itemParameterTypes, itemArgs);
        logger.info("FrontFassQueryInstitutionDetail->run,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));

        if (Objects.isNull(jsfResultObj)) {
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR,"查询异常");
        }
        JSONObject jsonObject = JSONObject.parseObject(JsonUtil.toJSONString(jsfResultObj));
        boolean success = jsonObject.getBoolean("success");
        if (!success) {
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR,jsonObject.getString("msg"));
        }

        //存储缓存
        try {
            logger.info("FrontFassQueryInstitutionDetail-redisKey={}", redisKey);
            jimRedisService.setEx(redisKey,jsonObject.get("data").toString(),1, TimeUnit.HOURS);
        } catch (Exception e) {
            //降级缓存
            logger.warn("FrontFassQueryInstitutionDetail jimRedisService set error,redisKey={} ", redisKey,e);
        }

        result.put("institutionDTOList",jsonObject.get("data"));
        logger.info("FrontFassQueryInstitutionDetail- result={}", JSON.toJSON(result));
        return result;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "FrontFassQueryInstitutionDetail");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }
}
