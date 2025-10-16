package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import org.apache.commons.collections.MapUtils;

import java.util.Objects;

/**
 * 获取卡片上所需要的信息
 *
 * @author pengdeman
 */
public interface GetCardInfoService {

    /**
     * 构建服务卡片信息
     *
     * @param submitOrderCardContext 服务卡片信息上下文
     * @param submitOrdersCardParam 获取提单卡片接口入参
     * @param cardConfigInfo 提单卡片配置信息
     */
    void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo);

    /**
     * 是否有执行结果
     * @param cardConfigInfo
     * @param paramName
     * @return
     */
    default boolean isHavaExecuteResult(SubmitOrderCardInfo cardConfigInfo,String paramName){
        if(MapUtils.isNotEmpty(cardConfigInfo.getParam())){
            String queryType = cardConfigInfo.getParam().get(paramName);
            // 查看上下文中有无
            return Objects.equals(QueryType.ONE.getName(), queryType) && Objects.nonNull(queryType);
        }
        return false;
    }

    enum QueryType{
        ONE("one","只查询一次"),
        ;

        private final String name;

        private final String desc;

        QueryType( String name, String desc) {
            this.name = name;
            this.desc = desc;
        }

        public String getName() {
            return name;
        }

        public String getDesc() {
            return desc;
        }
    }
}

