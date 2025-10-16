package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailsDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @className: DoctorListVegaCommon
 * @description: 医生列表里通用（混合）类
 * 1；返回医生首页的地址，eg：卫材和私域跳转地址不同
 * @author: guoyi11
 * @date: 2023/5/25
 **/
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListVegaCommonTest extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(getClass());

//    @Value("${ducc-env}")
    private String env = "production";

    @Test
    public void test() {
        Binding binding = new Binding();
        Map<String, Map<String, Object>> result = new HashMap<>();

        String doctorListItemDtos = "[\n" +
                "            {\n" +
                "                \"doctorLabel\":{\n" +
                "                    \"generalLabel\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"topThreeHospitals\",\n" +
                "                            \"tagSort\":99,\n" +
                "                            \"tagType\":999,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"marketingLabel\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"不可处方\",\n" +
                "                            \"tagField\":\"notOpenRx\",\n" +
                "                            \"tagSort\":0,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/183362/25/31201/1350/63f5ea6dF92b535dc/0e0fca2a51c45339.png\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO\"\n" +
                "                },\n" +
                "                \"lowestSku\":9545687,\n" +
                "                \"priceDiscountsVolunteerDiag\":{\n" +
                "                    \"activityRemainingNum\":0,\n" +
                "                    \"serviceMinPrice\":\"￥30元起\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO\"\n" +
                "                },\n" +
                "                \"hospitalInfo\":{\n" +
                "                    \"departmentName\":\"内科\",\n" +
                "                    \"hospitalGradeId\":3,\n" +
                "                    \"hospitalId\":15010071788,\n" +
                "                    \"departmentId\":33,\n" +
                "                    \"hospitalGradeName\":\"三级甲等\",\n" +
                "                    \"secondDepartId\":7300074,\n" +
                "                    \"doctorTitleId\":2,\n" +
                "                    \"secondDepartName\":\"神经内科\",\n" +
                "                    \"hospitalName\":\"镇江市第一人民医院\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO\"\n" +
                "                },\n" +
                "                \"goodAtInfo\":{\n" +
                "                    \"doctorGoodAt\":\"帕金森病及帕金森综合征，痴呆，运动神经元病等\",\n" +
                "                    \"doctorGoodAtDesc\":\"擅长\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO\"\n" +
                "                },\n" +
                "                \"doctorId\":316912219376,\n" +
                "                \"doctorServiceInfo\":{\n" +
                "                    \"existOtherService\":0,\n" +
                "                    \"doctorServiceInfoList\":[\n" +
                "\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO\"\n" +
                "                },\n" +
                "                \"askFreeSign\":false,\n" +
                "                \"doctorInfo\":{\n" +
                "                    \"famous\":false,\n" +
                "                    \"settled\":true,\n" +
                "                    \"fullRecommend\":false,\n" +
                "                    \"doctorTitleName\":\"副主任医师\",\n" +
                "                    \"patientEvaluationRate\":1,\n" +
                "                    \"practiceTime\":\"2007-03-20 00:00:00\",\n" +
                "                    \"doctorName\":\"庄原苏\",\n" +
                "                    \"openRx\":false,\n" +
                "                    \"doctorHeadPic\":\"jfs/t1/201249/18/17516/75064/61b09842E35c6aac8/48398407ff21cdf5.jpg\",\n" +
                "                    \"firstTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"不可处方\",\n" +
                "                            \"tagField\":\"notOpenRx\",\n" +
                "                            \"tagSort\":4,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"haveSchedules\":false,\n" +
                "                    \"doctorTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"hospitalGradeId\",\n" +
                "                            \"tagSort\":0,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO\",\n" +
                "                    \"secondTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"hospitalGradeId\",\n" +
                "                            \"tagSort\":1,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "                        }\n" +
                "                    ]\n" +
                "                },\n" +
                "                \"extendInfo\":{\n" +
                "\n" +
                "                },\n" +
                "                \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO\",\n" +
                "                \"feedbackInfo\":{\n" +
                "                    \"patientEvaluationRate\":\"100%\",\n" +
                "                    \"averageResponseTime\":\"2小时\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.FeedbackInfoDTO\",\n" +
                "                    \"receivePatientNum\":\"328\"\n" +
                "                }\n" +
                "            },\n" +
                "            {\n" +
                "                \"doctorLabel\":{\n" +
                "                    \"generalLabel\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"topThreeHospitals\",\n" +
                "                            \"tagSort\":99,\n" +
                "                            \"tagType\":999,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"marketingLabel\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"不可处方\",\n" +
                "                            \"tagField\":\"notOpenRx\",\n" +
                "                            \"tagSort\":0,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/183362/25/31201/1350/63f5ea6dF92b535dc/0e0fca2a51c45339.png\"\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"tagContent\":\"名医\",\n" +
                "                            \"tagField\":\"famousDoctor\",\n" +
                "                            \"tagSort\":2,\n" +
                "                            \"tagType\":999,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/177017/32/32209/944/63f5e9ffF285748b9/465014aa5bc05f98.png\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO\"\n" +
                "                },\n" +
                "                \"lowestSku\":9694305,\n" +
                "                \"priceDiscountsVolunteerDiag\":{\n" +
                "                    \"activityRemainingNum\":0,\n" +
                "                    \"serviceMinPrice\":\"￥100元起\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO\"\n" +
                "                },\n" +
                "                \"hospitalInfo\":{\n" +
                "                    \"departmentName\":\"内科\",\n" +
                "                    \"hospitalGradeId\":3,\n" +
                "                    \"hospitalId\":15010075373,\n" +
                "                    \"departmentId\":33,\n" +
                "                    \"hospitalGradeName\":\"三级甲等\",\n" +
                "                    \"secondDepartId\":7300074,\n" +
                "                    \"doctorTitleId\":3,\n" +
                "                    \"secondDepartName\":\"神经内科\",\n" +
                "                    \"hospitalName\":\"复旦大学附属华山医院\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO\"\n" +
                "                },\n" +
                "                \"goodAtInfo\":{\n" +
                "                    \"doctorGoodAt\":\"帕金森病、特发性震颤、肌张力障碍、脑血管病、头晕头痛、中枢脱髓鞘疾病、癫痫等神经内科疾病\",\n" +
                "                    \"doctorGoodAtDesc\":\"擅长\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO\"\n" +
                "                },\n" +
                "                \"doctorId\":336012529004,\n" +
                "                \"doctorServiceInfo\":{\n" +
                "                    \"existOtherService\":0,\n" +
                "                    \"doctorServiceInfoList\":[\n" +
                "                        \"图文\"\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO\"\n" +
                "                },\n" +
                "                \"askFreeSign\":false,\n" +
                "                \"doctorInfo\":{\n" +
                "                    \"famous\":true,\n" +
                "                    \"settled\":true,\n" +
                "                    \"fullRecommend\":false,\n" +
                "                    \"practiceYears\":5,\n" +
                "                    \"doctorTitleName\":\"主治医师\",\n" +
                "                    \"patientEvaluationRate\":1,\n" +
                "                    \"practiceTime\":\"2017-08-09 00:00:00\",\n" +
                "                    \"doctorName\":\"唐一麟\",\n" +
                "                    \"openRx\":false,\n" +
                "                    \"doctorHeadPic\":\"jfs/t1/48888/5/19814/96271/62b97bafEd0823b83/2531bee774308188.jpg\",\n" +
                "                    \"firstTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"名医\",\n" +
                "                            \"tagField\":\"famousDoctor\",\n" +
                "                            \"tagSort\":1,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"tagContent\":\"不可处方\",\n" +
                "                            \"tagField\":\"notOpenRx\",\n" +
                "                            \"tagSort\":4,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"haveSchedules\":false,\n" +
                "                    \"doctorTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"hospitalGradeId\",\n" +
                "                            \"tagSort\":0,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\"\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO\",\n" +
                "                    \"secondTagList\":[\n" +
                "                        {\n" +
                "                            \"tagContent\":\"三甲\",\n" +
                "                            \"tagField\":\"hospitalGradeId\",\n" +
                "                            \"tagSort\":1,\n" +
                "                            \"tagType\":1,\n" +
                "                            \"tagUrl\":\"\",\n" +
                "                            \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO\",\n" +
                "                            \"tagBackgroundUrl\":\"http://www.baidu.com\"\n" +
                "                        }\n" +
                "                    ]\n" +
                "                },\n" +
                "                \"extendInfo\":{\n" +
                "\n" +
                "                },\n" +
                "                \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO\",\n" +
                "                \"feedbackInfo\":{\n" +
                "                    \"patientEvaluationRate\":\"100%\",\n" +
                "                    \"averageResponseTime\":\"2小时+\",\n" +
                "                    \"class\":\"com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.FeedbackInfoDTO\",\n" +
                "                    \"receivePatientNum\":\"22\"\n" +
                "                }\n" +
                "            }]";



        List<DoctorListItemDTO> doctorListItemDTOS = JsonUtil.parseArray(doctorListItemDtos, DoctorListItemDTO.class);

//        List<DoctorDetailsDTO> doctorDetailsDTOS = JsonUtil.parseArray(doctorDetailDTO, DoctorDetailsDTO.class);
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setTenantId("JD8888,JD1000");
        doctorListSearchSuppor.setDoctorListParam(doctorListParam);
        Map<String, Object> param = new HashMap<>();
//        param.put("doctorInfoMap", doctorInfoDtoMap);
        param.put("doctorItemList", doctorListItemDTOS);
        param.put("doctorListSearchSuppor", doctorListSearchSuppor);

        binding.setVariable("doctorItemList", doctorListItemDTOS);
        binding.setVariable("doctorListSearchSuppor", doctorListSearchSuppor);

        System.out.println(run(binding));
    }


    @Override
    public Object run(Binding binding) {
        logger.info("DoctorListVegaCommon script binging={}", JsonUtil.toJSONString(binding));
        // 返回数据结构 Map<医生id字符串类型，Map<属性名，属性值>>
        Map<String, Map<String, Object>> result = new HashMap<>();

        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListVegaServiceShow script doctorListItemDtos = {}", JsonUtil.toJSONString(doctorListItemDtos));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return result;
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            //url
            String url = getLinkUrl(binding,doctorListItemDto);
            if (StringUtils.isNotEmpty(url)) {
                Map<String, Object> map = new HashMap<>();
                map.put("doctorHomeUrl", url);
                logger.info("DoctorListVegaServiceShow.filterServiceInfo doctorId:{}, map:{}",doctorListItemDto.getDoctorId(), JsonUtil.toJSONString(map));

                result.put(doctorListItemDto.getDoctorId().toString(), map);
            }
        }
        logger.info("DoctorListVegaServiceShow.result result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 获取跳转url
     * @return
     */
    private String getLinkUrl( Binding binding,DoctorListItemDTO doctorListItemDto) {
        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListVegaCommon script doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }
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
        String linkUrlConfig = getLinkUrlConfig();
        logger.info("DoctorListVegaCommon-getLinkUrl linkUrlConfig={}",linkUrlConfig);
        JSONObject jsonObject = JSONObject.parseObject(linkUrlConfig);
        JSONObject allUrl = jsonObject.getJSONObject(tenantId);
        if (null == allUrl) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前租户的配置，tenantId={}",tenantId);
            return null;
        }
        String url =  allUrl.getString(env);
        if (StringUtils.isBlank(url)) {
            logger.info("DoctorListVegaCommon-getLinkUrl 没有当前环境的配置，tenantId={}，env={}",tenantId,env);
            return null;
        }
        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(doctorListItemDto));
        url = url.replaceAll("\"", "");
        logger.info("DoctorListVegaCommon-getLinkUrl-url={}",url);
        return url;
    }

    /**
     * 获取租户url配置
     * @return
     */
    private String getLinkUrlConfig() {

        return "{\n" +
                "    \"JD8888\":{\n" +
                "        \"yfb\":\"https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}\",\n" +
                "        \"production\":\"https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=${doctorId}\"\n" +
                "    },\n" +
                "    \"JD1000\":{\n" +
                "        \"yfb\":\"https://hospital-yf.healthjd.com/smk/inquiry/doctordetail?doctorId=${doctorId}\",\n" +
                "        \"production\":\"https://hospital.healthjd.com/smk/inquiry/doctordetail?doctorId=${doctorId}\"\n" +
                "    }\n" +
                "}";
    }
}
