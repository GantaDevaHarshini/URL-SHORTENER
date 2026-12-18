-- Reference DDL (Hibernate creates this automatically with ddl-auto=update)
CREATE DATABASE IF NOT EXISTS url_shortener;
USE url_shortener;

CREATE TABLE IF NOT EXISTS links (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_url     VARCHAR(2048) NOT NULL,
    short_code       VARCHAR(12)   NULL,
    created_at       DATETIME(6)   NOT NULL,
    expires_at       DATETIME(6)   NULL,
    click_count      BIGINT        NOT NULL DEFAULT 0,
    last_accessed_at DATETIME(6)   NULL,
    UNIQUE INDEX idx_links_short_code (short_code)
);
