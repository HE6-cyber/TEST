package com.jd.newnethp.diag.front.center.service.commoncomponent;

/**
 * 组件属性
 * @author zhangkai317
 */
public interface CommonComponentAttribute {
    String id();

    String name();

    String desc();

    ComponentType componentType();




    enum ComponentType{
        CODE_COMPONENT(1,"代码开发的组件"),
        VIRTUAL_COMPONENT(2,"虚拟组件"),
        ;

        private final Integer type;

        private final String desc;

        ComponentType( Integer type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }

        public String getDesc() {
            return desc;
        }
    }
}
