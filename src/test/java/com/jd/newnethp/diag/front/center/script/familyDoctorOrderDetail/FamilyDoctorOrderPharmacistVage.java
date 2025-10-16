package com.jd.newnethp.diag.front.center.vegascript.familyDoctorOrderDetail;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialSummaryInfoDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * 服务包订单详情页-私人药师服务楼层
 */
class FamilyDoctorOrderPharmacistVage extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("FamilyDoctorOrderPharmacistVage-->buildOrderDetailInfo inter");
        try {
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("FamilyDoctorOrderPharmacistVage paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            HashMap<String, Object> mapOrderDetailContextDTO = (HashMap<String, Object>) paramObj;
            OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) mapOrderDetailContextDTO.get("orderDetailContextDTO");
            logger.info("FamilyDoctorOrderPharmacistVage orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            FamilyCardOrderDetailDTO result = orderDetailContextDTO.getFamilyCardResult();
            List<UserBeneficialSummaryInfoDTO> userBeneficialSummaryInfoDTOList = userAccountForAppExportServiceRpc.queryDiagBeneficialByOrderES(nethpDiagInfo.getUserPin(), nethpDiagInfo.getOrderId());
            if (CollectionUtil.isNotEmpty(userBeneficialSummaryInfoDTOList)){
                for (UserBeneficialSummaryInfoDTO userBeneficialSummaryInfoDTO : userBeneficialSummaryInfoDTOList) {
                    if (Integer.valueOf("496").equals(userBeneficialSummaryInfoDTO.getBeneficialAttribute())){
                        HashMap<Object, Object> pharmacistModule = new HashMap<>();
                        pharmacistModule.put("backgroundUrl","https://jkimg10.360buyimg.com/imagetools/jfs/t1/163702/1/37304/498880/646b5c25Faf183d64/8e1818e798d29795.png");
                        pharmacistModule.put("skipUrl","https://pro.m.jd.com/mall/active/2XkVPN7JUFs1TSHKkJW39TLzGZvi/index.html");
                        result.getExtendMap().put("pharmacistModule",pharmacistModule);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FamilyDoctorOrderPharmacistVage#buildOrderDetailInfo error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILPHARMACISTSERVICEIMPL_BUILDORDERDETAILINFO_ERROR, String.format("FamilyDoctorOrderPharmacistVage error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }
}
