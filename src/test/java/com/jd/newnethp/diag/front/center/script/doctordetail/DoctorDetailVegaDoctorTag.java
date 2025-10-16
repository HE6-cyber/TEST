package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生详情-医生标签
 */
public class DoctorDetailVegaDoctorTag extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorBasicService doctorBasicService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorDetailVegaDoctorTag script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaDoctorTag script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        QueryDoctorDetailParam requestParam = null;
        if (Objects.nonNull(binding.getVariable("requestParam"))) {
            requestParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            logger.info("DoctorDetailVegaDoctorTag script requestParam = {}", JsonUtil.toJSONString(requestParam));
        }

        // 获取医生头像配置
        String headInfoConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY;
        String headInfoConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, headInfoConfigKey);
        if (StringUtil.isEmpty(headInfoConfigString)) {
            return result;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(headInfoConfigString, DoctorDetailHeadConfig.class);
        logger.info("DoctorDetailVegaDoctorTag script->doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));

        // 设置普通标签信息
        this.setTags(originalDoctorDetail, doctorDetailHeadConfig, result);
        // 设置名医标签信息
        this.setFamousTags(originalDoctorDetail, doctorDetailHeadConfig, result);
        // 处理医生打标标签【医生主页】
        boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
        if (flag) {
            List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(originalDoctorDetail.getDoctorTagDTOMap(), DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
            if (CollectionUtil.isNotEmpty(doctorTag)) {
                List<DoctorTagDTO> doctorTagList = Objects.nonNull(result.get("doctorTagList")) ? (List<DoctorTagDTO>) result.get("doctorTagList") : new ArrayList<>();
                doctorTagList.addAll(doctorTag);
                doctorTagList = doctorTagList.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                result.put("doctorTagList", doctorTagList);
            }
        }
        //设置医院标签
        this.setHospitalTags(originalDoctorDetail, doctorDetailHeadConfig, result);
        logger.info("DoctorDetailVegaDoctorTag script->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 设置医院标签
     *
     * @param originalDoctorDetail 医生详情
     * @param doctorDetailHeadConfig 配置信息
     * @param result 返回结果
     */
    private void setHospitalTags(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, Map<String, Object> result) {
        //校验医院标签
        Map<String, DoctorDetailTagConfig> hospitalTags = doctorDetailHeadConfig.getHospitalTags();
        if(hospitalTags == null){
            logger.info("DoctorDetailVegaDoctorTag script->setHospitalTags, hospitalTags config is null");
            return;
        }
        //检验医院排行榜
        List<Integer> hospitalSortTops = getHospitalSortTop(originalDoctorDetail.getHospitalId());
        logger.info("DoctorDetailVegaDoctorTag script->setHospitalTags, hospitalSortTops={}",JsonUtil.toJSONString(hospitalSortTops));
        if(CollectionUtil.isEmpty(hospitalSortTops)){
            logger.info("DoctorDetailVegaDoctorTag script->setHospitalTags, hospitalSortTops is null");
            return;
        }
        List<DoctorTagDTO> doctorTagList;
        if (Objects.isNull(result) || Objects.isNull(result.get("doctorTagList"))) {
            doctorTagList = new ArrayList<>();
        } else {
            doctorTagList = (List<DoctorTagDTO>) result.get("doctorTagList");
        }
        for (Integer hospitalSortTop : hospitalSortTops){
            DoctorDetailTagConfig doctorDetailTagConfig = hospitalTags.get(hospitalSortTop+"");
            if(doctorDetailTagConfig != null && doctorDetailTagConfig.getShowFlag()){
                DoctorTagDTO doctorTag = new DoctorTagDTO();
                doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
                doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
                doctorTag.setTagType(doctorDetailTagConfig.getTagType());
                doctorTag.setTagUrl(doctorDetailTagConfig.getTagBackgroundUrl());
                doctorTag.setTagSort(0);
                doctorTagList.add(doctorTag);
            }
        }
        result.put("doctorTagList", doctorTagList);
    }

    /**
     * 查询医院排行
     *
     * @param hospitalId 医院id
     * @return 医院排名
     */
    private List<Integer> getHospitalSortTop(Long hospitalId) {
        if (Objects.isNull(hospitalId)) {
            return null;
        }
        try {
            HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
            param.setHospitalId(hospitalId);
            HospitalDetailInfoClientDTO result = hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(param);
            if (Objects.nonNull(result) && Objects.nonNull(result.getHospitalSortTop())) {
                List<Integer> hospitalSortTopList = new ArrayList<>();
                hospitalSortTopList.add(result.getHospitalSortTop());
                return hospitalSortTopList;
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaDoctorTag script->getHospitalSortTop->error=", e);
        }
        return null;
    }

    /**
     * 设置名医标签
     *
     * @param originalDoctorDetail 医生详情
     * @param doctorDetailHeadConfig 配置信息
     * @param result 返回结果
     */
    private void setFamousTags(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, Map<String, Object> result) {
        //获取名医、专科中心带头人相关数据配置
        String famousDoctorData = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMOUS_DOCTOR_DATA_CONFIG, "");
        //条件校验
        if (!this.setFamousTagCheck(originalDoctorDetail, doctorDetailHeadConfig, famousDoctorData, result)) {
            logger.info("DoctorDetailVegaDoctorTag script->setFamousTag, check false");
            return;
        }
        //获取医生营销标签集合
        List<DoctorTagClientDTO> doctorTagMarkting = originalDoctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING);
        Set<Long> tagIdSet = new HashSet<>();
        doctorTagMarkting.forEach(tags -> tagIdSet.add(tags.getDictionaryId()));
        Map<String, String> famousDoctorDataMap = JsonUtil.parseObject(famousDoctorData, Map.class);
        List<DoctorTagDTO> doctorTagList;
        if (Objects.isNull(result) || Objects.isNull(result.get("doctorTagList"))) {
            doctorTagList = new ArrayList<>();
        } else {
            doctorTagList = (List<DoctorTagDTO>) result.get("doctorTagList");
        }
        for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getFamousTag()) {
            if (!tagIdSet.contains(doctorDetailTagConfig.getTagId())) {
                continue;
            }
            //展示标志为false时跳过
            if (!doctorDetailTagConfig.getShowFlag()) {
                continue;
            }
            //医生id与标签id拼接Key值
            String dataKey = String.format("%s-%s", originalDoctorDetail.getDoctorId().toString(), doctorDetailTagConfig.getTagId().toString());
            logger.info("DoctorDetailVegaDoctorTag script->setFampusTags, dataKey:{}", dataKey);
            //名医数据配置中数据为空时跳过
            if (!famousDoctorDataMap.containsKey(dataKey)) {
                continue;
            }
            //属性赋值
            DoctorTagDTO doctorTag = new DoctorTagDTO();
            doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
            doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
            doctorTag.setTagType(doctorDetailTagConfig.getTagType());
            doctorTag.setTagUrl(famousDoctorDataMap.get(dataKey));
            doctorTag.setTagSort(0);
            doctorTagList.add(doctorTag);
        }
        logger.info("DoctorDetailVegaDoctorTag script->setFampusTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        result.put("doctorTagList", doctorTagList);
    }

    /**
     * 设置名医天团相关标签校验条件
     * @param doctorDetail 医生基础信息
     * @param doctorDetailHeadConfig 配置信息
     * @param famousDoctorData 名医数据配置
     * @param result 医生详情返回结果
     * @return 校验结果
     */
    private boolean setFamousTagCheck(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, String famousDoctorData, Map<String, Object> result) {
        //判断ducc名医标签配置是否为空
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getFamousTag())) {
            logger.info("DoctorDetailVegaDoctorTag script->setFamousTagCheck, famousTagConfig is null");
            return false;
        }
        //判断主数据接口返回医生营销标签集合是否为空
        if (doctorDetail.getDoctorTagDTOMap() == null || Objects.isNull(doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING))) {
            logger.info("DoctorDetailVegaDoctorTag script->setFamousTagCheck, doctorTagMarktingMap is null");
            return false;
        }
        if (StringUtils.isBlank(famousDoctorData)) {
            logger.info("DoctorDetailVegaDoctorTag script->setFamousTagCheck, famousDoctorData is null");
            return false;
        }
        return true;
    }

    /**
     * 医生详情内，普通标签处理
     *
     * @param originalDoctorDetail 医生详情
     * @param doctorDetailHeadConfig 配置信息
     * @param result 返回结果
     */
    private void setTags(DoctorInfoDetailClientDTO originalDoctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, Map<String, Object> result) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getTag())) {
            logger.info("DoctorDetailVegaDoctorTag script->setTags, tagConfig is null");
            return;
        }
        List<DoctorTagDTO> doctorTagList = new ArrayList<>();
        Map<String, Object> tagParamMap = new HashMap<>();
        tagParamMap.put("doctor", originalDoctorDetail);
        try {
            for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getTag()) {
                boolean isShow = (Boolean) AviatorEvaluator.execute(doctorDetailTagConfig.getShowRuleNew(), tagParamMap, true);
                if (!isShow) {
                    continue;
                }
                DoctorTagDTO doctorTag = new DoctorTagDTO();
                doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
                doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
                doctorTag.setTagType(doctorDetailTagConfig.getTagType());
                doctorTag.setTagSort(0);
                doctorTagList.add(doctorTag);
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaDoctorTag script->setTags, error:{}", e.getMessage());
        }
        logger.info("DoctorDetailVegaDoctorTag script->setTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        result.put("doctorTagList", doctorTagList);
    }
}
