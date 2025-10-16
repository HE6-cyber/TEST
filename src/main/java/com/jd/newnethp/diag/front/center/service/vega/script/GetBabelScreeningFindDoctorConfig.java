package com.jd.newnethp.diag.front.center.service.vega.script;

import cn.hutool.core.util.ObjectUtil;
import com.jd.fastjson.JSON;
import com.jd.fastjson.JSONArray;
import com.jd.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.search.SimpleConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.PageIndexService;
import com.jd.newnethp.diag.front.center.service.search.SimpleConfigService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通天塔筛选找医生水滴配置获取
 * @author lijingyi30
 * @date 2024-08-06 16:47
 */
public class GetBabelScreeningFindDoctorConfig extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetBabelScreeningFindDoctorConfig.class);

    /**
     * DUCC
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * configId
     */
    private static final String CONFIG_ID = "configId";
    /**
     * configName-场景
     */
    private static final String MENTAL_HEALTH_CHANNEL_PAGE = "MentalHealthChannelPage_v2_JD8888";
    /**
     * 租户
     */
    private static final String TENANT_ID = "tenantId";

    /**
     * 列表服务
     */
    @Resource
    private PageIndexService pageIndexService;
    @Resource
    private SimpleConfigService simpleConfigService;

    @Override
    public Object run(Binding binding){
        logger.info("GetMentalHealthChannelPageFloor->run，脚本逻辑开始执行,binding={}",JsonUtil.toJSONString(binding));
        if(!binding.hasVariable(CONFIG_ID) || !binding.hasVariable(TENANT_ID)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map result = new HashMap();
        String configId = (String) binding.getVariable(CONFIG_ID);
        String tenantId = (String) binding.getVariable(TENANT_ID);
        if(StringUtil.isBlank(configId)){
            throw BusinessException.asBusinessException(new RpcResultErrorCode(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode(), "configId有误！"));

        }
        JSONObject configObject = queryConfigByConfigId(configId);
        if(Objects.isNull(configObject)){
            logger.info("GetMentalHealthChannelPageFloor->run，configId:{}下没有配置，返回空！", configId);
            return result;
        }
        //从ducc中查筛选器配置，匹配筛选字段
        JSONObject selectResult = querySelectShow(configObject);
        configObject.put("towelSelect",selectResult);
        //查筛选项内容
        getDoctorFilterBar(binding,tenantId,configObject);
        result.put("floorData", configObject);
        logger.info("GetMentalHealthChannelPageFloor->run，返回结果:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 根据configId查数据库中的基础配置
     * @param configId
     * @return
     */
    private JSONObject queryConfigByConfigId(String configId){
        SimpleConfig searchCriteriaConfig = simpleConfigService.queryByConfigId(Long.parseLong(configId));
        logger.info("SearchCriteriaConfigServiceImpl->queryByConfigId,searchCriteriaConfig={}",JsonUtil.toJSONString(searchCriteriaConfig));
        if(Objects.isNull(searchCriteriaConfig) || StringUtil.isBlank(searchCriteriaConfig.getConfigContent())){
            return null;
        }
        String config = searchCriteriaConfig.getConfigContent();
        JSONObject configObject = JSON.parseObject(config);
        if(Objects.isNull(configObject)){
            return null;
        }
        //基础配置处理
        baseConfigBuild(configObject);
        return configObject;
    }

    /**
     * 基础配置处理
     * @param configObject
     */
    private void baseConfigBuild(JSONObject configObject){
        JSONArray tagList = configObject.getJSONArray("tagList");
        if (CollectionUtil.isNotEmpty(tagList)) {
            for (int i = 0; i < tagList.size(); i++) {
                JSONObject tag = tagList.getJSONObject(i);
                if(Objects.isNull(tag)){
                    continue;
                }
                JSONArray benefitSecondTitle = tag.getJSONArray("benefitSecondTitle");
                List<String> benefitSecondTitleList = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(benefitSecondTitle)) {
                    for (int j = 0; j < benefitSecondTitle.size(); j++) {
                        JSONObject title = benefitSecondTitle.getJSONObject(j);
                        if(Objects.nonNull(title)){
                            benefitSecondTitleList.add(title.getString("benefitSecondSubTitle"));
                        }
                    }
                }
                tag.put("benefitSecondTitle",benefitSecondTitleList);
            }
        }
    }

    /**
     * 查筛选器
     * @param configObject
     * @return
     */
    private JSONObject querySelectShow(JSONObject configObject){
        JSONObject selectResult = new JSONObject();
        //查筛选器配置，用基础配置中的筛选器字段与筛选器中的标识做匹配
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, MENTAL_HEALTH_CHANNEL_PAGE, "{}");
        logger.info("GetMentalHealthChannelPageFloor->querySelectShow duccConfig={}", duccConfig);
        JSONObject jsonObject = JSON.parseObject(duccConfig);
        if(Objects.isNull(jsonObject) || Objects.isNull(jsonObject.getJSONArray("towelSelect"))){
            logger.error("GetMentalHealthChannelPageFloor->querySelectShow 没有配置筛选器");
            return null;
        }
        JSONArray towelSelect = jsonObject.getJSONArray("towelSelect");
        //基础配置中配置的筛选器字段
        String select = configObject.getString("select");
        JSONObject selectConfig = new JSONObject();
        for (int i = 0;i < towelSelect.size(); i++){
            JSONObject object = towelSelect.getJSONObject(i);
            if(Objects.isNull(object)){
                continue;
            }
            //筛选器标识字段
            String selectName = object.getString("select");
            //匹配基础配置中筛选器字段 与 筛选器配置中的筛选器标识
            if(select.equals(selectName)){
                //移除筛选器标识
                object.remove("select");
                selectConfig = object;
                break;
            }
        }
        if(ObjectUtil.isEmpty(selectConfig)){
            logger.error("GetMentalHealthChannelPageFloor->querySelectShow 没有配置筛选器,select={}",select);
            return null;
        }
        for(String key : selectConfig.keySet()){
            if(Objects.isNull(selectConfig.get(key))){
                continue;
            }
            // 过滤 enable 字段为 1 的 map，并按 sort 字段排序，移除sort字段和enable字段
            List<Map<String, Object>> selectMap = (List<Map<String, Object>>) selectConfig.get(key);
            List<Map<String, Object>> resultList = selectMap.stream()
                    .filter(map -> map.containsKey("enable") && (int) map.get("enable") == 1)
                    .sorted(Comparator.comparingInt(map -> (int) map.get("sort")))
                    .map(map -> {
                        Map<String, Object> resultMap = new HashMap<>(map);
                        resultMap.remove("sort");
                        resultMap.remove("enable");
                        return resultMap;
                    })
                    .collect(Collectors.toList());
            selectResult.put(key,resultList);
        }
        return selectResult;
    }

    /**
     * 查筛选项
     * @param binding
     * @param tenantId
     * @param configObject
     */
    private void getDoctorFilterBar(Binding binding,String tenantId,JSONObject configObject){
        try {
            String gpsParamer = "";
            if(binding.hasVariable("gps")){
                gpsParamer = binding.getVariable("gps").toString();
            }
            //支持接口传入租户
            DoctorFilterBarDTO dto = pageIndexService.getDoctorFilterBarByFaasScript(null,null,gpsParamer,tenantId,null);
            configObject.put("filterBarContent",dto);
        }catch (Exception e){
            logger.error("GetMentalHealthChannelPageFloor->getDoctorFilterBar，筛选项查找异常");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

    }
}
