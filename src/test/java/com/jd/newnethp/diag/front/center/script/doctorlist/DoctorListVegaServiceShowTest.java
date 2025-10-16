package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailsDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListVegaServiceShowTest {

    private final Logger logger = LoggerFactory.getLogger(getClass());

//    @Value("${ducc-env}")
    private String env = "production";
    @Test
    public void testRun() {

        Map<String, Map<String, Object>> result = new HashMap<>();

        String doctorListItemDtos = "[\n" +
                "\t\t\t{\n" +
                "\t\t\t\t\"doctorLabel\":{\n" +
                "\t\t\t\t\t\"generalLabel\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"tagContent\":\"三甲\",\n" +
                "\t\t\t\t\t\t\t\"tagField\":\"topThreeHospitals\",\n" +
                "\t\t\t\t\t\t\t\"tagSort\":99,\n" +
                "\t\t\t\t\t\t\t\"tagType\":999,\n" +
                "\t\t\t\t\t\t\t\"tagUrl\":\"\",\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "\t\t\t\t\t\t\t\"tagBackgroundUrl\":\"\"\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"marketingLabel\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"tagContent\":\"不可处方\",\n" +
                "\t\t\t\t\t\t\t\"tagField\":\"notOpenRx\",\n" +
                "\t\t\t\t\t\t\t\"tagSort\":0,\n" +
                "\t\t\t\t\t\t\t\"tagType\":1,\n" +
                "\t\t\t\t\t\t\t\"tagUrl\":\"\",\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "\t\t\t\t\t\t\t\"tagBackgroundUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/183362/25/31201/1350/63f5ea6dF92b535dc/0e0fca2a51c45339.png\"\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"lowestSku\":9975588,\n" +
                "\t\t\t\t\"priceDiscountsVolunteerDiag\":{\n" +
                "\t\t\t\t\t\"activityRemainingNum\":0,\n" +
                "\t\t\t\t\t\"serviceMinPrice\":\"￥60元起\",\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"hospitalInfo\":{\n" +
                "\t\t\t\t\t\"departmentName\":\"内科\",\n" +
                "\t\t\t\t\t\"hospitalGradeId\":3,\n" +
                "\t\t\t\t\t\"hospitalId\":15010074950,\n" +
                "\t\t\t\t\t\"departmentId\":33,\n" +
                "\t\t\t\t\t\"hospitalGradeName\":\"三级甲等\",\n" +
                "\t\t\t\t\t\"doctorTitleId\":1,\n" +
                "\t\t\t\t\t\"secondDepartId\":7300074,\n" +
                "\t\t\t\t\t\"secondDepartName\":\"神经内科\",\n" +
                "\t\t\t\t\t\"hospitalName\":\"山西省儿童医院\",\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"goodAtInfo\":{\n" +
                "\t\t\t\t\t\"doctorGoodAt\":\"儿童难治性癫痫、各类发作性疾病如抽动障碍及注意缺陷多动障碍、智力运动发育迟缓、颅内感染性疾病、神经免疫性疾病。\",\n" +
                "\t\t\t\t\t\"doctorGoodAtDesc\":\"擅长\",\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"doctorId\":330712419689,\n" +
                "\t\t\t\t\"doctorServiceInfo\":{\n" +
                "\t\t\t\t\t\"existOtherService\":0,\n" +
                "\t\t\t\t\t\"doctorServiceInfoList\":[\n" +
                "\t\t\t\t\t\t\"图文\",\n" +
                "\t\t\t\t\t\t\"电话\"\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"askFreeSign\":false,\n" +
                "\t\t\t\t\"doctorInfo\":{\n" +
                "\t\t\t\t\t\"famous\":false,\n" +
                "\t\t\t\t\t\"settled\":true,\n" +
                "\t\t\t\t\t\"practiceYears\":23,\n" +
                "\t\t\t\t\t\"fullRecommend\":false,\n" +
                "\t\t\t\t\t\"doctorTitleName\":\"主任医师\",\n" +
                "\t\t\t\t\t\"practiceTime\":\"2000-01-15 00:00:00\",\n" +
                "\t\t\t\t\t\"patientEvaluationRate\":1.0,\n" +
                "\t\t\t\t\t\"doctorName\":\"杜丽君\",\n" +
                "\t\t\t\t\t\"openRx\":false,\n" +
                "\t\t\t\t\t\"doctorHeadPic\":\"jfs/t1/78611/33/21501/25244/63181a63Ece5f2699/972c3eaa443f65b7.png\",\n" +
                "\t\t\t\t\t\"firstTagList\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"tagContent\":\"不可处方\",\n" +
                "\t\t\t\t\t\t\t\"tagField\":\"notOpenRx\",\n" +
                "\t\t\t\t\t\t\t\"tagSort\":4,\n" +
                "\t\t\t\t\t\t\t\"tagType\":1,\n" +
                "\t\t\t\t\t\t\t\"tagUrl\":\"\",\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "\t\t\t\t\t\t\t\"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"haveSchedules\":false,\n" +
                "\t\t\t\t\t\"doctorTagList\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"tagContent\":\"三甲\",\n" +
                "\t\t\t\t\t\t\t\"tagField\":\"hospitalGradeId\",\n" +
                "\t\t\t\t\t\t\t\"tagSort\":0,\n" +
                "\t\t\t\t\t\t\t\"tagType\":1,\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\"\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO\",\n" +
                "\t\t\t\t\t\"secondTagList\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"tagContent\":\"三甲\",\n" +
                "\t\t\t\t\t\t\t\"tagField\":\"hospitalGradeId\",\n" +
                "\t\t\t\t\t\t\t\"tagSort\":1,\n" +
                "\t\t\t\t\t\t\t\"tagType\":1,\n" +
                "\t\t\t\t\t\t\t\"tagUrl\":\"\",\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "\t\t\t\t\t\t\t\"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t]\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"extendInfo\":{\n" +
                "\t\t\t\t\t\"showServiceInfo\":[\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"sceneCode\":\"basic\",\n" +
                "\t\t\t\t\t\t\t\"jdPriceDesc\":\"￥100\",\n" +
                "\t\t\t\t\t\t\t\"currentPrice\":100.0,\n" +
                "\t\t\t\t\t\t\t\"serviceTypeId\":1,\n" +
                "\t\t\t\t\t\t\t\"jdPrice\":100.0,\n" +
                "\t\t\t\t\t\t\t\"originPrice\":100.0,\n" +
                "\t\t\t\t\t\t\t\"businessType\":0,\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo\",\n" +
                "\t\t\t\t\t\t\t\"serviceTypeName\":\"图文问诊\",\n" +
                "\t\t\t\t\t\t\t\"jumpUrl\":\"https://hospital-yf.healthjd.com/smk/inquiry/im?doctorId=330712419689&businessType=0&serviceType=1&doctorPin=jd_PUrhWvMTonbe&beneficialId=&skuId=9975542&secondDepartmentId=7300074&name=杜丽君\",\n" +
                "\t\t\t\t\t\t\t\"skuId\":9975542,\n" +
                "\t\t\t\t\t\t\t\"onSellStatus\":1\n" +
                "\t\t\t\t\t\t},\n" +
                "\t\t\t\t\t\t{\n" +
                "\t\t\t\t\t\t\t\"sceneCode\":\"basic\",\n" +
                "\t\t\t\t\t\t\t\"jdPriceDesc\":\"￥60起\",\n" +
                "\t\t\t\t\t\t\t\"currentPrice\":60.0,\n" +
                "\t\t\t\t\t\t\t\"serviceTypeId\":3,\n" +
                "\t\t\t\t\t\t\t\"jdPrice\":60.0,\n" +
                "\t\t\t\t\t\t\t\"originPrice\":60.0,\n" +
                "\t\t\t\t\t\t\t\"businessType\":0,\n" +
                "\t\t\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo\",\n" +
                "\t\t\t\t\t\t\t\"serviceTypeName\":\"电话问诊\",\n" +
                "\t\t\t\t\t\t\t\"jumpUrl\":\"https://hospital-yf.healthjd.com/smk/referral/phoneinquiry?doctorId=330712419689&skuId=9975588\",\n" +
                "\t\t\t\t\t\t\t\"skuId\":9975588,\n" +
                "\t\t\t\t\t\t\t\"onSellStatus\":1\n" +
                "\t\t\t\t\t\t}\n" +
                "\t\t\t\t\t],\n" +
                "\t\t\t\t\t\"doctorHomeUrl\":\"https://hospital-yf.healthjd.com/smk/inquiry/doctordetail?doctorId=330712419689\"\n" +
                "\t\t\t\t},\n" +
                "\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO\",\n" +
                "\t\t\t\t\"feedbackInfo\":{\n" +
                "\t\t\t\t\t\"averageResponseTime\":\"2小时+\",\n" +
                "\t\t\t\t\t\"patientEvaluationRate\":\"100%\",\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.FeedbackInfoDTO\",\n" +
                "\t\t\t\t\t\"receivePatientNum\":\"284\"\n" +
                "\t\t\t\t}\n" +
                "\t\t\t}]";
        String doctorDetailDTO = "[{\"affiliationList\":[3],\"averageResponseTime\":86400.0,\"departmentId\":33,\"departmentName\":\"内科\",\"doctorGoodAt\":\"儿童难治性癫痫、各类发作性疾病如抽动障碍及注意缺陷多动障碍、智力运动发育迟缓、颅内感染性疾病、神经免疫性疾病。\",\"doctorHeadPic\":\"jfs/t1/78611/33/21501/25244/63181a63Ece5f2699/972c3eaa443f65b7.png\",\"doctorId\":330712419689,\"doctorIntro\":\"山西省儿童医院神经内科主任，主任医师硕导硕士研究生导师，医科大兼职教师，研究方向是小儿神经系统疾病\",\"doctorName\":\"杜丽君\",\"doctorPin\":\"jd_PUrhWvMTonbe\",\"doctorServiceInfoList\":[{\"businessType\":0,\"currentPrice\":100.0,\"jdPrice\":100.0,\"onSellStatus\":1,\"originPrice\":100.0,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9975542},{\"businessType\":0,\"currentPrice\":60.0,\"jdPrice\":60.0,\"onSellStatus\":1,\"originPrice\":60.0,\"sceneCode\":\"basic\",\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":9975588}],\"doctorTitleId\":1,\"doctorTitleName\":\"主任医师\",\"famous\":false,\"freeClinic\":false,\"fullRecommend\":false,\"haveDoctorTeamService\":false,\"haveFamilyService\":false,\"haveSchedules\":false,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010074950,\"hospitalName\":\"山西省儿童医院\",\"jobType\":1,\"openRx\":false,\"overload\":false,\"patientEvaluationRate\":1.0,\"practiceTime\":947865600000,\"practiceYears\":23,\"receivePatientNum\":284,\"secondDepartId\":7300074,\"secondDepartName\":\"神经内科\",\"settled\":true,\"tenantId\":\"JD1000\"}]";

        List<DoctorListItemDTO> doctorListItemDTOS = JsonUtil.parseArray(doctorListItemDtos, DoctorListItemDTO.class);
        System.out.println("doctorListItemDTOS=" + JsonUtil.toJSONString(doctorListItemDTOS));
        List<DoctorDetailsDTO> doctorDetailsDTOS = JsonUtil.parseArray(doctorDetailDTO, DoctorDetailsDTO.class);
        System.out.println("doctorDetailsDTOS+" + JsonUtil.toJSONString(doctorDetailsDTOS));

        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setTenantId("JD10100");
        doctorListSearchSuppor.setDoctorListParam(doctorListParam);

        // 医生列表基础信息 Map<医生id, 医生信息>
        Map<Long, DoctorDetailsDTO> doctorInfoDtoMap = doctorDetailsDTOS.stream().collect(Collectors.toMap(DoctorDetailsDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        for (DoctorListItemDTO doctorListItemDto : doctorListItemDTOS) {
            DoctorDetailsDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
            logger.info("DoctorListVegaServiceShow.doctorInfoDto doctorInfoDto:{}", JsonUtil.toJSONString(doctorInfoDto));

            //新集合,放置过滤后的数据
            List<DoctorServiceInfo> filterServiceInfo = new ArrayList<>();
            if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
                continue;
            }
            // 过滤基础图文服和基础图文轮次服是否同时存在,如果count==2,就是2个都存在
            List<DoctorServiceInfo> imgTextServiceFilter = doctorInfoDto.getDoctorServiceInfoList().stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());
            if (imgTextServiceFilter.size() > 1) {
                // 如果count == 2 ,就过滤出基础图文轮次服数据
                List<DoctorServiceInfo> sessionRoundService = imgTextServiceFilter.stream()
                        .filter(doctorServiceInfo -> doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 && Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(sessionRoundService)) {
                    DoctorServiceInfo doctorServiceInfo = sessionRoundService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());

                    String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "img");
                    if (StringUtils.isBlank(jumpUrl)) {
                        jumpUrl = "https://m.healthjd.com/s/preInquiry?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                    }
                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(imgTextServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = imgTextServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString());
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "img");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/preInquiry?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }
                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShow.filterServiceInfo 图文服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));


            List<DoctorServiceInfo> phoneServiceFilter = doctorInfoDto.getDoctorServiceInfoList().stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 3 && doctorServiceInfo.getBusinessType() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "customTime") || Objects.equals(doctorServiceInfo.getSceneCode(), "basic")))).collect(Collectors.toList());
            if (phoneServiceFilter.size() > 1) {
                // 获取价格最低的电话服务
                List<DoctorServiceInfo> lowPriceService = phoneServiceFilter.stream().sorted(Comparator.comparing(DoctorServiceInfo::getJdPrice)).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(lowPriceService)) {
                    DoctorServiceInfo doctorServiceInfo = lowPriceService.get(0);
                    doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"起");
                    String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "phone");
                    if (StringUtils.isBlank(jumpUrl)) {
                        jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                    }

                    doctorServiceInfo.setJumpUrl(jumpUrl);
                    filterServiceInfo.add(doctorServiceInfo);
                }
            } else if (CollectionUtil.isNotEmpty(phoneServiceFilter)) {
                DoctorServiceInfo doctorServiceInfo = phoneServiceFilter.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"起");
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "phone");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/phoneInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }

                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShow.filterServiceInfo 电话服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            //视频服务
            List<DoctorServiceInfo> videoBasicService = doctorInfoDto.getDoctorServiceInfoList().stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 2 && doctorServiceInfo.getBusinessType() == 0
                            && Objects.equals(doctorServiceInfo.getSceneCode(), "basic"))).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(videoBasicService)) {
                DoctorServiceInfo doctorServiceInfo = videoBasicService.get(0);
                doctorServiceInfo.setJdPriceDesc("￥"+doctorServiceInfo.getJdPrice().stripTrailingZeros().toPlainString()+"起");
                String jumpUrl = getUrlByTenantId(getTenantId(doctorListSearchSuppor),doctorInfoDto,doctorServiceInfo, "video");
                if (StringUtils.isBlank(jumpUrl)) {
                    jumpUrl = "https://m.healthjd.com/s/videoInquiryNew?" + "id=" + doctorListItemDto.getDoctorId() + "&sourceId=" + 1 + "&skuId=" + doctorServiceInfo.getSkuId() + "&serviceTypeId=" + doctorServiceInfo.getServiceTypeId();
                }

                doctorServiceInfo.setJumpUrl(jumpUrl);
                filterServiceInfo.add(doctorServiceInfo);
            }
            logger.info("DoctorListVegaServiceShow.filterServiceInfo 视频服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

            if (CollectionUtil.isNotEmpty(filterServiceInfo)) {
                Map<String, Object> map = new HashMap<>();
                map.put("showServiceInfo", filterServiceInfo.size() > 2 ? filterServiceInfo.subList(0, 2) : filterServiceInfo);
                logger.info("DoctorListVegaServiceShow.filterServiceInfo doctorId:{}, map:{}",doctorListItemDto.getDoctorId(), JsonUtil.toJSONString(map));

                result.put(doctorListItemDto.getDoctorId().toString(), map);
            }

        }
        logger.info("DoctorListVegaServiceShow.result result:{}", JsonUtil.toJSONString(result));
        System.out.println(JsonUtil.toJSONString(result));
    }


    /**
     * 获取租户
     * @param doctorListSearchSuppor
     * @return
     */
    private String getTenantId (DoctorListSearchSupportDTO doctorListSearchSuppor) {
        // 医生信息
        if (Objects.isNull(doctorListSearchSuppor)) {
            return null;
        }
        DoctorListParamDTO doctorListParamDTO =  doctorListSearchSuppor.getDoctorListParam();
        if (Objects.isNull(doctorListParamDTO)) {
            return null;
        }

        //租户
        String tenantId = doctorListParamDTO.getTenantId();
        if(StringUtils.isNotBlank(tenantId) && tenantId.contains(",")) {
            //公域租户支持私域医生查询
            tenantId = "JD8888";
        }
        if (StringUtils.isBlank(tenantId)) {
            //默认用公域跳转链接
            tenantId = "JD8888";
        }
        return tenantId;
    }

    private String getUrlByTenantId(String tenantId,DoctorDetailsDTO doctorInfoDto,DoctorServiceInfo doctorServiceInfo,
                                    String type) {
        String linkUrlConfig = getLinkUrlConfig();
        JSONObject jsonObject = JSONObject.parseObject(linkUrlConfig);
        JSONObject allUrl = jsonObject.getJSONObject(tenantId+"_"+env);
        if (null == allUrl) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前租户的配置，tenantId={}",tenantId);
            return null;
        }
        String url =  allUrl.getString(type);
        if (StringUtils.isBlank(url)) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前环境的配置，tenantId={}，type={}",tenantId,type);
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("skuId",doctorServiceInfo.getSkuId());
        map.put("doctorId",doctorInfoDto.getDoctorId());
        map.put("serviceTypeId",doctorServiceInfo.getServiceTypeId());
        map.put("businessType",doctorServiceInfo.getBusinessType());
        map.put("doctorPin",doctorInfoDto.getDoctorPin());
        map.put("secondDepartmentId",doctorInfoDto.getSecondDepartId());
        map.put("doctorName",doctorInfoDto.getDoctorName());

        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(map));
        url = url.replaceAll("\"", "");
        logger.info("DoctorListVegaCommon-getLinkUrl-url={}",url);
        return url;

    }

    private String getLinkUrlConfig() {
//        return "";
        /***
         * grovvy 中doctorId=\${doctorId}
         */

        return "{\n" +
                "    \"JD8888_yfb\":{\n" +
                "        \"img\":\"https://m.healthjd.com/s/preInquiry?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\",\n" +
                "        \"phone\":\"https://m.healthjd.com/s/phoneInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\",\n" +
                "        \"video\":\"https://m.healthjd.com/s/videoInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\"\n" +
                "    },\n" +
                "    \"JD1000_yfb\":{\n" +
                "        \"img\":\"https://hospital-yf.healthjd.com/smk/inquiry/im?doctorId=${doctorId}&businessType=${businessType}&serviceType=${serviceTypeId}&doctorPin=${doctorPin}&skuId=${skuId}&secondDepartmentId=${secondDepartId}&name=${doctorName}}\",\n" +
                "        \"phone\":\"https://hospital-yf.healthjd.com/smk/referral/phoneinquiry?doctorId=${doctorId}&skuId=${skuId}\",\n" +
                "        \"video\":\"https://hospital-yf.healthjd.com/smk/referral/videoinquiry?doctorId=${doctorId}&skuId=${skuId}\"\n" +
                "    },\n" +
                "    \"JD8888_production\":{\n" +
                "        \"img\":\"https://m.healthjd.com/s/preInquiry?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\",\n" +
                "        \"phone\":\"https://m.healthjd.com/s/phoneInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\",\n" +
                "        \"video\":\"https://m.healthjd.com/s/videoInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}\"\n" +
                "    },\n" +
                "    \"JD1000_production\":{\n" +
                "        \"img\":\"https://hospital.healthjd.com/smk/inquiry/im?doctorId=${doctorId}&businessType=${businessType}&serviceType=${serviceTypeId}&doctorPin=${doctorPin}&skuId=${skuId}&secondDepartmentId=${secondDepartId}&name=${doctorName}}\",\n" +
                "        \"phone\":\"https://hospital.healthjd.com/smk/referral/phoneinquiry?doctorId=${doctorId}&skuId=${skuId}\",\n" +
                "        \"video\":\"https://hospital.healthjd.com/smk/referral/videoinquiry?doctorId=${doctorId}&skuId=${skuId}\"\n" +
                "    }\n" +
                "}";

    }
}
