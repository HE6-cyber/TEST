package com.jd.newnethp.diag.front.center.service.rpc.doctordiag.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.DoctorAidesChatClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.doctor.nondiag.chat.dto.ChatInfoDTO;
import com.jdh.doctor.nondiag.chat.param.ChatCreateParam;
import com.jdh.doctor.nondiag.chat.param.ChatQueryParam;
import com.jdh.doctor.nondiag.chat.service.DoctorAidesChatClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 请填写类的描述
 *
 * @author ludepeng
 * @date 2025/8/4
 */
@Service
public class DoctorAidesChatClientRpcImpl implements DoctorAidesChatClientRpc {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(DoctorAidesChatClientRpcImpl.class);


    @Resource
    private DoctorAidesChatClient doctorAidesChatClient;

    @Override
    @JProfiler(jKey = "rpc.doctordiag.DoctorAidesChatClientRpcImpl.createChat", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ChatInfoDTO createChat(ChatCreateParam chatCreateParam) {
        logger.info("DoctorAidesChatClientRpcImpl -> createChat start, chatCreateParam={}", JsonUtil.toJSONString(chatCreateParam));
        try {
            NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
            JsfResult<ChatInfoDTO> jsfResult = doctorAidesChatClient.createChat(nhpClientInfo, chatCreateParam);
            logger.info("DoctorAidesChatClientRpcImpl -> createChat, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorAidesChatClientRpcImpl -> createChat rpc error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctordiag.DoctorAidesChatClientRpcImpl.queryChat", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ChatInfoDTO queryChat(ChatQueryParam chatQueryParam) {
        logger.info("DoctorAidesChatClientRpcImpl -> queryChat start, chatQueryParam={}", JsonUtil.toJSONString(chatQueryParam));
        try {
            NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
            JsfResult<ChatInfoDTO> jsfResult = doctorAidesChatClient.queryChatBySid(nhpClientInfo, chatQueryParam);
            logger.info("DoctorAidesChatClientRpcImpl -> queryChat, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorAidesChatClientRpcImpl -> queryChat rpc error", e);
        }
        return null;
    }
}
