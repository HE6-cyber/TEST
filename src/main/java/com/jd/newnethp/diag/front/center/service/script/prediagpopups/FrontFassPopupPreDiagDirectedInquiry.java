package com.jd.newnethp.diag.front.center.service.script.prediagpopups;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FaasConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * 预问诊定向预问诊挽留弹窗
 *
 * @author zhangkai317
 */
public class FrontFassPopupPreDiagDirectedInquiry extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 是否填写主诉
     */
    private static final String DISEASE_DESC_YN = "diseaseDescYn";
    /**
     * 是否选择患者
     */
    private static final String SELECT_PATIENT_YN = "selectPatintYn";
    /**
     * 否
     */
    private static final String N = "N";
    /**
     * 是
     */
    private static final String Y = "Y";
    /**
     * 提交主诉后配置key
     */
    private static final String SUBMIT_DISEASE_DESC_AFTER = "submitDiseaseDescAfter";
    /**
     * 提交主诉和选完患者后配置key
     */
    private static final String SUBMIT_DISEASE_DESC_SELECT_PATIENT_AFTER = "submitDiseaseDescSelectPatientAfter";
    /**
     * 提交主诉前配置key
     */
    private static final String SUBMIT_DISEASE_DESC_BEFORE = "submitDiseaseDescBefore";

    /**
     * 弹窗类型
     */
    private static final String POPUPS_TYPE = "popupsType";
    /**
     * 弹窗开关配置key
     */
    private static final String SWITCH = "switch";
    /**
     * 弹窗开关打开配置值
     */
    private static final Integer SWITCH_OPEN_VALUE = 1;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPopupPreDiagDirectedInquiry->入参为={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable(FaasConstants.INQUIRY_GUIDE_SCENE))
                || Objects.isNull(binding.getVariable(DISEASE_DESC_YN))
                || Objects.isNull(binding.getVariable(SELECT_PATIENT_YN))) {
            logger.info("FrontFassPopupPreDiagDirectedInquiry->参数异常！");
            return null;
        }
        // 获取预问诊场景值和水滴挽留弹窗配置场景匹配关系
        Map<String, String> mapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, FaasConstants.INQUIRY_GUIDE_SCENE_POPUPS_SCENE_MAPPING, Map.class, null);
        if (Objects.isNull(mapping) || Objects.isNull(mapping.get(binding.getVariable(FaasConstants.INQUIRY_GUIDE_SCENE).toString()))) {
            logger.info("FrontFassPopupPreDiagDirectedInquiry->预问诊场景值和水滴挽留弹窗配置场景匹配关系配置为空！");
            return null;
        }

        String tenantType = Objects.nonNull(binding.getVariable(FaasConstants.TENANT_TYPE)) ? binding.getVariable(FaasConstants.TENANT_TYPE).toString() :TenantTypeRelationEnum.JD_JD.getCode();
        String popupScene = mapping.get(binding.getVariable(FaasConstants.INQUIRY_GUIDE_SCENE).toString());
        // 拼接水滴挽留弹窗配置key
        String popupSceneConfigKey = FaasConstants.POPUPS_PRE_DIAG_PREFIX + popupScene + "_" + tenantType;
//        String pin = (String) binding.getVariable("pin");
//        logger.info("FrontFassPopupPreDiagDirectedInquiry->水滴挽留弹窗配置key={}", popupSceneConfigKey);
        Map<String, Object> config = duccUtil.getObjectConfig(DuccResource.YUN_YING_CONFIG, popupSceneConfigKey, Map.class, null);
//        String inquiryGuideScene = (String) binding.getVariable(FaasConstants.INQUIRY_GUIDE_SCENE);
//        logger.info("FrontFassPopupPreDiagDirectedInquiry->inquiryGuideScene={}", inquiryGuideScene);
//        if(Objects.equals(inquiryGuideScene,"68")){
//            PageABTestDTO pageABTestDTO = new PageABTestDTO();
//            pageABTestDTO.setPageName("qianrenDoctorList");
//            pageABTestDTO.setExperimenter(pin);
//            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
//            logger.info("FrontFassPopupPreDiagDirectedInquiry->pageTouchstoneResult68={}", JsonUtil.toJSONString(pageTouchstoneResult));
//            if(Objects.equals("new3",pageTouchstoneResult.getGrayscaleResultString())){
//                return null;
//            }
//        }
        String diseaseDescYn = binding.getVariable(DISEASE_DESC_YN).toString();
        String selectPatintYn = binding.getVariable(SELECT_PATIENT_YN).toString();
        if (N.equals(diseaseDescYn) && N.equals(selectPatintYn)) {
            Map<String, Object> submitDiseaseDescBefore = (Map<String, Object>) config.get(SUBMIT_DISEASE_DESC_BEFORE);
            //主诉前挽留配置
            if(MapUtils.isNotEmpty(submitDiseaseDescBefore)){
                submitDiseaseDescBefore.remove(SWITCH);
                submitDiseaseDescBefore.put(POPUPS_TYPE,SUBMIT_DISEASE_DESC_BEFORE);
                return submitDiseaseDescBefore;
            }
            logger.info("FrontFassPopupPreDiagDirectedInquiry->没有填写主诉也没有选择患者，不满足条件返回！");
            return null;
        } else if (Y.equals(diseaseDescYn) && N.equals(selectPatintYn)) {
            Map<String, Object> submitDiseaseDescAfterConfig = (Map<String, Object>) config.get(SUBMIT_DISEASE_DESC_AFTER);
            if (Objects.isNull(submitDiseaseDescAfterConfig) || Objects.isNull(submitDiseaseDescAfterConfig.get(SWITCH)) || !SWITCH_OPEN_VALUE.equals(submitDiseaseDescAfterConfig.get(SWITCH))) {
                logger.info("FrontFassPopupPreDiagDirectedInquiry->提交主诉后配置为空，不满足条件返回！");
                return null;
            }
            submitDiseaseDescAfterConfig.remove(SWITCH);
            submitDiseaseDescAfterConfig.put(POPUPS_TYPE, SUBMIT_DISEASE_DESC_AFTER);
            return submitDiseaseDescAfterConfig;
        } else if (Y.equals(diseaseDescYn) && Y.equals(selectPatintYn)) {
            Map<String, Object> submitDiseaseDescSelectPatientAfterConfig = (Map<String, Object>) config.get(SUBMIT_DISEASE_DESC_SELECT_PATIENT_AFTER);
            if (Objects.isNull(submitDiseaseDescSelectPatientAfterConfig) || Objects.isNull(submitDiseaseDescSelectPatientAfterConfig.get(SWITCH)) || !SWITCH_OPEN_VALUE.equals(submitDiseaseDescSelectPatientAfterConfig.get(SWITCH))) {
                logger.info("FrontFassPopupPreDiagDirectedInquiry->提交主诉和选完患者后配置为空，不满足条件返回！");
                return null;
            }
            submitDiseaseDescSelectPatientAfterConfig.remove(SWITCH);
            submitDiseaseDescSelectPatientAfterConfig.put(POPUPS_TYPE, SUBMIT_DISEASE_DESC_SELECT_PATIENT_AFTER);
            return submitDiseaseDescSelectPatientAfterConfig;
        }
        return null;
    }
}
