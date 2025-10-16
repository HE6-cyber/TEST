package com.jd.newnethp.diag.front.center.service.messageframe.dto;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.contact.PatientContactInfoDTO;
import java.util.List;

/**
 * @ClassName PatientInfoDTO
 * @Description 患者信息扩展
 * @Author chaijin12
 * @Date 2023/5/26
 **/
public class PatientInfoExpendDTO extends IntHosPatientInfoDTO {

    /**
     * 患者紧急联系人
     */
    private List<PatientContactInfoDTO> PatientContactInfos;
    /**
     * 信息是否补充完成：
     * 患者 姓名、性别、生日、手机号
     * 紧急联系人 至少有一个。
     */
    private Boolean infoComplete;

    public PatientInfoExpendDTO(IntHosPatientInfoDTO intHosPatientInfoDTO){
        setId(intHosPatientInfoDTO.getId());
        setPatientName(intHosPatientInfoDTO.getPatientName());
        setSex(intHosPatientInfoDTO.getSex());
        setPhone(intHosPatientInfoDTO.getPhone());
        setUserPin(intHosPatientInfoDTO.getUserPin());
        setBirthday(intHosPatientInfoDTO.getBirthday());
        setStatus(intHosPatientInfoDTO.getStatus());
        setCreated(intHosPatientInfoDTO.getCreated());
        setModified(intHosPatientInfoDTO.getModified());
        setRelation(intHosPatientInfoDTO.getRelation());
        setHeight(intHosPatientInfoDTO.getHeight());
        setWeight(intHosPatientInfoDTO.getWeight());
        setAllergySku(intHosPatientInfoDTO.getAllergySku());
        setAllergySkuOther(intHosPatientInfoDTO.getAllergySkuOther());
        setAllergyFood(intHosPatientInfoDTO.getAllergyFood());
        setAllergyFoodOther(intHosPatientInfoDTO.getAllergyFoodOther());
        setFamilyIllHistory(intHosPatientInfoDTO.getFamilyIllHistory());
        setFamilyIllHistoryOther(intHosPatientInfoDTO.getFamilyIllHistoryOther());
        setOwnIllHistory(intHosPatientInfoDTO.getOwnIllHistory());
        setOwnIllHistoryOther(intHosPatientInfoDTO.getOwnIllHistoryOther());
        setHabit(intHosPatientInfoDTO.getHabit());
        setHabitOther(intHosPatientInfoDTO.getHabitOther());
        setAge(intHosPatientInfoDTO.getAge());
        setChannel(intHosPatientInfoDTO.getChannel());
        setOutsideId(intHosPatientInfoDTO.getOutsideId());
        setMaskPhone(intHosPatientInfoDTO.getMaskPhone());
        setAllergySkuContent(intHosPatientInfoDTO.getAllergySkuContent());
        setAllergyFoodContent(intHosPatientInfoDTO.getAllergyFoodContent());
        setFamilyIllHistoryContent(intHosPatientInfoDTO.getFamilyIllHistoryContent());
        setOwnIllHistoryContent(intHosPatientInfoDTO.getOwnIllHistoryContent());
        setHabitContent(intHosPatientInfoDTO.getHabitContent());
        setOrderAge(intHosPatientInfoDTO.getOrderAge());
        setSource(intHosPatientInfoDTO.getSource());
        setPatientId(intHosPatientInfoDTO.getPatientId());
        setIdCardNum(intHosPatientInfoDTO.getIdCardNum());
        setIdCardType(intHosPatientInfoDTO.getIdCardType());
        setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        setAllergyContact(intHosPatientInfoDTO.getAllergyContact());
        setAllergyContactOther(intHosPatientInfoDTO.getAllergyContactOther());
        setSurgeryHistory(intHosPatientInfoDTO.getSurgeryHistory());
        setSurgeryHistoryOther(intHosPatientInfoDTO.getSurgeryHistoryOther());
        setSmokeHabit(intHosPatientInfoDTO.getSmokeHabit());
        setDrinkingHabit(intHosPatientInfoDTO.getDrinkingHabit());
        setDisability(intHosPatientInfoDTO.getDisability());
        setDisabilityOther(intHosPatientInfoDTO.getDisabilityOther());
        setAllergyContact(intHosPatientInfoDTO.getAllergyContactContent());
        setSurgeryHistoryContent(intHosPatientInfoDTO.getSurgeryHistoryContent());
        setSmokeHabitContent(intHosPatientInfoDTO.getSmokeHabitContent());
        setDrinkingHabitContent(intHosPatientInfoDTO.getDrinkingHabitContent());
        setDisabilityContent(intHosPatientInfoDTO.getDisabilityContent());
        setBloodTransfusionTherapy(intHosPatientInfoDTO.getBloodTransfusionTherapy());
        setBloodGroup(intHosPatientInfoDTO.getBloodGroup());
        setMarried(intHosPatientInfoDTO.getMarried());
        setVenderId(intHosPatientInfoDTO.getVenderId());
        setHospitalId(intHosPatientInfoDTO.getHospitalId());
        setSocialSecurityNum(intHosPatientInfoDTO.getSocialSecurityNum());
        setBankCardNum(intHosPatientInfoDTO.getBankCardNum());
        setAuthNo(intHosPatientInfoDTO.getAuthNo());
        setVerifyType(intHosPatientInfoDTO.getVerifyType());
        setDefaultFlag(intHosPatientInfoDTO.getDefaultFlag());
        setNationCode(intHosPatientInfoDTO.getNationCode());
        setPhoneCountryCode(intHosPatientInfoDTO.getPhoneCountryCode());
        setVerified(intHosPatientInfoDTO.getVerified());
        setRelationDetail(intHosPatientInfoDTO.getRelationDetail());
    }

    public PatientInfoExpendDTO(){
    }


    public List<PatientContactInfoDTO> getPatientContactInfos() {
        return PatientContactInfos;
    }

    public void setPatientContactInfos(List<PatientContactInfoDTO> patientContactInfos) {
        PatientContactInfos = patientContactInfos;
    }


    public Boolean getInfoComplete() {
        return infoComplete;
    }

    public void setInfoComplete(Boolean infoComplete) {
        this.infoComplete = infoComplete;
    }
}
