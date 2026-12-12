-- =====================================================================
-- Blue Moon — schema nghiệp vụ BẢN NHÁP T03 cho PostgreSQL (04/12/2026)
-- Mục đích: hiện thực ERD-Blue-Moon.md §2 để M2/M3 review và dùng làm cơ sở
--           cho migration Flyway. CHƯA phải migration đã merge.
-- Gợi ý: M2 tách thành V2__core_residents.sql (căn hộ → xe → chỉ số),
--         M3 tách thành V3__billing.sql (loại thu → thanh toán).
-- CSDL: PostgreSQL 15+ (đã chạy thử trên PostgreSQL 16). Tên file giữ nguyên để không đổi đường dẫn.
-- Phụ thuộc: bảng app_users (V1 của M1, M1 sẽ chuyển V1 sang PostgreSQL riêng).
-- Tiền = BIGINT VND; số lượng/chỉ số = DECIMAL. Thời điểm = TIMESTAMPTZ (UTC).
-- Quy ước "đang hoạt động": active_to IS NULL; khi chuyển đi/kết thúc thì ghi active_to.
-- Extension btree_gist (trusted từ PG13) dùng cho ràng buộc EXCLUDE chống chồng hiệu lực đơn giá.
-- Mã trạng thái là chuỗi viết hoa không dấu để API/enum Java dùng chung.
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS btree_gist;

-- ---------- 1. Căn hộ, nhân khẩu, hộ cư trú ----------

CREATE TABLE apartments (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY,
    code        VARCHAR(20)  NOT NULL,
    building    VARCHAR(20),
    floor_no    INT          NOT NULL,
    area_m2     DECIMAL(8,2) NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'DANG_SU_DUNG',
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT pk_apartments PRIMARY KEY (id),
    CONSTRAINT uk_apartments_code UNIQUE (code),
    CONSTRAINT chk_apartments_area CHECK (area_m2 > 0),
    CONSTRAINT chk_apartments_status CHECK (status IN ('DANG_SU_DUNG', 'TRONG', 'NGUNG_SU_DUNG'))
);

CREATE TABLE persons (
    id                      BIGINT       GENERATED ALWAYS AS IDENTITY,
    full_name               VARCHAR(100) NOT NULL,
    alias_name              VARCHAR(100),
    date_of_birth           DATE         NOT NULL,
    gender                  VARCHAR(10)  NOT NULL,
    birthplace              VARCHAR(150),
    native_place            VARCHAR(150),
    ethnicity               VARCHAR(50),
    occupation              VARCHAR(100),
    workplace               VARCHAR(150),
    citizen_id              VARCHAR(12),
    citizen_id_issued_on    DATE,
    citizen_id_issued_place VARCHAR(150),
    previous_address        VARCHAR(255),
    created_at              TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT pk_persons PRIMARY KEY (id),
    -- UNIQUE cho phép nhiều NULL: CCCD là tùy chọn nhưng không trùng nếu có
    CONSTRAINT uk_persons_citizen_id UNIQUE (citizen_id),
    CONSTRAINT chk_persons_gender CHECK (gender IN ('NAM', 'NU', 'KHAC'))
);

CREATE TABLE apartment_owners (
    id           BIGINT GENERATED ALWAYS AS IDENTITY,
    apartment_id BIGINT NOT NULL,
    person_id    BIGINT NOT NULL,
    active_from  DATE   NOT NULL,
    active_to    DATE,
    CONSTRAINT pk_apartment_owners PRIMARY KEY (id),
    CONSTRAINT fk_owner_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_owner_person FOREIGN KEY (person_id) REFERENCES persons (id),
    CONSTRAINT uk_owner_period UNIQUE (apartment_id, person_id, active_from),
    CONSTRAINT chk_owner_dates CHECK (active_to IS NULL OR active_to >= active_from)
);

CREATE TABLE households (
    id           BIGINT      GENERATED ALWAYS AS IDENTITY,
    code         VARCHAR(20) NOT NULL,
    apartment_id BIGINT      NOT NULL,
    active_from  DATE        NOT NULL,
    active_to    DATE,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT pk_households PRIMARY KEY (id),
    CONSTRAINT uk_households_code UNIQUE (code),
    CONSTRAINT fk_household_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT chk_household_dates CHECK (active_to IS NULL OR active_to >= active_from)
);

CREATE TABLE household_members (
    id             BIGINT      GENERATED ALWAYS AS IDENTITY,
    household_id   BIGINT      NOT NULL,
    person_id      BIGINT      NOT NULL,
    relationship   VARCHAR(20) NOT NULL,
    residence_type VARCHAR(20) NOT NULL DEFAULT 'THUONG_TRU',
    active_from    DATE        NOT NULL,
    active_to      DATE,
    CONSTRAINT pk_household_members PRIMARY KEY (id),
    CONSTRAINT fk_member_household FOREIGN KEY (household_id) REFERENCES households (id),
    CONSTRAINT fk_member_person FOREIGN KEY (person_id) REFERENCES persons (id),
    CONSTRAINT uk_member_period UNIQUE (household_id, person_id, active_from),
    CONSTRAINT chk_member_relationship CHECK (relationship IN ('CHU_HO', 'VO_CHONG', 'CON', 'CHA_ME', 'ANH_CHI_EM', 'KHAC')),
    CONSTRAINT chk_member_residence CHECK (residence_type IN ('THUONG_TRU', 'TAM_TRU')),
    CONSTRAINT chk_member_dates CHECK (active_to IS NULL OR active_to >= active_from)
);

CREATE TABLE temporary_absences (
    id         BIGINT       GENERATED ALWAYS AS IDENTITY,
    person_id  BIGINT       NOT NULL,
    from_date  DATE         NOT NULL,
    to_date    DATE,
    reason     VARCHAR(255),
    created_by BIGINT       NOT NULL,
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT pk_temporary_absences PRIMARY KEY (id),
    CONSTRAINT fk_absence_person FOREIGN KEY (person_id) REFERENCES persons (id),
    CONSTRAINT fk_absence_user FOREIGN KEY (created_by) REFERENCES app_users (id),
    CONSTRAINT chk_absence_dates CHECK (to_date IS NULL OR to_date >= from_date)
);

CREATE TABLE vehicles (
    id           BIGINT      GENERATED ALWAYS AS IDENTITY,
    household_id BIGINT      NOT NULL,
    vehicle_type VARCHAR(10) NOT NULL,
    plate_number VARCHAR(20) NOT NULL,
    active_from  DATE        NOT NULL,
    active_to    DATE,
    CONSTRAINT pk_vehicles PRIMARY KEY (id),
    CONSTRAINT fk_vehicle_household FOREIGN KEY (household_id) REFERENCES households (id),
    CONSTRAINT chk_vehicle_type CHECK (vehicle_type IN ('XE_MAY', 'O_TO')),
    CONSTRAINT chk_vehicle_dates CHECK (active_to IS NULL OR active_to >= active_from)
);

-- ---------- 2. Loại thu, đơn giá, kỳ thu, chỉ số ----------

CREATE TABLE fee_types (
    id        BIGINT       GENERATED ALWAYS AS IDENTITY,
    code      VARCHAR(30)  NOT NULL,
    name      VARCHAR(150) NOT NULL,
    basis     VARCHAR(20)  NOT NULL,
    mandatory BOOLEAN      NOT NULL,
    vehicle_type VARCHAR(10),            -- chỉ với basis THEO_XE: mỗi loại xe là một loại thu
    active    BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_fee_types PRIMARY KEY (id),
    CONSTRAINT uk_fee_types_code UNIQUE (code),
    CONSTRAINT chk_fee_types_basis CHECK (basis IN ('THEO_NGUOI_NAM', 'THEO_DIEN_TICH', 'THEO_XE', 'THEO_CHI_SO', 'TU_NGUYEN')),
    CONSTRAINT chk_fee_types_vehicle CHECK ((basis = 'THEO_XE' AND vehicle_type IS NOT NULL AND vehicle_type IN ('XE_MAY', 'O_TO'))
                                         OR (basis <> 'THEO_XE' AND vehicle_type IS NULL))
);

CREATE TABLE fee_rates (
    id             BIGINT      GENERATED ALWAYS AS IDENTITY,
    fee_type_id    BIGINT      NOT NULL,
    unit           VARCHAR(20) NOT NULL,
    amount_vnd     BIGINT      NOT NULL,
    effective_from DATE        NOT NULL,
    effective_to   DATE,
    created_by     BIGINT      NOT NULL,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT pk_fee_rates PRIMARY KEY (id),
    CONSTRAINT fk_rate_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types (id),
    CONSTRAINT fk_rate_user FOREIGN KEY (created_by) REFERENCES app_users (id),
    CONSTRAINT uk_rate_start UNIQUE (fee_type_id, effective_from),
    -- FR-07: hai khoảng hiệu lực của cùng loại thu không được chồng nhau (effective_to NULL = vô hạn)
    CONSTRAINT ex_rate_overlap EXCLUDE USING gist (
        fee_type_id WITH =,
        daterange(effective_from, effective_to, '[]') WITH &&
    ),
    CONSTRAINT chk_rate_amount CHECK (amount_vnd >= 0),
    CONSTRAINT chk_rate_unit CHECK (unit IN ('VND_NGUOI_THANG', 'VND_M2_THANG', 'VND_XE_THANG', 'VND_KWH', 'VND_M3')),
    CONSTRAINT chk_rate_dates CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE TABLE billing_periods (
    id                   BIGINT       GENERATED ALWAYS AS IDENTITY,
    name                 VARCHAR(150) NOT NULL,
    period_type          VARCHAR(20)  NOT NULL,
    starts_on            DATE         NOT NULL,
    ends_on              DATE         NOT NULL,
    billing_year         SMALLINT     NOT NULL,
    min_contribution_vnd BIGINT,
    status               VARCHAR(10)  NOT NULL DEFAULT 'MO',
    created_by           BIGINT       NOT NULL,
    created_at           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT pk_billing_periods PRIMARY KEY (id),
    CONSTRAINT uk_billing_periods_name UNIQUE (name),
    CONSTRAINT fk_period_user FOREIGN KEY (created_by) REFERENCES app_users (id),
    CONSTRAINT chk_period_type CHECK (period_type IN ('THANG', 'NAM', 'DOT_DONG_GOP')),
    CONSTRAINT chk_period_status CHECK (status IN ('MO', 'DONG')),
    CONSTRAINT chk_period_dates CHECK (ends_on >= starts_on),
    CONSTRAINT chk_period_min CHECK (min_contribution_vnd IS NULL OR min_contribution_vnd >= 0)
);

CREATE TABLE meter_readings (
    id             BIGINT        GENERATED ALWAYS AS IDENTITY,
    apartment_id   BIGINT        NOT NULL,
    fee_type_id    BIGINT        NOT NULL,
    period_id      BIGINT        NOT NULL,
    previous_value DECIMAL(12,2) NOT NULL,
    current_value  DECIMAL(12,2) NOT NULL,
    read_on        DATE          NOT NULL,
    recorded_by    BIGINT        NOT NULL,
    created_at     TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT pk_meter_readings PRIMARY KEY (id),
    CONSTRAINT fk_reading_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_reading_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types (id),
    CONSTRAINT fk_reading_period FOREIGN KEY (period_id) REFERENCES billing_periods (id),
    CONSTRAINT fk_reading_user FOREIGN KEY (recorded_by) REFERENCES app_users (id),
    CONSTRAINT uk_reading_once UNIQUE (apartment_id, fee_type_id, period_id),
    CONSTRAINT chk_reading_values CHECK (previous_value >= 0 AND current_value >= previous_value)
);

-- ---------- 3. Lập khoản phải thu ----------

-- Một "lần lập" cho (kỳ, loại thu). run_seq = 1 là lần lập chính → UNIQUE chặn lập trùng (FR-20).
-- run_seq > 1 chỉ dùng cho vệ sinh (lần bổ sung ngày 28 / chuyển đi) — kiểm tra ở service.
CREATE TABLE charge_runs (
    id          BIGINT      GENERATED ALWAYS AS IDENTITY,
    period_id   BIGINT      NOT NULL,
    fee_type_id BIGINT      NOT NULL,
    run_seq     INT         NOT NULL,
    run_kind    VARCHAR(20) NOT NULL,
    run_on      DATE        NOT NULL,
    created_by  BIGINT      NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT pk_charge_runs PRIMARY KEY (id),
    CONSTRAINT fk_run_period FOREIGN KEY (period_id) REFERENCES billing_periods (id),
    CONSTRAINT fk_run_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types (id),
    CONSTRAINT fk_run_user FOREIGN KEY (created_by) REFERENCES app_users (id),
    CONSTRAINT uk_run_seq UNIQUE (period_id, fee_type_id, run_seq),
    CONSTRAINT chk_run_seq CHECK (run_seq >= 1),
    CONSTRAINT chk_run_kind CHECK (run_kind IN ('CHINH', 'BO_SUNG_NGAY_28', 'CHUYEN_DI', 'DONG_GOP'))
);

CREATE TABLE charges (
    id                     BIGINT        GENERATED ALWAYS AS IDENTITY,
    charge_run_id          BIGINT        NOT NULL,
    household_id           BIGINT        NOT NULL,
    period_id              BIGINT        NOT NULL, -- lặp từ charge_runs để lọc/thống kê nhanh
    fee_type_id            BIGINT        NOT NULL, -- lặp từ charge_runs
    fee_rate_id            BIGINT,                 -- NULL với đóng góp
    meter_reading_id       BIGINT,                 -- chỉ có với điện/nước
    quantity               DECIMAL(12,2) NOT NULL, -- số người / m² / số xe / số kWh-m³ / 1
    months                 SMALLINT      NOT NULL DEFAULT 1,
    unit_rate_snapshot_vnd BIGINT        NOT NULL,
    amount_due_vnd         BIGINT        NOT NULL,
    status                 VARCHAR(10)   NOT NULL DEFAULT 'CHUA_NOP',
    version                INT           NOT NULL DEFAULT 0, -- optimistic lock khi xác nhận thanh toán
    created_at             TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CONSTRAINT pk_charges PRIMARY KEY (id),
    CONSTRAINT fk_charge_run FOREIGN KEY (charge_run_id) REFERENCES charge_runs (id),
    CONSTRAINT fk_charge_household FOREIGN KEY (household_id) REFERENCES households (id),
    CONSTRAINT fk_charge_period FOREIGN KEY (period_id) REFERENCES billing_periods (id),
    CONSTRAINT fk_charge_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types (id),
    CONSTRAINT fk_charge_rate FOREIGN KEY (fee_rate_id) REFERENCES fee_rates (id),
    CONSTRAINT fk_charge_reading FOREIGN KEY (meter_reading_id) REFERENCES meter_readings (id),
    CONSTRAINT uk_charge_run_household UNIQUE (charge_run_id, household_id),
    CONSTRAINT uk_charge_reading UNIQUE (meter_reading_id),
    CONSTRAINT chk_charge_values CHECK (quantity >= 0 AND months >= 1 AND unit_rate_snapshot_vnd >= 0 AND amount_due_vnd >= 0),
    CONSTRAINT chk_charge_status CHECK (status IN ('CHUA_NOP', 'DA_NOP'))
);

-- Dòng chi tiết phí vệ sinh theo người: UNIQUE (người, loại thu, năm) để không tính 2 lần (BR-01).
CREATE TABLE charge_persons (
    id             BIGINT   GENERATED ALWAYS AS IDENTITY,
    charge_id      BIGINT   NOT NULL,
    person_id      BIGINT   NOT NULL,
    fee_type_id    BIGINT   NOT NULL,
    billing_year   SMALLINT NOT NULL,
    amount_due_vnd BIGINT   NOT NULL,
    CONSTRAINT pk_charge_persons PRIMARY KEY (id),
    CONSTRAINT fk_cp_charge FOREIGN KEY (charge_id) REFERENCES charges (id),
    CONSTRAINT fk_cp_person FOREIGN KEY (person_id) REFERENCES persons (id),
    CONSTRAINT fk_cp_fee_type FOREIGN KEY (fee_type_id) REFERENCES fee_types (id),
    CONSTRAINT uk_cp_person_year UNIQUE (person_id, fee_type_id, billing_year),
    CONSTRAINT chk_cp_amount CHECK (amount_due_vnd >= 0)
);

-- ---------- 4. Thanh toán ----------

CREATE TABLE payments (
    id             BIGINT       GENERATED ALWAYS AS IDENTITY,
    household_id   BIGINT       NOT NULL,
    amount_vnd     BIGINT       NOT NULL,
    method         VARCHAR(10)  NOT NULL DEFAULT 'QR',
    bank_reference VARCHAR(100),
    received_on    DATE         NOT NULL,
    status         VARCHAR(15)  NOT NULL DEFAULT 'DA_XAC_NHAN',
    confirmed_by   BIGINT       NOT NULL,
    confirmed_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    void_reason    VARCHAR(255),
    voided_by      BIGINT,
    voided_at      TIMESTAMPTZ,
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT fk_payment_household FOREIGN KEY (household_id) REFERENCES households (id),
    CONSTRAINT fk_payment_confirmed_by FOREIGN KEY (confirmed_by) REFERENCES app_users (id),
    CONSTRAINT fk_payment_voided_by FOREIGN KEY (voided_by) REFERENCES app_users (id),
    CONSTRAINT chk_payment_amount CHECK (amount_vnd > 0),
    CONSTRAINT chk_payment_method CHECK (method IN ('QR')),
    CONSTRAINT chk_payment_status CHECK (status IN ('DA_XAC_NHAN', 'DA_HUY')),
    CONSTRAINT chk_payment_void CHECK (status = 'DA_XAC_NHAN' OR (void_reason IS NOT NULL AND voided_by IS NOT NULL))
);

-- Không trả một phần: amount_vnd = charges.amount_due_vnd; tổng các dòng = payments.amount_vnd (kiểm ở service).
CREATE TABLE payment_allocations (
    payment_id BIGINT NOT NULL,
    charge_id  BIGINT NOT NULL,
    amount_vnd BIGINT NOT NULL,
    CONSTRAINT pk_payment_allocations PRIMARY KEY (payment_id, charge_id),
    CONSTRAINT fk_alloc_payment FOREIGN KEY (payment_id) REFERENCES payments (id),
    CONSTRAINT fk_alloc_charge FOREIGN KEY (charge_id) REFERENCES charges (id),
    CONSTRAINT chk_alloc_amount CHECK (amount_vnd > 0)
);

-- ---------- 5. Ràng buộc "đang hoạt động" (partial unique index) ----------

-- FR-04 [Đề xuất Q3]: mỗi căn hộ tối đa một hộ đang ở
CREATE UNIQUE INDEX ux_households_one_active ON households (apartment_id) WHERE active_to IS NULL;
-- UC-04: một người chỉ thuộc một hộ đang hoạt động
CREATE UNIQUE INDEX ux_members_person_active ON household_members (person_id) WHERE active_to IS NULL;
-- UC-04: mỗi hộ có tối đa một chủ hộ đang hoạt động ("ít nhất một" vẫn kiểm tra ở service)
CREATE UNIQUE INDEX ux_members_one_head ON household_members (household_id) WHERE relationship = 'CHU_HO' AND active_to IS NULL;
-- Không ghi trùng quan hệ sở hữu đang hiệu lực
CREATE UNIQUE INDEX ux_owners_active ON apartment_owners (apartment_id, person_id) WHERE active_to IS NULL;

-- ---------- 6. Index cho lọc/join thường dùng ----------

CREATE INDEX ix_households_apartment ON households (apartment_id, active_to);
CREATE INDEX ix_members_person ON household_members (person_id, active_to);
CREATE INDEX ix_members_household ON household_members (household_id, active_to);
CREATE INDEX ix_owners_person ON apartment_owners (person_id);
CREATE INDEX ix_vehicles_household ON vehicles (household_id, active_to);
CREATE INDEX ix_vehicles_plate ON vehicles (plate_number);
CREATE INDEX ix_persons_name ON persons (full_name);
CREATE INDEX ix_charges_period ON charges (period_id, fee_type_id, status);
CREATE INDEX ix_charges_household ON charges (household_id, status);
CREATE INDEX ix_alloc_charge ON payment_allocations (charge_id);
CREATE INDEX ix_payments_household ON payments (household_id, status);

-- ---------- 7. Dữ liệu danh mục (seed) — giá DEMO theo BR-03, KHÔNG phải biểu phí chính thức ----------
-- Đơn giá (fee_rates) cần created_by → chèn bằng script seed sau khi có tài khoản admin, ví dụ:
--   VE_SINH  6000 VND_NGUOI_THANG · DICH_VU 10000 VND_M2_THANG · QUAN_LY 7000 VND_M2_THANG
--   GUI_XE_MAY 70000 VND_XE_THANG · GUI_O_TO 1200000 VND_XE_THANG
--   DIEN/NUOC: nhóm cấu hình (chưa chốt — SRS Q7)

INSERT INTO fee_types (code, name, basis, mandatory, vehicle_type) VALUES
    ('VE_SINH',    'Phí vệ sinh',           'THEO_NGUOI_NAM', TRUE,  NULL),
    ('DICH_VU',    'Phí dịch vụ chung cư',  'THEO_DIEN_TICH', TRUE,  NULL),
    ('QUAN_LY',    'Phí quản lý chung cư',  'THEO_DIEN_TICH', TRUE,  NULL),
    ('GUI_XE_MAY', 'Phí gửi xe máy',        'THEO_XE',        TRUE,  'XE_MAY'),
    ('GUI_O_TO',   'Phí gửi ô tô',          'THEO_XE',        TRUE,  'O_TO'),
    ('DIEN',       'Tiền điện',             'THEO_CHI_SO',    TRUE,  NULL),
    ('NUOC',       'Tiền nước',             'THEO_CHI_SO',    TRUE,  NULL),
    ('DONG_GOP',   'Đóng góp tự nguyện',    'TU_NGUYEN',      FALSE, NULL);
