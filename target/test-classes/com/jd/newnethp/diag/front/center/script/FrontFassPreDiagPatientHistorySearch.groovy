package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.google.common.collect.Lists
import com.jd.health.patient.dto.MenstrualRecordDTO
import com.jd.health.patient.dto.history.AllergyHistoryDTO
import com.jd.health.patient.dto.history.DiseaseHistoryDTO
import com.jd.health.patient.dto.history.OperationHistoryDTO
import com.jd.health.patient.dto.history.PatientHistoryDTO
import com.jd.health.patient.param.MenstrualRecordParam
import com.jd.health.patient.response.JsfResult
import com.jd.health.patient.response.Page
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import com.jd.pop.patient.client.util.DateUtils
import lombok.Data
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import java.text.SimpleDateFormat
import java.util.function.Function
import java.util.stream.Collector
import java.util.stream.Collectors

/**
 * 患者档案补充信息查询
 * @ClassName FrontFassPreDiagPatientHistorySearch
 * @Description
 * @Author lvyifan
 * @Date 2023/5/23 20:45
 * */
public class FrontFassPreDiagPatientHistorySearch extends SingletonScript {

    /**
     * jsfResourcePatientMonitor
     * https://cf.jd.com/pages/viewpage.action?pageId=784138778
     */
    //@JsfActuator(export = "com.jd.health.patient.service.PatientMonitorExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    @JsfActuator(export = "com.jd.health.patient.service.PatientMonitorExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfResourcePatientMonitor;

    /**
     * jsfResourcePatientHistory
     * https://cf.jd.com/pages/viewpage.action?pageId=784138759
     */
    //@JsfActuator(export = "com.jd.health.patient.service.PatientHistoryExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    @JsfActuator(export = "com.jd.health.patient.service.PatientHistoryExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfResourcePatientHistory;

    /**
     * jsfResourceDictionary
     * https://cf.jd.com/pages/viewpage.action?pageId=784138759
     */
    //@JsfActuator(export = "com.jd.health.patient.service.DictionaryExportService", alias = "jdhyf", token = "123456")
    @JsfActuator(export = "com.jd.health.patient.service.DictionaryExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfResourceDictionary;

    /**
     * jsfResourceDictionary
     * https://cf.jd.com/pages/viewpage.action?pageId=587576447
     */
    //@JsfActuator(export = "com.jd.health.patient.service.MenstrualRecordExportService", isDynamicAlias = true, alias = '${com.jd.sensitiveword.service.SensitiveWordJsfService.alias}', isDynamicToken = true, token = '${com.jd.sensitiveword.service.SensitiveWordJsfService.token}')
    @JsfActuator(export = "com.jd.health.patient.service.MenstrualRecordExportService", alias = "online", token = "1qaz2wsx")
    private JsfActuatorProxy jsfMenstrualRecord;

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(FrontFassPreDiagPatientHistorySearch.class);

    /**
     * 互医在健康档案的租户id
     */
    private final static TENANT_JD_NEW_NETHP = "8888";

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPreDiagPatientHistorySearch patientId:{}", binding.getVariable("patientId"));
        def patientId = binding.getVariable("patientId") as Long;
        def userPin = binding.getVariable("pin") as String;
        if (Objects.isNull(patientId)) {
            logger.error("FrontFassPreDiagPatientHistorySearch patientId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (Objects.isNull(userPin)) {
            logger.error("FrontFassPreDiagPatientHistorySearch pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<ConfigObject> list = new ArrayList<>();
        //1.查询健康档案肝功能和肾功能数据；查询健康档案健康史疾病字典；查询健康档案患者健康史信息
        JSONObject liverFunction = getPatientMonitorLiverFunctionObject(patientId)
        JSONObject kidneyFunction = getPatientMonitorKidneyFunctionObject(patientId);
        PatientHistoryDTO patientHistory = getPatientHistoryObject(patientId);
        Map<String, PatientDictionaryObject> dictionaryMap = getDictionaryMapByBusiness();

        def liverSelectedOptionList = Lists.newArrayList()
        //2.添加肝功能
        if (null != liverFunction) {
            JSONObject liverFunctionDataDTO = liverFunction.get("liverFunctionDataDTO")
            if (null != liverFunctionDataDTO) {
                liverSelectedOptionList.add(liverFunctionDataDTO.getString("isNormal"));
            }
        }

        ConfigObject liverObject = new ConfigObject("liverFunction", "肝功能"
                , Lists.newArrayList(new DictionaryObject("1", "正常", "", Lists.newArrayList(), ""), new DictionaryObject("0", "不正常", "", Lists.newArrayList(), ""))
                , liverSelectedOptionList
                , Lists.newArrayList());
        list.add(liverObject);

        def kidneySelectedOptionList = Lists.newArrayList()
        //3.添加肾功能
        if (null != kidneyFunction) {
            JSONObject kidneyFunctionDataDTO = kidneyFunction.get("kidneyFunctionDataDTO")
            if (null != kidneyFunctionDataDTO) {
                kidneySelectedOptionList.add(kidneyFunctionDataDTO.getString("isNormal"));
            }
        }
        ConfigObject kidneyObject = new ConfigObject("kidneyFunction", "肾功能"
                , Lists.newArrayList(new DictionaryObject("1", "正常", "", Lists.newArrayList(), ""), new DictionaryObject("0", "不正常", "", Lists.newArrayList(), ""))
                , kidneySelectedOptionList
                , Lists.newArrayList());
        list.add(kidneyObject);

        //4.添加过敏史
        //初始化过敏史子可选项集合
        List<DictionaryObject> allergySubOptionList = Lists.newArrayList();
        PatientDictionaryObject allergyPatientDictionary = dictionaryMap.getOrDefault("10", new PatientDictionaryObject());
        if (null != allergyPatientDictionary && CollectionUtil.isNotEmpty(allergyPatientDictionary.getChildren())) {
            List<PatientDictionaryObject> patientDictionaryObjectList = allergyPatientDictionary.getChildren()
            if (CollectionUtil.isNotEmpty(patientDictionaryObjectList)) {
                patientDictionaryObjectList.forEach(mainItem -> {
                    if (CollectionUtil.isNotEmpty(mainItem.getChildren())) {
                        mainItem.getChildren().forEach(item -> {
                            //把几种类型的"暂无"code过滤掉
                            if(Objects.equals(mainItem.getDictionaryId(), 1) && Objects.equals(item.getDictionaryId(), 53)){
                                return ;
                            }
                            if(Objects.equals(mainItem.getDictionaryId(), 2) && Objects.equals(item.getDictionaryId(), 0)){
                                return ;
                            }
                            if(Objects.equals(mainItem.getDictionaryId(), 2) && Objects.equals(item.getDictionaryId(), 44)){
                                return ;
                            }
                            DictionaryObject subItem = new DictionaryObject();
                            if (null != item.getDictionaryId()) {
                                subItem.setCode(String.valueOf(item.getDictionaryId()))
                            }
                            subItem.setName(item.getDesc())
                            subItem.setSource("allergyCode")
                            subItem.setOtherName("")
                            subItem.setSubOptions(Lists.newArrayList())
                            subItem.setAllergyType(item.getAllergyType())
                            allergySubOptionList.add(subItem);
                        }
                        )
                    }
                }
                )
            }
        }
        //过敏史选中选项：1-有 0-无
        List<String> allergySelectedOptionList = Lists.newArrayList();
        //获取患者本人过敏史数据，设置选中code
        List<AllergyHistoryDTO> allergyHistoryDTOS = patientHistory.getAllergyHistoryDTOS();
        if(CollectionUtil.isNotEmpty(allergyHistoryDTOS)){
            //排除暂无
            List<AllergyHistoryDTO> allergyHistoryDTOS1 = allergyHistoryDTOS.stream().filter(item->StringUtil.isNotEmpty(item.getAllergyCode()) && !Objects.equals(item.getAllergyCode(), "0")).collect(Collectors.toList());
            //查询暂无
            List<AllergyHistoryDTO> allergyHistoryDTOS2 = allergyHistoryDTOS.stream().filter(item->StringUtil.isNotEmpty(item.getAllergyCode()) && Objects.equals(item.getAllergyCode(), "0")).collect(Collectors.toList());
            if(CollectionUtil.isNotEmpty(allergyHistoryDTOS1)){
                allergySelectedOptionList.add("1");
            } else if(CollectionUtil.isNotEmpty(allergyHistoryDTOS2)){
                //表明用户选了暂无
                allergySelectedOptionList.add("0");
            }

        }

        //过敏史子回显选中选项集合
        List<DictionaryObject> allergySelectedSubOptions = CollectionUtil.isNotEmpty(allergyHistoryDTOS) ? allergyHistoryDTOS.stream()
                .filter(item->StringUtil.isNotEmpty(item.getAllergyCode()) && !Objects.equals(item.getAllergyCode(), "0"))
                .map(allergyHistoryDTO -> {
            DictionaryObject allergySelectedOptionItem = new DictionaryObject();
            allergySelectedOptionItem.setCode(allergyHistoryDTO.getAllergyCode())
            allergySelectedOptionItem.setName(allergyHistoryDTO.getAllergyName())
            allergySelectedOptionItem.setSource("allergyCode")
            allergySelectedOptionItem.setSubOptions(null)
            allergySelectedOptionItem.setOtherName(allergyHistoryDTO.getOtherAllergy())
            allergySelectedOptionItem.setAllergyType(allergyHistoryDTO.getAllergyType())
            return allergySelectedOptionItem;
        }).collect(Collectors.toList()) : new ArrayList<DictionaryObject>();

        ConfigObject allergyHistory = new ConfigObject("allergyHistory", "过敏史"
                , Lists.newArrayList(new DictionaryObject("1", "有", "", allergySubOptionList, ""), new DictionaryObject("0", "无", "", Lists.newArrayList(), ""))
                , allergySelectedOptionList
                , allergySelectedSubOptions);
        //查询返显信息：过敏史信息
        list.add(allergyHistory);

        //5.添加既往史
        List<DictionaryObject> diseaseDictionary = Lists.newArrayList();

        //既往史字典表
        PatientDictionaryObject diseasePatientDictionary = dictionaryMap.getOrDefault("52", new PatientDictionaryObject());
        def diseasePatientDictionaryList = Optional.ofNullable(diseasePatientDictionary.getChildren()).orElse(Lists.newArrayList());
        diseasePatientDictionaryList.forEach(dictionary -> {
            if(Objects.equals(dictionary.getDictionaryId(), 0)){
                return ;
            }
            diseaseDictionary.add(new DictionaryObject(String.valueOf(dictionary.getDictionaryId()), dictionary.getDesc(), "diseaseCode", Lists.newArrayList(), ""));
        })
        //获取患者本人既往史数据，设置选中code
        List<String> diseaseSelectedOptions = Lists.newArrayList();
        List<DictionaryObject> diseaseSelectedSubOptions = Lists.newArrayList();
        List<DiseaseHistoryDTO> diseaseHistoryDTOS = patientHistory.getDiseaseHistoryDTOS();
        if (CollectionUtil.isNotEmpty(diseaseHistoryDTOS)) {
            List<DiseaseHistoryDTO> diseaseHistoryDTOS1 = diseaseHistoryDTOS.stream().filter(item -> StringUtil.isNotBlank(item.getDiseaseCode()) && !Objects.equals(item.getDiseaseCode(), "0")).collect(Collectors.toList());
            List<DiseaseHistoryDTO> diseaseHistoryDTOS2 = diseaseHistoryDTOS.stream().filter(item -> StringUtil.isNotBlank(item.getDiseaseCode()) && Objects.equals(item.getDiseaseCode(), "0")).collect(Collectors.toList());
            //为了区分，用户没选，还是选了"无"选项
            if(CollectionUtil.isNotEmpty(diseaseHistoryDTOS1)){
                diseaseSelectedOptions.add("1");
            } else if(CollectionUtil.isNotEmpty(diseaseHistoryDTOS2)){
                diseaseSelectedOptions.add("0");
            }
            List<DictionaryObject> collect = Optional.ofNullable(diseaseHistoryDTOS1).orElse(Lists.newArrayList()).stream().map(diseaseHistoryDTO -> {
                DictionaryObject dictionaryObject = new DictionaryObject();
                dictionaryObject.setCode(diseaseHistoryDTO.getDiseaseCode())
                dictionaryObject.setName(diseaseHistoryDTO.getDiseaseName())
                dictionaryObject.setOtherName(diseaseHistoryDTO.getOtherDisease())
                dictionaryObject.setSource("diseaseCode")
                return dictionaryObject;
            }).collect(Collectors.toList());
            diseaseSelectedSubOptions = collect;
        }
        ConfigObject diseaseHistory = new ConfigObject("diseaseHistory", "既往史"
                , Lists.newArrayList(new DictionaryObject("1", "有", "", diseaseDictionary, ""), new DictionaryObject("0", "无", "", Lists.newArrayList(), ""))
                , diseaseSelectedOptions
                , diseaseSelectedSubOptions);
        //查询返显信息：疾病史信息
        list.add(diseaseHistory);

        List<String> operationSelectedOptions = Lists.newArrayList();
        //6.手术史
        List<DictionaryObject> operationDictionary = Lists.newArrayList();
        List<OperationHistoryDTO> operationHistoryDTOS = patientHistory.getOperationHistoryDTOS()
        List<OperationHistoryDTO> operationHistoryDTOS1 = operationHistoryDTOS.stream().filter(item -> !Objects.equals(item.getOperationCode(), "0")).collect(Collectors.toList());
        List<OperationHistoryDTO> operationHistoryDTOS2 = operationHistoryDTOS.stream().filter(item -> Objects.equals(item.getOperationCode(), "0")).collect(Collectors.toList());
        //为了区分，用户没选，还是选了"无"选项
        if(CollectionUtil.isNotEmpty(operationHistoryDTOS1)){
            operationSelectedOptions.add("1");
        } else if(CollectionUtil.isNotEmpty(operationHistoryDTOS2)){
            operationSelectedOptions.add("0");
        }
        List<DictionaryObject> operationSelectedSubOptions = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(operationHistoryDTOS1)) {
            List<DictionaryObject> collect = Optional.ofNullable(operationHistoryDTOS1).orElse(Lists.newArrayList()).stream().map(diseaseHistoryDTO -> {
                DictionaryObject dictionaryObject = new DictionaryObject();
                //因为手术史接口中不支持自定义手术史，所有根据code值有没有来判断是用户输入的还是用户勾选的
                if (StringUtil.isNotEmpty(diseaseHistoryDTO.getOperationCode()) && !diseaseHistoryDTO.getOperationCode().equals("99")) {
                    dictionaryObject.setCode(diseaseHistoryDTO.getOperationCode())
                    dictionaryObject.setName(diseaseHistoryDTO.getOperationName())
                } else {
                    dictionaryObject.setOtherName(diseaseHistoryDTO.getOperationName())
                }
                dictionaryObject.setSource("operationCode")
                return dictionaryObject;
            }).collect(Collectors.toList());
            operationSelectedSubOptions = collect;
        }
        //手术史
        PatientDictionaryObject operationPatientDictionary = dictionaryMap.getOrDefault("59", new PatientDictionaryObject());
        def operationPatientDictionaryList = Optional.ofNullable(operationPatientDictionary.getChildren()).orElse(Lists.newArrayList());
        operationPatientDictionaryList.forEach(dictionary -> {
            if(Objects.equals(dictionary.getDictionaryId(), 0)){
                return ;
            }
            operationDictionary.add(new DictionaryObject(String.valueOf(dictionary.getDictionaryId()), dictionary.getDesc(), "operationCode", Lists.newArrayList(), ""));

        })
        ConfigObject operationHistory = new ConfigObject("operationHistory", "手术史"
                , Lists.newArrayList(new DictionaryObject("1", "有", "", operationDictionary, ""), new DictionaryObject("0", "无", "", Lists.newArrayList(), ""))
                , operationSelectedOptions
                , operationSelectedSubOptions);
        //查询返显信息：疾病史信息
        list.add(operationHistory);


        //7.特殊时期
        //特殊时期展示判断，如果为14岁及以上女性展示特殊时期，如果为14岁以下和男性则隐藏特殊时期字段
        def patientInfo = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin, patientId);
        logger.info("FrontFassPreDiagPatientHistorySearch patientInfo={}", patientInfo);
        //如果age或者sex为空兜底执行展示特殊时期
        def sex = patientInfo.getSex() != null ? patientInfo.getSex().toString() : "";
        logger.info("sex={}", sex);
        def birthday = patientInfo.getBirthday() != null ? patientInfo.getBirthday() : "";
        logger.info("birthday={}", birthday);

        if (birthday == "" ||getAgeByBirthday(birthday)>=14) {
            if (sex == "" || sex == "2") {
                PatientDictionaryObject menstrualPatientDictionary = dictionaryMap.getOrDefault("16", new PatientDictionaryObject());
                def menstrualPatientDictionaryList = Optional.ofNullable(menstrualPatientDictionary.getChildren()).orElse(Lists.newArrayList());
                def specialMap = menstrualPatientDictionaryList.stream().collect(Collectors.toMap(PatientDictionaryObject::getDictionaryId, Function.identity(), (key1, key2) -> key2));
                List<DictionaryObject> menstrualDictionary = Lists.newArrayList();
                List<MenstrualRecordDTO> menstrualRecordList = getPatientMenstrualRecordObject(patientId);
                List<MenstrualRecordDTO> menstrualRecordList1 = menstrualRecordList.stream().filter(item -> !Objects.equals(item.getSpecialPeriod(), 0)).collect(Collectors.toList());
                List<MenstrualRecordDTO> menstrualRecordList2 = menstrualRecordList.stream().filter(item -> Objects.equals(item.getSpecialPeriod(), 0)).collect(Collectors.toList());
                List<String> menstrualSelectedOptions = Lists.newArrayList();
                //为了区分，用户没选，还是选了"无"选项
                if(CollectionUtil.isNotEmpty(menstrualRecordList1)){
                    menstrualSelectedOptions.add("1");
                } else if(CollectionUtil.isNotEmpty(menstrualRecordList2)){
                    menstrualSelectedOptions.add("0");
                }
                List<DictionaryObject> menstrualSelectedSubOptions = Lists.newArrayList();
                if (CollectionUtil.isNotEmpty(menstrualRecordList1)) {
                    List<DictionaryObject> collect = Optional.ofNullable(menstrualRecordList1).orElse(Lists.newArrayList()).stream().map(diseaseHistoryDTO -> {
                        DictionaryObject dictionaryObject = new DictionaryObject();
                        dictionaryObject.setCode(diseaseHistoryDTO.getSpecialPeriod().toString());
                        PatientDictionaryObject patientDictionaryObject = specialMap.get(diseaseHistoryDTO.getSpecialPeriod());
                        if (patientDictionaryObject != null) {
                            dictionaryObject.setName(patientDictionaryObject.getDesc())
                            dictionaryObject.setSource("menstrualCode")
                            return dictionaryObject;
                        }
                    }).collect(Collectors.toList());
                    menstrualSelectedSubOptions = collect;
                }

                menstrualPatientDictionaryList.forEach(dictionary -> {
                    if(Objects.equals(dictionary.getDictionaryId(), 0)){
                        return ;
                    }
                    menstrualDictionary.add(new DictionaryObject(String.valueOf(dictionary.getDictionaryId()), dictionary.getDesc(), "menstrualCode", Lists.newArrayList(), ""));
                })
                //更改字段名称从特殊时期改为是否备孕/孕期/哺乳期
                ConfigObject menstrualHistory = new ConfigObject("menstrualHistory", "是否备孕/孕期/哺乳期"
                        , Lists.newArrayList(new DictionaryObject("1", "有", "", menstrualDictionary, ""), new DictionaryObject("0", "无", "", Lists.newArrayList(), ""))
                        , menstrualSelectedOptions
                        , menstrualSelectedSubOptions);
                menstrualHistory.setChoiceType("1");
                menstrualHistory.setOther(false);
                //查询返显信息：疾病史信息
                list.add(menstrualHistory);

            }
        }

        return ["result": JsonUtil.toJSONString(list)];
    }

/**
 * 查询健康档案肝功能数据
 * @param patientId
 * @return
 */
    private JSONObject getPatientMonitorLiverFunctionObject(Long patientId) {
        def monitorObject = getPatientMonitorObject(patientId, Lists.newArrayList(18));

        if (monitorObject != null && BusinessErrorCode.SUCCESS.getCode().equals(monitorObject.getString("code")) && Objects.nonNull(monitorObject.getJSONObject("data"))) {
            JSONObject monitorData = monitorObject.getJSONObject("data");
            JSONArray array = monitorData.getJSONArray("data");
            if (array.size() > 0) {
                return array.getJSONObject(0);
            }
        }
        return new JSONObject();
    }

/**
 * 查询健康档案肾功能数据
 * @param patientId
 * @return
 */
    private JSONObject getPatientMonitorKidneyFunctionObject(Long patientId) {
        def monitorObject = getPatientMonitorObject(patientId, Lists.newArrayList(19));

        if (monitorObject != null && BusinessErrorCode.SUCCESS.getCode().equals(monitorObject.getString("code")) && Objects.nonNull(monitorObject.getJSONObject("data"))) {
            JSONObject monitorData = monitorObject.getJSONObject("data");
            JSONArray array = monitorData.getJSONArray("data");
            if (array.size() > 0) {
                return array.getJSONObject(0);
            }
        }
        return new JSONObject();
    }



/**
 * 查询健康档案特殊时期
 * @param patientId
 * @return
 */
    private List<MenstrualRecordDTO> getPatientMenstrualRecordObject(Long patientId) {

        MenstrualRecordParam menstrualRecordDTO = new MenstrualRecordParam();
        menstrualRecordDTO.setTenantId(TENANT_JD_NEW_NETHP);
        menstrualRecordDTO.setPatientId(patientId);
        List<MenstrualRecordDTO> menstrualRecordDTOList = patientInfoQueryExportServiceRpc.pageMenstrualRecord(menstrualRecordDTO);
        menstrualRecordDTOList = menstrualRecordDTOList.stream().filter(item-> item.getSpecialPeriod() != null).collect(Collectors.toList());
        return menstrualRecordDTOList;
    }

/**
 * 查询健康档案肝功能和肾功能数据
 * @param patientId
 * @return
 */
    private JSONObject getPatientMonitorObject(Long patientId, List<Integer> monitorTypes) {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.param.monitor.PatientMonitorParam"};
        //参数对象
        Map monitorRequest = new HashMap();
        monitorRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        monitorRequest.put("patientId", patientId);
        //1、血压 2、血糖 3、脉搏 4、心率 5、睡眠 6、血氧 7、肺功能 8、耗能 9、体脂 10、心电 11、血脂 12、尿酸 13、HRV 14、血脂 15、乙肝病毒 16、银屑病 17、痛风
        //18、肝功能  19、肾功能
        monitorRequest.put("monitorTypes", monitorTypes);
        Object[] args = new Object[]{monitorRequest};
        //泛化调用
        Object jsfResultObj = jsfResourcePatientMonitor.generalizationInvoke("pagePatientMonitor", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySearch pagePatientMonitor result:{}", JsonUtil.toJSONString(jsfResultObj))
        return JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
    }

/**
 * 查询健康档案患者健康史信息
 * @param patientId
 * @return
 */
    private PatientHistoryDTO getPatientHistoryObject(Long patientId) {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.param.PatientHistoryParam"};
        //参数对象
        Map historyRequest = new HashMap();
        historyRequest.put("tenantId", TENANT_JD_NEW_NETHP);
        historyRequest.put("tenantUnid  ", "8888_3_hy-patient_6_MeYa62");
        historyRequest.put("patientId", patientId);
        Object[] args = new Object[]{historyRequest};
        //泛化调用
        logger.info("FrontFassPreDiagPatientHistorySearch -> queryPatientHistory start, args={}", JsonUtil.toJSONString(args));
        Object jsfResultObj = jsfResourcePatientHistory.generalizationInvoke("queryPatientHistory", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySearch queryPatientHistory jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))

        JsfResult<PatientHistoryDTO> historyObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<PatientHistoryDTO>>() {
        })
        if (historyObject != null && BusinessErrorCode.SUCCESS.getCode().equals(historyObject.getCode()) && Objects.nonNull(historyObject.getData())) {
            return historyObject.getData();
        }
        return new PatientHistoryDTO();
    }

/**
 * 获取健康档案字典数据
 * @return
 */
    private Map<String, PatientDictionaryObject> getDictionaryMapByBusiness() {
        //52：过往病史 58：家族病史 10：过敏史
        List<PatientDictionaryObject> patientDictionaryList = getDictionaryMapByBusinessRpc();
        Map<String, PatientDictionaryObject> result = patientDictionaryList.stream().collect(Collectors.toMap(t -> String.valueOf(t.getDictionaryId()), t -> t, (t1, t2) -> t2));
        logger.info("FrontFassPreDiagPatientHistorySearch getDictionaryMapByBusiness mergeDictionaryMap :{}", JsonUtil.toJSONString(result))
        return result;
    }

/**
 * 获取健康档案字典数据
 * @return
 */
    private List<PatientDictionaryObject> getDictionaryMapByBusinessRpc() {
        //参数类型
        String[] parameterTypes = new String[]{"com.jd.health.patient.param.dict.BusinessDictionaryParam"};
        //参数对象
        Map dictionaryRequest = new HashMap();
        dictionaryRequest.put("businessCode", "h5_page");
        dictionaryRequest.put("codeType", "history");
        //52：过往病史 58：家族病史 10：过敏史
        //dictionaryRequest.put("dictionaryId", dictionaryId);
        Object[] args = new Object[]{dictionaryRequest};
        //泛化调用
        logger.info("FrontFassPreDiagPatientHistorySearch -> queryDictionaryMapByBusiness start,args={} ", JsonUtil.toJSONString(args));
        Object jsfResultObj = jsfResourceDictionary.generalizationInvoke("queryDictionaryMapByBusiness", parameterTypes, args);
        logger.info("FrontFassPreDiagPatientHistorySearch getDictionaryMapByBusiness result:{}", JsonUtil.toJSONString(jsfResultObj))

        JSONObject dictionaryObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj))
        if (dictionaryObject != null && BusinessErrorCode.SUCCESS.getCode().equals(dictionaryObject.getString("code")) && Objects.nonNull(dictionaryObject.getJSONObject("data"))) {
            Object data = dictionaryObject.get("data");
            if (Objects.nonNull(data)) {
                def object = JSONObject.parseObject(JSONObject.toJSONString(data), new TypeReference<Map<String, List<PatientDictionaryObject>>>() {
                });
                return object.getOrDefault("history", Lists.newArrayList());
            }
        }
        return Lists.newArrayList();
    }

    /**
     * 通过生日获取年龄大小
     */
    private Integer getAgeByBirthday(String birthday){
        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
        Date date=sdf.parse(birthday);
        def age = DateUtils.birthdayToAgeInteger(date, new Date());
        logger.info("FrontFassPreDiagPatientHistorySearch date={}",date);
        logger.info("FrontFassPreDiagPatientHistorySearch age={}",age);
        return age;
    }

/**
 * 内部类，便于解析配置数据
 */
    @Data
    static class ConfigObject {

        String code;

        String name;

        List<DictionaryObject> options;

        List<String> selectedOptions;

        List<DictionaryObject> selectedSubOptions;

        /**
         * 1：单选 2：多选
         */
        String choiceType;

        /**
         * 是否支持手动输入
         */
        Boolean other;

        ConfigObject() {
        }

        ConfigObject(String code, String name, List<DictionaryObject> options, List<String> selectedOptions, List<DictionaryObject> selectedSubOptions) {
            this.code = code
            this.name = name
            this.options = options
            this.selectedOptions = selectedOptions
            this.selectedSubOptions = selectedSubOptions
        }
    }

/**
 * 字典元素
 */
    @Data
    static class DictionaryObject {

        /**
         * 字典编码
         * */
        String code;

        /**
         * 字典名称
         * */
        String name;

        /**
         * 其他
         * */
        String otherName;

        /**
         * 字典类型
         * */
        String source;

        /**
         * 过敏史类型  1 食物 2 药品 3 过敏源
         * */
        Integer allergyType;

        /**
         * 子选项集合
         * */
        ArrayList<DictionaryObject> subOptions;

        DictionaryObject() {
        }

        DictionaryObject(String code, String name, String source, List<DictionaryObject> subOptions, String otherName) {
            this.code = code
            this.name = name
            this.source = source
            this.subOptions = subOptions
            this.otherName = otherName
        }
    }

/**
 * 健康档案健康史字典对象
 */
    @Data
    static class PatientDictionaryObject {

        /**
         * 字典编码
         * */
        Integer dictionaryId;

        /**
         * 字典描述
         * */
        String desc;

        /**
         * 子字典集合
         * */
        ArrayList<PatientDictionaryObject> children;

        /**
         * 过敏史类型：1 食物 2 药品 3 过敏源
         * */
        Integer allergyType;
    }


}