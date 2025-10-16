package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-09-16 18:06
 */
public class IMRecommendDoctorListItem {
    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生信息
     */
    private DoctorBaseInfoDTO doctorInfo;

    /**
     * 医院信息
     */
    private HospitalInfoDTO hospitalInfo;

    /**
     * 反馈信息
     */
    private FeedbackInfoDTO feedbackInfo;

    /**
     * 医生擅长信息
     */
    private GoodAtInfoDTO goodAtInfo;

    /**
     * 医生评价疾病标签信息
     */
    private DiseaseLabelInfoDTO diseaseLabelInfo;

    /**
     * 患者大厅标签信息
     */
    @Deprecated
    private PatientHallInfoDTO patientHallInfo;

    /**
     * 医生服务信息
     */
    private DoctorServiceInfoDTO doctorServiceInfo;

    /**
     * 服务价格、优惠券和义诊信息
     */
    private PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag;

    /**
     * 医生所具备的能力（服务List）
     */
    private List<Services> serviceList;

    /**
     * 上架的最低价sku
     */
    private Long lowestSku;
    /**
     * mTest
     */
    private String mTest;

    private Long diagId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 医生pin下患者数量
     */
    private Integer patientNumber;

    /**
     * 报道状态 （
     * 1：报到未完成（已登陆）
     * 2：报到未完成（已授权）
     * 3：报到成功
     * ）
     */
    private Integer reportStatus;

    /**
     * 报道患者姓名
     */
    private String patientName;
    /**
     * 报道时间
     */
    private Date reportTime;

    /**
     * 是否有免费追问次数
     */
    private Boolean askFreeSign = Boolean.FALSE;

    /**
     * 医生按钮信息
     */
    private DoctorButtonInfoDTO doctorButtonInfoDTO;

    /**
     * 职业信息list
     */
    private List<ProfessionInfoDTO> professionInfoList;

    /**
     * 开方权
     */
    private Integer operationalOpenRxStatus;

    /**
     * 解忧树洞按钮
     */
    private TreeHoleButtonDTO treeHoleButton;

    /**
     * 医生标签
     */
    private DoctorLabelDTO doctorLabel;

    /**
     * 扩展信息
     */
    private Map<String, Object> extendInfo = new ConcurrentHashMap<String, Object>();
    /**
     * 报到状态图片url
     * 是个戳，会打在列表item的右上角
     */
    private String reportStatusPicUrl;

    private String traceId;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public DoctorBaseInfoDTO getDoctorInfo() {
        return doctorInfo;
    }

    public void setDoctorInfo(DoctorBaseInfoDTO doctorInfo) {
        this.doctorInfo = doctorInfo;
    }

    public HospitalInfoDTO getHospitalInfo() {
        return hospitalInfo;
    }

    public void setHospitalInfo(HospitalInfoDTO hospitalInfo) {
        this.hospitalInfo = hospitalInfo;
    }

    public FeedbackInfoDTO getFeedbackInfo() {
        return feedbackInfo;
    }

    public void setFeedbackInfo(FeedbackInfoDTO feedbackInfo) {
        this.feedbackInfo = feedbackInfo;
    }

    public GoodAtInfoDTO getGoodAtInfo() {
        return goodAtInfo;
    }

    public void setGoodAtInfo(GoodAtInfoDTO goodAtInfo) {
        this.goodAtInfo = goodAtInfo;
    }

    public DiseaseLabelInfoDTO getDiseaseLabelInfo() {
        return diseaseLabelInfo;
    }

    public void setDiseaseLabelInfo(DiseaseLabelInfoDTO diseaseLabelInfo) {
        this.diseaseLabelInfo = diseaseLabelInfo;
    }

    public PatientHallInfoDTO getPatientHallInfo() {
        return patientHallInfo;
    }

    public void setPatientHallInfo(PatientHallInfoDTO patientHallInfo) {
        this.patientHallInfo = patientHallInfo;
    }

    public DoctorServiceInfoDTO getDoctorServiceInfo() {
        return doctorServiceInfo;
    }

    public void setDoctorServiceInfo(DoctorServiceInfoDTO doctorServiceInfo) {
        this.doctorServiceInfo = doctorServiceInfo;
    }

    public PriceDiscountsVolunteerDiagDTO getPriceDiscountsVolunteerDiag() {
        return priceDiscountsVolunteerDiag;
    }

    public void setPriceDiscountsVolunteerDiag(PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag) {
        this.priceDiscountsVolunteerDiag = priceDiscountsVolunteerDiag;
    }

    public List<Services> getServiceList() {
        return serviceList;
    }

    public void setServiceList(List<Services> serviceList) {
        this.serviceList = serviceList;
    }

    public Long getLowestSku() {
        return lowestSku;
    }

    public void setLowestSku(Long lowestSku) {
        this.lowestSku = lowestSku;
    }

    public String getmTest() {
        return mTest;
    }

    public void setmTest(String mTest) {
        this.mTest = mTest;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getPatientNumber() {
        return patientNumber;
    }

    public void setPatientNumber(Integer patientNumber) {
        this.patientNumber = patientNumber;
    }

    public Integer getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(Integer reportStatus) {
        this.reportStatus = reportStatus;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Date getReportTime() {
        return reportTime;
    }

    public void setReportTime(Date reportTime) {
        this.reportTime = reportTime;
    }

    public Boolean getAskFreeSign() {
        return askFreeSign;
    }

    public void setAskFreeSign(Boolean askFreeSign) {
        this.askFreeSign = askFreeSign;
    }

    public DoctorButtonInfoDTO getDoctorButtonInfoDTO() {
        return doctorButtonInfoDTO;
    }

    public void setDoctorButtonInfoDTO(DoctorButtonInfoDTO doctorButtonInfoDTO) {
        this.doctorButtonInfoDTO = doctorButtonInfoDTO;
    }

    public List<ProfessionInfoDTO> getProfessionInfoList() {
        return professionInfoList;
    }

    public void setProfessionInfoList(List<ProfessionInfoDTO> professionInfoList) {
        this.professionInfoList = professionInfoList;
    }

    public Integer getOperationalOpenRxStatus() {
        return operationalOpenRxStatus;
    }

    public void setOperationalOpenRxStatus(Integer operationalOpenRxStatus) {
        this.operationalOpenRxStatus = operationalOpenRxStatus;
    }

    public TreeHoleButtonDTO getTreeHoleButton() {
        return treeHoleButton;
    }

    public void setTreeHoleButton(TreeHoleButtonDTO treeHoleButton) {
        this.treeHoleButton = treeHoleButton;
    }

    public DoctorLabelDTO getDoctorLabel() {
        return doctorLabel;
    }

    public void setDoctorLabel(DoctorLabelDTO doctorLabel) {
        this.doctorLabel = doctorLabel;
    }

    public Map<String, Object> getExtendInfo() {
        return extendInfo;
    }

    public void setExtendInfo(Map<String, Object> extendInfo) {
        this.extendInfo = extendInfo;
    }

    public String getReportStatusPicUrl() {
        return reportStatusPicUrl;
    }

    public void setReportStatusPicUrl(String reportStatusPicUrl) {
        this.reportStatusPicUrl = reportStatusPicUrl;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}
