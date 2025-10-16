package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * 处方卡片 - 处方单数据初始化接口
 *
 * @author shizhanwei3
 * @data 2021年11月02日
 */
@Service("pageSupportFollowUpPageRestInfoInit")
public class PageSupportFollowUpPageRestInfoInitServiceImpl implements PageSupportInitData {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportFollowUpPageRestInfoInitServiceImpl.class);

    @Resource
    private RightsPackageExportRpc rightsPackageExportRpc;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        //有追问次数时不能弹窗
        String sid = StringUtil.hasBlank(diagInfo.getSid())?diagInfo.getGid():diagInfo.getSid();
        String tenantType = diagInfo.getTenantType();
        if(StringUtil.hasBlank(sid) || StringUtil.hasBlank(tenantType)){
            return;
        }
        //组装发包参数
        RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
        rightsPackageDTO.setSid(sid);
        rightsPackageDTO.setTenantType(tenantType);
        FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_FOLLWO_UP_PACKAGE_REST_INFO, followUpPackageRestInfo);
    }
}
