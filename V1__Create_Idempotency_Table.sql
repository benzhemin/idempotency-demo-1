-- Create idempotency records table for storing cached responses
CREATE TABLE idempotency_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    request_method VARCHAR(10) NOT NULL,
    request_path VARCHAR(512) NOT NULL,
    response_status INT NOT NULL,
    response_body TEXT,
    response_headers TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100) DEFAULT 'system',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for efficient queries
CREATE INDEX idx_idempotency_key ON idempotency_records(idempotency_key);
CREATE INDEX idx_expires_at ON idempotency_records(expires_at);
CREATE INDEX idx_created_at ON idempotency_records(created_at);

-- Create index for cleanup queries
CREATE INDEX idx_expires_before ON idempotency_records(expires_at) WHERE expires_at < CURRENT_TIMESTAMP;
