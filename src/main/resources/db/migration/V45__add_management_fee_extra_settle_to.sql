-- 추가요금의 정산 대상. SITE: 현장 사장님 몫(관리비와 같이 이체), US: 우리 몫(매출에 더하고 이체하지 않음).
-- 지금까지 적은 추가요금은 모두 현장에 이체하는 돈이라 SITE.
ALTER TABLE management_fee_extras
    ADD COLUMN settle_to VARCHAR(10) NOT NULL DEFAULT 'SITE' AFTER item;
