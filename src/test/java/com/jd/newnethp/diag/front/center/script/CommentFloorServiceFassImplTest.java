package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.EvaluationDTO;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * CommentFloorServiceImpl的fass接口
 * @author chenweixu3
 * @date 2023/5/8 11:00 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class CommentFloorServiceFassImplTest extends SingletonScript {

    @Test
    public void test(){
        Map<String, Object> param = new HashMap<>();
        param.put("doctorId", 311412132771L);
        DoctorEvaluationDTO doctorEvaluationDTO = JsonUtil.parseObject("{\"count\":1924,\"defaultPositiveCount\":1849,\"diseaseLabels\":[{\"count\":1924,\"disease\":\"全部\"},{\"count\":15,\"disease\":\"感冒\"},{\"count\":6,\"disease\":\"抑郁症\"},{\"count\":5,\"disease\":\"咳嗽\"},{\"count\":3,\"disease\":\"焦虑症\"},{\"count\":3,\"disease\":\"抑郁障碍\"},{\"count\":3,\"disease\":\"抑郁\"},{\"count\":3,\"disease\":\"心脏病\"},{\"count\":2,\"disease\":\"脚癣\"},{\"count\":2,\"disease\":\"炎症\"},{\"count\":2,\"disease\":\"情感障碍\"},{\"count\":1,\"disease\":\"高血压\"},{\"count\":1,\"disease\":\"食管炎\"},{\"count\":1,\"disease\":\"阴道炎\"},{\"count\":1,\"disease\":\"胃肠功能紊乱\"},{\"count\":1,\"disease\":\"肺炎\"},{\"count\":1,\"disease\":\"股癣\"},{\"count\":1,\"disease\":\"细菌性阴道炎\"},{\"count\":1,\"disease\":\"精神异常\"},{\"count\":1,\"disease\":\"气虚\"},{\"count\":1,\"disease\":\"支气管炎\"}],\"evaluationDTOList\":[{\"auditStatus\":0,\"businessId\":22179711845703,\"businessType\":0,\"canAppeal\":true,\"compositeScore\":5.0,\"content\":\"普通电话\",\"created\":1684742697000,\"createdStr\":\"2023-05-22 16:04:57\",\"diagOrderId\":274857862498,\"diseaseDescription\":\"？心口信咯吗哦陇南楼哦咯哦lol哦咯红米哦孔明\",\"displayDesensitization\":0,\"doctorId\":311412132771,\"doctorSkuId\":9821378,\"evaluationId\":1172805841348873,\"inAdvance\":0,\"replyQualityScore\":5.0,\"replyQualityScoreDesc\":\"非常满意\",\"replySpeedScore\":5.0,\"replySpeedScoreDesc\":\"非常满意\",\"responseTime\":5,\"serviceAttitude\":5,\"serviceAttitudeScore\":5.0,\"serviceAttitudeScoreDesc\":\"非常满意\",\"serviceType\":3,\"serviceTypeName\":\"电话咨询\",\"source\":1,\"userNickName\":\"测***1\",\"userPin\":\"hyxinren211\"},{\"auditStatus\":0,\"businessId\":2218113559688125,\"businessType\":30,\"canAppeal\":true,\"compositeScore\":5.0,\"content\":\"新私人医生评价\",\"created\":1684742605000,\"createdStr\":\"2023-05-22 16:03:25\",\"diagOrderId\":271508524436,\"diseaseDescription\":\"工资制我也想日我路在新领域中冷些酒呀我路走里呀\",\"displayDesensitization\":0,\"doctorId\":311412132771,\"doctorSkuId\":100052762746,\"evaluationId\":1172805085811456,\"inAdvance\":0,\"replyQualityScore\":5.0,\"replyQualityScoreDesc\":\"非常满意\",\"replySpeedScore\":5.0,\"replySpeedScoreDesc\":\"非常满意\",\"responseTime\":5,\"serviceAttitude\":5,\"serviceAttitudeScore\":5.0,\"serviceAttitudeScoreDesc\":\"非常满意\",\"serviceType\":1,\"serviceTypeName\":\"图文咨询\",\"source\":1,\"userNickName\":\"测***1\",\"userPin\":\"hyxinren211\"},{\"auditStatus\":0,\"businessId\":22170669999679,\"businessType\":8,\"canAppeal\":true,\"compositeScore\":5.0,\"content\":\"医生非常棒，很细心。我需要展示一下这个评价。\",\"created\":1683821957000,\"createdStr\":\"2023-05-12 00:19:17\",\"diagOrderId\":269774635222,\"diseaseDescription\":\"暂无\",\"displayDesensitization\":0,\"doctorId\":311412132771,\"doctorSkuId\":9818682,\"evaluationId\":1165263137841798,\"inAdvance\":0,\"replyQualityScore\":5.0,\"replyQualityScoreDesc\":\"非常满意\",\"replySpeedScore\":5.0,\"replySpeedScoreDesc\":\"非常满意\",\"responseTime\":5,\"serviceAttitude\":5,\"serviceAttitudeScore\":5.0,\"serviceAttitudeScoreDesc\":\"非常满意\",\"serviceType\":1,\"serviceTypeName\":\"图文咨询\",\"source\":1,\"userNickName\":\"陈***n\",\"userPin\":\"jd_489bc8e5605a6\"}],\"goodReputation\":1924,\"impressionList\":[{\"impression\":\"问题得到解决\",\"impressionCount\":2},{\"impression\":\"认真负责\",\"impressionCount\":1},{\"impression\":\"解答透彻\",\"impressionCount\":1}],\"impressions\":[\"问题得到解决\",\"认真负责\",\"解答透彻\"],\"negativeComment\":0,\"positive\":1.0,\"replyQualityPositive\":0.98,\"replySpeedPositive\":0.98,\"serviceAttitudePositive\":1.0}", new TypeReference<DoctorEvaluationDTO>(){});
        param.put("doctorEvaluationDTO", doctorEvaluationDTO);
        final Binding binding = new Binding(param);
        run(binding);
        for (EvaluationDTO item : doctorEvaluationDTO.getEvaluationDTOList()) {
            System.out.println(item.getServiceTypeName());
        }
    }

    private DoctorBaseDTO queryDoctorInfoByDoctorId() {
        String s = "{\"affiliationBelong\":3,\"affiliationSource\":3,\"averageResponseTime\":108.3333,\"city\":\"东城区\",\"cityId\":2802,\"departId\":69,\"departName\":\"精神心理科\",\"docGoodAt\":\"我是测试医生，请勿下单\",\"docHeadPic\":\"jfs/t1/104901/19/31926/81091/640707bbFde991bd4/84919b28c8e71116.jpg\",\"docId\":311412132771,\"docIntro\":\"我是测试医生，请勿下单\",\"docName\":\"测试hexing31\",\"docTitle\":1,\"docTitleName\":\"主任医师\",\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":1430202}],\"doctorTagDTOMap\":{1:[{\"dictionaryDesc\":\"不参与人脸识别\",\"dictionaryId\":10075,\"dictionaryType\":1},{\"dictionaryDesc\":\"人脸识别通过\",\"dictionaryId\":10073,\"dictionaryType\":1}]},\"doctorType\":1,\"hospitalGrade\":3,\"hospitalId\":15110079629,\"hospitalName\":\"首都医科大学附属北京同仁医院\",\"isFamous\":0,\"isFreeClinic\":0,\"isFullRecommend\":0,\"isOverload\":0,\"isTest\":1,\"jobType\":1,\"operationalOpenRxStatus\":1,\"patientEvaluationRate\":1.0,\"pin\":\"jd_5a684232432cc\",\"practiceTime\":1678118400000,\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"province\":\"北京\",\"provinceId\":1,\"receivePatientNum\":3,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"source\":1,\"status\":1,\"tenantId\":\"JD8888\",\"visibleStatus\":1}";
        return JsonUtil.parseObject(s, new TypeReference<DoctorBaseDTO>(){});
    }

    private List<Map<String, Object>> queryDiagInfoListByOrderIds() {
        String s = "[\n" +
                "    {\n" +
                "        \"serviceType\":3,\n" +
                "        \"firstDepartmentCode\":69,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"platformDiagId\":22179711845703,\n" +
                "        \"patientBirthday\":740073600000,\n" +
                "        \"orderId\":274857862498,\n" +
                "        \"patientId\":12695162761937,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"secondDepartmentCode\":7300087,\n" +
                "        \"receptionFirstDepartmentName\":\"精神心理科\",\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"receptionSecondDepartmentName\":\"精神科\",\n" +
                "        \"doctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"orderTime\":1684579756000,\n" +
                "        \"businessData\":\"{\\\"wxminiSource\\\":\\\"\\\",\\\"diagEffectiveTimeEnd\\\":1,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"userExperienceQuickDiag\\\":true}\",\n" +
                "        \"secondDepartmentName\":\"精神科\",\n" +
                "        \"doctorId\":311412132771,\n" +
                "        \"receptionDoctorId\":311412132771,\n" +
                "        \"doctorPin\":\"小鱼_zouy\",\n" +
                "        \"diseaseDesc\":\"？心口信咯吗哦陇南楼哦咯哦lol哦咯红米哦孔明\",\n" +
                "        \"patientName\":\"测试邹余\",\n" +
                "        \"receptionDoctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000001\\\",\\\"businessScene\\\":68,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"gid\\\":\\\"1060003998791\\\",\\\"graySign\\\":\\\"1\\\",\\\"initialLimitTimes\\\":1440,\\\"isTrade\\\":2,\\\"mediaFlag\\\":{\\\"appointTimeChange\\\":2},\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CSZY\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9821378,\\\"realDoctorName\\\":\\\"测试zouyu11-12345678\\\",\\\"receptionPin\\\":\\\"小鱼_zouy\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":10,\\\"submitOrgId\\\":\\\"0\\\",\\\"telephoneServiceLength\\\":300}\",\n" +
                "        \"receptionDoctorPin\":\"小鱼_zouy\",\n" +
                "        \"userPin\":\"hyxinren211\",\n" +
                "        \"businessIdentification\":\"0010000000\",\n" +
                "        \"receptionHospitalName\":\"测试互联网医院0222\",\n" +
                "        \"diagType\":10030,\n" +
                "        \"firstDepartmentName\":\"精神心理科\",\n" +
                "        \"payStatus\":82\n" +
                "    },\n" +
                "    {\n" +
                "        \"serviceType\":1,\n" +
                "        \"firstDepartmentCode\":69,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"platformDiagId\":2218113559688125,\n" +
                "        \"patientBirthday\":740073600000,\n" +
                "        \"orderId\":271508524436,\n" +
                "        \"patientId\":12695162761937,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"secondDepartmentCode\":7300087,\n" +
                "        \"receptionFirstDepartmentName\":\"精神心理科\",\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"receptionSecondDepartmentName\":\"精神科\",\n" +
                "        \"doctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"orderTime\":1684738122000,\n" +
                "        \"businessData\":\"{\\\"departmentName\\\":\\\"全科\\\",\\\"patientName\\\":\\\"测试邹余\\\",\\\"diseaseQuestion\\\":\\\"工资制我也想日我路在新领域中冷些酒呀我路走里呀\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"departmentCode\\\":7300230,\\\"serviceTemplateId\\\":\\\"138542642626561\\\",\\\"triageId\\\":\\\"9Fq5O_DHYj7GSvY7HinnM\\\",\\\"submitSkuNum\\\":1,\\\"beneficialPackageId\\\":138777895370753}\",\n" +
                "        \"secondDepartmentName\":\"精神科\",\n" +
                "        \"doctorId\":311412132771,\n" +
                "        \"receptionDoctorId\":311412132771,\n" +
                "        \"doctorPin\":\"小鱼_zouy\",\n" +
                "        \"diseaseDesc\":\"工资制我也想日我路在新领域中冷些酒呀我路走里呀\",\n" +
                "        \"patientName\":\"测试邹余\",\n" +
                "        \"receptionDoctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":496,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"initialLimitTimes\\\":0,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CSZY\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"triageDepCode\\\":\\\"7300230\\\"},\\\"price\\\":1.00,\\\"productId\\\":100052762746,\\\"realDoctorName\\\":\\\"测试zouyu11-12345678\\\",\\\"receptionPin\\\":\\\"小鱼_zouy\\\",\\\"sceneCode\\\":\\\"privateDoctorNew1\\\",\\\"sid\\\":\\\"dyf2-8f425529a4f240443c35b0bf10094c84\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "        \"receptionDoctorPin\":\"小鱼_zouy\",\n" +
                "        \"userPin\":\"hyxinren211\",\n" +
                "        \"businessIdentification\":\"0010000000\",\n" +
                "        \"receptionHospitalName\":\"测试互联网医院0222\",\n" +
                "        \"diagType\":10030,\n" +
                "        \"firstDepartmentName\":\"精神心理科\",\n" +
                "        \"payStatus\":82\n" +
                "    },\n" +
                "    {\n" +
                "        \"serviceType\":1,\n" +
                "        \"firstDepartmentCode\":69,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"platformDiagId\":22170669999679,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"orderId\":269774635222,\n" +
                "        \"patientId\":1190962651995,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"secondDepartmentCode\":7300223,\n" +
                "        \"receptionFirstDepartmentName\":\"精神心理科\",\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"receptionSecondDepartmentName\":\"老年精神科\",\n" +
                "        \"doctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"orderTime\":1683795724000,\n" +
                "        \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\"}\",\n" +
                "        \"secondDepartmentName\":\"老年精神科\",\n" +
                "        \"doctorId\":311412132771,\n" +
                "        \"receptionDoctorId\":311412132771,\n" +
                "        \"doctorPin\":\"小鱼_zouy\",\n" +
                "        \"diseaseDesc\":\"暂无\",\n" +
                "        \"patientName\":\"测试唐明皇冠\",\n" +
                "        \"receptionDoctorName\":\"测试zouyu11-12345678\",\n" +
                "        \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":70,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"graySign\\\":\\\"1\\\",\\\"initialLimitTimes\\\":43200,\\\"isTrade\\\":2,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CSTMHG\\\",\\\"payTimeOut\\\":86400,\\\"persistenceType\\\":\\\"1\\\",\\\"price\\\":0.01,\\\"productId\\\":9818682,\\\"realDoctorName\\\":\\\"测试zouyu11-12345678\\\",\\\"receptionPin\\\":\\\"小鱼_zouy\\\",\\\"sceneCode\\\":\\\"family30\\\",\\\"sid\\\":\\\"dyf2-c4f48b338ee4bf38a73f7cc65d59a96e\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "        \"receptionDoctorPin\":\"小鱼_zouy\",\n" +
                "        \"userPin\":\"jd_489bc8e5605a6\",\n" +
                "        \"businessIdentification\":\"0010000000\",\n" +
                "        \"receptionHospitalName\":\"测试互联网医院0222\",\n" +
                "        \"diagType\":10008,\n" +
                "        \"firstDepartmentName\":\"精神心理科\",\n" +
                "        \"payStatus\":82\n" +
                "    }\n" +
                "]";
        return JsonUtil.parseObject(s, new TypeReference<List<Map<String, Object>>>(){});
    }

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Mock
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    public Object run(Binding binding) {
        PowerMockito.when(doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Mockito.anyLong())).thenReturn(queryDoctorInfoByDoctorId());
        PowerMockito.when(diagDetailInfoRpc.queryDiagInfoListByOrderIds(Mockito.any())).thenReturn(queryDiagInfoListByOrderIds());
        Long doctorId = (Long) binding.getVariable("doctorId");
        DoctorEvaluationDTO doctorEvaluationDTO = (DoctorEvaluationDTO) binding.getVariable("doctorEvaluationDTO");
        if (Objects.isNull(doctorId) || Objects.isNull(doctorEvaluationDTO)) {
            logger.info("CommentFloorServiceFassImpl#run -> 参数错误");
            return null;
        }

        List<EvaluationDTO> evaluationDTOList = doctorEvaluationDTO.getEvaluationDTOList();
        if (CollectionUtil.isEmpty(evaluationDTOList)) {
            return null;
        }

        Integer professionType = 1;
        DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
        if (Objects.nonNull(doctorBaseDTO) && CollectionUtil.isNotEmpty(doctorBaseDTO.getProfessionInfoList()) && Objects.nonNull(doctorBaseDTO.getProfessionInfoList().get(0))) {
            professionType = doctorBaseDTO.getProfessionInfoList().get(0).getProfessionType();
        }

        fillExtendedInformationMap(professionType, evaluationDTOList);
        return null;
    }

    private void fillExtendedInformationMap(Integer professionType, List<EvaluationDTO> evaluationDTOList) {
        Map<Long, Map<String, Object>> diagInfoListMap = getDiagInfoListMapByOrderIdList(evaluationDTOList);
        if (MapUtils.isEmpty(diagInfoListMap)) {
            return;
        }
        for (EvaluationDTO item : evaluationDTOList) {
            Map<String, Object> diagInfo = diagInfoListMap.get(item.getDiagOrderId());
            if (MapUtils.isEmpty(diagInfo)) {
                continue;
            }
            Integer diagType = (Integer) diagInfo.get("diagType");
            if (Objects.isNull(diagType)) {
                continue;
            }
            String innerBusinessDataStr = (String) diagInfo.get("innerBusinessData");
            if (StringUtil.isEmpty(innerBusinessDataStr)) {
                continue;
            }
            JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessDataStr);
            if (Objects.isNull(innerBusinessDataJson)) {
                continue;
            }
            Integer businessScene = innerBusinessDataJson.getInteger("businessScene");
            if (Objects.isNull(businessScene)) {
                continue;
            }
            // 私人医生
            if (Objects.equals(diagType, DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId())) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生" : "会员服务");
            }
            // 权益私人医生
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生" : "会员服务");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-图文问诊" : "会员服务-图文咨询");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-电话问诊" : "会员服务-电话咨询");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-视频问诊" : "会员服务-视频咨询");
            }
        }
    }

    private Map<Long, Map<String, Object>> getDiagInfoListMapByOrderIdList(List<EvaluationDTO> evaluationDTOList) {
        if (CollectionUtil.isEmpty(evaluationDTOList)) {
            return null;
        }
        List<Long> orderIdList = new ArrayList<>();
        for (EvaluationDTO item : evaluationDTOList) {
            orderIdList.add(item.getDiagOrderId());
        }
        if (CollectionUtil.isEmpty(orderIdList)) {
            return null;
        }
        List<Map<String, Object>> diagInfoList = null;
        try {
            diagInfoList = diagDetailInfoRpc.queryDiagInfoListByOrderIds(orderIdList);
        } catch (Exception e) {
            logger.error("CommentFloorServiceFassImpl#getDiagInfoListMapByOrderIdList -> has error");
        }
        if (CollectionUtil.isEmpty(diagInfoList)) {
            return null;
        }
        Map<Long, Map<String, Object>> result = new HashMap<>();
        for (Map<String, Object> item : diagInfoList) {
            result.put((Long) item.get("orderId"), item);
        }
        return result;
    }

}