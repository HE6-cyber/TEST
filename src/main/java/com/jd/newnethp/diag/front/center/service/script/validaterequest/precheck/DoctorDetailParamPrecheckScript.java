package com.jd.newnethp.diag.front.center.service.script.validaterequest.precheck;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.RsaUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * 医生主页接口参数前置校验
 * @author pengdeman
 */
public class DoctorDetailParamPrecheckScript extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private static final String PRIVATE_KEY = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAKFA1wrIOyetxDTtEwzkauptSwKixG0aa7iLQxauSnvByvmg7QeqIM4+kVHI/bEYQnfJoVZ0lIuVOPvVhA4an6AZ+AG80rRYmye+JqtS2RZDSD0p8KJwindS/8PQCXbMVFSlDrfuaP0dR9H0FN0AlPbXAVNS7tcr6S/4EtDqgHufAgMBAAECgYBRRSKcVoop11QZ8Jo3Vy/jcq3paCtjaXt9CQMI/VKgyO0JnueXg1EBYVtQQuJJTRbC1KYxspPjPZP4qIXjrdtgwZqTrv/7u5vA290b0DEjeNY5dwXC/eNVBj+Y/IYuIeLBbq/KEGCM9H7ihMl5QprZrjGSML+UhITs59uli1fFIQJBAODflwp2sOrmI0L/8edzD6WzuJ47JMgIMib8twBZXdwb2KW/FweZnQ8oTI0w3JRD2vSYuKWiaQVr9GQHle0hVokCQQC3kt18P3BzXnS6Kc+/GM1a1b5uuluqyPallPequWyI+gkvbq/T7M0otWyKb0NHUKBNR1n5GbtkMA6yWBrVNrbnAkAbk6/tK5MUq3ZlkAe1b4nas0iPtwcStNaZq2Ix28PD63JNGTsUxoTZSALjSbuzPwMJ/fSe82TXsl59KeT7+JupAkANwvvJobPbYjxb7GB/ketrINTq1hujHPeoiBdc/BOP3TatEJ4rw/fJUnh1lEu13+x0fqHXE7/Bjfy8D/DLBRQHAkB/4BcbJ7TJuHTiAQQi8Sm/gaS9Yl4x05ic+kCMsoE11N/ooKs6tJuouxu4P/b/Sg19WwtA4Tg60VS5XVQylhs9";

    /**
     * 1分钟内限制最大请求数
     */
    private static final int ONE_MINUTE_MAX_REQUEST_COUNT = 50;
    /**
     * 10分钟内限制最大请求数
     */
    private static final int TEN_MINUTE_MAX_REQUEST_COUNT = 100;
    /**
     * 1小时内限制最大请求数
     */
    private static final int ONE_HOUR_MAX_REQUEST_COUNT = 150;
    /**
     * 4小时内限制最大请求数
     */
    private static final int FOUR_HOUR_MAX_REQUEST_COUNT = 200;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object run(Binding binding) {
        //logger.info("DoctorDetailParamPrecheckScript->请求参数：{}", binding.getVariables());
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.TRUE);
        try {
            // 医生id为0的请求不处理
            if (binding.hasVariable("body")) {
                String bodyStr = binding.getVariable("body").toString();
                if (StringUtil.isNotBlank(bodyStr) && Objects.equals("{}", bodyStr)) {
                    logger.error("DoctorDetailParamPrecheckScript->请求参数异常！bodyStr={}，pin={}", bodyStr, binding.getVariable("pin"));
                    return this.buildParamErrorResult(binding.getVariables());
                }
            }
            // 黑名单配置
            if (!binding.hasVariable("cookie")) {
                logger.info("DoctorDetailParamPrecheckScript->黑名单请求！没有cookie！");
                return this.buildRateLimitResult(binding.getVariables());
            }
            if (binding.hasVariable("cookie")) {
                String c = String.valueOf(binding.getVariable("cookie"));
                if (Objects.equals(c, "_gia_d=1")) {
                    logger.info("DoctorDetailParamPrecheckScript->黑名单请求！cookie异常！cookie1={}", c);
                    return this.buildFalseDataResult(binding.getVariables());
                }
                if (c.contains("98075014.17338097434721505326342.1733809743.1735259214.1736931606.7")) {
                    logger.info("DoctorDetailParamPrecheckScript->黑名单请求！cookie异常！cookie3={}", c);
                    return this.buildFalseDataResult(binding.getVariables());
                }
                // rn没有这个
//                if (!c.contains("__jdv") && !c.contains("hyautotest")) {
//                    logger.info("DoctorDetailParamPrecheckScript->黑名单请求！cookie异常！不存在jdv");
//                    return this.buildFalseDataResult(binding.getVariables());
//                }
//                if (!c.contains("__jdb")) {
//                    logger.info("DoctorDetailParamPrecheckScript->黑名单请求！cookie异常！不存在jdb");
//                    return this.buildFalseDataResult(binding.getVariables());
//                }
            }
            // 医生id加密校验
            try {
                if (binding.hasVariable("body")) {
                    String bodyStr = binding.getVariable("body").toString();
                    if (StringUtil.isNotBlank(bodyStr)) {
                        Map<String, Object> body = JsonUtil.parseObject(bodyStr, Map.class);
                        if (MapUtils.isNotEmpty(body) && Objects.nonNull(body.get("d"))) {
                            String doctorId = body.get("doctorId").toString();
                            byte[] decData = RsaUtil.decryptByPrivateKey(EncodeUtil.decodeBase64(body.get("d").toString()), PRIVATE_KEY);
                            String decryptDoctorId = new String(decData, StandardCharsets.UTF_8);
                            if (!Objects.equals(doctorId, decryptDoctorId)) {
                                logger.error("DoctorDetailParamPrecheckScript->医生id加密校验失败！doctorId={}, decryptDoctorId={}", doctorId, decryptDoctorId);
                            }
                        } else {
                            logger.error("DoctorDetailParamPrecheckScript->body验证异常！没有加密医生id字段！request={}", JsonUtil.toJSONString(binding.getVariables()));
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("DoctorDetailParamPrecheckScript->body验证异常！", e);
            }
            if (binding.hasVariable("ip")) {
                String ip = (String) binding.getVariable("ip");
                if (Objects.equals(ip, "222.240.242.175")) {
                    logger.info("DoctorDetailParamPrecheckScript->黑名单请求！ip={}", ip);
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }
            // 白名单配置
            if (binding.hasVariable("agent")) {
                String agent = (String) binding.getVariable("agent");
                if (agent.contains("http://seo.jd.com") || agent.contains("jdhapp") || agent.contains("jdapp")) {
                    logger.info("DoctorDetailParamPrecheckScript->白名单请求！agent={}", agent);
                    return result;
                }
            }
            if (binding.hasVariable("referer")) {
                String referer = (String) binding.getVariable("referer");
                if (referer.contains("https://cont.jd.com")) {
                    logger.info("DoctorDetailParamPrecheckScript->白名单请求！referer={}", referer);
                    return result;
                }
            }
            // 根据pin限制速率处理逻辑
            if (binding.hasVariable("pin") && Boolean.TRUE) {
                logger.info("DoctorDetailParamPrecheckScript->pin={}", binding.hasVariable("pin"));
                String pin = (String) binding.getVariable("pin");
                // 限制某个用户访问次数
                String oneMinuteKey = "doctor_detail_one_minute_rate_limit_pin:"+pin;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，用户【%s】请求频率过高触发限制【每分钟限制请求%s次】, logId=%s", pin, ONE_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String tenMinuteKey = "doctor_detail_ten_minute_rate_limit_pin:"+pin;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，用户【%s】请求频率过高触发限制【每10分钟限制请求%s次】, logId=%s", pin, TEN_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String oneHourKey = "doctor_detail_one_hour_rate_limit_pin:"+pin;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，用户【%s】请求频率过高触发限制【每1小时限制请求%s次】, logId=%s", pin, ONE_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String fourHourKey = "doctor_detail_four_hour_rate_limit_pin:"+pin;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，用户【%s】请求频率过高触发限制【每4小时限制请求%s次】, logId=%s", pin, FOUR_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }

            // 根据ip限制速率处理逻辑
            if (binding.hasVariable("ip") && Boolean.TRUE) {
                logger.info("DoctorDetailParamPrecheckScript->ip={}", binding.hasVariable("ip"));
                String ip = (String) binding.getVariable("ip");
                // 限制某个用户访问次数
                String oneMinuteKey = "doctor_list_one_minute_rate_limit_ip:"+ip;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，ip【%s】请求频率过高触发限制【每分钟限制请求%s次】, pin=%s, logId=%s", ip, ONE_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String tenMinuteKey = "doctor_list_ten_minute_rate_limit_ip:"+ip;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，ip【%s】请求频率过高触发限制【每10分钟限制请求%s次】, pin=%s, logId=%s", ip, TEN_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String oneHourKey = "doctor_list_one_hour_rate_limit_ip:"+ip;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，ip【%s】请求频率过高触发限制【每1小时限制请求%s次】, pin=%s, logId=%s", ip, ONE_HOUR_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String fourHourKey = "doctor_list_four_hour_rate_limit_ip:"+ip;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生主页接口，ip【%s】请求频率过高触发限制【每4小时限制请求%s次】, pin=%s, logId=%s", ip, FOUR_HOUR_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }

        } catch (Exception e) {
            logger.error("DoctorDetailParamPrecheckScript error=", e);
        }
        return result;
    }

    private Map<String, Object> buildFalseDataResult(Map params){
        params.put("dataType", "falseData");
        this.monitorUp(params);
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.FALSE);
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("0001");
        jsfResult.setMsg("ok");
        String data = "{\"averageResponseTimeDTO\":{\"averageResponseTime\":\"299\",\"prefixText\":\"平均等待\",\"suffixText\":\"\",\"timeUnit\":\"分钟\"},\"departmentId\":68,\"doctorAuthenticationList\":[{\"authenticationName\":\"资格证\",\"content\":\"\",\"icon\":\"https://img14.360buyimg.com/imagetools/jfs/t1/172281/26/30402/6558/63539c7aE73490098/6c599dd0a45866c1.png\",\"type\":\"1\"},{\"authenticationName\":\"执业证\",\"content\":\"执业证书编号：1903******16\",\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/174278/38/30696/6576/63539c7fE885f69c0/81cf212aa703b196.png\",\"type\":\"2\"},{\"authenticationName\":\"人脸识别认证\",\"content\":\"所有服务均由医生本人提供\",\"icon\":\"https://img12.360buyimg.com/imagetools/jfs/t1/155808/36/31032/6807/63539c84E86688975/a92fd30984252706.png\",\"type\":\"3\"}],\"doctorDescList\":[{\"content\":\"神经病，牙科神经病\",\"title\":\"专业擅长\",\"type\":\"goodAt\"},{\"content\":\"李娜，主任医师，副教授，硕士。1989年毕业于南京医科大学口腔系。自1989年起在江苏省口腔医院牙体牙髓科、儿童牙科从事临床、教学、科研工作。发表论文40多篇。主持、参与多项科研项目。对疑难复杂病例的诊疗具有丰富的临床经验。主要从事成人和儿童口腔临床工作。\",\"title\":\"个人简介\",\"type\":\"doctorResume\"},{\"content\":\"获得两届京东好医生称号\",\"title\":\"表彰荣誉\",\"type\":\"commendationHonor\"}],\"doctorId\":252510889221,\"doctorLabel\":{\"diseaseLabel\":[{\"count\":\"40例\",\"disease\":\"口腔溃疡\",\"highlight\":0},{\"count\":\"3例\",\"disease\":\"根尖周炎\",\"highlight\":0},{\"count\":\"1例\",\"disease\":\"疱疹\",\"highlight\":0}],\"doctorLabel\":[{\"tagId\":\"10579\",\"entityType\":2,\"tagValue\":\"null\",\"prioritySecondLevelSort\":1,\"entityId\":\"252510889652\",\"priorityLevelSort\":1,\"tagName\":\"3届京东好医生\",\"extAttr\":\"{\\\"iconUrl\\\":\\\"https://jkimg11.360buyimg.com/imagetools/jfs/t1/192748/13/42588/5480/65f80738F796f5823/9c8cf481eea1a8d9.png\\\"}\",\"parentTagId\":\"10570\",\"priorityLevel\":1,\"showInClient\":true,\"labelStyle\":2,\"labelDesc\":\"\\\"京东好医生\\\"是由京东互联网医院根据医生真实线上服务的患者量、回复情况、患者评价等因子综合评选出来最受患者认可的\\\"好医生\\\"。\",\"iconUrl\":\"https://jkimg11.360buyimg.com/imagetools/jfs/t1/192748/13/42588/5480/65f80738F796f5823/9c8cf481eea1a8d9.png\",\"entityTagRelationDTOList\":[{\"parentTagId\":\"10539\",\"showInClient\":false,\"tagId\":\"10540\",\"entityType\":2,\"tagValue\":\"null\",\"entityId\":\"252510889652\",\"tagName\":\"2022年京东好医生\",\"type\":3,\"status\":1},{\"parentTagId\":\"10539\",\"showInClient\":false,\"tagId\":\"10541\",\"entityType\":2,\"tagValue\":\"null\",\"entityId\":\"252510889652\",\"tagName\":\"2023年京东好医生\",\"type\":3,\"status\":1},{\"parentTagId\":\"10539\",\"showInClient\":false,\"tagId\":\"10684\",\"entityType\":2,\"tagValue\":\"null\",\"entityId\":\"252510889652\",\"tagName\":\"2024年京东好医生\",\"type\":3,\"status\":1}],\"status\":1},{\"parentTagId\":\"10515\",\"priorityLevel\":2,\"showInClient\":true,\"tagId\":\"10601\",\"entityType\":2,\"tagValue\":\"null\",\"prioritySecondLevelSort\":2,\"entityId\":\"252510889652\",\"priorityLevelSort\":1,\"tagName\":\"知名专家\",\"type\":3,\"status\":1},{\"parentTagId\":\"10570\",\"priorityLevel\":3,\"showInClient\":true,\"tagId\":\"10669\",\"entityType\":2,\"tagValue\":\"null\",\"prioritySecondLevelSort\":1,\"entityId\":\"252510889652\",\"priorityLevelSort\":1,\"tagName\":\"可加号\",\"extAttr\":\"{}\",\"status\":1},{\"parentTagId\":\"10570\",\"priorityLevel\":3,\"showInClient\":true,\"tagId\":\"10574\",\"entityType\":2,\"tagValue\":\"null\",\"prioritySecondLevelSort\":2,\"entityId\":\"252510889652\",\"priorityLevelSort\":3,\"tagName\":\"可处方\",\"extAttr\":\"{}\",\"status\":1}],\"generalLabel\":[{\"tagBackgroundUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/188013/34/36519/1049/64dd89fcF942d4974/200f1148ded5e0c3.png\",\"tagContent\":\"三甲\",\"tagField\":\"topThreeHospitals\",\"tagSort\":0,\"tagType\":1,\"tagUrl\":\"\"}],\"marketingLabel\":[{\"extendInfo\":{\"tagDetail\":{\"tagList\":[{\"icon\":\"\",\"tagName\":\"2024年京东好医生\"},{\"icon\":\"\",\"tagName\":\"2023年京东好医生\"},{\"icon\":\"\",\"tagName\":\"2022年京东好医生\"}],\"tagIntro\":\"\\\"京东好医生\\\"是由京东健康互联网医院根据医生真实线上服务的患者量、回复情况、患者评价等因子综合评选出来最受患者认可的\\\"好医生\\\"。\",\"title\":\"荣膺3届京东好医生\"}},\"showFlag\":true,\"tagContent\":\"3届京东好医生\",\"tagField\":\"10539\",\"tagSort\":8,\"tagType\":2},{\"showFlag\":true,\"tagBackgroundUrl\":\"\",\"tagContent\":\"知名专家\",\"tagField\":\"singleDisease\",\"tagSort\":4,\"tagType\":9,\"tagUrl\":\"\"},{\"tagBackgroundUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/141079/25/33723/1140/63f5eb77Fb075a2d2/2783c5c3df6cd4c6.png\",\"tagContent\":\"可开方\",\"tagField\":\"openRx\",\"tagSort\":1,\"tagType\":1,\"tagUrl\":\"\"}]},\"doctorOnLineStatus\":true,\"doctorPin\":\"jd_pEBeBeSZLhQc\",\"doctorProfession\":true,\"doctorServiceDataList\":[{\"content\":\"73%\",\"title\":\"好评率\"},{\"content\":\"10\",\"title\":\"接诊量\"},{\"content\":\"100\",\"title\":\"平均等待\",\"unit\":\"分钟\"},{\"content\":\"19999\",\"title\":\"粉丝数\"},{\"content\":\"22\",\"title\":\"从业年限\",\"unit\":\"年\"}],\"doctorTagList\":[],\"extendInfo\":{\"eventTracking\":{\"touchstone_expids\":\"tsabtest|base64|SkRITmV0aHBQYXRpZW50XzU1NzMxfG5ldzE|tsabtest\"},\"goodAtTags\":[],\"doctorHomeUrl\":\"https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=252510889221&querySentence=李娜\",\"vipRecommendedDoctor\":false,\"isOnTimeInsuranceFlag\":true,\"doctorVideoPic\":\"https://img11.360buyimg.com/imagetools/jfs/t1/91221/2/37652/309067/646de772Fefa69de5/e173dfe9024e9ad7.png\",\"isOnTimeInsuranceUrl\":\"https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no\"},\"famous\":false,\"fastRx\":true,\"floatingWindowInfos\":[],\"followed\":false,\"haveFeedbackInfo\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010074722,\"hospitalName\":\"北京医科大\",\"hospitalReplace\":false,\"imageUrl\":\"jfs/t1/117756/32/28121/47829/62b98196E5b86d533/6acd40c9475dbd81.jpg\",\"isStar\":false,\"lowestSku\":9091951,\"name\":\"李娜\",\"patientDiaryUrl\":\"\",\"professionName\":\"医生\",\"professionType\":1,\"riskDoctor\":0,\"secondDepartId\":7300061,\"secondDepartName\":\"儿童口腔科\",\"sectionName\":\"儿童口腔科\",\"serviceInviteStatus\":false,\"serviceList\":[{\"businessTypeId\":0,\"currentPrice\":\"148\",\"desc\":\"不限次沟通\",\"doctorId\":252510889652,\"doctorServiceType\":1,\"extDesc\":\"适合进行详细全面的咨询，不限次沟通\",\"extendInfo\":{\"button\":\"去问诊\"},\"isJdVolunteer\":false,\"jdPrice\":\"148\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"\",\"sceneCode\":\"basic\",\"serviceGroupId\":1,\"serviceSceneTime\":\"48小时\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9091951,\"skuImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/77984/7/22391/3689/63105bffE5d8f1e8a/9964afafedfe8ece.png\",\"skuLinkUrl\":\"https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=68&doctorId=252510889652&skuId=9091951&serviceTypeId=1&querySentence=张耀国\",\"skuName\":\"张耀国 儿童口腔科 主任医师 南京医科大学附属口腔医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"/\"},{\"businessTypeId\":0,\"comerMarkType\":2,\"currentPrice\":\"480\",\"desc\":\"可传图片 交流充分\",\"doctorId\":252510889652,\"doctorServiceType\":1,\"extDesc\":\"和医生电话沟通，交流问题更充分\",\"extendInfo\":{\"button\":\"去问诊\"},\"isJdVolunteer\":false,\"jdPrice\":\"428\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"起\",\"sceneCode\":\"basic\",\"serviceGroupId\":3,\"serviceSceneTime\":\"10/15分钟\",\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":9091975,\"skuImg\":\"https://img10.360buyimg.com/imagetools/jfs/t1/161082/33/29988/3522/63105cdaE5288379d/aef38a73f1eba755.png\",\"skuLinkUrl\":\"https://m.healthjd.com/s/phoneInquiryNew?doctorId=252510889652&id=252510889652&skuId=9091975&serviceTypeId=3&querySentence=张耀国\",\"skuName\":\"张耀国 儿童口腔科 主任医师 南京医科大学附属口腔医院 基础电话服务\",\"sourceId\":1,\"sourceName\":\"京东\"},{\"businessTypeId\":19,\"comerMarkType\":7,\"currentPrice\":\"0\",\"desc\":\"免费预约线下就诊\",\"doctorId\":252510889652,\"doctorServiceMarkDTO\":{\"markContent\":\"1月17日有号\"},\"doctorServiceType\":1,\"extDesc\":\"医院挂不到，免费来加号\",\"extendInfo\":{\"button\":\"去问诊\"},\"isJdVolunteer\":false,\"jdPrice\":\"0\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"免预约费\",\"sceneCode\":\"basic\",\"serviceGroupId\":1005,\"serviceTypeId\":4,\"serviceTypeName\":\"门诊加号\",\"skuId\":9290034,\"skuImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/202957/17/26479/3831/6315eefaE7ea9a04b/76c4c5a5d514f1be.png\",\"skuLinkUrl\":\"https://m.healthjd.com/s/phoneInquiryStep1?id=252510889652&skuId=9290034&serviceTypeId=4&sourceId=1&querySentence=张耀国\",\"skuName\":\"李娜 儿童口腔科 主任医师 南京医科大学附属口腔医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"\"},{\"businessTypeId\":0,\"comerMarkType\":2,\"currentPrice\":\"60\",\"desc\":\"面对面沟通\",\"doctorId\":252510889652,\"doctorServiceType\":1,\"extDesc\":\"和医生面对面沟通，观察病情更仔细\",\"extendInfo\":{\"button\":\"去问诊\"},\"isJdVolunteer\":false,\"jdPrice\":\"60\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"起\",\"sceneCode\":\"basic\",\"serviceGroupId\":2,\"serviceSceneTime\":\"10/15分钟\",\"serviceTypeId\":2,\"serviceTypeName\":\"视频问诊\",\"skuId\":9106810,\"skuImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\"skuLinkUrl\":\"https://m.healthjd.com/s/videoInquiryNew?doctorId=252510889652&id=252510889652&skuId=9106810&serviceTypeId=2&querySentence=张耀国\",\"skuName\":\"李娜 儿童口腔科 主任医师 南京医科大学附属口腔医院 基础视频服务\",\"sourceId\":1,\"sourceName\":\"京东\"},{\"businessTypeId\":30,\"comerMarkType\":6,\"currentPrice\":\"3000\",\"desc\":\"全病程医生陪伴\",\"doctorId\":252510889652,\"doctorServiceType\":1,\"extDesc\":\"专属医生会员，全病程医生陪伴\",\"extendInfo\":{\"button\":\"去问诊\"},\"isJdVolunteer\":false,\"jdPrice\":\"3000\",\"jdVolunteer\":false,\"mainSceneCode\":\"privateDoctorNew1\",\"onSellStatus\":8,\"priceDesc\":\"起\",\"sceneCode\":\"privateDoctorNew1\",\"serviceGroupId\":1095,\"serviceSceneTime\":\"1个月\",\"serviceTypeId\":1,\"serviceTypeName\":\"私人医生\",\"skuId\":100057446666,\"skuImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/82460/8/22027/3736/63105d8bE17f4a105/f490cc8026c4e4cd.png\",\"skuLinkUrl\":\"https://laputa-yf.healthjd.com/private-doctor/privateDoctor/home?doctorId=252510889652&querySentence=张耀国\",\"skuName\":\"李娜 儿童口腔科 主任医师 南京医科大学附属口腔医院 私人医生1个月\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"/\"}],\"star\":false,\"status\":1,\"teacherId\":1,\"teacherTitle\":\"主任医师\",\"tenantId\":\"JD8888\"}";
        DoctorDetailConfigDTO doctorDetailConfigDTO = JsonUtil.parseObject(data, DoctorDetailConfigDTO.class);
        jsfResult.setData(doctorDetailConfigDTO);
        result.put("resultInfo", jsfResult);
        return result;
    }

    /**
     * 构建限速结果
     * @return
     */
    private Map<String, Object> buildRateLimitResult(Map params) {
        this.monitorUp(params);
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.FALSE);
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("202000");
        jsfResult.setMsg("请求过于频繁");
        result.put("resultInfo", jsfResult);
        return result;
    }

    private Map<String, Object> buildParamErrorResult(Map params) {
        this.monitorUp(params);
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.FALSE);
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("202001");
        jsfResult.setMsg("请求参数错误");
        result.put("resultInfo", jsfResult);
        return result;
    }

    /**
     * 校验频率限制
     * @param rateLimitKey
     * @return
     */
    private Boolean checkRateLimit(String rateLimitKey, Long expiredTime, int maxRequestCount) {
        Long currentRequests = jimRedisService.inc(rateLimitKey);
        if (currentRequests == 1) {
            // 首次设置过期时间
            jimRedisService.expire(rateLimitKey, expiredTime);
        }
        if (currentRequests > maxRequestCount) {
            logger.error("DoctorDetailParamPrecheckScript->请求频率过高！rateLimitKey={} ", rateLimitKey);
            // 进行黑名单续期
            jimRedisService.expire(rateLimitKey, expiredTime);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private void monitorUp(Map params) {
        try {
            logger.info("DoctorDetailParamPrecheckScript->monitor upupup!");
            CompletableFuture.runAsync(() -> monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("DoctorDetailParamPrecheckScript")
                    .businessData(params)
                    .level("2")
                    .userPin(Objects.isNull(params.get("pin")) ? "" : params.get("pin").toString())
                    .businessQuota("恶意请求趋势监控")
                    .traceId(TraceUtils.getTraceId())
                    .build()));
        } catch (Exception e) {
            logger.error("DoctorDetailParamPrecheckScript->monitorUp->error=", e);
        }
    }
}
