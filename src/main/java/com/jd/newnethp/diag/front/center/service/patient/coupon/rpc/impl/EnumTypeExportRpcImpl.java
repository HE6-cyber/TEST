package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.EnumTypeExportRpc;
import com.jd.newnethp.diag.man.center.export.EnumTypeExport;
import com.jd.newnethp.diag.man.center.export.dto.ChannelConversionParam;
import com.jd.newnethp.diag.man.center.export.dto.ChannelConversionResult;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 类型枚举RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class EnumTypeExportRpcImpl implements EnumTypeExportRpc {

    @Resource
    private EnumTypeExport enumTypeExport;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl.EnumTypeExportRpcImpl.getJdChannel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer getJdChannel(Integer diagChannel) {
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        ChannelConversionParam channelConversionParam = new ChannelConversionParam();
        channelConversionParam.setDiagChannel(diagChannel);
        try{
            log.info("EnumTypeExportRpcImpl->getJdChannel param:{}", JsonUtil.toJSONString(channelConversionParam));
            JsfResult<ChannelConversionResult> result = enumTypeExport.queryChannelEnum(rxClientDTO,channelConversionParam);
            log.info("EnumTypeExportRpcImpl->getJdChannel result:{}", JsonUtil.toJSONString(result));
            if(Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())){
                return result.getData().getJdChannel();
            }
        }catch (Exception e){
            log.info("enumTypeExportRpcImpl->getJdChannel error!",e);
        }
        // channel = null 或 大于8的channel认为对主站都是2（手机端）
        if (Objects.isNull(diagChannel) || diagChannel > DiagChannelEnum.SCX.getChannel()) {
            return DiagChannelEnum.MP.getChannel();
        } else {
            return diagChannel;
        }
    }
}
