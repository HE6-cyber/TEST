package com.jd.newnethp.diag.front.center.service.script.doctordetail

import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.BeanUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.ConsultantSpecificDataDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.ContentDataDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorFloatDescDTO
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.NethpDoctorResourceQueryClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.*
import org.apache.commons.collections4.CollectionUtils

import javax.annotation.Resource
import java.util.stream.Collectors
/**
 * @Author liliting1
 * @Date 2024/3/20
 * @Description: 心里咨询师
 * @Version 1.0
 */
public class ConsultantSpecificDataScript extends SingletonScript {

    @Resource
    private DoctorSearchRpc doctorSearchRpc;





    @Override
    public Object run(Binding binding) {
        try{
            QueryDoctorDetailParam queryDoctorDetailParam = null;
            if (binding.hasVariable("requestParam")) {
                queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            }
            String userPin  = queryDoctorDetailParam.getPin();
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
            if (binding.hasVariable("originalDoctorDetail")) {
                doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            }
            Long doctorId = doctorInfoDetailClientDTO.getDoctorId();
            logger.info("ConsultantSpecificDataScript->run,doctorId={},originalDoctorDetail={}",doctorId, JsonUtil.toJSONString(doctorInfoDetailClientDTO));
            if (Objects.nonNull(doctorInfoDetailClientDTO.getProfessionInfoList()) && Objects.nonNull(doctorInfoDetailClientDTO.getProfessionInfoList().get(0))){
                DoctorDetailConfigDTO doctorDetailResponse = null;
                if (binding.hasVariable("doctorDetailResponse")) {
                    doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");
                }
                NethpDoctorResourceQueryClientParam queryClientParam = new NethpDoctorResourceQueryClientParam();
                queryClientParam.setTenantId("JD8888");
                queryClientParam.setPin(doctorInfoDetailClientDTO.getDoctorPin());
                queryClientParam.setDocId(doctorId);
                NethpDoctorResourceAggrDTO consultantSpecificDTO = doctorSearchRpc.querConsultantResourceAggrDTO(queryClientParam);
                if (consultantSpecificDTO != null){
                    ConsultantSpecificDataDTO consultantSpecificDataDTO = new ConsultantSpecificDataDTO();
                    BeanUtil.copyProperties(consultantSpecificDTO,consultantSpecificDataDTO);
                    //构建咨询师的学历
                    buildEducationalExperience(consultantSpecificDTO,consultantSpecificDataDTO);
                    //个人擅长浮层
                    buildGoodAtFloat(consultantSpecificDataDTO,doctorDetailResponse);
                    //构建咨询师资质数据
                    buildQualificationTitle(consultantSpecificDTO,consultantSpecificDataDTO);
                    //构建咨询师执业地点
                    buildConsultantPracticePlaceText(consultantSpecificDataDTO);
                    //构建咨询师咨询经验对象
                    buildExperienceDuration(consultantSpecificDataDTO,consultantSpecificDTO);
                    //过滤咨询师访谈
                    filterInterviewList(consultantSpecificDataDTO);
                    doctorDetailResponse.setConsultantSpecificDTO(consultantSpecificDataDTO);
                }
            }
        }catch (Exception e){
            logger.error("ConsultantSpecificDataScript->run-error", e);
        }
        return null;
    }

    private void filterInterviewList(ConsultantSpecificDataDTO consultantSpecificDataDTO){
         List<ConsultantInterviewDTO> list = consultantSpecificDataDTO.getConsultantInterviewDTOList();
        if (CollectionUtils.isNotEmpty(list)) {
            consultantSpecificDataDTO.setConsultantInterviewDTOList(list.stream().filter(e -> Objects.nonNull(e.getAnswerStr())
                    && StringUtil.isNotEmpty(e.getAnswerStr())).collect (Collectors.toList()));
        }
    }

    /**
     * case1：咨询经验=0或者为空
     * 展示为“-”
     * case2：咨询经验<100小时 展示为实际数据
     * case3：咨询经验<1000小时
     * 按照百位数向下取整，如355小时，展示为300+小时
     * case4：咨询经验<10000小时
     * 按照百位以后的数值大小来进行展示
     * 百位以后的数小于500，如3450，展示为3000+小时
     * 百位以后的数大于500，如4670，展示为4500+小时
     * case5：咨询经验>=10000小时
     * 按照千位数向下取整，如15600小时，展示为1.5w+小时；20600小时，展示为2w+小时
     * @param consultantSpecificDataDTO
     */
    private void buildExperienceDuration(ConsultantSpecificDataDTO consultantSpecificDataDTO,NethpDoctorResourceAggrDTO nethpDoctorResourceAggrDTO) {
        ExperienceDurationDTO experienceDurationDTO = nethpDoctorResourceAggrDTO.getExperienceDurationDTO();
        ContentDataDTO contentDataDTO = null;
        if (experienceDurationDTO != null) {
            def content = null;
            def totalHours = experienceDurationDTO.getTotalHours();
            if (totalHours == null || totalHours == 0){
                contentDataDTO = new ContentDataDTO("咨询经验","-","");
                consultantSpecificDataDTO.setExperienceDurationDTO(contentDataDTO);
                return;
            }
            if (0 < totalHours && totalHours < 100){
                contentDataDTO = new ContentDataDTO("咨询经验",totalHours.toString(),"小时");
                consultantSpecificDataDTO.setExperienceDurationDTO(contentDataDTO);
                return;
            }
            if (100 <= totalHours && totalHours < 1000){
                totalHours = (totalHours.intdiv(100) ) * 100
                content = totalHours.toString()
            }
            if (1000 <= totalHours && totalHours < 10000){
                //百位以后的数小于500，如3450，展示为3000+小时
                //百位以后的数大于500，如4670，展示为4500+小时
                if (totalHours % 1000 <= 500) {
                    totalHours = (totalHours.intdiv(1000)) * 1000;
                    logger.info("ConsultantSpecificDataScript->buildExperienceDuration-totalHours={}", JsonUtil.toJSONString(totalHours));
                } else {
                    totalHours = ((totalHours.intdiv(1000))) * 1000 + 500;
                }
                content = totalHours.toString();
            }
            if (10000 <= totalHours ){
                //按照千位数向下取整，如15600小时，展示为1.5w+小时；20600小时，展示为2w+小时
                if (totalHours % 10000 <= 5000) {
                    totalHours = totalHours.intdiv(10000) * 10000;
                    println totalHours;
                } else {
                    totalHours = ((totalHours.intdiv(10000))) * 10000 + 5000;
                    println totalHours;
                }
                def  result = totalHours/10000;
                content = result + "万";
            }
            contentDataDTO = new ContentDataDTO("咨询经验",content+"+","小时");
            logger.info("ConsultantSpecificDataScript->buildExperienceDuration-content={}", JsonUtil.toJSONString(contentDataDTO));
            consultantSpecificDataDTO.setExperienceDurationDTO(contentDataDTO);
            return;
        }
        contentDataDTO = new ContentDataDTO("咨询经验","-","");
        consultantSpecificDataDTO.setExperienceDurationDTO(contentDataDTO);
    }

    static void main(String[] args) {
        //int totalHours = 23600;
        int totalHours = 276600;
        if (totalHours % 10000 <= 5000) {
             totalHours = totalHours.intdiv(10000) * 10000;
            println totalHours;
        } else {
            totalHours = ((totalHours.intdiv(10000))) * 10000 + 5000;
            println totalHours;
        }
        def  result = totalHours/10000;
        String content = result+"万";
        println content;
    }


    private void buildConsultantPracticePlaceText(ConsultantSpecificDataDTO consultantSpecificDTO) {
        try {
            AddressInfoDTO consultantPracticePlace = consultantSpecificDTO.getConsultantPracticePlace();
            if (consultantPracticePlace != null){
                //直辖市特殊处理 北京市,上海市,天津市,重庆市
                Set<String> provinceNames = Sets.newHashSet("北京","重庆","天津","上海");
                if (provinceNames.contains(consultantPracticePlace.getProvince())) {
                    consultantSpecificDTO.setConsultantPracticePlaceText(consultantPracticePlace.getProvince()+" "+consultantPracticePlace.getCity());
                    return;
                }
                consultantSpecificDTO.setConsultantPracticePlaceText(consultantPracticePlace.getCity()+" "+consultantPracticePlace.getRegion());
            }
        }catch (Exception e){
            logger.error("ConsultantSpecificDataScript->buildConsultantPracticePlaceText-error", e);
        }
    }


    private void buildQualificationTitle(NethpDoctorResourceAggrDTO consultantSpecificDTO, ConsultantSpecificDataDTO consultantSpecificDataDTO) {
        List<QualificationTitleDTO> qualificationTitles = consultantSpecificDTO.getQualificationTitles();
        if (CollectionUtil.isNotEmpty(qualificationTitles)) {
            StringBuilder str = new StringBuilder();
            for (QualificationTitleDTO qualificationTitle : qualificationTitles) {
                //多个资质之间用顿号隔开
                str.append( qualificationTitle.getQualificationTitle())
                        .append("、");
            }
            consultantSpecificDataDTO.setQualificationTitleText(str.toString().substring(0,str.lastIndexOf("、")));
        }
    }

    /**
     * 构建擅长浮层文案
     * @param consultantSpecificDataDTO
     */
    private void buildGoodAtFloat(ConsultantSpecificDataDTO consultantSpecificDataDTO,DoctorDetailConfigDTO doctorDetailResponse) {
        // consultantSpecificDataDTO.setGoodAtFieldFloat("个人擅长领域浮层解释");
        List<DoctorFloatDescDTO> goodAtSect = new ArrayList();
        goodAtSect.add(new DoctorFloatDescDTO("认知行为疗法","认知行为疗法主要通过调整负面和非理性的信念，来改善不适应的情绪、行为和想法。认知行为疗法基于一个大的理念框架，即我们的情绪体验会受到我们想法、信念和行为的影响，因而通过检视和改变我们的某些不适应的行为和想法，我们的情绪体验也能得到改变。" +
                "认知行为咨询通常是相对结构化的，聚焦于问题的解决，一般的频率是一周一次。通常在6-20次咨询的过程中，来访者能够感受到一定程度的改善。",10500l));
        goodAtSect.add(new DoctorFloatDescDTO("人本存在","人本存在取向主张人天性中蕴含着力量，具有积极发展的潜力。传统的精神分析会聚焦于来访的症状和解除压抑，人本取向则更多注重帮助人开发自己的潜力，帮助来访者识别和发展自己独特的优势，过上自己选择的生活。" +
                "人本主义取向包含许多具体的疗法，如格式塔疗法、以人为中心疗法、存在主义等。",10501l));
        goodAtSect.add(new DoctorFloatDescDTO("精神分析","精神分析主要基于弗洛伊德开创的理论，该理论认为人成长中一些不被意识接受的感受和记忆会被压抑，从而被排除在意识之外，这些无意识的驱力会影响我们的行为。精神分析的咨询会通过自由联想、移情分析等技术促进来访者将引发症状的无意识变得意识化，从而获得症状的改善。" +
                "精神分析被认为是最早的心理咨询形式，后续的许多咨询流派都是从精神分析中进化而来。",10499l));
        goodAtSect.add(new DoctorFloatDescDTO("家庭治疗","家庭治疗主张将家庭成员的问题放在家庭这个系统中去理解和探索解决的可能性。在家庭治疗中，咨询师会协助家庭成员发现当前互动模式的问题，理解问题带来的影响，并共同探索改善的方向和可能性。" +
                "家庭治疗一般需要多位家庭成员共同参加，一次家庭治疗的时长通常也会比一次个体咨询更长。",10503l));
        goodAtSect.add(new DoctorFloatDescDTO("正念疗法","正念疗法是一种基于佛教思想和心理学原理的心理方法，也被称为“正念减压”或“正念基础认知疗法”。" +
                "该疗法的核心是通过观察和接受当前的感受、情绪和思维，以及在此基础上培养一种非判断、非反应的态度，从而减轻痛苦和改善生活质量。",10502l));
        goodAtSect.add(new DoctorFloatDescDTO("整合流派","整合流派的目标是以咨询人为中心，根据咨询人的需求和情况，选择和整合多种治疗方法。整合流派的老师，可能会综合认知行为疗法、精神分析、人本存在等流派的观点，以提供更有效、更个性化和综合的心理咨询服务。",10660l));

        List<DoctorFloatDescDTO> goodCrowd = new ArrayList();
        goodCrowd.add(new DoctorFloatDescDTO("成年人咨询","指的是对18-60周岁成人进行的心理咨询，可以咨询的主题非常广泛，包括改善情绪、人际关系、心理健康" +
                "、职场心理、婚姻家庭等。咨询方式一般为一对一进行，一周一次，一次咨询通常为50分钟。",10504l));
        goodCrowd.add(new DoctorFloatDescDTO("儿童咨询","指的是对5-12岁的儿童进行的心理咨询，帮助儿童改善行为及情绪表现，一般除了谈话，还会结合使用一些游戏治疗的方式。" +
                "儿童咨询一般会同时需要家长的授权及参与配合，具体家长的参与形式及频率可与咨询师进行讨论。",10505l));
        goodCrowd.add(new DoctorFloatDescDTO("青少年咨询","指的是对12-18岁的未成年人进行的心理咨询，帮助未成年人改善学业及生活中的情绪困扰、社交问题及行为问题等。青少年咨询师能帮助来访者梳理情绪的困扰、改善人际沟通的能力、提升自信心、改善与家长的沟通方式等。" +
                "青少年咨询一般会同时需要家长的授权及参与配合，具体家长的参与形式及频率可与咨询师进行讨论。",10506l));
        goodCrowd.add(new DoctorFloatDescDTO("老年人咨询","适用于60岁以上的人群进行的心理咨询，帮助来访者改善对于老年生活的适应问题、病痛及身体状态变化带来的情绪问题、丧失等生活重大事件带来的压力问题等。" +
                "老年人咨询一般为一对一进行，一次咨询通常为50分钟。",10507l));
        goodCrowd.add(new DoctorFloatDescDTO("伴侣咨询","伴侣咨询主要聚焦于改善伴侣间遇到的关系问题。伴侣咨询师能帮助来访者找到更好的沟通方式、更好地认识和接纳彼此间的差异、更好地找到共同的兴趣，从而建立更健康的关系。" +
                "伴侣咨询一般需要伴侣双方共同参与咨询，一节伴侣咨询时长通常比一节个人咨询时长要长一些。通常8-12次伴侣咨询，可以令来访者双方的关系在某方面取得一定改善。",10508l));
        goodCrowd.add(new DoctorFloatDescDTO("性少数群体","性少数群体是指那些在性取向、性别认同或性别表达方面与传统的异性恋和二元性别范式不同的个体。这些群体包括同性恋、双性恋、跨性别、非二元性别人士等。擅长此类群体的咨询师，" +
                "对此类群体咨询有较为丰富的经验。咨询方式一般为一对一进行，一周一次，一次咨询通常为50分钟。",10509l));
//                "10480":"擅长领域",
//                "10496":"擅长人群",
//                "10497":"擅长流派"
        Map<String, Object> extendInfo = doctorDetailResponse.getExtendInfo();
        if (extendInfo != null && !extendInfo.isEmpty()){
            if (extendInfo.containsKey("goodAtTags")){
                List<Map<String, Object>> goodAtTagList = (List<Map<String, Object>>) extendInfo.get("goodAtTags");
                for (Map<String, Object> map : goodAtTagList) {
                    Object o = map.get("id");
                    // 擅长流派
                    //[{name: "正念疗法", id: 10502}, {name: "认知行为疗法", id: 10500}, {name: "家庭疗法", id: 10503}]
                    if (Objects.equals(o.toString(),"10497")){
                        Object childObj = map.get("child");
                        if (childObj != null){
                            List<Map<String, Object>> childList = (List<Map<String, Object>>) childObj;
                            List<Object> idList = childList.stream().map(e -> e.get("id")).collect(Collectors.toList());
                            List<DoctorFloatDescDTO> collect = goodAtSect.stream().filter(e -> idList.contains(e.getId())).collect(Collectors.toList());
                            //2024-05-13 产品调整为顺序跟goodAtTags 中的标签一致
                            List<DoctorFloatDescDTO> newCollect = new ArrayList<>();
                            for (Long id :idList) {
                                DoctorFloatDescDTO doctorFloatDescDTO = collect.stream().filter (e -> id.equals(e.getId())).findFirst().orElse(null);
                                newCollect.add(doctorFloatDescDTO);
                            }
                            consultantSpecificDataDTO.setGoodAtSectFloat(newCollect);
                        }
                    }
                    // 擅长人群
                    //[{name: "成年人", id: 10504}, {name: "青少年", id: 10506}, {name: "伴侣", id: 10508}]
                    if (Objects.equals(o.toString(),"10496")){
                        Object childObj = map.get("child");
                        if (childObj != null){
                            List<Map<String, Object>> childList = (List<Map<String, Object>>) childObj;
                            List<Object> idList = childList.stream().map(e -> e.get("id")).collect(Collectors.toList());
                            List<DoctorFloatDescDTO> collect = goodCrowd.stream().filter(e -> idList.contains(e.getId())).collect(Collectors.toList());
                            //2024-05-13 产品调整为顺序跟goodAtTags 中的标签一致
                            List<DoctorFloatDescDTO> newCollect = new ArrayList<>();
                            for (Long id :idList) {
                                DoctorFloatDescDTO doctorFloatDescDTO = collect.stream().filter (e -> id.equals(e.getId())).findFirst().orElse(null);
                                newCollect.add(doctorFloatDescDTO);
                            }
                            consultantSpecificDataDTO.setGoodCrowdFloat(newCollect);
                        }
                    }
                }
            }
        }
    }

    /**
     * 构建学历
     * @param consultantSpecificDTO
     */
    private void buildEducationalExperience(NethpDoctorResourceAggrDTO consultantSpecificDTO,ConsultantSpecificDataDTO consultantSpecificDataDTO){
        try {
            List<EducationalExperienceDTO> educationalExperienceDTOList = consultantSpecificDTO.getEducationalExperienceDTOList();
            if (CollectionUtil.isNotEmpty(educationalExperienceDTOList)){
                StringBuilder str = new StringBuilder();
                //按照时间倒序排序
                educationalExperienceDTOList = educationalExperienceDTOList.stream().sorted(Comparator.comparing(EducationalExperienceDTO::getEndDate).reversed()).collect(Collectors.toList());
                for (EducationalExperienceDTO educationalExperienceDTO : educationalExperienceDTOList) {
                    //如果前台展示，才展示该学历
                    if (educationalExperienceDTO.getFrontDisplay() != null && educationalExperienceDTO.getFrontDisplay()){
                        //学校名+专业名+学位
                        str = str.append(educationalExperienceDTO.getSchoolName())
                                .append(educationalExperienceDTO.getMajor())
                                .append(educationalExperienceDTO.getEducationalBackground())
                                .append("、");
                    }
                }
                if (str.length() > 0){
                    consultantSpecificDataDTO.setEducationalExperienceText(str.toString().substring(0,str.lastIndexOf("、")));
                }
            }
            // 受训经历排序
            List<TrainingExperienceDTO> trainingExperienceDTOList = consultantSpecificDTO.getTrainingExperienceDTOList();
            if (CollectionUtil.isNotEmpty(trainingExperienceDTOList)){
                trainingExperienceDTOList = trainingExperienceDTOList.stream().sorted(Comparator.comparing(TrainingExperienceDTO::getEndDate).reversed()).collect(Collectors.toList());
                consultantSpecificDataDTO.setTrainingExperienceDTOList(trainingExperienceDTOList);
            }

        }catch (Exception e){
            logger.info("ConsultantSpecificDataScript->buildEducationalExperience-error", e);
        }
    }


}
