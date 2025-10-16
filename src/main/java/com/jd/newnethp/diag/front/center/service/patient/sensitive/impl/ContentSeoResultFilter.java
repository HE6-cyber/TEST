package com.jd.newnethp.diag.front.center.service.patient.sensitive.impl;

import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DiagSeoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DoctorDiagSessionSeoDTO;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.SeoResultFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * ***替换为空
 *
 * @author liujiangshan1
 * @date 2022-03-11 16:00
 */
@Component
@Order
public class ContentSeoResultFilter implements SeoResultFilter {
    public static final String REPLACE_REGEX="\\*";

    /**
     * 对返回的 tdk 字段 过滤掉 * 字符串
     * @param doctorDiagSessionSeoDTO
     */
    @Override
    public void filter(DoctorDiagSessionSeoDTO doctorDiagSessionSeoDTO) {
        if(doctorDiagSessionSeoDTO == null || doctorDiagSessionSeoDTO.getDiagSeo() ==null){
            return;
        }
        DiagSeoDTO tdkData=doctorDiagSessionSeoDTO.getDiagSeo();
        String originTitle=tdkData.getTitle();
        String originKey=tdkData.getKeywords();
        String originDes=tdkData.getDescription();
        tdkData.setTitle(StringUtils.isEmpty(originTitle)?originTitle:originTitle.replaceAll(REPLACE_REGEX, FrontConstant.EMPYT_STR));
        tdkData.setDescription(StringUtils.isEmpty(originDes)?originDes:originDes.replaceAll(REPLACE_REGEX, FrontConstant.EMPYT_STR));
        tdkData.setKeywords(StringUtils.isEmpty(originKey)?originKey:originKey.replaceAll(REPLACE_REGEX, FrontConstant.EMPYT_STR));
    }
}
