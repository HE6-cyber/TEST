package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 定向预问诊实验统一入口
 * @ClassName PreDiagTouchstoneFass
 * @Description
 * @Author lvyifan
 * @Date 2023/5/17 21:43
 * */
public class FrontFassDirectionalPreDiagTouchstone extends SingletonScript {

    private final static Logger logger = LoggerFactory.getLogger(FrontFassDirectionalPreDiagTouchstone.class);

    /**
     * 定向图文问诊试金石路由配置
     */
    public static final String DIRECTIONAL_PRE_DIAG_TOUCHSTONE_ROUTER = "DIRECTIONAL_PRE_DIAG_TOUCHSTONE_ROUTER";

    /**
     * doctorSearchRpc
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * grayscaleService
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     *
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * run
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        //1.校验pin和doctorId必传
        logger.info("FrontFassDirectionalPreDiagTouchstone pin:{}", binding.getVariable("pin"));
        def pin = binding.getVariable("pin") as String;
        if (StringUtil.isBlank(pin)) {
            logger.error("FrontFassDirectionalPreDiagTouchstone pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        logger.info("FrontFassDirectionalPreDiagTouchstone doctorId:{}", binding.getVariable("doctorId"));
        def doctorId = binding.getVariable("doctorId") as Long;
        if (Objects.isNull(doctorId)) {
            logger.error("FrontFassDirectionalPreDiagTouchstone doctorIdObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map result = new HashMap();
        //2.根据doctorId查询医生信息，拿到医生对应科室数据
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        doctorDetailClientParam.setDoctorId(doctorId);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        logger.info("FrontFassDirectionalPreDiagTouchstone doctorInfoDetailClientDTO:{}", JsonUtil.toJSONString(doctorInfoDetailClientDTO));
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            logger.error("FrontFassDirectionalPreDiagTouchstone doctorInfoDetailClientDTO is null");
            //未查到医生信息，默认走非皮肤科定向预问诊试金石实验A组（线上逻辑）
            result.put("expId", "JDHNethpPatient_31915");
            result.put("expResult", "A");
            return result;
        }
        // 获取定向图文问诊试金石路由配置
        String touchstoneRouterConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DIRECTIONAL_PRE_DIAG_TOUCHSTONE_ROUTER);
        logger.info("FrontFassDirectionalPreDiagTouchstone touchstoneRouterConfig:{}", touchstoneRouterConfig);
        def configObjects = JsonUtil.parseArray(touchstoneRouterConfig, ConfigObject.class);

        def defaultConfig = null;
        def hitConfig = null;
        for (ConfigObject object : configObjects) {
            if (object.getDefaultConfig()) {
                defaultConfig = object;
                continue;
            }
            if (object.getSecondDepartIdList().contains(doctorInfoDetailClientDTO.getSecondDepartId())) {
                hitConfig = object;
                break;
            }
        }
        if (Objects.isNull(hitConfig)) {
            hitConfig = defaultConfig
        }
        logger.info("FrontFassDirectionalPreDiagTouchstone hitConfig:{}", hitConfig);
        def touchstoneResult = checkTouchStone(pin, hitConfig);
        logger.info("FrontFassDirectionalPreDiagTouchstone-->touchstoneResult,result:{}",JsonUtil.toJSONString(touchstoneResult))
        result.put("expId", touchstoneResult.getExperimentId());
        result.put("expResult", touchstoneResult.getGrayscaleResult());
        result.put("buriedStr", touchstoneResult.getBuriedStr());
        result.put("secondDepartId", doctorInfoDetailClientDTO.getSecondDepartId());
        result.put("isDermatology", Objects.equals("dermatologyDepartment", hitConfig.getExperimentKey()));
        Integer processType = 1
        Map<String, Integer> mapping = hitConfig.getProcessMapping()
        if(MapUtils.isNotEmpty(mapping)){
            Integer processMappingResult = mapping.get(touchstoneResult.getGrayscaleResult())
            processType = Objects.isNull(processMappingResult) ? processType : processMappingResult
        }
        Map<String, Object> extendData = hitConfig.getExtendData();
        if(MapUtils.isNotEmpty(extendData)){
            result.put("extendData", CovertResultUtil.getFinalResult(extendData));
        }
        result.put("processType",processType)
        logger.info("FrontFassDirectionalPreDiagTouchstone result:{}", result);
        return result;
    }

    /**
     * checkTouchStone
     * @param userPin
     * @return
     */
    private BusinessTouchstoneResult checkTouchStone(String userPin, ConfigObject configObject) {
        BusinessTouchstoneParam param = new BusinessTouchstoneParam();
        param.setDefaultVal(configObject.getDefaultVal());
        param.setModule(configObject.getModule());
        param.setExperimentKey(configObject.getExperimentKey());
        param.setExperimenter(userPin);
        // 设置返回试金石结果
        return grayscaleService.getBusinessTouchstoneResult(param);
    }

    /**
     * 内部类，便于解析配置数据
     */
    static class ConfigObject {

        /**
         * 实验编号
         * */
        String expId;

        /**
         * 模块
         * */
        String module;

        /**
         * 实验key
         * */
        String experimentKey;

        /**
         * 默认结果
         * */
        String defaultVal;

        /**
         * 是否默认配置
         * */
        Boolean defaultConfig;

        /**
         * 部门id集合
         * */
        List<Integer> departmentIdList;

        /**
         * 二级科室id集合
         * */
        List<Long> secondDepartIdList;

        /**
         * 三级科室id集合
         * */
        List<Long> thirdDepartIdList;

        /**
         * 结果映射
         */
        Map<String,Integer> processMapping;

        /**
         * 扩展数据
         */
        Map<String,Object> extendData;

        String getExpId() {
            return expId
        }

        void setExpId(String expId) {
            this.expId = expId
        }

        String getModule() {
            return module
        }

        void setModule(String module) {
            this.module = module
        }

        String getExperimentKey() {
            return experimentKey
        }

        void setExperimentKey(String experimentKey) {
            this.experimentKey = experimentKey
        }

        String getDefaultVal() {
            return defaultVal
        }

        void setDefaultVal(String defaultVal) {
            this.defaultVal = defaultVal
        }

        Boolean getDefaultConfig() {
            return defaultConfig
        }

        void setDefaultConfig(Boolean defaultConfig) {
            this.defaultConfig = defaultConfig
        }

        List<Integer> getDepartmentIdList() {
            return departmentIdList
        }

        void setDepartmentIdList(List<Integer> departmentIdList) {
            this.departmentIdList = departmentIdList
        }

        List<Long> getSecondDepartIdList() {
            return secondDepartIdList
        }

        void setSecondDepartIdList(List<Long> secondDepartIdList) {
            this.secondDepartIdList = secondDepartIdList
        }

        List<Long> getThirdDepartIdList() {
            return thirdDepartIdList
        }

        void setThirdDepartIdList(List<Long> thirdDepartIdList) {
            this.thirdDepartIdList = thirdDepartIdList
        }

        Map<String, Integer> getProcessMapping() {
            return processMapping
        }

        void setProcessMapping(Map<String, Integer> processMapping) {
            this.processMapping = processMapping
        }

        Map<String, Object> getExtendData() {
            return extendData
        }

        void setExtendData(Map<String, Object> extendData) {
            this.extendData = extendData
        }
    }
}