package com.jd.newnethp.diag.front.center.script.submitordercard

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuAndCouponResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.springframework.beans.factory.annotation.Autowired

class FrontFassCardShowResultMonitor extends SingletonScript {
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc


    @Override
    Object run(Binding binding) {

        String userPin = binding.getVariable("userPin") as String
        JSONObject param = binding.getVariable("requestParam") as JSONObject
        if (Objects.isNull(param) || StringUtil.isBlank(userPin)) {
            return null
        }

        Long beneficialId = param.getLong("beneficialId")
        if (Objects.isNull(beneficialId)) {
            return null
        }
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, beneficialId)
        if (Objects.isNull(userBeneficialDTO)) {
            return null
        }
        boolean check = validateUserBeneficial(userBeneficialDTO)
        logger.info("validateUserBeneficial-check-->:{}",check)
        if (!check) {
            return null
        }

        SkuAndCouponResultDTO showSkuInfo = binding.getVariable("cardResult") as SkuAndCouponResultDTO
        if (Objects.isNull(showSkuInfo)) {
            // 报警
            logger.info("有用户权益无法使用-无卡片主体信息,请关注!!")
            alarmMsg(userPin,userBeneficialDTO,"有用户权益无法使用-无卡片主体信息,请关注!!",param)
            return null
        }
        List<SkuCouponDTO> skuCouponList = showSkuInfo.getSkuCouponList()
        if (CollectionUtil.isEmpty(skuCouponList)) {
            // 报警
            logger.info("有用户权益无法使用-无卡片列表信息,请关注!!")
            alarmMsg(userPin,userBeneficialDTO,"有用户权益无法使用-无卡片列表信息,请关注!!",param)
            return null
        }
        logger.info("开始判断卡片是否有免费的")
        boolean havaZeroPrice = false
        for (SkuCouponDTO skuCouponDTO : skuCouponList) {
            ShowSkuInfoDTO showSkuInfoDTO = skuCouponDTO.getShowSkuInfoDTO()
            if (Objects.isNull(showSkuInfoDTO)) {
                logger.info("有用户权益无法使用-无卡片对象,请关注!!")
                // 报警
                alarmMsg(userPin,userBeneficialDTO,"有用户权益无法使用-无卡片对象,请关注!!",param)
                return null
            }
//            // 跳过plus卡片
//            if(StringUtil.equals("plus",showSkuInfoDTO.getSceneCode())){
//                continue
//            }
            if (BigDecimal.ZERO.compareTo(showSkuInfoDTO.getPrice()) == 0) {
                havaZeroPrice = true
                break
            }
        }
        if (!havaZeroPrice) {
            // 报警
            logger.info("有用户权益无法使用-无免费卡片,请关注!!")
            alarmMsg(userPin,userBeneficialDTO,"有用户权益无法使用-无免费卡片,请关注!!",param)
            return null
        }
        return null
    }


    private void alarmMsg(String userPin,UserBeneficialDTO userBeneficialDTO,String msg,JSONObject param){
        Integer businessScene = param.getInteger("businessScene")
        Integer channel = param.getInteger("channel")
        String interfaceSource = param.getString("interfaceSource")
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_CARD_SHOW_MONITOR_ERROR,
                String.format("[%s] pin:[%s], beneficialId:[%s], provider:[%s], packageId:[%s], packageName:[%s], beneficialName:[%s] cardScene:[%s], channel:[%s] 接口来源:[%s]",
                        msg,
                        userPin,userBeneficialDTO.getBeneficialId(),userBeneficialDTO.getBeneficialProvider(),
                        userBeneficialDTO.getPackageId(),userBeneficialDTO.getPackageName(),userBeneficialDTO.getBeneficialName(),
                        businessScene,channel,interfaceSource))
    }


    private boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (Objects.isNull(userBeneficialDTO)) {
            return false
        }
        Date now = new Date()
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true
            }
        } catch (Throwable e) {
            logger.info("UserBeneficialDetailImpl -> validateUserBeneficial -> error", e);
        }
        return false
    }
}