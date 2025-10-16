package com.jd.newnethp.diag.front.center.afterdiagservice;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.hub.export.dto.WechatUserInfoDTO;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.SkipAfterDiagUrlParam;
import com.jd.newnethp.diag.front.center.export.dto.param.SkipAuthAfterDiagUrlParam;
import com.jd.newnethp.diag.front.center.export.patient.color.afterdiag.PrescriptionClinicSceneDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl.AfterPreDiagorderServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patient.DoctorPatientInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.wechat.WechatExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdDiagRelationDTO;
import org.junit.Assert;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 诊后服务单元测试
 *
 * @author liushang16
 * @description 诊后服务单元测试
 * @date 2022/9/15 9:46
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AfterDiagServiceTest {

    @InjectMocks
    private AfterPreDiagorderServiceImpl afterPreDiagorderService;

    @Mock
    private DoctorPatientInfoExportRpc doctorPatientInfoExportRpc;
    @Mock
    private WechatExportRpc wechatExportRpc;
    @Mock
    private DoctorListService doctorListService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Mock
    private DoctorPatientExportRpc doctorPatientExportRpc;
    @Mock
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @Mock
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Mock
    private ExecutorService afterDiagPoolTaskExecutor;

    /**
     * 判断0元开药门诊服务
     */
    @Test
    public void testJudgeZeroPrescriptionClinicService () {
        PowerMockito.when(doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Mockito.any())).thenReturn(this.buildDoctorInfo());
        Boolean result = afterPreDiagorderService.judgeZeroPrescriptionClinicService("彭德满", 302311985419L);
        Assert.assertTrue(result);
    }

    private DoctorBaseDTO buildDoctorInfo() {
        String ss = "{\"affiliationBelong\":3,\"affiliationSource\":3,\"averageResponseTime\":18727.9285,\"city\":\"宝鸡市\",\"cityId\":2390,\"departId\":4,\"departName\":\"皮肤性病科\",\"docGoodAt\":\"内科，儿科，中医内科\",\"docHeadPic\":\"jfs/t1/176192/6/3619/101163/607438f2E9e5e7a54/23e12c80eb7c1fc7.jpg\",\"docId\":292811779331,\"docIntro\":\"西安医学院毕业。\",\"docName\":\"测试张奇\",\"docTitle\":1,\"docTitleName\":\"主任医师\",\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":438225}],\"doctorTagDTOMap\":{1:[{\"dictionaryDesc\":\"不参与人脸识别\",\"dictionaryId\":10075,\"dictionaryType\":1}]},\"doctorType\":1,\"hospitalGrade\":3,\"hospitalId\":15010075405,\"hospitalName\":\"宝鸡市中心医院\",\"isFamous\":0,\"isFreeClinic\":1,\"isFullRecommend\":0,\"isOverload\":0,\"isTest\":1,\"jobType\":2,\"operationalOpenRxStatus\":1,\"patientEvaluationRate\":1.0,\"pin\":\"53861185-429254\",\"practiceTime\":694195200000,\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"province\":\"陕西\",\"provinceId\":27,\"receivePatientNum\":6,\"secondDepartId\":7300035,\"secondDepartName\":\"皮肤科\",\"source\":1,\"status\":1,\"tenantId\":\"JD8888\",\"visibleStatus\":1}";
        DoctorBaseDTO dto = JsonUtil.parseObject(ss, DoctorBaseDTO.class);
        return dto;
    }

    /**
     * 获取卡片场景值
     */
    @Test
    public void testGetPrescriptionClinicScene () {
        PowerMockito.when(doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Mockito.any())).thenReturn(null);
        PrescriptionClinicSceneDTO prescriptionClinicSceneDTO = afterPreDiagorderService.getPrescriptionClinicScene("彭德满", 302311985419L);
        Assert.assertNotNull(prescriptionClinicSceneDTO);
    }

    /**
     * 测试查询诊后问诊单
     */
    @Test
    public void testQueryDiagAfterOrder () {
        PowerMockito.when(doctorPatientExportRpc.queryDiagInfoList(Mockito.any())).thenReturn(new ArrayList<>());
        List<Map<String, Object>> diagAfterOrder = afterPreDiagorderService.queryDiagAfterOrder("彭德满", 302311985419L);
        Assert.assertNotNull(diagAfterOrder);
    }

    /**
     * 单元测试:中间页URL跳转
     */
    @Test
    public void skipAfterDiagUrl() {
        // mock
        PowerMockito.when(doctorPatientInfoExportRpc.queryPdDiagRelationDtoList(Mockito.any())).thenReturn(this.queryPdDiagRelationDtoList());
        PowerMockito.when(wechatExportRpc.getWXUserInfoList(Mockito.any(), Mockito.anyString())).thenReturn(this.getWXUserInfoList());
        PowerMockito.when(doctorListService.queryBaseInfoByPins(Mockito.any())).thenReturn(this.queryBaseInfoByPins());
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getStringConfig());
        PowerMockito.when(doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Mockito.any())).thenReturn(this.queryDoctorInfoByDoctorId());

        //模拟调用
        SkipAfterDiagUrlParam param = new SkipAfterDiagUrlParam();
        param.setAppId("1");
        param.setOpenId("1");
        param.setUserPin("1");
        String url = afterPreDiagorderService.skipAfterDiagUrl(param);
        System.out.println(url);
    }

    /**
     * 单元测试:小程序授权登录跳转
     */
    @Test
    public void skipAuthAfterDiagUrl() {
        // mock
        PowerMockito.when(doctorPatientExportRpc.queryDiagInfoList(Mockito.any())).thenReturn(this.queryDiagInfoList());
        PowerMockito.when(patientInfoExportServiceRpc.queryPatientInfo(Mockito.any())).thenReturn(this.queryPatientInfo());

        //模拟调用
        SkipAuthAfterDiagUrlParam param = new SkipAuthAfterDiagUrlParam();
        param.setAppId("1");
        param.setOpenId("1");
        param.setUserPin("1");
        param.setDoctorId(1L);
        String url = afterPreDiagorderService.skipAuthAfterDiagUrl(param);
        System.out.println(url);
    }

    /**
     * 单元测试:查询医生列表
     */
    @Test
    public void prescriptionClinicDoctorList() {
        // mock
        PowerMockito.when(doctorPatientInfoExportRpc.queryPdDiagRelationDtoList(Mockito.any())).thenReturn(this.queryPdDiagRelationDtoList());

        //模拟调用
        PrescriptionClinicDoctorListParam param = new PrescriptionClinicDoctorListParam();
        param.setOpenId("1");
        DiagAfterCenterInfoDTO diagAfterCenterInfoDTO = afterPreDiagorderService.prescriptionClinicDoctorList(param);
        System.out.println(diagAfterCenterInfoDTO);
    }

    /**
     * mock数据:获取患者信息
     */
    private PatientInfoDTO queryPatientInfo() {
        PatientInfoDTO patientInfoDTO = new PatientInfoDTO();
        patientInfoDTO.setPatientId(1L);
        return patientInfoDTO;
    }

    /**
     * mock数据:
     */
    private FollowUpPackageDTO getFollowUpPackageRestInfo() {
        FollowUpPackageDTO followUpPackageDTO = new FollowUpPackageDTO();
        followUpPackageDTO.setFollowUpPackageType(1);
        followUpPackageDTO.setFollowUpPackageNum(1);
        return followUpPackageDTO;
    }


    /**
     * mock数据
     */
    private List<Map<String, Object>> queryDiagInfoList() {
        List<Map<String, Object>> mapList = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        map.put("diagId", "1");
        map.put("sid", "1");
        map.put("haveRelationFlag", "1");
        map.put("patientId", "1");
        mapList.add(map);
        return mapList;
    }

    /**
     * mock数据
     */
    private DoctorBaseDTO queryDoctorInfoByDoctorId() {
        DoctorBaseDTO doctorBaseDTO = new DoctorBaseDTO();
        doctorBaseDTO.setPin("1");
        doctorBaseDTO.setDocId(1L);
        return doctorBaseDTO;
    }

    /**
     * mock数据:查询医生框架信息
     */
    private List<DoctorListItemDTO> queryDoctorListByFrame() {
        List<DoctorListItemDTO> doctorListItemDTOList = new ArrayList<>();
        DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(1L);
        //医生基础信息
        DoctorBaseInfoDTO doctorBaseInfoDTO = new DoctorBaseInfoDTO();
        doctorBaseInfoDTO.setOpenRx(Boolean.TRUE);
        doctorListItemDTO.setDoctorInfo(doctorBaseInfoDTO);
        //职业信息
        List<ProfessionInfoDTO> professionInfoDTOList = new ArrayList<>();
        ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(1);
        professionInfoDTO.setProfessionName("医生");
        professionInfoDTOList.add(professionInfoDTO);
        doctorListItemDTO.setProfessionInfoList(professionInfoDTOList);
        //组装集合
        doctorListItemDTOList.add(doctorListItemDTO);
        return doctorListItemDTOList;
    }

    /**
     * mock数据
     */
    private String getStringConfig() {
        return "";
    }

    /**
     * mock数据
     */
    private List<DoctorBaseDTO> queryBaseInfoByPins() {
        List<DoctorBaseDTO> list = new ArrayList<>();
        DoctorBaseDTO dto = new DoctorBaseDTO();
        dto.setPin("1");
        dto.setDocId(1L);
        list.add(dto);
        return list;
    }

    /**
     * mock数据
     */
    private List<WechatUserInfoDTO> getWXUserInfoList() {
        List<WechatUserInfoDTO> wechatUserInfoDTOList = new ArrayList<>();
        WechatUserInfoDTO wechatUserInfoDTO = new WechatUserInfoDTO();
        wechatUserInfoDTO.setAppId("1");
        wechatUserInfoDTOList.add(wechatUserInfoDTO);
        return wechatUserInfoDTOList;
    }

    /**
     * mock数据
     */
    private Pagination<PdDiagRelationDTO> queryPdDiagRelationDtoList() {
        Pagination<PdDiagRelationDTO> pdDiagRelationDTOPagination = new Pagination();
        List<PdDiagRelationDTO> pdDiagRelationDTOList = new ArrayList<>();
        PdDiagRelationDTO pdDiagRelationDTO = new PdDiagRelationDTO();
        pdDiagRelationDTO.setDoctorPin("1");
        pdDiagRelationDTO.setDiagId(1L);
        pdDiagRelationDTOList.add(pdDiagRelationDTO);
        pdDiagRelationDTOPagination.setData(pdDiagRelationDTOList);
        pdDiagRelationDTOPagination.setTotalCount(1);
        return pdDiagRelationDTOPagination;
    }
}
