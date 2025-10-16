package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;

import java.util.List;
import java.util.Map;

/**
 * 提单卡片上下文
 *
 * @author pengdeman
 */
public class SubmitOrderCardContext {

    /**
     * 用户pin和provider查询新用户权益
     */
    private UserBeneficialDetailDTO userBeneficialDetail;

    /**
     * plus用户权益集合
     */
    private UserBeneficialDTO plusUserBeneficial;

    /**
     * 家庭服务卡权益
     */
    private FamilyServiceCardBeneficialDTO familyServiceCardBeneficial;

    /**
     * 科室派单能力
     */
    private boolean departmentCapability;

    /**
     * 是否可以弹窗提醒
     */
    private boolean canPopWin;

    /**
     * 是否为plus
     */
    private boolean plusYn;

    /**
     * 是否有权益
     */
    private boolean haveRights;

    /**
     * 权益编号
     */
    private Integer beneficialProvider;

    /**
     * 用户 Pin
     */
    private String userPin;
    /**
     * 提单 sku
     */
    private Long skuId;

    private boolean skuIsUsable;

    /**
     * 上下文参数
     */
    private Map<String,Object> contextParam;

    /**
     * 复诊权益码
     */
    private List<String> occupyCodeS;

    /**
     * doctorService 医生服务相关
     */
    private DoctorService doctorService;

    /**
     * adviceAssociate 配置信息
     */
    private AdviceAssociate adviceAssociate;
    /**
     * 通过SKUID查的医生信息
     */
    private DoctorDiagDTO doctorDiagDTO;


    public Map<String, Object> getContextParam() {
        return contextParam;
    }

    public void setContextParam(Map<String, Object> contextParam) {
        this.contextParam = contextParam;
    }

    public UserBeneficialDetailDTO getUserBeneficialDetail() {
        return userBeneficialDetail;
    }

    public void setUserBeneficialDetail(UserBeneficialDetailDTO userBeneficialDetail) {
        this.userBeneficialDetail = userBeneficialDetail;
    }

    public UserBeneficialDTO getPlusUserBeneficial() {
        return plusUserBeneficial;
    }

    public void setPlusUserBeneficial(UserBeneficialDTO plusUserBeneficial) {
        this.plusUserBeneficial = plusUserBeneficial;
    }

    public FamilyServiceCardBeneficialDTO getFamilyServiceCardBeneficial() {
        return familyServiceCardBeneficial;
    }

    public void setFamilyServiceCardBeneficial(FamilyServiceCardBeneficialDTO familyServiceCardBeneficial) {
        this.familyServiceCardBeneficial = familyServiceCardBeneficial;
    }

    public boolean getDepartmentCapability() {
        return departmentCapability;
    }

    public void setDepartmentCapability(boolean departmentCapability) {
        this.departmentCapability = departmentCapability;
    }

    public boolean getCanPopWin() {
        return canPopWin;
    }

    public void setCanPopWin(boolean canPopWin) {
        this.canPopWin = canPopWin;
    }

    public boolean getPlusYn() {
        return plusYn;
    }

    public void setPlusYn(boolean plusYn) {
        this.plusYn = plusYn;
    }

    public boolean getHaveRights() {
        return haveRights;
    }

    public void setHaveRights(boolean haveRights) {
        this.haveRights = haveRights;
    }

    public Integer getBeneficialProvider() {
        return beneficialProvider;
    }

    public void setBeneficialProvider(Integer beneficialProvider) {
        this.beneficialProvider = beneficialProvider;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public boolean getSkuIsUsable() {
        return skuIsUsable;
    }

    public void setSkuIsUsable(boolean skuIsUsable) {
        this.skuIsUsable = skuIsUsable;
    }

    public List<String> getOccupyCodeS() {
        return occupyCodeS;
    }

    public void setOccupyCodeS(List<String> occupyCodeS) {
        this.occupyCodeS = occupyCodeS;
    }

    /**
     *
     * @param key
     * @param object
     * @throws BusinessException
     */
    public void put(String key, Object object) throws BusinessException {
        if(object == null){
            return;
        }
        contextParam.put(key, object);
    }

    public DoctorService getDoctorService() {
        return doctorService;
    }

    public void setDoctorService(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    public AdviceAssociate getAdviceAssociate() {
        return adviceAssociate;
    }

    public void setAdviceAssociate(AdviceAssociate adviceAssociate) {
        this.adviceAssociate = adviceAssociate;
    }

    public DoctorDiagDTO getDoctorDiagDTO() {
        return doctorDiagDTO;
    }

    public void setDoctorDiagDTO(DoctorDiagDTO doctorDiagDTO) {
        this.doctorDiagDTO = doctorDiagDTO;
    }
}
