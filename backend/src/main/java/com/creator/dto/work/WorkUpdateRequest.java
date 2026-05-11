package com.creator.dto.work;

import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class WorkUpdateRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 10000, message = "内容长度不能超过10000个字符")
    private String content;

    @Size(max = 255, message = "封面链接长度不能超过255个字符")
    private String coverUrl;

    @Size(max = 255, message = "媒体链接长度不能超过255个字符")
    private String mediaUrl;

    @Max(value = 1, message = "媒体类型不合法")
    private Integer mediaType;

    @NotNull(message = "请指定是否付费")
    @Max(value = 1, message = "付费类型不合法")
    private Integer isPaid;

    @DecimalMin(value = "0.00", inclusive = true, message = "价格不能小于0")
    private BigDecimal price;

    @AssertTrue(message = "付费作品价格必须大于0，免费作品价格必须为0")
    public boolean isPriceRuleValid() {
        if (isPaid == null) {
            return true;
        }
        if (isPaid == 1) {
            return price != null && price.compareTo(BigDecimal.ZERO) > 0;
        }
        return price == null || price.compareTo(BigDecimal.ZERO) == 0;
    }
}
