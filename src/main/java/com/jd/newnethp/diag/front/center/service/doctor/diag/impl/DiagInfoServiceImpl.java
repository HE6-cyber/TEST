package com.jd.newnethp.diag.front.center.service.doctor.diag.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.doctor.center.export.core.dto.DiagOptionDTO;
import com.jd.newnethp.diag.export.doctor.dto.DoctorDiagNumInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DoctorCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.doctor.diag.DiagInfoService;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DiagInfoServiceImpl implements DiagInfoService {

    /**
     * 问诊服务rpc
     */
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;
    /**
     * 医生基础服务
     */
    @Autowired
    private DoctorBaseRpc doctorBaseRpc;

    @Autowired
    private DuccUtil duccUtil;
    /**
     * 根据医生pin和租户code查询问诊数量统计
     *
     * @param doctorPin
     * @param tenantType
     * @return
     */
    @Override
    public DoctorDiagNumInfoDTO getDiagNumForTenantType(String doctorPin, String tenantType) {
        if (StringUtil.hasBlank(doctorPin, tenantType)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return nethpDiagInfoRpc.getDiagNumForTenantType(doctorPin, tenantType);
    }

    /**
     * 医生端问诊列表筛选项
     *
     * @param userPin
     * @param tenantType
     * @return
     */
    @Override
    public List<DiagOptionDTO> listDiagOptions(String userPin, String tenantType) {
        if (StringUtil.isEmpty(tenantType)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //可见来源集合
        List<String> tenantList = new ArrayList<>();
        List<DiagOptionDTO> tenantOptionDTOList = new ArrayList<>();
        tenantList.add(tenantType);
        tenantList.add("JD1112");
        //所有!公域端均可见公域订单
        if (!TenantTypeEnum.JD_JD.getCode().equals(tenantType)){
            tenantList.add(TenantTypeEnum.JD_JD.getCode());
        }
        //全量筛选项
        List<DiagOptionDTO> diagOptionDTOList = nethpDiagInfoRpc.listDiagOptions(tenantType);
        if (CollectionUtil.isEmpty(diagOptionDTOList)){
            return null;
        }
        DoctorInfoDTO doctorInfoByPin = doctorBaseRpc.getDoctorInfoByPin(userPin);
        //人民日报
        if (DoctorCheckUtil.isRmrbDoctor(doctorInfoByPin)) {
            tenantList.add(TenantTypeEnum.JD_RMRB.getCode());
        }
        //私域医院
        if (doctorInfoByPin != null && doctorInfoByPin.getPlatformId() != null){
            List<HospitalDTO> doctorHospitalPri = doctorBaseRpc.getDoctorHospitalPri(doctorInfoByPin.getPlatformId());
            if (CollectionUtil.isNotEmpty(doctorHospitalPri)){
                for (HospitalDTO hospitalDTO : doctorHospitalPri) {
                    tenantList.add("POP" + hospitalDTO.getVenderId());
                }
            }
        }
        if (TenantTypeEnum.JD_RMRB.getCode().equals(tenantType) || TenantTypeEnum.POP_HNZYY.getCode().equals(tenantType)){
            //人民日报端、豫中一院屏蔽公域订单
            tenantList.remove(TenantTypeEnum.JD_JD.getCode());
            tenantList.remove("JD1112");
        }
        for (DiagOptionDTO diagOptionDTO : diagOptionDTOList) {
            if (diagOptionDTO != null && tenantList.contains(diagOptionDTO.getOptionType())){
                tenantOptionDTOList.add(diagOptionDTO);
            }
        }
        return tenantOptionDTOList;
    }

    /**
     * 电话问诊服务介绍和宣传图
     * @return
     */
    @Override
    public Map<String, Object> phoneDiagIntroduce() {
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PHONE_DIAG_INTRODUCE_CONFIG);
        return JSONObject.parseObject(json,Map.class);
    }
}
