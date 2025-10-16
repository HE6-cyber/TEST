package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lizhenxing17
 * @Date 2022-10-25 16:04
 * @Description: 医生推荐初始化数据 - 医生详情页面退出是进行推荐数据弹窗信息
 *
 * 2023-11-15 该组件废弃不再使用
 */
@Slf4j
@Service("pageSupportDoctorRecommendInit")
@Deprecated
public class PageSupportDoctorRecommendInitServiceImpl implements PageSupportInitData {

    @Autowired
    private NethpAICenterRpc nethpAICenterRpc;

    @Autowired
    private DoctorListService doctorListService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        log.info("PageSupportDoctorRecommendInitServiceImpl->initData->pageSupportContext={}", JsonUtil.toJSONString(pageSupportContext));
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_detail_leave_doctor_id_shield_switch", true)){
            String doctorId = Objects.nonNull(paramMap.get("doctorId")) ? paramMap.get("doctorId").toString() : null;
            Boolean shieldResult = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, "doctor_detail_leave_doctor_id_shield", doctorId);
            if (shieldResult) {
                return;
            }
        }
        //此种场景可以不登陆
        String userPin = pageSupportContext.getUserPin();
        String departmentName = paramMap.get("departmentName") == null ? "该科室" : paramMap.get("departmentName").toString();
        //调用算法侧医生推荐接口
        String sceneCode = "docHomePageRetain";
        paramMap.put("useScene","docHomePageRetain");
        paramMap.put("filterFlag",1);
        paramMap.put("recommendCount", paramMap.get("recommendCount") == null ? 3 : paramMap.get("recommendCount"));
        paramMap.put("pin", StringUtils.isBlank(userPin) ? "" : userPin);
        List<DoctorRecommendRankDTO> doctorRecommendRanks = nethpAICenterRpc.doctorRecommend(sceneCode, paramMap);
        //获取到医生数据后进行查询主数据医生列表信息进行返回数据
        if(CollectionUtils.isEmpty(doctorRecommendRanks)){
            return;
        }
        List<Long> doctorIds = doctorRecommendRanks.stream().map(v -> Long.parseLong(v.getDoctorId())).collect(Collectors.toList());
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_DOCTOR_DETAIL_POP_RECOMMEND, "");
        if (StringUtils.isBlank(config)) {
            log.error("pageSupportDoctorRecommendInit -> initData:config 医患框架DUCC配置为空={}", DoctorListConfigConstants.DOCTOR_LIST_DOCTOR_DETAIL_POP_RECOMMEND);
            return;
        }
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setPin(userPin);
        doctorListSearchSuppor.getParamContext().put("serviceGroupIdList", Lists.newArrayList(1));
        List<DoctorListItemDTO> doctorListItems = doctorListService.queryDoctorListFrame(config, doctorIds, null, doctorListSearchSuppor, null);

        List<DoctorListItemDTO> doctorLists = new ArrayList<>();
        doctorListItems.forEach(doctor -> {
            try {
                if (Objects.nonNull(doctor.getGoodAtInfo()) && Objects.nonNull(doctor.getGoodAtInfo().getDoctorGoodAt())) {
                    String goodAtInfo = doctor.getGoodAtInfo().getDoctorGoodAt().replaceAll("\"", "'").replaceAll("\n", "");
                    doctor.getGoodAtInfo().setDoctorGoodAt(goodAtInfo);
                }
            } catch (Exception e) {
                log.error("pageSupportDoctorRecommendInit -> initData process goodAt error=", e);
            }
            doctorLists.add(doctor);
        });
        pageSupportContext.put(PageSupportConstant.DOCTOR_DETAIL_POP_DOCTOR_LIST, doctorLists);
        pageSupportContext.put(PageSupportConstant.DOCTOR_DETAIL_POP_DEPARTMENT_NAME, departmentName);
        pageSupportContext.put(PageSupportConstant.DOCTOR_RECOMMEND_TRACEID, doctorRecommendRanks.get(0).getTraceId());
    }
}
