package com.jd.newnethp.diag.front.center.service.messageframe.dto;

public class BuildMsgListForDiagCanceling {

    private Boolean isAskDoctor;
    private Boolean isSp3;
    private Boolean isAskDoctorAndIsSp3;
    private Boolean isAskDoctorOrIsSp3;

    public Boolean getAskDoctor() {
        return isAskDoctor;
    }

    public void setAskDoctor(Boolean askDoctor) {
        isAskDoctor = askDoctor;
    }

    public Boolean getSp3() {
        return isSp3;
    }

    public void setSp3(Boolean sp3) {
        isSp3 = sp3;
    }

    public Boolean getAskDoctorAndIsSp3() {
        return isAskDoctorAndIsSp3;
    }

    public void setAskDoctorAndIsSp3(Boolean askDoctorAndIsSp3) {
        isAskDoctorAndIsSp3 = askDoctorAndIsSp3;
    }

    public Boolean getAskDoctorOrIsSp3() {
        return isAskDoctorOrIsSp3;
    }

    public void setAskDoctorOrIsSp3(Boolean askDoctorOrIsSp3) {
        isAskDoctorOrIsSp3 = askDoctorOrIsSp3;
    }

}