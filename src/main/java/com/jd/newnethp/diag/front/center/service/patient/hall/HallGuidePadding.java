package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;

import java.util.List;

/**
 * 卡片填充接口
 *
 * @author liujiangshan1
 * @date 2022-05-26 14:49
 */
public interface HallGuidePadding {

    List<String> padding(PatientHallBO.CardBO cardBO);

}
