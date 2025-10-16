package com.jd.newnethp.diag.front.center.service.rpc.message.impl;
import com.jd.common.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.DongDongAppIdEnum;
import com.jd.newnethp.diag.message.center.export.dto.DongDongMessageQueryDTO;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.queryparam.DongMsgRequestDTO;
import com.jd.newnethp.in.diag.export.im.dto.MessageQueryParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.DongDongMsgQueryExport;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.in.diag.export.im.query.dto.UserStatusParam;
import com.jd.newnethp.in.diag.export.im.query.dto.UserStatusResult;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/24 13:57
 */
@Service
public class DongDongMessageExportRpcImpl implements DongDongMessageExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DongDongMessageExport dongDongMessageExport;

    @Autowired
    private DongDongMsgQueryExport dongDongMsgQueryExport;

    @Resource
    private DongDongMsgQueryExport dongDongMsgQueryExportForIm;
    @Override
    @JProfiler(jKey = "rpc.message.dongDongMessageExport.queryHistoryMessageList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ChatMessage> queryHistoryMessageList(String userPin,String sid,String tenantType) {

        DongMsgRequestDTO dongMsgRequestDTO = new DongMsgRequestDTO();
        dongMsgRequestDTO.setUserPin(userPin);
        dongMsgRequestDTO.setSid(sid);
        dongMsgRequestDTO.setTenantType(tenantType);
        logger.info("DongDongMessageExportRpcImpl-->queryHistoryMessageList dongMsgRequestDTO={}", JsonUtil.toJSONString(dongMsgRequestDTO));
        Result<List<ChatMessage>> result = dongDongMessageExport.queryHistoryMessageList(RxClientUtil.getRxClientDTO(null), dongMsgRequestDTO);
        logger.info("DongDongMessageExportRpcImpl-->queryHistoryMessageList result={}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }

    /**
     * 查询问诊单咚咚消息
     * @param dongDongMessageQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.message.dongDongMessageExport.queryWholeHistoryMessageList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ChatMessage> queryWholeHistoryMessageList(DongDongMessageQueryDTO dongDongMessageQueryDTO) {
        logger.info("DongDongMessageExportRpcImpl-->queryDongDongHistoryMes,diagId={},dongDongMessageQueryDTO={}", dongDongMessageQueryDTO.getDiagId(), JsonUtil.toJSONString(dongDongMessageQueryDTO));
        if(null == dongDongMessageQueryDTO.getDiagId()){
            return null;
        }
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        Result<List<ChatMessage>> result;
        try{
            result = dongDongMessageExport.queryWholeHistoryMessageList(clientDTO, dongDongMessageQueryDTO);
            logger.info("DongDongMessageExportRpcImpl-->queryDongDongHistoryMes,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryDongDongHistoryMes,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->queryDongDongHistoryMes,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc.message.dongDongMessageExport.getImStartMidByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long getImStartMidByDiagId(Long diagId) {
        logger.info("DongDongMessageExportRpcImpl-->getImStartMidByDiagId,diagId={}", diagId);
        if(null == diagId){
            return null;
        }
        Result<Long> result;
        try{
            result = dongDongMessageExport.getImStartMidByDiagId(RxClientUtil.getRxClientDTO(null), DongDongAppIdEnum.PATIENT,diagId);
            logger.info("DongDongMessageExportRpcImpl-->getImStartMidByDiagId,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryDongDongHistoryMes,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->getImStartMidByDiagId,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }

    /**
     * 查询问诊单咚咚消息
     * @param dongDongMessageQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.message.dongDongMessageExport.queryMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ChatMessage> queryMsg(DongDongMessageQueryDTO dongDongMessageQueryDTO) {
        logger.info("DongDongMessageExportRpcImpl-->queryMsg,diagId={},dongDongMessageQueryDTO={}", dongDongMessageQueryDTO.getDiagId(), JsonUtil.toJSONString(dongDongMessageQueryDTO));
        if(null == dongDongMessageQueryDTO.getDiagId()){
            return null;
        }
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        Result<List<ChatMessage>> result;
        try{
            result = dongDongMessageExport.queryMsgPage(clientDTO, dongDongMessageQueryDTO);
            logger.info("DongDongMessageExportRpcImpl-->queryMsg,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryMsg,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->queryMsg,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryByRkeys", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, String> queryByRkeys(List<String> rules) {
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO(null);
        logger.info("DongDongMessageServiceImpl->queryByRkeys,before,rxClientDTO:{},rules:{}",  JsonUtil.toJSONString(rxClientDTO), JsonUtil.toJSONString(rules));
        Result<Map<String, String>> mapResult = dongDongMessageExport.queryByRkeys(rxClientDTO, rules);
        logger.info("DongDongMessageServiceImpl->queryByRkeys,after,result:{}",  JsonUtil.toJSONString(mapResult));
        if (mapResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(mapResult.getCode())) {
            logger.error("DongDongMessageServiceImpl->queryByRkeys,查询异常!");
            return null;
        }
        if (mapResult.getData() == null || mapResult.getData().isEmpty()) {
            logger.info("DongDongMessageServiceImpl->queryByRkeys, is empty");
            return null;
        }
        return mapResult.getData();

    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryMsgByParams", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgByParams(MessageQueryParam param) {
        logger.info("DongDongMessageServiceImpl->queryMsgByParams,before,param:{}",  JsonUtil.toJSONString(param));
        Result<List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage>> result = dongDongMsgQueryExport.queryMsgByParams(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.message.impl.DongDongMessageExportRpcImpl.queryMsgByParams"), param);
        logger.info("DongDongMessageServiceImpl->queryMsgByParams,after,result:{}",  JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            logger.error("DongDongMessageServiceImpl->queryMsgByParams,查询异常!");
            return null;
        }
        if (result.getData() == null || CollectionUtil.isEmpty(result.getData())) {
            logger.info("DongDongMessageServiceImpl->queryMsgByParams, is empty");
            return null;
        }

        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryMsgBymid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CommonChatMessage queryMsgBymid(QueryChatParam param) {

        logger.info("DongDongMessageServiceImpl->queryMsgBymid,before,param:{}",  JsonUtil.toJSONString(param));
        Result<CommonChatMessage> result = dongDongMsgQueryExport.queryMsgBymid(RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.rpc.message.impl.DongDongMessageExportRpcImpl.queryMsgBymid"), param);
        logger.info("DongDongMessageServiceImpl->queryMsgBymid,after,result:{}",  JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryMsgDesc", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgDesc(QueryMsgParam queryMsgParam) {
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        Result<List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage>> result;
        try{
            result = dongDongMsgQueryExport.queryMsgDesc( clientDTO, queryMsgParam );
            logger.info("DongDongMessageExportRpcImpl-->queryMsgDesc,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryMsgDescForIm", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> queryMsgDescForIm(QueryMsgParam queryMsgParam) {
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        Result<List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage>> result;
        try{
            result = dongDongMsgQueryExportForIm.queryMsgDesc( clientDTO, queryMsgParam );
            logger.info("DongDongMessageExportRpcImpl-->queryMsgDesc,result={}",JsonUtil.toJSONString(result));
        }catch (Throwable t){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if(result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())){
            logger.error("DongDongMessageExportRpcImpl-->queryMsgDesc,resultcode error");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_MESSAGE_EXCEPTION);
        }
        return result.getData();
    }

    @Override
    @JProfiler(jKey = "rpc-DongDongMessageServiceImpl.queryUserStatus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserStatusResult queryUserStatus(UserStatusParam userStatusParam) {
        if (Objects.isNull(userStatusParam) || StringUtils.isBlank(userStatusParam.getUserPin()) || StringUtils.isBlank(userStatusParam.getType())) {
            logger.error("DongDongMessageServiceImpl->queryUserStatus, param is null");
            return null;
        }
        RxClientDTO clientDTO = RxClientUtil.getRxClientDTO(null);
        logger.info("DongDongMessageServiceImpl->queryUserStatus,userStatusParam:{}", JsonUtil.toJSONString(userStatusParam));
        Result<UserStatusResult> userStatusResultResult = dongDongMsgQueryExport.queryUserStatus(clientDTO, userStatusParam);
        logger.info("DongDongMessageServiceImpl->queryUserStatus,result:{}", JsonUtil.toJSONString(userStatusResultResult));
        if (Objects.nonNull(userStatusResultResult) && DefaultErrorCode.SUCCESS.getCode().equals(userStatusResultResult.getCode())) {
            return userStatusResultResult.getData();
        }
        return null;
    }
}
