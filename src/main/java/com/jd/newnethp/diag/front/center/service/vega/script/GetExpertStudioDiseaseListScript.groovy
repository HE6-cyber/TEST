package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.google.common.collect.Sets
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.TimeUnit

/**
 * 获取专家工作室疾病列表
 * @link https://joyspace.jd.com/pages/p16USQ9NrNyAzsKPvgpM
 * @author zhangyafeng1
 * @date 2023-08-30 12:15
 */
class GetExpertStudioDiseaseListScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetExpertStudioDiseaseListScript.class);
    // 可展示的医生服务，只有在这个范围内才返回给前端
    private static final Set<String> SHOW_DOCTOR_SERVICE_LIST = Sets.newHashSet("1_0_basic", "1_0_sessionRound", "1_0_examineMinutely", "2_0_basic", "2_0_customTime", "3_0_basic", "3_0_customTime");

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Override
    Object run(Binding binding) {
        Map<String, List<String>> result = new HashMap();
        // 准备返回给前端的疾病名称集合
        List<String> diseaseNameList = new ArrayList<>();
        result.put("diseaseNameList", diseaseNameList);
        String tenantId = "";
        String lineCode = "";
        if (binding.hasVariable("tenantId")) {
            tenantId = binding.getVariable("tenantId") as String;
        }
        if (binding.hasVariable("lineCode")) {
            lineCode = binding.getVariable("lineCode") as String;
        }

        if (StringUtil.isBlank(tenantId) || StringUtil.isBlank(lineCode)) {
            logger.error("GetExpertStudioDiseaseListScript->run,参数为空错误,tenantId:{}, lineCode:{}", tenantId, lineCode);
            return result;
        }

        String umpKey = "FrontFassGetExpertStudioDiseaseListScript_" + tenantId + "_" + lineCode;
        CallerInfo innerCallerInfo = UmpUtil.getInstance().start(umpKey);
        UmpUtil.getInstance().end(innerCallerInfo);

        logger.info("GetExpertStudioDiseaseListScript->run,tenantId:{}, lineCode:{}", tenantId, lineCode);
        // 拼接组装redisKey
        String key = new StringBuilder("expert_studio_").append(lineCode).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        // 查询redis缓存，看看缓存中有没有数据
        String cacheValue = jimRedisService.get(key);
        logger.info("GetExpertStudioDiseaseListScript->run,cacheValue:{}", cacheValue);
        if (StringUtil.isNotBlank(cacheValue)) {
            logger.info("GetExpertStudioDiseaseListScript->run,有缓存");
            // 缓存中有，直接转化成出参返回
            result = JsonUtil.parseObject(jimRedisService.get(key), new TypeReference<Map<String, List<String>>>() {});
            return result;
        } else {
//            logger.info("GetExpertStudioDiseaseListScript->run,无缓存");
            // 最后出参使用的是diseaseNameList，diseaseNameSet用于辅助去重
            Set<String> diseaseNameSet = new HashSet<>();
            // 缓存中没数据，只能再走ducc获取配置
            // duccKey和缓存key是一样的
            // 获取ducc配置，默认值较复杂代码中不给默认值
            String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, key, "");
//            logger.info("GetExpertStudioDiseaseListScript->run,config:{}", config);
            if (StringUtil.isBlank(config)) {
                result.put("diseaseNameList", diseaseNameList);
                return result;
            }
            JSONObject jsonObject = JsonUtil.parseObject(config);
            JSONArray diseaseList = jsonObject.getJSONArray("diseaseList");

            Set<Long> availableDoctorIdSet = getAvailableDoctorId(diseaseList);

            // 如果存在有效的医生id，就继续处理，如果不存在就缓存个空数据返回
            if (CollectionUtil.isNotEmpty(availableDoctorIdSet)) {
                // 开始循环处理疾病，注意疾病展示顺序是要按配置中的顺序展示的
                for (int i = 0; i < diseaseList.size(); i++) {
                    JSONObject disease = diseaseList.getJSONObject(i);
                    JSONArray doctorList = disease.getJSONArray("doctorList");
                    if (Objects.isNull(doctorList) || doctorList.size() == 0) {
                        continue;
                    }
                    for (int j = 0; j < doctorList.size(); j++) {
                        JSONObject doctor = doctorList.getJSONObject(j);
                        // 循环校验疾病下是否有有效的医生数据，有的话这个疾病可以返回给前端
                        if (availableDoctorIdSet.contains(doctor.getLong("doctorId"))) {
                            if (!diseaseNameSet.contains(disease.getString("diseaseName"))) {
                                // 放入出参集合
                                diseaseNameList.add(disease.getString("diseaseName"));
                                // 放入去重集合，用于去重
                                diseaseNameSet.add(disease.getString("diseaseName"));
                            }
                            // 一个疾病下有一个有效医生就可以将这个疾病名称返回给前端，所以直接continue处理下一个疾病
                            break;
                        }
                    }
                }
            }
            // 将结果进行缓存
            jimRedisService.getJimClient().setEx(key, JsonUtil.toJSONString(result), 8, TimeUnit.MINUTES);
            return result;
        }
    }

    /**
     * 获取有效的医生id
     * 特别注意，相关校验逻辑在脚本GetExpertStudioDiseaseDoctorListScript中也存在，和本脚本要保持一致，改这里一定要去改GetExpertStudioDiseaseDoctorListScript
     * @param diseaseList
     * @return
     */
    private Set<Long> getAvailableDoctorId(JSONArray diseaseList) {
        // 提取所有疾病下的所有医生id
        Set<Long> doctorIdSet = new HashSet<>();
        for (int i = 0; i < diseaseList.size(); i++) {
            JSONObject disease = diseaseList.getJSONObject(i);
            JSONArray doctorList = disease.getJSONArray("doctorList");
            if (Objects.isNull(doctorList) || doctorList.size() == 0) {
                continue;
            }
            for (int j = 0; j < doctorList.size(); j++) {
                JSONObject doctor = doctorList.getJSONObject(j);
                doctorIdSet.add(doctor.getLong("doctorId"));
            }
        }
        DoctorBatchClientParam param = new DoctorBatchClientParam();
        param.setDoctorIdSet(doctorIdSet);
        // 这个接口不会返回已注销的医生
        List<DoctorInfoClientDTO> doctorDtoList = doctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param);
        // 查完了rpc，doctorIdSet数据无用了，重新new一个，放rpc查询回来的医生id
        doctorIdSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(doctorDtoList)) {
            for (DoctorInfoClientDTO dto : doctorDtoList) {
                // 防御代码，rpc接口不会返回已注销医生，这里加一层注销医生逻辑判断，注销的医生跳过
                if (Objects.equals(dto.getStatus(), Integer.valueOf(0))) {
                    break;
                }
                List<DoctorServiceInfoClientDTO> serviceList = dto.getDoctorServiceInfoList();
                // 校验医生服务是否符合业务所需，特别注意，相关校验逻辑在脚本GetExpertStudioDiseaseDoctorListScript中也存在，和本脚本要保持一致，改这里一定要去改GetExpertStudioDiseaseDoctorListScript
                if (CollectionUtil.isNotEmpty(serviceList)) {
                    for (DoctorServiceInfoClientDTO serviceDto : serviceList) {
                        String doctorServiceKey = new StringBuilder().append(serviceDto.getServiceTypeId()).append("_").append(serviceDto.getBusinessTypeId()).append("_").append(serviceDto.getSceneCode()).toString();
                        boolean serviceChecked = Objects.equals(serviceDto.getOnSellStatus(), Integer.valueOf(8)) && SHOW_DOCTOR_SERVICE_LIST.contains(doctorServiceKey);
                        if (serviceChecked) {
                            doctorIdSet.add(dto.getDocId());
                            break;
                        }
                    }
                }
            }
        }
        return doctorIdSet;
    }
}
