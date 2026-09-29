package com.manacommunity.api.retail.dto;

import com.manacommunity.common.enums.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
}

