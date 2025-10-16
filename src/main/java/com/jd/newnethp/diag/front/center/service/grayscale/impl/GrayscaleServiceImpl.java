package com.jd.newnethp.diag.front.center.service.grayscale.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.PropertyListener;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.SimpleGrayscaleDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.grayscale.PageABTestBusinessService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Data;
import lombok.Setter;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 灰度实现
 * @author zhangkai317
 * @date 2021年05月12日
 */
@Service
public class GrayscaleServiceImpl implements GrayscaleService, InitializingBean {
    @Setter
    @Resource
    private DuccUtil duccUtil;

    @Setter
    @Autowired
    private ABTestService abTestService;

    @Setter
    @Autowired
    private ConfiguratorManager configuratorManager;

    private static final AtomicReference<Map<String,Map<String,BusinessGrayscaleConfig>>> grayscaleConfigMap = new AtomicReference<>();

    /**
     * 当用户是未登录的时候，需要不显示，而且当切量开关改成100的时候，未登录的也需要展示 因此有这个值
     */
    public static final String HASH_CODE_100_STR="d";

    /**
     * sku配置信息
     */
    private Cache<String, String> grayscaleConfigCache = CacheBuilder
            .newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Logger logger = LogUtil.getLogger(GrayscaleServiceImpl.class);

    @Override
    public boolean simpleGrayscale(String grayscaleId, String grayscaleTarget, Boolean... defaultResult) {
        logger.debug("GrayscaleServiceImpl-->simpleGrayscale grayscaleId:{},grayscaleTarget:{},defaultResult:{}",grayscaleId,grayscaleTarget,JsonUtil.toJSONString(defaultResult));
        boolean dftValue = defaultResult.length == 0 || defaultResult[0] == null || defaultResult[0];

        try{
            String grayscaleConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SIMPLE_GRAYSCALE_CONFIG,"");
            logger.debug("GrayscaleServiceImpl-->simpleGrayscale result:{}",grayscaleConfigStr);
            JSONObject jsonObject = JsonUtil.parseObject(grayscaleConfigStr);
            SimpleGrayscaleDTO simpleGrayscaleDTO = jsonObject.getObject(grayscaleId,new TypeReference<SimpleGrayscaleDTO>(){});
            if(Objects.isNull(simpleGrayscaleDTO) || Objects.isNull(simpleGrayscaleDTO.getType())){
                return dftValue;
            }
            // type 灰度类型 0:不灰度,1:白名单模式,2:灰度模式,3:混合模式
            if(Integer.valueOf(0).equals(simpleGrayscaleDTO.getType())){
                return false;
            }else if(Integer.valueOf(1).equals(simpleGrayscaleDTO.getType())){
                return this.getWhiteListResult(simpleGrayscaleDTO,grayscaleTarget);
            }else if(Integer.valueOf(2).equals(simpleGrayscaleDTO.getType())){
                return this.getRateResult(simpleGrayscaleDTO,grayscaleTarget);
            }else if(Integer.valueOf(3).equals(simpleGrayscaleDTO.getType())){
                if(this.getWhiteListResult(simpleGrayscaleDTO,grayscaleTarget)){
                    return true;
                }
                return this.getRateResult(simpleGrayscaleDTO,grayscaleTarget);

            }
        }catch (Exception e){
            logger.info("GrayscaleServiceImpl-->simpleGrayscale error!",e);
        }
        return dftValue;
    }

    @Override
    public Boolean pageSimpleGrayscale(PageABTestDTO pageABTestDTO) {
        logger.info("GrayscaleServiceImpl-->pageSimpleGrayscale param:{}",JsonUtil.toJSONString(pageABTestDTO));
        String pageName = pageABTestDTO.getPageName();
        if(StringUtil.isBlank(pageName)){
            return false;
        }
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.PAGE_SIMPLE_GRAYSCALE_CONFIG,"");
        logger.info("GrayscaleServiceImpl-->pageSimpleGrayscale pageAbConfig:{}",config);
        if(StringUtil.isBlank(config)){
            return false;
        }
        JSONObject jsonConfig = JsonUtil.parseObject(config);
        JSONObject pageNameConfig = jsonConfig.getJSONObject(pageABTestDTO.getPageName());
        if(MapUtils.isEmpty(pageNameConfig)){
            return false;
        }
        List<JSONObject> abConfig = pageNameConfig.getObject("ab",new TypeReference<List<JSONObject>>(){});
        String testId = "";
        // 如果没有ab默认页面全ab
        if(CollectionUtil.isNotEmpty(abConfig)){
            Map<String,Object> paramMap = pageABTestDTO.getParamMap();
            if(MapUtils.isEmpty(paramMap)){
                return false;
            }
            //按照order升序
            abConfig.sort(Comparator.comparing(o -> o.getInteger("order")));
            for(JSONObject json : abConfig){
                String paramKey = json.getString("paramKey");
                if(paramMap.containsKey(paramKey)){
                    String nowTestId = pageABTestDTO.getPageName()+paramKey;
                    String beanName = json.getString("beanName");
                    if(StringUtil.isBlank(beanName)){
                        testId = nowTestId;
                        break;
                    }
                    try {
                        PageABTestBusinessService pageABTestBusinessService = SpringContextHolder.getBean(beanName);
                        testId = pageABTestBusinessService.abTest(pageABTestDTO, json, nowTestId);
                        break;
                    }catch (Exception e){
                        testId = nowTestId;
                        logger.info("GrayscaleServiceImpl-->pageSimpleGrayscale defaultAB beanName:{}",beanName);
                    }
                    break;
                }
            }
        }
        if(StringUtil.isBlank(testId)){
            testId = pageABTestDTO.getPageName();
        }
        return simpleGrayscale(testId,pageABTestDTO.getExperimenter(),false);
    }

    @Override
    @JProfiler(jKey = "GrayscaleServiceImpl-pageTouchstone", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PageTouchstoneResult pageTouchstone(PageABTestDTO pageABTestDTO) {
        if(StringUtil.isBlank(pageABTestDTO.getExperimenter())){
            pageABTestDTO.setExperimenter(pageABTestDTO.getPin());
        }
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultBool(Objects.isNull(pageABTestDTO.getBoolDefaultValue()) ? Boolean.TRUE : pageABTestDTO.getBoolDefaultValue());
        logger.info("GrayscaleServiceImpl-->pageTouchstone param:{}",JsonUtil.toJSONString(pageABTestDTO));
        String pageName = pageABTestDTO.getPageName();
        if(StringUtil.isBlank(pageName)){
            return pageTouchstoneResult;
        }
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.PAGE_SIMPLE_GRAYSCALE_CONFIG,"");
        logger.debug("GrayscaleServiceImpl-->pageTouchstone pageAbConfig:{}",config);
        if(StringUtil.isBlank(config)){
            return pageTouchstoneResult;
        }
        JSONObject jsonConfig = JsonUtil.parseObject(config);
        JSONObject pageNameConfig = jsonConfig.getJSONObject(pageABTestDTO.getPageName());
        if(MapUtils.isEmpty(pageNameConfig)){
            return pageTouchstoneResult;
        }
        List<JSONObject> abConfig = pageNameConfig.getObject("ab",new TypeReference<List<JSONObject>>(){});
        String testId = "";
        Boolean defaultResult = pageNameConfig.getBoolean("defaultResult");
        // 如果没有ab默认页面全ab
        if(CollectionUtil.isNotEmpty(abConfig)){
            Map<String,Object> paramMap = pageABTestDTO.getParamMap();
            if(MapUtils.isNotEmpty(paramMap)){
                //按照order升序
                abConfig.sort(Comparator.comparing(o -> o.getInteger("order")));
                for(JSONObject json : abConfig){
                    String paramKey = json.getString("paramKey");
                    if(paramMap.containsKey(paramKey)){
                        defaultResult = json.getBoolean("defaultResult");
                        String nowTestId = pageABTestDTO.getPageName()+paramKey;
                        String beanName = json.getString("beanName");
                        if(StringUtil.isBlank(beanName)){
                            testId = nowTestId;
                            break;
                        }
                        try {
                            PageABTestBusinessService pageABTestBusinessService = SpringContextHolder.getBean(beanName);
                            testId = pageABTestBusinessService.abTest(pageABTestDTO, json, nowTestId);
                            break;
                        }catch (Exception e){
                            testId = nowTestId;
                            logger.info("GrayscaleServiceImpl-->pageTouchstone defaultAB beanName:{}",beanName);
                        }
                        break;
                    }
                }
            }

        }
        defaultResult = Objects.nonNull(defaultResult) ? defaultResult : Objects.nonNull(pageABTestDTO.getBoolDefaultValue()) ? pageABTestDTO.getBoolDefaultValue() : true;
        if(StringUtil.isBlank(testId)){
            testId = pageABTestDTO.getPageName();
        }
        pageABTestDTO.setBoolDefaultValue(defaultResult);
        pageTouchstoneResult.setGrayscaleResultBool(defaultResult);
        getPageTouchstoneResult(pageNameConfig,pageABTestDTO,pageTouchstoneResult,testId);
        return pageTouchstoneResult;
    }

    private void grayscaleResultParamDefDiffWarning(PageABTestDTO pageABTestDTO,PageTouchstoneResult pageTouchstoneResult){
        boolean isWarning = Objects.nonNull(pageABTestDTO.getBoolDefaultValue())
                && Objects.equals(pageTouchstoneResult.getRunning(),Boolean.FALSE)
                && !Objects.equals(pageABTestDTO.getBoolDefaultValue(),pageTouchstoneResult.getGrayscaleResultBool());
        if(isWarning){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GRAYSCALE_RESULT_DEF_DIFF_ERROR,String.format("试金石实验结束,入参默认结果与真实实验结果不符,logId=[%s],实验者:[%s],实验:[%s],入参默认值:[%s],结果:[%s]",
                    MDC.get(SystemConstant.RX_LOGID),pageABTestDTO.getExperimenter(),pageABTestDTO.getPageName(),pageABTestDTO.getBoolDefaultValue(),pageTouchstoneResult.getGrayscaleResultBool()));
        }
    }

    @Override
    public PageTouchstoneResult pageTouchstone(String pin, String ABName, Map<String, Object> paramMap, Boolean defaultValue) {
        PageABTestDTO pageABTest = new PageABTestDTO();
        pageABTest.setPin(pin);
        pageABTest.setPageName(ABName);
        pageABTest.setParamMap(paramMap);
        pageABTest.setBoolDefaultValue(defaultValue);
        return this.pageTouchstone(pageABTest);
    }

    @Override
    public BusinessTouchstoneResult getBusinessTouchstoneResult(BusinessTouchstoneParam param) {
        BusinessTouchstoneResult result = new BusinessTouchstoneResult();
        if(Objects.isNull(param)){
            return null;
        }
        result.setGrayscaleResult(param.getDefaultVal());
        if(StringUtil.isAllBlank(param.getModule(),param.getExperimentKey(),param.getExperimenter())){
            return result;
        }

        Map<String, Map<String, BusinessGrayscaleConfig>> grayscaleMap = grayscaleConfigMap.get();
        if(MapUtils.isEmpty(grayscaleMap)){
            return result;
        }

        Map<String,BusinessGrayscaleConfig> moduleConfig = grayscaleMap.get(param.getModule());
        if(MapUtils.isEmpty(moduleConfig)){
            return result;
        }
        BusinessGrayscaleConfig config = moduleConfig.get(param.getExperimentKey());
        if(Objects.isNull(config)){
            return result;
        }

        try{
            String expId = config.getExpId();
            UserInfo userInfo = new UserInfo();
            userInfo.setUserPin(param.getExperimenter());
            ExpLabel label = abTestService.getExpLabelInfo(userInfo, expId, config.getDefaultLabel());

            String stringValue;
            if(label.isRunning()){
                stringValue = abTestService.getStringValue(expId, label.getLabel(), config.getResultKey(), config.getDefaultVal());
            }else{
                Profiler.businessAlarm(UmpCustomKeyConstant.BUSINESS_TOUCHSTONE_OVER,String.format("试金石实验id【%s】已经结束或过期!请联系相关产品或研发确定最终灰度实验版本并修改配置-->business_grayscale_config!", expId));
                String defaultVal = config.getDefaultVal();
                stringValue = StringUtil.isBlank(defaultVal) ? param.getDefaultVal() : defaultVal;
            }
            Map<String,String> mapping = config.getMapping();
            logger.info("GrayscaleServiceImpl-->getBusinessTouchstoneResult-->experimenter:{},label:{},value:{},mapping:{}",param.getExperimenter(),JsonUtil.toJSONString(label),stringValue,JsonUtil.toJSONString(mapping));
            result.setExperimentId(expId);
            result.setBuriedStr(label.getBuriedStr());
            result.setResultKey(config.getResultKey());
            result.setLabel(label.getLabel());
            if(mapping != null && mapping.containsKey(stringValue)){
                result.setGrayscaleResult(mapping.get(stringValue));
            }
        }catch (Exception e){
            logger.info("GrayscaleServiceImpl-->getBusinessTouchstoneResult error",e);
        }
        return result;
    }



    private void getPageTouchstoneResult(JSONObject pageNameConfig,PageABTestDTO pageABTestDTO,PageTouchstoneResult pageTouchstoneResult,String testId){
        //获取testId和试金石实验id的匹配
        Map<String,String> touchstoneExpIdMapping = pageNameConfig.getObject("touchstoneExpIdMapping",new TypeReference<Map<String,String>>(){});
        // 获取testId和试金石参数key的映射
        Map<String,String> touchstoneParamMapping = pageNameConfig.getObject("touchstoneParamMapping",new TypeReference<Map<String,String>>(){});

        String defaultResultString = pageNameConfig.getString("defaultResultString");
        Double defaultResultDouble = pageNameConfig.getDouble("defaultResultDouble");
        Integer defaultResultInt = pageNameConfig.getInteger("defaultResultInt");
        if(MapUtils.isEmpty(touchstoneExpIdMapping) ||
                StringUtil.isBlank(touchstoneExpIdMapping.get(testId)) ||
                MapUtils.isEmpty(touchstoneParamMapping) ||
                StringUtil.isBlank(touchstoneParamMapping.get(testId))){
            // 如果testId和试金石的实验id不匹配或者没有配置走自己的灰度逻辑
            boolean result = simpleGrayscale(testId,pageABTestDTO.getExperimenter(),pageABTestDTO.getBoolDefaultValue());
            pageTouchstoneResult.setGrayscaleResultBool(result);
            pageTouchstoneResult.setGrayscaleResultDouble(defaultResultDouble);
            pageTouchstoneResult.setGrayscaleResultString(defaultResultString);
            pageTouchstoneResult.setGrayscaleResultInt(defaultResultInt);
            pageTouchstoneResult.setExperimentId(testId);
            pageTouchstoneResult.setRunning(Boolean.FALSE);
            this.grayscaleResultParamDefDiffWarning(pageABTestDTO,pageTouchstoneResult);
            return;
        }
        String expId = touchstoneExpIdMapping.get(testId);
        String key = touchstoneParamMapping.get(testId);
        pageTouchstoneResult.setExperimentId(expId);
        pageTouchstoneResult.setParamKey(key);
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(StringUtil.isBlank(pageABTestDTO.getExperimenter()) ? "abTest-null" : pageABTestDTO.getExperimenter());
        // 试金石接口调用
        //判断是否需要上报埋点
        ExpLabel labelInfo = null;
        boolean reportFlag = false;
        if(touchstoneExpIdMapping.containsKey("reportLabel")){
            String reportLabel = touchstoneExpIdMapping.get("reportLabel");
            if("true".equalsIgnoreCase(reportLabel)){
                reportFlag = true;
            }
        }
        if(reportFlag){
            ExpLabel defaultLabel = new ExpLabel("base");
            defaultLabel.setExpId(expId);
            labelInfo = abTestService.getExpLabelAndReportByLog(userInfo,defaultLabel);
        } else {
            labelInfo = abTestService.getExpLabelInfo(userInfo, expId, "base");
        }
        pageTouchstoneResult.setRunning(labelInfo.isRunning());
        if(!labelInfo.isRunning()) {
            Profiler.businessAlarm(UmpCustomKeyConstant.TOUCHSTONE_OVER, String.format("试金石实验id【%s】已经结束或过期!请联系相关产品或研发确定最终灰度实验版本并修改配置!", expId));
            pageTouchstoneResult.setGrayscaleResultBool(true);
            pageTouchstoneResult.setGrayscaleResultString(StringUtil.isBlank(defaultResultString) ? "1" : defaultResultString);
            pageTouchstoneResult.setGrayscaleResultDouble(Objects.isNull(defaultResultDouble) ? 1.0D : defaultResultDouble);
            pageTouchstoneResult.setGrayscaleResultInt(Objects.isNull(defaultResultInt) ? 1 : defaultResultInt);
            pageTouchstoneResult.setBuriedStr(labelInfo.getBuriedStr());
            this.grayscaleResultParamDefDiffWarning(pageABTestDTO, pageTouchstoneResult);
            return;
        }
        pageTouchstoneResult.setBuriedStr(labelInfo.getBuriedStr());
        String label = labelInfo.getLabel();
        pageTouchstoneResult.setLabel(label);

        Map<String,String> resultMapping = pageNameConfig.getObject("touchstoneDefResultMapping",new TypeReference<Map<String,String>>(){});
        String result = MapUtils.isNotEmpty(resultMapping) ? resultMapping.get(testId) : "";
        // 获取当前实验在试金石配置的label的反参类型映射
        Map<String,String> expValueMapping = pageNameConfig.getObject("expValueMapping",new TypeReference<Map<String,String>>(){});
        if(MapUtils.isEmpty(expValueMapping) || StringUtil.isBlank(expValueMapping.get(testId))){
            Boolean boolResult = pageABTestDTO.getBoolDefaultValue();
            if(boolResult != null && StringUtil.isNotBlank(result)){
                try {
                    boolResult = Boolean.valueOf(result);
                }catch (Exception e){
                    logger.info("GrayscaleServiceImpl-->getPageTouchstoneResult bool result error val:{}",result,e);
                }
            }
            pageTouchstoneResult.setGrayscaleResultBool(abTestService.getBooleanValue(expId,label,key, boolResult != null && boolResult));
            return;
        }
        switch (expValueMapping.get(testId)) {
            case "string":
                pageTouchstoneResult.setGrayscaleResultString(abTestService.getStringValue(expId, label, key, StringUtil.isNotBlank(result) ? result : "base"));
                break;
            case "double":
                double douRes = 0.0D;
                if(StringUtil.isNotBlank(result)){
                    try {
                        douRes = Double.parseDouble(result);
                    }catch (Exception e){
                        logger.info("GrayscaleServiceImpl-->getPageTouchstoneResult double result error val:{}",result,e);
                    }
                }
                pageTouchstoneResult.setGrayscaleResultDouble(abTestService.getDoubleValue(expId, label, key, douRes));
                break;
            case "int":
                int intRes = 0;
                if(StringUtil.isNotBlank(result)){
                    try {
                        intRes = Integer.parseInt(result);
                    }catch (Exception e){
                        logger.info("GrayscaleServiceImpl-->getPageTouchstoneResult int result error val:{}",result,e);
                    }
                }
                pageTouchstoneResult.setGrayscaleResultInt(abTestService.getIntParamValue(expId, label, key, intRes));
                break;
            default:
                Boolean boolResult = pageABTestDTO.getBoolDefaultValue();
                if(boolResult != null && StringUtil.isNotBlank(result)){
                    try {
                        boolResult = Boolean.valueOf(result);
                    }catch (Exception e){
                        logger.info("GrayscaleServiceImpl-->getPageTouchstoneResult bool result error val:{}",result,e);
                    }
                }
                pageTouchstoneResult.setGrayscaleResultBool(abTestService.getBooleanValue(expId, label, key, boolResult != null && boolResult));
                break;
        }
    }

    /**
     * 白名单返回结果
     * @param simpleGrayscaleDTO
     * @param grayscaleTarget
     * @return
     */
    private boolean getWhiteListResult(SimpleGrayscaleDTO simpleGrayscaleDTO,String grayscaleTarget){
        List<String> whiteList = simpleGrayscaleDTO.getWhiteList();
        return CollectionUtil.isNotEmpty(whiteList) && whiteList.contains(grayscaleTarget);
    }

    /**
     * 灰度模式
     * @param simpleGrayscaleDTO
     * @param grayscaleTarget
     * @return
     */
    private boolean getRateResult(SimpleGrayscaleDTO simpleGrayscaleDTO,String grayscaleTarget){
        Integer rate = simpleGrayscaleDTO.getRate();
        if(rate!=null){
            int grayscaleTargetHashCode = grayscaleTarget.hashCode();
            //userPinHashCode绝对值
            int grayscaleTargetHashCodeAbs = Math.abs(grayscaleTargetHashCode);
            //根据userPinHashCode绝对值获取槽位
            int pinPoint =  grayscaleTargetHashCodeAbs % simpleGrayscaleDTO.getBaseNum();
            return pinPoint < rate;
        }
        return false;
    }

    public static void main(String[] args) {
        String config = "{\n" +
                "\t\"card\":{\n" +
                "\t\t\"118\":{\n" +
                "\t\t\t\"expId\":\"1\",\n" +
                "\t\t\t\"defaultLabel\":\"base\",\n" +
                "\t\t\t\"resultKey\":\"result\",\n" +
                "\t\t\t\"defaultVal\":\"118\",\n" +
                "\t\t\t\"mapping\":{\n" +
                "\t\t\t\t\"base\":\"118\",\n" +
                "\t\t\t\t\"new\":\"118_1\"\n" +
                "\t\t\t}\n" +
                "\t\t}\n" +
                "\t}\n" +
                "}";
        Map<String, Map<String, GrayscaleServiceImpl.BusinessGrayscaleConfig>> c = JsonUtil.parseObject(config,new TypeReference<Map<String, Map<String, GrayscaleServiceImpl.BusinessGrayscaleConfig>>>(){});
        System.out.println(JsonUtil.toJSONString(c));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        // 加载文案配置
        this.configuratorManager.addListener(new PropertyListener.CustomPropertyListener(DuccResource.CORE_SYSTEM.resource, DuccConstant.BUSINESS_GRAYSCALE_CONFIG) {
            @Override
            public void onUpdate(Property property) {
                Object value = property.getValue();
                if (value == null) {
                    return;
                }
                try {
                    Map<String,Map<String,BusinessGrayscaleConfig>> configMap = JsonUtil.parseObject(value.toString(),new TypeReference<Map<String,Map<String,BusinessGrayscaleConfig>>>(){});
                    grayscaleConfigMap.set(configMap);
                    logger.info("GrayscaleServiceImpl-->business_grayscale_config,key:{},value:{}",property.getKey(),property.getValue());
                } catch (Exception e) {
                    logger.error("GrayscaleServiceImpl-->business_grayscale_config-->error.key:{}, value:{}, version:{}", property.getKey(), property.getValue(), property.getVersion(), e);
                }
            }
        });
    }

    @Data
    private static class BusinessGrayscaleConfig{
        /**
         * 实验id
         */
        private String expId;

        /**
         * 默认llabel
         */
        private String defaultLabel;

        /**
         * 试金石resultKey
         */
        private String resultKey;

        /**
         * 默认实验结果
         */
        private String defaultVal;

        /**
         * 结果映射
         */
        private Map<String,String> mapping;
    }
}
