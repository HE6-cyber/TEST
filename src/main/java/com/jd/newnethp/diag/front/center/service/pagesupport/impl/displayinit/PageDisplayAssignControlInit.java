package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.export.triage.dto.AssignControlQueryDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.AssignControlExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 非医职业配置
 * @author zhangkai317
 * @date 2022年06月21日
 */
@Component("pageDisplayAssignControlInit")
public class PageDisplayAssignControlInit implements PageDisplayInitData{

    @Autowired
    private AssignControlExportRpc assignControlExportRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {

        AdviceAssociateDTO adviceAssociateDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, AdviceAssociateDTO.class);
        if(Objects.isNull(adviceAssociateDTO)){
            return;
        }
        // 仅医生不走了
        if(Objects.equals(AdviceConfigEnumCollection.ConfigLocationEnum.DOCTOR.getType(),adviceAssociateDTO.getConfigLocation())){
            return;
        }
        AssignControlQueryDTO assignControlQueryDTO = new AssignControlQueryDTO();
        assignControlQueryDTO.setTenantType("JD8888");
        assignControlQueryDTO.setThirdBizId(String.valueOf(adviceAssociateDTO.getConfigId()));
        AssignControlDetailQueryResDTO assignControlDetailQueryResDTO = assignControlExportRpc.queryControl(assignControlQueryDTO);
        if(Objects.nonNull(assignControlDetailQueryResDTO)){
            List<Integer> professionTypeList = assignControlDetailQueryResDTO.getProfessionTypeList();
            if(CollectionUtil.isNotEmpty(professionTypeList)){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_PROFESSION_TYPE,professionTypeList.get(0));
            }else{
                // 空的就是白名单
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_PROFESSION_TYPE,0);
            }
        }
    }
}
