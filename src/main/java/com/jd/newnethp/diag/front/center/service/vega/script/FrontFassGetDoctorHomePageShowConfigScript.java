package com.jd.newnethp.diag.front.center.service.vega.script;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;

import javax.annotation.Resource;
import java.util.*;

/**
 * 获取医生主页显示的内容，医生主页首先获取显示内容，用于控制页面上展示哪些东西，然后再调用其他接口获取数据
 *
 * ⚠️这个脚本不要增加RPC调用，影响医生主页整体性能，需要的参数通过前置页面获取传入到该脚本！！！
 *
 * @author zhangyafeng1
 * @date 2024-02-28 16:13
 */
public class FrontFassGetDoctorHomePageShowConfigScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetDoctorHomePageShowConfigScript.class);

    @Resource
    private BusinessSourceService businessSourceService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    /**
     * 查询用户权益
     */
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetDoctorHomePageShowConfigScript.run={}", JsonUtil.toJSONString(binding));
        // 获取业务来源标志
        String businessSource = (String) binding.getVariable("businessSource");
        // 获取医生id
        Long doctorId = (Long) binding.getVariable("doctorId");
        NethpDoctorCombinedDTO doctorDto = new NethpDoctorCombinedDTO();
        if (doctorId != null){
            DoctorBatchClientParam param = new DoctorBatchClientParam();
            param.setDoctorIdSet(Collections.singleton(doctorId));
            param.setTenantId(FrontConstant.JD_TENANT_TYPE);
            List<NethpDoctorCombinedDTO> dto = doctorSearchRpc.queryDoctorListFromCache(param);
            doctorDto = (CollectionUtil.isNotEmpty(dto) && Objects.nonNull(dto.get(0))) ? dto.get(0) : doctorDto;
        }
        String doctorHomeShowConfigType = null;
        if (Objects.nonNull(businessSource)) {
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(businessSource);
            Map<String, Object> mapping = businessSourceService.queryBusinessSourceMappingInfo(param);
            if (MapUtils.isNotEmpty(mapping) && Objects.nonNull(mapping.get("doctorHomeShowConfigType"))) {
                doctorHomeShowConfigType = (String) mapping.get("doctorHomeShowConfigType");
            }
        }
        Integer beneficialProvider = null;
        if(binding.hasVariable("benefitId")){
            Map params = binding.getVariables();
            String pin = (String) params.get("pin");
            String benefitId = (String) params.get("benefitId");
            if(StringUtil.isNotBlank(pin) && StringUtil.isNotBlank(benefitId)){
                //根据权益id查权益详情
                UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(pin ,Long.valueOf(benefitId));
                logger.info("FrontFassGetDoctorHomePageShowConfigScript->run,userBeneficialDTO={}",JSONObject.toJSONString(userBeneficialDTO));
                if(ObjectUtil.isNotEmpty(userBeneficialDTO) && ObjectUtil.isNotEmpty(userBeneficialDTO.getServicePackageRecordId()) && ObjectUtil.isNotEmpty(UserBeneficialUtil.getDiagType(userBeneficialDTO))){
                    beneficialProvider = userBeneficialDTO.getBeneficialProvider();
                }
            }
        }
        boolean isExternalH5 = Objects.equals("external_h5", doctorHomeShowConfigType);
        boolean isSuyuHospital = Objects.equals("suyuHospital", doctorHomeShowConfigType);
        boolean isJdWeicaiTenant = TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId());
        boolean isBoruiBeneficial = Objects.equals(217, beneficialProvider);

        Map map = new HashMap();
        List showList = new ArrayList();
        map.put("showList", showList);

        if (!(Objects.equals("external_h5", doctorHomeShowConfigType)) && (beneficialProvider == null || beneficialProvider != 217)){
            showList.add(new HashMap() {{put("key", "businessCard");put("desc", "名片");}});
        }
        if (!(Objects.equals("external_h5", doctorHomeShowConfigType) || TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId())) && (beneficialProvider == null || beneficialProvider != 217) ){
            showList.add(new HashMap() {{put("key", "follow");put("desc", "关注取关");}});
        }
        if (!(Objects.equals("external_h5", doctorHomeShowConfigType))) {
            showList.add(new HashMap() {{put("key", "hospitalUrl");put("desc", "医院链接");}});
        }
        if (!(Objects.equals("external_h5", doctorHomeShowConfigType) || TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId())) && (beneficialProvider == null || beneficialProvider != 217)){
            showList.add(new HashMap() {{put("key", "pennant");put("desc", "锦旗数");}});
        }
        if (!(TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId())) && (beneficialProvider == null || beneficialProvider != 217)){
            showList.add(new HashMap() {{put("key", "onlineStatus");put("desc", "在线状态");}});
        }
        showList.add(new HashMap() {{put("key", "doctorDetailInfo");put("desc", "医生主要信息");}});
        //权益医生主页不展示医生服务楼层
        if(!binding.hasVariable("benefitId")){
            showList.add(new HashMap() {{put("key", "doctorServiceInfo");put("desc", "医生服务信息");}});
        }
        if(beneficialProvider == null || beneficialProvider != 217){
            showList.add(new HashMap() {{put("key", "evaluationList");put("desc", "评价列表");}});
            showList.add(new HashMap() {{put("key", "articlesList");put("desc", "文章列表");}});
        }

        if (!(TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId())) && (beneficialProvider == null || beneficialProvider != 217)){
            showList.add(new HashMap() {{put("key", "diagList");put("desc", "患友问诊");}});
        }
//        if (!(Objects.equals("external_h5", doctorHomeShowConfigType) || TenantTypeEnum.JD_WEICAI.getCode().equals(doctorDto.getTenantId()) && (beneficialProvider == null || beneficialProvider != 217))){
//            showList.add(new HashMap() {{put("key", "convenientEntrance");put("desc", "便捷入口&皮肤医院&锦旗入口");}});
//        }
        if (!isSuyuHospital && !isExternalH5 && !isJdWeicaiTenant && !isBoruiBeneficial){
            showList.add(new HashMap() {{put("key", "convenientEntrance");put("desc", "便捷入口&皮肤医院&锦旗入口");}});
        }
        if (!isSuyuHospital) {
            showList.add(new HashMap() {{put("key", "noServiceJdDoctorService");put("desc", "医生无服务时显示京医服务入口");}});
        }
        if (!isSuyuHospital && !isExternalH5){
            showList.add(new HashMap() {{put("key", "noServiceRecommendDoctor");put("desc", "医生无服务时推荐医生入口");}});
        }
        logger.info("FrontFassGetDoctorHomePageShowConfigScript.result={}", JsonUtil.toJSONString(map));
        return map;

    }
}
