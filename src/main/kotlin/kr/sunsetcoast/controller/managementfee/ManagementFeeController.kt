package kr.sunsetcoast.controller.managementfee

import kr.sunsetcoast.config.security.CurrentUser
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeExtrasRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeHotWaterReceiptRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeHotWaterRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeOverrideRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeePaymentRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeRoomChangeRequestBody
import kr.sunsetcoast.controller.managementfee.dto.request.ManagementFeeVerificationRequestBody
import kr.sunsetcoast.controller.managementfee.dto.response.ManagementFeeResponseBody
import kr.sunsetcoast.controller.managementfee.dto.response.MonthlyManagementFeeResponseBody
import kr.sunsetcoast.controller.managementfee.dto.response.PaidManagementFeeSummaryResponseBody
import kr.sunsetcoast.controller.staycalendar.dto.response.RecalculateResponseBody
import kr.sunsetcoast.domain.managementfee.entity.ManagementFeeEntity
import kr.sunsetcoast.domain.managementfee.service.ManagementFeeService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.YearMonth

@RestController
@RequestMapping("/management-fees")
class ManagementFeeController(
    private val managementFeeService: ManagementFeeService,
) : ManagementFeeControllerDocs {
    @GetMapping(version = "1.0")
    override fun getMonthly(
        @RequestParam(required = false) propertyId: Long?,
        @RequestParam(required = false) businessOwnerId: Long?,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") month: YearMonth,
    ): MonthlyManagementFeeResponseBody {
        val fees = managementFeeService.findMonthly(propertyId, businessOwnerId, month)
        return MonthlyManagementFeeResponseBody.from(propertyId, businessOwnerId, month, fees, managementFeeService.revenueOf(fees))
    }

    @PutMapping("/{id}/room-change", version = "1.0")
    override fun changeRoom(
        @PathVariable id: Long,
        @RequestBody body: ManagementFeeRoomChangeRequestBody,
    ): ManagementFeeResponseBody {
        val fee = managementFeeService.changeRoom(id, body.roomId, body.difference, body.memo)
        return ManagementFeeResponseBody.from(fee, managementFeeService.revenueOf(listOf(fee))[fee.id])
    }

    @PutMapping("/{id}/extras", version = "1.0")
    override fun replaceExtras(
        @PathVariable id: Long,
        @RequestBody body: ManagementFeeExtrasRequestBody,
    ): ManagementFeeResponseBody {
        val fee = managementFeeService.replaceExtras(id, body.extras.map { it.toInput() })
        return ManagementFeeResponseBody.from(fee, managementFeeService.revenueOf(listOf(fee))[fee.id])
    }

    @PutMapping("/{id}/hot-water", version = "1.0")
    override fun changeHotWater(
        @PathVariable id: Long,
        @RequestBody body: ManagementFeeHotWaterRequestBody,
    ): ManagementFeeResponseBody = withRevenue(listOf(managementFeeService.changeHotWater(id, body.amount, body.memo))).single()

    @PostMapping("/hot-water/receipts", version = "1.0")
    override fun markHotWaterReceived(@RequestBody body: ManagementFeeHotWaterReceiptRequestBody): List<ManagementFeeResponseBody> =
        withRevenue(managementFeeService.markHotWaterReceived(body.ids, body.received, CurrentUser.get()?.userId))

    @PutMapping("/{id}", version = "1.0")
    override fun override(
        @PathVariable id: Long,
        @RequestBody body: ManagementFeeOverrideRequestBody,
    ): ManagementFeeResponseBody = withRevenue(listOf(managementFeeService.override(id, body.amount, body.reason))).single()

    @PostMapping("/verifications", version = "1.0")
    override fun markVerified(@RequestBody body: ManagementFeeVerificationRequestBody): List<ManagementFeeResponseBody> =
        withRevenue(managementFeeService.markVerified(body.ids, body.verified, CurrentUser.get()?.userId))

    @GetMapping("/paid-summary", version = "1.0")
    override fun getPaidSummary(
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") from: YearMonth,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM") to: YearMonth,
        @RequestParam(defaultValue = "FEE_MONTH") basis: String,
    ): PaidManagementFeeSummaryResponseBody {
        val paidBasis = runCatching { ManagementFeeService.PaidBasis.valueOf(basis) }.getOrNull()
            ?: throw IllegalArgumentException("알 수 없는 기준입니다: $basis")
        return PaidManagementFeeSummaryResponseBody.from(managementFeeService.paidSummary(from, to, paidBasis))
    }

    @PostMapping("/payments", version = "1.0")
    override fun markPayments(@RequestBody body: ManagementFeePaymentRequestBody): List<ManagementFeeResponseBody> =
        withRevenue(managementFeeService.markPayments(body.ids, body.paid, CurrentUser.get()?.userId))

    @PostMapping("/recalculate", version = "1.0")
    override fun recalculate(): RecalculateResponseBody =
        RecalculateResponseBody(reservations = managementFeeService.recalculateAll())

    /** 목록과 같은 모양으로 돌려준다: 매출(grossAmount·netAmount)을 빼면 화면이 응답으로 줄을 바꿀 때 매출이 사라진다 */
    private fun withRevenue(fees: List<ManagementFeeEntity>): List<ManagementFeeResponseBody> {
        val revenue = managementFeeService.revenueOf(fees)
        return fees.map { ManagementFeeResponseBody.from(it, revenue[it.id]) }
    }
}
