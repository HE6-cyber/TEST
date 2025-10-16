package com.jd.newnethp.diag.front.center.service.rpc.message.impl;


import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.message.SessionMemberTenantExportRpc;
import com.jdh.trade.basis.base.JdhTenantInfo;
import com.jdh.trade.person.biz.sdk.dto.im.QueryGroupMembersRequest;
import com.jdh.trade.person.biz.sdk.dto.im.QueryGroupMembersResponse;
import com.jdh.trade.person.biz.sdk.dto.im.UserInfo;
import com.jdh.trade.person.biz.sdk.service.JdhImJsfService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author renmansheng
 * @date 2019-03-05 14:23
 */

@Service
public class SessionMemberTenantExportRpcImpl implements SessionMemberTenantExportRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(SessionMemberTenantExportRpcImpl.class);

    /**
     * doctorRelationExportService
     */
    @Autowired
    private JdhImJsfService jdhImJsfService;
    /**
     * SUCCESS_CODE
     */
    final static Integer SUCCESS_CODE = 0;

    /**
     * 获取群聊内的pin
     *
     * @param sid canshu
     * @return
     */
    @Override
    public List<UserInfo> queryGroupMembers(String sid) {
        try {
            QueryGroupMembersRequest queryGroupMembersRequest = new QueryGroupMembersRequest();
            queryGroupMembersRequest.setPageSize(50);
            queryGroupMembersRequest.setSid(sid);
            JdhTenantInfo jdhTenantInfo = new JdhTenantInfo();
            jdhTenantInfo.setTenantId("210611500001");
            queryGroupMembersRequest.setTenantInfo(jdhTenantInfo);
            // 返回群聊成员。
            com.jdh.trade.basis.base.ResultBuilder<QueryGroupMembersResponse> queryGroupMembersResponseResultBuilder = jdhImJsfService.queryGroupMembers(queryGroupMembersRequest);
            if (queryGroupMembersResponseResultBuilder != null && queryGroupMembersResponseResultBuilder.getData() != null && SUCCESS_CODE.equals(queryGroupMembersResponseResultBuilder.getCode()) && CollectionUtil.isNotEmpty(queryGroupMembersResponseResultBuilder.getData().getMembers())) {
                return queryGroupMembersResponseResultBuilder.getData().getMembers();
            }
            logger.warn("SessionTenantExportRpcImpl -> getGroupMember, result={}", JsonUtil.toJSONString(queryGroupMembersResponseResultBuilder));
        }catch (Throwable t){
            logger.warn("SessionTenantExportRpcImpl -> getGroupMember", t);
        }
        return null;
    }
}
