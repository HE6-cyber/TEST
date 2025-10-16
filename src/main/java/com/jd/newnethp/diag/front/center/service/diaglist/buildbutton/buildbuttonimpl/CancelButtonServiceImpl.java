package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表取消按钮
 * author zhangshaodi
 *
 * @date 2023/7/20 16:36
 */
@Slf4j
@Service("cancelButtonService")
public class CancelButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"cancel", true);
            if(!buttonSwitch){
                log.info("CancelButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }

            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagListButtonDTO cancelButton = new DiagListButtonDTO();
            cancelButton.setSort(buttonBaseConfig.getSort());
            cancelButton.setButtonName(buttonBaseConfig.getDesc());
            cancelButton.setType(DiagListButtonTypeEnum.FRONT_LOGIC.getType());
            cancelButton.setDesc(buttonBaseConfig.getDesc());
            cancelButton.setCode(buttonBaseConfig.getCode());
            buildButtonParam.getDiagOrderListItemResult().getDiagListButton().add(cancelButton);
        } catch (Exception e) {
            log.error("CancelButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("CancelButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
