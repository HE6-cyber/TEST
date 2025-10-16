package com.jd.newnethp.diag.front.center.service.generic.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GenericInvokeModel;
import com.jd.newnethp.diag.front.center.common.domain.GenericModel;
import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;
import com.jd.newnethp.diag.front.center.service.generic.GenericParse;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class GenericParseImpl implements GenericParse{


    @Value("${ducc-env}")
    private String env;

    @Value("${jsf.provider.alias}")
    private String alias;

    @Value("com.jd.medicine.b2c.base.export.domain.NhpClientInfo.token")
    private String nhpClientInfoToken;
    
    private Logger log = LogUtil.getLogger(getClass());
    

    /**
     * 泛化解析
     * @param genericModel
     * @return
     */
    @Override
    public InvokeModel parse(GenericModel genericModel){
        log.info("GenericParseImpl-->parse param:{}", JsonUtil.toJSONString(genericModel));
        Integer type = genericModel.getInterfaceConfig().getInteger("type");
        InvokeModel invokeModel = null;
        if(type.equals(1)){
            invokeModel = getRpcInvokeModel(genericModel);
        }
        log.info("GenericParseImpl-->parse result:{}", JsonUtil.toJSONString(invokeModel));
        return invokeModel;
    }

    private InvokeModel getRpcInvokeModel(GenericModel genericModel){
        BusinessConfig businessConfig = genericModel.getBusinessConfig();
        // 获取接口配置
        JSONObject interfaceModel = genericModel.getInterfaceConfig();
        // 获取jsf consumer信息
        JSONObject consumerConfig = interfaceModel.getJSONObject("consumerMsg");

        // 拼装jsf泛化调用信息
        GenericInvokeModel genericInvokeModel = new GenericInvokeModel();
        genericInvokeModel.setInterfaceId(interfaceModel.getString("interfaceId"));
        List<String> paramTypeList = interfaceModel.getObject("paramType",new TypeReference<List<String>>() {});
        if(CollectionUtil.isNotEmpty(paramTypeList)){
            genericInvokeModel.setType(paramTypeList.toArray(new String[]{}));
        }
        // 和前端对应的paramKey
        String paramKey = interfaceModel.getString("paramKey");
        if(StringUtil.isNotBlank(paramKey)){
            List<Object> paramList = genericModel.getParam().getObject(paramKey,new TypeReference<List<Object>>() {});
            // pin拼接
            List<Integer> pinIndex = interfaceModel.getObject("pinIndex",new TypeReference<List<Integer>>() {});
            if(CollectionUtil.isNotEmpty(pinIndex)){
                for(Integer index : pinIndex){
                    paramList.set(index,genericModel.getPin());
                }
            }
            genericInvokeModel.setParam(paramList.toArray());

        }
        genericInvokeModel.setAlias(consumerConfig.getString("alias"));
        genericInvokeModel.setExtendParam(consumerConfig.toJSONString());
        genericInvokeModel.setMethodName(interfaceModel.getString("methodName"));
        if(!FrontConstant.PRODUCTION_ENV.equals(env)){
            String aliasKey = alias+"."+genericInvokeModel.getInterfaceId()+"#"+interfaceModel.getString("methodName")+"."+"alias";
            log.info("GenericParseImpl-->getRpcInvokeModel alias key:{}",aliasKey);
            String realAlias = businessConfig.getString(aliasKey);
            log.info("GenericParseImpl-->getRpcInvokeModel alias key result:{}",realAlias);
            if(StringUtil.isNotBlank(realAlias)){
                genericInvokeModel.setAlias(realAlias);
            }
        }
        //初始化类型
        initConfigType(genericInvokeModel);
        return genericInvokeModel;
    }

    /**
     * 初始化类型
     * @param genericInvokeModel
     */
    private void initConfigType(GenericInvokeModel genericInvokeModel){
        for (int i = 0; i < Objects.requireNonNull(genericInvokeModel.getType()).length; i++) {
            String[] types = genericInvokeModel.getType();
            if(types==null || types.length==0){
                continue;
            }
            if("com.jd.medicine.b2c.base.export.domain.NhpClientInfo".equals(types[i])){
                NhpClientInfo nhpClientInfo=initNhpClientInfo();
                genericInvokeModel.getParam()[i] = nhpClientInfo;
            }
        }
    }

    /**
     * 初始化NhpClientInfo
     * @return
     */
    private NhpClientInfo initNhpClientInfo(){
        NhpClientInfo clientInfo=new NhpClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppToken(nhpClientInfoToken);
        clientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        return  clientInfo;
    }
}
