package com.sqx.app.cabinet.bag.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class CabinetMoveToDemonBo {
    @NotEmpty(message = "请选择赏品")
    private List<Long> itemIds;
}
