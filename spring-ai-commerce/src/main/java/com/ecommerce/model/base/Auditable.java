package com.ecommerce.model.base;

import java.time.OffsetDateTime;

public interface Auditable {
    void setCreatedDate(OffsetDateTime createdDate);
    void setCreatedBy(String createdBy);
    void setLastModifiedDate(OffsetDateTime lastModifiedDate);
    void setLastModifiedBy(String lastModifiedBy);
}
