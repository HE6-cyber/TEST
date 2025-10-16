package com.jd.newnethp.diag.front.center.doctorlist;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.DiscountCouponServiceUnitImpl;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/30 21:15
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DiscountCouponServiceUnitImplTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private NethpCouponExport nethpCouponExport;

    @InjectMocks
    private DiscountCouponServiceUnitImpl discountCouponServiceUnitImpl;
    @Test
    public void componentExecute(){
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(true);
        PowerMockito.when(duccUtil.hasUccConfigByValue(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(true);
        PowerMockito.when(nethpCouponExport.queryCouponsBySkus(Mockito.any())).thenReturn(this.couponResult());
        discountCouponServiceUnitImpl.componentExecute(getDoctorInfoDtoMap(),getDoctorListSearchSupportDTO(),getDoctorListItemDtos());
    }

    private static Result<List<CouponDoctorPinVO>> couponResult(){
        String aa = "{\"code\":\"0000\",\"data\":[{}],\"msg\":\"OK\",\"success\":true}";
        Result<List<CouponDoctorPinVO>> couponResult = JsonUtil.parseObject(aa, new TypeReference<Result<List<CouponDoctorPinVO>>>() {});
        return couponResult;
    }


    private Map<Long, DoctorDetailInfoDTO> getDoctorInfoDtoMap(){
        String aa = "{338612576971:{\"affiliationList\":[3],\"averageResponseTime\":5727.83,\"city\":\"湘潭市\",\"cityId\":1495,\"departmentId\":11,\"departmentName\":\"骨科\",\"doctorGoodAt\":\"特殊医生，请勿下单。\",\"doctorHeadPic\":\"jfs/t1/178220/14/27015/146791/62cfc54fE2afb5b2d/70845e5ab6b0bc77.jpg\",\"doctorId\":338612576971,\"doctorIntro\":\"中国医学科学院北京协和医院\",\"doctorName\":\"王玫\",\"doctorPin\":\"151605483-821824\",\"doctorServiceInfoList\":[{\"businessType\":22,\"currentPrice\":1000.0,\"jdPrice\":1000.0,\"onSellStatus\":1,\"originPrice\":1000.0,\"sceneCode\":\"basic\",\"serviceTypeId\":2,\"serviceTypeName\":\"视频问诊\",\"skuId\":100042628041},{\"businessType\":0,\"currentPrice\":0.0,\"jdPrice\":0.0,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9733029},{\"businessType\":19,\"currentPrice\":0.0,\"jdPrice\":-1,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100060149742},{\"businessType\":0,\"currentPrice\":0.0,\"jdPrice\":0.0,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":100050330252}],\"doctorTagList\":[{\"dictionaryDesc\":\"名医\",\"dictionaryId\":10060,\"dictionaryType\":6}],\"doctorTagSearchDTOMap\":{6:[{\"$ref\":\"$.338612576971.doctorTagList[0]\"}]},\"doctorTitleId\":3,\"doctorTitleName\":\"主治医师\",\"famous\":true,\"freeClinic\":false,\"fullRecommend\":false,\"haveDoctorTeamService\":false,\"haveFamilyService\":false,\"haveSchedules\":false,\"hospitalGrade\":4,\"hospitalGradeDesc\":\"三级其他\",\"hospitalGradeId\":4,\"hospitalGradeName\":\"三级其他\",\"hospitalId\":15210138803,\"hospitalName\":\"湘潭湘仁医院\",\"jobType\":1,\"onlineStatus\":0,\"openRx\":true,\"operationalOpenRxStatus\":1,\"overload\":false,\"patientEvaluationRate\":1.0,\"practiceTime\":1436025600000,\"province\":\"湖南\",\"provinceId\":18,\"receivePatientNum\":252,\"secondDepartId\":7300227,\"secondDepartName\":\"骨科\",\"settled\":true,\"status\":1,\"tenantId\":\"JD1000\"}}";
        Map<Long, DoctorDetailInfoDTO> npsQuestionnaireParam = JsonUtil.parseObject(aa, new TypeReference<Map<Long, DoctorDetailInfoDTO>>() {});
        return npsQuestionnaireParam;
    }
    private DoctorListSearchSupportDTO getDoctorListSearchSupportDTO(){
        String aa = "{\"channel\":3,\"doctorListConfig\":{\"doctorLabel\":{\"marketingLabelSize\":3},\"doctorServiceInfo\":{\"doctorServiceInfoConfig\":{\"1-0\":{\"sort\":1,\"serviceName\":\"图文\"},\"2-0\":{\"sort\":3,\"serviceName\":\"视频\"},\"3-0\":{\"sort\":2,\"serviceName\":\"电话\"}}},\"floorShow\":[\"floor1\",\"floor2\",\"feedbackInfo\",\"floor4\",\"diseaseLabels\",\"doctorServiceInfo\",\"floor7\",\"doctorListTag\",\"doctorLabel\",\"DoctorListVegaServiceShowNew\",\"DoctorListVegaCommonNew\"],\"diseaseLabels\":{\"dontShowDoctorId\":[],\"diseaseLabelsSize\":3,\"numberUnit\":\"例\"},\"floor4\":{\"doctorGoodAtDesc\":\"擅长\"},\"doctorListTag\":{\"firstTags\":[{\"tagContent\":\"名医\",\"tagField\":\"famousDoctor\",\"tagSort\":1,\"tagType\":1,\"tagUrl\":\"\",\"tagBackgroundUrl\":\"\"},{\"tagContent\":\"可处方\",\"tagField\":\"openRx\",\"tagSort\":4,\"tagType\":1,\"tagUrl\":\"\",\"tagBackgroundUrl\":\"\"},{\"tagContent\":\"不可处方\",\"tagField\":\"notOpenRx\",\"tagSort\":4,\"tagType\":1,\"tagUrl\":\"\",\"tagBackgroundUrl\":\"\"}],\"exclueHospital\":[\"15210153608\",\"16212022438\",\"16412385289\"],\"secondTags\":[{\"tagContent\":\"三甲\",\"tagField\":\"hospitalGradeId\",\"tagSort\":1,\"tagType\":1,\"tagUrl\":\"\",\"tagBackgroundUrl\":\"\"},{\"tagContent\":\"本地\",\"tagField\":\"localDoctor\",\"tagSort\":2,\"tagType\":1,\"tagUrl\":\"\",\"tagBackgroundUrl\":\"\"}]}},\"doctorModuleList\":[\"floor1\",\"floor2\",\"feedbackInfo\",\"floor4\",\"diseaseLabels\",\"doctorServiceInfo\",\"floor7\",\"doctorListTag\",\"doctorLabel\",\"DoctorListVegaServiceShowNew\",\"DoctorListVegaCommonNew\"],\"logId\":\"0b74f7a9lkpfwnbz-5594\",\"paramContext\":{\"userLng\":116.5539446,\"doctorDetailsDTOS\":[{\"affiliationList\":[3],\"averageResponseTime\":5727.83,\"city\":\"湘潭市\",\"cityId\":1495,\"departmentId\":11,\"departmentName\":\"骨科\",\"doctorGoodAt\":\"特殊医生，请勿下单。\",\"doctorHeadPic\":\"jfs/t1/178220/14/27015/146791/62cfc54fE2afb5b2d/70845e5ab6b0bc77.jpg\",\"doctorId\":338612576971,\"doctorIntro\":\"中国医学科学院北京协和医院\",\"doctorName\":\"王玫\",\"doctorPin\":\"151605483-821824\",\"doctorServiceInfoList\":[{\"businessType\":22,\"currentPrice\":1000.0,\"jdPrice\":1000.0,\"onSellStatus\":1,\"originPrice\":1000.0,\"sceneCode\":\"basic\",\"serviceTypeId\":2,\"serviceTypeName\":\"视频问诊\",\"skuId\":100042628041},{\"businessType\":0,\"currentPrice\":0.0,\"jdPrice\":0.0,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9733029},{\"businessType\":19,\"currentPrice\":0.0,\"jdPrice\":-1,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100060149742},{\"businessType\":0,\"currentPrice\":0.0,\"jdPrice\":0.0,\"onSellStatus\":1,\"originPrice\":0.0,\"sceneCode\":\"basic\",\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":100050330252}],\"doctorTagList\":[{\"dictionaryDesc\":\"名医\",\"dictionaryId\":10060,\"dictionaryType\":6}],\"doctorTagSearchDTOMap\":{6:[{\"$ref\":\"$.paramContext.doctorDetailsDTOS[0].doctorTagList[0]\"}]},\"doctorTitleId\":3,\"doctorTitleName\":\"主治医师\",\"famous\":true,\"freeClinic\":false,\"fullRecommend\":false,\"haveDoctorTeamService\":false,\"haveFamilyService\":false,\"haveSchedules\":false,\"hospitalGrade\":4,\"hospitalGradeDesc\":\"三级其他\",\"hospitalGradeId\":4,\"hospitalGradeName\":\"三级其他\",\"hospitalId\":15210138803,\"hospitalName\":\"湘潭湘仁医院\",\"jobType\":1,\"onlineStatus\":0,\"openRx\":true,\"operationalOpenRxStatus\":1,\"overload\":false,\"patientEvaluationRate\":1.0,\"practiceTime\":1436025600000,\"province\":\"湖南\",\"provinceId\":18,\"receivePatientNum\":252,\"secondDepartId\":7300227,\"secondDepartName\":\"骨科\",\"settled\":true,\"status\":1,\"tenantId\":\"JD1000\"}],\"userLat\":39.784048},\"pin\":\"jd_73f6fd864f19d\",\"queryDoctorListParam\":{\"channel\":3,\"doctorServiceTypeIds\":[19],\"isSettled\":0,\"lat\":39.784048,\"lng\":116.5539446,\"logId\":\"e509f15c-9dc8-4256-a98d-714e3e761590\",\"openRx\":false,\"pageIndex\":1,\"pageSize\":16,\"pvId\":\"2b9f44a8-10b7-4608-926a-6111951f92ca\",\"querySentence\":\"\",\"sceneCode\":\"weiCaiSearch\",\"sortItem\":1,\"tenantId\":\"JD1000\",\"tenantIds\":[\"JD1000\"],\"userPin\":\"jd_73f6fd864f19d\",\"uuid\":\"98075014.1689230957640117044245.1689230957.1690265473.1690272611.34\"}}";
        DoctorListSearchSupportDTO doctorListSearchSupportDTO = JsonUtil.parseObject(aa, new TypeReference<DoctorListSearchSupportDTO>() {});
        return doctorListSearchSupportDTO;
    }

    private List<DoctorListItemDTO>  getDoctorListItemDtos(){
        String aa = "[\n" +
                "    {\n" +
                "        \"askFreeSign\":false,\n" +
                "        \"doctorId\":338612576971,\n" +
                "        \"doctorInfo\":{\n" +
                "            \"departmentName\":\"骨科\",\n" +
                "            \"doctorHeadPic\":\"jfs/t1/178220/14/27015/146791/62cfc54fE2afb5b2d/70845e5ab6b0bc77.jpg\",\n" +
                "            \"doctorId\":338612576971,\n" +
                "            \"doctorName\":\"王玫\",\n" +
                "            \"doctorTagList\":[\n" +
                "                {\n" +
                "                    \"tagContent\":\"可开方\",\n" +
                "                    \"tagField\":\"openRx\",\n" +
                "                    \"tagSort\":0,\n" +
                "                    \"tagType\":1\n" +
                "                }\n" +
                "            ],\n" +
                "            \"doctorTitleId\":3,\n" +
                "            \"doctorTitleName\":\"主治医师\",\n" +
                "            \"famous\":true,\n" +
                "            \"fullRecommend\":false,\n" +
                "            \"haveSchedules\":false,\n" +
                "            \"openRx\":true,\n" +
                "            \"patientEvaluationRate\":1,\n" +
                "            \"personalProfile\":\"中国医学科学院北京协和医院\",\n" +
                "            \"practiceTime\":1436025600000,\n" +
                "            \"secondDepartId\":7300227,\n" +
                "            \"secondDepartName\":\"骨科\",\n" +
                "            \"settled\":true,\n" +
                "            \"tenantId\":\"JD1000\"\n" +
                "        },\n" +
                "        \"doctorServiceInfo\":{\n" +
                "            \"doctorServiceInfoList\":[\n" +
                "                \"图文\",\n" +
                "                \"电话\"\n" +
                "            ],\n" +
                "            \"existOtherService\":0\n" +
                "        },\n" +
                "        \"extendInfo\":{\n" +
                "\n" +
                "        },\n" +
                "        \"feedbackInfo\":{\n" +
                "            \"averageResponseTime\":\"2小时\",\n" +
                "            \"averageResponseTimeDTO\":{\n" +
                "                \"averageResponseTime\":\"2\",\n" +
                "                \"prefixText\":\"平均等待\",\n" +
                "                \"suffixText\":\"内\",\n" +
                "                \"timeUnit\":\"小时\"\n" +
                "            },\n" +
                "            \"patientEvaluationRate\":\"100%\",\n" +
                "            \"receivePatientNum\":\"252\"\n" +
                "        },\n" +
                "        \"goodAtInfo\":{\n" +
                "            \"doctorGoodAt\":\"特殊医生，请勿下单。\",\n" +
                "            \"doctorGoodAtDesc\":\"擅长\"\n" +
                "        },\n" +
                "        \"hospitalInfo\":{\n" +
                "            \"departmentId\":11,\n" +
                "            \"departmentName\":\"骨科\",\n" +
                "            \"doctorTitleId\":3,\n" +
                "            \"hospitalGradeId\":4,\n" +
                "            \"hospitalGradeName\":\"三级其他\",\n" +
                "            \"hospitalId\":15210138803,\n" +
                "            \"hospitalName\":\"湘潭湘仁医院\",\n" +
                "            \"secondDepartId\":7300227,\n" +
                "            \"secondDepartName\":\"骨科\"\n" +
                "        },\n" +
                "        \"lowestSku\":100060149742,\n" +
                "        \"operationalOpenRxStatus\":1,\n" +
                "        \"priceDiscountsVolunteerDiag\":{\n" +
                "            \"activityRemainingNum\":0,\n" +
                "            \"serviceMinPrice\":\"￥0元起\"\n" +
                "        }\n" +
                "    }\n" +
                "]";
        List<DoctorListItemDTO> doctorListSearchSupportDTO = JsonUtil.parseObject(aa, new TypeReference<List<DoctorListItemDTO>>() {});
        return doctorListSearchSupportDTO;
    }
}
