package com.daka.rocher.hateoas;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.hateoas.RepresentationModel;

@EqualsAndHashCode(callSuper = true)
@Data
public class DeleteResponse extends RepresentationModel<DeleteResponse> {
    // Getters
    private String message;
    private Long id;
    
    // Constructor, getters, setters
    public DeleteResponse(String message, Long id) {
        this.message = message;
        this.id = id;
    }
}