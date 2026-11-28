CREATE TABLE supplier_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL,
    created_by BIGINT NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_updated_by BIGINT NOT NULL,

    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,

    CONSTRAINT uk_supplier_categories_code
        UNIQUE (code),

    INDEX idx_supplier_categories_name (name),
    INDEX idx_supplier_categories_active (is_active)
);


CREATE TABLE supplier_category_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    supplier_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL,
    created_by BIGINT NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_updated_by BIGINT NOT NULL,

    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,

    CONSTRAINT fk_supplier_category_assignments_supplier
        FOREIGN KEY (supplier_id)
            REFERENCES suppliers (id),

    CONSTRAINT fk_supplier_category_assignments_category
        FOREIGN KEY (category_id)
            REFERENCES supplier_categories (id),

    CONSTRAINT uk_supplier_category_assignments_supplier_category
        UNIQUE (supplier_id, category_id),

    INDEX idx_supplier_category_assignments_category_id (category_id)
);
