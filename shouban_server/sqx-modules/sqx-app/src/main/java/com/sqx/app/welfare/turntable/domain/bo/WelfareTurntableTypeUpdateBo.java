package com.sqx.app.welfare.turntable.domain.bo;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class WelfareTurntableTypeUpdateBo {

    @NotEmpty(message = "转盘类型不能为空")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "转盘类型编号不能为空")
        private Integer id;
        @NotBlank(message = "转盘类型名称不能为空")
        private String name;
    }
}
