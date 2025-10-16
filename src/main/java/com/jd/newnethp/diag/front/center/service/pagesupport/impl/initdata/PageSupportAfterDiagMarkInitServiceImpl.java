package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 是否有诊后订单
 * author zhangkai317
 *
 * @date 2022/4/6 15:31
 */
@Service("pageSupportAfterDiagMarkInit")
public class PageSupportAfterDiagMarkInitServiceImpl implements PageSupportInitData {
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        Map<String,Object> diagAfterInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, Map.class);
        if(MapUtils.isEmpty(diagAfterInfo)){
            return;
        }
        if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SUPPORT_FLOATING_LAYER_EXCLUDE_DIAG_TYPE,String.valueOf(diagInfoDTO.getDiagType()))){
            // 判断是否已展示过弹层
            UserOperateMarkDTO query = new UserOperateMarkDTO();
            query.setPin(pageSupportContext.getUserPin());
            query.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            query.setOperateType(44L);
            query.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            Boolean read = userOperateMarkExportRpc.isRead(query);
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_AFTER_DIAG_FLOATING_LAYER_MARK, !Objects.isNull(read) && read);
            if (Objects.isNull(read) || !read){
                userOperateMarkExportRpc.markRead(query);
            }

        }
    }
}
