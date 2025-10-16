package com.jd.newnethp.diag.front.center.service.grayscale.impl;

import com.jd.abtest.sdk.TouchstoneSDK;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.ump.profiler.CallerInfo;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 试金石接口包装
 * @author liucaifu
 * @data 2021年07月26日
 */
@Service
public class ABTestServiceImpl implements ABTestService {

    Logger log= LoggerFactory.getLogger(ABTestServiceImpl.class);
    
    @Autowired
    private TouchstoneSDK touchstoneSDK;
    @Value("${ducc-env}")
    private String env;

    /**
     * 打标接口
     *
     * @param userInfo        用户信息，支持打标计算分流版本使用
     * @param expId           需要执行的实验ID
     * @param defaultExpLabel 该实验对应的默认实验版本
     * @return 实验版本
     */
    @Override
    public String getExpLabel(@NonNull UserInfo userInfo, @NonNull String expId, @NonNull String defaultExpLabel) {
        String expLabel;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETEXPLABEL);
        try {
            expLabel = touchstoneSDK.getExpLabel(userInfo, expId, defaultExpLabel);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getExpLabel | exception:{}", JsonUtil.toJSONString(e));
            expLabel = defaultExpLabel;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return StringUtils.isBlank(expLabel) ? defaultExpLabel : expLabel;
    }

    @Override
    public ExpLabel getExpLabelInfo(UserInfo userInfo, String expId, String defaultExpLabel) {
        ExpLabel defaultExpLabelInfo = new ExpLabel(defaultExpLabel);
        ExpLabel expLabel;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETEXPLABELINFO);
        try {
            log.info("ABTestServiceImpl -> getExpLabelInfo param-->expId:{},userInfo:{},defaultValue:{}",expId,JsonUtil.toJSONString(userInfo),JsonUtil.toJSONString(defaultExpLabel));
            expLabel = touchstoneSDK.getExpLabel(userInfo, expId, defaultExpLabelInfo);
            log.info("ABTestServiceImpl -> getExpLabelInfo result-->expId:{},result:{}",expId,JsonUtil.toJSONString(expLabel));
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getExpLabelInfo | exception:{}", JsonUtil.toJSONString(e));
            expLabel = defaultExpLabelInfo;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return Objects.isNull(expLabel) ? defaultExpLabelInfo : expLabel;
    }

    /**
     * 批量打标接口
     *
     * @param userInfo     用户信息，支持打标计算分流版本使用
     * @param expIdInfoMap 实验信息，key为需要执行的实验ID，value为该实验对应的默认实验版本，默认实验版本为托底版本
     * @return 分流结果集合
     */
    @Override
    public Map<String, String> batchGetExpLabel(@NonNull UserInfo userInfo, @NonNull Map<String, String> expIdInfoMap) {
        Map<String, String> result;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_BATCHGETEXPLABEL);
        try {
            result = touchstoneSDK.batchGetExpLabel(userInfo, expIdInfoMap);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> batchGetExpLabel | exception:{}", JsonUtil.toJSONString(e));
            result = expIdInfoMap;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result == null || result.size() == 0 ? expIdInfoMap : result;
    }

    /**
     * 获取实验版本Integer类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    @Override
    public Integer getIntParamValue(@NonNull String expId, @NonNull String expLabel,@NonNull String key, @NonNull Integer defaultValue) {
        Integer intValue;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETINTPARAMVALUE);
        try {
            intValue = touchstoneSDK.getIntValue(expId, expLabel, key, defaultValue);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getIntParamValue | exception:{}", JsonUtil.toJSONString(e));
            intValue = defaultValue;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return intValue == null ? defaultValue : intValue;
    }

    /**
     * 获取实验版本Double类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    @Override
    public Double getDoubleValue(@NonNull String expId, @NonNull String expLabel,@NonNull String key, @NonNull Double defaultValue) {
        Double doubleValue;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETDOUBLEVALUE);
        try {
            doubleValue = touchstoneSDK.getDoubleValue(expId, expLabel, key, defaultValue);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getDoubleValue | exception:{}", JsonUtil.toJSONString(e));
            doubleValue = defaultValue;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return doubleValue == null ? defaultValue : doubleValue;
    }

    /**
     * 获取实验版本String类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    @Override
    public String getStringValue(@NonNull String expId, @NonNull String expLabel, @NonNull String key, @NonNull String defaultValue) {
        String stringValue;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETSTRINGVALUE);
        try {
            stringValue = touchstoneSDK.getStringValue(expId, expLabel, key, defaultValue);
            log.info("ABTestServiceImpl -> getStringValue | stringValue={},expLabel={}", stringValue,expLabel);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getStringValue | exception:{}", JsonUtil.toJSONString(e));
            stringValue = defaultValue;
            //只有生产才报警
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return StringUtils.isBlank(stringValue) ? defaultValue : stringValue;
    }

    /**
     * 获取实验版本Boolean类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    @Override
    public Boolean getBooleanValue(@NonNull String expId, @NonNull String expLabel,@NonNull String key, @NonNull Boolean defaultValue) {
        Boolean booleanValue;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETBOOLEANVALUE);
        try {
            log.info("ABTestServiceImpl -> getBooleanValue | expId:{},expLabel:{},key:{},defaultValue:{}",expId,expLabel,key,defaultValue);
            booleanValue = touchstoneSDK.getBooleanValue(expId, expLabel, key, defaultValue);
            log.info("ABTestServiceImpl -> getBooleanValue | result:{}", booleanValue);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getBooleanValue | exception:{}", JsonUtil.toJSONString(e));
            booleanValue = defaultValue;
            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                UmpUtil.getInstance().error(callerInfo);
            }
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return booleanValue == null ? defaultValue : booleanValue;
    }

    @Override
    public ExpLabel getExpLabelAndReportByLog(UserInfo userInfo, ExpLabel defaultLabel) {
        if (StringUtil.isEmpty(userInfo.getUserPin()) || Objects.isNull(defaultLabel)) {
            return defaultLabel;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.TOUCHSTONE_GETEXPLABELANDREPORTBYLOG);
        try {
            Map<String, ExpLabel> expMap = new HashMap<>();
            expMap.put(defaultLabel.getExpId(), defaultLabel);
            log.info("ABTestServiceImpl -> getExpLabelAndReportByLog | userInfo:{},expMap:{}", userInfo, expMap);
            Map<String, ExpLabel> labelRes = touchstoneSDK.getExpLabelAndReportByLog(userInfo, expMap);
            if (!labelRes.isEmpty() && labelRes.containsKey(defaultLabel.getExpId())) {
                ExpLabel expLabel = labelRes.get(defaultLabel.getExpId());
                if(Objects.nonNull(expLabel)){
                    return expLabel;
                }
            }
            log.info("ABTestServiceImpl -> getExpLabelAndReportByLog | result:{}", labelRes);
        } catch (Exception e) {
            log.error("ABTestServiceImpl -> getExpLabelAndReportByLog | exception:{}", JsonUtil.toJSONString(e));
            if (FrontConstant.PRODUCTION_ENV.equals(env)) {
                UmpUtil.getInstance().error(callerInfo);
            }
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return defaultLabel;
    }
}
