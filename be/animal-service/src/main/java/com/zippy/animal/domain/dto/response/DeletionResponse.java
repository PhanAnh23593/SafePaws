package com.zippy.animal.domain.dto.response;

import com.zippy.animal.domain.enums.DeletionAction;

/** Preview is advisory; DELETE checks dependencies again in the transaction. */
public record DeletionResponse(String maDongVat, String ten, DeletionAction action) {}
