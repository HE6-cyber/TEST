package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit


import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl.AfterPreDiagorderServiceImpl
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorRightsRpc
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.powermock.api.mockito.PowerMockito
import org.powermock.core.classloader.annotations.PowerMockIgnore
import org.powermock.modules.junit4.PowerMockRunner

import java.util.concurrent.ExecutorService

import static org.mockito.ArgumentMatchers.any

//@RunWith(MockitoJUnitRunner.class)
//@CompileStatic
@RunWith(PowerMockRunner.class)
//@PrepareForTest({ MockUtil.class})
@PowerMockIgnore("javax.management.*")
class DiagAfterScanFollowDoctorsButtonUnitImplTest {

    @Mock
    private DiagDetailInfoRpc mockDiagDetailInfoRpc
    @InjectMocks
    private AfterPreDiagorderServiceImpl mockAfterPreDiagorderService
    @Mock
    private DuccUtil mockDuccUtil
    @Mock
    private RightsPackageExportRpc mockRightsPackageExportRpc
    @Mock
    private DoctorRightsRpc mockDoctorRightsRpc
    @Mock
    private ImMessageExportRpc mockImMessageExportRpc
    @Mock
    private ExecutorService mockExecutorService
    @Mock
    private GrayscaleService mockGrayscaleService

    @InjectMocks
    private DiagAfterScanFollowDoctorsButtonUnitImpl diagAfterScanFollowDoctorsButtonUnitImplUnderTest

    private Map<String, Object> paramMap = new HashMap<>();
    private Set<String> alreadyLinkedDoctorSetTrue = new HashSet<>();
    private Set<String> alreadyLinkedDoctorSetFalse = new HashSet<>();
    private Map<Long, Integer> doctorFollowUpPackageMap = new HashMap<>();
    private Map<Long, Integer> doctorFollowUpPackageMapNotlimit = new HashMap<>();
    private Long doctorId = 111111L;
    private String doctorPin = "testdpin";
    private Long doctorId_ = 111111L;

    @Before
    public void init() {
        paramMap.put("businessSource", "askDoctor");
        paramMap.put("openId", "open123");
        paramMap.put("appId", "app123");
        paramMap.put("doctorId", 111111);
        paramMap.put("doctorPin", "testdpin");
        paramMap.put("tenantType", "JD8888");
        paramMap.put("patientId", 222222);

        alreadyLinkedDoctorSetTrue.add("testdpin");
        alreadyLinkedDoctorSetFalse.add("testdpinxxxxxx");

        doctorFollowUpPackageMap.put(111111L, 10);
        doctorFollowUpPackageMapNotlimit.put(111111L, 9999);

        mockAfterPreDiagorderService.setDuccUtil(mockDuccUtil);
        diagAfterScanFollowDoctorsButtonUnitImplUnderTest.setAfterPreDiagorderService(mockAfterPreDiagorderService);
    }

//    String skipurl = "[]";
    String skipurl = '''[{"skipType":1,"appUrl":"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fs%2FReportDoctorNew%3FbusinessSource%3D${businessSource}%26tenantType%3D${tenantType}%26appId%3D${appId}%26openId%3D${openId}%26channel%3D13%26a%3D医生列表"},{"skipType":2,"appUrl":""},{"skipType":3,"appUrl":"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FrelationId%3D${relationId}%26a%3D聊天im页"},{"skipType":4,"appUrl":""},{"skipType":5,"appUrl":""},{"skipType":6,"appUrl":"/pages/afterDiagnosis/index?doctorId=${doctorId}&businessSource=${businessSource}&openId=${openId}&appId=${appId}"},{"skipType":7,"appUrl":"https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}"},{"skipType":8,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}"},{"skipType":9,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}"},{"skipType":10,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}"},{"skipType":11,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}"},{"skipType":12,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26skipStep=serveCard"},{"skipType":13,"appUrl":"/pages/middleConsultationIsLogin/index?appId=${appId}&businessSource=${businessSource}&doctorId=${doctorId}&tenantType=${tenantType}&openId=${openId}&patientId=${patientId}&skipStep=serveCard"},{"skipType":14,"appUrl":"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FdiagId%3D${diagId}%26sceneFrom%3DafterDiagWeChat%26a%3D聊天im页"},{"skipType":15,"appUrl":"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}"},{"skipType":16,"appUrl":"https%3A%2F%2Fm.healthjd.com%2Fs%2Finquiry%2Fhistory"},{"skipType":17,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26inquiryGuideScene%3D54"},{"skipType":18,"appUrl":"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26inquiryGuideScene%3D54"}]'''
//    String skipurl = "[{\"skipType\":1,\"appUrl\":\"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fs%2FReportDoctorNew%3FbusinessSource%3D${businessSource}%26tenantType%3D${tenantType}%26appId%3D${appId}%26openId%3D${openId}%26channel%3D13%26a%3D医生列表\"},{\"skipType\":2,\"appUrl\":\"\"},{\"skipType\":3,\"appUrl\":\"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FrelationId%3D${relationId}%26a%3D聊天im页\"},{\"skipType\":4,\"appUrl\":\"\"},{\"skipType\":5,\"appUrl\":\"\"},{\"skipType\":6,\"appUrl\":\"/pages/afterDiagnosis/index?doctorId=${doctorId}&businessSource=${businessSource}&openId=${openId}&appId=${appId}\"},{\"skipType\":7,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}\"},{\"skipType\":8,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"},{\"skipType\":9,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"},{\"skipType\":10,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"},{\"skipType\":11,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"},{\"skipType\":12,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26skipStep=serveCard\"},{\"skipType\":13,\"appUrl\":\"/pages/middleConsultationIsLogin/index?appId=${appId}&businessSource=${businessSource}&doctorId=${doctorId}&tenantType=${tenantType}&openId=${openId}&patientId=${patientId}&skipStep=serveCard\"},{\"skipType\":14,\"appUrl\":\"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FdiagId%3D${diagId}%26sceneFrom%3DafterDiagWeChat%26a%3D聊天im页\"},{\"skipType\":15,\"appUrl\":\"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}\"},{\"skipType\":16,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2Fs%2Finquiry%2Fhistory\"},{\"skipType\":17,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26inquiryGuideScene%3D54\"},{\"skipType\":18,\"appUrl\":\"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26inquiryGuideScene%3D54\"}]";


    // 实验false | 有10001单 | 轮次无限------------------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'不限次咨询']
    @Test
    void testGetUnlinkJumpUrl1() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(false)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F111111%3FdoctorId%3D111111', 'tips':'不限次咨询']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetTrue, doctorFollowUpPackageMapNotlimit);
        // Verify the results
        assert expectedResult == result
    }
    // 实验false | 有10001单 | 轮次有限10次--------------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'剩余10轮次']
    @Test
    void testGetUnlinkJumpUrl2() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(false)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F111111%3FdoctorId%3D111111', 'tips':'剩余10轮次']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetTrue, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验false | 无10001单---------------------------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/107983/17/30522/6114/632c14b5E69fa5737/fa8a18bd930985b4.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=askDoctor&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl3() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(false)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=askDoctor&openId=open123&appId=app123', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/107983/17/30522/6114/632c14b5E69fa5737/fa8a18bd930985b4.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=askDoctor&openId=open123&appId=app123', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 有10001单 | 轮次无限------------------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'不限次咨询']
    @Test
    void testGetUnlinkJumpUrl4() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'不限次咨询']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetTrue, doctorFollowUpPackageMapNotlimit);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 有10001单 | 轮次有限10次--------------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'剩余10轮次']
    @Test
    void testGetUnlinkJumpUrl5() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'剩余10轮次']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetTrue, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码未提交资料 | 无10001单------------------------结果=》['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=medicalRecordAudit&openId=open123&appId=app123', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/107983/17/30522/6114/632c14b5E69fa5737/fa8a18bd930985b4.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=medicalRecordAudit&openId=open123&appId=app123', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl6() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()

        def expectedResult = ['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=medicalRecordAudit&openId=open123&appId=app123', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/107983/17/30522/6114/632c14b5E69fa5737/fa8a18bd930985b4.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/afterDiagnosis/index?doctorId=111111&businessSource=medicalRecordAudit&openId=open123&appId=app123', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料待审核 | 无10001单-------------------结果=》['buttonName':'去查看资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/105700/14/35562/24041/64c87135F8f92d082/83b3d6a66ae1276c.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl7() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
        diagRelationDTO.setDoctorAuditStatus(1)
        diagRelationDTO.setOperatorAuditStatus(1)

        def expectedResult = ['buttonName':'去查看资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/105700/14/35562/24041/64c87135F8f92d082/83b3d6a66ae1276c.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料运营审核驳回 | 无10001单--------------结果=》['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl8() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
//        diagRelationDTO.setDoctorAuditStatus(1)
        diagRelationDTO.setOperatorAuditStatus(2)

        def expectedResult = ['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料医生审核驳回 | 无10001单--------------结果=》['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl9() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
        diagRelationDTO.setDoctorAuditStatus(2)
//        diagRelationDTO.setOperatorAuditStatus(1)

        def expectedResult = ['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料运营和医生都审核驳回 | 无10001单--------结果=》['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
    @Test
    void testGetUnlinkJumpUrl10() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
        diagRelationDTO.setDoctorAuditStatus(2)
        diagRelationDTO.setOperatorAuditStatus(2)

        def expectedResult = ['buttonName':'去补充资料', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'https://jkimg10.360buyimg.com/imagetools/jfs/t1/76635/22/25243/24453/64c89511F913ef5a9/7782fffc68f32665.png', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料且报到成功 | 轮次无限 | 无10001单-------结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'不限次咨询']
    @Test
    void testGetUnlinkJumpUrl11() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
        diagRelationDTO.setDoctorAuditStatus(3)
        diagRelationDTO.setOperatorAuditStatus(1)

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'不限次咨询']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMapNotlimit);
        // Verify the results
        assert expectedResult == result
    }
    // 实验true  | 扫码已提交资料且报到成功 | 轮次有限10次 | 无10001单---结果=》['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'剩余10轮次']
    @Test
    void testGetUnlinkJumpUrl12() {
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "")).thenReturn(skipurl);
        def pageTouchstoneResult = new PageTouchstoneResult()
        pageTouchstoneResult.setGrayscaleResultBool(true)
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult)
        // Setup
        def diagRelationDTO = new DiagRelationDTO()
        diagRelationDTO.setDoctorAuditStatus(1)
        diagRelationDTO.setOperatorAuditStatus(3)

        def expectedResult = ['buttonName':'和医生沟通', 'doctorButtonUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'reportStatusPicUrl':'', 'doctorButtonDesc':'', 'doctorCardUrl':'/pages/middleConsultationIsLogin/index?appId=app123&businessSource=medicalRecordAudit&doctorId=111111&tenantType=JD8888&openId=open123&patientId=222222&skipStep=serveCard', 'tips':'剩余10轮次']
        // Run the test
        def result = diagAfterScanFollowDoctorsButtonUnitImplUnderTest.dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSetFalse, doctorFollowUpPackageMap);
        // Verify the results
        assert expectedResult == result
    }


}
