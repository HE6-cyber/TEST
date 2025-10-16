package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorCardsExportService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DoctorCardsExportServiceImpl implements DoctorCardsExportService {

    /***   logger  */
    private Logger logger = LogUtil.getLogger(getClass());

    /** 导入rpc */
    @Autowired
    private DoctorBaseRpc doctorBaseRpc;

    @Autowired
    private DuccUtil duccUtil;


   public static final String ANDING_QRCODE_URL = "jfs/t1/104945/7/12968/60517/5e54b58aE1c62a420/2ca23ade9d35fa1a.jpg";

    @Override
    public List queryDoctorQRCodeList(Long doctorId, Integer serviceType, Integer businessType, String tenantType) {
        List qrCodeList = new ArrayList();
        Map<String, String> qrCodeMap1 = new HashMap<>();
        Map<String, String> qrCodeMap2 = null;
        if(doctorId == null || serviceType == null || businessType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 查询公域二维码
        String publicQrCodeUrl = doctorBaseRpc.queryDoctorQRCode(doctorId, serviceType, businessType);
        qrCodeMap1.put("hospitalName","京东互联网医院");
        qrCodeMap1.put("qrCodeUrl",publicQrCodeUrl);
        qrCodeList.add(qrCodeMap1);
        logger.info("DoctorCardsExportServiceImpl-->queryDoctorQRCodeList qrCodeMap1={},qrCodeList={}",qrCodeMap1,qrCodeList);
        // 查询私域二维码
        List<HospitalDTO> doctorHospitals = doctorBaseRpc.getDoctorHospitalPri(doctorId);
        logger.info("DoctorCardsExportServiceImpl-->queryDoctorQRCodeList doctorHospitals={}",doctorHospitals);
        if (CollectionUtil.isNotEmpty(doctorHospitals)){
            Map<Long,String> map = getDuccHospitalsCards();
            for (HospitalDTO doctorHospital : doctorHospitals) {
                //验证私域名片是否进行配置
                if (map == null || map.isEmpty()){
                    break;
                }
                //限制了租户，需要校验是否属于该私域的租户
                if (StringUtil.isNotEmpty(tenantType) && !TenantTypeEnum.JD_JD.getCode().equals(tenantType)){
                    TenantTypeEnum tenantTypeEnum = TenantTypeEnum.fromCode(tenantType);
                    Long venderId = tenantTypeEnum == null ? null : tenantTypeEnum.getVenderId();
                    if (venderId == null || !venderId.equals(doctorHospital.getVenderId())){
                        continue;
                    }
                }
                logger.info("DoctorCardsExportServiceImpl-->queryDoctorQRCodeList doctorHospital={}",doctorHospital);
                //获取配置项中对应私域的名片
                String cardUrl = map.get(doctorHospital.getVenderId());
                if (StringUtil.isNotEmpty(cardUrl)){
                    qrCodeMap2 = new HashMap<>();
                    qrCodeMap2.put("hospitalName",doctorHospital.getHospitalName());
                    qrCodeMap2.put("qrCodeUrl",cardUrl);
                    qrCodeList.add(qrCodeMap2);
                    logger.info("DoctorCardsExportServiceImpl-->queryDoctorQRCodeList 进入doctorHospitals循环 qrCodeMap2={},qrCodeList={}",qrCodeMap2,qrCodeList);
                }
            }
        }
        if (CollectionUtil.isNotEmpty(qrCodeList) && TenantTypeEnum.POP_HNZYY.getCode().equals(tenantType)){
            qrCodeList.remove(qrCodeMap1);
        }
        logger.info("DoctorCardsExportServiceImpl-->queryDoctorQRCodeList qrCodeList={}",qrCodeList);
        return qrCodeList;
    }

    private Map<Long, String> getDuccHospitalsCards() {
        Map<Long,String> map = null;
        try {
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"doctor_app_hospitalsCards");
            if (StringUtil.isNotEmpty(stringConfig)){
                map = new HashMap<>();
                map = JsonUtil.parseObject(stringConfig, map.getClass());
            }
        } catch (Exception e) {
            logger.info("DoctorCardsExportServiceImpl-->getDuccHospitalsCards is error",e);
        }
        return map;
    }
}
