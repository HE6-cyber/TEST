package com.jd.newnethp.diag.front.center.service.doctor.dto;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/5/18 23:01
 */
public class DoctorServiceFilterRule {
    /**
     * 互斥列表A
     */
    private List<String> coexistA;

    /**
     * 互斥列表B
     */
    private List<String> coexistB;

    public List<String> getCoexistA() {
        return coexistA;
    }

    public void setCoexistA(List<String> coexistA) {
        this.coexistA = coexistA;
    }

    public List<String> getCoexistB() {
        return coexistB;
    }

    public void setCoexistB(List<String> coexistB) {
        this.coexistB = coexistB;
    }
}
