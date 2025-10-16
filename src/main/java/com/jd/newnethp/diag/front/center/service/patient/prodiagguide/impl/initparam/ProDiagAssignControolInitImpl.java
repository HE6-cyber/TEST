package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.ProfessionInfoQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 查询查询配置位信息
 * 在非医派单需求中,派单系统换新接口了
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagAssignControolInit")
@Deprecated
public class ProDiagAssignControolInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private AssignControlExportRpc assignControlExportRpc;

    @Resource
    private DoctorServicePackageRpc doctorServicePackageRpc;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Object configIdObj = proDiagGuideContext.getParamMap().get("configId");
        if (configIdObj == null) {
            logger.info("ProDiagAssignControolInitImpl->initParam,configIdObj is null");
            return;
        }
        AssignControlQueryDTO assignControlQueryDTO = new AssignControlQueryDTO();
        assignControlQueryDTO.setTenantType("JD8888");
        assignControlQueryDTO.setThirdBizId(configIdObj.toString());
        AssignControlDetailQueryResDTO assignControlDetailQueryResDTOS = assignControlExportRpc.queryControl(assignControlQueryDTO);
        if(Objects.nonNull(assignControlDetailQueryResDTOS)){
            List<Integer> professionTypeList = assignControlDetailQueryResDTOS.getProfessionTypeList();
            if (CollectionUtil.isNotEmpty(professionTypeList)) {
                Integer professionType = professionTypeList.get(0);
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PROFESSION_TYPE, professionType);
                if(professionType != null) {
                    ProfessionInfoQueryParam professionInfoQueryParam = new ProfessionInfoQueryParam();
                    professionInfoQueryParam.setTenantId("JD8888");
                    List<ProfessionInfoClientDTO> professionInfoClientDTOS = doctorServicePackageRpc.queryProfessionListWithParam(professionInfoQueryParam);
                    if(CollectionUtil.isNotEmpty(professionInfoClientDTOS)) {
                        List<ProfessionInfoClientDTO> typeList = professionInfoClientDTOS.stream().filter(item -> item.getProfessionType().equals(professionType)).collect(Collectors.toList());
                        if(CollectionUtil.isNotEmpty(typeList)) {
                            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_PROFESSION_NAME, typeList.get(0).getProfessionName());
                        }
                    }
                }

            }
        }
    }
}
