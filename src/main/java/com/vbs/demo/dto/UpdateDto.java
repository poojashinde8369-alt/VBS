package com.vbs.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.internal.build.AllowNonPortable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDto {
    int id;
    String key;
    String value;

}
