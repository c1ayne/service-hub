CREATE TABLE requests (
                          id BIGSERIAL PRIMARY KEY,
                          service_id BIGINT NOT NULL,
                          requester_id BIGINT NOT NULL,
                          message TEXT,
                          status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP,
                          CONSTRAINT fk_requests_service FOREIGN KEY (service_id) REFERENCES services (id) ON DELETE CASCADE
);

CREATE INDEX idx_requests_requester ON requests(requester_id);
CREATE INDEX idx_requests_service ON requests(service_id);