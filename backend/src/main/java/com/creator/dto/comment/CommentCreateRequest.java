package com.creator.dto.comment;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class CommentCreateRequest {

    @NotNull(message = "作品ID不能为空")
    private Long workId;

    private Long parentId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论长度不能超过500个字符")
    private String content;
}
