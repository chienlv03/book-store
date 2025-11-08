package com.chien.event;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookEvent {
    private String isbn;
    private String action; // CREATED, DELETED
}
