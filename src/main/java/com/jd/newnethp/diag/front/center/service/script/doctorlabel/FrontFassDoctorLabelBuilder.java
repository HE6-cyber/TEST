package com.jd.newnethp.diag.front.center.service.script.doctorlabel;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 医生标签构建
 *
 * @author pengdeman
 */
public class FrontFassDoctorLabelBuilder extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {

        if (Objects.isNull(binding.getVariable("tagInfoMap")) || Objects.isNull(binding.getVariable("configKey"))) {
            logger.info("FrontFassDoctorLabelBuilder->入参为空！");
            return null;
        }

        List<DoctorTagDTO> result = (List<DoctorTagDTO>) binding.getVariable("result");
        Map<Integer, List<EntityTagInfoClientDTO>> tagInfoMap = (Map<Integer, List<EntityTagInfoClientDTO>>) binding.getVariable("tagInfoMap");
        String doctorTagConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, binding.getVariable("configKey").toString(), "");
        Map<String, Object> doctorTagConfigMap = JsonUtil.parseObject(doctorTagConfig, Map.class);
        logger.info("FrontFassDoctorLabelBuilder->doctorTagConfigMap={}", JsonUtil.toJSONString(doctorTagConfigMap));
        doctorTagConfigMap.forEach((tagId, tagConfig) -> {
            List<EntityTagInfoClientDTO> sencondDoctorTagList = tagInfoMap.get(Integer.parseInt(tagId));
            if (CollectionUtil.isNotEmpty(sencondDoctorTagList)) {
                // 解析一级标签配置信息
                Map<String, Object> tagConfigInfo = (Map<String, Object>) tagConfig;
                logger.info("FrontFassDoctorLabelBuilder->tagConfigInfo={}", JsonUtil.toJSONString(tagConfigInfo));
                // 判断是否只解析一级标签
                if (Objects.nonNull(tagConfigInfo.get(DoctorLabelConstants.ONLY_FIRST_TAG)) && Integer.parseInt(tagConfigInfo.get(DoctorLabelConstants.ONLY_FIRST_TAG).toString()) == 1) {
                    DoctorTagDTO doctorTag = new DoctorTagDTO();
                    if (Objects.nonNull(tagConfigInfo.get(DoctorLabelConstants.TAG_FIELD))) {
                        doctorTag.setTagField(tagConfigInfo.get(DoctorLabelConstants.TAG_FIELD).toString());
                    } else {
                        doctorTag.setTagField(tagId);
                    }
                    doctorTag.setShowFlag(true);
                    if (Objects.nonNull(tagConfigInfo.get(DoctorLabelConstants.SHOW_FLAG)) && Integer.parseInt(tagConfigInfo.get(DoctorLabelConstants.SHOW_FLAG).toString()) == 0) {
                        doctorTag.setShowFlag(false);
                    }
                    if (Objects.nonNull(tagConfigInfo.get(DoctorLabelConstants.TAG_CONTENT))) {
                        doctorTag.setTagContent(tagConfigInfo.get(DoctorLabelConstants.TAG_CONTENT).toString());
                    } else {
                        doctorTag.setTagContent(sencondDoctorTagList.get(0).getTagName());
                    }
                    doctorTag.setTagType(Integer.parseInt(tagConfigInfo.get(DoctorLabelConstants.TAG_TYPE).toString()));
                    doctorTag.setTagUrl(tagConfigInfo.get(DoctorLabelConstants.TAG_URL).toString());
                    doctorTag.setTagBackgroundUrl(tagConfigInfo.get(DoctorLabelConstants.TAG_BACKGROUND_URL).toString());
                    doctorTag.setTagSort(Integer.parseInt(tagConfigInfo.get(DoctorLabelConstants.TAG_SORT).toString()));
                    result.add(doctorTag);
                } else {
                    // 解析二级标签
                    tagConfigInfo.forEach((secondTagId, secondTagConfig) -> {
                        logger.info("FrontFassDoctorLabelBuilder->secondTagId={}， sencondDoctorTagList={}", secondTagId, JsonUtil.toJSONString(sencondDoctorTagList));
                        List<EntityTagInfoClientDTO> doctorTagFilter = sencondDoctorTagList.stream().
                                filter(sencondDoctorTag -> sencondDoctorTag.getTagId().equals(secondTagId)).collect(Collectors.toList());
                        logger.info("FrontFassDoctorLabelBuilder->doctorTagFilter={}", JsonUtil.toJSONString(doctorTagFilter));
                        if (CollectionUtils.isNotEmpty(doctorTagFilter)) {
                            Map<String, Object> secondTagConfigMap = (Map<String, Object>) secondTagConfig;
                            DoctorTagDTO doctorTag = new DoctorTagDTO();
                            if (Objects.nonNull(secondTagConfigMap.get(DoctorLabelConstants.TAG_FIELD))) {
                                doctorTag.setTagField(secondTagConfigMap.get(DoctorLabelConstants.TAG_FIELD).toString());
                            } else {
                                doctorTag.setTagField(doctorTagFilter.get(0).getTagId());
                            }
                            doctorTag.setShowFlag(true);
                            if (Objects.nonNull(secondTagConfigMap.get(DoctorLabelConstants.SHOW_FLAG)) && Integer.parseInt(secondTagConfigMap.get(DoctorLabelConstants.SHOW_FLAG).toString()) == 0) {
                                doctorTag.setShowFlag(false);
                            }
                            doctorTag.setTagType(Integer.parseInt(secondTagConfigMap.get(DoctorLabelConstants.TAG_TYPE).toString()));
                            doctorTag.setTagContent(secondTagConfigMap.get(DoctorLabelConstants.TAG_CONTENT).toString());
                            doctorTag.setTagUrl(secondTagConfigMap.get(DoctorLabelConstants.TAG_URL).toString());
                            doctorTag.setTagBackgroundUrl(secondTagConfigMap.get(DoctorLabelConstants.TAG_BACKGROUND_URL).toString());
                            doctorTag.setTagSort(Integer.parseInt(secondTagConfigMap.get(DoctorLabelConstants.TAG_SORT).toString()));
                            result.add(doctorTag);
                        }
                    });
                }
            }
        });
        return null;
    }
}
