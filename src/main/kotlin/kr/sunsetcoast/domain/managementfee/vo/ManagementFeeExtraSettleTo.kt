package kr.sunsetcoast.domain.managementfee.vo

/** 손님에게 받은 추가요금이 누구 몫인지 */
enum class ManagementFeeExtraSettleTo {
    /** 현장 사장님 몫. 관리비와 함께 현장에 이체한다 */
    SITE,

    /** 우리 몫. 매출에 더하고 현장에 이체하지 않는다 */
    US,
}
