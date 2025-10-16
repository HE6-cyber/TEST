package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import com.jd.cmp.soa.ugc.dto.*;

import java.util.Date;
import java.util.List;

/**
 * 疾病百科内容
 *
 * @author dupenglun
 * @date 2021-07-01 17:20
 */
public class BaikeContent {

    private Long contentId;
    private Long tenantId;
    private String contentName;
    private String aliasName;
    private String englishName;
    private String pinyinFirstLetter;
    private Integer contentType;
    private List<ContentDTO> contentRelations;
    private Integer contentStatus;
    private AuditInfoDTO auditInfo;
    private List<ContentLabelDTO> contentLabels;
    private List<DepartmentDTO> departments;
    private List<ContentParagraphDTO> contentParagraphs;
    private List<KeywordInfoDTO> keywordInfos;
    private List<BodyPartDTO> bodyParts;
    private List<DoctorInfoDTO> doctorInfos;
    private DiseaseInfoDTO diseaseInfo;
    private Date createTime;
    private Date updateTime;
    private String createUser;
    private String updateUser;
    private Integer yn;
    private StatusInfoDTO statusInfo;
    private List<ContentDiseaseDTO> contentDiseases;
    private List<ContentSymptomDTO> contentSymptoms;
    private Date submitTime;
    private Date firstSubmitTime;
    private List<ContentBusinessDTO> contentBusinesses;
    private List<ContentChannelDTO> contentChannels;
    private List<ContentAuthorDTO> authors;

    /**
     * 详情跳转URL
     */
    private String contentDetailUrl;
    private List<ContentEfficacyDTO> contentEfficacys;
    private String summary;
    private List<String> displayFields;
    private List<String> contentAliasNames;

    public Long getContentId() {
        return this.contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public Long getTenantId() {
        return this.tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public String getContentName() {
        return this.contentName;
    }

    public void setContentName(String contentName) {
        this.contentName = contentName;
    }

    public String getAliasName() {
        return this.aliasName;
    }

    public void setAliasName(String aliasName) {
        this.aliasName = aliasName;
    }

    public String getEnglishName() {
        return this.englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getPinyinFirstLetter() {
        return this.pinyinFirstLetter;
    }

    public void setPinyinFirstLetter(String pinyinFirstLetter) {
        this.pinyinFirstLetter = pinyinFirstLetter;
    }

    public Integer getContentType() {
        return this.contentType;
    }

    public void setContentType(Integer contentType) {
        this.contentType = contentType;
    }

    public List<ContentDTO> getContentRelations() {
        return this.contentRelations;
    }

    public void setContentRelations(List<ContentDTO> contentRelations) {
        this.contentRelations = contentRelations;
    }

    public Integer getContentStatus() {
        return this.contentStatus;
    }

    public void setContentStatus(Integer contentStatus) {
        this.contentStatus = contentStatus;
    }

    public AuditInfoDTO getAuditInfo() {
        return this.auditInfo;
    }

    public void setAuditInfo(AuditInfoDTO auditInfo) {
        this.auditInfo = auditInfo;
    }

    public List<ContentLabelDTO> getContentLabels() {
        return this.contentLabels;
    }

    public void setContentLabels(List<ContentLabelDTO> contentLabels) {
        this.contentLabels = contentLabels;
    }

    public List<DepartmentDTO> getDepartments() {
        return this.departments;
    }

    public void setDepartments(List<DepartmentDTO> departments) {
        this.departments = departments;
    }

    public List<ContentParagraphDTO> getContentParagraphs() {
        return this.contentParagraphs;
    }

    public void setContentParagraphs(List<ContentParagraphDTO> contentParagraphs) {
        this.contentParagraphs = contentParagraphs;
    }

    public List<KeywordInfoDTO> getKeywordInfos() {
        return this.keywordInfos;
    }

    public void setKeywordInfos(List<KeywordInfoDTO> keywordInfos) {
        this.keywordInfos = keywordInfos;
    }

    public List<BodyPartDTO> getBodyParts() {
        return this.bodyParts;
    }

    public void setBodyParts(List<BodyPartDTO> bodyParts) {
        this.bodyParts = bodyParts;
    }

    public List<DoctorInfoDTO> getDoctorInfos() {
        return this.doctorInfos;
    }

    public void setDoctorInfos(List<DoctorInfoDTO> doctorInfos) {
        this.doctorInfos = doctorInfos;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getYn() {
        return this.yn;
    }

    public void setYn(Integer yn) {
        this.yn = yn;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public DiseaseInfoDTO getDiseaseInfo() {
        return this.diseaseInfo;
    }

    public void setDiseaseInfo(DiseaseInfoDTO diseaseInfo) {
        this.diseaseInfo = diseaseInfo;
    }

    public StatusInfoDTO getStatusInfo() {
        return this.statusInfo;
    }

    public void setStatusInfo(StatusInfoDTO statusInfo) {
        this.statusInfo = statusInfo;
    }

    public List<ContentDiseaseDTO> getContentDiseases() {
        return this.contentDiseases;
    }

    public void setContentDiseases(List<ContentDiseaseDTO> contentDiseases) {
        this.contentDiseases = contentDiseases;
    }

    public List<ContentSymptomDTO> getContentSymptoms() {
        return this.contentSymptoms;
    }

    public void setContentSymptoms(List<ContentSymptomDTO> contentSymptoms) {
        this.contentSymptoms = contentSymptoms;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    public Date getFirstSubmitTime() {
        return this.firstSubmitTime;
    }

    public void setFirstSubmitTime(Date firstSubmitTime) {
        this.firstSubmitTime = firstSubmitTime;
    }

    public List<ContentBusinessDTO> getContentBusinesses() {
        return this.contentBusinesses;
    }

    public void setContentBusinesses(List<ContentBusinessDTO> contentBusinesses) {
        this.contentBusinesses = contentBusinesses;
    }

    public List<ContentChannelDTO> getContentChannels() {
        return this.contentChannels;
    }

    public void setContentChannels(List<ContentChannelDTO> contentChannels) {
        this.contentChannels = contentChannels;
    }

    public List<ContentAuthorDTO> getAuthors() {
        return this.authors;
    }

    public void setAuthors(List<ContentAuthorDTO> authors) {
        this.authors = authors;
    }

    public String getContentDetailUrl() {
        return contentDetailUrl;
    }

    public void setContentDetailUrl(String contentDetailUrl) {
        this.contentDetailUrl = contentDetailUrl;
    }

    public List<ContentEfficacyDTO> getContentEfficacys() {
        return contentEfficacys;
    }

    public void setContentEfficacys(List<ContentEfficacyDTO> contentEfficacys) {
        this.contentEfficacys = contentEfficacys;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getDisplayFields() {
        return displayFields;
    }

    public void setDisplayFields(List<String> displayFields) {
        this.displayFields = displayFields;
    }

    public List<String> getContentAliasNames() {
        return contentAliasNames;
    }

    public void setContentAliasNames(List<String> contentAliasNames) {
        this.contentAliasNames = contentAliasNames;
    }
}
