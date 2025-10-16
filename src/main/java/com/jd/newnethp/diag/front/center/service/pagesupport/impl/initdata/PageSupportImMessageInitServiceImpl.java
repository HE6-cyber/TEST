package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.RoleEnum;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportImMessageInit")
public class PageSupportImMessageInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportImMessageInitServiceImpl.class);

    @Autowired
    private ImDiagQueryExportRpc imDiagQueryExportRpc;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        //设置默认值
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_CURRENT_TIME, 0);
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(diagInfoDTO == null){
            logger.info("PageSupportImMessageInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        List<String> sidList = new ArrayList<String>();
        String sid= StringUtil.isNotBlank(diagInfoDTO.getGid())?diagInfoDTO.getGid():diagInfoDTO.getSid();
        sidList.add(sid);
        List<CurrentContentDTO> currentContentDTOS = imDiagQueryExportRpc.queryPatientNewMessage(pageSupportContext.getUserPin(), sidList);
        if(CollectionUtil.isNotEmpty(currentContentDTOS)){
            CurrentContentDTO currentContentDTO = currentContentDTOS.get(0);
            pageSupportContext.put(PageSupportConstant.CURRENT_CONTENT_DTO, currentContentDTO);
            String prefix = currentContentDTO.getPrefix();
            logger.info("PageSupportImMessageInitServiceImpl-->initData--> prefix:{}", prefix);
            Long currentTime = currentContentDTO.getCurrentTime();
            logger.info("PageSupportImMessageInitServiceImpl-->initData--> currentTime:{}", currentTime);
            if (!StringUtil.hasBlank(prefix) && RoleEnum.patient.getDesc().equals(prefix)) {
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_CURRENT_TIME, currentTime);
            }
        }


    }
}
