package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/12 13:38
 */
@Service("pageSupportIsDoctorInit")
public class PageSupportIsDoctorServiceImpl implements PageSupportInitData {
    private static Logger logger = LogUtil.getLogger(PageSupportIsDoctorServiceImpl.class);

    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        logger.info("PageSupportRxDoctorInitServiceImpl->initData,userPin:{}",pageSupportContext.getUserPin());
        //设置默认值
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR, false);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportRxDoctorInitServiceImpl->initData,未获取到问诊单信息");
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR, false);
            return;
        }
        String doctorPin = StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin();
        Long doctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId() ;

        DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
        clientParam.setDoctorPin(doctorPin);
        clientParam.setDoctorId(doctorId);
        clientParam.setTenantId(diagInfoDTO.getTenantType());

        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(clientParam);
        logger.info("RightsPackageMessageDTOInit#setDoctorTitleName -> doctorBaseInfoClientDTO={}", JsonUtil.toJSONString(doctorBaseInfoClientDTO));
        if(doctorBaseInfoClientDTO != null){
            //1 为医生   其他都是非医
            logger.info("RightsPackageMessageDTOInit#setDoctorTitleName -> doctorType={}", doctorBaseInfoClientDTO.getProfessionType());
            if(doctorBaseInfoClientDTO.getProfessionType() != null && 1 == doctorBaseInfoClientDTO.getProfessionType()){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR, true);
            }else{
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR, false);
            }
        }else {
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR, false);
        }

    }
}
