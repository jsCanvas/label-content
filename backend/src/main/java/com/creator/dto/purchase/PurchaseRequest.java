package com.creator.dto.purchase;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PurchaseRequest {

    @NotNull(message = "作品ID不能为空")
    private Long workId;
}
