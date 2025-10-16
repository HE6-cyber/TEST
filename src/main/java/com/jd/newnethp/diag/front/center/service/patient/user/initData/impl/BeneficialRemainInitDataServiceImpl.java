package com.jd.newnethp.diag.front.center.service.patient.user.initData.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.user.UserTagContext;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.UserTagInitData;
import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("beneficialRemainInitData")
public class BeneficialRemainInitDataServiceImpl implements UserTagInitData {

    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public UserTagVO initData(UserTagContext userTagContext) {
        if(StringUtil.isBlank(userTagContext.getUserPin())){
            return null;
        }
        PlusBeneficialRemainParamDTO plusBeneficialRemainParamDTO = new PlusBeneficialRemainParamDTO();
        plusBeneficialRemainParamDTO.setUserPin(userTagContext.getUserPin());
        plusBeneficialRemainParamDTO.setBeneficialProvider(205);
        PlusBeneficialRemainDTO plusBeneficialRemainDTO = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(plusBeneficialRemainParamDTO);
        if(Objects.isNull(plusBeneficialRemainDTO)){
            return null;
        }
        Integer count = plusBeneficialRemainDTO.getCount();
        if(count <= 0){
            return null;
        }
        String defaultConfig = "{\"defaultIconUrl\":\"\",\"defaultName\":\"新人5折\"}";
        JSONObject beneficialRemainConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_TAG_COMPONENT_CONFIG_BENEFICIAL_REMAIN, JSONObject.class, JSON.parseObject(defaultConfig));
        UserTagVO userTagVO = beneficialRemainConfig.getObject(userTagContext.getPageId(), UserTagVO.class);
        if (userTagVO == null){
            userTagVO = new UserTagVO();
            userTagVO.setIconUrl(beneficialRemainConfig.getString("defaultIconUrl"));
            userTagVO.setName(beneficialRemainConfig.getString("defaultName"));
            userTagVO.setTagType(beneficialRemainConfig.getInteger("defaultTagType"));
        }
        return userTagVO;
    }
}
