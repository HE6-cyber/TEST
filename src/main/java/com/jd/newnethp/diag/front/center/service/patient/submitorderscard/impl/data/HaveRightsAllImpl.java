package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.RightsServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 查询是否有权益
 *
 * @author pengdeman
 */
@Slf4j
@Service("haveRightsAll")
public class HaveRightsAllImpl implements GetCardInfoService {

    @Resource
    private RightsServiceExportRpc rightsServiceExportRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        Map<String, Object> contextParam = submitOrderCardContext.getContextParam();
        Map<String, String> param = cardConfigInfo.getParam();
        if(MapUtils.isEmpty(param)){
            return;
        }
        String epidemicChannel = param.get("epidemicChannel");
        if(StringUtil.isBlank(epidemicChannel)){
            return;
        }
        String channelAllMappingCode = param.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_ALL);
        if(Objects.isNull(channelAllMappingCode)){
            return;
        }
        OccupyDTO occupyDTO = new OccupyDTO();
        occupyDTO.setOccupyCode(Long.valueOf(channelAllMappingCode));
        occupyDTO.setUserPin(submitOrdersCardParam.getUserPin());
        boolean channelAllResult = rightsServiceExportRpc.haveRights(occupyDTO);
        contextParam.put(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_ALL,channelAllResult);
    }

}
