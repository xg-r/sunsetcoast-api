package kr.sunsetcoast.controller.managementfee.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

@Schema(description = "풀빌라 온수 사용")
data class ManagementFeeHotWaterRequestBody(
    @field:Schema(description = "온수 사용 요금. null이면 온수 안 씀으로 지운다", nullable = true, example = "80000")
    val amount: BigDecimal?,
    @field:Schema(description = "메모", nullable = true, example = "2박 모두 사용")
    val memo: String? = null,
)
