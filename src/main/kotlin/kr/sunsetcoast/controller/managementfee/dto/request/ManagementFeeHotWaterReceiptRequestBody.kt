package kr.sunsetcoast.controller.managementfee.dto.request

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "온수 요금 받음 표시")
data class ManagementFeeHotWaterReceiptRequestBody(
    @field:Schema(description = "관리비 ID 목록", example = "[12]")
    val ids: List<Long>,
    @field:Schema(description = "true: 현장에서 받음, false: 받음 취소", example = "true")
    val received: Boolean,
)
