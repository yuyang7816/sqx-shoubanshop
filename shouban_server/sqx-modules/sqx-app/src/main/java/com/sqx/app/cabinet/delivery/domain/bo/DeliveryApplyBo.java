package com.sqx.app.cabinet.delivery.domain.bo;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.sqx.app.cabinet.delivery.support.FlexibleLongListDeserializer;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class DeliveryApplyBo {
    @NotEmpty(message = "请选择赏品")
    @JsonDeserialize(using = FlexibleLongListDeserializer.class)
    private List<Long> itemIds;
    @NotNull(message = "请选择收货地址")
    private Long addressId;
}
