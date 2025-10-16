package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import com.jd.medicine.base.common.util.JsonUtil;

import java.util.Set;

/**
 * TopThreeParam
 *
 * @author niutieliang
 * @date 2022-05-07 17:35
 */
public class TopThreeParam {
    /**
     * 医生数量
     */
    private Integer doctorCount;
    /**
     * 要求的医生职称
     */
    private Set<Integer> doctorTitleIdSet;

    public Integer getDoctorCount() {
        return doctorCount;
    }

    public void setDoctorCount(Integer doctorCount) {
        this.doctorCount = doctorCount;
    }

    public Set<Integer> getDoctorTitleIdSet() {
        return doctorTitleIdSet;
    }

    public void setDoctorTitleIdSet(Set<Integer> doctorTitleIdSet) {
        this.doctorTitleIdSet = doctorTitleIdSet;
    }

    public static void main(String[] args) {
        String param = "{\"doctorCount\":5,\"doctorTitleIdSet\":[1,2,3]}";
        TopThreeParam topThreeParam = JsonUtil.parseObject(param,TopThreeParam.class);
        System.out.println(topThreeParam.getDoctorCount());
        System.out.println(topThreeParam.getDoctorTitleIdSet().size());

    }
}
