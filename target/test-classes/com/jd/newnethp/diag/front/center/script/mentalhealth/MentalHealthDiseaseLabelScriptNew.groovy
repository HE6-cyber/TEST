package com.jd.newnethp.diag.front.center.script.mentalhealth

import cn.hutool.core.map.MapUtil
import com.google.common.collect.Lists
import com.jd.jade.util.JsonUtil
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseLabelInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.ProfessionInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.DiseaseLabelsUnitImpl
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 脚本名称：MentalHealthDiseaseLabelScript
 * 需求文档：https://cf.jd.com/pages/viewpage.action?pageId=1257256552
 * 处理医生&非医疾病标签
 * @author wangjunren1
 * @since 2023/5/16
 */
class MentalHealthDiseaseLabelScriptNew extends SingletonScript {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(MentalHealthDiseaseLabelScriptNew.class);

    /**
     * DUCC配置项
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 疾病标签原始节点
     */
    @Autowired
    private DiseaseLabelsUnitImpl diseaseLabelsUnit;

    /**
     * 非医字典标签
     */
    private static final List<Integer> doctorProfessionType = Lists.newArrayList(ProfessionTypeEnum.PROFESSION_DOCTOR.getType());

    /**
     * 非医-医生主数据对应需要下发的ID集合
     */
    private static final List<Integer> nonDoctorKey = Lists.newArrayList(10480);

    /**
     * 医生列表
     */
    private String DOCTOR_LIST = "doctorList";

    /**
     * 非医生列表
     */
    private String NON_DOCTOR_LIST = "nonDoctorList";

    /**
     * 医生信息MAP
     */
    private static final String DOCTOR_INFO_MAP = "doctorInfoMap";

    /**
     * 医生项集合
     */
    private static final String DOCTOR_ITEM_LIST = "doctorItemList";

    /**
     * 医生列表查询补充DTO
     */
    private static final String DOCTOR_LIST_SEARCH_SUPPOR = "doctorListSearchSuppor";

    /**
     * 医生职业类型
     */
    private static final String MENTAL_HEALTH_DOCTOR_TYPE = "mentalHealthDoctorType"

    /**
     * 脚本入口
     */
    @Override
    Object run(Binding binding) {
        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable(DOCTOR_INFO_MAP);
        List<DoctorListItemDTO> doctorListItemDTOList = (List< DoctorListItemDTO>) binding.getVariable(DOCTOR_ITEM_LIST);
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable(DOCTOR_LIST_SEARCH_SUPPOR);
        logger.info("PackageMentalHealthDiseaseLabelScript->run，脚本逻辑开始执行, doctorInfoDtoMap:{}, doctorListItemDTOList:{}, doctorListSearchSuppor:{}", JsonUtil.toJson(doctorInfoDtoMap), JsonUtil.toJson(doctorListItemDTOList), JsonUtil.toJson(doctorListSearchSuppor));
        if (CollectionUtil.isNotEmpty(doctorListItemDTOList)) {
            //1、数据归堆（医生、非医）
            Map<String, List<DoctorListItemDTO>> doctorListMap = groupDoctor(doctorListItemDTOList)

            //2、获取医生、非医集合
            List<DoctorListItemDTO> doctorList = doctorListMap.get(DOCTOR_LIST);
            List<DoctorListItemDTO> nonDoctorList = doctorListMap.get(NON_DOCTOR_LIST);
            logger.info("PackageMentalHealthDiseaseLabelScript -> run，doctorList:{}; nonDoctorList={}", JsonUtil.toJson(doctorList), JsonUtil.toJson(nonDoctorList));

            //3、执行医生组装标签逻辑
            doDoctorLogic(doctorList, doctorInfoDtoMap, doctorListItemDTOList, doctorListSearchSuppor)

            //4、执行非医组装标签逻辑
            doNonDoctorLogic(nonDoctorList, doctorInfoDtoMap, doctorListItemDTOList)
        }
        logger.info("PackageMentalHealthDiseaseLabelScript -> run，标签组装逻辑完成 doctorListItemDTOList={}", JsonUtil.toJson(doctorListItemDTOList));
    }

    /**
     * 处理非医标签逻辑
     */
    private void doNonDoctorLogic(List<DoctorListItemDTO> nonDoctorList, Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDTOList) {
        if (CollectionUtil.isNotEmpty(nonDoctorList)) {
            this.nonDoctorHandel(doctorInfoDtoMap, nonDoctorList);
            logger.info("PackageMentalHealthDiseaseLabelScript -> run，执行非医组装标签逻辑 doctorListItemDTOList={}", JsonUtil.toJson(doctorListItemDTOList));
        }
    }

    /**
     * 处理医生标签逻辑
     */
    private void doDoctorLogic(List<DoctorListItemDTO> doctorList, Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDTOList, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        if (CollectionUtil.isNotEmpty(doctorList)) {
            diseaseLabelsUnit.componentExecute(doctorInfoDtoMap, doctorListSearchSuppor, doctorList);
            logger.info("PackageMentalHealthDiseaseLabelScript -> run，执行医生组装标签逻辑 doctorListItemDTOList={}", JsonUtil.toJson(doctorListItemDTOList));
        }
    }

    /**
     * 医生按"非医"、"医生"归堆
     */
    private Map<String, List<DoctorListItemDTO>> groupDoctor(List<DoctorListItemDTO> doctorListItemDTOList) {
        Map<String, List<DoctorListItemDTO>> doctorListMap = doctorListItemDTOList.stream().collect(Collectors.groupingBy(doctorListItemDTO -> {
            List<ProfessionInfoDTO> professionInfoList = doctorListItemDTO.getProfessionInfoList();
            if (CollectionUtil.isNotEmpty(professionInfoList)) {
                ProfessionInfoDTO professionInfoDTO = professionInfoList.get(0);
                if (Objects.nonNull(professionInfoDTO)) {
                    if (doctorProfessionType.contains(professionInfoDTO.getProfessionType())) {
                        return DOCTOR_LIST;
                    }
                }
            }
            return NON_DOCTOR_LIST;
        }));
        doctorListMap
    }

    /**
     * 处理非医逻辑代码
     * 根据医生主数据内的标签，过滤指定的标签ID，用来作为DiseaseLabel标签集合
     */
    private void nonDoctorHandel(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDTOList){
        doctorListItemDTOList.forEach(doctorItem ->{
            Long doctorId = doctorItem.getDoctorId();
            if (MapUtil.isNotEmpty(doctorInfoDtoMap) && doctorInfoDtoMap.containsKey(doctorId)) {
                DoctorDetailInfoDTO doctorInfoDTO = doctorInfoDtoMap.get(doctorId);
                DiseaseLabelInfoDTO diseaseLabelInfo = new DiseaseLabelInfoDTO();
                List<DiseaseLabelDTO> diseaseLabels = new ArrayList<>();
                Map<Integer, List<DoctorTagSearchDTO>> doctorTagSearchDTOMap = doctorInfoDTO.getDoctorTagSearchDTOMap();
                if (MapUtil.isNotEmpty(doctorTagSearchDTOMap)) {
                    for (Integer perKey : nonDoctorKey) {
                        if (doctorTagSearchDTOMap.containsKey(perKey)) {
                            List<DoctorTagSearchDTO> doctorTagSearchDTOS = doctorTagSearchDTOMap.get(perKey);
                            if (CollectionUtil.isNotEmpty(doctorTagSearchDTOS)) {
                                for (DoctorTagSearchDTO doctorTagSearchDTO : doctorTagSearchDTOS) {
                                    //组装最终结果
                                    DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                                    diseaseLabelDTO.setDisease(doctorTagSearchDTO.getDictionaryDesc());
                                    diseaseLabels.add(diseaseLabelDTO);
                                }
                            }
                        }
                    }
                    diseaseLabelInfo.setDiseaseLabels(diseaseLabels);
                    doctorItem.setDiseaseLabelInfo(diseaseLabelInfo);
                }
            }
        });
    }
}
