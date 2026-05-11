package com.creator.dto.tip;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class TipCreateRequest {

    @NotNull(message = "创作者ID不能为空")
    private Long creatorId;

    private Long workId;

    @NotNull(message = "打赏金额不能为空")
    @DecimalMin(value = "0.01", inclusive = true, message = "打赏金额必须大于0")
    private BigDecimal amount;

    @Size(max = 255, message = "留言长度不能超过255个字符")
    private String message;
}
