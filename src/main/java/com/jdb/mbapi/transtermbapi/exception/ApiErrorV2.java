package com.jdb.mbapi.transtermbapi.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ApiErrorV2 {

    private ApiErrorV2Model error;

    public static ApiErrorV2 of(ApiErrorV2Model model) {
        return new ApiErrorV2(model);
    }
}
