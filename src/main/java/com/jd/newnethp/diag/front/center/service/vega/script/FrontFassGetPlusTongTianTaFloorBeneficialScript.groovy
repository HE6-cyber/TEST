package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 老的plus通天塔楼层获取用户plus权益信息
 * 这个接口是24年plus权益升级后为了兼容老通天塔楼层做的，新楼层上线后就可以废弃
 * 20241212更新注释，连续90天无调用量
 * @author zhangyafeng1
 * @date 2023-12-26 14:45
 */
class FrontFassGetPlusTongTianTaFloorBeneficialScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetPlusTongTianTaFloorBeneficialScript.class);

    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetPlusTongTianTaFloorBeneficialScript->run,binding:{}", JsonUtil.toJSONString(binding));
        String userPin = binding.getVariable("pin") as String;
        if (StringUtil.isBlank(userPin)) {
            return new HashMap();
        }
        List<UserServicePackageAllFieldDTO> list = queryPlusRights(userPin);
        // 开始对出参进行处理，要求只保留一条人医极速权益和一条宠医权益，量表权益删除不返回，人医极速权益一共4条，删除3条保留1条，每条权益都一样，保留哪条都行
        if (CollectionUtil.isNotEmpty(list)) {
            for (UserServicePackageAllFieldDTO dto : list) {
                if (Objects.nonNull(dto) && CollectionUtil.isNotEmpty(dto.getRightItems())) {
                    boolean fastDeleted = false;
                    for (int i=0; i<dto.getRightItems().size(); i++) {
                        UserRightItemAllFieldDTO itemDto = dto.getRightItems().get(i);
                        if (Objects.equals(itemDto.getBusinessType(), Integer.valueOf(103))) {
                            // 这条是量表权益，将其移除
                            dto.getRightItems().remove(i);
                            i --;
                        }
                        if (Objects.equals(itemDto.getBusinessType(), Integer.valueOf(405))) {
                            if (fastDeleted) {
                                // fastDeleted == true说明已经保留了一条人医极速权益，这条可以删除了
                                dto.getRightItems().remove(i);
                                i --;
                            } else {
                                // 标识置为true，保留这条，同时给赋两个值，一个是背景图片，一个是跳转链接
                                fastDeleted = true;
                                itemDto.setRichTxt("<p><img src=\"//img30.360buyimg.com/medicalbeauty/jfs/t1/237445/24/9022/376224/65896cdaF371ee273/0cec66697bdac3ef.png\"/></p>")
                                itemDto.setSkipUrl(
                                        "{\"id\":131944753397786,\"name\":\"plus极速图文\",\"url\":\"https://m.healthjd.com/s/preInquiryNew?hy_entry=PLUSrights_QuickAnswer&noClear=true&quickAnswer=true&sourceId=1\"}");
                            }
                        }
                    }
                }
            }
        }
        Map map = new HashMap();
        map.put("rightList", list);
        return map
    }


    /**
     * rpc查询用户plus服务包
     * @param userPin
     * @return
     */
    private List<UserServicePackageAllFieldDTO> queryPlusRights(String userPin) {
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();

        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        param.setUserPin(userPin);
        param.setIsQueryVirtualRight(Boolean.TRUE)
        param.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        List<UserServicePackageAllFieldDTO> list =  userAccountForAppRpc.queryBeneficialListWithPackage(param);
        return list;
    }
}
