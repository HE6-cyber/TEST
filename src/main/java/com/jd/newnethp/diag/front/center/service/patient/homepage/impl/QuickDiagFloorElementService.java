package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.QuickDiagUserBeneficial;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderCountService;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 极速问诊楼层
 *
 * @author dupenglun
 * @date 2021-07-02 14:35
 */
@Service("quickDiag")
public class QuickDiagFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private PatientPlusService patientPlusService;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private OrderCountService orderCountService;

    /**
     * 新人权益Provider
     */
    private static final Integer NEW_USER_BENEFICIAL_PROVIDER = 130;

    /**
     * plus权益Provider
     */
    private static final Integer JD_PLUS_BENEFICIAL_PROVIDER = 16;



    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.QuickDiagFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        QuickDiagUserBeneficial quickDiagUserBeneficial = new QuickDiagUserBeneficial();
        quickDiagUserBeneficial.setResidueCount(0);
        quickDiagUserBeneficial.setTotalCount(0);
        if (map.get("pin") == null) {
            logger.info("QuickDiagFloorElementService-->getElement param is null");
            return quickDiagUserBeneficial;
        }
        quickDiagUserBeneficial.setFastDiagCount(orderCountService.getBeforeDayFastDiagCount());
        String userPin = map.get("pin").toString();
        //获取极速问诊icon配置信息
        String quickDiagIcon = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JGW_QUICK_DIAG_ICON_CONFIG);
        if (StringUtil.isBlank(quickDiagIcon)) {
            logger.info("QuickDiagFloorElementService-->getElement quickDiagIcon is null");
            return quickDiagUserBeneficial;
        }
        JSONObject quickDiagIconJson = JsonUtil.parseObject(quickDiagIcon);
        //查询新人权益信息--应产品业务要求，下掉新人权益
//        getNewUserBeneficial(quickDiagUserBeneficial, userPin, quickDiagIconJson);
//        //如果新人权益剩余次数大于0，则优先返回新人权益
//        if (quickDiagUserBeneficial.getResidueCount() > 0) {
//            return quickDiagUserBeneficial;
//        }
        try {
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.nonNull(userBeneficialDTO)){
                quickDiagUserBeneficial.setTotalCount(userBeneficialDTO.getTotalCount());
                quickDiagUserBeneficial.setResidueCount(userBeneficialDTO.getResidueCount());
                quickDiagUserBeneficial.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider());
                quickDiagUserBeneficial.setIconUrl(quickDiagIconJson.getString(JD_PLUS_BENEFICIAL_PROVIDER.toString()));
            }
        } catch (Exception e) {
            logger.error("QuickDiagFloorElementService--> query plusBeneficials is error",e);
        }
        logger.info("QuickDiagFloorElementService-->getElement quickDiagUserBeneficial:{}", quickDiagUserBeneficial.toString());
        return quickDiagUserBeneficial;
    }

    /**
     * 查询新人权益
     * @param userPin 用户pin
     * @return
     */
    private void getNewUserBeneficial(QuickDiagUserBeneficial quickDiagUserBeneficial, String userPin, JSONObject quickDiagIconJson) {
        // 查询新人
        try {
            List<UserBeneficialDetailDTO> newUser = userAccountForAppExportServiceRpc.queryUserBeneficialPackageByProvider(userPin, NEW_USER_BENEFICIAL_PROVIDER);
            if(CollectionUtil.isEmpty(newUser)){
                logger.info("QuickDiagFloorElementService-->getNewUserBeneficial newUser is empty");
                return;
            }
            for (UserBeneficialDetailDTO item : newUser) {
                //校验有效权益
                if (validateNewUserBeneficial(item)) {
                    quickDiagUserBeneficial.setTotalCount(item.getTotalCount());
                    quickDiagUserBeneficial.setResidueCount(item.getResidueCount());
                    quickDiagUserBeneficial.setBeneficialProvider(item.getBeneficialProvider());
                    quickDiagUserBeneficial.setIconUrl(quickDiagIconJson.getString(NEW_USER_BENEFICIAL_PROVIDER.toString()));
                    break;
                }
            }
        } catch (Exception e) {
            logger.error("QuickDiagFloorElementService--> find newUser is error",e);
        }
        logger.info("QuickDiagFloorElementService-->getNewUserBeneficial quickDiagUserBeneficial:{}", quickDiagUserBeneficial.toString());
    }

    /**
     * 校验新用户权益是否有效
     *
     * @param userBeneficialDetailDTO 权益信息
     * @return
     */
    private Boolean validateNewUserBeneficial(UserBeneficialDetailDTO userBeneficialDetailDTO) {
        if (userBeneficialDetailDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDetailDTO.getEffectiveDate())
                    && now.before(userBeneficialDetailDTO.getExpiryDate())
                    && userBeneficialDetailDTO.getResidueCount() > 0) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("QuickDiagFloorElementService--> validateNewUserBeneficial is error", t);
        }

        return false;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validatePlusUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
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
            logger.error("QuickDiagFloorElementService--> validatePlusUserBeneficial is error", t);
        }

        return false;
    }


}
