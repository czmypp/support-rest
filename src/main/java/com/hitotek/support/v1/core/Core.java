package com.hitotek.support.v1.core;

import com.hitotek.support.v1.factory.DataFactory;
import core.Data;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 4everlynn
 * @version V1.0
 * @date 2020-06-09
 */
public class Core {
    /**
     * 校验对象入参是否符合预期
     *
     * @param result 结果
     * @return ResponseEntity
     */
    public static ResponseEntity<Data> verify(BindingResult result) {
        List<FieldError> errors = result.getFieldErrors();
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(DataFactory.createFail()
                        .plugin()
                        .message(errors
                                .stream()
                                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                .collect(Collectors.joining(",")))
                        .attach());
    }

}
