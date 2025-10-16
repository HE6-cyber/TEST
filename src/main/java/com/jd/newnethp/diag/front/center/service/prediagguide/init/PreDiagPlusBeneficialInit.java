package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/1 20:56
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: Pre"DiagPlusBeneficialInit
 * @Description: plus权益信息初始化
 * @Version 1.0
 */
@Component
public class PreDiagPlusBeneficialInit extends AbstractPreDiagGuideCodeInitComponent {
    
    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagPlusBeneficialInit.class);


    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private UserInfoSDKService userInfoService;

    @Resource
    private DuccUtil duccUtil;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        // 查询plus
        try{
//            boolean isPlus = userInfoService.isPlus(preDiagGuideBaseParam.getUserPin());
//            if(!isPlus){
//                return null;
//            }

            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(preDiagGuideBaseParam.getUserPin());
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.isNull(userBeneficialDTO)){
                return null;
            }

            Integer realPlusBeneficialResidueCount = 0;
            Integer virtualPlusBeneficialResidueCount = 0;
            for (UserBeneficialDTO beneficialDTO : userBeneficialDTOS) {
                Boolean check = validateUserBeneficial(beneficialDTO);
                if(check){
                    Map<String, Object> extend = beneficialDTO.getExtend();
                    if(MapUtils.isNotEmpty(extend) && extend.containsKey("specialFlag") && Objects.equals("virtualRight",extend.get("specialFlag"))){
                        // 假权益
                        virtualPlusBeneficialResidueCount += beneficialDTO.getResidueCount();
                    }else{
                        // 真权益
                        realPlusBeneficialResidueCount += beneficialDTO.getResidueCount();
                    }
                }
            }
            context.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,userBeneficialDTO);
            context.put(PreDiagGuideConstant.IS_PLUS,Boolean.TRUE);
            context.put(PreDiagGuideConstant.REAL_PLUS_BENEFICIAL_RESIDUE_COUNT, realPlusBeneficialResidueCount);
            context.put(PreDiagGuideConstant.VIRTUAL_PLUS_BENEFICIAL_RESIDUE_COUNT, virtualPlusBeneficialResidueCount);

        }catch (Exception e){
            logger.info("PreDiagPlusBeneficialInit--> find plus is error",e);
        }
        return context;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    public static Boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("UserBeneficialUtil--> validateUserBeneficial is error", t);
        }

        return false;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PLUS_BENEFICIAL;
    }
}
