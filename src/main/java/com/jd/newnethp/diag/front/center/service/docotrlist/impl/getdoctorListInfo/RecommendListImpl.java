package com.jd.newnethp.diag.front.center.service.docotrlist.impl.getdoctorListInfo;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorRecommendExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 推荐列表
 *
 * @author pengdeman
 */
@Slf4j
@Component("recommendList")
public class RecommendListImpl implements GetDoctorListInfoService {

    @Autowired
    private DoctorRecommendExportRpc doctorRecommendExportRpc;

    @Override
    @JProfiler(jKey = "newnethpfront_component_GetDoctorListInfoService_recommendList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param) {
        log.info("GetDoctorListInfoService->RecommendListImpl->param={}", JsonUtil.toJSONString(param));
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();

        if (Objects.isNull(param.getExtendInfo()) || Objects.isNull(param.getExtendInfo().get("sceneCode"))
                || Objects.isNull(param.getExtendInfo().get("paramJson"))) {
            return doctorListInfo;
        }

        log.info("GetDoctorListInfoService->RecommendListImpl->recommend sceneCode={}, paramJson={}", param.getExtendInfo().get("sceneCode"), param.getExtendInfo().get("paramJson"));
        Map<String, Object> recommendParam = (Map<String, Object>) param.getExtendInfo().get("paramJson");
        recommendParam.put("pin", param.getPin());

        List<DoctorRecommendRankDTO> doctorRecommends = doctorRecommendExportRpc.doctorRecommend(param.getExtendInfo().get("sceneCode").toString(), recommendParam);
        if (CollectionUtil.isEmpty(doctorRecommends)) {
            return doctorListInfo;
        }

        List<Long> doctorIds = doctorRecommends.stream().filter(doctorRecommenfilter -> StringUtil.isNotEmpty(doctorRecommenfilter.getDoctorId()))
                .map(dr -> Long.valueOf(dr.getDoctorId())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorIds)) {
            return doctorListInfo;
        }

        doctorListInfo.setDoctorIds(doctorIds);

        log.info("GetDoctorListInfoService->RecommendListImpl->result={}", JsonUtil.toJSONString(doctorListInfo));
        return doctorListInfo;
    }


}
