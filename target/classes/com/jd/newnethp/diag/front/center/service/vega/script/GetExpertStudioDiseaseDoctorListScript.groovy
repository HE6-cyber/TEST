package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Sets
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取专家工作室疾病下的医生列表
 * @link https://joyspace.jd.com/pages/uX0NEBCbH5QCU4KmiwDY
 * @author zhangyafeng1
 * @date 2023-08-30 12:16
 */
class GetExpertStudioDiseaseDoctorListScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetExpertStudioDiseaseDoctorListScript.class);
    private static final String umpKey = "newnethpfront-CustomizedUmpGetExpertStudioDiseaseDoctorList"
    // 可展示的医生服务，只有在这个范围内才返回给前端
    private static final Set<String> SHOW_DOCTOR_SERVICE_LIST = Sets.newHashSet("1_0_basic", "1_0_sessionRound", "2_0_basic", "2_0_customTime", "3_0_basic", "3_0_customTime");

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;

    @Override
    Object run(Binding binding) {
        Map<String, List<String>> result = new HashMap();
        String tenantId = "";
        String lineCode = "";
        String diseaseName = "";
        if (binding.hasVariable("tenantId")) {
            tenantId = binding.getVariable("tenantId") as String;
        }
        if (binding.hasVariable("lineCode")) {
            lineCode = binding.getVariable("lineCode") as String;
        }
        if (binding.hasVariable("diseaseName")) {
            diseaseName = binding.getVariable("diseaseName") as String;
        }

        logger.info("GetExpertStudioDiseaseDoctorListScript->run,tenantId:{}, lineCode:{}, diseaseName:{}", tenantId, lineCode, diseaseName);

        // 准备返回给前端的医生信息集合
        List<HashMap<String, Object>> doctorResultList = new ArrayList<>();
        result.put("doctorList", doctorResultList);

        if (StringUtil.isBlank(tenantId) || StringUtil.isBlank(lineCode) || StringUtil.isBlank(diseaseName)) {
            logger.error("GetExpertStudioDiseaseDoctorListScript->run,参数为空错误,tenantId:{}, lineCode:{}, diseaseName:{}", tenantId, lineCode, diseaseName);
            return result;
        }

        // 拼接组装redisKey
        String key = new StringBuilder("expert_studio_").append(lineCode).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        // 获取ducc配置，默认值较复杂代码中不给默认值
        String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, key, "");
        if (StringUtil.isBlank(config)) {
            logger.info("GetExpertStudioDiseaseDoctorListScript->run,没有配置,tenantId:{}, lineCode:{}, diseaseName:{}", tenantId, lineCode, diseaseName);
            return result;
        }
        JSONObject jsonObject = JsonUtil.parseObject(config);
        JSONArray diseaseList = jsonObject.getJSONArray("diseaseList");

        JSONArray doctorList = null;
        // 循环配置，找到入参这条疾病下的医生
        for (int i = 0; i < diseaseList.size(); i++) {
            JSONObject disease = diseaseList.getJSONObject(i);
            if (Objects.equals(disease.getString("diseaseName"), diseaseName)) {
                doctorList = disease.getJSONArray("doctorList");
                // 找到了这条疾病下的医生，停止循环
                break;
            }
        }

        if (Objects.nonNull(doctorList) && diseaseList.size() > 0) {

            // 批量查询医院信息，获取医院简称
            Set<Long> hospitalIdSet = new HashSet<>();
            // 查询医生信息参数中的tenantId, lineCode, diseaseName用户告警
            Map<Long, DoctorInfoClientDTO> doctorDtoMap = getAvailableDoctor(doctorList, tenantId, lineCode, diseaseName, hospitalIdSet);
            Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);

            // 再次遍历配置中的医生数据，按照配置中医生顺序处理
            for (int j = 0; j < doctorList.size(); j++) {
                JSONObject doctorConfig = doctorList.getJSONObject(j);
                DoctorInfoClientDTO doctorDto = doctorDtoMap.get(doctorConfig.getLong("doctorId"));
                // 对doctorDto判空，原因是配置的医生查rpc的时候不一定能查回来
                if (Objects.nonNull(doctorDto)) {
                    HashMap<String, Object> doctorInfoMap = new HashMap<>();
                    // 处理医生基本信息
                    buildDoctorBaseInfo(doctorInfoMap, doctorDto, doctorConfig, hospitalDescOneMap);
                    // 处理医生服务和最小服务价格
                    buildDoctorServiceInfoAndPrice(doctorInfoMap, doctorDto);
                    doctorResultList.add(doctorInfoMap);
                }
            }
        }
        return result;
    }

    /**
     * 获取有效的医生信息
     * 特别注意，相关校验逻辑在脚本 GetExpertStudioDiseaseListScript 中也存在，和本脚本要保持一致，改这里一定要去改 GetExpertStudioDiseaseListScript
     * @param diseaseList
     * @return
     */
    private Map<Long, DoctorInfoClientDTO> getAvailableDoctor(JSONArray doctorList, String tenantId, String lineCode, String diseaseName, Set<Long> hospitalIdSet) {
        // 无效医生id列表，用于告警
        Set<Long> invaliableDoctorIdSet = new HashSet<>();
        // 提取所有疾病下的所有医生id
        Set<Long> doctorIdSet = new HashSet<>();
        // 先遍历出所有医生id
        for (int j = 0; j < doctorList.size(); j++) {
            JSONObject doctor = doctorList.getJSONObject(j);
            doctorIdSet.add(doctor.getLong("doctorId"));
        }
        DoctorBatchClientParam param = new DoctorBatchClientParam();
        param.setDoctorIdSet(doctorIdSet);
        // rpc查询医生信息 这个接口不会返回已注销的医生
        List<DoctorInfoClientDTO> doctorDtoList = doctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(param);
        // 将list转化为map，原因是rpc查询出来的结果和配置中的医生顺序可能不一致，要保持配置中的医生顺序
        Map<Long, DoctorInfoClientDTO> doctorDtoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(doctorDtoList)) {
            for (DoctorInfoClientDTO dto : doctorDtoList) {
                // 防御代码，rpc接口不会返回已注销医生，这里加一层注销医生逻辑判断，注销的医生跳过
                if (Objects.equals(dto.getStatus(), Integer.valueOf(0))) {
                    invaliableDoctorIdSet.add(dto.getDocId());
                    break;
                }
                List<DoctorServiceInfoClientDTO> serviceList = dto.getDoctorServiceInfoList();
                // 校验医生服务是否符合业务所需，特别注意，相关校验逻辑在脚本 GetExpertStudioDiseaseListScript 中也存在，和本脚本要保持一致，改这里一定要去改 GetExpertStudioDiseaseListScript
                if (CollectionUtil.isNotEmpty(serviceList)) {
                    for (DoctorServiceInfoClientDTO serviceDto : serviceList) {
                        String doctorServicekey = new StringBuilder().append(serviceDto.getServiceTypeId()).append("_").append(serviceDto.getBusinessTypeId()).append("_").append(serviceDto.getSceneCode()).toString();
                        boolean serviceChecked = Objects.equals(serviceDto.getOnSellStatus(), Integer.valueOf(8)) && SHOW_DOCTOR_SERVICE_LIST.contains(doctorServicekey);
                        if (serviceChecked) {
                            doctorDtoMap.put(dto.getDocId(), dto);
                            hospitalIdSet.add(dto.getHospitalId());
                            break;
                        }
                    }
                }
                if (!doctorDtoMap.containsKey(dto.getDocId())) {
                    invaliableDoctorIdSet.add(dto.getDocId());
                }
            }
        }
        // 有无效医生就发出告警
        if (CollectionUtil.isNotEmpty(invaliableDoctorIdSet)) {
            String umpMsg = new StringBuilder().append("专家在线【").append(tenantId).append("】租户【").append(lineCode).append("】业务线【").append(diseaseName).append("】疾病下存在无效医生,医生id").append(JsonUtil.toJSONString(invaliableDoctorIdSet)).toString();
            Profiler.businessAlarm(umpKey + "_" + lineCode, umpMsg);
        }
        return doctorDtoMap;
    }

    /**
     * 处理医生基本信息
     * @param doctorInfoMap
     * @param doctorDto
     * @param doctorConfig
     */
    private void buildDoctorBaseInfo(HashMap<String, Object> doctorInfoMap, DoctorInfoClientDTO doctorDto, JSONObject doctorConfig, Map<Long, String> hospitalDescOneMap) {
        doctorInfoMap.put("doctorId", doctorDto.getDocId());
        doctorInfoMap.put("studioName", doctorConfig.get("studioName"));
        doctorInfoMap.put("hospitalName", doctorDto.getHospitalName());
        logger.info("GetExpertStudioDiseaseDoctorListScript->run,没有配置,hospitalId:{}, hospitalDescOne:{}", doctorDto.getHospitalId(), hospitalDescOneMap.get(doctorDto.getHospitalId()));
        doctorInfoMap.put("hospitalDescOne", hospitalDescOneMap.get(doctorDto.getHospitalId()));
        //医院名称屏蔽
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorInfoMap), Arrays.asList("hospitalName", "hospitalDescOne"), String.valueOf(doctorDto.getHospitalId()), Map.class)
        doctorInfoMap.put("docName", doctorDto.getDocName());
        doctorInfoMap.put("doctorTitleName", doctorDto.getDocTitleName());

        doctorInfoMap.put("url", doctorConfig.get("url"));
        String committee = (String) doctorConfig.get("committee");
        if (!StringUtil.isEmpty(committee) && committee.length() > 16) {
            committee = committee.substring(0, 14);
            committee += "...";
        }
        doctorInfoMap.put("committee", committee);
        doctorInfoMap.put("doctorHeadPic", doctorDto.getDocHeadPic());
    }

    /**
     * 处理医生服务和最小服务价格
     * @param doctorInfoMap
     * @param doctorDto
     */
    private void buildDoctorServiceInfoAndPrice(HashMap<String, Object> doctorInfoMap, DoctorInfoClientDTO doctorDto) {
        List<Integer> serviceTypeList = new ArrayList<>();
        BigDecimal minPrice = null;

        List<DoctorServiceInfoClientDTO> services = doctorDto.getDoctorServiceInfoList();
        for (DoctorServiceInfoClientDTO dto : services) {
            Integer onSellStatus = dto.getOnSellStatus();
            Integer businessTypeId = dto.getBusinessTypeId();
            String sceneCode = dto.getSceneCode();
            //问诊类型 1:图文问诊 2:视频问诊 3:电话问诊）
            Integer serviceTypeId = dto.getServiceTypeId();
            String doctorServiceKey = new StringBuilder().append(serviceTypeId).append("_").append(businessTypeId).append("_").append(sceneCode).toString();
            // sku上架 && 是普通服务
            if (onSellStatus == 8 && businessTypeId == 0 && SHOW_DOCTOR_SERVICE_LIST.contains(doctorServiceKey)) {

                serviceTypeList.add(serviceTypeId);

                // 取符合条件的sku的最小价格
                if (Objects.nonNull(dto.getJdPrice()) && dto.getJdPrice().compareTo(BigDecimal.ZERO) >= 0) {
                    if (Objects.isNull(minPrice) || (Objects.nonNull(minPrice) && minPrice.compareTo(dto.getJdPrice()) > 0)) {
                        minPrice = dto.getJdPrice();
                    }
                }
            }
        }
        List<String> serviceNameList = new ArrayList<>();
        if (serviceTypeList.contains(1)) {
            serviceNameList.add("图文");
        }
        if (serviceTypeList.contains(2)) {
            serviceNameList.add("视频");
        }
        if (serviceTypeList.contains(3)) {
            serviceNameList.add("电话");
        }

        doctorInfoMap.put("price", minPrice);
        doctorInfoMap.put("serviceNameList", serviceNameList);
        doctorInfoMap.put("serviceTypeList", new HashSet<>(serviceTypeList));
    }
}
