-- 온수 사용: 풀빌라 손님이 현장에서 온수를 쓰면 현장에 요금을 내고, 그 돈은 우리가 현장에서 받는다.
-- 관리비 지급액(관리비 + 추가요금)과는 따로 '받을 돈'으로 관리한다. 금액은 직접 입력 (보통 80,000원).
ALTER TABLE management_fees
    ADD COLUMN hot_water_amount      DECIMAL(15, 2) NULL AFTER verified_by,
    ADD COLUMN hot_water_memo        VARCHAR(255)   NULL AFTER hot_water_amount,
    ADD COLUMN hot_water_received_at DATETIME       NULL AFTER hot_water_memo,
    ADD COLUMN hot_water_received_by BIGINT         NULL AFTER hot_water_received_at;
