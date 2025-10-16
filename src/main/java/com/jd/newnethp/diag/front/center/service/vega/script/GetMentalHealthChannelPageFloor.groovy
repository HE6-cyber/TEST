package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.fastjson.JSON
import com.jd.fastjson.JSONArray
import com.jd.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 脚本名称：FrontFassGetMentalHealthChannelPageFloor
 * 需求文档：https://cf.jd.com/pages/viewpage.action?pageId=1257256552
 * 获取心理健康服务中心频道页楼层信息
 * @author zhangyafeng1
 * @date 2023-05-14 02:17
 */
class GetMentalHealthChannelPageFloor extends SingletonScript {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetMentalHealthChannelPageFloor.class);

    /**
     * DUCC
     */
    @Autowired
    private DuccUtil duccUtil;
    /**
     * configName
     */
    private static final String CONFIG_NAME = "configName";
    /**
     * tenantId
     */
    private static final String TENANT_ID = "tenantId";
    /**
     * configName-场景
     */
    private static final String MENTAL_HEALTH_CHANNEL_PAGE = "MentalHealthChannelPage";


    /**
     * 脚本入口
     */
    @Override
    Object run(Binding binding) {
        logger.info("GetMentalHealthChannelPageFloor->run，脚本逻辑开始执行");
        // 获取ducc中的楼层配置
        String duccKey = MENTAL_HEALTH_CHANNEL_PAGE;
        String configName = (String) binding.getVariable(CONFIG_NAME);
        String tenantId = (String) binding.getVariable(TENANT_ID);
        if(StringUtil.isNotBlank(configName) && StringUtil.isNotBlank(tenantId)){
            duccKey = configName+"_"+tenantId;
            String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");
            logger.info("GetMentalHealthChannelPageFloor->run，脚本逻辑开始执行 duccConfig={}", duccConfig);
            JSONObject jsonObject = JSON.parseObject(duccConfig)
            // 从ducc得到配置之后，遍历一遍去掉咨询师和医生列表楼层中的医生信息，医生信息不直接返回给前端，需要前端用tag+疾病来查询
            JSONObject doctorFloor = jsonObject.getJSONObject("doctorFloor");
            if (Objects.nonNull(doctorFloor)) {
                JSONArray tagList = doctorFloor.getJSONArray("tagList");

                if (CollectionUtil.isNotEmpty(tagList)) {
                    for (int i = 0; i < tagList.size(); i++) {

                        JSONObject tag = tagList.getJSONObject(i);
                        // 移除对象中的医生信息，不直接返回给前端，医生信息需要前端用tag+疾病来查询
                        logger.info("GetMentalHealthChannelPageFloor->run，脚本逻辑开始执行 tag={}", JsonUtil.toJSONString(tag));
                        JSONArray benefitSecondTitle = tag.getJSONArray("benefitSecondTitle");
                        List<String> benefitSecondTitleList = new ArrayList<>();
                        if (CollectionUtil.isNotEmpty(benefitSecondTitle)) {
                            for (int j = 0; j < benefitSecondTitle.size(); j++) {
                                JSONObject title = benefitSecondTitle.getJSONObject(j);
                                benefitSecondTitleList.add(title.get("benefitSecondSubTitle"))
                            }
                        }
                        tag.put("benefitSecondTitle",benefitSecondTitleList);
                        JSONArray diseaseList = tag.getJSONArray("diseaseList");
                        if (CollectionUtil.isNotEmpty(diseaseList)) {
                            for (int j = 0; j < diseaseList.size(); j++) {
                                JSONObject disease = diseaseList.getJSONObject(j);
                                disease.remove("doctorList");
                            }
                        }
                    }
                }
            }
            Map result = new HashMap();
            result.put("floorData", jsonObject)
            logger.info("GetMentalHealthChannelPageFloor->run，返回结果:{}", result);
            return result;
        }else {
            String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");
            logger.info("GetMentalHealthChannelPageFloor->run，脚本逻辑开始执行 duccConfig={}", duccConfig);
            JSONObject jsonObject = JSON.parseObject(duccConfig)
            // 从ducc得到配置之后，遍历一遍去掉咨询师和医生列表楼层中的医生信息，医生信息不直接返回给前端，需要前端用tag+疾病来查询
            JSONObject doctorFloor = jsonObject.getJSONObject("doctorFloor");
            if (Objects.nonNull(doctorFloor)) {
                JSONArray tagList = doctorFloor.getJSONArray("tagList");
                if (CollectionUtil.isNotEmpty(tagList)) {
                    for (int i = 0; i < tagList.size(); i++) {
                        JSONObject tag = tagList.getJSONObject(i);
                        // 移除对象中的医生信息，不直接返回给前端，医生信息需要前端用tag+疾病来查询
                        JSONArray diseaseList = tag.getJSONArray("diseaseList");
                        if (CollectionUtil.isNotEmpty(diseaseList)) {
                            for (int j = 0; j < diseaseList.size(); j++) {
                                JSONObject disease = diseaseList.getJSONObject(j);
                                disease.remove("doctorList");
                            }
                        }
                    }
                }
            }
            Map result = new HashMap();
            result.put("floorData", jsonObject)
            logger.info("GetMentalHealthChannelPageFloor->run，返回结果:{}", result);
            return result;
        }
    }
}
