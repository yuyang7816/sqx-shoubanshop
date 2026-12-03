package com.sqx.app.welfare.task.domain.bo;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class WelfareTaskCategoryUpdateBo {

    @NotEmpty(message = "任务类型不能为空")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "任务类型编号不能为空")
        private Integer id;
        @NotBlank(message = "任务类型名称不能为空")
        private String name;
    }
}
