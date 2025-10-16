package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.ibatis.javassist.bytecode.stackmap.BasicBlock
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取心理评估落地页页面
 * @author zhangyafeng1
 * @date 2023-10-10 14:25
 */
class FrontFassGetPsychologicalAssessmentLandingPageScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetPsychologicalAssessmentLandingPageScript.class);

    private static DUCC_KEY_PRDFIX = "psychological_assessment_landing_page_";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private VegaService vegaService;

    private static defaultConfig = "{\"top\":{\"notHaveHistoricalConsultation\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/204222/10/36691/31856/652d25a1F574e8ab5/4c8f79d366cb9c31.png\",\"beneficialInfo\":{\"benefitList\":[{\"benefitNum\":\"3\",\"benefitCopywrite\":\"专业心理测试\",\"benefitUnit\":\"份\"},{\"benefitNum\":\"30\",\"benefitCopywrite\":\"电话咨询\",\"benefitUnit\":\"分钟\"},{\"benefitNum\":\"1\",\"benefitCopywrite\":\"心理评估报告\",\"benefitUnit\":\"套\"}],\"title\":\"评估后「我」可以获得什么\"},\"subtitle\":\"每个人都需要的心理“体检”\",\"title\":\"心理健康评估\"},\"haveHistoricalConsultation\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/7747/35/24004/5617/652cda4fFd6b37137/316193a6894d9c9a.png\",\"title2\":\"您上次咨询过的咨询师\",\"title\":\"欢迎回到心理健康服务中心\",\"introduction\":\"评估可梳理困扰，但真正解决问题需要正式心理咨询。研究表明，8~10次咨询后会明显改善。\"}},\"servieDetail\":{\"evaluation\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/204272/30/38302/293986/653cc1d2F5a0b5fbe/7b811d1c3536af50.png\",\"sort\":20,\"title\":\"用户评价\"},\"serviceIntroduction\":{\"m1\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/246423/32/804/756143/658a5cbeF34be4553/2791a0375f4e6c39.png\",\"title\":\"为什么做心理评估\"},\"m2\":{\"title\":\"此刻，你需要一次心理评估服务\",\"step2\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/98477/30/25272/272976/652cda89F0b43009f/c81dce6cf28c9131.png\",\"subtitle\":\"3份国际通用心理筛查量表\",\"title\":\"专业心理评测\"},\"step3\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/190022/28/39126/256388/652cda98Fb115a28f/c94504508f57335d.png\",\"subtitle\":\"整体评估 专业指导 自助训练\",\"copywriteList\":[{\"copywrite\":\"心理咨询建议\",\"sort\":\"01\"},{\"copywrite\":\"就医复诊建议\",\"sort\":\"02\"},{\"copywrite\":\"自助训练方法\",\"sort\":\"03\"},{\"copywrite\":\"心理科普建议\",\"sort\":\"04\"}],\"title\":\"个性化心理评估报告\"},\"step1\":{\"img\":\"https://m12.360buyimg.com/dripworks/jfs/t1/230571/25/11296/914551/6591a1c3F60825eb1/58072ef88ea5fba4.png\",\"subtitle\":\"京东自营 平台精选 国家认证心理咨询师\",\"title\":\"谁为我服务\"}},\"sort\":10,\"title\":\"服务介绍\"},\"serviceDescription\":{\"flowCopywriteList\":[{\"icon\":\"https://m12.360buyimg.com/dripworks/jfs/t1/90243/30/33899/5542/652cdb08F3df7e7fd/26c09d9b94b2b427.png\",\"copywrite\":\"01.支付服务\"},{\"icon\":\"https://m12.360buyimg.com/dripworks/jfs/t1/133666/13/40013/6860/652cdb0cF7be0a17a/cbc896de6ff5bdd5.png\",\"copywrite\":\"02.量表测评\"},{\"icon\":\"https://m12.360buyimg.com/dripworks/jfs/t1/184579/1/40082/7066/652cdb10F16effd0c/16a4d2cfbe7dcf4f.png\",\"copywrite\":\"03.30分钟电话\"},{\"icon\":\"https://m12.360buyimg.com/dripworks/jfs/t1/180042/23/41004/6432/652cdb15F71d37edd/133069597cfeeaa1.png\",\"copywrite\":\"04.评估报告\"}],\"sort\":30,\"title\":\"服务说明\",\"ruleCopywriteList\":[{\"copywrite\":\"心理评估包含量表和电话沟通，需要您提前预留时间，找个封闭、安静的环境后进行。\"},{\"copywrite\":\"请确保完成您的评估任务，这将帮助咨询师更了解您的当前状况、进行更准确的评估。\"},{\"copywrite\":\"服务中包含30分钟的电话访谈，请留意950开头的电话，访谈开始时间咨询师和您双方约定为准。\"},{\"copywrite\":\"若在您与咨询师协商好的时间内拒接电话，平台将视作您放弃评估。\"},{\"copywrite\":\"心理评估报告将在评估服务结束后，24小时内为您发送。\"}]}}}"

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetPsychologicalAssessmentLandingPageScript->run,binding:{}", JsonUtil.toJSONString(binding));
        // 从参数取得租户
        String tenantId = binding.getVariable("tenantId") as String;
        if (StringUtil.isBlank(tenantId)) {
            logger.error("FrontFassGetPsychologicalAssessmentLandingPageScript->run,无tenantId错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String userPin = binding.getVariable("pin") as String;
        String external = binding.getVariable("external") as String;
        //        if (StringUtil.isBlank(userPin)) {
//            logger.error("FrontFassGetPsychologicalAssessmentLandingPageScript->run,无pin错误");
//            throw BusinessException.asBusinessException(AppBusinessErrorCode.NEED_LOGIN);
//        }
        String duccKey;
        if(StringUtil.isNotBlank(external)){
            // 构造duccKey
            duccKey = new StringBuilder(DUCC_KEY_PRDFIX).append(external).append("_").append(tenantId).toString();
        }else{
            // 构造duccKey
            duccKey = new StringBuilder(DUCC_KEY_PRDFIX).append(tenantId).toString();
        }
        String duccConfigStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, defaultConfig);
        switch (tenantId) {
            case "JD8888":
                Map detail = dealJD8888(duccConfigStr, userPin);
                return detail;
        }
        return new HashMap();
    }

    /**
     * 处理公域心里咨询落地页配置
     * @param duccConfigStr
     * @param userPin
     * @return
     */
    private Map dealJD8888(String duccConfigStr, String userPin) {
        JSONObject configJson = JsonUtil.parseObject(duccConfigStr);
        Map configMap = (Map) CovertResultUtil.getFinalResult(configJson);

        // 将servieDetail的下层key提取出来放到list中
        Map servieDetailMap = (Map) configMap.get("servieDetail");
        List<Map<String, Object>> serviceDetailKeyList = new ArrayList<>();

        Iterator iterator = servieDetailMap.keySet().iterator();
        while(iterator.hasNext()) {
            String key = (String) iterator.next();
            Map detail = (Map) servieDetailMap.get(key);
            Integer sort = (Integer) detail.get("sort");
            String title = (String) detail.get("title");
            Map<String, Object> tempMap = new HashMap<>();
            tempMap.put("key", key);
            tempMap.put("sort", sort);
            tempMap.put("title", title);
            serviceDetailKeyList.add(tempMap);
        }

        Collections.sort(serviceDetailKeyList, new Comparator<Map<String, Object>>() {
            @Override
            int compare(Map<String, Object> o1, Map<String, Object> o2) {
                return ((Integer) o1.get("sort")).compareTo(((Integer) o2.get("sort")));
            }
        });
        configMap.put("serviceDetailKeyList", serviceDetailKeyList);

        Map<String, Object> param = new HashMap<>();
        param.put("pin", userPin);
        // 查询历史咨询信息
        Map extendMap = (Map) vegaService.executeScript("FrontFassGetHistoricalConsultationScript", param);
        extendMap.put("cardBusinessScene", 157);

        configMap.put("extendInfo", extendMap);

        return configMap;
    }
}
