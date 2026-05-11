package com.creator.dto.creator;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class CreatorApplyRequest {

    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 50, message = "真实姓名长度不能超过50个字符")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    @Size(max = 30, message = "身份证号长度不能超过30个字符")
    private String idCard;

    @NotBlank(message = "创作领域不能为空")
    @Size(max = 50, message = "创作领域长度不能超过50个字符")
    private String category;

    @NotBlank(message = "简介不能为空")
    @Size(max = 500, message = "简介长度不能超过500个字符")
    private String introduction;

    @NotBlank(message = "申请理由不能为空")
    @Size(max = 500, message = "申请理由长度不能超过500个字符")
    private String applyReason;
}
