package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.abtest.sdk.utils.CollectionUtils
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.BeanUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.util.stream.Collectors

/**
 * 脚本ID：FrontFassGetMentalHealthDoctorList
 * 需求文档：https://cf.jd.com/pages/viewpage.action?pageId=1257256552
 * 获取心理健康服务中心频道页心理咨询师和医生列表中的医生信息
 * @author wangjunren1
 * @since 2023/5/16
 */
@Deprecated
class GetMentalHealthDoctorList extends SingletonScript {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetMentalHealthDoctorList.class);

    /**
     * DUCC
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 医生列表实现
     */
    @Autowired
    private DoctorListService doctorListService;
    /**
     * configName-场景
     */
    private static final String CONFIG_NAME = "configName";

    /**
     * useScene-场景
     */
    private static final String USE_SCENE = "useScene";
    /**
     * configName-场景
     */
    private static final String MENTAL_HEALTH_CHANNEL_PAGE = "MentalHealthChannelPage";
    /**
     * tenantId
     */
    private static final String TENANT_ID = "tenantId";

    /**
     * userPin-pin
     */
    private static final String PIN = "pin";

    /**
     * diseaseName-疾病名称
     */
    private static final String DISEASE_NAME = "diseaseName";

    /**
     * tagId-标签id("找心理咨询师"或"找医生复诊")
     */
    private static final String TAG_ID = "tagId";

    /**
     * channel-渠道（小程序、H5）
     */
    private static final String CHANNEL = "channel";

    /**
     * 扩展信息
     * 'extendInfo' : {'userLat' : 39.91,'userLng' : 116.37}
     */
    private static final String EXTEND_INFO = "extendInfo";

    /**
     * 接口返回值-结果
     */
    private static final String DOCTOR_LIST_RESULT_DTO = "doctorListResultDTO";

    /**
     * 根据医生包含的服务打标 该医生是否符合标准（不符合需要进行过滤-当前条件 医生不包含上架的定向图文、电话、视频）
     */
    private static final String MENTAL_HEALTH_SERVICES_ABLE_FLAG = "mentalHealthServicesAbleFlag";

    /**
     * 默认分页索引
     */
    private static final Integer DEFAULT_PAGE_INDEX = 1;

    /**
     * 心里咨询师标签ID
     */
    private static final Integer PSYCHIATRIST_TAG = 1;

    /**
     * 心理咨询师-不进行展示的Tag
     */
    private static final List<String> PSYCHIATRIST_DISABLE_TAG = Lists.newArrayList("notOpenRx");

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Resource
    private ImQueryExportRpc imQueryExportRpc;
    @Resource
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    /**
     * 脚本入口
     * useScene-场景
     * userPin-pin
     * diseaseName-疾病名称
     * tagId-标签id("找心理咨询师"或"找医生复诊")
     * channel-渠道（小程序、H5）
     */
    @Override
    Object run(Binding binding) {
        logger.info("GetMentalHealthDoctorList -> run,脚本逻辑开始执行,binding={}", JsonUtil.toJSONString(binding));
        Map result = new HashMap();
        doLogic(binding, result);
        return result
    }

    /**
     * 执行逻辑
     */
    private void doLogic(Binding binding, HashMap result) {
        //0、参数获取
        String useScene = (String) binding.getVariable(USE_SCENE);
        String userPin = (String) binding.getVariable(PIN);
        String diseaseName = (String) binding.getVariable(DISEASE_NAME);
        Integer tagId = (Integer) binding.getVariable(TAG_ID);
        Integer channel = (Integer) binding.getVariable(CHANNEL);
        Map extendInfo = (Map) binding.getVariable(EXTEND_INFO);
        String configName = (String) binding.getVariable(CONFIG_NAME);
        String tenantId = (String) binding.getVariable(TENANT_ID);
        logger.info("GetMentalHealthDoctorList -> doLogic(); 脚本逻辑开始执行，useScene:{}, userPin:{}, tagId:{}, diseaseName:{}, channel;{}, extendInfo:{},configName={},tenantId={}", useScene, userPin, tagId, diseaseName, channel, extendInfo,configName,tenantId);
        String duccKey = MENTAL_HEALTH_CHANNEL_PAGE;
        if(StringUtil.isNotBlank(configName) && StringUtil.isNotBlank(tenantId)){
            duccKey = configName+"_"+tenantId;
        }
        //1、根据DUCC获取医生ID
        ArrayList<Long> doctorIdList = getDoctorIdListFromDucc(tagId, diseaseName,duccKey);
        logger.info("GetMentalHealthDoctorList -> doLogic(); 待处理医生集合，doctorIdList:{}", doctorIdList);

        //2、查询医生列表
        DoctorListResultDTO doctorListResultDTO = getDoctorList(doctorIdList, userPin, useScene, channel, extendInfo)
        logger.info("GetMentalHealthDoctorList -> doLogic(); 查询医生列表，doctorListResultDTO:{}", JsonUtil.toJSONString(doctorListResultDTO));

        //3、过滤不含定向图文、电话、视频的咨询师&医生
        filterDoctorByService(doctorListResultDTO);
        logger.info("GetMentalHealthDoctorList -> doLogic(); 过滤不含定向图文、电话、视频的咨询师&医生，doctorListResultDTO:{}", JsonUtil.toJSONString(doctorListResultDTO));

        //4、处理排序(根据DUCC配置的DoctorList顺序进行排序)
        sortDoctorList(doctorListResultDTO, doctorIdList)

        //5、处理无效数据(非必要数据不给前端返回)
        setInvalidData(doctorListResultDTO, tagId,binding);

        //6、替换医院名称
        replaceHospitalName(doctorListResultDTO);

        //7、接诊数合规展示
        receivePatientNumComplianceDeal(doctorListResultDTO);

        //7、返回结果
        result.put(DOCTOR_LIST_RESULT_DTO, doctorListResultDTO)
    }

    private void replaceHospitalName(DoctorListResultDTO doctorListResultDTO){
        List<DoctorListItemDTO> list = doctorListResultDTO.getDoctorList();
        for ( DoctorListItemDTO doctorListItemDTO: list ) {
            hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorListItemDTO.getHospitalInfo()),Arrays.asList("hospitalName"),String.valueOf(doctorListItemDTO.getHospitalInfo().getHospitalId()),doctorListItemDTO.getHospitalInfo().getClass());
        }
    }

    private void receivePatientNumComplianceDeal(DoctorListResultDTO doctorListResultDTO) {
        try {
            List<DoctorListItemDTO> list = doctorListResultDTO.getDoctorList();
            for (DoctorListItemDTO doctorListItemDTO : list) {
                String receivePatientNum = doctorListItemDTO.getFeedbackInfo().getReceivePatientNum()
                receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(Long.valueOf(receivePatientNum));
                doctorListItemDTO.getFeedbackInfo().setReceivePatientNum(receivePatientNum);
            }
        }catch (Exception e){
            logger.error("GetMentalHealthDoctorList->receivePatientNumComplianceDeal -> 接诊数处理异常 ", e);
        }
    }

    /**
     * 排序医生集合
     */
    private void sortDoctorList(DoctorListResultDTO doctorListResultDTO, ArrayList<Long> doctorIdList) {
        List<DoctorListItemDTO> doctorList = doctorListResultDTO.getDoctorList();
        if (CollectionUtil.isNotEmpty(doctorList)) {
            Map<Long, Integer> sortedMap = new HashMap<>();
            for (int i = 0; i < doctorIdList.size(); i++) {
                sortedMap.put(doctorIdList.get(i), i);
            }
            List<DoctorListItemDTO> sortedDoctorList = doctorList.stream().sorted(Comparator.comparing(doctor -> sortedMap.get(doctor.getDoctorId()))).collect(Collectors.toList());
            doctorListResultDTO.setDoctorList(sortedDoctorList);
        }
    }

    /**
     * 前端不需要使用的数据置为空
     */
    private void setInvalidData(DoctorListResultDTO doctorListResultDTO, Integer tagId,Binding binding) {
        if (Objects.nonNull(doctorListResultDTO)) {
            doctorListResultDTO.setPageIndex(null)
            doctorListResultDTO.setPageSize(null)
            doctorListResultDTO.setTotalCount(null)
            doctorListResultDTO.setHasNextPage(null)
            List<DoctorListItemDTO> doctorList = doctorListResultDTO.getDoctorList();
            if (CollectionUtil.isNotEmpty(doctorList)) {
                for (DoctorListItemDTO doctorListItemDTO : doctorList) {
                    if (Objects.nonNull(doctorListItemDTO)) {
                        //如果是心里咨询师标签，则屏蔽部分信息不进行下发
                        if (PSYCHIATRIST_TAG.equals(tagId)) {
                            DoctorLabelDTO doctorLabel = doctorListItemDTO.getDoctorLabel();
                            if (Objects.nonNull(doctorLabel)) {
                                List<DoctorTagDTO> marketingLabel = doctorLabel.getMarketingLabel();
                                if (CollectionUtil.isNotEmpty(marketingLabel)) {
                                    List<DoctorTagDTO> finalMarketingLabel = marketingLabel.stream().filter(
                                            perLabel -> !PSYCHIATRIST_DISABLE_TAG.contains(perLabel.getTagField())
                                    ).collect(Collectors.toList());
                                    doctorLabel.setMarketingLabel(finalMarketingLabel);
                                }
                                // 营销标签集合清空
                                doctorLabel.setMarketingLabel(new ArrayList<>());
                            }
                            // 2024.05.14需求https://joyspace.jd.com/pages/W5dKoxtBi4an1cYEaA3D  新增预咨询服务露出 将预咨询赋值到extendInfo里
                            Map<String, Object> extendInfo = doctorListItemDTO.getExtendInfo();
                            List<Services> servicesList = doctorListItemDTO.getServiceList();
                            if (Objects.nonNull(extendInfo) && CollectionUtils.isNotEmpty(servicesList)) {
                                List<DoctorServiceInfo> doctorServiceInfoList = extendInfo.get("showServiceInfo");
                                for (Services services : servicesList){
                                    // 判断是否是预咨询服务 并且服务已上架
                                    if(services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 0
                                            && "prePsyCounsel".equals(services.getSceneCode()) && services.getOnSellStatus() == 8){
                                        logger.info("GetMentalHealthDoctorList->setInvalidData-医生id={},上架了预问诊服务doctorListItemDTO={}", doctorListItemDTO.getDoctorId(),JSONObject.toJSONString(doctorListItemDTO));
                                        // 判断用户在当前页面是否登录 如果未登录则默认展示预咨询服务
                                        if(!binding.hasVariable("pin")){
                                            doctorServiceInfoList.add(0,buildDoctorServiceInfo(services,doctorListItemDTO));
                                        }else{
                                            // 用户已登录的情况，按照规则判断医生对当前pin是否可展示预咨询：没有和医生产生过医患会话，就会展示预咨询,否则不展示
                                            PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelationCache(binding.getVariable("pin") as String,doctorListItemDTO.getDoctorPin());
                                            if(patientDoctorRelationPinDTO ==null || null == patientDoctorRelationPinDTO.getDiagId()){
                                                doctorServiceInfoList.add(0,buildDoctorServiceInfo(services,doctorListItemDTO));
                                            }
                                        }
                                        extendInfo.put("showServiceInfo",doctorServiceInfoList);
                                        doctorListItemDTO.setExtendInfo(extendInfo);
                                    }
                                }
                            }
                        }
                        // 将服务列表清空
                        doctorListItemDTO.setServiceList(Lists.newArrayList());
                        // 不将医生PIN返回给前端
                        doctorListItemDTO.setDoctorPin(null);
                    }
                }
            }
        }
    }

    /**
     * 构建预咨询医生服务信息的展示
     * @param services
     * @param doctorListItemDTO
     * @return
     */
    private DoctorServiceInfo buildDoctorServiceInfo(Services services,DoctorListItemDTO doctorListItemDTO) {
        DoctorServiceInfo doctorServiceInfo = new DoctorServiceInfo();
        BeanUtil.copyProperties(services, doctorServiceInfo);
        doctorServiceInfo.setJdPriceDesc("￥"+services.getJdPrice());
        doctorServiceInfo.setBusinessType(services.getBusinessTypeId());
        doctorServiceInfo.setServiceTypeName("预咨询");
        doctorServiceInfo.setCurrentPrice(new BigDecimal(services.getCurrentPrice()));
        doctorServiceInfo.setJdPrice(new BigDecimal(services.getJdPrice()));
        doctorServiceInfo.setJumpUrl("https://m.healthjd.com/s/psychologyInquiry?doctorId="+doctorListItemDTO.getDoctorId()+"&id="+doctorListItemDTO.getDoctorId()+"&sourceId=1"+services.getSourceId()+"&skuId="+services.getSkuId()+"&serviceTypeId="+services.getServiceTypeId()+"&sceneCode=");
        return doctorServiceInfo;
    }
    /**
     * 根据医生服务过滤有效医生（根据服务过滤）
     */
    private void filterDoctorByService(DoctorListResultDTO doctorListResultDTO) {
        // 获取医生列表
        List<DoctorListItemDTO> doctorList = doctorListResultDTO.getDoctorList();
        // 如果医生列表为空，则直接返回
        if (CollectionUtil.isEmpty(doctorList)) {
            return;
        }
        // 过滤出符合标准的的医生列表-根据扩展字段的标识
        List<DoctorListItemDTO> filteredList = doctorList.stream()
                .filter(doctor -> {
                    DoctorServiceInfoDTO doctorServiceInfo = doctor.getDoctorServiceInfo();
                    if (Objects.nonNull(doctorServiceInfo)) {
                        List<String> doctorServiceInfoList = doctorServiceInfo.getDoctorServiceInfoList();
                        if (CollectionUtil.isNotEmpty(doctorServiceInfoList)) {
                            return true;
                        }
                    }
                    return false;
                }).collect(Collectors.toList());
        // 设置过滤后的医生列表
        doctorListResultDTO.setDoctorList(filteredList);
    }


    /**
     * 调用commonQueryDoctorList 查询医生列表
     */
    private DoctorListResultDTO getDoctorList(ArrayList<Long> doctorIdList, String userPin, String useScene, Integer channel, Map extendInfo) {
        if (CollectionUtil.isNotEmpty(doctorIdList)) {
            CommonQueryDoctorListParam param = new CommonQueryDoctorListParam()
            param.setDoctorIds(doctorIdList)
            param.setPageSize(doctorIdList.size())
            param.setPageIndex(DEFAULT_PAGE_INDEX)
            param.setPin(userPin)
            param.setUseScene(useScene)
            param.setChannel(channel)
            param.setExtendInfo(extendInfo)
            String jsonStr = JsonUtil.toJSONString(doctorListService.commonQueryDoctorList(param))
            return JsonUtil.parseObject(jsonStr, DoctorListResultDTO.class)
        }
        return new DoctorListResultDTO()
    }

    /**
     * 获取DUCC配置医生列表
     */
    private ArrayList<Long> getDoctorIdListFromDucc(int tagId, String diseaseName,String duccKey) {
        List<Long> doctorIdList = new ArrayList<>();
        // 获取ducc中的楼层配置
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");
        JSONObject jsonObject = JsonUtil.parseObject(duccConfig);
        // 从ducc得到配置之后，遍历一遍去掉咨询师和医生列表楼层中的医生信息，医生信息不直接返回给前端，需要前端用tag+疾病来查询
        JSONObject doctorFloor = jsonObject.getJSONObject("doctorFloor");
        if (Objects.nonNull(doctorFloor)) {
            JSONArray tagList = doctorFloor.getJSONArray("tagList");
            if (CollectionUtil.isNotEmpty(tagList)) {
                for (int i = 0; i < tagList.size(); i++) {
                    JSONObject tag = tagList.getJSONObject(i);
                    if (Objects.equals(tag.getInteger("tagId"), tagId)) {
                        JSONArray diseaseList = tag.getJSONArray("diseaseList");
                        if (CollectionUtil.isNotEmpty(diseaseList)) {
                            for (int j = 0; j < diseaseList.size(); j++) {
                                JSONObject disease = diseaseList.getJSONObject(j);
                                JSONArray doctorList = (JSONArray)disease.get("doctorList");
                                if (disease.get("diseaseName").equals(diseaseName) && CollectionUtil.isNotEmpty(doctorList)) {
                                    for (int k = 0; k < doctorList.size(); k++) {
                                        JSONObject doctor = doctorList.getJSONObject(k);
                                        Long doctorId = doctor.getLong("doctorId");
                                        if (Objects.nonNull(doctorId)) {
                                            doctorIdList.add(doctorId);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return doctorIdList
    }

    /**
     * 价格处理
     * 从价格集合中找到最低价格
     * 获取最低价格的小数部分，保留两位小数
     * 如果价格超过1万则按X.X万形式展示
     *
     * @param servicePrices 价格集合
     * @return 处理结果
     */
    private String priceProcessing(List<BigDecimal> servicePrices) {
        logger.info("GetMentalHealthDoctorList->priceProcessing->servicePrices={}", JsonUtil.toJSONString(servicePrices));
        String minPriceStr;
        BigDecimal serviceMinPrice = servicePrices.stream().filter(price -> Objects.nonNull(price) && price.compareTo(BigDecimal.ZERO) >= 0).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal fractionalPart = serviceMinPrice.divideAndRemainder(BigDecimal.valueOf(1))[1];
        if (fractionalPart.compareTo(BigDecimal.ZERO) > 0) {
            serviceMinPrice = serviceMinPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        BigDecimal divideResult = serviceMinPrice.divide(BigDecimal.valueOf(10000), BigDecimal.ROUND_HALF_DOWN);
        if (divideResult.compareTo(BigDecimal.valueOf(1)) > 0) {
            minPriceStr = "￥"+divideResult.setScale(1, BigDecimal.ROUND_HALF_UP)+"万元起";
        } else {
            minPriceStr = "￥"+serviceMinPrice.stripTrailingZeros().toPlainString()+"元起";
        }
        return minPriceStr;
    }
}

