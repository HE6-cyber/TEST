package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.health.management.platform.employee.export.dto.RightItemCarryGroupUrlDTO;
import com.jd.health.management.platform.employee.export.param.RightItemQueryParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 年货节弹窗
 * @author zhangkai317
 * @data 2023年01月11日
 */
@Service("pageSupportQueryRightItemsCarryGroupUrl")
public class PageSupportQueryRightItemsCarryGroupUrlInit implements PageSupportInitData {

    @Autowired
    private RightItemRecordExportServiceRpc rightItemRecordExportServiceRpc;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        if(pageSupportContext == null || StringUtil.isBlank(pageSupportContext.getUserPin())){
            return;
        }
        RightItemQueryParam rightItemQueryParam = new RightItemQueryParam();
        rightItemQueryParam.setUserPin(pageSupportContext.getUserPin());
        //205：年货节
        rightItemQueryParam.setProvider(205);
        rightItemQueryParam.setPageNum(1);
        rightItemQueryParam.setPageSize(1);
        Pagination<RightItemCarryGroupUrlDTO> result = rightItemRecordExportServiceRpc.queryRightItemsCarryGroupUrl(rightItemQueryParam);
        if(Objects.isNull(result)){
            return;
        }
        List<RightItemCarryGroupUrlDTO> data = result.getData();
        if(CollectionUtil.isEmpty(data)){
            return;
        }
        RightItemCarryGroupUrlDTO rightItemCarryGroupUrlDTO = data.get(0);
        if(Objects.isNull(rightItemCarryGroupUrlDTO)){
            return;
        }
        String groupSkipUrl = rightItemCarryGroupUrlDTO.getGroupSkipUrl();
        pageSupportContext.put(PageSupportConstant.RIGHT_ITEM_CARRY_GROUP_URL_DTO, rightItemCarryGroupUrlDTO);
    }
}
