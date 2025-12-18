package com.natwest.apitest.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Item {
    private String name;
    private ItemData data;
}
