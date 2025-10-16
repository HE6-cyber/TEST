package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询新人逻辑
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryNewUserScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryNewUserScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;

    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
        if(Objects.nonNull(userBeneficialDTO)){
            return null;
        }
        Map<String,Object> result = Maps.newConcurrentMap();
        // 是新人
        Boolean newUser = rightsInfoExportRpc.isNewUser(paramVal.getUserPin());
        if(newUser){
            List<CouponTemplateDTO> newUserCouponList = couponInfoService.queryUsedNewUserCouponList(paramVal.getUserPin(), "JD8888");
            if(CollectionUtil.isEmpty(newUserCouponList)){
                return result;
            }
            Date nowDate = new Date();
            // 判断10元的券和展示周期
            CouponTemplateDTO couponTemplateDTO = newUserCouponList.stream().filter(coupon -> Objects.equals(coupon.getCouponKind(), 1) // 限品类
                    && Objects.equals(coupon.getDiscount(), 10D) // 减10元
                    && Objects.equals(coupon.getQuota(), 19.9D)
                    && Objects.equals(coupon.getCouponStyle(), 0) // 满减
                    && Objects.equals(coupon.getCouponType(), 1) // 京券
                    && nowDate.getTime() < coupon.getAbsValidityEndTime().getTime()).findFirst().orElse(null);
            if(Objects.nonNull(couponTemplateDTO)){
                result.put("newUser",Boolean.TRUE);
                result.put("newUserDiscount",couponTemplateDTO.getDiscount());
            }
        }
        return result;
    }
}
