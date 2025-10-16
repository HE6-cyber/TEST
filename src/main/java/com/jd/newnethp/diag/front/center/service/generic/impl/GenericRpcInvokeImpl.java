package com.jd.newnethp.diag.front.center.service.generic.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.jd.jsf.gd.GenericService;
import com.jd.jsf.gd.config.ConsumerConfig;
import com.jd.jsf.gd.filter.AbstractFilter;
import com.jd.jsf.gd.registry.RegistryFactory;
import com.jd.jsf.gd.util.Constants;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.jsffilter.LogidTraceFilter;
import com.jd.medicine.base.common.jsffilter.UmpJsfFilter;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.GenericInvokeModel;
import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.generic.GenericInvoke;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 泛化服务
 *
 * @author fengshuo15
 * @date 2021-01-27 16:14
 */

@Component("genericRpcInvokeImpl")
public class GenericRpcInvokeImpl implements GenericInvoke {

    private static final ConcurrentHashMap<String, ConsumerConfig<GenericService>> genericMap = new ConcurrentHashMap<>();

    @Value("${ducc-env}")
    private String env;

    private Logger log = LogUtil.getLogger(getClass());
    /**
     * 泛化执行
     *
     * @param invokeModel
     * @return
     */
    @Override
    public Object genericInvoke(InvokeModel invokeModel) {

        CallerInfo callerInfo = null;
        try{

            log.info("GenericInvokeImpl->genericInvoke parent param:{}", invokeModel);
            GenericInvokeModel genericInvokeModel = (GenericInvokeModel) invokeModel;
            // 拼接ump
            callerInfo = UmpUtil.getInstance().start(genericInvokeModel.getInterfaceId()+"-"+genericInvokeModel.getMethodName());
            log.info("GenericInvokeImpl->genericInvoke children param:{}", genericInvokeModel);
            GenericService genericService = getGenericService(genericInvokeModel);
            log.info("GenericInvokeImpl->genericInvoke->$invoke param methodName:{},type:{},param:{}", genericInvokeModel.getMethodName(), genericInvokeModel.getType(), JsonUtil.toJSONString(genericInvokeModel.getParam()));
            Object result = genericService.$invoke(genericInvokeModel.getMethodName(), genericInvokeModel.getType(), genericInvokeModel.getParam());
            log.info("GenericInvokeImpl->genericInvoke->$invoke result {}", result);
            if (null == result) {
                log.info("GenericInvokeImpl->genericInvoke rpc 调用异常 返回结果为空!");
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }

            HashMap<String, Object> map = (HashMap<String, Object>) result;
            if((map.get("code")) == null){
                log.info("GenericInvokeImpl->genericInvoke rpc 调用异常");
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }else{
                return result;
            }
        }catch (BusinessException e) {
            log.error("GenericInvokeImpl->genericInvoke rpc business exception invokeMsg:{}",JsonUtil.toJSONString(invokeModel), e);
            throw new BusinessException(e.getErrorCode());
        } catch (Throwable e) {
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
            log.error("GenericInvokeImpl->genericInvoke rpc cause throwable exception invokeMsg:{}",JsonUtil.toJSONString(invokeModel), e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }


    /**
     * 获取泛化服务
     *
     * @param genericInvokeModel
     * @return
     */
    private GenericService getGenericService(GenericInvokeModel genericInvokeModel) {
        log.info("GenericInvokeImpl->getGenericService extendParam:{}", genericInvokeModel.getExtendParam());
        String cacheKey = genericInvokeModel.getInterfaceId()+"-"+genericInvokeModel.getAlias();
        ConsumerConfig<GenericService> cacheConsumerConfig = genericMap.get(cacheKey);
        if(cacheConsumerConfig == null){
            ConsumerConfig<GenericService> consumerConfig = JsonUtil.parseObject(genericInvokeModel.getExtendParam(), ConsumerConfig.class);
            cacheConsumerConfig = consumerConfig;
            cacheConsumerConfig.setRegistry(RegistryFactory.getRegistryConfigs());
            cacheConsumerConfig.setAlias(genericInvokeModel.getAlias());
            cacheConsumerConfig.setFilter(Lists.newArrayList((AbstractFilter) new LogidTraceFilter(),new UmpJsfFilter()));
            genericMap.putIfAbsent(cacheKey,cacheConsumerConfig);
        }
        log.info("GenericInvokeImpl->getGenericService result:{}", JsonUtil.toJSONString(cacheConsumerConfig));
        return cacheConsumerConfig.refer();
    }


}
