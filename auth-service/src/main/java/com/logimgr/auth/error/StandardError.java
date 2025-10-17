package com.logimgr.auth.error;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StandardError {
    private static final long serialVersionUID = 0L;
    private String message;

    public StandardError(String message) {
        super();
        this.message = message;
    }
}
