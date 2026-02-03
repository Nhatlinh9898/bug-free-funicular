-- Employee timekeeping records
CREATE TABLE employee_timekeeping (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    check_in_time TIMESTAMP NOT NULL,
    check_out_time TIMESTAMP,
    work_date DATE NOT NULL,
    total_hours DECIMAL(5,2),
    status VARCHAR(20) NOT NULL, -- ON_TIME, LATE, EARLY_LEAVE, ABSENT, HOLIDAY, LEAVE
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_employee_timekeeping_employee FOREIGN KEY (employee_id) REFERENCES users(id),
    CONSTRAINT fk_employee_timekeeping_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Leave requests
CREATE TABLE leave_requests (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type VARCHAR(50) NOT NULL, -- ANNUAL_LEAVE, SICK_LEAVE, UNPAID_LEAVE, etc.
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason TEXT,
    status VARCHAR(20) NOT NULL, -- PENDING, APPROVED, REJECTED
    approved_by BIGINT,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_leave_employee FOREIGN KEY (employee_id) REFERENCES users(id),
    CONSTRAINT fk_leave_approved_by FOREIGN KEY (approved_by) REFERENCES users(id)
);

-- Salary structure
CREATE TABLE salary_structures (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    basic_salary DECIMAL(15,2) NOT NULL,
    allowance DECIMAL(15,2) DEFAULT 0,
    bonus DECIMAL(15,2) DEFAULT 0,
    tax_rate DECIMAL(5,2) DEFAULT 0,
    insurance_rate DECIMAL(5,2) DEFAULT 0,
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_salary_employee FOREIGN KEY (employee_id) REFERENCES users(id),
    CONSTRAINT fk_salary_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Payroll periods
CREATE TABLE payroll_periods (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- DRAFT, PROCESSING, COMPLETED, PAID
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_payroll_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Payroll details
CREATE TABLE payroll_details (
    id BIGSERIAL PRIMARY KEY,
    payroll_period_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    basic_salary DECIMAL(15,2) NOT NULL,
    actual_work_days DECIMAL(5,2) NOT NULL,
    total_work_days DECIMAL(5,2) NOT NULL,
    overtime_hours DECIMAL(5,2) DEFAULT 0,
    overtime_pay DECIMAL(15,2) DEFAULT 0,
    allowance DECIMAL(15,2) DEFAULT 0,
    bonus DECIMAL(15,2) DEFAULT 0,
    late_minutes INT DEFAULT 0,
    late_deduction DECIMAL(15,2) DEFAULT 0,
    tax_amount DECIMAL(15,2) DEFAULT 0,
    insurance_amount DECIMAL(15,2) DEFAULT 0,
    other_deductions DECIMAL(15,2) DEFAULT 0,
    other_benefits DECIMAL(15,2) DEFAULT 0,
    net_salary DECIMAL(15,2) NOT NULL,
    payment_date DATE,
    payment_method VARCHAR(50),
    status VARCHAR(20) NOT NULL, -- DRAFT, CONFIRMED, PAID, CANCELLED
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_payroll_detail_period FOREIGN KEY (payroll_period_id) REFERENCES payroll_periods(id),
    CONSTRAINT fk_payroll_detail_employee FOREIGN KEY (employee_id) REFERENCES users(id),
    CONSTRAINT fk_payroll_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Email templates for payroll notifications
CREATE TABLE email_templates (
    id BIGSERIAL PRIMARY KEY,
    template_key VARCHAR(100) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    variables TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_email_template_key UNIQUE (template_key)
);

-- Email queue for sending notifications
CREATE TABLE email_queue (
    id BIGSERIAL PRIMARY KEY,
    recipient_email VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, SENT, FAILED
    retry_count INT DEFAULT 0,
    last_attempt_at TIMESTAMP,
    error_message TEXT,
    sent_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_employee_timekeeping_employee_date ON employee_timekeeping(employee_id, work_date);
CREATE INDEX idx_leave_requests_employee_date ON leave_requests(employee_id, start_date, end_date);
CREATE INDEX idx_payroll_details_period_employee ON payroll_details(payroll_period_id, employee_id);
CREATE INDEX idx_email_queue_status_created ON email_queue(status, created_at);
